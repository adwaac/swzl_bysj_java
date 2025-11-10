package com.example.new251015.Util;
import com.qcloud.cos.COSClient;
import com.qcloud.cos.ClientConfig;
import com.qcloud.cos.auth.BasicCOSCredentials;
import com.qcloud.cos.auth.COSCredentials;
import com.qcloud.cos.model.ObjectMetadata;
import com.qcloud.cos.model.PutObjectRequest;
import com.qcloud.cos.region.Region;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;


import java.io.IOException;
import java.util.UUID;

@Component
public class TencentCosUtil {

    // 从配置文件注入参数
    @Value("${tencent.cos.secret-id}")
    private String secretId;
    @Value("${tencent.cos.secret-key}")
    private String secretKey;
    @Value("${tencent.cos.bucket-name}")
    private String bucketName;
    @Value("${tencent.cos.region}")
    private String region;
    @Value("${tencent.cos.base-url}")
    private String baseUrl;

    private COSClient cosClient;

    // 初始化COS客户端（项目启动时执行）
    @PostConstruct
    public void init() {
        // 1. 初始化凭证
        COSCredentials credentials = new BasicCOSCredentials(secretId, secretKey);
        // 2. 配置地域
        ClientConfig clientConfig = new ClientConfig(new Region(region));
        // 3. 创建客户端
        cosClient = new COSClient(credentials, clientConfig);
    }

    /**
     * 上传图片到COS并返回访问URL
     * @param file 上传的图片文件
     * @param folder 存储文件夹（如："lost-items/"）
     * @return 图片访问URL
     */
    public String uploadImage(MultipartFile file, String folder) throws IOException {
        // 1. 校验文件是否为空
        if (file.isEmpty()) {
            throw new RuntimeException("上传文件不能为空");
        }

        // 2. 生成唯一文件名（避免重复）
        String originalFilename = file.getOriginalFilename();
        String fileSuffix = originalFilename.substring(originalFilename.lastIndexOf(".")); // 获取文件后缀（如.jpg）
        String fileName = folder + UUID.randomUUID().toString() + fileSuffix; // 最终路径：folder/唯一ID.后缀

        // 3. 设置文件元数据（Content-Type等）
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentLength(file.getSize());
        metadata.setContentType(file.getContentType()); // 自动识别文件类型（如image/jpeg）

        // 4. 上传文件到COS
        PutObjectRequest putObjectRequest = new PutObjectRequest(
                bucketName,
                fileName,
                file.getInputStream(),
                metadata
        );
        cosClient.putObject(putObjectRequest);

        // 5. 拼接并返回访问URL
        return baseUrl + fileName;
    }

    // 关闭客户端（项目关闭时执行）
    public void close() {
        if (cosClient != null) {
            cosClient.shutdown();
        }
    }
}
