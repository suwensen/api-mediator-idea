package io.github.luons.idea.windows.component;

import io.github.luons.idea.windows.datacenter.ConfigConstant;
import io.github.luons.idea.windows.util.ConfigUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Rectangle2D;

public class EmptyPanel extends JPanel {

    private boolean hasInit = false;
    private Dimension componentSize;
    private Container parent;


    public EmptyPanel(){
        setOpaque(false); // 使面板透明，以便我们可以绘制自己的背景
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D graphics2D = (Graphics2D) g;
        if (!hasInit) {
            initComponent();
            hasInit = true;
        }
        //绘制矩形
        Rectangle2D.Double body = new Rectangle2D.Double(0,0,componentSize.getWidth(),componentSize.getHeight());
        graphics2D.setColor(Color.GREEN);
//        graphics2D.setColor(LiliCodeColor.borderColor);
        graphics2D.fill(body);
        graphics2D.draw(body);

        graphics2D.dispose();
    }

    private void initComponent() {
        parent = getParent();
        int width = parent.getWidth();
        int height = ConfigUtil.getIntValue(ConfigConstant.mainCenterPanel_emptyPanel1_emptyHeight);
        componentSize = new Dimension(width, height);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(0,0);
    }
}
