package org.example.campus_chat_project.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.campus_chat_project.dto.KnowledgeDocQueryDTO;
import org.example.campus_chat_project.vo.KnowledgeDocVO;
import org.springframework.web.multipart.MultipartFile;

public interface KnowledgeDocService {

    /**
     * 上传 txt 文档：保存文件 + 入库 + 向量化到 Chroma
     */
    void upload(MultipartFile file, Long userId);

    /**
     * 分页查询文档列表
     */
    Page<KnowledgeDocVO> list(KnowledgeDocQueryDTO query);

    /**
     * 删除文档（逻辑删除，status=0）
     */
    void delete(Long id);
}
