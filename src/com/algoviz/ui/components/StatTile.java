package com.algoviz.ui.components;

import com.algoviz.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;

/** One readout cell: a quiet label over a monospaced number. Several sit side by side in one panel. */
public class StatTile extends JPanel {
    private final JLabel value = new JLabel("0");
    private JLabel label;

    public StatTile(String label, Color accent) {
        super(new BorderLayout(0, 4));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(11, 14, 12, 14));
        JLabel l = new JLabel(label);
        this.label = l;
        l.setFont(Theme.ui(12f));
        l.setForeground(Theme.TEXT_MUTED);
        value.setFont(Theme.mono(21f));
        value.setForeground(accent);
        add(l, BorderLayout.NORTH);
        add(value, BorderLayout.CENTER);
    }

    public void setValue(String v) { value.setText(v); }

    public void setLabel(String text) { label.setText(text); }

    public void setValue(long v) { value.setText(String.format("%,d", v)); }
}
