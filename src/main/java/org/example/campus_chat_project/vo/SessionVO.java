package org.example.campus_chat_project.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 会话简要VO：展示会话列表（只返回sessionId和最新时间）
 */
@Data
public class SessionVO {
    private String sessionId;
    private LocalDateTime lastChatTime;
}
