package org.example.campus_chat_project.ai;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import org.example.campus_chat_project.common.Constants;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;



/**
 * 会话记忆管理器：key=userId:sessionId，内存存储，最大8轮消息
 * 注意：内存记忆，服务重启丢失；持久化聊天记录仍然存在mysql chat_record
 */
@Component
public class ChatMemoryManager {

    private final Map<String, MessageWindowChatMemory> memoryMap = new ConcurrentHashMap<>();

    /** 组装key */
    private String buildKey(Long userId, String sessionId){
        return userId + ":" + sessionId;
    }

    /** 获取记忆对象，不存在则新建，最大8轮 */
    public List<ChatMessage> getMemory(Long userId, String sessionId){
        String key = buildKey(userId, sessionId);
        MessageWindowChatMemory memory = memoryMap.computeIfAbsent(key, k ->
                MessageWindowChatMemory.builder()
                        .maxMessages(Constants.MAX_MEMORY_TURNS)
                        .build()
        );
        return memory.messages();
    }

    /** 追加一条消息到内存记忆 */
    public void appendMessage(Long userId, String sessionId, ChatMessage message){
        String key = buildKey(userId, sessionId);
        MessageWindowChatMemory memory = memoryMap.computeIfAbsent(key, k ->
                MessageWindowChatMemory.builder()
                        .maxMessages(Constants.MAX_MEMORY_TURNS)
                        .build()
        );
        memory.add(message);
    }

    /** 清空会话内存记忆 */
    public void clear(Long userId, String sessionId){
        String key = buildKey(userId, sessionId);
        memoryMap.remove(key);
    }
}
