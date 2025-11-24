package io.github.luons.idea.window.tool;

import com.intellij.ui.JBColor;

import javax.swing.*;
import java.awt.*;
import java.util.Date;

public class MessageBubble extends JPanel {

    public enum MessageType {USER, AI}

    private final String text;

    private final MessageType type;

    private final Date timestamp;

    public MessageBubble(String text, MessageType type, Date timestamp) {
        this.text = text;
        this.type = type;
        this.timestamp = timestamp;

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JTextArea textArea = new JTextArea(text);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setEditable(false);


        Color borderColor = new JBColor(JBColor.GRAY, JBColor.DARK_GRAY);

        JBColor primaryColor = new JBColor(0x181818, 0x323232);

        //textArea.setBackground(type == MessageType.USER ? new Color(0x409EFF) : new Color(0x3375BB));
        textArea.setBackground(type == MessageType.USER ? borderColor : primaryColor);

        textArea.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(JBColor.DARK_GRAY, 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        add(textArea, BorderLayout.CENTER);

        JLabel timeLabel = new JLabel(timestamp.toString());
        timeLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        add(timeLabel, BorderLayout.SOUTH);
    }
}

