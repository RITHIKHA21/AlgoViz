package com.algoviz.ui.views;

import com.algoviz.core.PlaybackController;
import com.algoviz.core.Sound;
import com.algoviz.sorting.SortAlgorithm;
import com.algoviz.sorting.SortPanel;
import com.algoviz.sorting.Sorts;
import com.algoviz.ui.components.*;
import com.algoviz.ui.theme.Icons.Glyph;
import com.algoviz.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Random;

/**
 * Sorting screen: toolbar (algorithm, input preset, size, new array, sound) on top,
 * the bar canvas with narration and legend in the middle, the info column on the right,
 * and the shared playback bar at the bottom.
 */
public class SortingView extends JPanel {
    private final List<SortAlgorithm> algorithms = Sorts.all();
    private final SortPanel panel = new SortPanel();
    private final PlaybackController player = new PlaybackController();
    private final PlaybackBar bar = new PlaybackBar(player);
    private final Dropdown<String> algoPicker = new Dropdown<>(algorithms.stream().map(SortAlgorithm::name).toArray(String[]::new));
    private final Dropdown<Sorts.Preset> presetPicker = new Dropdown<>(Sorts.Preset.values());
    private final ModernSlider sizeSlider = new ModernSlider(5, 200, 40);
    private final JLabel sizeLabel = new JLabel();
    private final TextInput custom = new TextInput("Your numbers, e.g. 42, 7, 19, 3", 18);
    private final JLabel narration = new JLabel();
    private final Chip markerChip = new Chip("Pivot", Theme.VIOLET);
    private final InfoPanel info = new InfoPanel(
            new String[]{"Comparisons", "Writes", "Progress"},
            new Color[]{Theme.AMBER, Theme.CORAL, Theme.ACCENT});
    private final Random rnd = new Random();
    private int[] data;
    private boolean silentSize;

    public SortingView() {
        super(new BorderLayout());
        setBackground(Theme.BG);

        add(new PageHeader("Sorting", "Watch classic sorting algorithms compare, swap and settle, one step at a time."),
                BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(0, 32, 24, 32));
        body.add(toolbar(), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(16, 0));
        center.setOpaque(false);
        center.add(canvasCard(), BorderLayout.CENTER);
        center.add(info, BorderLayout.EAST);
        body.add(center, BorderLayout.CENTER);
        body.add(bar, BorderLayout.SOUTH);
        add(body, BorderLayout.CENTER);

        algoPicker.addActionListener(e -> reload());
        presetPicker.addActionListener(e -> { randomize(); reload(); });
        sizeSlider.addChangeListener(e -> {
            sizeLabel.setText(String.valueOf(sizeSlider.getValue()));
            if (!silentSize && !sizeSlider.getValueIsAdjusting()) { randomize(); reload(); }
        });
        player.addChangeListener(this::refresh);
        bar.onDelayChange(ms -> panel.setAnimMs((int) Math.min(180, ms * 0.85)));
        bar.bindKeys(this);
        panel.setValueListener(v -> Sound.tone(v, maxOf(data), 40));

        sizeLabel.setText(String.valueOf(sizeSlider.getValue()));
        randomize();
        reload();
    }

    private JComponent toolbar() {
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        left.add(label("Algorithm"));
        left.add(algoPicker);
        left.add(Box.createHorizontalStrut(6));
        left.add(label("Input"));
        left.add(presetPicker);
        left.add(Box.createHorizontalStrut(6));
        left.add(label("Size"));
        sizeSlider.setPreferredSize(new Dimension(130, 24));
        left.add(sizeSlider);
        sizeLabel.setFont(Theme.mono(12.5f));
        sizeLabel.setForeground(Theme.TEXT);
        sizeLabel.setPreferredSize(new Dimension(30, 20));
        left.add(sizeLabel);

        RoundedButton shuffle = new RoundedButton("New array", Glyph.SHUFFLE, RoundedButton.Variant.PRIMARY);
        shuffle.setToolTipText("Generate a new input  (N)");
        shuffle.addActionListener(e -> { randomize(); reload(); });
        left.add(shuffle);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.add(new Toggle("Sound", false, Sound::setEnabled));

        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.add(left, BorderLayout.CENTER);
        row.add(right, BorderLayout.EAST);

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke('N', 0), "new-array");
        getActionMap().put("new-array", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                if (isShowing() && !(KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner()
                        instanceof javax.swing.text.JTextComponent)) { randomize(); reload(); }
            }
        });
        return row;
    }

    private JComponent canvasCard() {
        Card card = new Card(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        narration.setFont(Theme.ui(14f));
        narration.setForeground(Theme.TEXT);
        narration.setIcon(com.algoviz.ui.theme.Icons.of(Glyph.INFO, 16, Theme.ACCENT));
        narration.setIconTextGap(10);

        RoundedButton apply = new RoundedButton("Load", RoundedButton.Variant.SECONDARY);
        apply.addActionListener(e -> applyCustom());
        custom.addActionListener(e -> applyCustom());
        JPanel customRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        customRow.setOpaque(false);
        customRow.add(custom);
        customRow.add(apply);

        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setOpaque(false);
        top.add(narration, BorderLayout.CENTER);
        top.add(customRow, BorderLayout.EAST);

        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        legend.setOpaque(false);
        legend.add(new Chip("Unsorted", Theme.BAR_TOP));
        legend.add(new Chip("Compare", Theme.AMBER));
        legend.add(new Chip("Swap / write", Theme.CORAL));
        legend.add(markerChip);
        legend.add(new Chip("Sorted", Theme.ACCENT));

        card.add(top, BorderLayout.NORTH);
        card.add(panel, BorderLayout.CENTER);
        card.add(legend, BorderLayout.SOUTH);
        return card;
    }

    private static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.ui(12.5f));
        l.setForeground(Theme.TEXT_MUTED);
        return l;
    }

    private void randomize() {
        data = Sorts.generate(presetPicker.selected(), sizeSlider.getValue(), rnd);
    }

    private void applyCustom() {
        try {
            data = Sorts.parse(custom.getText(), 200);
            silentSize = true;
            sizeSlider.setValue(Math.max(5, data.length));
            silentSize = false;
            sizeLabel.setText(String.valueOf(data.length));
            reload();
            Toast.show(this, "Loaded " + data.length + " numbers", Theme.ACCENT);
        } catch (IllegalArgumentException ex) {
            custom.flagError();
            Toast.show(this, ex.getMessage(), Theme.CORAL);
        }
    }

    private SortAlgorithm current() { return algorithms.get(algoPicker.getSelectedIndex()); }

    private void reload() {
        SortAlgorithm alg = current();
        panel.load(data, alg);
        info.setInfo(alg.name(), alg.info());
        markerChip.setText(alg.markerName());
        player.setView(panel);
    }

    private void refresh() {
        narration.setText(panel.narration());
        info.setStat(0, panel.comparisons());
        info.setStat(1, panel.writes());
        int total = player.total();
        info.setStat(2, total == 0 ? "100%" : (100L * player.current() / total) + "%");
        info.setLine(player.current() == 0 ? -1 : panel.currentLine());
    }

    private static int maxOf(int[] a) {
        int m = 1;
        for (int v : a) m = Math.max(m, v);
        return m;
    }
}
