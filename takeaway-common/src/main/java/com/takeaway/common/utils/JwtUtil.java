package com.takeaway.common.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 工具类。
 * 提供 token 生成、解析和有效性判断。
 */
public final class JwtUtil {

    private static final String USER_ID_KEY = "userId";
    private static final String USERNAME_KEY = "username";

    private JwtUtil() {
    }

    public static String generateToken(Long userId, String username, String secretKey, long expireMillis) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(USER_ID_KEY, userId);
        claims.put(USERNAME_KEY, username);
        Date now = new Date();
        Date expireDate = new Date(now.getTime() + expireMillis);
        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(now)
                .setExpiration(expireDate)
                .signWith(SignatureAlgorithm.HS256, secretKey)
                .compact();
    }

    public static Claims parseToken(String token, String secretKey) {
        return Jwts.parser()
                .setSigningKey(secretKey)
                .parseClaimsJws(token)
                .getBody();
    }

    public static Long getUserId(String token, String secretKey) {
        Object userId = parseToken(token, secretKey).get(USER_ID_KEY);
        return userId == null ? null : Long.valueOf(String.valueOf(userId));
    }

    public static String getUsername(String token, String secretKey) {
        Object username = parseToken(token, secretKey).get(USERNAME_KEY);
        return username == null ? null : String.valueOf(username);
    }

    public static boolean isExpired(String token, String secretKey) {
        Date expiration = parseToken(token, secretKey).getExpiration();
        return expiration != null && expiration.before(new Date());
    }
}
