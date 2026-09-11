package org.example.campus_chat_project.ai;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;



@Slf4j
@Service
@RequiredArgsConstructor
public class RagService {

    private final ChatLanguageModel chatLanguageModel;
    private final VectorStoreService vectorStoreService;

    /**
     * 执行RAG问答：检索向量库，组装完整消息列表，调用DeepSeek
     * @param question 用户新问题
     * @param historyMessages 历史对话消息
     * @return AiMessage
     */
    public AiMessage doRagChat(String question, List<ChatMessage> historyMessages){
        //1.向量检索top3
        EmbeddingSearchResult<TextSegment> searchResult = vectorStoreService.searchRelevant(question,3,0.6);
        List<TextSegment> segments = searchResult.matches().stream()
                .map(EmbeddingMatch::embedded)
                .toList();

        //2.构造System提示词
        StringBuilder contextBuilder = new StringBuilder();
        contextBuilder.append("你是校园智能问答助手，请严格依据参考知识库回答用户问题。\n");
        contextBuilder.append("【参考知识库内容】\n");
        if(segments.isEmpty()){
            contextBuilder.append("未检索到相关资料，不知道就如实告知，不要编造内容。\n");
        }else{
            for(TextSegment seg : segments){
                contextBuilder.append(seg.text()).append("\n");
            }
        }

        //3.组装完整消息链：system + 历史对话 + 当前用户提问
        List<ChatMessage> fullMessages = new ArrayList<>();
        fullMessages.add(SystemMessage.from(contextBuilder.toString()));
        fullMessages.addAll(historyMessages);
        fullMessages.add(UserMessage.from(question));

        //4.调用大模型
        AiMessage aiMessage = chatLanguageModel.generate(fullMessages).content();
        log.info("RAG问答完成，返回回答长度:{}", aiMessage.text().length());
        return aiMessage;
    }
}
