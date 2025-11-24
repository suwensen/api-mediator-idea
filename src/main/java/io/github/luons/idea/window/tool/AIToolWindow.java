package io.github.luons.idea.window.tool;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.ComboBox;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.components.JBTextArea;
import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;
import com.intellij.util.ui.JBUI;
import com.intellij.util.ui.UIUtil;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.Date;

public class AIToolWindow {

    private final JPanel contentPanel;

    private final AIMessagePanel messagePanel;

    private final Project project;

    public AIToolWindow(Project project) {
        this.project = project;
        this.contentPanel = new JPanel(new BorderLayout());
        this.messagePanel = new AIMessagePanel();

        // Create input panel
        //JPanel inputPanel = createInputPanel2();
        // Add components to main panel
        contentPanel.add(new JBScrollPane(messagePanel), BorderLayout.CENTER);
        contentPanel.add(getComponetUi(), BorderLayout.SOUTH);
    }


    public JComponent getComponetUi() {

        JPanel fieldsPanelMain = new JPanel(new GridLayoutManager((2), (4), JBUI.emptyInsets(), 0, 0));
        JPanel fieldsPanel = new JPanel();
        JButton sendButton1 = new JButton("++");
        // sendButton.setToolTipText("选择环境，点击发送 HTTP 请求");
        sendButton1.setIcon(AllIcons.Actions.Execute);
        sendButton1.setPreferredSize(new Dimension(40, 25));
        fieldsPanel.add(sendButton1, BorderLayout.WEST);

        JButton sendButton2 = new JButton("==");
        sendButton2.setIcon(AllIcons.Actions.SetDefault);
        sendButton2.setPreferredSize(new Dimension(40, 25));
        fieldsPanel.add(sendButton2, BorderLayout.WEST);

        JButton sendButton3 = new JButton("--");
        sendButton3.setIcon(AllIcons.Actions.Help);
        sendButton3.setPreferredSize(new Dimension(40, 25));
        fieldsPanel.add(sendButton3, BorderLayout.WEST);

        // ai checkbox
        ComboBox<String> comboBox = new ComboBox<>(new String[]{"deepseek-v3", "GPT-4", "Claude", "Gemini"});
        comboBox.setSelectedItem("deepseek-v3");
        /*comboBox.setOpaque(false);
        comboBox.setBorder(null);*/
        fieldsPanel.add(comboBox, BorderLayout.EAST);

        fieldsPanelMain.add(fieldsPanel, new GridConstraints(
                0, 0, 1, 1,
                GridConstraints.ANCHOR_EAST, GridConstraints.FILL_HORIZONTAL,
                GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED,
                new Dimension(200, -1), null, null, 0
        ));

        JLayeredPane layeredPane = new JLayeredPane() {
            @Override
            public Dimension getPreferredSize() {
                Container parent = getParent();
                if (parent != null) {
                    int width = parent.getWidth();
                    int height = Math.min(100, Math.max(parent.getHeight(), 80));
                    return new Dimension(width, height);
                }
                return super.getPreferredSize();
            }
        };

        // 文本域（底层）
        JBTextArea textArea = new JBTextArea();
        textArea.setBackground(UIUtil.getTextFieldBackground());
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);

        // 将 textArea 包裹在 JBScrollPane 中
        JBScrollPane scrollPane = new JBScrollPane(textArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        layeredPane.add(scrollPane, JLayeredPane.DEFAULT_LAYER);

        // 浮动按钮（上层）
        JButton sendButton = new JButton();
        sendButton.setIcon(AllIcons.Icons.Ide.MenuArrowSelected);
        sendButton.setFont(JBUI.Fonts.smallFont());
        sendButton.setOpaque(false);
        sendButton.setBorder(null);
        sendButton.setVisible(true);
        layeredPane.add(sendButton, JLayeredPane.POPUP_LAYER);

        // 监听键盘事件
        textArea.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    if (e.isMetaDown() || e.isControlDown()) {
                        textArea.append("\n");
                        return;
                    }
                    String message = textArea.getText().trim();
                    if (!message.isEmpty()) {
                        handleSendMessage(e);
                        textArea.setText("");
                    }
                    e.consume();
                }
            }
        });

        // 监听文本变化，动态调整 textArea 的高度
        textArea.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                adjustTextAreaHeight();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                adjustTextAreaHeight();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                adjustTextAreaHeight();
            }

            private void adjustTextAreaHeight() {
                // 计算 textArea 的理想高度
                int preferredHeight = textArea.getPreferredSize().height;

                // 限制最大高度为 200
                int height = Math.min(preferredHeight, 200);
                height = Math.max(height, 100);
                // 设置 textArea 的高度
                textArea.setBounds(0, 0, layeredPane.getWidth(), height);

                // 调整 scrollPane 的高度
                scrollPane.setBounds(0, 0, layeredPane.getWidth(), height);
                // 调整 layeredPane 的高度
                layeredPane.setPreferredSize(new Dimension(layeredPane.getWidth(), height));
                layeredPane.revalidate();
            }
        });

        // 监听 layeredPane 大小变化
        layeredPane.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                // 获取 layeredPane 的当前大小
                int width = layeredPane.getWidth();
                int height = layeredPane.getHeight();

                height = Math.max(height, 70);
                // 调整 textArea 的大小和位置
                textArea.setBounds(0, 0, width, height);

                // 调整 scrollPane 的大小和位置
                scrollPane.setBounds(0, 0, width, height);

                // 调整 button 的位置（右下角）
                //int buttonSize = 30;
                //button.setBounds(width - buttonSize - 10, 10, buttonSize, buttonSize);
                // 调整 comboBox 的位置（右上角，在 button 下方）
                //sendButton.setBounds(width - 100, height - 30, 100, 30);
                int buttonSize = 20;
                int buttonRight = 80;
                sendButton.setBounds(width - buttonRight, height - buttonRight + buttonSize, 100, buttonSize);

            }
        });


        fieldsPanel.add(layeredPane, new GridConstraints(
                1, 0, 1, 1,
                GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL,
                GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED,
                new Dimension(200, -1), null, null, 0
        ));
        return fieldsPanel;
    }

    //private void handleSendMessage(ActionEvent e) {
    private void handleSendMessage(KeyEvent e) {
        JBTextArea source = (JBTextArea) e.getSource();
        String message = source.getText();

        if (!message.trim().isEmpty()) {
            // Add user message
            messagePanel.addMessage(new MessageBubble(
                    message,
                    MessageBubble.MessageType.USER,
                    new Date()
            ));

            source.setText("");

            // Simulate AI response (replace with actual API call)
            new Thread(() -> {
                try {
                    Thread.sleep(1000); // Simulate network delay

                    String response = "Here's a Java solution:\n\n" +
                            "public class Solution {\n" +
                            "    public static void main(String[] args) {\n" +
                            "        System.out.println(\"Hello from AI!\");\n" +
                            "    }\n" +
                            "}";

                    SwingUtilities.invokeLater(() -> {
                        messagePanel.addMessage(new MessageBubble(
                                response,
                                MessageBubble.MessageType.AI,
                                new Date()
                        ));
                    });
                } catch (InterruptedException ex) {
                    ex.printStackTrace();
                }
            }).start();
        }
    }

    public JComponent getContent() {
        return contentPanel;
    }
}
