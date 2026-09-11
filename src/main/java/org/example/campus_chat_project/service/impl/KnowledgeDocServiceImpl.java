package org.example.campus_chat_project.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.segment.TextSegment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.campus_chat_project.ai.DocumentLoaderService;
import org.example.campus_chat_project.ai.DocumentSplitterService;
import org.example.campus_chat_project.ai.VectorStoreService;
import org.example.campus_chat_project.common.BusinessException;
import org.example.campus_chat_project.common.Constants;
import org.example.campus_chat_project.common.ResultCode;
import org.example.campus_chat_project.dto.KnowledgeDocQueryDTO;
import org.example.campus_chat_project.entity.KnowledgeDoc;
import org.example.campus_chat_project.mapper.KnowledgeDocMapper;
import org.example.campus_chat_project.service.KnowledgeDocService;
import org.example.campus_chat_project.vo.KnowledgeDocVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeDocServiceImpl implements KnowledgeDocService {

    private final KnowledgeDocMapper knowledgeDocMapper;
    private final DocumentLoaderService documentLoaderService;
    private final DocumentSplitterService documentSplitterService;
    private final VectorStoreService vectorStoreService;

    @Override
    public void upload(MultipartFile file, Long userId) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "上传文件不能为空");
        }
        String originalName = file.getOriginalFilename();
        String fileType = getFileType(originalName);
        if (!isSupportedType(fileType)) {
            throw new BusinessException("仅支持 txt / pdf / docx 格式文件");
        }

        String filePath = saveFile(file, fileType);

        KnowledgeDoc doc = new KnowledgeDoc();
        doc.setDocName(originalName);
        doc.setFileType(fileType);
        doc.setFilePath(filePath);
        doc.setStatus(Constants.DOC_STATUS_NORMAL);
        doc.setCreateUserId(userId);
        knowledgeDocMapper.insert(doc);

        embedDocument(file, doc.getId(), doc.getDocName());
        log.info("知识库文档上传并向量化成功，id={}, name={}", doc.getId(), originalName);
    }

    @Override
    public Page<KnowledgeDocVO> list(KnowledgeDocQueryDTO query) {
        LambdaQueryWrapper<KnowledgeDoc> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(KnowledgeDoc::getStatus, Constants.DOC_STATUS_NORMAL)
                .like(StringUtils.hasText(query.getDocName()), KnowledgeDoc::getDocName, query.getDocName())
                .orderByDesc(KnowledgeDoc::getCreateTime);
        Page<KnowledgeDoc> page = knowledgeDocMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()), wrapper);

        Page<KnowledgeDocVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        List<KnowledgeDocVO> voList = page.getRecords().stream().map(d -> {
            KnowledgeDocVO vo = new KnowledgeDocVO();
            vo.setId(d.getId());
            vo.setDocName(d.getDocName());
            vo.setFilePath(d.getFilePath());
            vo.setStatus(d.getStatus());
            vo.setCreateUserId(d.getCreateUserId());
            vo.setCreateTime(d.getCreateTime());
            return vo;
        }).toList();
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public void delete(Long id) {
        KnowledgeDoc doc = knowledgeDocMapper.selectById(id);
        if (doc == null || doc.getStatus() == Constants.DOC_STATUS_DELETED) {
            throw new BusinessException("文档不存在");
        }
        doc.setStatus(Constants.DOC_STATUS_DELETED);
        knowledgeDocMapper.updateById(doc);
    }

    private boolean isSupportedType(String fileType) {
        return "txt".equalsIgnoreCase(fileType)
                || "pdf".equalsIgnoreCase(fileType)
                || "docx".equalsIgnoreCase(fileType);
    }

    private String getFileType(String fileName) {
        if (fileName == null) {
            return "";
        }
        int dot = fileName.lastIndexOf('.');
        return dot < 0 ? "" : fileName.substring(dot + 1);
    }

    private String saveFile(MultipartFile file, String fileType) {
        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + fileType;
        java.io.File dir = new java.io.File(Constants.UPLOAD_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        java.io.File target = new java.io.File(dir, fileName);
        try {
            file.transferTo(target.getAbsoluteFile());
        } catch (IOException e) {
            log.error("文件保存失败", e);
            throw new BusinessException("文件保存失败");
        }
        return Constants.UPLOAD_DIR + fileName;
    }

    /**
     * 使用 AI 包服务完成：文档加载 → 切片 → 向量化 → 写入 Chroma
     */
    private void embedDocument(MultipartFile file, Long docId, String docName) {
        try {
            Document document = documentLoaderService.loadDocument(file);
            String content = document.text();
            if (!StringUtils.hasText(content)) {
                log.warn("文档内容为空，跳过向量化，id={}", docId);
                return;
            }

            List<TextSegment> segments = documentSplitterService.splitDocument(document);
            if (segments.isEmpty()) {
                return;
            }

            vectorStoreService.embedAndStore(segments);
            log.info("文档向量化完成：docId={}, 片段数={}", docId, segments.size());
        } catch (Exception e) {
            log.error("文档向量化失败，docId={}", docId, e);
            throw new BusinessException("文档向量化失败");
        }
    }
}
