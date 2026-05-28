package com.ttl.farm_system.controller;

import com.ttl.farm_common.result.BaseResult;
import com.ttl.farm_common.util.CaptchaUtils;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/captcha")
public class CaptchaController {

    //引入操作redis的工具
    @Autowired
    private RedisTemplate<String,String> redisTemplate;

    /**
     * 生成验证码
     * @param session 会话对象
     * @return Base64编码的验证码图片
     */
    @RequestMapping("/generate")
    public BaseResult<String> generateCaptcha(HttpSession session){
        //生成验证码
        Map<String, Object> captcha = CaptchaUtils.generateCaptcha();
        //将验证码保存到redis中
        String key = "captcha:" + session.getId(); //向redis存储的验证码的key
        String value = (String) captcha.get("code");//向redis存储的验证码
        //保存到redis中
        redisTemplate.opsForValue().set(key,value,5, TimeUnit.MINUTES); //验证码五分钟过期
        //返回redis图片
        String image = (String) captcha.get("image");
        return BaseResult.ok(image);
    }



}
