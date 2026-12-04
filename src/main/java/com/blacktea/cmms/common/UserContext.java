package com.blacktea.cmms.common;

public class UserContext {
    // 一个用户的一次请求会分配一个线程, 拿到 token 找到对应用户
    // 把他的 userId 绑定到当前线程, 后续操作的时候直接就能拿到 userId, 不用层层传递
    private static final ThreadLocal<Integer> USER_ID = new ThreadLocal<>();

    public static void setUserId(Integer id) {
        USER_ID.set(id);
    }

    public static Integer getUserId() {
        return USER_ID.get();
    }

    // 请求结束的时候, 要把这个线程与 userId 解绑
    // 这个线程会放回线程池, 分配给其他请求
    public static void remove() {
        USER_ID.remove();
    }
}
