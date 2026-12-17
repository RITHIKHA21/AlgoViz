package com.algoviz.ui.components;

import com.algoviz.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;

/** Small card with a label and a big monospaced number ("COMPARISONS  1,284"). */
public class StatTile extends Card {
    private final JLabel value = new JLabel("0");
    private JLabel label;

    public StatTile(String label, Color accent) {
        super(new BorderLayout(0, 4));
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        colors(Theme.SURFACE, Theme.BORDER);
        JLabel l = Card.eyebrow(label);
        this.label = l;
        l.setFont(Theme.uiBold(10f));
        value.setFont(Theme.mono(20f));
        value.setForeground(accent);
        add(l, BorderLayout.NORTH);
        add(value, BorderLayout.CENTER);
    }

    public void setValue(String v) { value.setText(v); }

    public void setLabel(String text) { label.setText(text.toUpperCase()); }

    public void setValue(long v) { value.setText(String.format("%,d", v)); }
}
