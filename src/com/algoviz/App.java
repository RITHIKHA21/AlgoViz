package com.algoviz;

import com.algoviz.ui.shell.MainFrame;
import com.algoviz.ui.theme.Theme;

import javax.swing.SwingUtilities;

/** Entry point. All Swing work must start on the Event Dispatch Thread (EDT). */
public class App {
    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "lcd");   // crisper text on Windows
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            Theme.install();                 // must run before any component is created
            new MainFrame().setVisible(true);
        });
    }
}
