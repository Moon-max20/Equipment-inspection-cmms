package com.zhiwei.security;

public final class UserContext {
    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static String name() {
        LoginUser user = HOLDER.get();
        if (user == null) return "system";
        return user.realName() == null ? user.username() : user.realName();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
