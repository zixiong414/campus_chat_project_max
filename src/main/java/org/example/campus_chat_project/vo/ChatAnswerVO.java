package org.example.campus_chat_project.vo;

import lombok.Data;

/**
 * AI问答返回：单次问答结果
 */
@Data
public class ChatAnswerVO {
    private String sessionId;
    private String question;
    private String answer;
}
