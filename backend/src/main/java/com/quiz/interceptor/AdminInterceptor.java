package com.quiz.interceptor;

import com.quiz.util.JwtUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 管理员权限拦截器
 */
@Component
public class AdminInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 处理跨域预检请求
        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }

        // 从请求头中获取token
        String token = request.getHeader("token");

        if (StringUtils.isBlank(token)) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":0,\"msg\":\"未登录或登录已过期\"}");
            return false;
        }

        // 验证token
        if (!JwtUtil.validateToken(token)) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":0,\"msg\":\"登录已过期，请重新登录\"}");
            return false;
        }

        // 检查是否是管理员
        String role = JwtUtil.getRoleFromToken(token);
        if (!"admin".equals(role)) {
            response.setStatus(403);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":0,\"msg\":\"权限不足，仅管理员可访问\"}");
            return false;
        }

        // 将用户信息存入request
        request.setAttribute("userId", JwtUtil.getUserIdFromToken(token));
        request.setAttribute("username", JwtUtil.getUsernameFromToken(token));
        request.setAttribute("role", role);

        return true;
    }
}
