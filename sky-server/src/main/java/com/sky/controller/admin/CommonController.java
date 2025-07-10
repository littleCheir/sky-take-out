package com.sky.controller.admin;

import com.sky.constant.MessageConstant;
import com.sky.result.Result;
import com.sky.utils.AliOssUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * ClassName: CommonController
 * Package: com.sky.controller.admin
 * Description:
 *
 * @Author Abola
 * @Create 2025/4/16 11:07
 * @Version 1.0
 */
@RestController
@RequestMapping("/admin/common")
@Api(tags = "文件上传")
@Slf4j
public class CommonController {

//    @Autowired
//    private AliOssUtil aliOssUtil;

    @Value("${file.upload-path}")
    private String imgUrl;//注意这里进行属性绑定

    /**
     * 文件上传
     *
     * @param file
     * @return
     */
    @PostMapping("/upload")
    @ApiOperation("文件上传")
    public Result<String> upload(MultipartFile file) {
        log.info("文件上传：{}", file);
//注释掉之前的代码
//        try {
//            //原始文件名
//            String originalFilename = file.getOriginalFilename();
//            //获取原始文件名的后缀   dfdfdf.png
//            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
//            //构建新文件名称
//            String objectName = UUID.randomUUID().toString() + extension;
//            //文件请求路径
//            String filePath = aliOssUtil.upload(file.getBytes(), objectName);
//            return Result.success(filePath);
//        } catch (IOException e) {
//            log.error("文件上传失败：{}",e);
//        }
//        return Result.success(MessageConstant.UPLOAD_FAILED);
        //获取文件名后缀名
        String originalFilename = file.getOriginalFilename();
        //设置请求前缀
        String requestHeader = "http://localhost:8080/images/";
        //进行新文件名拼接
        String objectName = UUID.randomUUID().toString() + originalFilename;
        try {
            //将文件保存指定目录
            file.transferTo(new File(imgUrl + objectName));
            System.out.println("文件上传成功");
            System.out.println("图片返回后端的地址为：" + requestHeader + objectName);
            return Result.success(requestHeader + objectName);
        } catch (Exception e) {
            log.error("文件上传失败：" + e);
            e.printStackTrace();
        }
        return Result.error(MessageConstant.UPLOAD_FAILED);
    }
}