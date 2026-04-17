package com.takeaway.order;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 订单服务启动器。
 * 该服务由同学 B 负责开发与维护。
 */
@SpringBootApplication(scanBasePackages = "com.takeaway")
@MapperScan("com.takeaway.order.mapper")
@EnableFeignClients(basePackages = "com.takeaway.api.client")
public class OrderApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderApplication.class, args);
    }
}
