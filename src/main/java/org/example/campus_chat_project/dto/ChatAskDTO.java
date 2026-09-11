package org.example.campus_chat_project.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 用户向AI提问入参
 */
@Data
public class ChatAskDTO {
    /** 会话id；新对话不传，后端生成 */
    private String sessionId;

    @NotBlank(message = "提问内容不能为空")
    private String question;
}
