package app.ayham.extension.music.automix;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Best Mix order and Restore order (best-mix.md rules 1, 2, 7) on YouTube Music's queue, through
 * Morphe's Jam bridge (YouTubeMusicBridge.QueueAccess): the queue's songs after the playing one
 * (not the Autoplay lane), and that part put in a new order by YT's own queue moves, the ones its
 * drag-to-reorder makes. Each entry is moved, never fetched again; the playing one keeps its place.
 */
public final class QueueOrder {
    private static final String TAG = "AyhamBestMix";
    private static final String JAM = "app.morphe.extension.music.patches.jam.YouTubeMusicBridge";
    private static final Handler main = new Handler(Looper.getMainLooper());
    /** Apple lookups at a time (they go to the network), and each round's longest wait (the extension's). */
    private static final int APPLE_AT_ONCE = 6;
    private static final long APPLE_WAIT_MS = Analyzer.APPLE_WAIT_MS;

    private QueueOrder() {
    }

    /** What Restore puts back (BestMix.Undo), null: nothing. */
    private static volatile BestMix.Undo undo;
    private static volatile boolean busy;

    /**
     * Rule 1: Restore is offered while the queue Best Mix sorted still plays (the playing song is one
     * of it, also one before the sorted songs after going back) and not while a sort runs. Restore
     * itself checks the rest on YT's queue: fewer than half of its songs left there, and it is dropped.
     */
    public static boolean canRestore() {
        BestMix.Undo u = undo;
        if (busy || u == null || u.alive().size() * 2 < u.size()) return false;
        String cur = Automix.currentId();
        return cur == null || cur.equals(u.current) || u.ids.contains(cur) || u.earlier.contains(cur);
    }

    /** Rule 1: a mix is being built, armed or playing; rewriting the queue now would change its next song or end it. */
    static boolean mixPlaying() {
        return Automix.mixAhead();
    }

    public static boolean busy() {
        return busy;
    }

    /** YT's queue through the Jam bridge, or null when no player has made one yet. */
    private static final class Jam {
        Object access;
        Class<?> type;
        java.util.concurrent.Executor exec;
        Method items, current, videoId, title, artist;

        Object[] items() throws Exception {
            Object[] a = (Object[]) items.invoke(access);
            return a == null ? new Object[0] : a;
        }

        int current() throws Exception {
            return (int) current.invoke(access);
        }

        /** "" when the bridge has none (a null would end the sort with no word). */
        String id(Object item) throws Exception {
            String s = (String) videoId.invoke(access, item);
            return s == null ? "" : s;
        }

        /** The queue's title or artist of an entry, null when the bridge has none. */
        String name(Method m, Object item) {
            if (m == null) return null;
            try {
                return (String) m.invoke(access, item);
            } catch (Throwable t) {
                return null;
            }
        }

        /** Casting: the queue lives on the other device, and the bridge only edits a local one. */
        boolean local() {
            try {
                return (boolean) type.getMethod("patch_jamLocal").invoke(access);
            } catch (Throwable t) {
                return true;
            }
        }

        /** Runs [r] on YT's queue thread; false when it won't take it. */
        boolean run(Runnable r) {
            try {
                exec.execute(r);
                return true;
            } catch (Throwable t) {
                Log.w(TAG, "the queue thread refused the work", t);
                return false;
            }
        }
    }

    private static Jam jam() {
        try {
            Class<?> bridge = Class.forName(JAM);
            java.lang.reflect.Field f = bridge.getDeclaredField("queue");
            f.setAccessible(true);
            Object access = ((java.lang.ref.WeakReference<?>) f.get(null)).get();
            if (access == null) return null;
            Jam j = new Jam();
            j.access = access;
            j.type = Class.forName(JAM + "$QueueAccess");
            j.exec = (java.util.concurrent.Executor) j.type.getMethod("patch_jamExecutor").invoke(access);
            j.items = j.type.getMethod("patch_jamItems");
            j.current = j.type.getMethod("patch_jamCurrent");
            j.videoId = j.type.getMethod("patch_jamVideoId", Object.class);
            j.title = optional(j.type, "patch_jamTitle");
            j.artist = optional(j.type, "patch_jamArtist");
            return j;
        } catch (Throwable t) {
            Log.w(TAG, "no queue bridge", t);
            return null;
        }
    }

    private static Method optional(Class<?> type, String name) {
        try {
            return type.getMethod(name, Object.class);
        } catch (Throwable t) {
            return null;
        }
    }

    /** The queue as it is now (on YT's queue thread): its entries, the playing one, and the ones after it with their ids and names. */
    private static final class Snapshot {
        int index;
        String current;
        List<Object> items;
        List<String> ids = new ArrayList<>(), titles = new ArrayList<>(), artists = new ArrayList<>();
        List<Object> upcoming = new ArrayList<>();
        String currentTitle, currentArtist;
        /** The playing entry, and the ids of the songs up to it (for the undo: going back a song). */
        Object currentEntry;
        List<String> earlier = new ArrayList<>();
    }

    private static Snapshot snapshot(Jam j) throws Exception {
        if (!j.local()) throw new Refused("not while casting");
        Object[] items = j.items();
        int cur = j.current();
        if (items.length == 0 || cur < 0 || cur >= items.length) throw new Refused("YouTube Music's queue isn't ready");
        Snapshot s = new Snapshot();
        s.index = cur;
        s.items = Arrays.asList(items);
        s.current = j.id(items[cur]);
        s.currentEntry = items[cur];
        for (int i = 0; i <= cur; i++) s.earlier.add(j.id(items[i]));
        s.currentTitle = j.name(j.title, items[cur]);
        s.currentArtist = j.name(j.artist, items[cur]);
        for (int i = cur + 1; i < items.length; i++) {
            s.upcoming.add(items[i]);
            s.ids.add(j.id(items[i]));
            s.titles.add(j.name(j.title, items[i]));
            s.artists.add(j.name(j.artist, items[i]));
        }
        return s;
    }

    /** A refusal said as it is. */
    private static final class Refused extends Exception {
        Refused(String why) {
            super(why);
        }
    }

    /**
     * Rule 7: the entries after the playing one in [s] put in the order [want], in one go on YT's
     * queue thread, [before] run just before the first move. Answers how many entries moved; refused
     * when YT's queue reads back in another order than sent.
     */
    private static int write(Jam j, Snapshot s, List<Object> want, Runnable before) throws Exception {
        List<int[]> moves = BestMix.moves(s.upcoming, want);
        if (moves.isEmpty()) return 0;
        Method move;
        try {
            move = j.type.getMethod("patch_jamMove", int.class, int.class);
        } catch (NoSuchMethodException e) {
            throw new Refused("this Morphe version can't move songs in the queue");
        }
        int base = s.index + 1;
        try {
            BestMix.play(moves, before, (from, to) -> move.invoke(j.access, base + from, base + to));
        } catch (java.lang.reflect.InvocationTargetException e) {
            Log.w(TAG, "a queue move failed", e.getCause());
            throw new Refused("YouTube Music's queue refused the new order");
        }
        // checked as YT lists it now
        Object[] after = j.items();
        int idx = j.current();
        if (idx != s.index) Log.w(TAG, "the queue's index moved from " + s.index + " to " + idx);
        boolean same = after.length == base + want.size();
        for (int k = 0; same && k < want.size(); k++) same = after[base + k] == want.get(k);
        if (!same) {
            Log.w(TAG, "the queue reads back in another order than sent");
            throw new Refused("YouTube Music's queue came back in another order");
        }
        Log.i(TAG, moves.size() + " queue moves for the " + s.upcoming.size() + " songs after the playing one");
        return moves.size();
    }

    /** Best Mix order (rules 2-8): [done] gets the overview's line, on the main thread. */
    public static void bestMix(Consumer<String> done) {
        Jam j = jam();
        Context c = Automix.context();
        if (j == null || c == null) {
            done.accept("Not sorted: start a song in YouTube Music first.");
            return;
        }
        if (busy) {
            done.accept("Not sorted: Best Mix is already sorting.");
            return;
        }
        if (mixPlaying()) {
            done.accept("Not sorted: a mix is playing.");
            return;
        }
        busy = true;
        Consumer<String> end = line -> main.post(() -> {
            busy = false;
            done.accept(line);
        });
        String refused = "Not sorted: YouTube Music's queue is busy, try again.";
        if (!j.run(() -> {
            Snapshot q;
            try {
                q = snapshot(j);
            } catch (Throwable t) {
                end.accept("Not sorted: " + why(t) + ".");
                return;
            }
            // the sort off YT's queue thread: saved analyses read from disk, Apple's from the network
            new Thread(() -> {
                try {
                    int n = Math.min(BestMix.MAX_SONGS, q.ids.size());
                    List<String> ids = q.ids.subList(0, n);
                    Map<String, String[]> names = new HashMap<>();
                    names.put(q.current, new String[]{q.currentTitle, q.currentArtist});
                    for (int i = 0; i < n; i++) names.putIfAbsent(q.ids.get(i), new String[]{q.titles.get(i), q.artists.get(i)});
                    Map<String, Analysis> analyses = new HashMap<>();
                    Map<String, BestMix.Summary> summaries = summaries(c, q.current, ids, names, analyses);
                    // the bench's way (rule 6): Auto, default settings, no mixes heard lately
                    Planner.Settings s = BestMix.planSettings();
                    BestMix.PlanPair plan = (from, to) -> BestMix.planCost(s, from, to, analyses.get(from), analyses.get(to));
                    List<BestMix.Song> songs = new ArrayList<>();
                    for (String id : ids) songs.add(song(id, summaries, analyses));
                    long t0 = System.nanoTime();
                    BestMix.Result r = BestMix.sortQueue(songs, song(q.current, summaries, analyses), plan);
                    if (r.refused != null) {
                        end.accept("Not sorted: " + r.refused + ".");
                        return;
                    }
                    List<String> order = new ArrayList<>();
                    for (int i : r.order) order.add(ids.get(i));
                    int apple = 0;
                    for (BestMix.Summary x : summaries.values()) if ("apple".equals(x.source)) apple++;
                    Log.i(TAG, BestMix.said(r) + " in " + (System.nanoTime() - t0) / 1000000 + " ms | from Apple: " + apple
                            + " | no data: " + (ids.size() - countIn(ids, summaries)));
                    if (order.equals(ids)) {
                        end.accept(BestMix.ALREADY + ".");
                        return;
                    }
                    if (!j.run(() -> {
                        try {
                            // the queue as it is now: songs added since the read stay after the sorted ones
                            Snapshot now = snapshot(j);
                            if (!q.current.equals(now.current)) throw new Refused("another song is playing now");
                            // a mix may have armed while the songs were sorted
                            if (mixPlaying()) throw new Refused("a mix is playing");
                            int moved = write(j, now, reordered(now, order), () -> undo = BestMix.undoFor(undo, now.items, now.current, now.ids,
                                    now.upcoming, now.currentEntry, now.earlier));
                            if (moved > 0) {
                                Automix.refreshQueueNow();
                                end.accept(BestMix.said(r) + ".");
                            } else end.accept(BestMix.ALREADY + ".");
                        } catch (Throwable t) {
                            if (!(t instanceof Refused)) Log.w(TAG, "Best Mix failed", t);
                            // a move made before the failure stays undoable (the undo was saved first)
                            if (undo != null) Automix.refreshQueueNow();
                            end.accept("Not sorted: " + why(t) + ".");
                        }
                    })) end.accept(refused);
                } catch (Throwable t) {
                    Log.w(TAG, "Best Mix failed", t);
                    end.accept("Not sorted: " + why(t) + ".");
                }
            }, "AyhamBestMix").start();
        })) end.accept(refused);
    }

    /** The snapshot's upcoming entries in the order of [ids] (its own ids: no bridge call per comparison). */
    private static List<Object> reordered(Snapshot s, List<String> ids) {
        List<Integer> at = new ArrayList<>();
        for (int i = 0; i < s.upcoming.size(); i++) at.add(i);
        List<Object> want = new ArrayList<>();
        for (int i : BestMix.reordered(at, ids, s.ids::get)) want.add(s.upcoming.get(i));
        return want;
    }

    /** Restore order (rule 1): the songs Best Mix moved back in their old order; songs added since stay after them. */
    public static void restore(Consumer<String> done) {
        BestMix.Undo u = undo;
        Jam j = jam();
        if (u == null) {
            done.accept("Not restored: nothing to restore.");
            return;
        }
        if (j == null) {
            done.accept("Not restored: start a song in YouTube Music first.");
            return;
        }
        if (busy) {
            done.accept("Not restored: Best Mix is sorting.");
            return;
        }
        if (mixPlaying()) {
            done.accept("Not restored: a mix is playing.");
            return;
        }
        busy = true;
        Consumer<String> end = line -> main.post(() -> {
            busy = false;
            done.accept(line);
        });
        if (!j.run(() -> {
            String line;
            try {
                Snapshot s = snapshot(j);
                BestMix.Restore r = BestMix.restore(u, s.items, s.upcoming);
                if (r.refused != null) {
                    if (r.spent && undo == u) undo = null;
                    line = "Not restored: " + r.refused + ".";
                } else {
                    int moved = write(j, s, r.want, null);
                    if (undo == u) undo = null;
                    if (moved > 0) Automix.refreshQueueNow();
                    line = moved > 0 ? "Best Mix: the queue is back in its old order." : "Best Mix: the queue is already in its old order.";
                }
            } catch (Throwable t) {
                if (!(t instanceof Refused)) Log.w(TAG, "restore failed", t);
                line = "Not restored: " + why(t) + ".";
            }
            end.accept(line);
        })) end.accept("Not restored: YouTube Music's queue is busy, try again.");
    }

    private static String why(Throwable t) {
        return t instanceof Refused ? t.getMessage() : "something went wrong";
    }

    private static BestMix.Song song(String id, Map<String, BestMix.Summary> summaries, Map<String, Analysis> analyses) {
        return new BestMix.Song(id, summaries.get(id), analyses.containsKey(id));
    }

    private static int countIn(List<String> ids, Map<String, BestMix.Summary> summaries) {
        int n = 0;
        for (String id : ids) if (summaries.containsKey(id)) n++;
        return n;
    }

    /**
     * Rule 3: each song's summary from its saved analysis (then it can be planned too), else from
     * Apple's (looked up by the queue's title and artist, a few at a time, each round waited for at
     * most as long as an analysis waits for Apple), else none. Analyses are not waited for: only
     * saved ones count, read without being kept in memory.
     */
    private static Map<String, BestMix.Summary> summaries(Context c, String current, List<String> ids, Map<String, String[]> names,
                                                          Map<String, Analysis> analyses) {
        Map<String, BestMix.Summary> out = new HashMap<>();
        List<String> needApple = new ArrayList<>();
        LinkedHashSet<String> all = new LinkedHashSet<>();
        all.add(current);
        all.addAll(ids);
        for (String id : all) {
            if (id == null || id.isEmpty()) continue;
            Analysis a = Analyzer.saved(c, id);
            if (a != null && !a.stub && a.durationSec > 0) {
                analyses.put(id, a);
                out.put(id, BestMix.fromOurs(a));
            } else needApple.add(id);
        }
        if (BestMix.apple == null) BestMix.apple = AppleAnalysis.BEST_MIX;
        BestMix.AppleSource apple = BestMix.apple;
        if (apple == null || needApple.isEmpty()) return out;
        ExecutorService pool = Executors.newFixedThreadPool(Math.min(APPLE_AT_ONCE, needApple.size()));
        try {
            List<Future<BestMix.Apple>> found = new ArrayList<>();
            for (String id : needApple) {
                String[] nm = names.get(id);
                if (nm == null || nm[0] == null) nm = Automix.names(id);
                String title = nm == null ? null : nm[0], artist = nm == null ? null : nm[1];
                found.add(pool.submit(() -> apple.find(id, title, artist)));
            }
            // the rounds of APPLE_AT_ONCE run one after another: the last may end that many waits in
            long rounds = (needApple.size() + APPLE_AT_ONCE - 1) / APPLE_AT_ONCE;
            long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(APPLE_WAIT_MS * rounds);
            for (int i = 0; i < found.size(); i++) {
                try {
                    long left = Math.max(0, deadline - System.nanoTime());
                    BestMix.Apple ap = found.get(i).get(left, TimeUnit.NANOSECONDS);
                    if (ap != null && ap.attributes != null && ap.durationSec > 0) out.put(needApple.get(i), BestMix.fromApple(ap.attributes, ap.durationSec));
                } catch (java.util.concurrent.TimeoutException e) {
                    found.get(i).cancel(true);
                    Log.i(TAG, "Best Mix: no Apple Music analysis for " + needApple.get(i) + " (Apple took too long)");
                } catch (Exception e) {
                    // that song gets no summary
                }
            }
        } finally {
            pool.shutdownNow();
        }
        return out;
    }
}
