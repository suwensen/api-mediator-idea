package io.github.luons.idea.action;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.ui.Messages;
import com.intellij.psi.*;
import com.intellij.psi.util.PsiTreeUtil;
import com.intellij.psi.util.PsiUtilBase;
import io.github.luons.docs.node.RequestNode;
import io.github.luons.idea.constant.MediatorConstant;
import io.github.luons.idea.dialog.ApiCustomLinerDialog;
import io.github.luons.idea.parser.ApiControllerParser;
import io.github.luons.idea.parser.entity.ApiDetailData;
import io.github.luons.idea.utils.ControllerMethodUtil;
import io.github.luons.idea.utils.MediatorUtils;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class ApiManageParamAction extends AnAction {

    private static RequestNode requestNode;

    private static String httpMethod;

    private static String httpUrl;

    @Override
    public void actionPerformed(@NotNull AnActionEvent event) {
        PsiMethod psiMethod = ControllerMethodUtil.getSelectedControllerMethod(event);
        if (psiMethod == null) {
            return;
        }
        PsiElement psiElement = getElementByCurrent(event);
        /*PsiMethod method = PsiTreeUtil.getParentOfType(psiElement, PsiMethod.class);
        if (Objects.isNull(method)) {
            return;
        }*/
        String methodName = getMethodName(psiElement);
        // VirtualFile virtualFile = event.getData(CommonDataKeys.VIRTUAL_FILE);
        // if (Objects.nonNull(event.getProject()) && Objects.nonNull(virtualFile)) {
        //     requestNode = ApiDataUtils.getControllerNode(event.getProject().getBasePath(), virtualFile.getPath(), methodName);
        // }

        ApiDetailData apiDetail = ApiControllerParser.parseMethodInfo(psiElement);
        PsiClass psiClass = PsiTreeUtil.getParentOfType(psiElement, PsiClass.class);
        apiDetail.setBaseUrl(ControllerMethodUtil.getBaseUrl(psiClass));
        apiDetail.setHttpMethod(httpMethod);
        apiDetail.setUrl(httpUrl);
        ApiCustomLinerDialog linerDialog = new ApiCustomLinerDialog(event.getProject(), apiDetail, methodName);
        linerDialog.show();
    }

    private String getMethodName(PsiElement element) {
        PsiMethod method = PsiTreeUtil.getParentOfType(element, PsiMethod.class);
        return method != null ? method.getName() : null;
    }

    private PsiElement getElementByCurrent(AnActionEvent event) {
        // 获取当前文件和光标
        PsiFile psiFile = event.getData(CommonDataKeys.PSI_FILE);
        if (Objects.isNull(psiFile) || !"JAVA".equals(psiFile.getFileType().getName())) {
            Messages.showErrorDialog("未选中Java文件", "错误");
            return null;
        }
        Editor editor = event.getData(CommonDataKeys.EDITOR);
        if (editor == null) {
            return null;
        }
        int offset = editor.getCaretModel().getOffset();
        PsiElement element = PsiUtilBase.getElementAtOffset(psiFile, offset);
        PsiMethod method = PsiTreeUtil.getParentOfType(element, PsiMethod.class);
        httpUrl = MediatorUtils.getMappingPath(method);
        httpMethod = parseHttpMethod(method);
        return PsiTreeUtil.getParentOfType(element, PsiElement.class);
    }


    private String parseHttpMethod(PsiMethod method) {
        if (Objects.isNull(method)) {
            return "GET";
        }
        if (method.hasAnnotation(MediatorConstant.REQUEST_ANNO_PREFIX + "GetMapping")) {
            return "GET";
        } else if (method.hasAnnotation(MediatorConstant.REQUEST_ANNO_PREFIX + "PostMapping")) {
            return "POST";
        } else if (method.hasAnnotation(MediatorConstant.REQUEST_ANNO_PREFIX + "PutMapping")) {
            return "PUT";
        } else if (method.hasAnnotation(MediatorConstant.REQUEST_ANNO_PREFIX + "DeleteMapping")) {
            return "DELETE";
        } else if (method.hasAnnotation(MediatorConstant.REQUEST_ANNO_PREFIX + "PatchMapping")) {
            return "DELETE";
        } else if (method.hasAnnotation(MediatorConstant.REQUEST_ANNO_PREFIX + "RequestMapping")) {
            PsiAnnotation reqMapping = method.getAnnotation(MediatorConstant.REQUEST_ANNO_PREFIX + "RequestMapping");
            if (reqMapping != null) {
                PsiAnnotationMemberValue methodAttr = reqMapping.findAttributeValue("method");
                if (methodAttr != null) {
                    return methodAttr.getText().contains("GET") ? "GET" : "POST";
                }
            }
        }
        return "GET";
    }

}

