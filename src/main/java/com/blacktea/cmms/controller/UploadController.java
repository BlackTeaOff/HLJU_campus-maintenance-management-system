package com.blacktea.cmms.controller;

import com.blacktea.cmms.common.BusinessException;
import com.blacktea.cmms.common.Result;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/upload")
public class UploadController {

    // @RequestParam 在请求体里找键, 把对应的值放在参数里面
    @PostMapping("/image")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("上传失败");
        }

        if (file.getContentType() == null || !file.getContentType().startsWith("image/")) {
            return Result.error("图片格式必须为 jpg 或 png");
        }

        String originalFileName = file.getOriginalFilename();
        if (originalFileName == null || !originalFileName.contains(".")) {
            return Result.error("文件名不能为空");
        }
        // lastIndexOf 从后向前找指定字符或字符串, 返回他的下标
        // 图片名可能会重复, 所以统一重新设置一个名字
        String newFileName = UUID.randomUUID() + originalFileName.substring(originalFileName.lastIndexOf("."));

        File dir = new File(System.getProperty("user.dir") + File.separator + "uploads" + File.separator);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        File destFile = new File(dir, newFileName);
        try {
            file.transferTo(destFile);
        } catch (Exception e) {
            throw new BusinessException("处理图片时出现异常");
        }

        return Result.success("/images/" + newFileName);
    }
}
