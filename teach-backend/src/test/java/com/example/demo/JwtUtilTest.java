package com.example.demo;

import com.example.demo.util.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TC-UT-10 Token生成与校验
 */
@DisplayName("JwtUtil 单元测试")
class JwtUtilTest {

    @Test
    @DisplayName("TC-UT-10: 生成Token并解析，应获取正确的userId和role")
    void generateAndParseToken() {
        String token = JwtUtil.generateToken(1L, "TEACHER");

        assertNotNull(token);
        assertFalse(token.isEmpty());

        Claims claims = JwtUtil.parseToken(token);

        assertEquals("1", claims.getSubject());
        assertEquals("TEACHER", claims.get("role", String.class));
        assertNotNull(claims.getIssuedAt());
        assertNotNull(claims.getExpiration());
        assertTrue(claims.getExpiration().after(claims.getIssuedAt()));
    }

    @Test
    @DisplayName("解析学生Token，role应为STUDENT")
    void parseStudentToken() {
        String token = JwtUtil.generateToken(2L, "STUDENT");
        Claims claims = JwtUtil.parseToken(token);

        assertEquals("2", claims.getSubject());
        assertEquals("STUDENT", claims.get("role", String.class));
    }

    @Test
    @DisplayName("篡改Token应抛出异常")
    void tamperedTokenShouldThrow() {
        String token = JwtUtil.generateToken(1L, "TEACHER");
        String tampered = token.substring(0, token.length() - 5) + "XXXXX";

        assertThrows(Exception.class, () -> JwtUtil.parseToken(tampered));
    }

    @Test
    @DisplayName("空Token应抛出异常")
    void nullTokenShouldThrow() {
        assertThrows(Exception.class, () -> JwtUtil.parseToken(null));
    }
}
