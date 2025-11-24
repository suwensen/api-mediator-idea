package io.github.luons.idea.window.tool;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class AIMessagePanel extends JPanel {

    private final List<MessageBubble> messages = new ArrayList<>();

    public AIMessagePanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        // setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    }

    public void addMessage(MessageBubble message) {
        messages.add(message);
        add(message);
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
    }
}
