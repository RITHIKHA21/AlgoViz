package com.algoviz.ui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    public MainFrame() {
        super("AlgoViz - Algorithm Visualizer");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Sorting", new SortingTab());
        tabs.addTab("Pathfinding", placeholder("Phase 2: grid, walls, BFS / Dijkstra / A*"));
        tabs.addTab("Data Structures", placeholder("Phase 3: BST, Heap, Linked List"));

        setContentPane(tabs);
        pack();
        setLocationRelativeTo(null);
    }

    private static JComponent placeholder(String text) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(l.getFont().deriveFont(Font.ITALIC, 16f));
        return l;
    }
}
