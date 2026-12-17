package com.algoviz.ui.views;

import com.algoviz.core.StepView;
import com.algoviz.pathfinding.*;
import com.algoviz.sorting.SortAlgorithm;
import com.algoviz.sorting.SortPanel;
import com.algoviz.sorting.Sorts;
import com.algoviz.ui.components.*;
import com.algoviz.ui.theme.Icons.Glyph;
import com.algoviz.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Race Mode: several algorithms replay on the SAME input, driven by ONE timer, so every lane gets
 * exactly the same number of steps per tick. Whoever needs fewer steps finishes first.
 */
public class RaceView extends JPanel {
    private static final String[] PLACES = {"1st", "2nd", "3rd", "4th"};
    private static final int ROWS = 21, COLS = 31;

    private final Random rnd = new Random();
    private final javax.swing.Timer timer = new javax.swing.Timer(16, e -> tick());
    private final CardLayout cards = new CardLayout();
    private final JPanel stage = new JPanel(cards);
    private final RoundedButton startBtn = new RoundedButton("Start race", Glyph.PLAY, RoundedButton.Variant.PRIMARY);
    private final ModernSlider speed = new ModernSlider(0, 100, 45);
    private final JLabel speedLabel = new JLabel();
    private int mode;                                   // 0 = sorting race, 1 = pathfinding duel

    /** One competitor: something that replays steps, plus its on-screen status. */
    private final class Lane {
        final StepView view;
        final Dropdown<String> picker;
        final JLabel status = new JLabel();
        final JLabel stats = new JLabel();
        int k, place = -1;

        Lane(StepView view, Dropdown<String> picker) {
            this.view = view;
            this.picker = picker;
            status.setFont(Theme.uiBold(12.5f));
            stats.setFont(Theme.mono(12f));
            stats.setForeground(Theme.TEXT_MUTED);
        }

        boolean done() { return k >= view.stepCount(); }
    }

    // sorting race
    private final List<SortAlgorithm> sorts = Sorts.all();
    private final List<Lane> sortLanes = new ArrayList<>();
    private final Dropdown<Sorts.Preset> presetPicker = new Dropdown<>(Sorts.Preset.values());
    private final ModernSlider sizeSlider = new ModernSlider(10, 120, 48);
    private int[] input;

    // pathfinding duel
    private final List<PathfindingAlgorithm> paths = Paths.all();
    private final Grid grid = new Grid(ROWS, COLS);
    private final List<Lane> pathLanes = new ArrayList<>();
    private final Dropdown<Mazes.Kind> mazePicker = new Dropdown<>(Mazes.Kind.values());

    private int finished;

    public RaceView() {
        super(new BorderLayout());
        setBackground(Theme.BG);
        Segmented modePicker = new Segmented(this::setMode, "Sorting race", "Pathfinding duel");
        add(new PageHeader("Race Mode", "Same input, same clock. Which algorithm finishes first?").action(modePicker),
                BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(0, 32, 24, 32));
        stage.setOpaque(false);
        stage.add(sortingStage(), "sort");
        stage.add(pathStage(), "path");
        body.add(stage, BorderLayout.CENTER);
        body.add(raceBar(), BorderLayout.SOUTH);
        add(body, BorderLayout.CENTER);

        newInput();
        mazePicker.setSelectedItem(Mazes.Kind.SCATTER);
        Mazes.generate(Mazes.Kind.SCATTER, grid, new Random(7));
        resetDuel();
        updateSpeedLabel();
    }

    // ------------------------------------------------------------------ sorting race
    private JComponent sortingStage() {
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setOpaque(false);

        RoundedButton shuffle = new RoundedButton("New input", Glyph.SHUFFLE, RoundedButton.Variant.SECONDARY);
        shuffle.addActionListener(e -> newInput());
        presetPicker.addActionListener(e -> newInput());
        sizeSlider.addChangeListener(e -> { if (!sizeSlider.getValueIsAdjusting()) newInput(); });
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        toolbar.setOpaque(false);
        toolbar.add(label("Input"));
        toolbar.add(presetPicker);
        toolbar.add(label("Size"));
        sizeSlider.setPreferredSize(new Dimension(150, 30));
        toolbar.add(sizeSlider);
        toolbar.add(shuffle);
        JLabel note = new JLabel("1 step = one compare or one write, so the clock is fair to every algorithm");
        note.setFont(Theme.ui(12f));
        note.setForeground(Theme.TEXT_FAINT);
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(toolbar, BorderLayout.WEST);
        top.add(note, BorderLayout.EAST);
        root.add(top, BorderLayout.NORTH);

        JPanel grid2x2 = new JPanel(new GridLayout(2, 2, 12, 12));
        grid2x2.setOpaque(false);
        String[] defaults = {"Bubble Sort", "Insertion Sort", "Merge Sort", "Quick Sort"};
        for (String def : defaults) {
            SortPanel p = new SortPanel(true);
            p.setAnimMs(0);
            Dropdown<String> d = new Dropdown<>(sorts.stream().map(SortAlgorithm::name).toArray(String[]::new));
            d.setSelectedItem(def);
            Lane lane = new Lane(p, d);
            d.addActionListener(e -> resetSorts());
            sortLanes.add(lane);
            grid2x2.add(laneCard(lane, (JComponent) p));
        }
        root.add(grid2x2, BorderLayout.CENTER);
        return root;
    }

    private void newInput() {
        input = Sorts.generate(presetPicker.selected(), sizeSlider.getValue(), rnd);
        resetSorts();
    }

    private void resetSorts() {
        stop();
        for (Lane l : sortLanes) {
            SortAlgorithm alg = sorts.get(l.picker.getSelectedIndex());
            ((SortPanel) l.view).load(input, alg);
            l.k = 0;
            l.place = -1;
        }
        finished = 0;
        refreshLanes();
    }

    // ------------------------------------------------------------------ pathfinding duel
    private JComponent pathStage() {
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setOpaque(false);
        RoundedButton gen = new RoundedButton("Generate", Glyph.SHUFFLE, RoundedButton.Variant.SECONDARY);
        gen.addActionListener(e -> { Mazes.generate(mazePicker.selected(), grid, rnd); resetDuel(); });
        RoundedButton clear = new RoundedButton("Clear", Glyph.RESET, RoundedButton.Variant.GHOST);
        clear.addActionListener(e -> { grid.clearWalls(); grid.clearWeights(); resetDuel(); });
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        toolbar.setOpaque(false);
        toolbar.add(label("Board"));
        toolbar.add(mazePicker);
        toolbar.add(gen);
        toolbar.add(clear);
        JLabel note = new JLabel("Both sides share one board: draw walls on either and both update");
        note.setFont(Theme.ui(12f));
        note.setForeground(Theme.TEXT_FAINT);
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(toolbar, BorderLayout.WEST);
        top.add(note, BorderLayout.EAST);
        root.add(top, BorderLayout.NORTH);

        JPanel duo = new JPanel(new GridLayout(1, 2, 12, 0));
        duo.setOpaque(false);
        String[] defaults = {"Dijkstra", "A* Search"};
        List<GridPanel> panels = new ArrayList<>();
        for (String def : defaults) {
            GridPanel p = new GridPanel(grid);
            Dropdown<String> d = new Dropdown<>(paths.stream().map(PathfindingAlgorithm::name).toArray(String[]::new));
            d.setSelectedItem(def);
            if (d.getSelectedIndex() < 0) d.setSelectedIndex(defaults[0].equals(def) ? 0 : 1);
            Lane lane = new Lane(p, d);
            d.addActionListener(e -> resetDuel());
            pathLanes.add(lane);
            panels.add(p);
            duo.add(laneCard(lane, p));
        }
        for (GridPanel p : panels) p.setOnEdit(() -> { resetDuel(); panels.forEach(Component::repaint); });
        root.add(duo, BorderLayout.CENTER);
        return root;
    }

    private void resetDuel() {
        stop();
        for (Lane l : pathLanes) {
            ((GridPanel) l.view).setSteps(paths.get(l.picker.getSelectedIndex()).steps(grid));
            l.k = 0;
            l.place = -1;
        }
        finished = 0;
        refreshLanes();
    }

    // ------------------------------------------------------------------ shared race machinery
    private JComponent laneCard(Lane lane, JComponent canvas) {
        Card card = new Card(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        JPanel head = new JPanel(new BorderLayout(8, 0));
        head.setOpaque(false);
        head.add(lane.picker, BorderLayout.WEST);
        head.add(lane.status, BorderLayout.EAST);
        card.add(head, BorderLayout.NORTH);
        card.add(canvas, BorderLayout.CENTER);
        card.add(lane.stats, BorderLayout.SOUTH);
        return card;
    }

    private JComponent raceBar() {
        Card bar = new Card(new BorderLayout(12, 0));
        bar.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 18));
        startBtn.addActionListener(e -> { if (timer.isRunning()) stop(); else start(); });
        RoundedButton reset = new RoundedButton("Reset", Glyph.RESET, RoundedButton.Variant.SECONDARY);
        reset.addActionListener(e -> { if (mode == 0) resetSorts(); else resetDuel(); });
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        left.add(startBtn);
        left.add(reset);

        speed.setPreferredSize(new Dimension(200, 30));
        speed.addChangeListener(e -> updateSpeedLabel());
        speedLabel.setFont(Theme.mono(12f));
        speedLabel.setForeground(Theme.TEXT_MUTED);
        speedLabel.setPreferredSize(new Dimension(110, 20));
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        right.add(label("Speed"));
        right.add(speed);
        right.add(speedLabel);
        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    /** Slider 0..100 maps exponentially to 1..400 steps per tick (one tick ≈ 16 ms). */
    private int stepsPerTick() { return (int) Math.max(1, Math.round(Math.pow(400, speed.getValue() / 100.0))); }

    private void updateSpeedLabel() {
        speedLabel.setText(String.format("%,d steps/s", stepsPerTick() * 60));
    }

    private List<Lane> lanes() { return mode == 0 ? sortLanes : pathLanes; }

    private void setMode(int m) {
        stop();
        mode = m;
        cards.show(stage, m == 0 ? "sort" : "path");
        refreshLanes();
    }

    private void start() {
        if (lanes().stream().allMatch(Lane::done)) { if (mode == 0) resetSorts(); else resetDuel(); }
        for (Lane l : lanes()) l.picker.setEnabled(false);
        startBtn.setText("Pause");
        startBtn.setGlyph(Glyph.PAUSE);
        timer.start();
    }

    private void stop() {
        timer.stop();
        for (Lane l : sortLanes) l.picker.setEnabled(true);
        for (Lane l : pathLanes) l.picker.setEnabled(true);
        startBtn.setText(lanes().stream().anyMatch(l -> l.k > 0 && !l.done()) ? "Resume" : "Start race");
        startBtn.setGlyph(Glyph.PLAY);
    }

    private void tick() {
        int n = stepsPerTick();
        List<Lane> justDone = new ArrayList<>();
        for (Lane l : lanes()) {
            if (l.done()) continue;
            l.k = Math.min(l.view.stepCount(), l.k + n);
            l.view.showStep(l.k);
            if (l.done()) justDone.add(l);
        }
        // lanes that cross the line in the same tick are ranked by their exact step count; equal counts tie
        justDone.sort((x, y) -> Integer.compare(x.view.stepCount(), y.view.stepCount()));
        int base = finished;
        for (int i = 0; i < justDone.size(); i++) {
            Lane l = justDone.get(i);
            boolean tie = i > 0 && justDone.get(i - 1).view.stepCount() == l.view.stepCount();
            l.place = tie ? justDone.get(i - 1).place : base + i;
        }
        finished += justDone.size();
        refreshLanes();
        if (lanes().stream().allMatch(Lane::done)) {
            stop();
            startBtn.setText("Race again");
            List<Lane> winners = lanes().stream().filter(l -> l.place == 0).toList();
            if (winners.size() == 1) Toast.show(this, winners.get(0).picker.getSelectedItem() + " wins!", Theme.ACCENT);
            else Toast.show(this, "It's a tie!", Theme.ACCENT);
        }
    }

    private void refreshLanes() {
        for (Lane l : lanes()) {
            int total = l.view.stepCount();
            if (l.place >= 0) {
                l.status.setText(PLACES[Math.min(l.place, 3)] + " place");
                l.status.setForeground(l.place == 0 ? Theme.ACCENT : l.place == 1 ? Theme.SKY : Theme.TEXT_MUTED);
            } else if (l.k > 0) {
                l.status.setText(Math.round(100.0 * l.k / Math.max(1, total)) + "%");
                l.status.setForeground(Theme.AMBER);
            } else {
                l.status.setText("ready");
                l.status.setForeground(Theme.TEXT_FAINT);
            }
            if (l.view instanceof SortPanel sp) {
                l.stats.setText(String.format("%,d / %,d steps   ·   %,d compares   ·   %,d writes",
                        l.k, total, sp.comparisons(), sp.writes()));
            } else {
                int[] st = Paths.stats(((GridPanel) l.view).steps(), l.k, grid);
                List<PathStep> steps = ((GridPanel) l.view).steps();
                String path = l.done() ? (Paths.foundPath(steps) ? st[1] + " cells, cost " + st[2] : "no path") : "-";
                l.stats.setText(String.format("%,d / %,d steps   ·   %,d visited   ·   path: %s", l.k, total, st[0], path));
            }
        }
    }

    private static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.uiBold(12.5f));
        l.setForeground(Theme.TEXT_MUTED);
        return l;
    }

    @Override
    public void removeNotify() {
        stop();
        super.removeNotify();
    }
}
