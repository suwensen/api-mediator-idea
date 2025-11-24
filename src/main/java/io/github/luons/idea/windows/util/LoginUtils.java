package io.github.luons.idea.windows.util;

import io.github.luons.idea.windows.datacenter.LoginData;

public class LoginUtils {

    //判断是否登录
    public static boolean isLogin() {
        return LoginData.isLogin;
    }

    public static String getUsername() {
        return LoginData.username;
    }
}
