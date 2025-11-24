package io.github.luons.idea.dialog;

import com.intellij.openapi.editor.ex.EditorEx;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.ui.components.JBScrollPane;
import io.github.luons.docs.node.ControllerNode;
import io.github.luons.generator.ApiGenerator;
import io.github.luons.generator.entity.ControllerFileData;
import io.github.luons.idea.swing.TableTabUtils;
import org.jetbrains.annotations.Nullable;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;
import org.jetbrains.yaml.YAMLLanguage;

import javax.swing.*;
import java.awt.*;
import java.util.Map;
import java.util.Objects;

public class YamlPreviewDialog extends DialogWrapper {

    private static java.util.List<String> selectedUrlList;

    private static ControllerNode controllerNode;

    public YamlPreviewDialog(ControllerNode controller, java.util.List<String> selectedNames) {
        super(false);
        controllerNode = controller;
        selectedUrlList = selectedNames;
        init();
        setTitle("YAML 配置预览");
    }

    @Override
    protected @Nullable JComponent createCenterPanel() {
        // 创建支持 YAML 语法高亮的编辑器
        JPanel yamlPanel = new JPanel(new BorderLayout());
        yamlPanel.setPreferredSize(new Dimension(600, 400));

        ControllerFileData controllerFileData = ApiGenerator.parseController(controllerNode, selectedUrlList);
        Map<String, Object> controllerYamlMap = null;
        if (Objects.nonNull(controllerFileData)) {
            controllerYamlMap = controllerFileData.getRequestUrlMap();
        }
        EditorEx yamlEditorEx = TableTabUtils.generatorEditorEx(yamlString(controllerYamlMap), YAMLLanguage.INSTANCE);
        yamlEditorEx.setFontSize(12);
        yamlPanel.add(new JBScrollPane(new JBScrollPane(yamlEditorEx.getComponent())));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        // 取消按钮（绑定Cancel操作）
        JButton cancelButton = new JButton("Close");
        cancelButton.addActionListener(e -> doCancelAction());
        /*
        // 导出按钮
        JButton exportButton = new JButton("Export");
        exportButton.addActionListener(e -> exportData());
        buttonPanel.add(exportButton);
         */
        buttonPanel.add(cancelButton);
        yamlPanel.add(buttonPanel, BorderLayout.SOUTH);
        return yamlPanel;
    }

    @Override
    protected Action[] createActions() {
        return new Action[0];
    }

    private static String yamlString(Map<String, Object> data) {
        if (Objects.isNull(data) || data.isEmpty()) {
            return "";
        }
        DumperOptions options = new DumperOptions();
        options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        // 生成YAML字符串
        Yaml yaml = new Yaml(options);
        return yaml.dump(data);
    }

}
