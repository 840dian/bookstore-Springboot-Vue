package com.imooc.mall.controller;

import com.imooc.mall.utils.ResultInfo;
import com.imooc.mall.utils.ResultInfoUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class FileUploadController {

    @Value("${file.upload.path}")
    private String uploadPath;

    /** 文件上传 */
    @PostMapping("/upload")
    public ResultInfo<Map<String, String>> uploadFile(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        if (file.isEmpty()) {
            return ResultInfoUtil.buildError(400, "文件不能为空", request.getServletPath());
        }

        try {
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String filename = UUID.randomUUID().toString().replace("-", "") + extension;
            
            File dest = new File(uploadDir, filename);
            file.transferTo(dest);

            Map<String, String> result = new HashMap<>();
            result.put("filename", filename);
            result.put("url", "/uploads/" + filename);
            
            return ResultInfoUtil.buildSuccess(request.getServletPath(), result);
        } catch (IOException e) {
            return ResultInfoUtil.buildError(500, "文件上传失败: " + e.getMessage(), request.getServletPath());
        }
    }
}

