package dev.phantom.client;

import java.util.ArrayDeque;
import java.util.Deque;

public final class CpsCounter {
    private static final Deque<Long> CLICKS = new ArrayDeque<>();
    private CpsCounter() {}
    public static void click() {
        long now = System.currentTimeMillis();
        synchronized (CLICKS) { CLICKS.addLast(now); trim(now); }
    }
    public static int getCps() {
        long now = System.currentTimeMillis();
        synchronized (CLICKS) { trim(now); return CLICKS.size(); }
    }
    private static void trim(long now) {
        while (!CLICKS.isEmpty() && now - CLICKS.peekFirst() > 1000L) CLICKS.removeFirst();
    }
}
