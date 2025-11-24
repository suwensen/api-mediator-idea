package io.github.luons.idea.windows.component;

import io.github.luons.idea.windows.datacenter.ConfigConstant;
import io.github.luons.idea.windows.ui.LiliCodeColor;
import io.github.luons.idea.windows.util.ConfigUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.Area;
import java.awt.geom.RoundRectangle2D;

public class BubblePanel extends JPanel {

    private String text;
    private Color backgroundColor;
    private boolean hasInit = false;

    //中间绘制的气泡组件的大小
    private Dimension componentSize;

    private int borderSize;
    private Container parent;
    private int initHeight;
    private int initParentHeight;

    //父Panel
//    private boolean isLeftAligned; // true for left-aligned, false for right-aligned

    public BubblePanel() {
        this.text = "对话框";
        this.backgroundColor = LiliCodeColor.mainColor;
        //        this.isLeftAligned = false;
        setOpaque(false); // 使面板透明，以便我们可以绘制自己的背景
    }

    public BubblePanel(String text, Color backgroundColor, boolean isLeftAligned) {
        this.text = text;
        this.backgroundColor = backgroundColor;
//        this.isLeftAligned = isLeftAligned;
        setOpaque(false); // Make the panel transparent so we can draw our own background
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (!hasInit) {
            //没有初始化就初始化
            componentInit();
            hasInit = true;
        }
        RoundRectangle2D.Double body = new RoundRectangle2D.Double(borderSize, 0, componentSize.getWidth(), componentSize.getHeight(), 15, 15);
        Area bubbleShape = new Area(body);
        g2d.setColor(backgroundColor);
        g2d.fill(bubbleShape);
        // 绘制边框
        g2d.setStroke(new BasicStroke(2));
        g2d.setColor(backgroundColor.darker());
        g2d.draw(bubbleShape);

        // Draw the text
//        g2d.setColor(Color.BLACK);
//        g2d.setFont(getFont());
//        FontMetrics fm = g2d.getFontMetrics();
////        int textX = isLeftAligned ? 20 : 20; // Adjust based on alignment and padding
//        int textX = 20; // Adjust based on alignment and padding
//        int textY = (20 + fm.getAscent()) / 2 - fm.getDescent() / 2;
//        g2d.drawString(text, textX, textY);

        g2d.dispose();
    }

    private void componentInit() {
        parent = getParent();
        //边框的初始化大小
        borderSize = ConfigUtil.getIntValue(ConfigConstant.mainCenterPanel_bubblePanel1_borderSize);
        componentSize = calculateInitSize();
        //监听父组件大小变化，并自动调整当前组件的大小
        getParent().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                super.componentResized(e);
                Dimension size = e.getComponent().getSize();
                int realWidth = (int) (size.getWidth() - borderSize * 2);
                adjustWidth(realWidth);
            }
        });
    }

    private Dimension calculateInitSize() {
        //组件的初始化大小
        int width = parent.getWidth() - borderSize * 2;
        int southPanelHeight = ConfigUtil.getIntValue(ConfigConstant.mainCenterPanel_emptyPanel1_emptyHeight);
        int height = parent.getHeight() - southPanelHeight - borderSize;
        initHeight = height;
        initParentHeight = parent.getHeight();
        return new Dimension(width, height);
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int textWidth = fm.stringWidth(text) + 40; // Add some padding
        int textHeight = fm.getHeight() + 20; // Add some padding
        return new Dimension(textWidth, textHeight);
    }


    /**
     * 容器大小调整
     */
    public void adjustSize(int width, int height) {
        componentSize = new Dimension(width, height);
//        setSize(componentSize);
        repaint();
    }

    public void adjustWidth(int width) {
        componentSize.setSize(width, componentSize.getHeight());
        repaint();
    }

    public void adjustHeightWithDecreaseValue(int decreaseHeightValue) {
        setPreferredSize(new Dimension(componentSize.width, initHeight - decreaseHeightValue));
        adjustSize(componentSize.width, initHeight - decreaseHeightValue);
    }

    public void initHeight() {
        setPreferredSize(new Dimension(componentSize.width, initHeight));
        adjustSize(componentSize.width, initHeight);
    }




    /* GETSET */
    public String getText() {
        return text;
    }

    public BubblePanel setText(String text) {
        this.text = text;
        return this;
    }

    public Color getBackgroundColor() {
        return backgroundColor;
    }

    public BubblePanel setBackgroundColor(Color backgroundColor) {
        this.backgroundColor = backgroundColor;
        return this;
    }

    public boolean isHasInit() {
        return hasInit;
    }

    public BubblePanel setHasInit(boolean hasInit) {
        this.hasInit = hasInit;
        return this;
    }

    public Dimension getComponentSize() {
        return componentSize;
    }

    public BubblePanel setComponentSize(Dimension componentSize) {
        this.componentSize = componentSize;
        return this;
    }

    public int getBorderSize() {
        return borderSize;
    }

    public BubblePanel setBorderSize(int borderSize) {
        this.borderSize = borderSize;
        return this;
    }
}
