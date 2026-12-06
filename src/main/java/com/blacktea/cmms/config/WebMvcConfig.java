package com.blacktea.cmms.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

@RequiredArgsConstructor
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final LoginInterceptor loginInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                // **: 所有子路径
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/v1/users/login"
                );
    }

    String uploadDir = System.getProperty("user.dir") + File.separator + "uploads" + File.separator;

    // 映射本地文件夹到某个 URI
    // 浏览器请求 images/...jpg 时会直接在这个文件夹找
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/images/**")
                .addResourceLocations("file:" + uploadDir);
    }
}
