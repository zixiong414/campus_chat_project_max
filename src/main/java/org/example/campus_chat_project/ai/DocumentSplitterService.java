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

    /**
     * 递归切分文档：块大小200字符，重叠20字符，实训标准参数
     */
    public List<TextSegment> splitDocument(Document document){
        DocumentSplitter splitter = DocumentSplitters.recursive(200,20);
        return splitter.split(document);
    }
}
