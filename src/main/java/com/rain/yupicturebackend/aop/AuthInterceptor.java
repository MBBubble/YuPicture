package com.rain.yupicturebackend.aop;

import com.rain.yupicturebackend.annotation.AuthCheck;
import com.rain.yupicturebackend.exception.BusinessException;
import com.rain.yupicturebackend.exception.ErrorCode;
import com.rain.yupicturebackend.model.entity.User;
import com.rain.yupicturebackend.model.enums.UserRoleEnum;
import com.rain.yupicturebackend.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

@Slf4j
@Aspect
@Component
public class AuthInterceptor {

    @Resource
    private UserService userService;

    @Around("@annotation(authCheck)")
    public Object doInterceptor(ProceedingJoinPoint joinPoint, AuthCheck authCheck) throws Throwable {
        // 获取当前操作需要的权限 通过注解获取到值
        String mustRole = authCheck.mustRole();
        RequestAttributes currentRequestAttributes = RequestContextHolder.currentRequestAttributes();
        HttpServletRequest servletRequest = ((ServletRequestAttributes) currentRequestAttributes).getRequest();
        // 获取当前登录用户
        User loginUser = userService.getLoginUser(servletRequest);
        UserRoleEnum mustRoleEnum = UserRoleEnum.getEnumByValue(mustRole);
        if (mustRoleEnum == null) {
            // 表示当前操作无需权限
            return joinPoint.proceed();
        }
        // 不为空，说明当前操作需要权限
        // 需要获取当前用户的权限
        UserRoleEnum userHasRoleEnum = UserRoleEnum.getEnumByValue(loginUser.getUserRole());
        if (userHasRoleEnum == null) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        // 当前操作需要管理员权限，但是当前登录用户无管理员权限
        if (UserRoleEnum.ADMIN.equals(mustRoleEnum) && !UserRoleEnum.ADMIN.equals(userHasRoleEnum)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        return joinPoint.proceed();
    }

}
