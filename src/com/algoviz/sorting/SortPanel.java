package com.algoviz.sorting;

import com.algoviz.core.Anim;
import com.algoviz.core.StepView;
import com.algoviz.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Area;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import java.util.function.IntConsumer;

/**
 * Draws the array as bars with custom painting, and replays SortSteps onto it.
 *
 * <p>State is rebuilt purely from (initial array + first k steps), which is what makes
 * stepping backwards and scrubbing possible. Counters are derived the same way, so they
 * also go down when you step back.
 */
public class SortPanel extends JComponent implements StepView {

    private int[] initial = new int[0];
    private int[] arr = new int[0];
    private boolean[] sorted = new boolean[0];
    private List<SortStep> steps = List.of();
    private SortAlgorithm algorithm;
    private int applied = 0;
    private SortStep last;
    private int marker = -1;              // index shown in violet (pivot / current minimum)
    private int maxValue = 1;
    private long comparisons, writes;

    private final boolean compact;        // race lanes: no grid, no labels
    private IntConsumer valueListener;    // sound hook: receives the value just touched

    // ---- animation state ----
    private final Timer frames = new Timer(15, e -> onFrame());
    private int animA = -1, animB = -1;   // the two indices of a swap that is sliding
    private long animStart;
    private int animMs = 140;
    private long sweepStart = -1;         // green "victory sweep" when the sort completes

    public SortPanel() { this(false); }

    public SortPanel(boolean compact) {
        this.compact = compact;
        setOpaque(false);
        setPreferredSize(new Dimension(700, 420));
    }

    public void load(int[] data, SortAlgorithm alg) {
        frames.stop();
        initial = data.clone();
        algorithm = alg;
        steps = alg.steps(data);
        maxValue = 1;
        for (int v : initial) maxValue = Math.max(maxValue, v);
        rebuild(0);
        repaint();
    }

    public void setValueListener(IntConsumer l) { valueListener = l; }

    /** Swap slide duration; the view keeps it a bit shorter than the playback delay. */
    public void setAnimMs(int ms) { animMs = Math.max(0, ms); }

    @Override public int stepCount() { return steps.size(); }

    @Override
    public void showStep(int k) {
        k = Math.max(0, Math.min(steps.size(), k));
        if (k < applied) {
            rebuild(k);                               // going backwards: replay from the start
            animA = animB = -1;
            sweepStart = -1;
        } else {
            int before = applied;
            while (applied < k) apply(steps.get(applied++));
            last = k > 0 ? steps.get(k - 1) : null;
            if (k - before == 1 && last.type() == SortStep.Type.SWAP && animMs > 20) {
                animA = last.i();
                animB = last.j();
                animStart = System.nanoTime();
                frames.start();
            } else {
                animA = animB = -1;
            }
            if (k == steps.size() && k > before && !steps.isEmpty()) {
                sweepStart = System.nanoTime();
                frames.start();
            }
            if (valueListener != null && last != null && k - before == 1) {
                int idx = last.i();
                if (idx >= 0 && idx < arr.length) valueListener.accept(arr[idx]);
            }
        }
        repaint();
    }

    private void rebuild(int k) {
        arr = initial.clone();
        sorted = new boolean[arr.length];
        marker = -1;
        comparisons = writes = 0;
        applied = 0;
        while (applied < k) apply(steps.get(applied++));
        last = k > 0 ? steps.get(k - 1) : null;
    }

    private void apply(SortStep s) {
        switch (s.type()) {
            case SWAP -> {
                int t = arr[s.i()]; arr[s.i()] = arr[s.j()]; arr[s.j()] = t;
                if (marker == s.i()) marker = s.j(); else if (marker == s.j()) marker = s.i();  // marker follows its value
                writes++;
            }
            case SET -> { arr[s.i()] = s.value(); writes++; }
            case SORTED -> { sorted[s.i()] = true; if (marker == s.i()) marker = -1; }
            case COMPARE -> comparisons++;
            case PIVOT -> marker = s.i();
        }
    }

    // ---- read-only accessors for the view ----
    public long comparisons() { return comparisons; }
    public long writes() { return writes; }
    public int length() { return arr.length; }
    public boolean isDone() { return applied >= steps.size(); }
    public int[] data() { return initial.clone(); }

    /** Pseudocode line of the step just shown, or -1. */
    public int currentLine() { return last == null ? -1 : last.line(); }

    /** A plain-English description of the step just shown. */
    public String narration() {
        if (steps.isEmpty()) return "Nothing to sort.";
        if (last == null) return "Ready. Press play or step forward to begin.";
        if (applied >= steps.size()) return "Done! The array is sorted.";
        if (last.note() != null) return last.note();
        return switch (last.type()) {
            case COMPARE -> {
                int x = arr[last.i()], y = arr[last.j()];
                yield "Compare " + x + " and " + y + (x > y ? ": out of order" : ": in order");
            }
            case SWAP -> "Swap " + arr[last.j()] + " and " + arr[last.i()];
            case SET -> "Write " + last.value() + " at position " + last.i();
            case SORTED -> arr[last.i()] + " is in its final position";
            case PIVOT -> (algorithm == null ? "Pivot" : algorithm.markerName()) + " = " + arr[last.i()];
        };
    }

    private void onFrame() {
        boolean active = false;
        if (animA >= 0) {
            if ((System.nanoTime() - animStart) / 1e6 >= animMs) animA = animB = -1; else active = true;
        }
        if (sweepStart >= 0) {
            if ((System.nanoTime() - sweepStart) / 1e6 >= sweepMs()) sweepStart = -1; else active = true;
        }
        repaint();
        if (!active) frames.stop();
    }

    private double sweepMs() { return 500 + arr.length * 6; }

    // ---- painting ----
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g.create());
        int n = arr.length;
        int w = getWidth(), h = getHeight();
        int padX = compact ? 6 : 16, padTop = compact ? 8 : 28, padBottom = compact ? 6 : 14;
        int usableH = h - padTop - padBottom;
        int baseY = h - padBottom;

        if (!compact) {                                   // faint measurement grid, oscilloscope style
            g2.setColor(Theme.alpha(Theme.BORDER, 110));
            g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1f, new float[]{3f, 5f}, 0f));
            for (int q = 1; q <= 3; q++) {
                int y = baseY - usableH * q / 4;
                g2.drawLine(padX, y, w - padX, y);
            }
            g2.setStroke(new BasicStroke(1f));
            g2.setColor(Theme.BORDER);
            g2.drawLine(padX, baseY, w - padX, baseY);
        }
        if (n == 0) { g2.dispose(); return; }

        double slot = (w - 2.0 * padX) / n;
        double barW = slot > 5 ? slot * 0.76 : Math.max(1, slot - 0.6);
        double radius = Math.min(barW, compact ? 4 : 8);
        boolean labels = !compact && n <= 32 && slot >= 20;

        double animT = animA >= 0 ? Anim.easeInOutCubic(Math.min(1, (System.nanoTime() - animStart) / 1e6 / Math.max(1, animMs))) : 1;
        double sweepPos = sweepStart >= 0 ? (System.nanoTime() - sweepStart) / 1e6 / sweepMs() * (n + 8) - 4 : -99;

        for (int i = 0; i < n; i++) {
            double x = padX + i * slot + (slot - barW) / 2;
            if (i == animA || i == animB) {               // slide from the partner's position
                int from = i == animA ? animB : animA;
                double fromX = padX + from * slot + (slot - barW) / 2;
                x = fromX + (x - fromX) * animT;
            }
            double bh = Math.max(2, (double) arr[i] / maxValue * usableH);
            double y = baseY - bh;
            Shape bar = topRounded(x, y, barW, bh, radius);

            Color hl = highlightFor(i);
            if (hl != null) {                              // glow behind active bars
                g2.setColor(Theme.alpha(hl, 45));
                g2.fill(topRounded(x - 3, y - 3, barW + 6, bh + 3, radius + 3));
                g2.setPaint(new GradientPaint(0, (float) y, Theme.mix(hl, Color.WHITE, 0.15f), 0, baseY, Theme.mix(hl, Theme.BG, 0.35f)));
            } else if (sorted[i]) {
                g2.setPaint(new GradientPaint(0, (float) y, Theme.ACCENT, 0, baseY, Theme.ACCENT_DIM));
            } else {
                g2.setPaint(new GradientPaint(0, (float) y, Theme.BAR_TOP, 0, baseY, Theme.BAR_BOTTOM));
            }
            g2.fill(bar);

            double d = Math.abs(i - sweepPos);
            if (d < 4) {                                   // completion sweep highlight
                g2.setColor(Theme.alpha(Color.WHITE, (int) (110 * (1 - d / 4))));
                g2.fill(bar);
            }

            if (labels) {
                String txt = String.valueOf(arr[i]);
                g2.setFont(Theme.mono(11f));
                FontMetrics fm = g2.getFontMetrics();
                g2.setColor(hl != null ? hl : Theme.TEXT_MUTED);
                g2.drawString(txt, (float) (x + (barW - fm.stringWidth(txt)) / 2), (float) (y - 6));
            }
        }
        g2.dispose();
    }

    private Color highlightFor(int i) {
        if (last != null && applied < steps.size()) {     // no highlights once the sort is finished
            boolean involved = last.i() == i || last.j() == i;
            if (involved) {
                switch (last.type()) {
                    case COMPARE: return Theme.AMBER;
                    case SWAP: case SET: return Theme.CORAL;
                    case PIVOT: return Theme.VIOLET;
                    default: break;
                }
            }
        }
        if (i == marker) return Theme.VIOLET;
        return null;
    }

    /** A rectangle with only its top corners rounded. */
    private static Shape topRounded(double x, double y, double w, double h, double r) {
        Area a = new Area(new RoundRectangle2D.Double(x, y, w, h, r * 2, r * 2));
        a.add(new Area(new Rectangle2D.Double(x, y + Math.min(r, h / 2), w, h - Math.min(r, h / 2))));
        return a;
    }
}
