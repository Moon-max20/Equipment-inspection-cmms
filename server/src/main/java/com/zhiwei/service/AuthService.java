package com.zhiwei.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.zhiwei.common.BusinessException;
import com.zhiwei.dto.LoginRequest;
import com.zhiwei.dto.LoginResponse;
import com.zhiwei.dto.UserInfo;
import com.zhiwei.entity.User;
import com.zhiwei.mapper.UserMapper;
import com.zhiwei.security.JwtUtil;
import com.zhiwei.security.LoginUser;
import com.zhiwei.security.UserContext;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class AuthService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthService(UserMapper userMapper, JwtUtil jwtUtil, BCryptPasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }

    public LoginResponse login(LoginRequest request) {
        log.info("用户登录: {}", request.username());
        User user = userMapper.selectOne(new QueryWrapper<User>().eq("username", request.username()));
        if (user == null || !passwordEncoder.matches(request.password(), user.getPassword())) {
            log.warn("登录失败: {}", request.username());
            throw new BusinessException("用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException("账号已被禁用");
        }
        log.info("登录成功: userId={}, username={}", user.getId(), user.getUsername());
        String token = jwtUtil.generate(user);
        return new LoginResponse(token, new UserInfo(
                user.getId(), user.getUsername(), user.getRealName(), user.getRole(), user.getDeptName()));
    }

    public UserInfo current() {
        LoginUser user = UserContext.get();
        if (user == null) throw new BusinessException(401, "未登录");
        return new UserInfo(user.id(), user.username(), user.realName(), user.role(), "设备运维中心");
    }
}
