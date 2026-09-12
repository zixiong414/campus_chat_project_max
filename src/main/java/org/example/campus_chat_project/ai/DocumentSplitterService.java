package org.example.campus_chat_project.ai;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class DocumentSplitterService {

    /** 单个片段最大 200 字符，重叠 30 字符（适合校园条目式短文本） */
    private static final int CHUNK_SIZE = 200;
    private static final int CHUNK_OVERLAP = 30;

    private final DocumentSplitter splitter = DocumentSplitters.recursive(CHUNK_SIZE, CHUNK_OVERLAP);

    /**
     * 递归切分文档：chunk=200字符，overlap=30字符
     */
    public List<TextSegment> splitDocument(Document document) {
        List<TextSegment> segments = splitter.split(document);
        log.info("文档切片完成, 片段数={}", segments.size());
        return segments;
    }
}