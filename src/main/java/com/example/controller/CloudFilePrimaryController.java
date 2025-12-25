//package com.example.controller;
//
//import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
//import com.baomidou.mybatisplus.core.metadata.IPage;
//import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
//import com.example.common.R;
//import com.example.entity.CloudFilePrimary;
//import com.example.service.CloudFilePrimaryService;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
//import io.swagger.annotations.ApiParam;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.*;
//
//import java.time.LocalDateTime;
//import java.util.List;
//
///**
// * 云文件管理控制器
// */
//@RestController
//@RequestMapping("/api/cloud-file")
//@Api(tags = "云文件管理")
//public class CloudFilePrimaryController {
//
//    @Autowired
//    private CloudFilePrimaryService cloudFilePrimaryService;
//
//    @ApiOperation("根据ID查询文件")
//    @GetMapping("/{id}")
//    public R<CloudFilePrimary> getById(@PathVariable Long id) {
//        CloudFilePrimary file = cloudFilePrimaryService.getById(id);
//        if (file == null) {
//            return R.error("文件不存在");
//        }
//        return R.ok(file);
//    }
//
//    @ApiOperation("分页查询文件列表")
//    @GetMapping("/page")
//    public R<IPage<CloudFilePrimary>> page(
//            @RequestParam(defaultValue = "1") Integer current,
//            @RequestParam(defaultValue = "10") Integer size,
//            @RequestParam(required = false) Long orgId,
//            @RequestParam(required = false) Integer fileType,
//            @RequestParam(required = false) Integer ossPlatform) {
//
//        Page<CloudFilePrimary> page = new Page<>(current, size);
//        LambdaQueryWrapper<CloudFilePrimary> wrapper = new LambdaQueryWrapper<>();
//
//        // 只查询未删除的数据
//        wrapper.eq(CloudFilePrimary::getDeletedFlag, CloudFilePrimary.DeletedFlag.NOT_DELETED.getCode());
//
//        if (orgId != null) {
//            wrapper.eq(CloudFilePrimary::getOrgId, orgId);
//        }
//        if (fileType != null) {
//            wrapper.eq(CloudFilePrimary::getFileType, fileType);
//        }
//        if (ossPlatform != null) {
//            wrapper.eq(CloudFilePrimary::getOssPlatform, ossPlatform);
//        }
//
//        wrapper.orderByDesc(CloudFilePrimary::getCreateTime);
//
//        IPage<CloudFilePrimary> result = cloudFilePrimaryService.page(page, wrapper);
//        return R.ok(result);
//    }
//
//    @ApiOperation("新增文件")
//    @PostMapping
//    public R<CloudFilePrimary> saveFile(@RequestBody CloudFilePrimary cloudFilePrimary) {
//        // 设置默认值
//        cloudFilePrimary.setDeletedFlag(CloudFilePrimary.DeletedFlag.NOT_DELETED.getCode());
//
//        boolean success = cloudFilePrimaryService.save(cloudFilePrimary);
//        if (success) {
//            return R.ok(cloudFilePrimary);
//        }
//        return R.error("新增文件失败");
//    }
//
//    @ApiOperation("更新文件信息")
//    @PutMapping("/{id}")
//    public R<CloudFilePrimary> updateFile(@PathVariable Long id, @RequestBody CloudFilePrimary cloudFilePrimary) {
//        cloudFilePrimary.setId(id);
//        boolean success = cloudFilePrimaryService.updateById(cloudFilePrimary);
//        if (success) {
//            return R.ok(cloudFilePrimaryService.getById(id));
//        }
//        return R.error("更新文件失败");
//    }
//
//    @ApiOperation("逻辑删除文件")
//    @DeleteMapping("/{id}")
//    public R<Void> deleteFile(@PathVariable Long id) {
//        boolean success = cloudFilePrimaryService.logicDelete(id);
//        if (success) {
//            return R.ok("删除成功");
//        }
//        return R.error("删除失败");
//    }
//
//    @ApiOperation("批量删除文件")
//    @DeleteMapping("/batch")
//    public R<Void> batchDelete(@RequestBody List<Long> ids) {
//        boolean success = cloudFilePrimaryService.logicBatchDelete(ids);
//        if (success) {
//            return R.ok("批量删除成功");
//        }
//        return R.error("批量删除失败");
//    }
//
//    @ApiOperation("恢复已删除的文件")
//    @PostMapping("/recover/{id}")
//    public R<Void> recoverFile(@PathVariable Long id) {
//        boolean success = cloudFilePrimaryService.recoverFile(id);
//        if (success) {
//            return R.ok("恢复成功");
//        }
//        return R.error("恢复失败");
//    }
//
//    @ApiOperation("根据企业ID查询文件列表")
//    @GetMapping("/org/{orgId}")
//    public R<List<CloudFilePrimary>> getByOrgId(@PathVariable Long orgId) {
//        List<CloudFilePrimary> files = cloudFilePrimaryService.getFilesByOrgId(orgId);
//        return R.ok(files);
//    }
//
//    @ApiOperation("根据文件类型查询")
//    @GetMapping("/type/{fileType}")
//    public R<List<CloudFilePrimary>> getByFileType(@PathVariable Integer fileType) {
//        List<CloudFilePrimary> files = cloudFilePrimaryService.getFilesByType(fileType);
//        return R.ok(files);
//    }
//
//    @ApiOperation("统计企业文件信息")
//    @GetMapping("/statistics/{orgId}")
//    public R<Object> getStatistics(@PathVariable Long orgId) {
//        Long fileCount = cloudFilePrimaryService.countByOrgId(orgId);
//        Long totalSize = cloudFilePrimaryService.sumFileSizeByOrgId(orgId);
//
//        return R.ok()
//                .put("fileCount", fileCount)
//                .put("totalSize", totalSize)
//                .put("totalSizeMB", totalSize / 1024.0 / 1024.0);
//    }
//
//    @ApiOperation("条件查询文件")
//    @GetMapping("/query")
//    public R<List<CloudFilePrimary>> queryFiles(
//            @RequestParam(required = false) Long orgId,
//            @RequestParam(required = false) Integer fileType,
//            @RequestParam(required = false) Integer ossPlatform,
//            @RequestParam(required = false) String suffix,
//            @RequestParam(required = false) String startTime,
//            @RequestParam(required = false) String endTime) {
//
//        LocalDateTime start = startTime != null ? LocalDateTime.parse(startTime) : null;
//        LocalDateTime end = endTime != null ? LocalDateTime.parse(endTime) : null;
//
//        List<CloudFilePrimary> files = cloudFilePrimaryService.queryFiles(orgId, fileType, ossPlatform, suffix, start, end);
//        return R.ok(files);
//    }
//}