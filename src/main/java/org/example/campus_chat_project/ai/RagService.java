package org.example.campus_chat_project.ai;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RagService {

    private static final int TOP_K = 3;
    private static final double MIN_SCORE = 0.6;

    private final VectorStoreService vectorStoreService;

    /**
     * 根据用户问题去 Chroma 检索 Top-K=3 知识片段
     *
     * @param question 用户问题
     * @return 最相关的文本片段列表
     */
    public List<TextSegment> retrieve(String question) {
        EmbeddingSearchResult<TextSegment> result = vectorStoreService.search(question, TOP_K, MIN_SCORE);
        List<TextSegment> segments = result.matches().stream()
                .map(EmbeddingMatch::embedded)
                .toList();
        log.info("RAG 检索完成, question长度={}, 命中片段数={}", question.length(), segments.size());
        return segments;
    }
}
