package io.github.luons.idea.dialog;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.google.gson.*;
import com.intellij.icons.AllIcons;
import com.intellij.json.JsonFileType;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.editor.ex.EditorEx;
import com.intellij.openapi.editor.ex.FocusChangeListener;
import com.intellij.openapi.progress.ProgressIndicator;
import com.intellij.openapi.progress.ProgressManager;
import com.intellij.openapi.progress.Task;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.ComboBox;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.openapi.ui.Messages;
import com.intellij.ui.JBColor;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.components.JBTabbedPane;
import com.intellij.ui.components.JBTextField;
import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;
import com.intellij.uiDesigner.core.Spacer;
import com.intellij.util.ui.JBUI;
import io.github.luons.idea.config.ProjectConfigService;
import io.github.luons.idea.constant.MediatorConstant;
import io.github.luons.idea.parser.entity.ApiDetailData;
import io.github.luons.idea.parser.entity.ParamInfo;
import io.github.luons.idea.swing.TableTabUtils;
import io.github.luons.idea.utils.*;
import okhttp3.Headers;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import javax.swing.table.TableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Dialog 图形化
 *
 * @author luons
 */
public class ApiCustomLinerDialog extends DialogWrapper {

    private static ApiDetailData data;

    // private static RequestNode requestNode;

    private static EditorEx jsonEditorEx;

    private static JComboBox<String> envConfigComboBox;

    private static Project project;

    // 新增 Response 区域的 EditorEx
    private static EditorEx responseEditorEx;

    public ApiCustomLinerDialog(Project project, ApiDetailData data, String methodName) {
        super(project, true);
        this.setData(data);
        ApiCustomLinerDialog.project = project;
        // VirtualFile[] virtualFiles = FileEditorManager.getInstance(project).getSelectedFiles();
        // if (virtualFiles.length > 0) {
        //     requestNode = ApiDataUtils.getControllerNode(project.getBasePath(), virtualFiles[0].getPath(), methodName);
        // }
        init();
        setTitle("接口参数配置");
    }

    @Override
    protected JComponent createCenterPanel() {
        JPanel mainPanel = new JPanel(new GridLayoutManager(7, 6, JBUI.insets(5), 5, 5)) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(660, 460);
            }
        };

        int step = 0;
        // 第一行 标签:输入框
        addApiNameRow(mainPanel, step++, data.getMethodName());
        // 间隔行（第1行，高度30px）
        mainPanel.add(new Spacer(), new GridConstraints(step++, 0, 1, 2,
                GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL,
                GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED,
                new Dimension(-1, 30), null, null, 0
        ));
        // 第二行：环境下拉框（第3行）
        addEnvironmentRow(mainPanel, step++);
        // 第三行  三个输入框容器：4行7列
        JBTabbedPane tabbedPane = new JBTabbedPane();
        String httpUrl = data.getBaseUrl() + data.getUrl();
        addApiUrlTextRow(mainPanel, tabbedPane, step++, data.getHttpMethod(), httpUrl);
        // 第四行：多表格区域（第4~6行）
        addTablesSection(mainPanel, tabbedPane, step++);
        // 第五行 间隔行（第1行，高度10px）
        mainPanel.add(new Spacer(), new GridConstraints(step++, 0, 1, 2,
                GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL,
                GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED,
                new Dimension(-1, 30), null, null, 0
        ));
        // System.out.println("mainPanel all add " + step + " swings...");
        return mainPanel;
    }

    /**
     * 第一行： 接口名称
     *
     * @param mainPanel mainPanel
     * @param row       row
     */
    private static void addApiNameRow(JPanel mainPanel, int row, String value) {

        // 1. add JLabel
        JLabel nameLabel = new JLabel("接口名称:");
        mainPanel.add(nameLabel, new GridConstraints(row, 0, 1, 1,
                GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE,
                GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED,
                null, null, null, 0
        ));
        // 2. add JBTextField
        JPanel fieldsPanel = new JPanel(new GridLayoutManager(1, 2, JBUI.emptyInsets(), 5, 5));
        JBTextField nameField = new JBTextField(value);
        fieldsPanel.add(nameField, new GridConstraints(
                0, 0, 1, 1,
                GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL,
                GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED,
                new Dimension(200, -1), null, null, 0
        ));
        // 3. send Button and listener
        JButton sendButton = new JButton("数据导出");
        sendButton.setIcon(AllIcons.ToolbarDecorator.Export);

        sendButton.addActionListener(e -> DialogFunction
                .postmanExportDialog(project, data, (String) envConfigComboBox.getSelectedItem()));

        fieldsPanel.add(sendButton, new GridConstraints(
                0, 1, 1, 1,
                GridConstraints.ANCHOR_EAST, GridConstraints.FILL_NONE,
                GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED,
                new Dimension(100, -1), null, null, 0
        ));
        mainPanel.add(fieldsPanel, new GridConstraints(row, 1, 1, 1,
                GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL,
                GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED,
                new Dimension(430, -1), null, null, 0
        ));
    }

    /**
     * 第二行： 环境变量选项
     *
     * @param mainPanel mainPanel
     * @param row       row
     */
    private static void addEnvironmentRow(JPanel mainPanel, int row) {
        // 标签 "运行环境"
        JLabel envLabel = new JLabel("运行环境:");
        mainPanel.add(envLabel, new GridConstraints(
                row, 0, 1, 1,
                GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE,
                GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED,
                null, null, null, 0
        ));
        // 下拉选择框
        String envName = "环境配置";
        Set<String> envNameSet = new LinkedHashSet<>();
        Map<String, String> savedVarsInitMap = ProjectConfigService.getInstance(project).getVariables();
        if (MapUtils.isNotEmpty(savedVarsInitMap)) {
            envNameSet.addAll(savedVarsInitMap.keySet());
        }
        envNameSet.add("None");
        envNameSet.add(envName);
        envConfigComboBox = new ComboBox<>(envNameSet.toArray(String[]::new));
        envConfigComboBox.setPreferredSize(new Dimension(150, 30));
        envConfigComboBox.setMaximumRowCount(10);
        DefaultListCellRenderer renderer = new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setText(value.toString());
                if (envName.equals(value)) {
                    label.setIcon(AllIcons.General.Settings);
                    label.setText(envName);
                }
                return label;
            }
        };
        envConfigComboBox.setRenderer(renderer);

        envConfigComboBox.addActionListener(e -> {
            if (e.getSource() != envConfigComboBox || !envName.equals(envConfigComboBox.getSelectedItem())) {
                return;
            }
            Window parentWindow = SwingUtilities.getWindowAncestor(envConfigComboBox);
            SwingUtilities.invokeLater(() -> {
                // 创建模态对话框
                AtomicReference<String> selectedItemNow = new AtomicReference<>("None");
                JDialog dialog = new JDialog(parentWindow, envName, Dialog.ModalityType.APPLICATION_MODAL);
                String[] columns = new String[]{"环境名称", "服务地址"};
                List<ParamInfo> paramInfoList = new ArrayList<>();
                Map<String, String> savedVarsMap = ProjectConfigService.getInstance(project).getVariables();
                if (MapUtils.isNotEmpty(savedVarsMap)) {
                    for (Map.Entry<String, String> entry : savedVarsMap.entrySet()) {
                        ParamInfo paramInfo = new ParamInfo();
                        paramInfo.setName(entry.getKey());
                        paramInfo.setValue(entry.getValue());
                        paramInfoList.add(paramInfo);
                    }
                }
                JPanel tablePanel = TableTabUtils.genTableTabButton(envName, columns, paramInfoList);
                // 创建按钮面板
                JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
                JButton cancelButton = new JButton("取消");
                JButton okButton = new JButton("确定");
                cancelButton.addActionListener(event -> dialog.dispose());
                okButton.addActionListener(event -> {
                    // 保存环境配置的逻辑
                    JTable table = findTableInPanel(tablePanel);
                    if (table != null) {
                        TableModel model = table.getModel();
                        ProjectConfigService configService = ProjectConfigService.getInstance(project);
                        String lastItemName = "None";
                        for (int i = 0; i < model.getRowCount(); i++) {
                            String envNameLocal = model.getValueAt(i, 0).toString();
                            if (StringUtils.isBlank(envNameLocal)) {
                                Messages.showErrorDialog("环境名称不能为空，请填写后再保存。", "提示");
                                return;
                            }
                            lastItemName = envNameLocal;
                            String envValueLocal = model.getValueAt(i, 1).toString();
                            // 只添加未存在的环境名
                            if (((DefaultComboBoxModel<String>) envConfigComboBox.getModel()).getIndexOf(envNameLocal) == -1) {
                                envConfigComboBox.addItem(envNameLocal);
                            }
                            // 更新 envConfigComboBox 的选项
                            configService.putVariable(envNameLocal, envValueLocal);
                        }
                        selectedItemNow.set(lastItemName);
                        // 关闭对话框
                        dialog.dispose();
                    }
                });

                buttonPanel.add(cancelButton);
                buttonPanel.add(okButton);

                // 将表格和按钮面板添加到对话框
                JPanel contentPanel = new JPanel(new BorderLayout());
                contentPanel.add(new JScrollPane(tablePanel), BorderLayout.CENTER);
                contentPanel.add(buttonPanel, BorderLayout.SOUTH);
                dialog.add(contentPanel);

                // 基于组件中心对齐
                dialog.pack();
                dialog.setLocationRelativeTo(parentWindow);
                dialog.addWindowListener(new WindowAdapter() {
                    @Override
                    public void windowClosed(WindowEvent e) {
                        envConfigComboBox.setSelectedItem(selectedItemNow.get());
                    }
                });
                dialog.setVisible(true);
            });
        });

        mainPanel.add(envConfigComboBox, new GridConstraints(
                row, 1, 1, 1,
                GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE,
                GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED,
                new Dimension(150, -1), null, null, 0
        ));
    }


    /**
     * 第三行： 三个输入框容器
     *
     * @param mainPanel mainPanel
     * @param row       row
     */
    private static void addApiUrlTextRow(JPanel mainPanel, JBTabbedPane tabbedPane, int row, String method, String url) {
        JPanel fieldsPanel = new JPanel(new GridLayoutManager(row, 3, JBUI.emptyInsets(), 5, 5));
        // 1. method ComboBox
        Set<String> methods = new LinkedHashSet<>();
        methods.add(method.toUpperCase());
        methods.addAll(MediatorConstant.METHODS);
        JComboBox<String> envComboBox = new ComboBox<>(methods.toArray(String[]::new));
        fieldsPanel.add(envComboBox, new GridConstraints(
                0, 0, 1, 1,
                GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE,
                GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED,
                new Dimension(100, -1), null, null, 0
        ));
        // 2. url TextField
        JBTextField urlField = new JBTextField();
        urlField.setText(url);
        fieldsPanel.add(urlField, new GridConstraints(
                0, 1, 1, 1,
                GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL,
                GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED,
                new Dimension(320, -1), null, null, 0
        ));
        // 3. send Button and listener
        JButton sendButton = new JButton("发送请求");
        // sendButton.setToolTipText("选择环境，点击发送 HTTP 请求");
        sendButton.setIcon(AllIcons.Actions.Execute);
        sendButton.addActionListener(e -> sendRequest(tabbedPane, urlField.getText(), (String) envComboBox.getSelectedItem()));
        fieldsPanel.add(sendButton, new GridConstraints(
                0, 2, 1, 1,
                GridConstraints.ANCHOR_EAST, GridConstraints.FILL_NONE,
                GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED,
                new Dimension(100, -1), null, null, 0
        ));

        mainPanel.add(fieldsPanel, new GridConstraints(row, 0, 1, 2,
                GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL,
                GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED,
                null, null, null, 0
        ));
    }

    /**
     * 第四行： 表格内容
     *
     * @param mainPanel  mainPanel
     * @param tabbedPane tabbedPane
     * @param startRow   startRow
     */
    private void addTablesSection(JPanel mainPanel, JBTabbedPane tabbedPane, int startRow) {
        // 添加四个选项卡
        java.util.List<ParamInfo> paramInfoList = new ArrayList<>();
        TableTabUtils.addTableTabButton(tabbedPane, MediatorConstant.PARAM, new String[]{"", "Key", "Value", "Description", ""}, data.getParams());
        TableTabUtils.addTableTabButton(tabbedPane, "Path", new String[]{"Segment", "Type"}, paramInfoList);
        if (data.isRequestBody()) {
            ParamInfo paramInfo = new ParamInfo();
            paramInfo.setName("Content-Type");
            paramInfo.setRequired(true);
            paramInfo.setValue("application/json");
            paramInfoList.add(paramInfo);
        }
        TableTabUtils.addTableTabButton(tabbedPane, MediatorConstant.HEADER, new String[]{"Name", "Value"}, paramInfoList);

        // 第二部分：JSON Body 编辑器
        String jsonData = "{}";
        for (ParamInfo pi : data.getParams()) {
            if (pi.isRequestBody() && StringUtils.isNotBlank(pi.getType()) && Objects.nonNull(pi.getEntityFields())) {
                Map<String, Object> paramMap = MediatorUtils.entity2Map(pi.getEntityFields().get(0));
                ObjectMapper mapper = JacksonUtils.newMapper().enable(SerializationFeature.INDENT_OUTPUT);
                try {
                    jsonData = MediatorConstant.ARRAY.equals(pi.getType()) ?
                            mapper.writeValueAsString(Collections.singletonList(paramMap)) : mapper.writeValueAsString(paramMap);
                    // TODO: 2023/4/16 暂时只支持最简单单一参数，后续再优化
                    break;
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        tabbedPane.addTab("Body", createJsonEditorPanel(jsonData));
        // 新增 Response 选项卡，使用 EditorEx，并设置为不可编辑
        responseEditorEx = TableTabUtils.generatorEditorEx("", JsonFileType.INSTANCE.getLanguage());
        responseEditorEx.setViewer(true);
        JPanel responsePanel = new JPanel(new BorderLayout());
        responsePanel.add(new JLabel("JSON"), BorderLayout.NORTH);
        responsePanel.add(new JBScrollPane(responseEditorEx.getComponent()), BorderLayout.CENTER);
        tabbedPane.addTab("Response", responsePanel);
        mainPanel.add(new JBScrollPane(tabbedPane), new GridConstraints(startRow, 0, 2, 2,
                GridConstraints.ANCHOR_CENTER,
                GridConstraints.FILL_BOTH,
                GridConstraints.SIZEPOLICY_CAN_GROW,
                GridConstraints.SIZEPOLICY_CAN_GROW,
                new Dimension(-1, 400), null, null, 0
        ));
    }

    /**
     * 发送请求的核心逻辑
     *
     * @param tabbedPane tabbedPane
     * @param method     method
     * @param url        url
     */
    private static void sendRequest(JBTabbedPane tabbedPane, String url, String method) {
        String bodyJson = "{}";
        Map<String, Object> paramMap = new HashMap<>();
        Map<String, Object> headerMap = new HashMap<>();
        for (int i = 0; i < tabbedPane.getTabCount(); i++) {
            String tabTitle = tabbedPane.getTitleAt(i);
            Component comp = tabbedPane.getComponentAt(i);
            if (comp instanceof JPanel) {
                switch (tabTitle) {
                    case "Body":
                        bodyJson = jsonEditorEx.getDocument().getText();
                        break;
                    case "Param":
                        paramMap = parserSelectedDataMap(findTableInPanel((JPanel) comp), 1);
                        break;
                    case "Header":
                        headerMap = parserSelectedDataMap(findTableInPanel((JPanel) comp), 0);
                        break;
                    default:
                        // TODO no used
                        break;
                }
            }
        }
        String baseUrlPrefix = "";
        Map<String, String> sendConfigVarsMap = ProjectConfigService.getInstance(project).getVariables();
        if (MapUtils.isNotEmpty(sendConfigVarsMap)) {
            final String envUrlName = (String) envConfigComboBox.getSelectedItem();
            if (StringUtils.isNotBlank(envUrlName) && sendConfigVarsMap.containsKey(envUrlName)) {
                baseUrlPrefix = sendConfigVarsMap.get(envUrlName);
            }
        }
        final String urlValue = baseUrlPrefix + (StringUtils.isBlank(url) ? data.getUrl() : OkHttpUtils.assemblyUrl(url, paramMap));
        final String httpMethod = StringUtils.isBlank(method) ? "GET" : method;
        String bodyJsonTmp = bodyJson;
        Map<String, Object> finalParamMap = paramMap;
        Headers headers = OkHttpUtils.convertMapToHeaders(headerMap);
        ProgressManager.getInstance().run(new Task.Backgroundable(null, "发送请求中...", false) {
            @Override
            public void run(@NotNull ProgressIndicator indicator) {
                try {
                    String result = null;
                    switch (method.toUpperCase()) {
                        case "GET":
                            result = OkHttpUtils.get(urlValue, finalParamMap, headers);
                            break;
                        case "POST":
                            if (data.isRequestBody()) {
                                result = OkHttpUtils.postJson(urlValue, bodyJsonTmp, headers);
                            } else {
                                result = OkHttpUtils.postForm(urlValue, finalParamMap, headers);
                            }
                            break;
                        case "PUT":
                            //result = OkHttpUtils.put(urlValue, finalParamMap, headers);
                            break;
                        case "DELETE":
                            result = OkHttpUtils.doDelete(urlValue, finalParamMap, headers);
                            break;
                        default:
                            System.err.println("Unsupported HTTP method: " + httpMethod);
                            return;
                    }
                    String finalResult = result;
                    SwingUtilities.invokeLater(() -> {
                        // 查找 Response 面板并填充内容
                        for (int i = 0; i < tabbedPane.getTabCount(); i++) {
                            if ("Response".equals(tabbedPane.getTitleAt(i))) {
                                // 自动格式化 JSON 并填充到 EditorEx
                                try {
                                    Gson gson = new GsonBuilder().setPrettyPrinting().create();
                                    JsonElement jsonElement = JsonParser.parseString(finalResult);
                                    String formattedJson = gson.toJson(jsonElement);
                                    responseEditorEx.getDocument().setText(formattedJson);
                                } catch (Exception e) {
                                    responseEditorEx.getDocument().setText(finalResult);
                                }
                                tabbedPane.setSelectedIndex(i);
                                break;
                            }
                        }
                    });
                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> Messages.showErrorDialog(ex.getMessage(), "异常"));
                }
            }
        });
    }


    private JPanel createJsonEditorPanel(String jsonText) {

        JPanel jsonPanel = new JPanel(new BorderLayout());

        JPanel headPanel = new JPanel(new BorderLayout(5, 5));
        JPanel headLeftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        JPanel headRightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 5));

        ButtonGroup group = new ButtonGroup();
        JRadioButton jsonOption = new JRadioButton("");
        jsonOption.setSelected(true);
        group.add(jsonOption);
        JLabel jsonLabel = createClickableLabel("JSON", jsonOption);
        headLeftPanel.add(jsonLabel);
        headLeftPanel.add(jsonOption);
        /*// TODO post raw
        JRadioButton rawsOption = new JRadioButton("");
        group.add(rawsOption);
        JLabel rawLabel = createClickableLabel("raw", rawsOption);
        headLeftPanel.add(rawLabel);
        headLeftPanel.add(rawsOption);*/
        JLabel beautyLabel = new JLabel("Beautify", SwingConstants.RIGHT);
        beautyLabel.setForeground(JBColor.BLUE.brighter());
        beautyLabel.setFont(beautyLabel.getFont().deriveFont(Font.PLAIN));
        beautyLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        headRightPanel.add(beautyLabel);

        headPanel.add(headLeftPanel, BorderLayout.WEST);
        headPanel.add(headRightPanel, BorderLayout.EAST);

        // 1. 创建 JSON 编辑器和设置, 配置 JSON 语法高亮
        jsonEditorEx = TableTabUtils.generatorEditorEx(StringUtils.isBlank(jsonText) ? "{}" : jsonText,
                JsonFileType.INSTANCE.getLanguage());

        // 3. 添加Beautify按钮+焦点丢失监听自动格式化
        beautyLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                formatJsonContent(jsonEditorEx);
            }
        });
        jsonEditorEx.addFocusListener(new FocusChangeListener() {
            @Override
            public void focusLost(@NotNull Editor editor) {
                formatJsonContent(editor);
            }
        });
        jsonPanel.add(headPanel, BorderLayout.NORTH);
        jsonPanel.add(new JBScrollPane(jsonEditorEx.getComponent()), BorderLayout.CENTER);

        return jsonPanel;
    }


    private void formatJsonContent(Editor editor) {
        Document document = editor.getDocument();
        String rawText = document.getText();
        try {
            // json test and reset
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            JsonElement jsonElement = JsonParser.parseString(rawText);
            String formattedJson = gson.toJson(jsonElement);
            ApplicationManager.getApplication().invokeLater(() -> {
                document.setText(formattedJson);
            });
        } catch (JsonSyntaxException ex) {
            Messages.showErrorDialog("Invalid JSON: " + ex.getMessage(), "Json Format Error");
        }
    }

    private static JLabel createClickableLabel(String text, JRadioButton radioButton) {
        JLabel label = new JLabel(text);
        label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        label.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                radioButton.setSelected(true);
            }
        });
        return label;
    }

    private static Map<String, Object> parserSelectedDataMap(JTable table, int tabIndex) {
        if (Objects.isNull(table)) {
            return new HashMap<>(0);
        }
        int selectedRows = table.getRowCount();
        if (selectedRows == 0) {
            return new HashMap<>(0);
        }
        TableModel model = table.getModel();
        Map<String, Object> paramMap = new HashMap<>();
        for (int i = 0; i < selectedRows; i++) {
            // 获取行数据（demo 第0列为参数名，第1列为值）
            String paramName = model.getValueAt(i, tabIndex).toString();
            paramMap.put(paramName, model.getValueAt(i, (tabIndex + 1)));
        }
        return paramMap;
    }

    private static JTable findTableInPanel(Container container) {
        for (Component comp : container.getComponents()) {
            if (comp instanceof JTable) {
                return (JTable) comp;
            } else if (comp instanceof Container) {
                JTable nestedTable = findTableInPanel((Container) comp);
                if (nestedTable != null) {
                    return nestedTable;
                }
            }
        }
        return null;
    }

    public void setData(ApiDetailData data) {
        ApiCustomLinerDialog.data = data;
    }

}

