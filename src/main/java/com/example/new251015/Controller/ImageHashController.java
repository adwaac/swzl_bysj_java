package com.example.new251015.Controller;

import com.example.new251015.Util.JImageHashUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/image")
public class ImageHashController {

    @Autowired
    private JImageHashUtil jImageHashUtil;

    /**
     * 上传图片计算 pHash
     */
    @PostMapping("/phash")
    public ResponseEntity<Map<String, Object>> getPHash(@RequestParam("file") MultipartFile file) throws IOException {
        String pHash = jImageHashUtil.calculatePHash(file.getInputStream());
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("pHash", pHash);
        return ResponseEntity.ok(result);
    }

    /**
     * 比较两张图片的相似度
     */
    @PostMapping("/similarity")
    public ResponseEntity<Map<String, Object>> checkSimilarity(
            @RequestParam("file1") MultipartFile file1,
            @RequestParam("file2") MultipartFile file2) throws IOException {

        String pHash1 = jImageHashUtil.calculatePHash(file1.getInputStream());
        String pHash2 = jImageHashUtil.calculatePHash(file2.getInputStream());
        int hammingDistance = jImageHashUtil.comparePHash(pHash1, pHash2);
        double similarity = 100.0 - (hammingDistance * 100.0 / 64); // 简单转换为百分比

        Map<String, Object> result = new HashMap<>();
        result.put("hammingDistance", hammingDistance);
        result.put("similarity", String.format("%.2f%%", similarity));
        result.put("suggestion", hammingDistance <= 10 ? "高度相似" : "不相似");
        return ResponseEntity.ok(result);
    }
}
