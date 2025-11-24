package io.github.luons.idea.dialog;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.fileChooser.FileChooser;
import com.intellij.openapi.fileChooser.FileSaverDescriptor;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.ComboBox;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.ui.CheckboxTree;
import com.intellij.ui.CheckedTreeNode;
import com.intellij.ui.JBSplitter;
import com.intellij.ui.SimpleTextAttributes;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.components.JBTextField;
import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.util.ui.JBUI;
import io.github.luons.docs.node.ControllerNode;
import io.github.luons.docs.node.RequestNode;
import io.github.luons.generator.ApiGenerator;
import io.github.luons.generator.entity.ControllerFileData;
import io.github.luons.generator.utils.ApiDataUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * API对话框生成
 *
 * @author luons
 */
public class ApiGeneratorDialog extends DialogWrapper {

    private static Project projectDialog;

    private static ControllerNode controllerNode;

    private static final String checkBoxConName = " 路径：";

    private static final Pattern URL_PATTERN = Pattern.compile("^/(v\\d+)/");

    public ApiGeneratorDialog(Project project, ControllerNode apiNode) {
        super(project, true);
        controllerNode = apiNode;
        projectDialog = project;
        init();
        setTitle("接口信息上传");
    }

    @Override
    protected Action @NotNull [] createActions() {
        return new Action[0];
    }

    @Override
    protected @Nullable JComponent createCenterPanel() {
        // 1. 创建主面板
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setPreferredSize(new Dimension(800, 600));

        // 2. 使用 JBSplitter 实现左右分栏
        JBSplitter mainSplitter = new JBSplitter(false, 0.5f);
        mainSplitter.setDividerWidth(2);
        mainSplitter.setBorder(JBUI.Borders.empty(5));
        mainPanel.add(mainSplitter);

        // 3. 左侧面板创建添加原生
        JPanel leftPanel = new JPanel(new GridLayout(12, 3, 0, 5));
        leftPanel.setPreferredSize(new Dimension(600, -1));

        JBTextField fieldAppName = new JBTextField(projectDialog.getName());
        addTextPanelRow(leftPanel, 1, "应用名称：", fieldAppName, null);
        JComboBox<String> textComboBox = new ComboBox<>(Arrays.asList("覆盖原文档内容", "不覆盖原文档内容").toArray(String[]::new));
        addTextPanelRow(leftPanel, 2, "上传策略：", null, textComboBox);
        /*JBTextField fieldFilePath = new JBTextField("");
        addTextPanelRow(leftPanel, 3, "文件路径：", fieldFilePath, null);*/
        String version = "";
        if (Objects.nonNull(controllerNode)) {
            Matcher matcher = URL_PATTERN.matcher(controllerNode.getBaseUrl());
            if (matcher.find()) {
                version = matcher.group(1);
            }
        }
        JBTextField fieldVersion = new JBTextField(version);
        addTextPanelRow(leftPanel, 3, "接口版本：", fieldVersion, null);

        // 4. 右侧复选框的树形结构
        CheckedTreeNode root = buildTreeNodes();
        CheckboxTree checkboxTree = new CheckboxTree(new CheckboxTree.CheckboxTreeCellRenderer() {
            @Override
            public void customizeRenderer(JTree tree, Object value, boolean selected, boolean expanded, boolean leaf
                    , int row, boolean hasFocus) {
                getTextRenderer().append(value.toString(), SimpleTextAttributes.REGULAR_ATTRIBUTES);
            }
        }, root);


        mainSplitter.setFirstComponent(leftPanel);
        mainSplitter.setSecondComponent(new JBScrollPane(checkboxTree));


        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        // 取消按钮（绑定Cancel操作）
        JButton cancelButton = new JButton("Close");
        cancelButton.addActionListener(e -> doCancelAction());
        // 预览按钮（绑定预览操作）
        JButton previewButton = new JButton("Preview");
        previewButton.addActionListener(e -> doDialogAction(checkboxTree));
        // Postman按钮
        JButton exportPostmanButton = new JButton("Postman-Export");
        exportPostmanButton.setIcon(AllIcons.ToolbarDecorator.Export);
        exportPostmanButton.addActionListener(e -> DialogFunction
                .postmanExportDialog(projectDialog, controllerNode, null));

        // API按钮
        JButton exportButton = new JButton("YAML-Export");
        exportButton.setIcon(AllIcons.ToolbarDecorator.ExportSmall);
        exportButton.addActionListener(e -> exportData(checkboxTree, fieldAppName.getText(), fieldVersion.getText()));
        buttonPanel.add(cancelButton);
        buttonPanel.add(previewButton);
        buttonPanel.add(exportButton);
        buttonPanel.add(exportPostmanButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        return mainPanel;
    }

    private CheckedTreeNode buildTreeNodes() {
        CheckedTreeNode root = new CheckedTreeNode("扫描的接口列表");

        if (Objects.isNull(controllerNode) || controllerNode.getRequestNodes().isEmpty()) {
            return root;
        }
        // 实际当前文件中的所有接口
        CheckedTreeNode apiCenterNode = new CheckedTreeNode(
                controllerNode.getClassName() + " " + controllerNode.getDescription());
        for (RequestNode reqNode : controllerNode.getRequestNodes()) {
            String nameShow = reqNode.getMethodName() + checkBoxConName + reqNode.getUrl();
            CheckedTreeNode checkedTreeNode = new CheckedTreeNode(nameShow);
            apiCenterNode.add(checkedTreeNode);
        }
        root.add(apiCenterNode);
        return root;
    }

    private static void addTextPanelRow(JPanel leftPanel, int row, String labelText, JBTextField field, JComboBox<?> box) {
        // 1. 创建行面板（标签和输入框横向排列）
        JPanel rowPanel = new JPanel(new BorderLayout(10, 0));
        rowPanel.setOpaque(false);

        // 2. 创建标签并右对齐（紧贴输入框左侧）
        JLabel nameLabel = new JLabel(labelText);
        nameLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        rowPanel.add(nameLabel, BorderLayout.WEST);

        // 3. 创建固定宽度的输入框面板
        JPanel fieldWrapperPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        fieldWrapperPanel.setOpaque(false);
        if (Objects.nonNull(field)) {
            //JBTextField nameField = new JBTextField(Objects.isNull(values) ? "" : values.get(0));
            field.setPreferredSize(new Dimension(300, 32));
            fieldWrapperPanel.add(field);
        }
        if (Objects.nonNull(box)) {
            //JComboBox<String> textComboBox = new ComboBox<>(values.toArray(String[]::new));
            box.setPreferredSize(new Dimension(300, 32));
            box.setMaximumRowCount(10);
            fieldWrapperPanel.add(box);
        }

        // 4. 将输入框面板添加面板的右侧，并行面板添加到主布局
        rowPanel.add(fieldWrapperPanel, BorderLayout.CENTER);
        leftPanel.add(rowPanel, new GridConstraints(
                row, 0, 1, 1,
                GridConstraints.ANCHOR_WEST,
                GridConstraints.FILL_HORIZONTAL,
                GridConstraints.SIZEPOLICY_CAN_GROW,
                GridConstraints.SIZEPOLICY_FIXED,
                null, null, null, 0
        ));
    }

    protected void doDialogAction(CheckboxTree checkboxTree) {
        java.util.List<String> selectedNames = getSelectedNames(checkboxTree);
        if (ApiDataUtils.isEmpty(selectedNames)) {
            Messages.showErrorDialog("请选择需要预览的接口！", "接口选择为空");
            return;
        }
        YamlPreviewDialog previewDialog = new YamlPreviewDialog(controllerNode, selectedNames);
        previewDialog.show();
    }

    private static void exportData(CheckboxTree checkboxTree, String appName, String version) {

        FileSaverDescriptor descriptor = new FileSaverDescriptor("保存文件", "请选择保存位置");
        VirtualFile chosen = FileChooser.chooseFile(descriptor, projectDialog, null);
        //VirtualFile chosen = FileChooser.chooseFile(descriptor, projectDialog, null);
        if (Objects.isNull(chosen) || !chosen.isDirectory()) {
            return;
        }
        String filePath = chosen.getPath();
        try {
            // 1. 检查所有选中节点的信息
            if (Objects.isNull(controllerNode)) {
                Messages.showErrorDialog("接口URL和参数获取为空，升级YAML失败！", "接口数据为空");
                return;
            }
            if (ApiDataUtils.isEmpty(appName)) {
                Messages.showErrorDialog("应用名称不能为空！", "应用名称为空");
                return;
            }
            if (ApiDataUtils.isEmpty(filePath)) {
                Messages.showErrorDialog("文件路径不能为空！", "文件路径为空");
                return;
            }
            java.util.List<String> selectedUrlList = getSelectedNames(checkboxTree);
            if (ApiDataUtils.isEmpty(selectedUrlList)) {
                Messages.showErrorDialog("请选择需要导出的接口！", "接口选择为空");
                return;
            }
            ControllerFileData controllerFileData = ApiGenerator.parseController(controllerNode, selectedUrlList);
            if (Objects.isNull(controllerFileData)) {
                Messages.showErrorDialog("接口URL和参数解析异常！", "数据解析异常");
                return;
            }
            // 1. 获取数据和导出的路径
            String controllerName = controllerNode.getClassName();
            String basePath = filePath + File.separator ; //+ appName + File.separator;
            ApiGenerator.initConfig(appName, version, (appName + ".api.com"), basePath);
            // 2. 生成Request YAML 文件
            ApiGenerator.yamlControllerFile(controllerFileData, appName, basePath, controllerName);
            SwingUtilities.invokeLater(() -> Messages.showInfoMessage("导出YAML文件成功: " + basePath, "成功"));
        } catch (Exception ex) {
            SwingUtilities.invokeLater(() -> Messages.showErrorDialog("导出YAML文件失败: " + ex.getMessage(), "错误"));
        }
    }

    private static java.util.List<String> getSelectedNames(CheckboxTree checkboxTree) {
        java.util.List<String> selectedNames = new ArrayList<>();
        java.util.List<String> checkNameList = new ArrayList<>();
        DefaultMutableTreeNode root = (DefaultMutableTreeNode) checkboxTree.getModel().getRoot();
        Enumeration<TreeNode> nodes = root.depthFirstEnumeration();
        while (nodes.hasMoreElements()) {
            DefaultMutableTreeNode node = (DefaultMutableTreeNode) nodes.nextElement();
            TreePath path = new TreePath(node.getPath());
            if (!(path.getLastPathComponent() instanceof CheckedTreeNode checkedTreeNode)) {
                continue;
            }
            if (checkedTreeNode.isChecked()) {
                checkNameList.add(node.toString().trim());
            }
        }
        if (checkNameList.isEmpty()) {
            return new ArrayList<>();
        }
        for (String selectedName : checkNameList) {
            if (!selectedName.contains(checkBoxConName)) {
                continue;
            }
            selectedNames.add(selectedName.split(checkBoxConName)[0].trim());
        }
        return selectedNames;
    }

}


