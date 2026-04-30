package com.gym.config;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gym.entity.SysUser;
import com.gym.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class DataInitRunner implements CommandLineRunner {

    private static final String DEFAULT_ADMIN = "admin";
    private static final String DEFAULT_PASSWORD = "admin123";

    /** 真实 BCrypt: $2[abxy]$cost$ + 22位盐 + 31位哈希 = 60 字符 */
    private static final Pattern BCRYPT_PATTERN = Pattern.compile("^\\$2[abxy]\\$\\d{2}\\$[./A-Za-z0-9]{53}$");

    private final SysUserMapper sysUserMapper;

    @Override
    public void run(String... args) {
        SysUser admin = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, DEFAULT_ADMIN));
        if (admin == null) {
            SysUser u = new SysUser();
            u.setUsername(DEFAULT_ADMIN);
            u.setPassword(BCrypt.hashpw(DEFAULT_PASSWORD));
            u.setRealName("系统管理员");
            u.setRole("ADMIN");
            u.setStatus(1);
            sysUserMapper.insert(u);
            log.info("[DataInit] created default admin / {}", DEFAULT_PASSWORD);
            return;
        }
        if (!isValidBcrypt(admin.getPassword())) {
            admin.setPassword(BCrypt.hashpw(DEFAULT_PASSWORD));
            sysUserMapper.updateById(admin);
            log.info("[DataInit] reset placeholder admin password to BCrypt({})", DEFAULT_PASSWORD);
        }
    }

    private boolean isValidBcrypt(String pwd) {
        return pwd != null && pwd.length() == 60 && BCRYPT_PATTERN.matcher(pwd).matches();
    }
}
