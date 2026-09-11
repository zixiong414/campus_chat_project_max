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

@Slf4j
@Service
@RequiredArgsConstructor
public class VectorStoreService {

    private final EmbeddingStore<TextSegment> embeddingStore;
    private final EmbeddingModel embeddingModel;

    /**
     * 向量入库：将 embedding + 文本片段写入 Chroma
     */
    public void addAll(List<Embedding> embeddings, List<TextSegment> segments) {
        embeddingStore.addAll(embeddings, segments);
        log.info("向量入库完成, 数量={}", segments.size());
    }

    /**
     * 便捷方法：先向量化文本片段，再写入 Chroma
     */
    public void embedAndStore(List<TextSegment> segments) {
        List<Embedding> embeddings = embeddingModel.embedAll(segments).content();
        embeddingStore.addAll(embeddings, segments);
        log.info("向量化并入库完成, 数量={}", segments.size());
    }

    /**
     * 向量检索：根据查询文本在 Chroma 中搜索最相关的片段
     *
     * @param query      查询文本
     * @param maxResults 返回最大条数
     * @param minScore   最低相似度阈值
     * @return 检索结果
     */
    public EmbeddingSearchResult<TextSegment> search(String query, int maxResults, double minScore) {
        Embedding queryEmbedding = embeddingModel.embed(query).content();
        EmbeddingSearchRequest request = EmbeddingSearchRequest.builder()
                .queryEmbedding(queryEmbedding)
                .maxResults(maxResults)
                .minScore(minScore)
                .build();
        return embeddingStore.search(request);
    }

    /**
     * 删除向量数据（按 ID 列表）
     * 注意：langchain4j 0.34.0 的 ChromaEmbeddingStore 对 remove 支持有限，
     * 如需完整删除功能可升级至更高版本或在 Chroma REST API 层直接操作。
     */
    public void removeByIds(List<String> ids) {
        try {
            embeddingStore.removeAll(ids);
            log.info("向量删除完成, ids数量={}", ids.size());
        } catch (UnsupportedOperationException e) {
            log.warn("当前 ChromaEmbeddingStore 版本不支持 removeAll 操作，请考虑升级 langchain4j 版本");
            throw new RuntimeException("向量删除暂不支持，请升级 langchain4j 版本");
        }
    }
}
