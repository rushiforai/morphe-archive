package app.diegiwg.extension.original2048;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.WeakHashMap;

/**
 * Stores the undo history of each game engine instance.
 *
 * The game engine class is obfuscated, so it is passed as a plain Object and used as an identity
 * key. A WeakHashMap lets an engine and its history be garbage collected together when a game view
 * is destroyed.
 */
public final class UndoManager {
    private static final int DEFAULT_LIMIT = 50;
    private static final WeakHashMap<Object, Deque<UndoSnapshot>> HISTORY = new WeakHashMap<>();
    private static int limit = DEFAULT_LIMIT;

    private UndoManager() {
    }

    public static void setLimit(int newLimit) {
        synchronized (HISTORY) {
            limit = Math.max(1, newLimit);
        }
    }

    public static void push(Object owner, int rows, int cols, int[] grid, long score, int gameState) {
        if (owner == null || grid == null || rows <= 0 || cols <= 0 || grid.length != rows * cols) {
            return;
        }

        synchronized (HISTORY) {
            Deque<UndoSnapshot> stack = HISTORY.get(owner);
            if (stack == null) {
                stack = new ArrayDeque<>();
                HISTORY.put(owner, stack);
            }

            stack.addLast(new UndoSnapshot(rows, cols, grid, score, gameState));
            while (stack.size() > limit) {
                stack.removeFirst();
            }
        }
    }

    public static UndoSnapshot pop(Object owner) {
        if (owner == null) {
            return null;
        }

        synchronized (HISTORY) {
            Deque<UndoSnapshot> stack = HISTORY.get(owner);
            if (stack == null || stack.isEmpty()) {
                HISTORY.remove(owner);
                return null;
            }

            UndoSnapshot snapshot = stack.removeLast();
            if (stack.isEmpty()) {
                HISTORY.remove(owner);
            }
            return snapshot;
        }
    }

    public static UndoSnapshot peek(Object owner) {
        if (owner == null) {
            return null;
        }

        synchronized (HISTORY) {
            Deque<UndoSnapshot> stack = HISTORY.get(owner);
            return stack == null || stack.isEmpty() ? null : stack.peekLast();
        }
    }

    public static void clear(Object owner) {
        if (owner == null) {
            return;
        }

        synchronized (HISTORY) {
            HISTORY.remove(owner);
        }
    }
}
