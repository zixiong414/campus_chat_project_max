package org.example.campus_chat_project.ai;

import dev.langchain4j.data.document.Document;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;

@Slf4j
@Service
public class DocumentLoaderService {

    /**
     * 读取MultipartFile的txt文件，转为langchain4j Document对象
     */
    public Document loadTxtDocument(MultipartFile file){
        try {
            String content = new String(file.getBytes(), StandardCharsets.UTF_8);
            return Document.from(content);
        }catch (Exception e){
            log.error("读取txt文档失败",e);
            throw new RuntimeException("读取txt文档失败");
        }
    }
}
