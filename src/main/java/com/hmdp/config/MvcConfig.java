package com.hmdp.config;

import com.hmdp.utils.LogInInterceptor;
import com.hmdp.utils.RefreshInInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class MvcConfig implements WebMvcConfigurer {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
       registry.addInterceptor(new LogInInterceptor())
               .excludePathPatterns(
                       "/user/code",
                       "/user/login",
                       "/blog/hot",
                       "/shop/**",
                       "/voucher/**"
               ).order(1);
       registry.addInterceptor(new RefreshInInterceptor(stringRedisTemplate)).order(0);
    }
}
