package org.example.campus_chat_project.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.campus_chat_project.common.Result;
import org.example.campus_chat_project.dto.ChatAskDTO;
import org.example.campus_chat_project.interceptor.AuthInterceptor;
import org.example.campus_chat_project.service.ChatService;
import org.example.campus_chat_project.vo.ChatAnswerVO;
import org.example.campus_chat_project.vo.ChatRecordVO;
import org.example.campus_chat_project.vo.SessionVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    /**
     * RAG问答接口
     * POST /api/chat/ask
     */
    @PostMapping("/ask")
    public Result<ChatAnswerVO> ask(@Valid @RequestBody ChatAskDTO dto,
                                    HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(AuthInterceptor.REQUEST_ATTR_USER_ID);
        ChatAnswerVO answerVO = chatService.chat(dto, userId);
        return Result.success(answerVO);
    }

    /**
     * 获取当前用户全部会话列表（从chat_record分组得到，无chat_session表）
     * GET /api/chat/session/list
     */
    @GetMapping("/session/list")
    public Result<List<SessionVO>> getSessionList(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(AuthInterceptor.REQUEST_ATTR_USER_ID);
        List<SessionVO> voList = chatService.getSessionList(userId);
        return Result.success(voList);
    }

    /**
     * 获取某个会话的完整聊天历史
     * GET /api/chat/history?sessionId=xxx
     */
    @GetMapping("/history")
    public Result<List<ChatRecordVO>> getHistory(@RequestParam String sessionId) {
        List<ChatRecordVO> history = chatService.getChatHistory(sessionId);
        return Result.success(history);
    }
}
