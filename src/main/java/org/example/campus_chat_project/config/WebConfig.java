package org.example.campus_chat_project.config;

import lombok.RequiredArgsConstructor;
import org.example.campus_chat_project.interceptor.AuthInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/**")
                // 放行登录注册接口，不需要身份校验
                .excludePathPatterns("/api/auth/login","/api/auth/register");
    }
}
