package com.ttl.farm_system.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.ttl.farm_common.util.SecurityUtil;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;



@Component
public class MyMetaObjectHandler implements MetaObjectHandler {
    //插入自动填充
    @Override
    public void insertFill(MetaObject metaObject) {
        //获取当前登录用户
        String userName = SecurityUtil.getUserName();
        //自动注入创建人，创建时间，修改人，修改时间
        this.setFieldValByName("createBy",userName,metaObject);
        this.setFieldValByName("updateBy",userName,metaObject);
        this.setFieldValByName("createTime",LocalDateTime.now(),metaObject);
        this.setFieldValByName("updateTime",LocalDateTime.now(),metaObject);

    }

    @Override
    public void updateFill(MetaObject metaObject) {
        String userName = SecurityUtil.getUserName();
        this.setFieldValByName("updateBy",userName,metaObject);
        this.setFieldValByName("updateTime",LocalDateTime.now(),metaObject);
    }
}
