package com.blacktea.cmms.config;

import com.blacktea.cmms.common.TokenStore;
import com.blacktea.cmms.common.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

// 方便注入
@Component
// 负责检查每个请求的 token
// 拿到 token 查 userId, 把 userId 存到当前请求线程的 UserContext 里
// 并在请求完成之后, 把这个请求的线程与当前 userId 解绑
public class LoginInterceptor implements HandlerInterceptor {

    // request 是前端发来的请求
    // response 是要返回给前端的响应, 会层层向下传
    // handler 是接下来要调用的目标
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        // 从请求头拿到 token
        String token = request.getHeader("Authorization");

        Integer userId = TokenStore.getUserId(token);
        // System.out.println(token);
        // System.out.println(userId);
        // 没查到就拒绝请求 (登录不走这里, 登录要发 token)
        if (userId == null) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401, \"message\":\"未登录或登录已过期\"}");
            // return false 会立马把这个 response 返回, 不往下交给 Controller
            return false;
        }

        UserContext.setUserId(userId);
        return true;
    }

    // 请求结束, 解绑当前线程与 userId 的联系
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.remove();
    }
}
