package com.ttl.farm_common.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

/*
* 订单号生成工具类
* 格式：日期 + 编号（每天的编号从1开始），比如20230929-00001
* */
@Component
public class OrderNumberUtil {

    @Autowired
    private RedisTemplate<String,String> redisTemplate;

    //redis key 前缀
    private final String REDIS_KEY_PREFIX = "order:counter:";

    //日期格式
    private final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    // 计数器过期时间：设为26小时，避免跨零点短时间内失效
    private static final int COUNTER_EXPIRE_HOURS = 26;

    /**
     * 生成订单号
     * @return 订单号
     */
    public String generateOrderNumber(){
        //获取当天日期的字符串
        LocalDate today = LocalDate.now();
        String dateString = today.format(DATE_FORMATTER);

        //设置redis的key
        String redisKey = REDIS_KEY_PREFIX + dateString;

        //如果key存在,计数器+1，如果key不存在，则初始化为1
        Long increment = redisTemplate.opsForValue().increment(redisKey);

        // 只有当计数器是1的时候，说明key是刚创建的，设置过期时间
        if (increment == 1) {
            redisTemplate.expire(redisKey, COUNTER_EXPIRE_HOURS, TimeUnit.HOURS);
        }

        //生成订单号
        return dateString + "-" + String.format("%05d", increment);

    }

}
