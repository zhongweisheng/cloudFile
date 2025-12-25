package com.example.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 云文件主表实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("t_cloud_file_primary")
public class CloudFilePrimary implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键 id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 企业 id
     */
    @TableField("org_id")
    private Long orgId;

    /**
     * 文件名称 [在最底层的表中, 文件名称是可以不存储的, 这里只是为了维护方便而冗余]
     */
    @TableField("file_name")
    private String fileName;

    /**
     * 文件大小, 字节
     */
    @TableField("file_size")
    private Integer fileSize;

    /**
     * 文件类型，1-文件，2-图片
     */
    @TableField("file_type")
    private Integer fileType;

    /**
     * 文件后缀
     */
    @TableField("file_suffix")
    private String fileSuffix;

    /**
     * 文件的地址 JSON
     * 腾讯/阿里云 可能存在连接过期重新生成
     */
    @TableField("file_url")
    private String fileUrl;

    /**
     * 文件存储平台, 1-腾讯云, 2-七牛云, 3-阿里云
     */
    @TableField("oss_platform")
    private Integer ossPlatform;

    /**
     * 文件来源. 商机, 附件, 触点等
     */
    @TableField("source_from_api_key")
    private String sourceFromApiKey;

    /**
     * 是否被删除, 0-未删除, 1-已删除
     */
    @TableField("deleted_flag")
    @TableLogic(value = "0", delval = "1")
    private Integer deletedFlag;

    /**
     * 创建人, 默认值 -1 即系统创建, 只用于溯源
     */
    @TableField(value = "create_user_id", fill = FieldFill.INSERT)
    private Long createUserId;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 枚举类 - 文件类型
     */
    public enum FileType {
        FILE(1, "文件"),
        IMAGE(2, "图片");

        private final Integer code;
        private final String desc;

        FileType(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }

        public Integer getCode() {
            return code;
        }

        public String getDesc() {
            return desc;
        }
    }

    /**
     * 枚举类 - 存储平台
     */
    public enum OssPlatform {
        TENCENT(1, "腾讯云"),
        QINIU(2, "七牛云"),
        ALIYUN(3, "阿里云");

        private final Integer code;
        private final String desc;

        OssPlatform(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }

        public Integer getCode() {
            return code;
        }

        public String getDesc() {
            return desc;
        }
    }

    /**
     * 枚举类 - 删除状态
     */
    public enum DeletedFlag {
        NOT_DELETED(0, "未删除"),
        DELETED(1, "已删除");

        private final Integer code;
        private final String desc;

        DeletedFlag(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }

        public Integer getCode() {
            return code;
        }

        public String getDesc() {
            return desc;
        }
    }
}