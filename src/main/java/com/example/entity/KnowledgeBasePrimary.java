package com.example.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@TableName("t_knowledge_base_primary")
public class KnowledgeBasePrimary {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orgId;

    private String fileName;

    private Long cloudFileId;

    private String sourceFromApiKey;

    private String sourceFrom;

    private Boolean isFolder;

    private String fileType;

    private Long parentId;

    private String fileDigest;

    private Integer referCnt;

    private String logicIdentity;

    private Integer version;

    private Integer latest;

    private String relativePath;

    private String absolutePath;

    private Long departmentId;

    @TableField(fill = FieldFill.INSERT)
    private Long createUserId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    private Integer deletedFlag;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Long updateUserId;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}