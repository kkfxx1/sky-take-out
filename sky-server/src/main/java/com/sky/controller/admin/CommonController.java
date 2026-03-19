package com.sky.controller.admin;


import com.sky.result.Result;
import com.sky.utils.AliOssUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletContext;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * 公共模块的控制器
 */
@RestController
@RequestMapping("/admin/common")
@Slf4j
@Api(tags = "公共模块")
public class CommonController {
    
    @Autowired
    private AliOssUtil aliOssUtil;



    @PostMapping("/upload")
    @ApiOperation("文件上传到阿里云oss")
    public Result<String> upload2OSS(MultipartFile file) throws IOException {

        log.info("-------- 文件上传方法进入了....");

        // 1. 为了避免文件名重复， 需要重新组装文件名 UUID+ 后缀名
        String originalFilename = file.getOriginalFilename();  // aaa.bbb.ccc.jpg
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));  // .jpg

        String uuid = UUID.randomUUID().toString();

        // 得到新的文件名
        String newName = uuid + suffix;

        // 2. 文件上传
        String url = aliOssUtil.upload(file.getBytes(), newName);

        // 3. 将文件上传后得到的文件路径返回给前端
        return Result.success(url);
    }

}
