package org.example.campus_chat_project.config;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.chroma.ChromaEmbeddingStore;
import org.example.campus_chat_project.common.Constants;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Langchain4j大模型、向量库、Embedding配置
 * DeepSeek兼容OpenAI接口；Chroma向量库docker部署；内置AllMiniLmL6V2
 */
@Configuration
public class Langchain4jConfig {

    @Value("${deepseek.api-key}")
    private String apiKey;

    @Value("${deepseek.base-url}")
    private String baseUrl;

    @Value("${deepseek.model-name}")
    private String modelName;

    @Value("${chroma.base-url}")
    private String chromaBaseUrl;

    /**
     * DeepSeek对话大模型
     */
    @Bean
    public ChatLanguageModel chatLanguageModel() {
        return OpenAiChatModel.builder()
                .apiKey(apiKey)
                .baseUrl(baseUrl)
                .modelName(modelName)
                .temperature(0.7)
                .build();
    }

    /**
     * 内置Embedding模型 AllMiniLmL6V2
     */
    @Bean
    public EmbeddingModel embeddingModel() {
        return new AllMiniLmL6V2EmbeddingModel();
    }

    /**
     * Chroma向量存储
     */
    @Bean
    public EmbeddingStore<TextSegment> embeddingStore() {
        return ChromaEmbeddingStore.builder()
                .baseUrl(chromaBaseUrl)
                .collectionName("campus_knowledge")
                .build();
    }

    /**
     * 注意：本项目按userId维护多轮记忆，最大8轮，不在此处全局单例Bean；业务代码中动态构建MessageWindowChatMemory
     * 参考：MessageWindowChatMemory.withMaxMessages(Constants.MAX_MEMORY_TURNS)
     */
}
