package com.example.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.entity.KnowledgeBasePrimary;

import java.util.UUID;

public interface IKnowledgeBasePrimaryService extends IService<KnowledgeBasePrimary> {

    /**
     * Create file/folder with version control
     */
    boolean createKnowledgeItem(KnowledgeBasePrimary entity);

    /**
     * Update file (creates new version)
     */
    boolean updateFile(KnowledgeBasePrimary entity);

    /**
     * Soft delete (only if referCnt == 0)
     */
    boolean safeDelete(Long id, Long userId);

    /**
     * Query with pagination
     */
    IPage<KnowledgeBasePrimary> queryPage(Page<?> page, Long orgId, String keyword, Boolean includeDeleted);

    /**
     * Get version history
     */
    IPage<KnowledgeBasePrimary> getVersionHistory(Page<?> page, String logicIdentity);

    /**
     * Create folder
     */
    Long createFolder(Long orgId, String folderName, Long parentId, Long userId);
}