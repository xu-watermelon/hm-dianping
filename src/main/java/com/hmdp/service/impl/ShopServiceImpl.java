package com.hmdp.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.hmdp.dto.Result;
import com.hmdp.entity.Shop;
import com.hmdp.mapper.ShopMapper;
import com.hmdp.service.IShopService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hmdp.utils.RedisConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author 虎哥
 * @since 2021-12-22
 */
@Service
public class ShopServiceImpl extends ServiceImpl<ShopMapper, Shop> implements IShopService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    // 根据id查询商铺信息
    @Override
    public Result queryById(Long id) {
        Shop shop = null;
        //1.先从Redis查询
        String shopJson = stringRedisTemplate.opsForValue().get(RedisConstants.CACHE_SHOP_KEY + id);
        //2.如果存在,直接返回
        if(StrUtil.isNotBlank( shopJson)){
             shop = JSONUtil.toBean(shopJson, Shop.class);
            return  Result.ok(shop);
        }
        if(shopJson!= null){
            return Result.fail("店铺不存在");
        }
        try {
            //获取锁
            boolean lock = tryLock(id);
            //如果获取锁失败,则递归调用queryById方法,等待锁释放
            if(!lock){
                Thread.sleep(50);
                queryById( id);
            }
            //3.如果不存在,到数据库查询
            shop = query().eq("id", id).one();
            //4.数据库不存在,return 404
            if(shop==null){
                //缓存穿透,将空值存入Redis,设置过期时间,防止缓存穿透
                stringRedisTemplate.opsForValue().set(RedisConstants.CACHE_SHOP_KEY+id,"",RedisConstants.CACHE_NULL_TTL);

                return Result.fail("店铺不存在");

            }
            //5.数据库存在,返回数据,并存入Redis
            String jsonStr = JSONUtil.toJsonStr(shop);
            stringRedisTemplate.opsForValue().set(RedisConstants.CACHE_SHOP_KEY+id,jsonStr,RedisConstants.CACHE_SHOP_TTL);

        }catch(InterruptedException e){
            throw new RuntimeException(e);
        }finally {
            unLock(id);
        }


        return Result.ok(shop);
    }

    //尝试获取互斥锁
    private boolean tryLock(Long id){
        Boolean flag = stringRedisTemplate.opsForValue().setIfAbsent(RedisConstants.LOCK_SHOP_KEY+id, "1", RedisConstants.LOCK_SHOP_TTL, TimeUnit.SECONDS);

        return BooleanUtil.isTrue(flag);
    }
    //释放互斥锁
    private void unLock(Long id){
        stringRedisTemplate.delete(RedisConstants.LOCK_SHOP_KEY+id);
    }


    // 更新商铺信息
    @Transactional
    @Override
    public Result updateShop(Shop shop) {
        Long id = shop.getId();
        if(id==null){
            return Result.fail("店铺id不能为空");
        }
        //1.更新数据库
        updateById(shop);
        //2. 删除Redis缓存
        stringRedisTemplate.delete(RedisConstants.CACHE_SHOP_KEY+id);
        return Result.ok();
    }
}
