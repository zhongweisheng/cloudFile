package com.example.test.oo;

import com.example.entity.CloudFilePrimary;
import com.example.entity.KnowledgeBasePrimary;
import com.example.service.CloudFilePrimaryService;
import com.example.service.IKnowledgeBasePrimaryService;
import net.minidev.json.JSONValue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
class CloudFilePrimaryServiceTest {

    @Autowired
    private CloudFilePrimaryService fileService;

    @Autowired
    private IKnowledgeBasePrimaryService iKnowledgeBasePrimaryService;

    @Test
    void testGetById() {
        CloudFilePrimary file = fileService.getById(1L);
        System.out.println("查询单个文件: " + file);
        assert file != null;


        KnowledgeBasePrimary knowledgeBasePrimary = iKnowledgeBasePrimaryService.getById(1);
        System.out.println(JSONValue.toJSONString(knowledgeBasePrimary));
    }

//    @Test
//    void testGetActiveFilesByOrgId() {
//        List<CloudFilePrimary> files = fileService.getActiveFilesByOrgId(1001L);
//        System.out.println("Org 1001 的文件数量: " + files.size());
//        assert !files.isEmpty();
//    }

    @Test
    void testGetFilesBySuffix() {
        List<CloudFilePrimary> files = fileService.getFilesBySuffix("jpg");
        System.out.println("JPG 文件数量: " + files.size());
        assert !files.isEmpty();
    }

//    @Test
//    void testGetAllImages() {
//        List<CloudFilePrimary> images = fileService.getAllImages();
//        System.out.println("图片文件数量: " + images.size());
//        assert !images.isEmpty();
//    }

//    @Test
//    void testPage() {
//        // 测试分页查询
//        List<CloudFilePrimary> page = fileService.page(
//            new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(1, 5)
//        ).getRecords();
//        System.out.println("第一页数据: " + page.size() + " 条");
//        assert page.size() <= 5;
//    }
}