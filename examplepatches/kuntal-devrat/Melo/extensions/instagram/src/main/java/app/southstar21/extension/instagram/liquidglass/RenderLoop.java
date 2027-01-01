package app.southstar21.extension.instagram.liquidglass;

import android.graphics.RenderNode;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.WeakHashMap;

import app.southstar21.extension.instagram.Crashes;
import app.southstar21.extension.instagram.Health;
import app.southstar21.extension.shared.liquidglass.Siblings;

/**
 * Keeps the glass from drawing itself.
 *
 * <p>A glass part records Instagram's views into a render node of its own and draws that node
 * in its view. The recording holds on to those views' render nodes, and they change with
 * Instagram's tree. If the glass's view ever ends up inside a view it recorded, or inside a view
 * another glass recorded while that glass sits inside one of ours, the nodes form a loop.
 * Android's renderer walks it until its stack runs out and Instagram closes with a SIGSEGV in
 * libhwui, with not one frame of ours in the crash.
 *
 * <p>Each part keeps a {@link Recording}: the views it recorded and the views it is drawn in.
 * Before it draws, and before every frame of a window with glass in it, the recordings are
 * checked for a loop. A part in one drops its recording ({@link RenderNode#discardDisplayList})
 * and draws its plain look until the loop is gone. All on the main thread.
 */
final class RenderLoop {
    private static final String TAG = "southstar21/RenderLoop";
    /** Every recording there is, weakly: the glass part that owns one keeps it. */
    private static final Set<Recording> ALL = Collections.newSetFromMap(new WeakHashMap<>());
    /** Recordings being made, innermost last: a view drawn into one may record another inside it. */
    private static final ArrayList<Recording> OPEN = new ArrayList<>();
    /** Windows (by their root view) that check for a loop before every frame. */
    private static final Set<View> WATCHED = Collections.newSetFromMap(new WeakHashMap<>());
    /** A part counts as drawing, for a crash report, this long after it last drew. */
    private static final long DRAWING_MS = 3000;
    /** How often what is drawing is written down for a crash report, at most. */
    private static final long NOTE_MS = 1000;
    /** Parts that ran into a loop in this session, for a crash report. */
    private static final TreeSet<String> LOOPED = new TreeSet<>();
    private static long notedAt;
    private static String noted;

    private RenderLoop() {
    }

    static {
        Siblings.onChildDrawn = RenderLoop::recorded;
    }

    /** One glass part's recording of Instagram's views. */
    static final class Recording {
        /** The part's name in a crash report, a few lowercase words. */
        private String part;
        private final ArrayList<WeakReference<View>> views = new ArrayList<>();
        private final ArrayList<WeakReference<View>> hosts = new ArrayList<>();
        private RenderNode[] nodes = new RenderNode[0];
        private long drawnAt;
        private boolean logged;

        Recording(String part) {
            this.part = part;
            ALL.add(this);
        }

        /** Renames the part, for a glass used in more than one place. */
        Recording named(String part) {
            this.part = part;
            return this;
        }

        /** The part's own nodes that hold the recorded views: dropped when they make a loop. */
        Recording nodes(RenderNode... nodes) {
            this.nodes = nodes;
            return this;
        }

        /** A new recording starts: the views {@link #recorded} until {@link #end} are what it holds. */
        void begin() {
            views.clear();
            OPEN.add(this);
        }

        void end() {
            int at = OPEN.lastIndexOf(this);
            if (at >= 0) OPEN.remove(at);
        }

        /** Nothing recorded any more (the part dropped its recording). */
        void clear() {
            views.clear();
        }

        /** {@code host} no longer draws this recording. */
        void dropHost(View host) {
            for (int i = hosts.size() - 1; i >= 0; i--) {
                View h = hosts.get(i).get();
                if (h == null || h == host) hosts.remove(i);
            }
        }

        /**
         * Call right before {@code host} draws the recording. False when that would close a loop:
         * the recording has been dropped then, and the part draws without it this time.
         */
        boolean drawIn(View host) {
            if (host == null) return true;
            addHost(host);
            watch(host);
            drawnAt = SystemClock.uptimeMillis();
            if (!inLoop(this)) return true;
            cut();
            return false;
        }

        private void addHost(View host) {
            for (int i = hosts.size() - 1; i >= 0; i--) {
                View h = hosts.get(i).get();
                if (h == host) return;
                if (h == null) hosts.remove(i);
            }
            hosts.add(new WeakReference<>(host));
        }

        /** Drops what was recorded, so no node of ours holds the loop, and redraws the hosts. */
        private void cut() {
            // Before the views go: which loop it was, for the report.
            String loop = logged ? null : describe(this);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                for (RenderNode n : nodes) if (n != null) n.discardDisplayList();
            }
            views.clear();
            for (int i = 0; i < hosts.size(); i++) {
                View h = hosts.get(i).get();
                if (h != null) h.invalidate();
            }
            if (LOOPED.add(part)) note();
            if (!logged) {
                logged = true;
                Log.w(TAG, part + " would have drawn itself (" + loop + "): drawn without its backdrop while that lasts");
                // In Health too, and so in a bug report: Instagram stays open now, so no crash
                // report would ever say which part looped, and where.
                Health.report(Health.feature(part.startsWith("bar") ? "Navigation bar" : "Liquid Glass",
                        "Glass loop in " + part), new IllegalStateException(loop));
            }
        }

        /** The host of this recording that is {@code v} or inside it, or null. */
        private View hostInside(View v) {
            for (int i = 0; i < hosts.size(); i++) {
                View h = hosts.get(i).get();
                if (h == null) continue;
                for (Object p = h; p instanceof View; p = ((View) p).getParent()) if (p == v) return h;
            }
            return null;
        }

        /** Whether a host of this recording is {@code v} or inside it. */
        private boolean drawnInside(View v) {
            return hostInside(v) != null;
        }

        private boolean drawing(long now) {
            if (now - drawnAt > DRAWING_MS) return false;
            for (int i = 0; i < hosts.size(); i++) {
                View h = hosts.get(i).get();
                if (h != null && h.isAttachedToWindow()) return true;
            }
            return false;
        }
    }

    /** {@code v} is being drawn into the recording being made, if one is. */
    static void recorded(View v) {
        if (v == null || OPEN.isEmpty()) return;
        Recording r = OPEN.get(OPEN.size() - 1);
        for (int i = 0; i < r.views.size(); i++) if (r.views.get(i).get() == v) return;
        r.views.add(new WeakReference<>(v));
    }

    /** Checks the window {@code host} is in for loops before each of its frames, once per window. */
    private static void watch(View host) {
        if (!host.isAttachedToWindow()) return;
        View root = host.getRootView();
        if (root == null || WATCHED.contains(root)) return;
        WATCHED.add(root);
        root.getViewTreeObserver().addOnPreDrawListener(() -> {
            beforeFrame(root);
            return true;
        });
    }

    /**
     * Instagram may move a view between frames without any glass drawing again (a header moved
     * to another page, say), and a recording kept from before can close a loop then. Cut those
     * before the frame goes to the renderer.
     */
    private static void beforeFrame(View root) {
        try {
            Recording[] all = ALL.toArray(new Recording[0]);
            for (Recording r : all) {
                if (!r.views.isEmpty() && inRoot(r, root) && reaches(r, r, all, new IdentityHashMap<>())) r.cut();
            }
            long now = SystemClock.uptimeMillis();
            if (now - notedAt >= NOTE_MS) {
                notedAt = now;
                note();
            }
        } catch (Throwable t) {
            // Never more trouble than a frame drawn as it is.
        }
    }

    private static boolean inRoot(Recording r, View root) {
        for (int i = 0; i < r.hosts.size(); i++) {
            View h = r.hosts.get(i).get();
            if (h != null && h.getRootView() == root) return true;
        }
        return false;
    }

    private static boolean inLoop(Recording r) {
        try {
            if (r.views.isEmpty()) return false;
            return reaches(r, r, ALL.toArray(new Recording[0]), new IdentityHashMap<>());
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * Whether drawing {@code from}'s recording draws {@code target}'s: one of the views it
     * recorded holds a host of {@code target}, or of a recording that leads there. A few
     * recordings of a few views each: walking up from the hosts costs next to nothing.
     */
    private static boolean reaches(Recording from, Recording target, Recording[] all, Map<Recording, Boolean> seen) {
        for (int i = 0; i < from.views.size(); i++) {
            View v = from.views.get(i).get();
            if (v == null || !v.isAttachedToWindow()) continue;
            for (Recording r : all) {
                if (!r.drawnInside(v)) continue;
                if (r == target) return true;
                if (seen.put(r, Boolean.TRUE) == null && reaches(r, target, all, seen)) return true;
            }
        }
        return false;
    }

    /**
     * The loop through {@code r}, short enough for a report: the parts it runs through, then the
     * view recorded that holds {@code r}'s own view, by their ids ("top edge > header buttons;
     * page_container holds right_button"). Our own words and Instagram's view ids, nothing a
     * person wrote.
     */
    private static String describe(Recording r) {
        try {
            ArrayList<String> path = new ArrayList<>();
            String[] where = new String[1];
            if (!path(r, r, ALL.toArray(new Recording[0]), new IdentityHashMap<>(), path, where)) return "loop";
            return r.part + " > " + String.join(" > ", path) + (where[0] != null ? "; " + where[0] : "");
        } catch (Throwable t) {
            return "loop";
        }
    }

    private static boolean path(Recording from, Recording target, Recording[] all, Map<Recording, Boolean> seen,
                                ArrayList<String> path, String[] where) {
        for (int i = 0; i < from.views.size(); i++) {
            View v = from.views.get(i).get();
            if (v == null || !v.isAttachedToWindow()) continue;
            for (Recording r : all) {
                View host = r.hostInside(v);
                if (host == null) continue;
                path.add(r.part);
                if (r == target) {
                    where[0] = name(v) + (host == v ? " is" : " holds " + name(host));
                    return true;
                }
                if (seen.put(r, Boolean.TRUE) == null && path(r, target, all, seen, path, where)) return true;
                path.remove(path.size() - 1);
            }
        }
        return false;
    }

    /** A view by its id's name, else its class's simple name. */
    private static String name(View v) {
        if (v.getId() != View.NO_ID) {
            try {
                return v.getResources().getResourceEntryName(v.getId());
            } catch (Throwable ignored) {
                // A generated id: the class says more.
            }
        }
        return v.getClass().getSimpleName();
    }

    /**
     * Writes down which glass parts are drawing, and any that ran into a loop, for a crash this
     * session (Instagram may close in Android's renderer, where no frame says it was the glass).
     */
    private static void note() {
        long t = SystemClock.uptimeMillis();
        TreeSet<String> drawing = new TreeSet<>();
        for (Recording r : ALL.toArray(new Recording[0])) if (r.drawing(t)) drawing.add(r.part);
        StringBuilder b = new StringBuilder("glass: ").append(drawing.isEmpty() ? "none" : String.join(", ", drawing));
        if (!LOOPED.isEmpty()) b.append("; loop stopped: ").append(String.join(", ", LOOPED));
        String text = b.toString();
        if (text.equals(noted)) return;
        noted = text;
        Crashes.setContext(text);
    }
}
