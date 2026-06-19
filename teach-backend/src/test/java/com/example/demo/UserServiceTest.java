package com.example.demo;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.exception.BusinessException;
import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.LoginResponse;
import com.example.demo.entity.User;
import com.example.demo.entity.RoleEnum;
import com.example.demo.mapper.UserMapper;
import com.example.demo.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * TC-UT-01 / TC-UT-02 用户登录单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UserService 单元测试")
class UserServiceTest {

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    private User teacherUser;

    @BeforeEach
    void setUp() {
        teacherUser = new User();
        teacherUser.setId(1L);
        teacherUser.setUsername("teacher1");
        teacherUser.setPassword(DigestUtils.md5DigestAsHex("123456".getBytes(StandardCharsets.UTF_8)));
        teacherUser.setRealName("张教授");
        teacherUser.setRole(RoleEnum.TEACHER);
        teacherUser.setStatus(1);
    }

    @Test
    @DisplayName("TC-UT-01: 正确用户名密码登录，应返回token和角色")
    void loginSuccess() {
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(teacherUser);

        LoginRequest request = new LoginRequest();
        request.setUsername("teacher1");
        request.setPassword("123456");

        LoginResponse response = userService.login(request);

        assertNotNull(response);
        assertNotNull(response.getToken());
        assertFalse(response.getToken().isEmpty());
        assertEquals("TEACHER", response.getRole());
        assertEquals(1L, response.getUserId());
        assertEquals("张教授", response.getRealName());
    }

    @Test
    @DisplayName("TC-UT-02: 密码错误应抛出BusinessException")
    void loginWrongPassword() {
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(teacherUser);

        LoginRequest request = new LoginRequest();
        request.setUsername("teacher1");
        request.setPassword("wrong");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.login(request));
        assertEquals("用户名或密码错误", ex.getMessage());
    }

    @Test
    @DisplayName("用户名不存在应抛出BusinessException")
    void loginUserNotFound() {
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        LoginRequest request = new LoginRequest();
        request.setUsername("nouser");
        request.setPassword("123456");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.login(request));
        assertEquals("用户名或密码错误", ex.getMessage());
    }

    @Test
    @DisplayName("账号被禁用应抛出BusinessException")
    void loginDisabledAccount() {
        teacherUser.setStatus(0);
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(teacherUser);

        LoginRequest request = new LoginRequest();
        request.setUsername("teacher1");
        request.setPassword("123456");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.login(request));
        assertEquals("账号已被禁用", ex.getMessage());
    }

    @Test
    @DisplayName("注册用户名重复应抛出BusinessException")
    void registerDuplicateUsername() {
        when(userMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        User newUser = new User();
        newUser.setUsername("teacher1");
        newUser.setPassword("123456");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.register(newUser));
        assertEquals("用户名已存在", ex.getMessage());
    }

    @Test
    @DisplayName("注册成功应返回用户且密码置空")
    void registerSuccess() {
        when(userMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(userMapper.insert(any(User.class))).thenReturn(1);

        User newUser = new User();
        newUser.setUsername("newuser");
        newUser.setPassword("123456");
        newUser.setRole(RoleEnum.STUDENT);

        User result = userService.register(newUser);

        assertNull(result.getPassword());
        assertEquals(1, result.getStatus());
        verify(userMapper).insert(any(User.class));
    }
}
