package com.hmdp.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.hmdp.dto.Result;
import com.hmdp.entity.ShopType;
import com.hmdp.mapper.ShopTypeMapper;
import com.hmdp.service.IShopTypeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hmdp.utils.RedisConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author 虎哥
 * @since 2021-12-22
 */
@Service
public class ShopTypeServiceImpl extends ServiceImpl<ShopTypeMapper, ShopType> implements IShopTypeService {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

     // 查询店铺类型列表
    @Override
    public Result queryTypeList() {

        //1.首先从Redis中查询
        String typeListJson = stringRedisTemplate.opsForValue().get(RedisConstants.CACHE_SHOP_TYPE_KEY);
        //2.如果存在直接返回
        if(StrUtil.isNotBlank(typeListJson)){
            return Result.ok(JSONUtil.toList(typeListJson, ShopType.class));
        }
        //3.不存在,到数据库查询
        List<ShopType> list = query().list();
        //4.数据库不存在,return 404
        if(list.isEmpty()){
            return Result.fail("店铺类型不存在");
        }
        //5.数据库存在,返回数据,并存入Redis
        stringRedisTemplate.opsForValue().set(RedisConstants.CACHE_SHOP_TYPE_KEY,JSONUtil.toJsonStr(list),RedisConstants.CACHE_SHOP_TYPE_TTL);
        return Result.ok(list);
    }
}
