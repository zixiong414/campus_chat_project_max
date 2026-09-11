package org.example.campus_chat_project.ai;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatLanguageModel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class CampusAssistant {

    private final ChatLanguageModel chatLanguageModel;
    private final RagService ragService;
    private final ChatMemoryManager chatMemoryManager;

    /**
     * 执行完整 RAG 问答流程
     *
     * @param userId       用户id
     * @param sessionId    会话id
     * @param userQuestion 用户问题
     * @return AI回答文本
     */
    public String chat(Long userId, String sessionId, String userQuestion) {
        List<TextSegment> knowledgeSegments = ragService.retrieve(userQuestion);

        List<ChatMessage> history = chatMemoryManager.getMemory(userId, sessionId);

        String systemPrompt = buildSystemPrompt(knowledgeSegments);

        List<ChatMessage> fullMessages = new ArrayList<>();
        fullMessages.add(SystemMessage.from(systemPrompt));
        fullMessages.addAll(history);
        fullMessages.add(UserMessage.from(userQuestion));

        AiMessage aiMessage = chatLanguageModel.generate(fullMessages).content();
        String answer = aiMessage.text();
        log.info("CampusAssistant 问答完成, userId={}, sessionId={}, 回答长度={}", userId, sessionId, answer.length());

        chatMemoryManager.appendMessage(userId, sessionId, UserMessage.from(userQuestion));
        chatMemoryManager.appendMessage(userId, sessionId, aiMessage);

        return answer;
    }

    /**
     * 清空某个用户某个会话的内存记忆
     */
    public void clearMemory(Long userId, String sessionId) {
        chatMemoryManager.clear(userId, sessionId);
    }

    private String buildSystemPrompt(List<TextSegment> segments) {
        StringBuilder sb = new StringBuilder();
        sb.append("你是校园智能问答助手，请严格依据以下参考知识库内容回答用户问题。\n");
        sb.append("如果知识库中没有相关信息，请如实告知，不要编造内容。\n\n");
        sb.append("【参考知识库】\n");
        if (segments.isEmpty()) {
            sb.append("未检索到相关资料。\n");
        } else {
            for (int i = 0; i < segments.size(); i++) {
                sb.append("[").append(i + 1).append("] ").append(segments.get(i).text()).append("\n");
            }
        }
        return sb.toString();
    }
}
