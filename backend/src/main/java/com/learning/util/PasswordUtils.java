package com.learning.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码加密工具类
 * 可直接运行main方法生成加密密码
 */
public class PasswordUtils {

    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    /**
     * 加密密码
     * @param rawPassword 原始密码
     * @return 加密后的密码
     */
    public static String encode(String rawPassword) {
        return encoder.encode(rawPassword);
    }

    /**
     * 验证密码
     * @param rawPassword 原始密码
     * @param encodedPassword 加密后的密码
     * @return 是否匹配
     */
    public static boolean matches(String rawPassword, String encodedPassword) {
        return encoder.matches(rawPassword, encodedPassword);
    }

    /**
     * 主方法 - 可直接运行生成加密密码
     */
    public static void main(String[] args) {
        // 要加密的密码
        String[] passwords = {"123456", "admin123", "test123"};
        
        System.out.println("============================================");
        System.out.println("         BCrypt 密码加密工具");
        System.out.println("============================================");
        System.out.println();
        
        for (String password : passwords) {
            String encoded = encode(password);
            System.out.println("原始密码: " + password);
            System.out.println("加密结果: " + encoded);
            System.out.println("验证结果: " + matches(password, encoded));
            System.out.println("--------------------------------------------");
        }
        
        System.out.println();
        System.out.println("============================================");
        System.out.println("         验证数据库中的密码");
        System.out.println("============================================");
        System.out.println();
        
        // 验证SQL中的密码是否正确
        String sqlPassword = "$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2";
        System.out.println("SQL中的加密密码: " + sqlPassword);
        System.out.println("验证 '123456': " + matches("123456", sqlPassword));
        System.out.println();
        
        System.out.println("============================================");
        System.out.println("    如需自定义密码，请修改上方passwords数组");
        System.out.println("============================================");
    }
}







