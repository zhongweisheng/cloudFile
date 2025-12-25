package com.example;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.mapper")  // 关键：扫描 Mapper 接口
public class MyCloudFileApplication {
    public static void main(String[] args) {
        SpringApplication.run(MyCloudFileApplication.class, args);
    }
}