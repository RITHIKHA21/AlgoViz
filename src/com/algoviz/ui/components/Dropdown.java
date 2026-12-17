package com.algoviz.ui.components;

import com.algoviz.ui.theme.Theme;

import javax.swing.*;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Themed JComboBox: rounded field, chevron, dark popup list with hover rows.
 * Only the UI delegate is replaced, so it is still a normal JComboBox to the rest of the code.
 */
public class Dropdown<T> extends JComboBox<T> {
    private boolean hover;

    @SafeVarargs
    public Dropdown(T... items) {
        super(items);
        setUI(new UI());
        setFont(Theme.ui(13f));
        setForeground(Theme.TEXT);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 6));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setMaximumRowCount(12);
        setRenderer(new Row());
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e)  { hover = false; repaint(); }
        });
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(Math.max(d.width + 18, 150), 36);
    }

    /** Selected item, typed. */
    @SuppressWarnings("unchecked")
    public T selected() { return (T) getSelectedItem(); }

    private final class UI extends BasicComboBoxUI {
        @Override
        public void paint(Graphics g, JComponent c) {
            Graphics2D g2 = Theme.smooth(g.create());
            int w = c.getWidth(), h = c.getHeight();
            RoundRectangle2D r = new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, Theme.RADIUS, Theme.RADIUS);
            g2.setColor(hover || isPopupVisible(comboBox) ? Theme.SURFACE_HI2 : Theme.SURFACE_HI);
            g2.fill(r);
            g2.setColor(isPopupVisible(comboBox) ? Theme.ACCENT_DIM : Theme.BORDER);
            g2.draw(r);

            Object v = comboBox.getSelectedItem();
            String text = v == null ? "" : v.toString();
            g2.setFont(comboBox.getFont());
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(comboBox.isEnabled() ? Theme.TEXT : Theme.TEXT_FAINT);
            g2.drawString(text, 14, (h - fm.getHeight()) / 2 + fm.getAscent());

            // chevron
            double cx = w - 18, cy = h / 2.0;
            Path2D p = new Path2D.Double();
            p.moveTo(cx - 4, cy - 2); p.lineTo(cx, cy + 2); p.lineTo(cx + 4, cy - 2);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(Theme.TEXT_MUTED);
            g2.draw(p);
            g2.dispose();
        }

        @Override
        protected JButton createArrowButton() {
            JButton b = new JButton();           // invisible: we draw the chevron ourselves
            b.setOpaque(false);
            b.setContentAreaFilled(false);
            b.setBorderPainted(false);
            b.setFocusable(false);
            b.setPreferredSize(new Dimension(30, 30));
            return b;
        }

        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup p = new BasicComboPopup(comboBox) {
                @Override protected void configurePopup() {
                    super.configurePopup();
                    setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(Theme.BORDER),
                            BorderFactory.createEmptyBorder(4, 4, 4, 4)));
                    setBackground(Theme.SURFACE_HI);
                }
            };
            p.getList().setBackground(Theme.SURFACE_HI);
            p.getList().setSelectionBackground(Theme.SURFACE_HI2);
            p.getList().setSelectionForeground(Theme.ACCENT);
            return p;
        }

        @Override public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) { }
    }

    private static final class Row extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, false);
            l.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));
            l.setFont(Theme.ui(13f));
            l.setBackground(isSelected ? Theme.SURFACE_HI2 : Theme.SURFACE_HI);
            l.setForeground(isSelected ? Theme.ACCENT : Theme.TEXT);
            return l;
        }
    }
}
