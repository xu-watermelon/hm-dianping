package com.hmdp.utils;

import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public class RedisIdWorker {
     private  static  final long BEGIN_TIMESTAMP = 1640995200L;
     private StringRedisTemplate stringRedisTemplate;

      public RedisIdWorker(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }
    public Long nextId(String prefix){
        //1.生成时间戳
        long timeStamp=LocalDateTime.now().toEpochSecond(ZoneOffset.UTC)-BEGIN_TIMESTAMP;
        //2.生成序列号
            //当天日期
        String data = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy:MM:dd"));
        Long count = stringRedisTemplate.opsForValue().increment("icr:"+prefix+":"+data);
        //3.拼接返回
        return  timeStamp<<32|count;
    }


}
