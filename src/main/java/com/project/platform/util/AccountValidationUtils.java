package com.project.platform.util;

import com.project.platform.exception.CustomException;
import org.springframework.util.StringUtils;

import java.util.regex.Pattern;

public final class AccountValidationUtils {
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9_]{4,20}$");
    private static final Pattern NICKNAME_PATTERN = Pattern.compile("^[A-Za-z0-9\\u4e00-\\u9fa5]{1,10}$");
    private static final Pattern TEL_PATTERN = Pattern.compile("^1\\d{10}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9-]+(?:\\.[A-Za-z0-9-]+)*\\.(?:com|net|org|cn|edu|gov)(?:\\.cn)?$",
            Pattern.CASE_INSENSITIVE
    );

    private AccountValidationUtils() {
    }

    public static String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }

    public static void validateUsername(String username) {
        if (!StringUtils.hasText(username)) {
            throw new CustomException("用户名不能为空");
        }
        if (!USERNAME_PATTERN.matcher(username.trim()).matches()) {
            throw new CustomException("用户名仅支持4到20位字母、数字或下划线");
        }
    }

    public static void validateNickname(String nickname) {
        if (!StringUtils.hasText(nickname)) {
            throw new CustomException("昵称不能为空");
        }
        if (!NICKNAME_PATTERN.matcher(nickname.trim()).matches()) {
            throw new CustomException("昵称不能包含特殊符号，且长度不能超过10个字符");
        }
    }

    public static void validatePassword(String password) {
        if (!StringUtils.hasText(password)) {
            throw new CustomException("密码不能为空");
        }
        String value = password.trim();
        if (value.length() < 8 || value.length() > 13 || value.contains(" ")) {
            throw new CustomException("密码长度需在8到13位之间，且不能包含空格");
        }
    }

    public static void validateTel(String tel) {
        if (!StringUtils.hasText(tel)) {
            throw new CustomException("手机号不能为空");
        }
        if (!TEL_PATTERN.matcher(tel.trim()).matches()) {
            throw new CustomException("手机号必须为11位有效号码");
        }
    }

    public static void validateEmail(String email) {
        if (!StringUtils.hasText(email)) {
            throw new CustomException("邮箱不能为空");
        }
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new CustomException("邮箱格式不正确，请输入常见邮箱后缀，如 .com、.cn、.com.cn");
        }
    }
}
