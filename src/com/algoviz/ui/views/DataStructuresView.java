package com.algoviz.ui.views;

import com.algoviz.core.PlaybackController;
import com.algoviz.datastructures.*;
import com.algoviz.ui.components.*;
import com.algoviz.ui.theme.Icons;
import com.algoviz.ui.theme.Icons.Glyph;
import com.algoviz.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * Data Structures screen: pick a structure, type a value, press an operation, and watch it happen.
 * Each operation mutates the structure immediately and records snapshots; the DsPanel replays them.
 */
public class DataStructuresView extends JPanel {
    private final List<DataStructure> structures = List.of(
            new SearchTree(false), new SearchTree(true), new MinHeap(), new LinkedListDs(), new StackDs(), new QueueDs());
    private final DsPanel panel = new DsPanel();
    private final PlaybackController player = new PlaybackController();
    private final PlaybackBar bar = new PlaybackBar(player);
    private final InfoPanel info = new InfoPanel(new String[]{"Size", "Height", "Step"},
            new Color[]{Theme.ACCENT, Theme.VIOLET, Theme.AMBER}, 300);
    private final TextInput valueField = new TextInput("Value", 5);
    private final TextInput indexField = new TextInput("Index", 4);
    private final JPanel opsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
    private final JLabel narration = new JLabel();
    private final Random rnd = new Random();
    private int current;

    public DataStructuresView() {
        super(new BorderLayout());
        setBackground(Theme.BG);
        add(new PageHeader("Data Structures", "Insert, delete and search, and watch each structure reshape itself."),
                BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(0, 32, 24, 32));

        Segmented picker = new Segmented(this::select, "BST", "AVL Tree", "Min-Heap", "Linked List", "Stack", "Queue");
        RoundedButton random = new RoundedButton("Random", Glyph.SHUFFLE, RoundedButton.Variant.SECONDARY);
        random.addActionListener(e -> randomFill());
        RoundedButton clear = new RoundedButton("Clear", Glyph.RESET, RoundedButton.Variant.GHOST);
        clear.addActionListener(e -> { ds().clear(); reload(); Toast.show(this, ds().name() + " cleared", Theme.AMBER); });
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(random);
        right.add(clear);
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        left.add(picker);
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.add(left, BorderLayout.CENTER);
        toolbar.add(right, BorderLayout.EAST);
        body.add(toolbar, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(16, 0));
        center.setOpaque(false);
        center.add(canvasCard(), BorderLayout.CENTER);
        center.add(info, BorderLayout.EAST);
        body.add(center, BorderLayout.CENTER);
        body.add(bar, BorderLayout.SOUTH);
        add(body, BorderLayout.CENTER);

        player.addChangeListener(this::refresh);
        bar.bindKeys(this);
        valueField.addActionListener(e -> runOp(ds().ops().get(0)));

        seed();
        select(0);
    }

    private JComponent canvasCard() {
        Card card = new Card(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        opsRow.setOpaque(false);
        narration.setFont(Theme.ui(14f));
        narration.setForeground(Theme.TEXT);
        narration.setIcon(Icons.of(Glyph.INFO, 16, Theme.ACCENT));
        narration.setIconTextGap(10);

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(opsRow, BorderLayout.NORTH);
        top.add(narration, BorderLayout.SOUTH);

        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        legend.setOpaque(false);
        legend.add(new Chip("Visiting", Theme.AMBER));
        legend.add(new Chip("Found / new", Theme.ACCENT));
        legend.add(new Chip("Removing", Theme.CORAL));
        legend.add(new Chip("Special", Theme.VIOLET));

        card.add(top, BorderLayout.NORTH);
        card.add(panel, BorderLayout.CENTER);
        card.add(legend, BorderLayout.SOUTH);
        return card;
    }

    private DataStructure ds() { return structures.get(current); }

    private void select(int i) {
        current = i;
        DataStructure d = ds();
        opsRow.removeAll();
        opsRow.add(valueField);
        boolean anyIndex = d.ops().stream().anyMatch(DataStructure.Op::needsIndex);
        boolean anyValue = d.ops().stream().anyMatch(DataStructure.Op::needsValue);
        valueField.setVisible(anyValue);
        if (anyIndex) opsRow.add(indexField);
        opsRow.add(Box.createHorizontalStrut(4));
        boolean first = true;
        for (DataStructure.Op op : d.ops()) {
            RoundedButton b = new RoundedButton(op.label(), op.extra() ? RoundedButton.Variant.GHOST
                    : first ? RoundedButton.Variant.PRIMARY : RoundedButton.Variant.SECONDARY).compact();
            if (op.needsIndex()) b.setToolTipText("Insert the value at the given index (0 = head)");
            b.addActionListener(e -> runOp(op));
            opsRow.add(b);
            first = false;
        }
        opsRow.revalidate();
        opsRow.repaint();
        info.setInfo(d.name(), d.info());
        info.setCodeTitle("Pseudocode");
        info.setCode(new String[]{"// choose an operation to see its pseudocode"});
        info.setStatLabel(1, d.statName());
        reload();
    }

    /** Show the current state with no pending steps. */
    private void reload() {
        panel.load(ds().snapshot(), List.of());
        player.setView(panel);
    }

    private void runOp(DataStructure.Op op) {
        DataStructure d = ds();
        int value = 0, index = 0;
        if (op.needsValue()) {
            Integer v = parse(valueField, 0, 999, "Enter a whole number from 0 to 999");
            if (v == null) return;
            value = v;
        }
        if (op.needsIndex()) {
            Integer ix = parse(indexField, 0, d.size(), "Enter an index from 0 to " + d.size());
            if (ix == null) return;
            index = ix;
        }
        DsSnapshot before = d.snapshot();
        DataStructure.Run run = d.run(op.id(), value, index);
        panel.load(before, run.steps());
        info.setCodeTitle("Pseudocode  ·  " + run.codeTitle());
        info.setCode(run.code());
        player.setView(panel);
        player.play();
        if (op.needsValue()) {
            valueField.selectAll();
            valueField.requestFocusInWindow();
        }
    }

    private Integer parse(TextInput field, int min, int max, String error) {
        try {
            int v = Integer.parseInt(field.getText().trim());
            if (v < min || v > max) throw new NumberFormatException();
            return v;
        } catch (NumberFormatException ex) {
            field.flagError();
            Toast.show(this, error, Theme.CORAL);
            return null;
        }
    }

    private void randomFill() {
        DataStructure d = ds();
        d.clear();
        String insertOp = d.ops().get(0).id();
        int count = Math.min(d.capacity(), d instanceof SearchTree || d instanceof MinHeap ? 10 : 5);
        Set<Integer> used = new HashSet<>();
        while (used.size() < count) {
            int v = 1 + rnd.nextInt(99);
            if (used.add(v)) d.run(insertOp, v, 0);
        }
        reload();
        Toast.show(this, "Filled with " + count + " random values", Theme.ACCENT);
    }

    private void seed() {
        int[][] data = {{50, 30, 70, 20, 40, 60, 80}, {10, 20, 30, 40, 50, 25}, {42, 17, 8, 23, 4, 15, 31, 9},
                {7, 19, 42}, {5, 12, 31}, {3, 14, 27}};
        for (int i = 0; i < structures.size(); i++) {
            DataStructure d = structures.get(i);
            String op = d instanceof LinkedListDs ? "tail" : d.ops().get(0).id();
            for (int v : data[i]) d.run(op, v, 0);
        }
    }

    private void refresh() {
        narration.setText(panel.message());
        DsSnapshot s = panel.current();
        info.setStat(0, s.nodes().size());
        info.setStat(1, liveStat(s));
        info.setStat(2, player.total() == 0 ? "-" : player.current() + "/" + player.total());
        info.setLine(panel.currentLine());
    }

    /** The structure-specific stat, computed from the snapshot on screen so it rewinds with playback. */
    private static String liveStat(DsSnapshot s) {
        if (s.nodes().isEmpty()) return "-";
        return switch (s.layout()) {
            case TREE -> {
                Map<Integer, DsSnapshot.Node> byId = new HashMap<>();
                for (DsSnapshot.Node n : s.nodes()) byId.put(n.id(), n);
                yield String.valueOf(height(byId, s.root()));
            }
            case HEAP -> String.valueOf(s.array()[0]);
            case LIST, STACK -> String.valueOf(s.find(s.root()) == null ? "-" : s.find(s.root()).value());
            case QUEUE -> String.valueOf(s.nodes().get(0).value());
        };
    }

    private static int height(Map<Integer, DsSnapshot.Node> byId, int id) {
        DsSnapshot.Node n = byId.get(id);
        return n == null ? 0 : 1 + Math.max(height(byId, n.left()), height(byId, n.right()));
    }
}
