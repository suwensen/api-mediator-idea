package io.github.luons.idea.windows.util;

import com.intellij.codeInsight.hint.HintManager;
import com.intellij.codeInsight.hint.HintManagerImpl;

public class LiliUtils {

    //首字母大写
    public static String firstLetterToUpperCase(String content) {
        if (content == null || content.length() <= 0) {
            return content;
        } else if (content.length() == 1) {
            return content.toUpperCase();
        } else {
            return content.substring(0,1).toUpperCase() +
                    content.substring(1);
        }
    }
}
