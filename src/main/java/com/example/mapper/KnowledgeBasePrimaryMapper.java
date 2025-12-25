package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.entity.KnowledgeBasePrimary;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface KnowledgeBasePrimaryMapper extends BaseMapper<KnowledgeBasePrimary> {

    // Custom query with pagination and keyword search
    IPage<KnowledgeBasePrimary> selectPageWithCondition(Page<?> page, 
                                                       @Param("orgId") Long orgId, 
                                                       @Param("keyword") String keyword,
                                                       @Param("deletedFlag") Integer deletedFlag);

    // Query by logic_identity ordered by version desc
    IPage<KnowledgeBasePrimary> selectVersionHistory(Page<?> page, 
                                                     @Param("logicIdentity") String logicIdentity);

    // Count files in a folder
    Long countFilesInFolder(@Param("parentId") Long parentId, 
                            @Param("deletedFlag") Integer deletedFlag);

    // Find duplicate files by digest
    KnowledgeBasePrimary findByFileDigest(@Param("fileDigest") String fileDigest, 
                                          @Param("orgId") Long orgId);
}