package org.example.campus_chat_project.ai;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import lombok.extern.slf4j.Slf4j;
import org.example.campus_chat_project.common.Constants;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 会话记忆管理器：key=userId:sessionId，内存存储，最多 8 轮（16 条消息）
 * 30 分钟不活跃自动清理，避免内存无限增长
 * 注意：内存记忆，服务重启丢失；持久化聊天记录仍然存在 mysql chat_record
 */
@Slf4j
@Component
@EnableScheduling
public class ChatMemoryManager {

    /** 30 分钟未访问则清理 */
    private static final long EXPIRE_MILLIS = 30 * 60 * 1000L;

    private final Map<String, MemoryEntry> memoryMap = new ConcurrentHashMap<>();

    private static class MemoryEntry {
        final MessageWindowChatMemory memory;
        volatile long lastAccessTime;

        MemoryEntry(MessageWindowChatMemory memory) {
            this.memory = memory;
            this.lastAccessTime = System.currentTimeMillis();
        }

        void touch() {
            this.lastAccessTime = System.currentTimeMillis();
        }
    }

    private String buildKey(Long userId, String sessionId) {
        return userId + ":" + sessionId;
    }

    private MessageWindowChatMemory createMemory() {
        return MessageWindowChatMemory.builder()
                .maxMessages(Constants.MAX_MEMORY_MESSAGES)
                .build();
    }

    /** 是否已经为该会话建立了内存记忆 */
    public boolean hasMemory(Long userId, String sessionId) {
        return memoryMap.containsKey(buildKey(userId, sessionId));
    }

    /**
     * 预热记忆：项目重启后，把 MySQL 里的历史聊天加载到内存
     * 只在 hasMemory=false 时调用，避免重复添加
     */
    public void initMemory(Long userId, String sessionId, List<ChatMessage> history) {
        if (history == null || history.isEmpty()) {
            return;
        }
        MemoryEntry entry = memoryMap.computeIfAbsent(buildKey(userId, sessionId),
                k -> new MemoryEntry(createMemory()));
        entry.touch();
        synchronized (entry.memory) {
            for (ChatMessage msg : history) {
                entry.memory.add(msg);
            }
        }
        log.info("预热会话记忆, userId={}, sessionId={}, 历史消息数={}",
                userId, sessionId, history.size());
    }

    /** 获取记忆快照（返回副本，避免外部修改内部列表） */
    public List<ChatMessage> getMemory(Long userId, String sessionId) {
        MemoryEntry entry = memoryMap.computeIfAbsent(buildKey(userId, sessionId),
                k -> new MemoryEntry(createMemory()));
        entry.touch();
        synchronized (entry.memory) {
            return new ArrayList<>(entry.memory.messages());
        }
    }

    /** 追加一条消息到内存记忆 */
    public void appendMessage(Long userId, String sessionId, ChatMessage message) {
        MemoryEntry entry = memoryMap.computeIfAbsent(buildKey(userId, sessionId),
                k -> new MemoryEntry(createMemory()));
        entry.touch();
        synchronized (entry.memory) {
            entry.memory.add(message);
        }
    }

    /** 清空某个会话的内存记忆 */
    public void clear(Long userId, String sessionId) {
        memoryMap.remove(buildKey(userId, sessionId));
    }

    /** 每 10 分钟清理一次过期会话 */
    @Scheduled(fixedDelay = 10 * 60 * 1000L)
    public void cleanupExpired() {
        long now = System.currentTimeMillis();
        int before = memoryMap.size();
        memoryMap.entrySet().removeIf(e -> now - e.getValue().lastAccessTime > EXPIRE_MILLIS);
        int after = memoryMap.size();
        if (before != after) {
            log.info("清理过期会话记忆：{} -> {}", before, after);
        }
    }
}