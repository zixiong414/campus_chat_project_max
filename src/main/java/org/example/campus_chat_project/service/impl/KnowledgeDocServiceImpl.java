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

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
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
        if (originalName == null) {
            throw new BusinessException("文件名不能为空");
        }
        String fileType = getFileType(originalName);
        if (!Constants.FILE_TYPE_TXT.equalsIgnoreCase(fileType)) {
            throw new BusinessException("仅支持 txt 格式文件");
        }

        byte[] fileBytes;
        try {
            fileBytes = file.getBytes();
        } catch (IOException e) {
            log.error("读取上传文件失败", e);
            throw new BusinessException("读取上传文件失败");
        }

        String filePath = saveFile(fileBytes, fileType);

        KnowledgeDoc doc = new KnowledgeDoc();
        doc.setDocName(originalName);
        doc.setFileType(fileType);
        doc.setFilePath(filePath);
        doc.setCreateUserId(userId);
        // status 走数据库默认值 1；createTime 由 MyMetaObjectHandler 自动填充
        knowledgeDocMapper.insert(doc);

        embedDocument(fileBytes, originalName, doc.getId());
        log.info("知识库文档上传并向量化成功，id={}, name={}", doc.getId(), originalName);
    }

    @Override
    public Page<KnowledgeDocVO> list(KnowledgeDocQueryDTO query) {
        LambdaQueryWrapper<KnowledgeDoc> wrapper = new LambdaQueryWrapper<>();
        // @TableLogic 会自动加 status=1，无需手动过滤
        wrapper.like(StringUtils.hasText(query.getDocName()), KnowledgeDoc::getDocName, query.getDocName())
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
        // @TableLogic 会自动把它转成 UPDATE knowledge_doc SET status=0 WHERE id=? AND status=1
        int rows = knowledgeDocMapper.deleteById(id);
        if (rows == 0) {
            throw new BusinessException(ResultCode.DOC_NOT_FOUND);
        }
        log.info("逻辑删除知识库文档，id={}", id);
    }

    private String getFileType(String fileName) {
        int dot = fileName.lastIndexOf('.');
        return dot < 0 ? "" : fileName.substring(dot + 1);
    }

    private String saveFile(byte[] bytes, String fileType) {
        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + fileType;
        File dir = new File(Constants.UPLOAD_DIR);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new BusinessException("创建上传目录失败");
        }
        File target = new File(dir, fileName);
        try {
            Files.write(target.toPath(), bytes);
        } catch (IOException e) {
            log.error("文件保存失败", e);
            throw new BusinessException("文件保存失败");
        }
        return Constants.UPLOAD_DIR + fileName;
    }

    private void embedDocument(byte[] fileBytes, String fileName, Long docId) {
        try {
            Document document = documentLoaderService.loadFromBytes(fileBytes, fileName);
            List<TextSegment> segments = documentSplitterService.splitDocument(document);
            if (segments.isEmpty()) {
                log.warn("切分片段为空，跳过向量化，docId={}", docId);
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