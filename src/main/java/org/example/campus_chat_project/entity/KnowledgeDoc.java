package org.example.campus_chat_project.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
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

    /**
     * 状态：1正常 0删除
     * @TableLogic 后：
     * - deleteById 自动变成 UPDATE SET status=0
     * - 查询自动加 WHERE status=1
     */
    @TableLogic(value = "1", delval = "0")
    private Integer status;

    /** 创建人id */
    private Long createUserId;

    /** 创建时间（自动填充） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}