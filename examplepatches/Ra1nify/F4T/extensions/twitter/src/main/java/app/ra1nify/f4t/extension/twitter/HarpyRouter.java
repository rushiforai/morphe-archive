package app.ra1nify.f4t.extension.twitter;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;

/** Transient page stack and back dispatcher. */
final class HarpyRouter {

    static final int MAX_TRANSIENT_DEPTH = 16;

    interface BackHost {
        boolean dismissTopOverlay();

        boolean currentPageHandlesBack();

        void closeTransient();

        boolean detailHostHandlesBack();

        boolean returnToHomeTabIfNeeded();

        void onExitBackPressed();
    }

    private final Deque<HarpyPage> transientStack = new ArrayDeque<HarpyPage>();

    boolean isEmpty() {
        return transientStack.isEmpty();
    }

    int size() {
        return transientStack.size();
    }

    HarpyPage peek() {
        return transientStack.peek();
    }

    HarpyPage pop() {
        return transientStack.isEmpty() ? null : transientStack.pop();
    }

    List<HarpyPage> snapshot() {
        return new ArrayList<HarpyPage>(transientStack);
    }

    Iterator<HarpyPage> descendingIterator() {
        return transientStack.descendingIterator();
    }

    /** Pushes a page; returns false and destroys it on duplicate route key. */
    boolean push(HarpyPage page, List<HarpyPage> createdPages) {
        if (page == null) return false;
        String nextKey = normalizeKey(page.routeKey());
        if (!nextKey.isEmpty() && !transientStack.isEmpty()) {
            HarpyPage top = transientStack.peek();
            String topKey = top != null ? normalizeKey(top.routeKey()) : "";
            if (nextKey.equals(topKey)) {
                safeDestroy(page);
                return false;
            }
        }
        transientStack.push(page);
        if (createdPages != null) {
            createdPages.add(page);
        }
        while (transientStack.size() > MAX_TRANSIENT_DEPTH) {
            HarpyPage evicted = transientStack.removeLast();
            if (createdPages != null) {
                createdPages.remove(evicted);
            }
            safeDestroy(evicted);
        }
        return true;
    }

    void remove(HarpyPage page, List<HarpyPage> createdPages) {
        if (page == null) return;
        transientStack.remove(page);
        if (createdPages != null) {
            createdPages.remove(page);
        }
    }

    /** Clears and destroys every transient page in LIFO order. */
    void clear(List<HarpyPage> createdPages) {
        while (!transientStack.isEmpty()) {
            HarpyPage page = transientStack.pop();
            if (createdPages != null) {
                createdPages.remove(page);
            }
            safeDestroy(page);
        }
    }

    /** Clears the stack without destroying pages. */
    void clearWithoutDestroy(List<HarpyPage> createdPages) {
        while (!transientStack.isEmpty()) {
            HarpyPage page = transientStack.pop();
            if (createdPages != null) {
                createdPages.remove(page);
            }
        }
    }

    boolean handleBack(BackHost host) {
        if (host == null) return false;
        if (host.dismissTopOverlay()) return true;
        if (host.currentPageHandlesBack()) return true;
        if (!transientStack.isEmpty()) {
            host.closeTransient();
            return true;
        }
        if (host.detailHostHandlesBack()) return true;
        if (host.returnToHomeTabIfNeeded()) return true;
        host.onExitBackPressed();
        return true;
    }

    private static String normalizeKey(String raw) {
        return raw == null ? "" : raw.trim();
    }

    private static void safeDestroy(HarpyPage page) {
        if (page == null) return;
        try {
            page.onDestroy();
        } catch (Throwable ignored) {
        }
    }
}
