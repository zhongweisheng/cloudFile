package com.example.dto;

import lombok.Data;

@Data
public class KnowledgeQueryDTO {
    private Long orgId;
    private String keyword;
    private Long parentId;
    private Boolean isFolder;
    private Long departmentId;
    private Boolean includeDeleted;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}