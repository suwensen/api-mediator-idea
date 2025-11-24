package io.github.luons.idea.dialog;

import com.intellij.openapi.fileChooser.*;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.VirtualFileWrapper;
import io.github.luons.docs.node.ControllerNode;
import io.github.luons.docs.node.ParamNode;
import io.github.luons.docs.node.RequestNode;
import io.github.luons.idea.config.ProjectConfigService;
import io.github.luons.idea.parser.entity.ApiDetailData;
import io.github.luons.idea.parser.entity.ParamInfo;
import io.github.luons.idea.utils.DataExporter;
import io.github.luons.idea.utils.PostmanGenerator;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DialogFunction {

    /**
     * 生成导出Postman JSON 文件
     *
     * @param project project
     * @param data    data
     * @param envUrl  envUrl
     */
    public static void postmanExportDialog(Project project, ApiDetailData data, String envUrl) {
        PostmanGenerator generator = new PostmanGenerator();
        String envHost = getEnvHost(project, envUrl);
        String json = generator.generate(project.getName(), data, envHost);
        exporter(project, json, data.getMethodName());
    }

    public static void postmanExportDialog(Project project, ControllerNode controllerNode, String envUrl) {
        PostmanGenerator generator = new PostmanGenerator();
        String envHost = getEnvHost(project, envUrl);
        List<ApiDetailData> apiDetailDataList = toApiDetailDataList(controllerNode);
        String json = generator.generate(project.getName(), apiDetailDataList, envHost);
        exporter(project, json, controllerNode.getClassName());
    }

    private static String getEnvHost(Project project, String envUrl) {
        Map<String, String> sendConfigVarsMap = ProjectConfigService.getInstance(project).getVariables();
        if (MapUtils.isEmpty(sendConfigVarsMap) || StringUtils.isBlank(envUrl)) {
            return "http://{{HOST}}";
        }
        if (sendConfigVarsMap.containsKey(envUrl)) {
            return sendConfigVarsMap.get(envUrl);
        }
        return "http://{{HOST}}";
    }

    private static void exporter(Project project, String json, String fileMethodName) {
       /* FileSaverDescriptor descriptor = new FileSaverDescriptor("保存文件", "请选择保存位置", "json");
        VirtualFile chosen = FileChooser.chooseFile(descriptor, project, null);
        */
        String fileType = "json";
        FileSaverDescriptor descriptor = new FileSaverDescriptor("保存文件", "请选择保存位置", fileType);
        FileSaverDialog saveDialog = FileChooserFactory.getInstance().createSaveFileDialog(descriptor, project);
        VirtualFileWrapper fileWrapper = saveDialog.save(fileMethodName + ".json");
        if (fileWrapper != null) {
            try {
                String outFilePath = DataExporter.export(json, fileWrapper.getFile(), fileType);
                SwingUtilities.invokeLater(() -> Messages.showInfoMessage("导出成功: " + outFilePath, "成功"));
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> Messages.showErrorDialog("导出失败: " + ex.getMessage(), "错误"));
            }
        } else {
            SwingUtilities.invokeLater(() -> Messages.showInfoMessage("未选择保存位置，导出已取消", "提示"));
        }
    }

    public static List<ApiDetailData> toApiDetailDataList(ControllerNode controllerNode) {
        List<ApiDetailData> result = new ArrayList<>();
        for (RequestNode req : controllerNode.getRequestNodes()) {
            ApiDetailData data = new ApiDetailData();
            data.setComment(req.getDescription());
            data.setMethodName(req.getMethodName());
            data.setUrl(controllerNode.getBaseUrl() + req.getUrl());
            //data.setRequestBody(req.isRequestBody());
            data.setHttpMethod(req.getMethod().get(0));
            //data.setParams(req.getParamNodes());
            assemblyParamNode2ParamInfo(data, req.getParamNodes());
            result.add(data);
        }
        return result;
    }

    private static void assemblyParamNode2ParamInfo(ApiDetailData apiDetail, List<ParamNode> paramNodes) {
        if (paramNodes == null) {
            return;
        }
        List<ParamInfo> result = new ArrayList<>();
        apiDetail.setRequestBody(false);
        for (ParamNode node : paramNodes) {
            ParamInfo info = new ParamInfo();
            info.setName(node.getName());
            info.setType(node.getType());
            info.setValue(node.getDescription());
            info.setRequired(node.getRequired());
            info.setRequestBody(node.getJsonBody());
            info.setComment(node.getDescription());
            result.add(info);
            if (node.getJsonBody()) {
                apiDetail.setRequestBody(true);
            }
        }
        apiDetail.setParams(result);
    }
}
