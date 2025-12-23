package com.lsl.lsljudgeservice;

import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@ComponentScan(basePackages = {"com.lsl.lsljudgeservice", "com.lsl.lslcommon"})
@SpringBootApplication
@EnableDubbo
public class LslJudgeServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(LslJudgeServiceApplication.class, args);
    }

}
