package com.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.entity.CloudFilePrimary;
import com.example.mapper.CloudFilePrimaryMapper;
import com.example.service.CloudFilePrimaryService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CloudFilePrimaryServiceImpl extends ServiceImpl<CloudFilePrimaryMapper, CloudFilePrimary>
        implements CloudFilePrimaryService {

    @Override
    public List<CloudFilePrimary> getActiveFilesByOrgId(Long orgId) {
        return baseMapper.selectActiveFilesByOrgId(orgId);
    }

    @Override
    public List<CloudFilePrimary> getFilesBySuffix(String suffix) {
        return baseMapper.selectByFileSuffix(suffix);
    }

    @Override
    public List<CloudFilePrimary> getAllImages() {
        QueryWrapper<CloudFilePrimary> wrapper = new QueryWrapper<>();
        wrapper.eq("file_type", 1)  // 假设 1 代表图片
                .eq("deleted_flag", 0)
                .orderByDesc("create_time");
        return list(wrapper);
    }
}