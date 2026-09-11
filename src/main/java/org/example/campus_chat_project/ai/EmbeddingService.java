package org.example.campus_chat_project.ai;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.output.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmbeddingService {

    private final EmbeddingModel embeddingModel;

    /**
     * 单文本向量化
     */
    public Embedding embedText(String text) {
        Response<Embedding> resp = embeddingModel.embed(text);
        return resp.content();
    }

    /**
     * 批量片段向量化
     */
    public List<Embedding> embedSegments(List<TextSegment> segments) {
        Response<List<Embedding>> resp = embeddingModel.embedAll(segments);
        log.info("Embedding 向量化完成, 片段数={}", segments.size());
        return resp.content();
    }
}
