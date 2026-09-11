package org.example.campus_chat_project.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.campus_chat_project.common.BusinessException;
import org.example.campus_chat_project.common.Constants;
import org.example.campus_chat_project.dto.KnowledgeDocQueryDTO;
import org.example.campus_chat_project.entity.KnowledgeDoc;
import org.example.campus_chat_project.mapper.KnowledgeDocMapper;
import org.example.campus_chat_project.service.KnowledgeDocService;
import org.example.campus_chat_project.vo.KnowledgeDocVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeDocServiceImpl implements KnowledgeDocService {

    private final KnowledgeDocMapper knowledgeDocMapper;
    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore<TextSegment> embeddingStore;

    @Override
    public void upload(MultipartFile file, Long userId) {
        // 1. 参数校验
        if (file == null || file.isEmpty()) {
            throw new BusinessException(org.example.campus_chat_project.common.ResultCode.PARAM_ERROR.getCode(), "上传文件不能为空");
        }
        String originalName = file.getOriginalFilename();
        String fileType = getFileType(originalName);
        // 仅支持 txt
        if (!Constants.FILE_TYPE_TXT.equalsIgnoreCase(fileType)) {
            throw new BusinessException("仅支持上传 txt 格式文件");
        }

        // 2. 保存文件到本地
        String filePath = saveFile(file, fileType);

        // 3. 入库
        KnowledgeDoc doc = new KnowledgeDoc();
        doc.setDocName(originalName);
        doc.setFileType(fileType);
        doc.setFilePath(filePath);
        doc.setStatus(Constants.DOC_STATUS_NORMAL);
        doc.setCreateUserId(userId);
        knowledgeDocMapper.insert(doc);

        // 4. 向量化并写入 Chroma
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

    /* ------------------- 私有方法 ------------------- */

    /** 从文件名提取扩展名 */
    private String getFileType(String fileName) {
        if (fileName == null) {
            return "";
        }
        int dot = fileName.lastIndexOf('.');
        return dot < 0 ? "" : fileName.substring(dot + 1);
    }

    /** 保存文件到 upload 目录，返回相对路径 */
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

    /** 读取 txt 内容，切分为片段，嵌入并写入 Chroma */
    private void embedDocument(MultipartFile file, Long docId, String docName) {
        try {
            String content = new String(file.getBytes(), StandardCharsets.UTF_8);
            if (!StringUtils.hasText(content)) {
                log.warn("文档内容为空，跳过向量化，id={}", docId);
                return;
            }
            // 切分为文本片段（每段约 200 字，重叠 20 字）
            DocumentSplitter splitter = DocumentSplitters.recursive(200, 20);
            // 修复：split直接返回List<TextSegment>，不要再map(TextSegment::from)
            List<TextSegment> segments = splitter.split(Document.from(content));

            if (segments.isEmpty()) {
                return;
            }
            // 向量化
            var response = embeddingModel.embedAll(segments);
            List<Embedding> embeddings = response.content();
            // 写入 Chroma（以 docId 作为分组标识）
            embeddingStore.addAll(embeddings, segments);
            log.info("文档向量化完成：docId={}, 片段数={}", docId, segments.size());
        } catch (IOException e) {
            log.error("文档读取失败，无法向量化，docId={}", docId, e);
            throw new BusinessException("文档向量化失败");
        }
    }
}
