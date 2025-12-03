package com.lsl.lsluserservice;

import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.lsl.lsluserservice.mapper")
@EnableDubbo
public class LslUserServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(LslUserServiceApplication.class, args);
    }

}
