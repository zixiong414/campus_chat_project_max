package org.example.campus_chat_project.ai;

import dev.langchain4j.data.document.Document;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

@Slf4j
@Service
public class DocumentLoaderService {

    /**
     * 根据文件类型自动识别并加载为 langchain4j Document
     * 支持 txt / pdf / docx
     */
    public Document loadDocument(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        if (fileName == null) {
            throw new RuntimeException("文件名不能为空");
        }
        String lowerName = fileName.toLowerCase();
        try {
            if (lowerName.endsWith(".txt")) {
                return loadTxt(file);
            } else if (lowerName.endsWith(".pdf")) {
                return loadPdf(file);
            } else if (lowerName.endsWith(".docx")) {
                return loadDocx(file);
            } else {
                throw new RuntimeException("不支持的文件类型: " + fileName);
            }
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("文档加载失败: {}", fileName, e);
            throw new RuntimeException("文档加载失败: " + fileName);
        }
    }

    /**
     * 读取 txt 文件
     */
    public Document loadTxt(MultipartFile file) {
        try {
            String content = new String(file.getBytes(), StandardCharsets.UTF_8);
            return Document.from(content);
        } catch (Exception e) {
            log.error("读取txt文档失败", e);
            throw new RuntimeException("读取txt文档失败");
        }
    }

    /**
     * 读取 PDF 文件，使用 Apache PDFBox 提取文本
     */
    public Document loadPdf(MultipartFile file) {
        try (InputStream is = file.getInputStream();
             PDDocument pdfDoc = PDDocument.load(is)) {
            PDFTextStripper stripper = new PDFTextStripper();
            String content = stripper.getText(pdfDoc);
            return Document.from(content);
        } catch (Exception e) {
            log.error("读取PDF文档失败", e);
            throw new RuntimeException("读取PDF文档失败");
        }
    }

    /**
     * 读取 DOCX 文件，使用 Apache POI 提取段落文本
     */
    public Document loadDocx(MultipartFile file) {
        try (InputStream is = file.getInputStream();
             XWPFDocument docx = new XWPFDocument(is)) {
            String content = docx.getParagraphs().stream()
                    .map(XWPFParagraph::getText)
                    .collect(Collectors.joining("\n"));
            return Document.from(content);
        } catch (Exception e) {
            log.error("读取DOCX文档失败", e);
            throw new RuntimeException("读取DOCX文档失败");
        }
    }
}
