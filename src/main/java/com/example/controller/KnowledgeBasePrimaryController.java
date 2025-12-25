package com.example.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.Result;
import com.example.entity.KnowledgeBasePrimary;
import com.example.service.IKnowledgeBasePrimaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/knowledge-base")
public class KnowledgeBasePrimaryController {

    @Autowired
    private IKnowledgeBasePrimaryService knowledgeBaseService;

    // Create file/folder
    @PostMapping
    public Result create(@RequestBody KnowledgeBasePrimary entity) {
        boolean result = knowledgeBaseService.createKnowledgeItem(entity);
        return result ? Result.success() : Result.error();
    }

    // Update file
    @PutMapping("/file")
    public Result updateFile(@RequestBody KnowledgeBasePrimary entity) {
        boolean result = knowledgeBaseService.updateFile(entity);
        return result ? Result.success() : Result.error();
    }

    // Delete (soft delete)
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id, @RequestParam Long userId) {
        try {
            boolean result = knowledgeBaseService.safeDelete(id, userId);
            return result ? Result.success() : Result.error();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    // Get by id
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        KnowledgeBasePrimary entity = knowledgeBaseService.getById(id);
        return Result.success(entity);
    }

    // Page query
    @GetMapping("/page")
    public Result page(@RequestParam(defaultValue = "1") Integer current,
                       @RequestParam(defaultValue = "10") Integer size,
                       @RequestParam Long orgId,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(defaultValue = "false") Boolean includeDeleted) {
        Page<KnowledgeBasePrimary> page = new Page<>(current, size);
        IPage<KnowledgeBasePrimary> resultPage = knowledgeBaseService.queryPage(page, orgId, keyword, includeDeleted);
        return Result.success(resultPage);
    }

    // Version history
    @GetMapping("/version-history/{logicIdentity}")
    public Result versionHistory(@PathVariable String logicIdentity,
                                 @RequestParam(defaultValue = "1") Integer current,
                                 @RequestParam(defaultValue = "10") Integer size) {
        Page<KnowledgeBasePrimary> page = new Page<>(current, size);
        IPage<KnowledgeBasePrimary> resultPage = knowledgeBaseService.getVersionHistory(
            page, UUID.fromString(logicIdentity).toString());
        return Result.success(resultPage);
    }

    // Create folder
    @PostMapping("/folder")
    public Result createFolder(@RequestParam Long orgId,
                               @RequestParam String folderName,
                               @RequestParam(required = false) Long parentId,
                               @RequestParam Long userId) {
        try {
            Long folderId = knowledgeBaseService.createFolder(orgId, folderName, parentId, userId);
            return Result.success(folderId);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}