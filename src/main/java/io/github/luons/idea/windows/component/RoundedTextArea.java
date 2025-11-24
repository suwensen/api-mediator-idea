package io.github.luons.idea.windows.component;

import javax.swing.JTextArea;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.RoundRectangle2D;

public class RoundedTextArea extends JTextArea {
    private int arcWidth = 10;
    private int arcHeight = 10;
    private BubblePanel bubblePanel1;
    private boolean hasInit = false;
    private Dimension componentSize;
    private Container parent;
    private int initHeight;

    public RoundedTextArea() {
        super(1, 10);
        //启用自动换行
        setLineWrap(true);
        //启用按单词换行
        setWrapStyleWord(true);
        // 设置字体
        Font font = new Font("Serif", Font.BOLD, 16);
        setFont(font);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (!hasInit) {
            initComponent();
            hasInit = true;
        }
        g2.setColor(getBackground());
        RoundRectangle2D roundedRect = new RoundRectangle2D.Double(0, 0, componentSize.getWidth(), componentSize.getHeight(), arcWidth, arcHeight);
        g2.fill(roundedRect);
        super.paintComponent(g2);
        g2.dispose();
    }

    private void initComponent() {
        parent = getParent();
        addInitListener();
        initHeight = parent.getHeight() - 1;
        componentSize = new Dimension(parent.getWidth() - 1, initHeight);
    }

    private void addInitListener() {
        //添加内容变更监听器
        getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                adjustSizeAutoByContent();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                adjustSizeAutoByContent();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                adjustSizeAutoByContent();
            }
        });

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                // 处理大小变化事件
                Dimension newSize = e.getComponent().getBounds().getSize();
                System.out.println("JTextArea 大小变化: " + newSize);
            }
        });
    }

    public void adjustSizeAutoByContent() {
        int lineCount = getRealLineCount();
        int newHeight = getFontMetrics(getFont()).getHeight() * lineCount;
        System.out.println("lineCount:"+lineCount);
        System.out.println("newHeight:"+newHeight);
        if (newHeight > initHeight) {
            bubblePanel1.adjustHeightWithDecreaseValue(newHeight - initHeight);
            adjustHeight(newHeight);
        }else {
            bubblePanel1.initHeight();
            adjustHeight(initHeight);
        }
    }

    private void adjustHeight(int newHeight) {
        parent.setPreferredSize(new Dimension(parent.getWidth(), newHeight));
        componentSize.setSize(componentSize.getWidth(), newHeight);
        repaint();
    }

    public int getRealLineCount() {
        int lineCount = 0;
        String text = getText();
        String[] lines = text.split("\n");
        FontMetrics fontMetrics = getFontMetrics(getFont());
        int width = getWidth();

        for (String line : lines) {
            int lineWidth = fontMetrics.stringWidth(line);
            if (lineWidth > width) {
                int charsPerLine = (int) Math.floor((double) width / fontMetrics.charWidth(' '));
                int totalLines = (int) Math.ceil((double) lineWidth / (double) (charsPerLine * fontMetrics.charWidth(' ')));
                lineCount += totalLines - 1;
            }
            lineCount++;
        }

        return lineCount;
    }

    public void setBubblePanel(BubblePanel bubblePanel1) {
        this.bubblePanel1 = bubblePanel1;
    }
}

