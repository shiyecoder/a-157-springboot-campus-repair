package com.campus.repair.controller;

import com.campus.repair.common.R;
import com.campus.repair.service.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

/**
 * 通用文件上传
 */
@RestController
@RequestMapping("/file")
public class FileController {

    @Autowired private FileService fileService;

    @PostMapping("/upload")
    public R<?> upload(@RequestParam("file") MultipartFile file) {
        String url = fileService.upload(file);
        Map<String, String> r = new HashMap<>();
        r.put("url", url);
        r.put("name", file.getOriginalFilename());
        return R.ok(r);
    }
}
