package com.rain.yupicturebackend.controller;

import com.qcloud.cos.model.COSObject;
import com.qcloud.cos.model.COSObjectInputStream;
import com.qcloud.cos.utils.IOUtils;
import com.rain.yupicturebackend.annotation.AuthCheck;
import com.rain.yupicturebackend.common.BaseResponse;
import com.rain.yupicturebackend.common.ResultUtils;
import com.rain.yupicturebackend.constant.UserConstant;
import com.rain.yupicturebackend.exception.BusinessException;
import com.rain.yupicturebackend.exception.ErrorCode;
import com.rain.yupicturebackend.manager.CosManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;

@Slf4j
@RestController
@RequestMapping("/file")
public class FileController {

    @Resource
    private CosManager cosManager;

    /**
     * 文件上传
     * @param multipartFile
     * @return
     */
    @PostMapping("upload")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<String> upload(@RequestPart("file") MultipartFile multipartFile) {
        String filename = multipartFile.getOriginalFilename();
        String filePath = String.format("/test/%s", filename);
        File file = null;
        //上传文件
        try {
            file = File.createTempFile(filePath, null);
            multipartFile.transferTo(file);
            cosManager.putObject(filePath, file);
            // 返回可访问的路径
            return ResultUtils.success(filePath);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            if (file != null) {
                boolean deleted = file.delete();
                if (!deleted) {
                    log.error("file delete error, filepath = {}", filePath);
                }
            }
        }
    }

    /**
     * 文件下载 流式
     * @param filepath
     * @param response
     * @throws IOException
     */
    @GetMapping("/test/download")
    public void testDownloadFile(String filepath, HttpServletResponse response) throws IOException {
        COSObjectInputStream cosObjectInputStream = null;
        try {
            // 获取一个 COSObject 对象，进行下载
            COSObject cosObject = cosManager.getObject(filepath);
            // 流式下载 得到文件流
            cosObjectInputStream = cosObject.getObjectContent();
            // 处理下载到的流
            byte[] byteArray = IOUtils.toByteArray(cosObjectInputStream);
            // 设置响应头
            response.setContentType("application/octet-stream;charset=utf-8");
            response.setHeader("Content-Disposition", "attachment;filename=" + filepath);
            // 写入响应
            response.getOutputStream().write(byteArray);
            response.getOutputStream().flush();
        } catch (Exception e) {
            log.error("file download error, filepath = {}", filepath, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "下载失败");
        } finally {
            if (cosObjectInputStream != null) {
                cosObjectInputStream.close();
            }
        }
    }

    /**
     * 图片上传并解析
     * @param multipartFile
     * @return
     */
    @PostMapping("upload/object")
    public BaseResponse<String> uploadPictureObject(@RequestPart("file") MultipartFile multipartFile) {
        String filename = multipartFile.getOriginalFilename();
        String filePath = String.format("/test/%s", filename);
        File file = null;
        //上传文件
        try {
            file = File.createTempFile(filePath, null);
            multipartFile.transferTo(file);
            cosManager.putPictureObject(filePath, file);
            // 返回可访问的路径
            return ResultUtils.success(filePath);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            if (file != null) {
                boolean deleted = file.delete();
                if (!deleted) {
                    log.error("file delete error, filepath = {}", filePath);
                }
            }
        }
    }
}
