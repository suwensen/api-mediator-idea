package io.github.luons.idea.swing;

import com.intellij.icons.AllIcons;
import com.intellij.ide.highlighter.HighlighterFactory;
import com.intellij.lang.Language;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.EditorFactory;
import com.intellij.openapi.editor.EditorSettings;
import com.intellij.openapi.editor.colors.EditorColorsManager;
import com.intellij.openapi.editor.ex.EditorEx;
import com.intellij.openapi.editor.highlighter.EditorHighlighter;
import com.intellij.openapi.fileTypes.SyntaxHighlighterFactory;
import com.intellij.ui.ScrollPaneFactory;
import com.intellij.ui.table.JBTable;
import io.github.luons.idea.constant.MediatorConstant;
import io.github.luons.idea.parser.entity.ParamInfo;
import io.github.luons.idea.utils.MediatorUtils;
import org.apache.commons.lang3.StringUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class TableTabUtils {

    /**
     * 生成表格Panel
     *
     * @param title     title
     * @param columns   columns
     * @param paramList paramList
     * @return JPanel
     */
    public static JPanel genTableTabButton(String title, String[] columns, java.util.List<ParamInfo> paramList) {

        JPanel tablePanel = new JPanel(new BorderLayout());
        // 1. 创建操作按钮工具栏
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        JLabel addLabel = new JLabel(AllIcons.General.Add, SwingConstants.LEFT);
        JLabel remLabel = new JLabel(AllIcons.General.Remove, SwingConstants.LEFT);
        boolean checkbox = MediatorConstant.PARAM.equals(title);
        // 2. 创建表格模型
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return (columnIndex == 0 && checkbox) ? Boolean.class : Object.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return true;
            }
        };
        // 3. 创建表格并应用样式
        JBTable table = new JBTable(model);
        table.setStriped(true);
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setPreferredScrollableViewportSize(new Dimension(430, 200));
        // 4. 配置复选框列
        if (checkbox) {
            TableColumn checkBoxColumn = table.getColumnModel().getColumn(0);
            checkBoxColumn.setCellRenderer(table.getDefaultRenderer(Boolean.class));
            checkBoxColumn.setCellEditor(table.getDefaultEditor(Boolean.class));
        }
        // 5. 填充数据
        if (paramList != null && paramList.size() > 0) {
            for (ParamInfo param : paramList) {
                if (MediatorConstant.PARAM.equals(title) && !param.isRequestBody()) {
                    Object valueTmp = MediatorUtils.isNumericType(param.getType()) ? 0 : param.getName();
                    Object[] objects = new Object[]{param.isRequired(), param.getName(), valueTmp, param.getComment()};
                    model.addRow(objects);
                    //} else if (MediatorConstant.HEADER.equals(title)) {
                } else if (MediatorConstant.HEADER.equals(title) || "环境配置".equals(title)) {
                    Object[] objects = new Object[]{param.getName(), param.getValue()};
                    model.addRow(objects);
                }
            }
            // 设置列宽
            if (columns.length > 3) {
                TableColumnModel columnModel = table.getColumnModel();
                columnModel.getColumn(0).setPreferredWidth(40);
                columnModel.getColumn(1).setPreferredWidth(100);
                columnModel.getColumn(2).setPreferredWidth(100);
                columnModel.getColumn(4).setPreferredWidth(40);
                columnModel.getColumn(0).setMinWidth(40);
                columnModel.getColumn(0).setMaxWidth(40);
                columnModel.getColumn(4).setMinWidth(40);
                columnModel.getColumn(4).setMaxWidth(40);
            }
        }
        // 4. 按钮事件绑定，添加空行
        addLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                model.addRow(new Object[columns.length]);
                scrollToLastRow(table);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                //addLabel.hovered = true;
                addLabel.repaint();
                addLabel.setToolTipText("参数添加");
            }
        });
        remLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                int selectedRow = table.getSelectedRow();
                if (selectedRow != -1 && !table.isEditing()) {
                    model.removeRow(selectedRow);
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                //addLabel.hovered = true;
                remLabel.repaint();
                remLabel.setToolTipText("参数移除");
            }
        });
        // 6. 组装界面
        buttonPanel.add(addLabel);
        buttonPanel.add(new JLabel(""));
        buttonPanel.add(remLabel);
        tablePanel.add(buttonPanel, BorderLayout.NORTH);
        tablePanel.add(ScrollPaneFactory.createScrollPane(table), BorderLayout.CENTER);
        return tablePanel;
    }

    /**
     * addTableTab 方法实现
     */
    public static void addTableTabButton(JTabbedPane tabbedPane, String title, String[] columns, java.util.List<ParamInfo> paramList) {
        tabbedPane.addTab(title, genTableTabButton(title, columns, paramList));
    }

    /**
     * 生成EditorEx编辑框
     *
     * @param textData     textData
     * @param jsonLanguage 美化语言
     * @return EditorEx
     */
    public static EditorEx generatorEditorEx(String textData, Language jsonLanguage) {
        // 1. 创建 JSON 编辑器和设置
        EditorFactory editorFactory = EditorFactory.getInstance();
        Document document = editorFactory.createDocument(StringUtils.isBlank(textData) ? "" : textData);
        EditorEx editorEx = (EditorEx) editorFactory.createEditor(document);

        // 配置编辑器参数
        EditorSettings settings = editorEx.getSettings();
        settings.setUseSoftWraps(true);
        settings.setLineNumbersShown(true);
        settings.setFoldingOutlineShown(true);
        settings.setWrapWhenTypingReachesRightMargin(true);
        //settings.setUseCustomSoftWrapIndent(true);
        settings.setUseSoftWraps(true);
        // settings.setSoftMargins(Collections.singletonList(1));
        // 2. 配置 JSON 语法高亮
        // Language jsonLanguage = JsonFileType.INSTANCE.getLanguage();
        EditorHighlighter highlighter = HighlighterFactory.createHighlighter(
                SyntaxHighlighterFactory.getSyntaxHighlighter(jsonLanguage, null, null),
                EditorColorsManager.getInstance().getGlobalScheme()
        );
        editorEx.setHighlighter(highlighter);
        return editorEx;
    }

    private static void scrollToLastRow(JTable table) {
        int lastRow = table.getRowCount() - 1;
        if (lastRow < 0) {
            return;
        }
        Rectangle rect = table.getCellRect(lastRow, 0, true);
        table.scrollRectToVisible(rect);
    }


}
