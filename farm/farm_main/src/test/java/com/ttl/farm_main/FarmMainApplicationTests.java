package com.ttl.farm_main;

import com.ttl.farm_common.util.OrderNumberUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class FarmMainApplicationTests {

    @Autowired
    private OrderNumberUtil orderNumberUtil;

    @Test
    void contextLoads() {
        System.out.println(orderNumberUtil.generateOrderNumber());
        System.out.println(orderNumberUtil.generateOrderNumber());
    }

}
