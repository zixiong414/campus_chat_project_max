package org.example.campus_chat_project.service;

import org.example.campus_chat_project.dto.ChatAskDTO;
import org.example.campus_chat_project.vo.ChatAnswerVO;
import org.example.campus_chat_project.vo.ChatRecordVO;
import org.example.campus_chat_project.vo.SessionVO;

import java.util.List;

public interface ChatService {

    /** RAG问答：提问，返回AI回答 */
    ChatAnswerVO chat(ChatAskDTO dto, Long userId);

    /** 获取用户全部会话列表 */
    List<SessionVO> getSessionList(Long userId);

    /** 根据sessionId获取该会话全部历史聊天记录（限当前用户） */
    List<ChatRecordVO> getChatHistory(Long userId, String sessionId);

    /** 清空某会话的内存记忆（不删 MySQL 记录） */
    void clearSession(Long userId, String sessionId);
}