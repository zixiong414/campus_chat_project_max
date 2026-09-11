package org.example.campus_chat_project.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("knowledge_doc")
public class KnowledgeDoc {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 文档名称 */
    private String docName;
    /** 文件类型：txt（仅支持 txt） */
    private String fileType;
    /** 文件本地路径 */
    private String filePath;
    /** 状态：1正常 0删除 */
    private Integer status;
    /** 创建人id */
    private Long createUserId;
    /** 创建时间 */
    private LocalDateTime createTime;
}
