package io.github.luons.idea.gutter;

import com.intellij.codeInsight.daemon.LineMarkerInfo;
import com.intellij.codeInsight.daemon.LineMarkerProvider;
import com.intellij.codeInsight.navigation.NavigationGutterIconBuilder;
import com.intellij.icons.AllIcons;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.editor.markup.GutterIconRenderer;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.*;
import com.intellij.psi.util.PsiTreeUtil;
import io.github.luons.idea.dialog.ApiCustomLinerDialog;
import io.github.luons.idea.parser.ApiControllerParser;
import io.github.luons.idea.parser.entity.ApiDetailData;
import io.github.luons.idea.utils.ControllerMethodUtil;
import io.github.luons.idea.utils.MediatorUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * LineMarker功能项
 *
 * @author sulijun6
 */
public class ApiLineMarkerProvider implements LineMarkerProvider {

    @Nullable
    @Override
    public LineMarkerInfo<?> getLineMarkerInfo(@NotNull PsiElement element) {
        // only spring annotation api Mapping
        if (!MediatorUtils.isSpringAnnotatedMethod(element)) {
            return null;
        }
        return new LineMarkerInfo<>(
                element,
                element.getTextRange(),
                AllIcons.Nodes.Method,
                tooltip -> "快速接口调用",
                (e, el) -> showApiDialog(el),
                GutterIconRenderer.Alignment.RIGHT
        );

    }

    private void showApiDialog(PsiElement element) {
        if (Objects.isNull(element)) {
            return;
        }
        PsiMethod method = PsiTreeUtil.getParentOfType(element, PsiMethod.class);
        if (Objects.isNull(method)) {
            return;
        }
        PsiClass psiClass = PsiTreeUtil.getParentOfType(method, PsiClass.class);
        ApiDetailData apiDetail = ApiControllerParser.parseMethodInfo(element);
        apiDetail.setBaseUrl(ControllerMethodUtil.getBaseUrl(psiClass));
        ApiCustomLinerDialog linerDialog = new ApiCustomLinerDialog(element.getProject(), apiDetail, method.getName());
        linerDialog.show();
    }

}

