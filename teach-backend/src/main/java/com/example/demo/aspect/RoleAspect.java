package com.example.demo.aspect;

import com.example.demo.annotation.RequireRole;
import com.example.demo.constant.Constants;
import com.example.demo.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;

@Slf4j
@Aspect
@Component
public class RoleAspect {

    @Before("@within(requireRole) || @annotation(requireRole)")
    public void checkRole(RequireRole requireRole) {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return;
        }

        HttpServletRequest request = attributes.getRequest();
        String role = (String) request.getAttribute(Constants.REQUEST_USER_ROLE);

        if (role == null) {
            throw new BusinessException(401, "未登录");
        }

        String[] allowedRoles = requireRole.value();
        if (allowedRoles.length == 0) {
            return;
        }

        if (Arrays.stream(allowedRoles).noneMatch(r -> r.equals(role))) {
            log.warn("权限不足: 需要角色={}, 当前角色={}", Arrays.toString(allowedRoles), role);
            throw new BusinessException(403, "无权限访问该资源");
        }
    }
}
