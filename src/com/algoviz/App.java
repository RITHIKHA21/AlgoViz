package com.algoviz;

import com.algoviz.ui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Entry point. All Swing work must start on the Event Dispatch Thread (EDT). */
public class App {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // fall back to the default Metal look and feel
        }
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
