package com.lsl.lslcommunityservice.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /**
     * 题解图片上传根目录：{user.dir}/upload/solution
     */
    public static final String SOLUTION_UPLOAD_DIR = System.getProperty("user.dir") + File.separator + "upload" + File.separator + "solution";

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = "file:" + SOLUTION_UPLOAD_DIR + File.separator;
        registry.addResourceHandler("/solution-images/**")
                .addResourceLocations(location);
    }
}
