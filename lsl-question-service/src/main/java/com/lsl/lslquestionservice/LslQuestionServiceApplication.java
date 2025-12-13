package com.lsl.lslquestionservice;

import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {"com.lsl.lslquestionservice", "com.lsl.lslcommon"})
@MapperScan("com.lsl.lslquestionservice.mapper")
@EnableDubbo
public class LslQuestionServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(LslQuestionServiceApplication.class, args);
    }

}
