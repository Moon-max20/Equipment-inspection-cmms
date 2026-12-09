package com.zhiwei.config;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.zhiwei.entity.User;
import com.zhiwei.mapper.UserMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder;

    public DataInitializer(UserMapper userMapper, BCryptPasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Long count = userMapper.selectCount(new QueryWrapper<>());
        if (count == null || count == 0) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("123456"));
            admin.setRealName("李星宇");
            admin.setRole("ADMIN");
            admin.setDeptName("设备运维中心");
            admin.setStatus(1);
            userMapper.insert(admin);
            log.info("初始化管理员账号: {}", admin.getUsername());
        }
    }
}
