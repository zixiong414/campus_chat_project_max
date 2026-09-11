package org.example.campus_chat_project.ai;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.campus_chat_project.common.Constants;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 校园AI助手门面：对外统一入口
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CampusAssistant {

    private final RagService ragService;
    private final ChatMemoryManager chatMemoryManager;

    /**
     * 执行RAG问答
     * @param userId 用户id
     * @param sessionId 会话id
     * @param userQuestion 用户问题
     * @return AI回答文本
     */
    public String chat(Long userId, String sessionId, String userQuestion) {
        //1.获取历史消息
        List<ChatMessage> history = chatMemoryManager.getMemory(userId, sessionId);
        //2.RAG执行检索+prompt组装+调用大模型
        AiMessage aiMessage = ragService.doRagChat(userQuestion, history);
        //3.保存本轮问答到内存记忆
        chatMemoryManager.appendMessage(userId, sessionId, dev.langchain4j.data.message.UserMessage.from(userQuestion));
        chatMemoryManager.appendMessage(userId, sessionId, aiMessage);
        return aiMessage.text();
    }

    /**
     * 清空某个用户某个会话内存记忆
     */
    public void clearMemory(Long userId, String sessionId){
        chatMemoryManager.clear(userId,sessionId);
    }
}
