package com.lsl.lslquestionservice;

import com.lsl.lslquestionservice.cache.QuestionCacheManager;
import lombok.RequiredArgsConstructor;
import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;

import javax.annotation.Resource;

@EnableScheduling
@SpringBootApplication
@ComponentScan(basePackages = {"com.lsl.lslquestionservice", "com.lsl.lslcommon"})
@MapperScan("com.lsl.lslquestionservice.mapper")
@EnableDubbo
public class LslQuestionServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(LslQuestionServiceApplication.class, args);
    }

}
