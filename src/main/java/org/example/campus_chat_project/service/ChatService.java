package org.example.campus_chat_project.service;

import org.example.campus_chat_project.dto.ChatAskDTO;
import org.example.campus_chat_project.vo.ChatAnswerVO;
import org.example.campus_chat_project.vo.ChatRecordVO;
import org.example.campus_chat_project.vo.SessionVO;

import java.util.List;

public interface ChatService {

    /**
     * RAG问答：提问，返回AI回答
     * @param dto 提问参数
     * @param userId 当前登录用户id
     * @return ChatAnswerVO
     */
    ChatAnswerVO chat(ChatAskDTO dto, Long userId);

    /**
     * 获取用户全部会话列表：从chat_record按session_id分组，取最新时间
     * @param userId 用户id
     * @return 会话简要列表
     */
    List<SessionVO> getSessionList(Long userId);

    /**
     * 根据sessionId获取该会话全部历史聊天记录
     * @param sessionId 会话id
     * @return 聊天记录列表
     */
    List<ChatRecordVO> getChatHistory(String sessionId);
}
