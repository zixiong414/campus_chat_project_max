package org.example.campus_chat_project.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.UserMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.campus_chat_project.ai.CampusAssistant;
import org.example.campus_chat_project.ai.ChatMemoryManager;
import org.example.campus_chat_project.dto.ChatAskDTO;
import org.example.campus_chat_project.entity.ChatRecord;
import org.example.campus_chat_project.mapper.ChatRecordMapper;
import org.example.campus_chat_project.service.ChatService;
import org.example.campus_chat_project.vo.ChatAnswerVO;
import org.example.campus_chat_project.vo.ChatRecordVO;
import org.example.campus_chat_project.vo.SessionVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final ChatRecordMapper chatRecordMapper;
    private final CampusAssistant campusAssistant;
    private final ChatMemoryManager chatMemoryManager;

    @Override
    public ChatAnswerVO chat(ChatAskDTO dto, Long userId) {
        // 1. sessionId 处理：没有则生成 UUID
        String sessionId = dto.getSessionId();
        if (!StringUtils.hasText(sessionId)) {
            sessionId = UUID.randomUUID().toString().replace("-", "");
        }
        String question = dto.getQuestion();

        // 2. 若内存里还没有该会话记忆，先从 MySQL 预热（项目重启后首次进入某会话时生效）
        if (!chatMemoryManager.hasMemory(userId, sessionId)) {
            List<ChatMessage> history = loadUserChatHistory(userId, sessionId);
            chatMemoryManager.initMemory(userId, sessionId, history);
        }

        // 3. 调 CampusAssistant 完成 RAG + 大模型问答（内部负责记忆写入）
        String answer = campusAssistant.chat(userId, sessionId, question);

        // 4. 持久化到 MySQL
        ChatRecord record = new ChatRecord();
        record.setUserId(userId);
        record.setSessionId(sessionId);
        record.setUserMessage(question);
        record.setAiMessage(answer);
        chatRecordMapper.insert(record);

        // 5. 组装返回
        ChatAnswerVO vo = new ChatAnswerVO();
        vo.setSessionId(sessionId);
        vo.setQuestion(question);
        vo.setAnswer(answer);
        return vo;
    }

    @Override
    public List<SessionVO> getSessionList(Long userId) {
        LambdaQueryWrapper<ChatRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatRecord::getUserId, userId)
                .orderByDesc(ChatRecord::getCreateTime);
        List<ChatRecord> allRecords = chatRecordMapper.selectList(wrapper);

        return allRecords.stream()
                .collect(Collectors.groupingBy(ChatRecord::getSessionId))
                .entrySet().stream()
                .map(entry -> {
                    SessionVO vo = new SessionVO();
                    vo.setSessionId(entry.getKey());
                    LocalDateTime maxTime = entry.getValue().stream()
                            .map(ChatRecord::getCreateTime)
                            .max(LocalDateTime::compareTo)
                            .orElse(LocalDateTime.now());
                    vo.setLastChatTime(maxTime);
                    return vo;
                })
                .sorted((o1, o2) -> o2.getLastChatTime().compareTo(o1.getLastChatTime()))
                .collect(Collectors.toList());
    }

    @Override
    public List<ChatRecordVO> getChatHistory(Long userId, String sessionId) {
        LambdaQueryWrapper<ChatRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatRecord::getUserId, userId)
                .eq(ChatRecord::getSessionId, sessionId)
                .orderByAsc(ChatRecord::getCreateTime);
        List<ChatRecord> records = chatRecordMapper.selectList(wrapper);

        return records.stream().map(r -> {
            ChatRecordVO vo = new ChatRecordVO();
            vo.setId(r.getId());
            vo.setSessionId(r.getSessionId());
            vo.setUserMessage(r.getUserMessage());
            vo.setAiMessage(r.getAiMessage());
            vo.setCreateTime(r.getCreateTime());
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public void clearSession(Long userId, String sessionId) {
        // 1. 清内存记忆
        chatMemoryManager.clear(userId, sessionId);
        // 2. 删 MySQL 里属于该用户该会话的所有记录
        LambdaQueryWrapper<ChatRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatRecord::getUserId, userId)
                .eq(ChatRecord::getSessionId, sessionId);
        int deleted = chatRecordMapper.delete(wrapper);
        log.info("清空会话, userId={}, sessionId={}, 删除记录数={}", userId, sessionId, deleted);
    }

    /** 从 MySQL 加载该用户该会话的历史消息（用于预热内存记忆） */
    private List<ChatMessage> loadUserChatHistory(Long userId, String sessionId) {
        LambdaQueryWrapper<ChatRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatRecord::getUserId, userId)
                .eq(ChatRecord::getSessionId, sessionId)
                .orderByAsc(ChatRecord::getCreateTime);
        List<ChatRecord> records = chatRecordMapper.selectList(wrapper);

        List<ChatMessage> messages = new ArrayList<>();
        for (ChatRecord record : records) {
            messages.add(UserMessage.from(record.getUserMessage()));
            messages.add(AiMessage.from(record.getAiMessage()));
        }
        return messages;
    }
}