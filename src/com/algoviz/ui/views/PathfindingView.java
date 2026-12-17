package com.algoviz.ui.views;

import com.algoviz.core.PlaybackController;
import com.algoviz.pathfinding.*;
import com.algoviz.ui.components.*;
import com.algoviz.ui.theme.Icons;
import com.algoviz.ui.theme.Icons.Glyph;
import com.algoviz.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Random;

/** Pathfinding screen: draw on the grid, pick an algorithm, and replay the search. */
public class PathfindingView extends JPanel {
    public static final int ROWS = 29, COLS = 47;

    private final List<PathfindingAlgorithm> algorithms = Paths.all();
    private final Grid grid = new Grid(ROWS, COLS);
    private final GridPanel panel = new GridPanel(grid);
    private final PlaybackController player = new PlaybackController();
    private final PlaybackBar bar = new PlaybackBar(player);
    private final Dropdown<String> algoPicker = new Dropdown<>(algorithms.stream().map(PathfindingAlgorithm::name).toArray(String[]::new));
    private final Dropdown<Mazes.Kind> mazePicker = new Dropdown<>(Mazes.Kind.values());
    private final JLabel narration = new JLabel();
    private final InfoPanel info = new InfoPanel(new String[]{"Visited", "Path", "Cost"},
            new Color[]{Theme.SKY, Theme.ACCENT, Theme.AMBER});
    private final Random rnd = new Random();
    private boolean announcedEnd;

    public PathfindingView() {
        super(new BorderLayout());
        setBackground(Theme.BG);
        add(new PageHeader("Pathfinding",
                "Draw walls and weights, drag the start and target, then watch each algorithm explore."), BorderLayout.NORTH);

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

        algoPicker.addActionListener(e -> rerun(false));
        panel.setOnEdit(() -> rerun(true));
        player.addChangeListener(this::refresh);
        bar.bindKeys(this);

        Mazes.generate(Mazes.Kind.DIVISION, grid, new Random(3));    // start with something interesting
        rerun(false);
    }

    private JComponent toolbar() {
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        algoPicker.setToolTipText("Search algorithm");
        left.add(algoPicker);
        left.add(Box.createHorizontalStrut(4));
        left.add(label("Draw"));
        left.add(new Segmented(i -> panel.setBrush(GridPanel.Brush.values()[i]), "Wall", "Weight", "Erase"));
        RoundedButton gen = new RoundedButton("Generate", Glyph.SHUFFLE, RoundedButton.Variant.PRIMARY);
        gen.addActionListener(e -> {
            Mazes.generate(mazePicker.selected(), grid, rnd);
            rerun(false);
            Toast.show(this, mazePicker.selected().label + " generated", Theme.ACCENT);
        });

        RoundedButton clearAll = new RoundedButton("Clear", Glyph.RESET, RoundedButton.Variant.SECONDARY);
        clearAll.addActionListener(e -> { grid.clearWalls(); grid.clearWeights(); rerun(false); });
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(mazePicker);
        right.add(gen);
        right.add(clearAll);

        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.add(left, BorderLayout.CENTER);
        row.add(right, BorderLayout.EAST);
        return row;
    }

    private JComponent canvasCard() {
        Card card = new Card(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        narration.setFont(Theme.ui(14f));
        narration.setForeground(Theme.TEXT);
        narration.setIcon(Icons.of(Glyph.INFO, 16, Theme.ACCENT));
        narration.setIconTextGap(10);

        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        legend.setOpaque(false);
        legend.add(new Chip("Start", Theme.ACCENT));
        legend.add(new Chip("Target", Theme.CORAL));
        legend.add(new Chip("Wall", Theme.hex(0x58627A)));
        legend.add(new Chip("Weight ×" + Grid.HEAVY, Theme.AMBER));
        legend.add(new Chip("Frontier", Theme.alpha(Theme.AMBER, 170)));
        legend.add(new Chip("Visited", Theme.SKY));
        legend.add(new Chip("Path", Theme.ACCENT));

        card.add(narration, BorderLayout.NORTH);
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

    /**
     * Re-run the selected algorithm on the current board. If the user edits the board after a run has
     * finished, the new result is shown instantly (live feedback); otherwise playback starts from 0.
     */
    private void rerun(boolean fromEdit) {
        boolean showResult = fromEdit && player.total() > 0 && player.isAtEnd();
        PathfindingAlgorithm alg = algorithms.get(algoPicker.getSelectedIndex());
        panel.setSteps(alg.steps(grid));
        info.setInfo(alg.name(), alg.info());
        announcedEnd = showResult;
        player.setView(panel);
        if (showResult) player.seek(player.total());
    }

    private void refresh() {
        List<PathStep> steps = panel.steps();
        int[] st = Paths.stats(steps, player.current(), grid);
        info.setStat(0, st[0]);
        info.setStat(1, st[1]);
        info.setStat(2, st[2]);
        info.setLine(panel.currentLine());

        boolean found = Paths.foundPath(steps);
        if (player.current() == 0) {
            narration.setText(found ? "Ready. Press play to start the search."
                    : "Ready. Heads up: the target is unreachable on this board.");
        } else if (player.isAtEnd()) {
            narration.setText(found ? "Path found: " + st[1] + " cells, total cost " + st[2] + ", after visiting " + st[0] + " cells."
                    : "No path exists: the search ran out of cells after visiting " + st[0] + ".");
            if (!announcedEnd && player.current() > 0) {
                announcedEnd = true;
                Toast.show(this, found ? "Path found!" : "No path found", found ? Theme.ACCENT : Theme.CORAL);
            }
        } else {
            PathStep s = steps.get(player.current() - 1);
            String where = "(" + s.pos().r() + ", " + s.pos().c() + ")";
            narration.setText(switch (s.type()) {
                case VISIT -> "Visiting " + where + ", expanding its neighbours";
                case FRONTIER -> "Adding " + where + " to the frontier";
                case PATH -> "Tracing the path back through " + where;
            });
            announcedEnd = false;
        }
    }
}
