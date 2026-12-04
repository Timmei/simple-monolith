package com.demo.filter;

import com.demo.util.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class JwtAuthFilter implements Filter {

    private final JwtUtil jwtUtil;

    public JwtAuthFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        // 放行登录接口，不需要token
        String uri = req.getRequestURI();
        if(uri.contains("/api/user/login")){
            chain.doFilter(request, response);
            return;
        }

        String token = req.getHeader("Authorization");
        if(token == null || !token.startsWith("Bearer ")){
            resp.setStatus(401);
            resp.getWriter().write("no token");
            return;
        }
        token = token.substring(7);

        if(!jwtUtil.validateToken(token)){
            resp.setStatus(401);
            resp.getWriter().write("invalid token");
            return;
        }

        // 把用户信息放到request，controller里可取
        Claims claims = jwtUtil.parseToken(token);
        req.setAttribute("userId", claims.get("userId"));
        req.setAttribute("username", claims.get("username"));

        chain.doFilter(request, response);
    }
}
