package org.example.campus_chat_project.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.campus_chat_project.ai.VectorStoreService;
import org.example.campus_chat_project.common.Constants;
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

    private final ChatLanguageModel chatLanguageModel;
    // 改用VectorStoreService，不再直接注入EmbeddingStore
    private final VectorStoreService vectorStoreService;
    private final ChatRecordMapper chatRecordMapper;

    @Override
    public ChatAnswerVO chat(ChatAskDTO dto, Long userId) {
        // 1. sessionId处理：没有则生成新UUID
        String sessionId = dto.getSessionId();
        if (!StringUtils.hasText(sessionId)) {
            sessionId = UUID.randomUUID().toString().replace("-", "");
        }
        String question = dto.getQuestion();

        // 2. 加载该用户该session的历史消息，构建最多8轮记忆
        List<ChatMessage> historyMsgList = loadUserChatHistory(userId, sessionId);
        // 先创建memory对象，设置最大消息数
        MessageWindowChatMemory chatMemory = MessageWindowChatMemory.builder()
                .maxMessages(Constants.MAX_MEMORY_TURNS)
                .build();
        // 循环添加历史消息（0.34.0只能add，builder不能传入messages）
        for (ChatMessage msg : historyMsgList) {
            chatMemory.add(msg);
        }

        // 3. 调用VectorStoreService做RAG检索知识库，取top3相关片段
        EmbeddingSearchResult<TextSegment> searchResult = vectorStoreService.searchRelevant(question,3,0.6);
        List<TextSegment> relevantSegments = searchResult.matches().stream()
                .map(EmbeddingMatch::embedded)
                .toList();

        // 4. 组装Prompt：知识库上下文 + 用户问题
        StringBuilder promptBuilder = new StringBuilder();
        promptBuilder.append("你是校园问答助手，请根据下面参考知识库内容回答用户问题。\n");
        promptBuilder.append("【参考知识库】：\n");
        if (relevantSegments.isEmpty()) {
            promptBuilder.append("没有检索到相关知识库内容，请根据通用知识谨慎回答，如果不知道如实告知用户。\n");
        } else {
            for (TextSegment seg : relevantSegments) {
                promptBuilder.append(seg.text()).append("\n");
            }
        }
        promptBuilder.append("\n用户问题：").append(question);

        UserMessage userMessage = UserMessage.from(promptBuilder.toString());
        chatMemory.add(userMessage);

        // 5. 调用DeepSeek大模型
        AiMessage aiMessage = chatLanguageModel.generate(chatMemory.messages()).content();
        String aiAnswer = aiMessage.text();
        chatMemory.add(aiMessage);

        // 6. 持久化到数据库
        ChatRecord record = new ChatRecord();
        record.setUserId(userId);
        record.setSessionId(sessionId);
        record.setUserMessage(question);
        record.setAiMessage(aiAnswer);
        record.setCreateTime(LocalDateTime.now());
        chatRecordMapper.insert(record);

        // 7. 组装返回VO
        ChatAnswerVO vo = new ChatAnswerVO();
        vo.setSessionId(sessionId);
        vo.setQuestion(question);
        vo.setAnswer(aiAnswer);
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
    public List<ChatRecordVO> getChatHistory(String sessionId) {
        LambdaQueryWrapper<ChatRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatRecord::getSessionId, sessionId)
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
