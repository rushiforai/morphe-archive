/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Maintains a bounded RIF-style forward navigation stack so users can jump back
 * to the screen or URL they most recently navigated back from.
 */
public final class ForwardNavigationHelper {
    private static final int MAX_DEPTH = 16;
    private static final Deque<String> FORWARD_STACK = new ArrayDeque<>();

    private ForwardNavigationHelper() {}

    public static synchronized void recordPoppedDestination(String destination) {
        if (destination == null || destination.isEmpty()) return;
        if (!FORWARD_STACK.isEmpty() && destination.equals(FORWARD_STACK.peek())) {
            return;
        }
        while (FORWARD_STACK.size() >= MAX_DEPTH) {
            FORWARD_STACK.removeLast();
        }
        FORWARD_STACK.push(destination);
    }

    public static synchronized boolean canGoForward() {
        return !FORWARD_STACK.isEmpty();
    }

    public static synchronized String popForwardDestination() {
        return FORWARD_STACK.isEmpty() ? null : FORWARD_STACK.pop();
    }

    public static synchronized void clear() {
        FORWARD_STACK.clear();
    }
}
