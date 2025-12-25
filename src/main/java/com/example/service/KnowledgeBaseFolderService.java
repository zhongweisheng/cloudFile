package com.example.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.common.Result;
import com.example.entity.CloudFilePrimary;
import com.example.entity.KnowledgeBasePrimary;
import com.example.mapper.CloudFilePrimaryMapper;
import com.example.mapper.KnowledgeBasePrimaryMapper;
import com.xhl.filelibapi.feign.knowledgelib.FolderFeign;
import com.xhl.filelibapi.pojo.param.folder.CreateFolderParam;
import com.xhl.filelibapi.pojo.param.folder.DeleteFolderParam;
import com.xhl.filelibapi.pojo.param.folder.MoveFolderParam;
import com.xhl.filelibapi.pojo.param.folder.RenameFolderParam;
import com.xhl.filelibapi.pojo.vo.FolderVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class KnowledgeBaseFolderService {

    @Autowired
    protected FolderFeign folderFeign;
    
    @Autowired
    private KnowledgeBasePrimaryMapper knowledgeMapper;
    
    @Autowired
    private CloudFilePrimaryMapper cloudFileMapper;
    
    /**
     * Create CRM folder - sync between Feign service and local DB
     */
    @Transactional(rollbackFor = Exception.class)
    public Result<KnowledgeBasePrimary> createCrmFolder(CreateFolderParam param, Long userId) {
        try {
            // 1. Call Feign service to create folder
            Result<FolderVO> feignResult = folderFeign.createCrmFolder(param);
            if (!feignResult.isSuccess()) {
                return Result.error(feignResult.getMessage());
            }
            
            // 2. Create local knowledge base record
            KnowledgeBasePrimary folder = new KnowledgeBasePrimary();
            folder.setOrgId(param.getOrgId());
            folder.setFileName(param.getName());
            folder.setIsFolder(true);
            folder.setParentId(param.getParentFolderId());
            folder.setSourceFromApiKey(param.getObjectApiKey());
            folder.setSourceFrom(param.getSourceSys());
            folder.setCreateUserId(userId);
            folder.setUpdateUserId(userId);
            
            // Set paths
            buildFolderPaths(folder, param.getParentFolderId());
            
            knowledgeMapper.insert(folder);
            
            // 3. Update logicIdentity with id for folders
            folder.setLogicIdentity(folder.getId().toString());
            knowledgeMapper.updateById(folder);
            
            return Result.success(folder);
            
        } catch (Exception e) {
            log.error("Failed to create CRM folder", e);
            return Result.error("Failed to create folder: " + e.getMessage());
        }
    }
    
    /**
     * Rename folder - sync with Feign
     */
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> renameFolder(RenameFolderParam param, Long userId) {
        try {
            // 1. Update local DB first
            KnowledgeBasePrimary folder = knowledgeMapper.selectById(param.getFolderId());
            if (folder == null || folder.getDeletedFlag() == 1) {
                return Result.notFound();
            }
            
            String oldName = folder.getFileName();
            folder.setFileName(param.getNewName());
            folder.setUpdateUserId(userId);
            folder.setUpdateTime(LocalDateTime.now());
            
            // Update paths for all children
            updateFolderPaths(folder, oldName, param.getNewName());
            
            knowledgeMapper.updateById(folder);
            
            // 2. Call Feign service
            Result<FolderVO> feignResult = folderFeign.renameFolder(param);
            if (!feignResult.isSuccess()) {
                throw new RuntimeException("Feign rename failed: " + feignResult.getMessage());
            }
            
            return Result.success();
            
        } catch (Exception e) {
            log.error("Failed to rename folder", e);
            throw new RuntimeException(e);
        }
    }
    
    /**
     * Move folder - sync with Feign
     */
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> moveFolder(MoveFolderParam param, Long userId) {
        try {
            // 1. Validate target folder exists
            KnowledgeBasePrimary targetFolder = knowledgeMapper.selectById(param.getTargetParentId());
            if (targetFolder == null || targetFolder.getDeletedFlag() == 1) {
                return Result.error("Target folder not found");
            }
            
            // 2. Update local DB
            KnowledgeBasePrimary folder = knowledgeMapper.selectById(param.getFolderId());
            if (folder == null || folder.getDeletedFlag() == 1) {
                return Result.notFound();
            }
            
            folder.setParentId(param.getTargetParentId());
            folder.setUpdateUserId(userId);
            folder.setUpdateTime(LocalDateTime.now());
            
            // Update paths
            buildFolderPaths(folder, param.getTargetParentId());
            
            knowledgeMapper.updateById(folder);
            
            // 3. Call Feign service
            Result<Long> feignResult = folderFeign.moveFolder(param);
            if (!feignResult.isSuccess()) {
                throw new RuntimeException("Feign move failed: " + feignResult.getMessage());
            }
            
            return Result.success();
            
        } catch (Exception e) {
            log.error("Failed to move folder", e);
            throw new RuntimeException(e);
        }
    }
    
    /**
     * Delete folder - only if referCnt=0 and empty
     */
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> deleteFolder(DeleteFolderParam param, Long userId) {
        try {
            // 1. Validate deletable
            KnowledgeBasePrimary folder = knowledgeMapper.selectById(param.getFolderId());
            if (folder == null || folder.getDeletedFlag() == 1) {
                return Result.notFound();
            }
            
            // Check reference count
            if (!folder.getIsFolder() && folder.getReferCnt() > 0) {
                return Result.error("Cannot delete file with active references");
            }
            
            // Check if folder is empty
            if (folder.getIsFolder()) {
                Long childCount = knowledgeMapper.countFilesInFolder(folder.getId(), 0);
                if (childCount > 0) {
                    return Result.error("Cannot delete non-empty folder");
                }
            }
            
            // 2. Soft delete local DB
            folder.setDeletedFlag(1);
            folder.setUpdateUserId(userId);
            folder.setUpdateTime(LocalDateTime.now());
            knowledgeMapper.updateById(folder);
            
            // 3. Call Feign service
            Result<Long> feignResult = folderFeign.deleteFolder(param);
            if (!feignResult.isSuccess()) {
                throw new RuntimeException("Feign delete failed: " + feignResult.getMessage());
            }
            
            return Result.success();
            
        } catch (Exception e) {
            log.error("Failed to delete folder", e);
            throw new RuntimeException(e);
        }
    }
    
    /**
     * List instance-based folders - sync from Feign to local DB
     */
    public Result<List<KnowledgeBasePrimary>> listInstanceBasedFolder(String sourceSys, Long orgId, 
                                                                     String apiKey, Long instanceId) {
        try {
            // 1. Get from Feign
            Result<List<FolderVO>> feignResult = folderFeign.listInstanceBasedFolder(
                sourceSys, orgId, apiKey, instanceId);
            
            if (!(feignResult.isSuccess() )) {
                return Result.error(feignResult.getMessage());
            }
            
            // 2. Sync to local DB (upsert)
            List<KnowledgeBasePrimary> syncedFolders = syncFoldersFromFeign(
                feignResult.getData(), orgId, sourceSys, apiKey, instanceId);
            
            return Result.success(syncedFolders);
            
        } catch (Exception e) {
            log.error("Failed to list instance folders", e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * Create file with cloud storage reference
     */
    @Transactional(rollbackFor = Exception.class)
    public Result<KnowledgeBasePrimary> createFileWithCloudStorage(KnowledgeBasePrimary file, 
                                                                   CloudFilePrimary cloudFile) {
        try {
            // 1. Save cloud file first
            cloudFileMapper.insert(cloudFile);
            
            // 2. Link to knowledge base
            file.setCloudFileId(cloudFile.getId());
            file.setIsFolder(false);
            file.setVersion(1);
            file.setLatest(1);
            file.setReferCnt(0);
            file.setDeletedFlag(0);
            
            if (file.getLogicIdentity() == null) {
                file.setLogicIdentity(UUID.randomUUID().toString());
            }
            
            knowledgeMapper.insert(file);
            
            return Result.success(file);
            
        } catch (Exception e) {
            log.error("Failed to create file with cloud storage", e);
            throw new RuntimeException(e);
        }
    }
    
    /**
     * Get file with cloud file details
     */
    public Result<KnowledgeBasePrimary> getFileWithDetails(Long id) {
        KnowledgeBasePrimary file = knowledgeMapper.selectById(id);
        if (file == null || file.getDeletedFlag() == 1) {
            return Result.notFound();
        }
        
        if (file.getCloudFileId() != null) {
            CloudFilePrimary cloudFile = cloudFileMapper.selectById(file.getCloudFileId());
            file.setCloudFile(cloudFile);
        }
        
        return Result.success(file);
    }
    
    // ==================== Helper Methods ====================
    
    private void buildFolderPaths(KnowledgeBasePrimary folder, Long parentId) {
        if (parentId == null || parentId <= 0) {
            folder.setAbsolutePath("/" + folder.getFileName());
            folder.setRelativePath("/" + folder.getFileName());
        } else {
            KnowledgeBasePrimary parent = knowledgeMapper.selectById(parentId);
            if (parent != null) {
                folder.setAbsolutePath(parent.getAbsolutePath() + "/" + folder.getFileName());
                folder.setRelativePath(parent.getRelativePath() + "/" + folder.getFileName());
            }
        }
    }
    
    private void updateFolderPaths(KnowledgeBasePrimary folder, String oldName, String newName) {
        // Update current folder paths
        folder.setAbsolutePath(folder.getAbsolutePath().replaceLast(oldName, newName));
        folder.setRelativePath(folder.getRelativePath().replaceLast(oldName, newName));
        
        // Update all children's paths recursively
        updateChildrenPaths(folder.getId(), oldName, newName);
    }
    
    private void updateChildrenPaths(Long parentId, String oldName, String newName) {
        List<KnowledgeBasePrimary> children = knowledgeMapper.selectList(
            new LambdaQueryWrapper<KnowledgeBasePrimary>()
                .eq(KnowledgeBasePrimary::getParentId, parentId)
                .eq(KnowledgeBasePrimary::getDeletedFlag, 0)
        );
        
        for (KnowledgeBasePrimary child : children) {
            child.setAbsolutePath(child.getAbsolutePath().replaceFirst(oldName, newName));
            child.setRelativePath(child.getRelativePath().replaceFirst(oldName, newName));
            knowledgeMapper.updateById(child);
            
            // Recursively update grandchildren
            updateChildrenPaths(child.getId(), oldName, newName);
        }
    }
    
    private List<KnowledgeBasePrimary> syncFoldersFromFeign(List<FolderVO> feignFolders, 
                                                            Long orgId, String sourceSys, 
                                                            String apiKey, Long instanceId) {
        List<KnowledgeBasePrimary> syncedList = new ArrayList<>();
        
        for (FolderVO feignFolder : feignFolders) {
            // Check if exists
            KnowledgeBasePrimary existing = knowledgeMapper.selectOne(
                new LambdaQueryWrapper<KnowledgeBasePrimary>()
                    .eq(KnowledgeBasePrimary::getOrgId, orgId)
                    .eq(KnowledgeBasePrimary::getFileName, feignFolder.getName())
                    .eq(KnowledgeBasePrimary::getIsFolder, true)
                    .eq(KnowledgeBasePrimary::getDeletedFlag, 0)
            );
            
            if (existing == null) {
                // Create new
                KnowledgeBasePrimary newFolder = new KnowledgeBasePrimary();
                newFolder.setOrgId(orgId);
                newFolder.setFileName(feignFolder.getName());
                newFolder.setIsFolder(true);
                newFolder.setParentId(feignFolder.getParentFolderId());
                newFolder.setSourceFromApiKey(apiKey);
                newFolder.setSourceFrom(sourceSys);
                newFolder.setAbsolutePath(feignFolder.getPath());
                newFolder.setRelativePath(feignFolder.getPath());
                newFolder.setLogicIdentity(feignFolder.getFolderId().toString());
                
                knowledgeMapper.insert(newFolder);
                syncedList.add(newFolder);
            } else {
                syncedList.add(existing);
            }
        }
        
        return syncedList;
    }
}