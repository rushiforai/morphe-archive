package dev.jason.gboardpatches.extension.typing;

/** Clears a synthetic Shift re-case Caps Lock when the selection or cursor leaves the word. */
public final class ShiftRecaseGuard {
    private static final Object LOCK = new Object();
    private static boolean active;
    private static int spanStart;
    private static int spanEnd;

    private ShiftRecaseGuard() {}

    public static void onShiftRecase(int start, int end) {
        synchronized (LOCK) {
            active = true;
            spanStart = Math.min(start, end);
            spanEnd = Math.max(start, end);
        }
    }

    public static boolean onSelectionChanged(int selectionStart, int selectionEnd) {
        synchronized (LOCK) {
            if (!active) {
                return false;
            }
            boolean reset = selectionStart != selectionEnd
                    || selectionStart < spanStart
                    || selectionStart > spanEnd;
            if (reset) {
                active = false;
            }
            return reset;
        }
    }

    public static boolean onUpdateSelection(int selectionStart, int selectionEnd) {
        return onSelectionChanged(selectionStart, selectionEnd);
    }

    public static boolean isRecaseActive() {
        synchronized (LOCK) {
            return active;
        }
    }

    public static void clear() {
        synchronized (LOCK) {
            active = false;
        }
    }
}
