package com.algoviz.ui.components;

import com.algoviz.core.AlgoInfo;
import com.algoviz.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;

/**
 * Right-hand column shared by every module: stat tiles, an "about" card with the
 * complexity facts, and the pseudocode listing with the current line highlighted.
 */
public class InfoPanel extends JPanel {
    public static final int WIDTH = 340;

    private final StatTile[] tiles;
    private final JLabel title = new JLabel();
    private final JTextArea summary = new JTextArea();
    private final JPanel facts = new JPanel(new GridLayout(0, 3, 10, 10));
    private final CodeView code = new CodeView();
    private final JLabel codeTitle = Card.eyebrow("Pseudocode");

    public InfoPanel(String[] statNames, Color[] statColors) { this(statNames, statColors, WIDTH); }

    public InfoPanel(String[] statNames, Color[] statColors, int width) {
        setOpaque(false);
        setLayout(new BorderLayout(0, 12));
        setPreferredSize(new Dimension(width, 0));

        JPanel stats = new Card(new GridLayout(1, statNames.length, 0, 0)) {
            @Override protected void paintChildren(Graphics g) {     // hairlines between readouts
                super.paintChildren(g);
                g.setColor(Theme.BORDER);
                for (int i = 1; i < getComponentCount(); i++) {
                    int x = getComponent(i).getX();
                    g.fillRect(x, 12, 1, getHeight() - 24);
                }
            }
        };
        stats.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 2));
        tiles = new StatTile[statNames.length];
        for (int i = 0; i < statNames.length; i++) {
            tiles[i] = new StatTile(statNames[i], statColors[i]);
            stats.add(tiles[i]);
        }

        Card about = new Card(new BorderLayout(0, 10));
        title.setFont(Theme.display(17f));
        title.setForeground(Theme.TEXT);
        summary.setFont(Theme.ui(12.5f));
        summary.setForeground(Theme.TEXT_MUTED);
        summary.setLineWrap(true);              // JTextArea wraps reliably; HTML labels do not
        summary.setWrapStyleWord(true);
        summary.setEditable(false);
        summary.setFocusable(false);
        summary.setOpaque(false);
        summary.setBorder(null);
        facts.setOpaque(false);
        JPanel top = new JPanel(new BorderLayout(0, 6));
        top.setOpaque(false);
        top.add(title, BorderLayout.NORTH);
        top.add(summary, BorderLayout.CENTER);
        about.add(top, BorderLayout.NORTH);
        about.add(facts, BorderLayout.CENTER);

        Card codeCard = new Card(new BorderLayout(0, 10));
        codeCard.add(codeTitle, BorderLayout.NORTH);
        JScrollPane sp = ModernScrollBarUI.scroll(code);
        codeCard.add(sp, BorderLayout.CENTER);

        JPanel upper = new JPanel(new BorderLayout(0, 12));
        upper.setOpaque(false);
        upper.add(stats, BorderLayout.NORTH);
        upper.add(about, BorderLayout.CENTER);

        add(upper, BorderLayout.NORTH);
        add(codeCard, BorderLayout.CENTER);
    }

    public void setInfo(String name, AlgoInfo info) {
        title.setText(name);
        summary.setText(info.summary());
        facts.removeAll();
        for (AlgoInfo.Fact f : info.facts()) facts.add(fact(f));
        facts.revalidate();
        facts.repaint();
        code.setCode(info.code());
        revalidate();
    }

    public void setCodeTitle(String t) { codeTitle.setText(t); }

    public void setCode(String[] lines) { code.setCode(lines); }

    public void setLine(int line) { code.setActive(line); }

    public void setStat(int i, String v) { tiles[i].setValue(v); }

    public void setStat(int i, long v) { tiles[i].setValue(v); }

    public void setStatLabel(int i, String label) { tiles[i].setLabel(label); }

    private static JComponent fact(AlgoInfo.Fact f) {
        JPanel p = new JPanel(new BorderLayout(0, 2));
        p.setOpaque(false);
        JLabel l = new JLabel(f.label());
        l.setFont(Theme.ui(11.5f));
        l.setForeground(Theme.TEXT_MUTED);
        JLabel v = new JLabel(f.value());
        v.setFont(Theme.mono(13f));
        v.setForeground(Theme.TEXT);
        p.add(l, BorderLayout.NORTH);
        p.add(v, BorderLayout.CENTER);
        return p;
    }
}
