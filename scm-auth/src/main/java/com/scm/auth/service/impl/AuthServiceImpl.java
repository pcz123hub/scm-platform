package com.scm.auth.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.scm.auth.dto.LoginRequest;
import com.scm.auth.entity.SysUser;
import com.scm.auth.mapper.SysUserMapper;
import com.scm.auth.service.AuthService;
import com.scm.auth.utils.JwtUtils;
import com.scm.common.exception.BusinessException;
import com.scm.common.result.ErrorCode;
import com.scm.common.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final JwtUtils jwtUtils;
    private final StringRedisTemplate redisTemplate;

    private static final String TOKEN_KEY_PREFIX = "auth:token:";

    @Override
    public Result<?> login(LoginRequest request) {
        SysUser user = sysUserMapper.selectByUsername(request.getUsername());
        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() != 1) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "账号已被禁用");
        }

        if (!BCrypt.checkpw(request.getPassword(), user.getPassword())) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "用户名或密码错误");
        }

        Map<String, Object> extra = new HashMap<>();
        extra.put("departmentId", user.getDepartmentId());
        extra.put("realName", user.getRealName());

        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), extra);

        // Token 存入 Redis
        redisTemplate.opsForValue().set(
                TOKEN_KEY_PREFIX + user.getId(),
                token,
                24, TimeUnit.HOURS
        );

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());
        result.put("departmentId", user.getDepartmentId());

        log.info("用户登录成功: userId={}, username={}", user.getId(), user.getUsername());
        return Result.success(result);
    }

    @Override
    public Result<?> refresh(String token) {
        try {
            var claims = jwtUtils.parseToken(token);
            String userId = claims.getSubject();
            String username = claims.get("userName", String.class);

            Map<String, Object> extra = new HashMap<>();
            extra.put("departmentId", claims.get("departmentId"));
            extra.put("realName", claims.get("realName"));

            String newToken = jwtUtils.generateToken(Long.valueOf(userId), username, extra);
            redisTemplate.opsForValue().set(
                    TOKEN_KEY_PREFIX + userId,
                    newToken,
                    24, TimeUnit.HOURS
            );

            Map<String, Object> result = new HashMap<>();
            result.put("token", newToken);
            return Result.success(result);
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "Token无效，请重新登录");
        }
    }
}
