import com.example.entity.CloudFilePrimary;

/**
 * 测试类
 * @author zhongweisheng
 * @since 2025/12/25 13:52
 **/
public class MainTest {


    public static void main(String[] args) {


        // 1. 新增文件
        CloudFilePrimary file = new CloudFilePrimary();
        file.setOrgId(1001L);
        file.setFileName("测试文件.pdf");
        file.setFileSize(1024 * 1024); // 1MB
        file.setFileType(CloudFilePrimary.FileType.FILE.getCode());
        file.setFileSuffix("pdf");
        file.setFileUrl("{\"url\": \"https://example.com/file.pdf\", \"expireTime\": \"2024-12-31 23:59:59\"}");
        file.setOssPlatform(CloudFilePrimary.OssPlatform.ALIYUN.getCode());
        file.setSourceFromApiKey("attachment");

    }
}
