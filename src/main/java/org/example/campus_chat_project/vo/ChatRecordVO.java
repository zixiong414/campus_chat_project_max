package org.example.campus_chat_project.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 聊天历史记录VO，用于查询会话历史
 */
@Data
public class ChatRecordVO {
    private Long id;
    private String sessionId;
    private String userMessage;
    private String aiMessage;
    private LocalDateTime createTime;
}
