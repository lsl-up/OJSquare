package com.lsl.lslcommunityservice;

import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.apache.dubbo.spring.boot.autoconfigure.DubboAutoConfiguration;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(exclude = {
        DubboAutoConfiguration.class
})
@MapperScan("com.lsl.lslcommunityservice.mapper")
@EnableDubbo
public class LslCommunityServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(LslCommunityServiceApplication.class, args);
    }

}
