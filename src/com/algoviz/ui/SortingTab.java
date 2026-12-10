package com.algoviz.ui;

import com.algoviz.core.PlaybackController;
import com.algoviz.sorting.BubbleSort;
import com.algoviz.sorting.InsertionSort;
import com.algoviz.sorting.SortAlgorithm;
import com.algoviz.sorting.SortPanel;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Random;

/** Sorting screen: algorithm picker and playback controls on top, bars below. */
public class SortingTab extends JPanel {
    private static final int SIZE = 40;

    // Register new algorithms here; the rest of the UI picks them up automatically.
    private final List<SortAlgorithm> algorithms = List.of(new BubbleSort(), new InsertionSort());

    private final SortPanel panel = new SortPanel();
    private final PlaybackController player = new PlaybackController();
    private final JComboBox<String> picker = new JComboBox<>();
    private final JButton playBtn = new JButton("Play");
    private final JLabel status = new JLabel();
    private final Random rnd = new Random();
    private int[] data;

    public SortingTab() {
        super(new BorderLayout());
        algorithms.forEach(a -> picker.addItem(a.name()));

        JButton newArr = new JButton("New Array");
        JButton back = new JButton("<< Step");
        JButton fwd = new JButton("Step >>");
        JButton reset = new JButton("Reset");
        JSlider speed = new JSlider(1, 100, 50);

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bar.add(new JLabel("Algorithm:"));
        bar.add(picker);
        bar.add(newArr);
        bar.add(playBtn);
        bar.add(back);
        bar.add(fwd);
        bar.add(reset);
        bar.add(new JLabel("Speed:"));
        bar.add(speed);
        bar.add(status);

        add(bar, BorderLayout.NORTH);
        add(panel, BorderLayout.CENTER);

        newArr.addActionListener(e -> { randomize(); reload(); });
        picker.addActionListener(e -> reload());
        playBtn.addActionListener(e -> player.togglePlay());
        fwd.addActionListener(e -> player.stepForward());
        back.addActionListener(e -> player.stepBack());
        reset.addActionListener(e -> player.reset());
        speed.addChangeListener(e -> player.setDelayMs(sliderToDelay(speed.getValue())));
        player.setDelayMs(sliderToDelay(speed.getValue()));
        player.addChangeListener(this::refreshStatus);

        randomize();
        reload();
    }

    /** Slider 1..100 -> 500 ms down to ~5 ms per step. */
    private static int sliderToDelay(int v) { return Math.max(5, 500 / v); }

    private void randomize() {
        data = new int[SIZE];
        for (int i = 0; i < SIZE; i++) data[i] = 5 + rnd.nextInt(96);
    }

    private void reload() {
        SortAlgorithm alg = algorithms.get(picker.getSelectedIndex());
        panel.load(data, alg);
        player.setView(panel);
    }

    private void refreshStatus() {
        playBtn.setText(player.isPlaying() ? "Pause" : "Play");
        status.setText("  Step " + player.current() + " / " + player.total());
    }
}
