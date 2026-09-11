package org.example.campus_chat_project.dto;

import lombok.Data;

/**
 * 知识库文档查询分页入参
 */
@Data
public class KnowledgeDocQueryDTO {
    /** 文档名称模糊查询 */
    private String docName;

    /** 页码 */
    private Long pageNum = 1L;

    /** 每页条数 */
    private Long pageSize = 10L;
}
