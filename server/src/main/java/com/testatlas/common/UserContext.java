package com.testatlas.common;

public final class UserContext {

    private static final ThreadLocal<CurrentUser> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(CurrentUser user) {
        HOLDER.set(user);
    }

    public static CurrentUser current() {
        CurrentUser user = HOLDER.get();
        if (user == null) {
            throw new ApiException(401, "未登录");
        }
        return user;
    }

    public static void clear() {
        HOLDER.remove();
    }
}
