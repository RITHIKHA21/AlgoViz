package com.algoviz.sorting;

import com.algoviz.core.StepView;

import javax.swing.JPanel;
import java.awt.*;
import java.util.List;

/** Draws the array as bars with custom painting, and replays SortSteps onto it. */
public class SortPanel extends JPanel implements StepView {
    private static final Color BAR = new Color(70, 130, 180);
    private static final Color COMPARE = new Color(240, 200, 40);
    private static final Color CHANGE = new Color(220, 70, 70);
    private static final Color DONE = new Color(60, 170, 90);

    private int[] initial = new int[0];
    private int[] arr = new int[0];
    private boolean[] sorted = new boolean[0];
    private List<SortStep> steps = List.of();
    private int applied = 0;
    private SortStep last;

    public SortPanel() {
        setBackground(new Color(30, 30, 36));
        setPreferredSize(new Dimension(900, 450));
    }

    public void load(int[] data, SortAlgorithm alg) {
        initial = data.clone();
        steps = alg.steps(data);
        rebuild(0);
        repaint();
    }

    @Override
    public int stepCount() { return steps.size(); }

    @Override
    public void showStep(int k) {
        if (k < applied) {
            rebuild(k);                       // going backwards: replay from the start
        } else {
            while (applied < k) apply(steps.get(applied++));
        }
        last = k > 0 ? steps.get(k - 1) : null;
        repaint();
    }

    private void rebuild(int k) {
        arr = initial.clone();
        sorted = new boolean[arr.length];
        applied = 0;
        while (applied < k) apply(steps.get(applied++));
        last = k > 0 ? steps.get(k - 1) : null;
    }

    private void apply(SortStep s) {
        switch (s.type()) {
            case SWAP -> { int t = arr[s.i()]; arr[s.i()] = arr[s.j()]; arr[s.j()] = t; }
            case SET -> arr[s.i()] = s.value();
            case SORTED -> sorted[s.i()] = true;
            case COMPARE -> { /* nothing changes, only highlighted */ }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int n = arr.length;
        if (n == 0) return;

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int max = 1;
        for (int v : arr) max = Math.max(max, v);
        int pad = 10;
        double barW = (getWidth() - 2.0 * pad) / n;
        int usableH = getHeight() - 2 * pad;

        for (int i = 0; i < n; i++) {
            g2.setColor(colorFor(i));
            int h = (int) ((double) arr[i] / max * usableH);
            int x = (int) (pad + i * barW);
            int w = Math.max(1, (int) barW - 2);
            g2.fillRect(x, getHeight() - pad - h, w, h);
        }
    }

    private Color colorFor(int i) {
        if (last != null && (last.i() == i || last.j() == i)) {
            return last.type() == SortStep.Type.COMPARE ? COMPARE
                 : last.type() == SortStep.Type.SORTED ? DONE : CHANGE;
        }
        return sorted[i] ? DONE : BAR;
    }
}
