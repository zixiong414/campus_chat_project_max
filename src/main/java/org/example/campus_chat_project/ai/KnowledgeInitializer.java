package org.example.campus_chat_project.ai;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.segment.TextSegment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.campus_chat_project.common.Constants;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 项目启动时自动加载 campus.txt 到内存向量库
 * 因为 InMemoryEmbeddingStore 重启会丢失数据
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class KnowledgeInitializer implements ApplicationRunner {

    private final DocumentLoaderService documentLoaderService;
    private final DocumentSplitterService documentSplitterService;
    private final VectorStoreService vectorStoreService;

    @Value("classpath:" + Constants.INIT_KNOWLEDGE_FILE)
    private Resource campusResource;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        log.info("=== 开始加载初始知识库 {} ===", Constants.INIT_KNOWLEDGE_FILE);
        try {
            String content = new String(campusResource.getInputStream().readAllBytes(),
                    StandardCharsets.UTF_8);
            Document document = documentLoaderService.loadFromString(content, Constants.INIT_KNOWLEDGE_FILE);
            List<TextSegment> segments = documentSplitterService.splitDocument(document);
            if (!segments.isEmpty()) {
                vectorStoreService.embedAndStore(segments);
                log.info("=== 初始知识库加载完成，片段数={} ===", segments.size());
            } else {
                log.warn("=== 初始知识库为空，跳过向量化 ===");
            }
        } catch (Exception e) {
            log.error("初始知识库加载失败，AI 问答将无法检索知识库", e);
        }
    }
}