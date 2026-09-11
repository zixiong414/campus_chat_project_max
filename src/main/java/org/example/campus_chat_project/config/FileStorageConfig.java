package org.example.campus_chat_project.config;

import org.example.campus_chat_project.common.Constants;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

/**
 * 文件存储配置：本地文件上传路径映射，仅支持txt文档
 */
@Configuration
public class FileStorageConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        File uploadDir = new File(Constants.UPLOAD_DIR);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }
        // 对外访问路径映射，访问：/upload/** 映射本地 upload/文件夹
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("file:" + Constants.UPLOAD_DIR);
    }
}
