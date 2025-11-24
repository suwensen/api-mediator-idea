package io.github.luons.idea.windows.util;

import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.Editor;

public class EditorUtil {

    /**
     * 打字机输出工具类（TODO打字机输出未实现）
     *
     * @param editor  当前打开的编辑器
     * @param content 要输出的内容
     * @param line    要输出到哪一行(从0开始计数)
     */
    public static boolean flowOutput(Editor editor, String content, int line) {
        Document document = editor.getDocument();
        int lineCount = document.getLineCount();
        int lineStartOffset;
        //避免输入的line超过了文件已有的行号
        if (lineCount - 1 < line) {
            lineStartOffset = document.getLineStartOffset(lineCount - 1);
        } else {
            lineStartOffset = document.getLineStartOffset(line);
        }
        document.insertString(lineStartOffset, content);
        editor.getCaretModel().moveToOffset(lineStartOffset);
//        int length = content.length();
//        for (int i = 0; i < length; i++) {
//            document.insertString(lineStartOffset, content.substring(i, i + 1));
//            editor.getCaretModel().moveToOffset(lineStartOffset);
//            lineStartOffset++;
//        }
        return true;
    }

    /**
     * 打字机输出工具方法，输出到第五行（TODO打字机输出未实现）
     *
     * @param editor  当前打开的编辑器
     * @param content 要输出的内容
     */
    public static boolean flowOutputToFiveLine(Editor editor, String content) {
        return flowOutput(editor, content, 4);
    }
}
