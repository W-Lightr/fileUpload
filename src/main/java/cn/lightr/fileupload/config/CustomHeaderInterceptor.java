package cn.lightr.fileupload.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @author Lightr
 * @date 2024/10/8
 * @Description 描述
 */
// @Component
public class CustomHeaderInterceptor implements HandlerInterceptor {

    @Value("#{'${header.values}'.split(',')}")
    private List<String> headerValue;


    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String header = request.getHeader("token");
        if (header != null && headerValue.contains(header)) {
            return true; // 允许访问
        }
        response.sendError(HttpServletResponse.SC_FORBIDDEN, "禁止访问");
        return false; // 拒绝访问
    }
}
