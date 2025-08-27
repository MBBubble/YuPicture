package com.rain.yupicturebackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.rain.yupicturebackend.model.dto.picture.PictureQueryRequest;
import com.rain.yupicturebackend.model.dto.picture.PictureUploadRequest;
import com.rain.yupicturebackend.model.entity.Picture;
import com.rain.yupicturebackend.model.entity.User;
import com.rain.yupicturebackend.model.vo.PictureVO;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;

/**
* @author Rain
* @description 针对表【picture(图片)】的数据库操作Service
* @createDate 2025-08-16 16:30:23
*/
public interface PictureService extends IService<Picture> {

    /**
     * 图片上传
     * @param multipartFile 图片
     * @param pictureUploadRequest 上传对象
     * @param loginUser 用户
     * @return
     */
    PictureVO uploadPicture(MultipartFile multipartFile, PictureUploadRequest pictureUploadRequest, User loginUser);

    /**
     * 构造图片 QueryWrapper
     * @param pictureQueryRequest
     * @return
     */
    public QueryWrapper<Picture> getQueryWrapper(PictureQueryRequest pictureQueryRequest);

    /**
     *
     * @param picture
     * @param request
     * @return
     */
    public PictureVO getPictureVO(Picture picture, HttpServletRequest request);

    /**
     * 分页获取图片
     * @param picturePage
     * @param request
     * @return
     */
    public Page<PictureVO> getPictureVOPage(Page<Picture> picturePage, HttpServletRequest request);

    /**
     * 图片校验
     * @param picture
     */
    public void validPicture(Picture picture);
}
