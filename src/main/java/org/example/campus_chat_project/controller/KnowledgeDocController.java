package org.example.campus_chat_project.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.example.campus_chat_project.common.BusinessException;
import org.example.campus_chat_project.common.Constants;
import org.example.campus_chat_project.common.Result;
import org.example.campus_chat_project.common.ResultCode;
import org.example.campus_chat_project.dto.KnowledgeDocQueryDTO;
import org.example.campus_chat_project.interceptor.AuthInterceptor;
import org.example.campus_chat_project.service.KnowledgeDocService;
import org.example.campus_chat_project.vo.KnowledgeDocVO;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/knowledge-doc")
@RequiredArgsConstructor
public class KnowledgeDocController {

    private final KnowledgeDocService knowledgeDocService;

    /** 上传知识库文档（仅支持 txt，仅管理员） */
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file,
                                 HttpServletRequest request) {
        checkAdmin(request);
        Long userId = (Long) request.getAttribute(AuthInterceptor.REQUEST_ATTR_USER_ID);
        knowledgeDocService.upload(file, userId);
        return Result.successMsg("上传成功");
    }

    /** 分页查询文档列表（所有登录用户可见） */
    @GetMapping("/list")
    public Result<Page<KnowledgeDocVO>> list(KnowledgeDocQueryDTO query) {
        return Result.success(knowledgeDocService.list(query));
    }

    /** 删除文档（仅管理员） */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        checkAdmin(request);
        knowledgeDocService.delete(id);
        return Result.success();
    }

    /** 校验当前用户是否为管理员 */
    private void checkAdmin(HttpServletRequest request) {
        String role = (String) request.getAttribute(AuthInterceptor.REQUEST_ATTR_USER_ROLE);
        if (!Constants.ROLE_ADMIN.equals(role)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
    }
}