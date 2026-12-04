package com.blacktea.cmms.common;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

// 存储 token - userId
// 登录的时候, 分配一个 token 给一个 userId
// 请求的时候, 使用 token 查询 userId
// 退出登录的时候就删掉对应的键值对
public class TokenStore {

    private static final Map<String, Integer> TOKEN_MAP = new ConcurrentHashMap<>();

    public static String createToken(Integer userId) {
        String token = UUID.randomUUID().toString();
        TOKEN_MAP.put(token, userId);
        return token;
    }

    public static Integer getUserId(String token) {
        if (token == null || token.isBlank()) return null;
        return TOKEN_MAP.get(token);
    }

    public static void removeToken(String token) {
        if (token == null) return;
        TOKEN_MAP.remove(token);
    }
}
