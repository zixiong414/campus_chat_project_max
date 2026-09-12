package org.example.campus_chat_project.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.example.campus_chat_project.common.Result;
import org.example.campus_chat_project.dto.ChatAskDTO;
import org.example.campus_chat_project.interceptor.AuthInterceptor;
import org.example.campus_chat_project.service.ChatService;
import org.example.campus_chat_project.vo.ChatAnswerVO;
import org.example.campus_chat_project.vo.ChatRecordVO;
import org.example.campus_chat_project.vo.SessionVO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@Validated
public class ChatController {

    private final ChatService chatService;

    /** RAG问答接口 POST /api/chat/ask */
    @PostMapping("/ask")
    public Result<ChatAnswerVO> ask(@Valid @RequestBody ChatAskDTO dto,
                                    HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(AuthInterceptor.REQUEST_ATTR_USER_ID);
        return Result.success(chatService.chat(dto, userId));
    }

    /** 获取当前用户全部会话列表 */
    @GetMapping("/session/list")
    public Result<List<SessionVO>> getSessionList(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(AuthInterceptor.REQUEST_ATTR_USER_ID);
        return Result.success(chatService.getSessionList(userId));
    }

    /** 获取某个会话的完整聊天历史 */
    @GetMapping("/history")
    public Result<List<ChatRecordVO>> getHistory(@RequestParam @NotBlank(message = "sessionId不能为空") String sessionId,
                                                 HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(AuthInterceptor.REQUEST_ATTR_USER_ID);
        return Result.success(chatService.getChatHistory(userId, sessionId));
    }

    /** 清空某会话的内存记忆（不删 MySQL 记录） */
    @DeleteMapping("/session/{sessionId}")
    public Result<Void> clearSession(@PathVariable String sessionId,
                                     HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(AuthInterceptor.REQUEST_ATTR_USER_ID);
        chatService.clearSession(userId, sessionId);
        return Result.success();
    }
}