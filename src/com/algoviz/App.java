package com.algoviz;

import com.algoviz.ui.shell.MainFrame;
import com.algoviz.ui.shell.Splash;
import com.algoviz.ui.theme.Theme;

import javax.swing.SwingUtilities;
import java.util.Arrays;

/** Entry point. All Swing work must start on the Event Dispatch Thread (EDT). */
public class App {
    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "lcd");   // crisper text on Windows
        System.setProperty("swing.aatext", "true");
        boolean splash = !Arrays.asList(args).contains("--no-splash");
        SwingUtilities.invokeLater(() -> {
            Theme.install();                 // must run before any component is created
            MainFrame frame = new MainFrame();
            if (splash) new Splash(() -> frame.setVisible(true)).begin();
            else frame.setVisible(true);
        });
    }
}
