package io.github.luons.idea.windows.util;

import org.apache.commons.lang3.StringUtils;

public class LiliStringUtils extends StringUtils {
    public static boolean isEmptyWithTrim(String str) {
        return str == null || str.trim().isEmpty();
    }
}
