package com.ttl.farm_system.log;

import java.lang.annotation.*;

/*
* 操作日志记录注解
* */
@Target({ElementType.METHOD}) //代表该注解标注在方法上
@Retention(RetentionPolicy.RUNTIME) //代表注解在运行时生效
@Documented //该注解会被javadoc记录
public @interface Log {

    /*
    * 模块标题
    * */
    String title() default "";

    /*
    * 业务类型（0其他，1新增，2修改，3删除）
    * */
    BusinessType businessType() default BusinessType.OTHER;

}
