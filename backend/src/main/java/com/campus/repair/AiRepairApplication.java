package com.campus.repair;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 启动入口
 */
@SpringBootApplication
@MapperScan("com.campus.repair.mapper")
public class AiRepairApplication {
    public static void main(String[] args) {
        SpringApplication.run(AiRepairApplication.class, args);
        System.out.println("\n===========================================");
        System.out.println(" AI Campus Repair Backend Started @ 8080 ");
        System.out.println("===========================================\n");
    }
}
