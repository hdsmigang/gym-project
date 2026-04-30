package com.gym.util;

import cn.hutool.crypto.digest.BCrypt;

/**
 * 一次性命令行工具：生成 / 校验 BCrypt 哈希。
 *
 *   生成: java -cp target/gym-backend-0.0.1-SNAPSHOT.jar com.gym.util.BCryptCli admin123
 *   或:   mvn -q exec:java -Dexec.mainClass=com.gym.util.BCryptCli -Dexec.args="admin123"
 *   校验: ... BCryptCli check '$2a$10$...' admin123
 */
public class BCryptCli {

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Usage:");
            System.out.println("  hash:  BCryptCli <password>");
            System.out.println("  check: BCryptCli check <hash> <password>");
            System.exit(1);
        }
        if ("check".equalsIgnoreCase(args[0])) {
            if (args.length < 3) {
                System.err.println("check 需要 <hash> <password>");
                System.exit(2);
            }
            boolean ok = BCrypt.checkpw(args[2], args[1]);
            System.out.println(ok ? "MATCH" : "NO_MATCH");
            return;
        }
        String pwd = args[0];
        String hash = BCrypt.hashpw(pwd);
        System.out.println(hash);
    }
}
