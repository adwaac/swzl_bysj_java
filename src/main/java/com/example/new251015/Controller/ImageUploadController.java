package com.example.new251015.Controller;

import com.example.new251015.Util.JImageHashUtil;
import com.example.new251015.Util.TencentCosUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
public class ImageUploadController {

    @Autowired
    private TencentCosUtil cosUtil;
    @Autowired
    private JImageHashUtil jImageHashUtil;

    // 从配置文件注入最大上传大小（用于提示）
    @Value("${tencent.upload.max-size}")
    private String maxSize;

    /**
     * 上传图片接口（用于丢失物品图片上传）
     */
    @PostMapping("/api/upload/lost-item")
    public ResponseEntity<Map<String, Object>> uploadLostItemImage(
            @RequestParam("file") MultipartFile file) throws IOException {

        Map<String, Object> result = new HashMap<>();
        try {
            String pHash = jImageHashUtil.calculatePHash(file.getInputStream());
            result.put("pHash", pHash);
            // 上传到COS的"lost-items/"文件夹下
            String imageUrl = cosUtil.uploadImage(file, "lost-items/");

            result.put("success", true);
            result.put("message", "上传成功");
            result.put("data", imageUrl); // 返回图片URL
            return ResponseEntity.ok(result);

        } catch (IOException e) {
            result.put("success", false);
            result.put("message", "上传失败：" + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }
}
