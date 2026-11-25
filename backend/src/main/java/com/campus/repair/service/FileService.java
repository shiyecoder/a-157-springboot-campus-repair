package com.campus.repair.service;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.campus.repair.common.BizException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 文件上传服务：保存到 D:/基于AI的校园智能报修系统/upload
 */
@Slf4j
@Service
public class FileService {

    @Value("${app.upload-dir}")
    private String baseDir;

    @PostConstruct
    public void init() {
        File f = new File(baseDir);
        if (!f.exists()) {
            boolean ok = f.mkdirs();
            log.info("创建上传目录 {} -> {}", baseDir, ok);
        }
    }

    /**
     * 保存文件，返回相对访问路径，例如 /uploads/2026/05/uuid.jpg
     */
    public String upload(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new BizException("文件为空");
        String original = file.getOriginalFilename();
        String ext = original != null && original.contains(".") ? original.substring(original.lastIndexOf(".")) : "";
        String monthDir = new SimpleDateFormat("yyyy/MM").format(new Date());
        File dir = new File(baseDir + File.separator + monthDir);
        if (!dir.exists()) dir.mkdirs();
        String name = IdUtil.fastSimpleUUID() + ext;
        File target = new File(dir, name);
        try {
            file.transferTo(target);
        } catch (IOException e) {
            throw new BizException("文件保存失败: " + e.getMessage());
        }
        return "/uploads/" + monthDir + "/" + name;
    }
}
