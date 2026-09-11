package org.example.campus_chat_project.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.campus_chat_project.ai.CampusAssistant;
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
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final CampusAssistant campusAssistant;
    private final ChatRecordMapper chatRecordMapper;

    /**
     * RAG 问答核心流程：
     * 1. 获取 X-Session-Id
     * 2. 读取历史对话
     * 3. RAG 检索知识片段（由 CampusAssistant 内部完成）
     * 4. 组装系统提示词 + 知识片段 + 历史 + 当前问题（由 CampusAssistant 内部完成）
     * 5. 调用 DeepSeek（由 CampusAssistant 内部完成）
     * 6. 保存 chat_record
     * 7. 返回回答
     */
    @Override
    public ChatAnswerVO chat(ChatAskDTO dto, Long userId) {
        // ① 获取/生成 sessionId
        String sessionId = dto.getSessionId();
        if (!StringUtils.hasText(sessionId)) {
            sessionId = UUID.randomUUID().toString().replace("-", "");
        }
        String question = dto.getQuestion();

        // ②③④⑤ 由 CampusAssistant 统一完成：
        //    - 读取内存历史对话
        //    - RAG 检索 Chroma Top-K=3 知识片段
        //    - 组装 SystemPrompt(知识片段) + 历史消息 + 当前问题
        //    - 调用 DeepSeek 大模型
        String aiAnswer = campusAssistant.chat(userId, sessionId, question);

        // ⑥ 持久化聊天记录到 MySQL
        ChatRecord record = new ChatRecord();
        record.setUserId(userId);
        record.setSessionId(sessionId);
        record.setUserMessage(question);
        record.setAiMessage(aiAnswer);
        record.setCreateTime(LocalDateTime.now());
        chatRecordMapper.insert(record);

        // ⑦ 组装返回 VO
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
}
