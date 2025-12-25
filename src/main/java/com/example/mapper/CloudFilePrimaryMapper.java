package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.entity.CloudFilePrimary;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface CloudFilePrimaryMapper extends BaseMapper<CloudFilePrimary> {

    /**
     * 自定义查询：根据 orgId 查询未被删除的文件
     */
    @Select("SELECT * FROM t_cloud_file_primary WHERE org_id = #{orgId} AND deleted_flag = 0")
    List<CloudFilePrimary> selectActiveFilesByOrgId(Long orgId);

    /**
     * 自定义查询：根据文件后缀查询
     */
    @Select("SELECT * FROM t_cloud_file_primary WHERE file_suffix = #{suffix} ORDER BY create_time DESC")
    List<CloudFilePrimary> selectByFileSuffix(String suffix);
}