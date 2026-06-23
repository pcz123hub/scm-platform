package com.scm.purchaseorder;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication(scanBasePackages = {"com.scm.purchaseorder", "com.scm.common"})
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.scm.purchaseorder.feign")
@MapperScan("com.scm.purchaseorder.mapper")
@EnableAsync
public class PurchaseOrderApplication {
    public static void main(String[] args) {
        SpringApplication.run(PurchaseOrderApplication.class, args);
    }
}
