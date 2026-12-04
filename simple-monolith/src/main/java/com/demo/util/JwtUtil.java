package com.demo.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtil {

    // 【重要】backend1、backend2 必须配置同一个secret！！
    @Value("${jwt.secret}")
    private String secretStr;

    @Value("${jwt.expire}")
    private long expireMs;

    private SecretKey secretKey;

    @PostConstruct
    public void init(){
        byte[] bytes = Base64.getDecoder().decode(secretStr);
        secretKey = Keys.hmacShaKeyFor(bytes);
    }

    // 生成token
    public String generateToken(Long userId, String username){
        Map<String,Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);

        Date now = new Date();
        Date expire = new Date(now.getTime() + expireMs);

        return Jwts.builder()
                .claims(claims)
                .issuedAt(now)
                .expiration(expire)
                .signWith(secretKey)
                .compact();
    }

    // 解析token，拿到载荷
    public Claims parseToken(String token){
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // 校验token是否合法、未过期
    public boolean validateToken(String token){
        try{
            parseToken(token);
            return true;
        }catch (ExpiredJwtException e){
            System.out.println("token过期");
        }catch (JwtException e){
            System.out.println("token非法");
        }
        return false;
    }
}
