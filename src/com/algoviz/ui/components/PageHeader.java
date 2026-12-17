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
        setBorder(BorderFactory.createEmptyBorder(20, 32, 14, 32));

        JLabel t = new JLabel(title);
        t.setFont(Theme.display(24f));
        t.setForeground(Theme.TEXT);
        JLabel s = new JLabel(subtitle);
        s.setFont(Theme.ui(13.5f));
        s.setForeground(Theme.TEXT_MUTED);

        // title and subtitle share one line, so the workspace below gets the height
        JPanel text = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)) {
            @Override public int getBaseline(int w, int h) { return t.getBaseline(t.getWidth(), t.getHeight()); }
        };
        text.setOpaque(false);
        s.setBorder(BorderFactory.createEmptyBorder(9, 16, 0, 0));
        text.add(t);
        text.add(s);

        actions.setOpaque(false);
        add(text, BorderLayout.CENTER);
        add(actions, BorderLayout.EAST);
    }

    public PageHeader action(JComponent c) { actions.add(c); return this; }
}
