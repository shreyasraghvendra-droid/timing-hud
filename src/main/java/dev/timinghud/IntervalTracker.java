package dev.timinghud;

import java.util.ArrayDeque;

/** Press timing for one input group. Used only on the client thread. */
public final class IntervalTracker {
    private static final int WINDOW = 20;                 // intervals averaged
    private static final long IDLE_NS = 2_000_000_000L;   // longer gaps are pauses
    private static final long SECOND_NS = 1_000_000_000L;

    private final ArrayDeque<Long> intervals = new ArrayDeque<>();
    private final ArrayDeque<Long> recent = new ArrayDeque<>();
    private long previous;
    private boolean hasPrevious;
    private long sum;
    private long last = -1;

    public void press(long now) {
        if (hasPrevious && now - previous <= IDLE_NS) {
            last = now - previous;
            intervals.addLast(last);
            sum += last;
            if (intervals.size() > WINDOW) sum -= intervals.removeFirst();
        }
        previous = now;
        hasPrevious = true;
        recent.addLast(now);
        prune(now);
    }

    /** Stops the next press from being measured against an earlier one. */
    public void interrupt() {
        hasPrevious = false;
    }

    public int perSecond(long now) {
        prune(now);
        return recent.size();
    }

    public double lastMs() {
        return last < 0 ? -1 : last / 1_000_000.0;
    }

    public double averageMs() {
        return intervals.isEmpty() ? -1 : sum / (double) intervals.size() / 1_000_000.0;
    }

    private void prune(long now) {
        while (!recent.isEmpty() && now - recent.peekFirst() >= SECOND_NS) recent.removeFirst();
    }
}
