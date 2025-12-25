package com.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.entity.KnowledgeBasePrimary;
import com.example.mapper.KnowledgeBasePrimaryMapper;
import com.example.service.IKnowledgeBasePrimaryService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class KnowledgeBasePrimaryServiceImpl
        extends ServiceImpl<KnowledgeBasePrimaryMapper, KnowledgeBasePrimary>
        implements IKnowledgeBasePrimaryService {

    @Override
    @Transactional
    public boolean createKnowledgeItem(KnowledgeBasePrimary entity) {
        // Set default values
        entity.setReferCnt(0);
        entity.setVersion(1);
        entity.setLatest(1);
        entity.setDeletedFlag(0);

        // Generate logic identity for files
        if (!entity.getIsFolder() && entity.getLogicIdentity() == null) {
            entity.setLogicIdentity(UUID.randomUUID().toString());
        }

        // For folders, logicIdentity equals id
        if (entity.getIsFolder()) {
            // Will be set after insert
        }

        boolean result = save(entity);

        // For folders, update logicIdentity with id
        if (entity.getIsFolder() && result) {
            entity.setLogicIdentity(entity.getId().toString());
            updateById(entity);
        }

        return result;
    }

    @Override
    @Transactional
    public boolean updateFile(KnowledgeBasePrimary entity) {
        KnowledgeBasePrimary oldFile = getById(entity.getId());
        if (oldFile == null || oldFile.getDeletedFlag() == 1) {
            throw new RuntimeException("File not found");
        }

        // Create new version
        oldFile.setLatest(0);
        updateById(oldFile);

        // Copy properties to new version
        KnowledgeBasePrimary newVersion = new KnowledgeBasePrimary();
        BeanUtils.copyProperties(oldFile, newVersion);
        newVersion.setId(null);
        newVersion.setVersion(oldFile.getVersion() + 1);
        newVersion.setLatest(1);
        newVersion.setUpdateTime(LocalDateTime.now());
        newVersion.setUpdateUserId(entity.getUpdateUserId());

        // Update mutable fields
        newVersion.setFileName(entity.getFileName());
        newVersion.setCloudFileId(entity.getCloudFileId());
        newVersion.setFileDigest(entity.getFileDigest());

        return save(newVersion);
    }

    @Override
    @Transactional
    public boolean safeDelete(Long id, Long userId) {
        KnowledgeBasePrimary entity = getById(id);
        if (entity == null) {
            return false;
        }

        // Check if it's a file with references
        if (!entity.getIsFolder() && entity.getReferCnt() > 0) {
            throw new RuntimeException("Cannot delete file with active references");
        }

        // Check if folder has contents
        if (entity.getIsFolder()) {
            Long count = baseMapper.countFilesInFolder(id, 0);
            if (count > 0) {
                throw new RuntimeException("Cannot delete non-empty folder");
            }
        }

        // Soft delete
        LambdaUpdateWrapper<KnowledgeBasePrimary> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(KnowledgeBasePrimary::getId, id)
                .set(KnowledgeBasePrimary::getDeletedFlag, 1)
                .set(KnowledgeBasePrimary::getUpdateUserId, userId)
                .set(KnowledgeBasePrimary::getUpdateTime, LocalDateTime.now());

        return update(wrapper);
    }

    @Override
    public IPage<KnowledgeBasePrimary> queryPage(Page<?> page, Long orgId, String keyword, Boolean includeDeleted) {
        Integer deletedFlag = includeDeleted ? null : 0;
        return baseMapper.selectPageWithCondition(page, orgId, keyword, deletedFlag);
    }

    @Override
    public IPage<KnowledgeBasePrimary> getVersionHistory(Page<?> page, String logicIdentity) {
        return baseMapper.selectVersionHistory(page, logicIdentity);
    }

    @Override
    @Transactional
    public Long createFolder(Long orgId, String folderName, Long parentId, Long userId) {
        KnowledgeBasePrimary folder = new KnowledgeBasePrimary();
        folder.setOrgId(orgId);
        folder.setFileName(folderName);
        folder.setIsFolder(true);
        folder.setParentId(parentId);
        folder.setCreateUserId(userId);
        folder.setUpdateUserId(userId);

        // Build paths
        if (parentId != null && parentId > 0) {
            KnowledgeBasePrimary parent = getById(parentId);
            if (parent != null) {
                folder.setAbsolutePath(parent.getAbsolutePath() + "/" + folderName);
                folder.setRelativePath(parent.getRelativePath() + "/" + folderName);
            }
        } else {
            folder.setAbsolutePath("/" + folderName);
            folder.setRelativePath("/" + folderName);
        }

        save(folder);
        folder.setLogicIdentity(folder.getId().toString());
        updateById(folder);

        return folder.getId();
    }
}