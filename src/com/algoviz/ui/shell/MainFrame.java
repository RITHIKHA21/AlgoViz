package com.algoviz.ui.shell;

import com.algoviz.ui.views.HomeView;
import com.algoviz.ui.views.PathfindingView;
import com.algoviz.ui.views.SortingView;
import com.algoviz.ui.components.EmptyState;
import com.algoviz.ui.components.PageHeader;
import com.algoviz.ui.theme.Icons;
import com.algoviz.ui.theme.Icons.Glyph;
import com.algoviz.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.List;

/**
 * App shell: sidebar on the left, a CardLayout "page stack" on the right.
 * Each screen is registered once with an id; the sidebar switches cards by id.
 */
public class MainFrame extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Sidebar sidebar = new Sidebar(id -> cards.show(content, id));

    public MainFrame() {
        super("AlgoViz - Algorithm Visualizer");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImages(appIcons());
        content.setBackground(Theme.BG);

        sidebar.addSection("Explore");
        page("home", "Home", Glyph.HOME, "1", new HomeView(id -> sidebar.select(id)));
        page("sorting", "Sorting", Glyph.BARS, "2", new SortingView());
        page("path", "Pathfinding", Glyph.GRID, "3", new PathfindingView());
        page("ds", "Data Structures", Glyph.TREE, "4",
                comingSoon(Glyph.TREE, "Data Structures",
                        "BSTs, heaps, linked lists, stacks and queues, animated as you insert and delete. Coming in Phase 4."));
        sidebar.addSection("Compare");
        page("race", "Race Mode", Glyph.RACE, "5",
                comingSoon(Glyph.RACE, "Race Mode",
                        "Run several algorithms on the same input side by side and see which one finishes first. Coming in Phase 5."));
        sidebar.addSection("Project");
        page("about", "About", Glyph.INFO, "6",
                comingSoon(Glyph.INFO, "About AlgoViz",
                        "Architecture, design patterns and credits. Coming in Phase 6."));

        JPanel root = new JPanel(new BorderLayout());
        root.add(sidebar, BorderLayout.WEST);
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);
        installNavShortcuts();

        sidebar.select("home");
        // Fit the screen: Windows display scaling (e.g. 150%) can leave as little as ~1280 x 720 logical pixels.
        Rectangle usable = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setMinimumSize(new Dimension(Math.min(1000, usable.width), Math.min(640, usable.height)));
        setSize(Math.min(1400, usable.width), Math.min(880, usable.height));
        setLocationRelativeTo(null);
        if (usable.width < 1440 || usable.height < 860) setExtendedState(MAXIMIZED_BOTH);
    }

    private void page(String id, String label, Glyph glyph, String key, JComponent view) {
        content.add(view, id);
        sidebar.addItem(id, label, glyph, key);
    }

    private static JComponent withHeader(String title, String subtitle, JComponent body) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.BG);
        p.add(new PageHeader(title, subtitle), BorderLayout.NORTH);
        p.add(body, BorderLayout.CENTER);
        return p;
    }

    private static JComponent comingSoon(Glyph glyph, String title, String hint) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.BG);
        p.add(new EmptyState(glyph, title, hint), BorderLayout.CENTER);
        return p;
    }

    /** Ctrl+1..6 jumps between screens from anywhere in the window. */
    private void installNavShortcuts() {
        JRootPane rp = getRootPane();
        List<String> ids = sidebar.ids();
        for (int i = 0; i < ids.size(); i++) {
            String id = ids.get(i);
            KeyStroke ks = KeyStroke.getKeyStroke(KeyEvent.VK_1 + i, KeyEvent.CTRL_DOWN_MASK);
            rp.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(ks, "nav-" + id);
            rp.getActionMap().put("nav-" + id, new AbstractAction() {
                @Override public void actionPerformed(java.awt.event.ActionEvent e) { sidebar.select(id); }
            });
        }
    }

    /** Render the logo glyph at several sizes so Windows picks a sharp one for the taskbar and title bar. */
    private static List<Image> appIcons() {
        return List.of(16, 32, 48, 64).stream().map(s -> {
            java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(s, s, java.awt.image.BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = Theme.smooth(img.createGraphics());
            g.setColor(Theme.BG);
            g.fill(new java.awt.geom.RoundRectangle2D.Double(0, 0, s, s, s * 0.3, s * 0.3));
            Icons.paint(g, Glyph.LOGO, s * 0.1, s * 0.1, s * 0.8, Theme.ACCENT);
            g.dispose();
            return (Image) img;
        }).toList();
    }
}
