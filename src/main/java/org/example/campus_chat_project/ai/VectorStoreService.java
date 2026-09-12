package org.example.campus_chat_project.ai;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import dev.langchain4j.store.embedding.EmbeddingStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 向量库操作门面：使用 InMemoryEmbeddingStore（内存向量库）
 * 重启后数据丢失，由 KnowledgeInitializer 在启动时重新灌入 campus.txt
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VectorStoreService {

    private final EmbeddingStore<TextSegment> embeddingStore;
    private final EmbeddingModel embeddingModel;

    /** 向量入库：将 embedding + 文本片段写入内存向量库 */
    public void addAll(List<Embedding> embeddings, List<TextSegment> segments) {
        embeddingStore.addAll(embeddings, segments);
        log.info("向量入库完成, 数量={}", segments.size());
    }

    /** 便捷方法：先向量化文本片段，再写入内存向量库 */
    public void embedAndStore(List<TextSegment> segments) {
        if (segments == null || segments.isEmpty()) {
            log.warn("embedAndStore 收到空片段列表，跳过");
            return;
        }
        List<Embedding> embeddings = embeddingModel.embedAll(segments).content();
        embeddingStore.addAll(embeddings, segments);
        log.info("向量化并入库完成, 数量={}", segments.size());
    }

    /** 向量检索：根据查询文本搜索最相关的片段 */
    public EmbeddingSearchResult<TextSegment> search(String query, int maxResults, double minScore) {
        Embedding queryEmbedding = embeddingModel.embed(query).content();
        EmbeddingSearchRequest request = EmbeddingSearchRequest.builder()
                .queryEmbedding(queryEmbedding)
                .maxResults(maxResults)
                .minScore(minScore)
                .build();
        return embeddingStore.search(request);
    }

    /** 删除向量数据（内存库支持按 ID 删除，本项目暂未使用） */
    public void removeByIds(List<String> ids) {
        if (ids == null || ids.isEmpty()) return;
        embeddingStore.removeAll(ids);
        log.info("向量删除完成, ids数量={}", ids.size());
    }
}