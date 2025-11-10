package com.example.new251015.Util;

import dev.brachtendorf.jimagehash.hashAlgorithms.PerceptiveHash;
import dev.brachtendorf.jimagehash.hashAlgorithms.HashingAlgorithm;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.net.URL;

@Component
public class JImageHashUtil {

    // 初始化 pHash 算法（64位哈希值）
    private final HashingAlgorithm pHash = new PerceptiveHash(64);

    /**
     * 计算图片的 pHash 值
     * @param imageSource 图片来源（File/URL/InputStream）
     * @return 64位 pHash 值（字符串形式）
     */
    public String calculatePHash(Object imageSource) throws IOException {
        BufferedImage image = getBufferedImage(imageSource);
        // 计算哈希值（返回 long 类型，转为16进制字符串存储）
        BigInteger hashValue = pHash.hash(image).getHashValue();
        return hashValue.toString(16);
    }

    /**
     * 比较两个 pHash 值的汉明距离
     * @param pHash1 第一个哈希值（16进制字符串）
     * @param pHash2 第二个哈希值（16进制字符串）
     * @return 汉明距离（0-64，值越小越相似）
     */
    public int comparePHash(String pHash1, String pHash2) {
        if (pHash1 == null || pHash2 == null) {
            throw new IllegalArgumentException("pHash 值不能为空");
        }
        // 将16进制字符串转为 long 类型
        BigInteger hash1 = new BigInteger(pHash1, 16);
        BigInteger hash2 = new BigInteger(pHash2, 16);
        // 计算异或结果（BigInteger 类型）
        BigInteger xorResult = hash1.xor(hash2);
        // 统计异或结果中 1 的个数（汉明距离）
        return xorResult.bitCount();
    }

    /**
     * 从不同来源获取 BufferedImage
     */
    private BufferedImage getBufferedImage(Object source) throws IOException {
        if (source instanceof File) {
            return ImageIO.read((File) source);
        } else if (source instanceof URL) {
            return ImageIO.read((URL) source);
        } else if (source instanceof InputStream) {
            return ImageIO.read((InputStream) source);
        } else {
            throw new IllegalArgumentException("不支持的图片来源类型：" + source.getClass());
        }
    }
}