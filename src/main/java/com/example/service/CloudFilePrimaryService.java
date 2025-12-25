package com.example.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.entity.CloudFilePrimary;
import java.util.List;

public interface CloudFilePrimaryService extends IService<CloudFilePrimary> {

    /**
     * 根据 orgId 查询未被删除的文件
     */
    List<CloudFilePrimary> getActiveFilesByOrgId(Long orgId);

    /**
     * 根据文件后缀查询，按创建时间倒序
     */
    List<CloudFilePrimary> getFilesBySuffix(String suffix);

    /**
     * 查询所有图片类型文件 (file_type = 1)
     */
    List<CloudFilePrimary> getAllImages();
}