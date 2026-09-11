package org.example.campus_chat_project.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 知识库文档返回VO
 */
@Data
public class KnowledgeDocVO {
    private Long id;
    private String docName;
    private String filePath;
    private Integer status;
    private Long createUserId;
    private LocalDateTime createTime;
}
