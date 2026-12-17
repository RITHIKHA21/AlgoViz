package com.algoviz.ui.components;

import com.algoviz.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;

/** Title + subtitle at the top of every screen, with an optional slot on the right for actions. */
public class PageHeader extends JPanel {
    private final JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.GAP, 0));

    public PageHeader(String title, String subtitle) {
        super(new BorderLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(26, 32, 14, 32));

        JLabel t = new JLabel(title);
        t.setFont(Theme.display(28f));
        t.setForeground(Theme.TEXT);
        JLabel s = new JLabel(subtitle);
        s.setFont(Theme.ui(14f));
        s.setForeground(Theme.TEXT_MUTED);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(t);
        text.add(Box.createVerticalStrut(4));
        text.add(s);

        actions.setOpaque(false);
        add(text, BorderLayout.CENTER);
        add(actions, BorderLayout.EAST);
    }

    public PageHeader action(JComponent c) { actions.add(c); return this; }
}
