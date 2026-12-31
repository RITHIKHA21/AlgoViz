package com.algoviz.ui.theme;

import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import java.awt.*;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * The design system: every colour, font, radius and spacing value in the app lives here.
 * Components never write {@code new Color(...)} themselves; they read these tokens,
 * so restyling the whole app is a one-file change.
 */
public final class Theme {
    private Theme() {}

    // ---- Colour tokens: "lab instrument" dark palette --------------------------------
    public static final Color BG          = hex(0x0E1016);
    public static final Color SURFACE     = hex(0x161A23);
    public static final Color SURFACE_HI  = hex(0x1E2330);
    public static final Color SURFACE_HI2 = hex(0x272D3D);
    public static final Color BORDER      = hex(0x2A3040);
    public static final Color TEXT        = hex(0xE7EAF2);
    public static final Color TEXT_MUTED  = hex(0x8A92A6);
    public static final Color TEXT_FAINT  = hex(0x5A6276);

    public static final Color ACCENT      = hex(0x35E0B0);   // phosphor teal
    public static final Color ACCENT_DIM  = hex(0x1F8F72);
    public static final Color AMBER       = hex(0xFFB547);   // compare / frontier
    public static final Color CORAL       = hex(0xFF5D73);   // swap / write
    public static final Color VIOLET      = hex(0x9B7BFF);   // pivot / special
    public static final Color SKY         = hex(0x4FB3FF);   // info

    public static final Color BAR_TOP     = hex(0x5A6F9E);
    public static final Color BAR_BOTTOM  = hex(0x34436A);

    // ---- Shape and spacing ------------------------------------------------------------
    public static final int RADIUS_SM = 8;
    public static final int RADIUS    = 12;
    public static final int RADIUS_LG = 18;
    public static final int GAP       = 8;    // base spacing unit; use multiples of it

    // ---- Typography ------------------------------------------------------------------
    private static final String DISPLAY_FAMILY = pick("Bahnschrift", "Segoe UI", Font.SANS_SERIF);
    private static final String UI_FAMILY      = pick("Segoe UI", Font.SANS_SERIF);
    private static final String MONO_FAMILY    = pick("Cascadia Mono", "Consolas", Font.MONOSPACED);

    public static Font display(float size) { return new Font(DISPLAY_FAMILY, Font.BOLD, 1).deriveFont(size); }
    public static Font ui(float size)      { return new Font(UI_FAMILY, Font.PLAIN, 1).deriveFont(size); }
    public static Font uiBold(float size)  { return new Font(UI_FAMILY, Font.BOLD, 1).deriveFont(size); }
    public static Font mono(float size)    { return new Font(MONO_FAMILY, Font.PLAIN, 1).deriveFont(size); }

    // ---- Helpers ---------------------------------------------------------------------
    public static Color hex(int rgb) { return new Color(rgb); }

    /** Same colour with a new alpha (0-255): used for glows, hovers and translucent fills. */
    public static Color alpha(Color c, int a) { return new Color(c.getRed(), c.getGreen(), c.getBlue(), a); }

    /** Linear blend from a (t = 0) to b (t = 1). Used by hover animations. */
    public static Color mix(Color a, Color b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        return new Color(
                Math.round(a.getRed()   + (b.getRed()   - a.getRed())   * t),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                Math.round(a.getBlue()  + (b.getBlue()  - a.getBlue())  * t),
                Math.round(a.getAlpha() + (b.getAlpha() - a.getAlpha()) * t));
    }

    // Set by the web page: in CheerpJ, anti-aliased rounded shapes paint 15-30x slower.
    private static final boolean WEB = Boolean.getBoolean("algoviz.web");

    /** Turn on antialiasing for shapes and text. Call at the top of every paintComponent. */
    public static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                WEB ? RenderingHints.VALUE_ANTIALIAS_OFF : RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, WEB ? RenderingHints.VALUE_TEXT_ANTIALIAS_ON
                        : RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g2;
    }

    private static String pick(String... families) {
        Set<String> installed = Arrays.stream(GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames()).collect(Collectors.toSet());
        for (String f : families) if (installed.contains(f)) return f;
        return families[families.length - 1];
    }

    /**
     * Push the palette into UIManager so the standard Swing widgets we still use
     * (scroll bars, tooltips, text fields, option panes) match the custom ones.
     * Must run before any component is created.
     */
    public static void install() {
        try {
            // Metal (cross-platform) respects UIManager colours far better than the Windows LAF.
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) { }

        FontUIResource base = new FontUIResource(ui(13f));
        for (Object key : UIManager.getLookAndFeelDefaults().keySet().toArray()) {
            if (key.toString().endsWith(".font")) UIManager.put(key, base);
        }

        put("Panel.background", BG);
        put("Label.foreground", TEXT);
        put("ToolTip.background", SURFACE_HI2);
        put("ToolTip.foreground", TEXT);
        UIManager.put("ToolTip.border", javax.swing.BorderFactory.createEmptyBorder(6, 10, 6, 10));

        for (String k : new String[]{"TextField", "FormattedTextField", "TextArea", "Spinner"}) {
            put(k + ".background", SURFACE_HI);
            put(k + ".foreground", TEXT);
            put(k + ".caretForeground", ACCENT);
            put(k + ".selectionBackground", ACCENT_DIM);
            put(k + ".selectionForeground", TEXT);
            put(k + ".inactiveForeground", TEXT_MUTED);
        }

        put("ScrollPane.background", BG);
        put("Viewport.background", BG);
        put("ScrollBar.background", BG);
        put("ScrollBar.track", BG);
        put("ScrollBar.thumb", SURFACE_HI2);
        put("ScrollBar.thumbHighlight", SURFACE_HI2);
        put("ScrollBar.thumbShadow", SURFACE_HI2);
        put("ScrollBar.thumbDarkShadow", SURFACE_HI2);
        UIManager.put("ScrollBar.width", 10);

        put("ComboBox.background", SURFACE_HI);
        put("ComboBox.foreground", TEXT);
        put("ComboBox.selectionBackground", SURFACE_HI2);
        put("ComboBox.selectionForeground", ACCENT);
        put("List.background", SURFACE_HI);
        put("List.foreground", TEXT);
        put("PopupMenu.background", SURFACE_HI);
        UIManager.put("PopupMenu.border", javax.swing.BorderFactory.createLineBorder(BORDER));

        put("OptionPane.background", SURFACE);
        put("OptionPane.messageForeground", TEXT);
    }

    private static void put(String key, Color c) { UIManager.put(key, new ColorUIResource(c)); }
}
