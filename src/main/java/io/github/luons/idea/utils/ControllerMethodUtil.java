package io.github.luons.idea.utils;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.project.Project;
import com.intellij.psi.*;
import com.intellij.psi.util.PsiTreeUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Objects;

public class ControllerMethodUtil {

    /**
     * 获取当前选中的 Spring Controller 方法
     *
     * @param event 插件事件对象
     * @return 选中的方法（如果符合条件），否则返回 null
     */
    @Nullable
    public static PsiMethod getSelectedControllerMethod(@NotNull AnActionEvent event) {
        // 1. 获取编辑器、项目和当前文件
        Editor editor = event.getData(CommonDataKeys.EDITOR);
        Project project = event.getProject();
        if (editor == null || project == null) {
            return null;
        }
        // 2. 获取当前光标所在的 PSI 元素
        PsiFile psiFile = PsiDocumentManager.getInstance(project).getPsiFile(editor.getDocument());
        if (psiFile == null) {
            return null;
        }
        // 3. 通过光标位置或选中范围获取 PSI 元素
        PsiElement element = psiFile.findElementAt(editor.getCaretModel().getOffset());
        if (element == null) {
            return null;
        }
        // 4. 向上查找包含的 PsiMethod
        PsiMethod method = PsiTreeUtil.getParentOfType(element, PsiMethod.class, false);
        if (method == null) {
            return null;
        }

        // 5. 验证是否为 Spring 接口方法
        return isSpringControllerMethod(method) ? method : null;
    }

    /**
     * 获取类中所选择的baseUrl
     */
    public static String getBaseUrl(PsiClass psiClass) {
        // 检查类是否包含 Spring 映射注解
        if (Objects.isNull(psiClass)) {
            return "";
        }
        String classUrl = "";
        PsiAnnotation classAnnotation = psiClass.getAnnotation("org.springframework.web.bind.annotation.RequestMapping");
        if (classAnnotation != null) {
            PsiAnnotationMemberValue value = classAnnotation.findAttributeValue("value");
            if (value != null) {
                classUrl = value.getText().replace("\"", "");
            }
        }
        return classUrl;
    }


    /**
     * 判断方法是否为 Spring Controller 方法
     */
    private static boolean isSpringControllerMethod(PsiMethod method) {
        // 检查方法是否包含 Spring 映射注解
        return hasAnyMappingAnnotation(method) ||
                isInControllerClass(method.getContainingClass());
    }

    /**
     * 检查方法是否带有 @RequestMapping 或其派生注解
     */
    private static boolean hasAnyMappingAnnotation(PsiMethod method) {
        return Arrays.stream(method.getAnnotations())
                .anyMatch(anno -> {
                    String qualifiedName = anno.getQualifiedName();
                    return qualifiedName != null && (
                            qualifiedName.startsWith("org.springframework.web.bind.annotation.RequestMapping") ||
                                    qualifiedName.endsWith("GetMapping") ||
                                    qualifiedName.endsWith("PostMapping") ||
                                    qualifiedName.endsWith("PutMapping") ||
                                    qualifiedName.endsWith("DeleteMapping")
                    );
                });
    }

    /**
     * 检查类是否被 @Controller 或 @RestController 注解标记
     */
    private static boolean isInControllerClass(PsiClass containingClass) {
        return containingClass != null &&
                (containingClass.hasAnnotation("org.springframework.stereotype.Controller") ||
                        containingClass.hasAnnotation("org.springframework.web.bind.annotation.RestController"));
    }

}

