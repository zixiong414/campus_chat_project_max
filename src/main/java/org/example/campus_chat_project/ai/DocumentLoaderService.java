package org.example.campus_chat_project.ai;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.Metadata;
import lombok.extern.slf4j.Slf4j;
import org.example.campus_chat_project.common.Constants;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;

@Slf4j
@Service
public class DocumentLoaderService {

    /**
     * 加载 txt 文件为 langchain4j Document（保留 MultipartFile 版本）
     */
    public Document loadDocument(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        if (fileName == null) {
            throw new RuntimeException("文件名不能为空");
        }
        String lowerName = fileName.toLowerCase();
        if (!lowerName.endsWith("." + Constants.FILE_TYPE_TXT)) {
            throw new RuntimeException("仅支持 txt 格式文件，当前文件：" + fileName);
        }
        try {
            return loadFromBytes(file.getBytes(), fileName);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("读取txt文档失败：{}", fileName, e);
            throw new RuntimeException("读取txt文档失败：" + fileName);
        }
    }

    /**
     * 从 byte[] 构建 Document（上传流程用，避免 MultipartFile 二次读取）
     */
    public Document loadFromBytes(byte[] bytes, String fileName) {
        if (bytes == null || bytes.length == 0) {
            throw new RuntimeException("文档内容为空：" + fileName);
        }
        String content = new String(bytes, StandardCharsets.UTF_8);
        return loadFromString(content, fileName);
    }

    /**
     * 从字符串直接构建 Document（启动时加载 campus.txt 用）
     */
    public Document loadFromString(String content, String fileName) {
        if (content == null || content.isBlank()) {
            throw new RuntimeException("文档内容为空：" + fileName);
        }
        Metadata metadata = new Metadata();
        metadata.put("fileName", fileName);
        return Document.from(content, metadata);
    }
}