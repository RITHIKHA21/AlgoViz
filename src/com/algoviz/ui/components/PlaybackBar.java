package com.algoviz.ui.components;

import com.algoviz.core.PlaybackController;
import com.algoviz.ui.theme.Icons;
import com.algoviz.ui.theme.Icons.Glyph;
import com.algoviz.ui.theme.Theme;

import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.function.IntConsumer;

/**
 * Shared transport controls: reset, step back, play/pause, step forward, a timeline scrubber,
 * the step counter and a speed slider. Every module uses this one component with its own controller.
 */
public class PlaybackBar extends Card {
    private final PlaybackController player;
    private final IconButton play = new IconButton(Glyph.PLAY, "Play / pause  (Space)", 46, true);
    private final ModernSlider timeline = new ModernSlider(0, 0, 0);
    private final ModernSlider speed = new ModernSlider(1, 100, 55);
    private final JLabel counter = new JLabel();
    private final JLabel speedLabel = new JLabel();
    private boolean updating;          // guards against slider -> seek -> listener -> slider loops
    private IntConsumer delayListener;

    public PlaybackBar(PlaybackController player) {
        super(new BorderLayout(18, 0));
        this.player = player;
        setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 20));

        IconButton reset = new IconButton(Glyph.RESET, "Reset  (R)", 36, false);
        IconButton back = new IconButton(Glyph.STEP_BACK, "Step back  (←)", 36, false);
        IconButton fwd = new IconButton(Glyph.STEP_FORWARD, "Step forward  (→)", 36, false);
        reset.addActionListener(e -> player.reset());
        back.addActionListener(e -> player.stepBack());
        fwd.addActionListener(e -> player.stepForward());
        play.addActionListener(e -> player.togglePlay());

        JPanel transport = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        transport.setOpaque(false);
        transport.add(reset);
        transport.add(back);
        transport.add(play);
        transport.add(fwd);

        counter.setFont(Theme.mono(12.5f));
        counter.setForeground(Theme.TEXT_MUTED);
        counter.setHorizontalAlignment(SwingConstants.RIGHT);
        counter.setPreferredSize(new Dimension(170, 20));
        timeline.setToolTipText("Drag to scrub through the steps");
        timeline.addChangeListener(e -> { if (!updating) player.seek(timeline.getValue()); });

        JPanel middle = new JPanel(new BorderLayout(14, 0));
        middle.setOpaque(false);
        middle.add(timeline, BorderLayout.CENTER);
        middle.add(counter, BorderLayout.EAST);

        speedLabel.setFont(Theme.mono(11.5f));
        speedLabel.setForeground(Theme.TEXT_MUTED);
        speedLabel.setPreferredSize(new Dimension(70, 20));
        speed.setPreferredSize(new Dimension(130, 24));
        speed.setToolTipText("Playback speed");
        speed.addChangeListener(e -> applySpeed());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(new JLabel(Icons.of(Glyph.SPEED, 18, Theme.TEXT_MUTED)));
        right.add(speed);
        right.add(speedLabel);

        add(transport, BorderLayout.WEST);
        add(wrapCenter(middle), BorderLayout.CENTER);
        add(wrapCenter(right), BorderLayout.EAST);

        player.addChangeListener(this::sync);
        applySpeed();
        sync();
    }

    /** Called with the new per-step delay so views can tune their animations to the speed. */
    public void onDelayChange(IntConsumer l) { delayListener = l; applySpeed(); }

    /** Exponential map: slider 1..100 becomes 600 ms down to about 0.5 ms per step. */
    private void applySpeed() {
        double t = (speed.getValue() - 1) / 99.0;
        double ms = 600 * Math.pow(0.5 / 600, t);
        player.setDelayMs(ms);
        double perSec = 1000.0 / ms;
        speedLabel.setText(perSec >= 100 ? String.format("%,.0f/s", perSec) : String.format("%.1f/s", perSec));
        if (delayListener != null) delayListener.accept((int) Math.round(ms));
    }

    private void sync() {
        play.setGlyph(player.isPlaying() ? Glyph.PAUSE : Glyph.PLAY);
        updating = true;
        timeline.setMaximum(Math.max(0, player.total()));
        timeline.setValue(player.current());
        updating = false;
        counter.setText(String.format("%,d / %,d", player.current(), player.total()));
    }

    /**
     * Space / Left / Right / R shortcuts, active only while {@code owner} is on screen and the user
     * is not typing in a text field.
     */
    public void bindKeys(JComponent owner) {
        bind(owner, KeyEvent.VK_SPACE, "pb-play", player::togglePlay);
        bind(owner, KeyEvent.VK_LEFT, "pb-back", player::stepBack);
        bind(owner, KeyEvent.VK_RIGHT, "pb-fwd", player::stepForward);
        bind(owner, KeyEvent.VK_R, "pb-reset", player::reset);
    }

    private static void bind(JComponent owner, int key, String name, Runnable r) {
        owner.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key, 0), name);
        owner.getActionMap().put(name, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                Component focus = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
                if (!owner.isShowing() || focus instanceof JTextComponent) return;
                r.run();
            }
        });
    }

    private static JComponent wrapCenter(JComponent c) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        p.add(c, g);
        return p;
    }
}
