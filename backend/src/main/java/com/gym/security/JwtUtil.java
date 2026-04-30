package com.gym.security;

import com.gym.common.BizException;
import com.gym.common.ResultCode;
import com.gym.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
@RequiredArgsConstructor
public class JwtUtil {

    private final JwtProperties props;

    private SecretKey key() {
        return Keys.hmacShaKeyFor(props.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    public String issue(Long userId, String role, String username) {
        long now = System.currentTimeMillis();
        long ttl = props.getExpireHours() * 3600_000L;
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("role", role)
                .claim("uname", username)
                .issuedAt(new Date(now))
                .expiration(new Date(now + ttl))
                .signWith(key())
                .compact();
    }

    public UserContext.CurrentUser parse(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(key())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return UserContext.CurrentUser.builder()
                    .userId(Long.valueOf(claims.getSubject()))
                    .role(claims.get("role", String.class))
                    .username(claims.get("uname", String.class))
                    .build();
        } catch (ExpiredJwtException e) {
            throw new BizException(ResultCode.TOKEN_EXPIRED);
        } catch (Exception e) {
            throw new BizException(ResultCode.TOKEN_INVALID);
        }
    }
}
