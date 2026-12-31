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
 * Best Mix order and Restore order (best-mix.md rules 1, 2, 7, 9) on YouTube Music's queue, through
 * Morphe's Jam bridge (YouTubeMusicBridge.QueueAccess). Pressed once it keeps going: the pool is the
 * whole playlist the song plays from (PlaylistSongs), the first block starts a queue of Best Mix's own
 * (Automix.freshQueue: the playing song goes on, the block behind it, no part of the playlist loads
 * after it), the next block is added with YT's "Add to queue" once 5 or fewer songs are left. It ends
 * when another queue plays, on Shuffle, on Restore and on Play these mixes.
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

    /** The Best Mix run going on (rule 9), or null. */
    private static volatile BestMix.Run run;
    private static volatile boolean busy;
    /** The ids up to the playing one at the last check (rule 9.6, Shuffle). */
    private static List<String> lastEarlier;
    /** The overview's line, kept for when it opens again; [noted] hears each new one (main thread). */
    private static volatile String note;
    public static volatile Consumer<String> noted;
    /** The playlist the latest player response came from (Morphe's player response hook), or null. */
    private static volatile String playlistId;
    /**
     * Each recent player response's video, playlist and place in it, by video (the next song's response comes
     * early, during a crossfade): the playing song's own is looked up by its id. Its entry there may be another
     * version of it (music-only plays the song): then its place is not known and the Run leaves it out by id.
     */
    private static final Map<String, Object[]> responses = java.util.Collections.synchronizedMap(new java.util.LinkedHashMap<String, Object[]>(8, 0.75f, false) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Object[]> e) {
            return size() > 6;
        }
    });
    /** Each run's checks carry its number: a check left over from an ended run stops (a press again within 4 s). */
    private static volatile int generation;
    /** The playlist Best Mix last read and its songs: its own queue, played on, is tied to none. */
    private static volatile String origin;
    private static volatile java.util.Set<String> originIds = new java.util.HashSet<>();
    private static final Map<String, String[]> listedNames = new java.util.concurrent.ConcurrentHashMap<>();
    private static final long CHECK_MS = 4000;
    private static final java.util.Random random = new java.util.Random();

    /** Injection point (Morphe's QueueLikeFilterPatch.onPlaylistChanged): each player response's video and playlist. */
    public static void onPlaylist(String videoId, String newPlaylistId, int index) {
        playlistId = newPlaylistId;
        if (videoId == null) return;
        synchronized (responses) {
            responses.remove(videoId); // put again: the latest last
            responses.put(videoId, new Object[]{newPlaylistId, index});
        }
    }

    /**
     * The playlist and place the player response for [videoId] gave. None for it (music-only: the response is
     * the song version's): the latest one that isn't for a song [upcoming] (an early response for the next song);
     * {latest list, -1} when there is none.
     */
    static Object[] placeOf(String videoId, java.util.Collection<String> upcoming) {
        synchronized (responses) {
            Object[] r = videoId == null ? null : responses.get(videoId);
            if (r != null) return r;
            Object[] latest = null;
            for (Map.Entry<String, Object[]> e : responses.entrySet()) if (!upcoming.contains(e.getKey())) latest = e.getValue();
            return latest != null ? latest : new Object[]{playlistId, -1};
        }
    }

    /** Rule 1: Restore is offered while Best Mix keeps going (rule 9.6) and nothing is being written. */
    public static boolean canRestore() {
        return run != null && !busy;
    }

    /** Rule 1: a mix is being built, armed or playing; rewriting the queue now would change its next song or end it. */
    static boolean mixPlaying() {
        return Automix.mixAhead();
    }

    public static boolean busy() {
        return busy;
    }

    /** The overview's last line about Best Mix, or null. */
    public static String note() {
        return note;
    }

    private static void say(String line) {
        note = line;
        main.post(() -> {
            Consumer<String> n = noted;
            if (n != null) n.accept(line);
        });
    }

    /** Rule 9.6: the run ends (Shuffle, the queue replaced, Restore, Play these mixes). */
    static void end(String why) {
        if (run == null) return;
        run = null;
        generation++;
        lastEarlier = null;
        Log.i(TAG, "Best Mix stopped: " + why);
        say("Best Mix stopped: " + why + ".");
    }

    /**
     * Another queue is being written over the running Best Mix (Play these mixes): held, not ended, until it is
     * there (rule 9.6); a failed write leaves it going. The answer to give the write, on the main thread.
     */
    static Consumer<String> replacing(String why, Consumer<String> done) {
        BestMix.Run r = run;
        generation++;
        busy = true;
        return failed -> {
            busy = false;
            if (r != null && run == r) {
                if (failed == null) end(why);
                else resume(r);
            }
            done.accept(failed);
        };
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
            Object access = MorpheQueue.access();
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
        String current;
        List<String> ids = new ArrayList<>(), titles = new ArrayList<>(), artists = new ArrayList<>();
        String currentTitle, currentArtist;
        /** The ids of the songs up to the playing one (rule 9.6, Shuffle). */
        List<String> earlier = new ArrayList<>();
    }

    private static Snapshot snapshot(Jam j) throws Exception {
        if (!j.local()) throw new Refused("not while casting");
        Object[] items = j.items();
        int cur = j.current();
        if (items.length == 0 || cur < 0 || cur >= items.length) throw new Refused("YouTube Music's queue isn't ready");
        Snapshot s = new Snapshot();
        s.current = j.id(items[cur]);
        for (int i = 0; i <= cur; i++) s.earlier.add(j.id(items[i]));
        s.currentTitle = j.name(j.title, items[cur]);
        s.currentArtist = j.name(j.artist, items[cur]);
        for (int i = cur + 1; i < items.length; i++) {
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

    /** The queue now, on YT's queue thread, handed to [then] off it; null when it can't be read. */
    private static void readNow(Jam j, Consumer<Snapshot> then) {
        if (!j.run(() -> {
            Snapshot s;
            try {
                s = snapshot(j);
            } catch (Throwable t) {
                s = null;
            }
            Snapshot f = s;
            new Thread(() -> then.accept(f), "AyhamBestMix").start();
        })) then.accept(null);
    }

    /** The block drawn, picked and sorted after [before] (rule 9.2), its songs out of the pool; the sort's numbers in [r]. */
    private static List<String> nextBlock(Context c, BestMix.Run r, String before, BestMix.Result[] said) {
        List<String> drawn = r.draw(random);
        Map<String, String[]> names = new HashMap<>(listedNames);
        Map<String, Analysis> analyses = new HashMap<>();
        Map<String, BestMix.Summary> summaries = summaries(c, before, drawn, names, analyses);
        List<BestMix.Song> songs = new ArrayList<>();
        for (String id : drawn) songs.add(song(id, summaries, analyses));
        BestMix.Song prev = song(before, summaries, analyses);
        // rule 4: the pairs with a saved mix as the block is drawn, by the queue's own ids: its bridge doesn't tell a video's song version
        java.util.Set<String> mixes = new java.util.HashSet<>();
        for (Map.Entry<String, MixOverride> e : Automix.savedOverrides().entrySet()) if (BestMix.isMix(e.getValue())) mixes.add(e.getKey());
        BestMix.SavedPair saved = (from, to) -> mixes.contains(from + ">" + to);
        BestMix.Block b = BestMix.pickBlock(songs, prev, BestMix.MAX_SONGS, saved);
        List<String> ids = new ArrayList<>();
        List<BestMix.Song> picked = new ArrayList<>();
        for (int i : b.take) {
            ids.add(drawn.get(i));
            picked.add(songs.get(i));
        }
        r.taken(ids);
        Planner.Settings s = BestMix.planSettings();
        BestMix.PlanPair plan = (from, to) -> BestMix.planCost(s, from, to, analyses.get(from), analyses.get(to));
        BestMix.Result res = BestMix.sortQueue(picked, prev, plan, saved);
        said[0] = res;
        List<String> order = new ArrayList<>();
        if (res.refused != null) order.addAll(ids);
        else for (int i : res.order) order.add(ids.get(i));
        Log.i(TAG, "Best Mix: block of " + order.size() + " after " + before + " (" + drawn.size() + " drawn, " + countIn(ids, summaries)
                + " with a summary) | " + (res.refused != null ? "not sorted: " + res.refused : res.saved + " with a saved mix, " + res.planned + " pairs planned, " + res.beatMatched + " on the beat")
                + " | pool left " + r.pool.size());
        return order;
    }

    /**
     * Best Mix order (rules 2-9): the whole playlist the song plays from is the pool; the first block
     * starts a queue of Best Mix's own (the playing song goes on from where it is, the block behind it:
     * mix-file.md rule 7's fresh queue, so no part of the playlist loads after it), and it keeps going
     * (check). [done] gets the overview's line, on the main thread.
     */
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
        // the running Best Mix is held (its checks paused), not ended, until the new order is written:
        // a sort that fails leaves it going (audit B3-03)
        final BestMix.Run old = run;
        generation++;
        busy = true;
        String[] listNow = new String[1];
        int[] listIndex = new int[1];
        Consumer<String> finish = line -> main.post(() -> {
            busy = false;
            if (old != null && run == old) resume(old);
            note = line;
            done.accept(line);
        });
        readNow(j, q -> {
            try {
                if (q == null) {
                    finish.accept("Not sorted: YouTube Music's queue isn't ready.");
                    return;
                }
                Object[] place = placeOf(q.current, q.ids);
                listNow[0] = (String) place[0];
                listIndex[0] = (int) place[1];
                String list = listNow[0];
                // rule 2: the whole playlist (analyse-queue.md rule 1), its own pages; the playing song's entry there left
                // out (YT's queue may hold another version of it, music-only playing the song). Without pages: the queue
                listedNames.clear();
                for (int i = 0; i < q.ids.size(); i++) listedNames.put(q.ids.get(i), new String[]{q.titles.get(i), q.artists.get(i)});
                // (the entry dropped by its row: greyed out rows, left out of the pool, count in the player's index)
                List<String> pages = PlaylistSongs.fetch(list, listedNames, null, listIndex[0]);
                if (pages == null && origin != null && !origin.equals(list) && originIds.contains(q.current)) {
                    // Best Mix's own queue plays (YT gives it a queue id, QPoL..., with no pages): the playlist its songs came from
                    // (the playing song's entry left out by its id, as a Run does)
                    Log.i(TAG, "Best Mix: the queue it wrote plays: the playlist it came from again");
                    list = origin;
                    pages = PlaylistSongs.fetch(origin, listedNames, null, -1);
                }
                if (pages != null) {
                    origin = list;
                    originIds = new java.util.HashSet<>(pages);
                    originIds.add(q.current);
                }
                List<String> all = new ArrayList<>();
                if (pages != null) {
                    all.addAll(pages);
                } else {
                    all.addAll(q.earlier);
                    all.addAll(q.ids);
                    // pressed again: the queue is in Best Mix's order by now, the playlist's is the first press's (rule 9.6)
                    if (old != null && old.written.contains(q.current)) all = BestMix.inOrderOf(old.playlist, all);
                }
                if (pages == null) Log.i(TAG, "Best Mix: " + (PlaylistSongs.listed(list) ? "the playlist's pages not read" : "no playlist with an end") + ": the queue alone");
                BestMix.Run r = new BestMix.Run(all, q.current);
                if (r.pool.size() < 3) {
                    finish.accept("Not sorted: not enough songs in the queue.");
                    return;
                }
                BestMix.Result[] said = new BestMix.Result[1];
                long t0 = System.nanoTime();
                List<String> ids = nextBlock(c, r, q.current, said);
                Log.i(TAG, "Best Mix: first block in " + (System.nanoTime() - t0) / 1000000 + " ms, " + r.total + " songs in the pool");
                if (mixPlaying()) {
                    finish.accept("Not sorted: a mix is playing.");
                    return;
                }
                if (!q.current.equals(Automix.currentId())) {
                    finish.accept("Not sorted: another song is playing now.");
                    return;
                }
                List<String> queue = new ArrayList<>();
                queue.add(q.current);
                queue.addAll(ids);
                main.post(() -> Automix.freshQueue(queue, true, why -> {
                    if (why != null) {
                        finish.accept("Not sorted: " + why + ".");
                        return;
                    }
                    r.written.addAll(queue);
                    r.block = 1;
                    if (old != null && run == old) end("pressed again");
                    run = r;
                    int gen = ++generation;
                    lastEarlier = null;
                    Automix.refreshQueueNow();
                    Automix.askNext(ids.get(0));
                    BestMix.Result res = said[0];
                    String text = res.refused != null ? "Best Mix: " + ids.size() + " songs queued at random (" + res.refused + ")" : BestMix.said(res);
                    finish.accept(text + ". It keeps going: " + r.queued() + " of " + r.total + " songs queued.");
                    main.postDelayed(() -> check(gen), CHECK_MS);
                }));
            } catch (Throwable t) {
                Log.w(TAG, "Best Mix failed", t);
                finish.accept("Not sorted: " + why(t) + ".");
            }
        });
    }

    /** A held Best Mix [r] goes on checking (a sort or restore that failed). */
    private static void resume(BestMix.Run r) {
        int gen = ++generation;
        lastEarlier = null;
        Log.i(TAG, "Best Mix goes on: the new order was not written");
        main.postDelayed(() -> check(gen), CHECK_MS);
    }

    /** Rule 9.4, 9.6: every 4 s while it keeps going: the ends, and the next block once 5 or fewer songs are left. */
    private static void check(int gen) {
        BestMix.Run r = run;
        if (r == null || gen != generation) return;
        Jam j = jam();
        if (busy || j == null || mixPlaying()) {
            main.postDelayed(() -> check(gen), CHECK_MS);
            return;
        }
        busy = true;
        List<String> block = new ArrayList<>();
        boolean[] sent = new boolean[1];
        readNow(j, q -> {
            boolean again = true;
            try {
                if (q == null || run != r) return;
                boolean shuffled = BestMix.shuffled(lastEarlier, q.earlier) || r.outOfOrder(q.ids);
                lastEarlier = q.earlier;
                if (r.versionOfOurs(q.current, q.currentTitle, q.currentArtist, listedNames))
                    Log.i(TAG, "Best Mix: " + q.current + " is the song version of a queue entry, that entry");
                String ended = r.ended(q.current, shuffled, q.ids);
                if (ended != null) {
                    again = false;
                    end(ended);
                    return;
                }
                int left = q.ids.size();
                if (r.fresh) {
                    int[] d = r.descents(q.ids);
                    Log.i(TAG, "Best Mix: the queue it wrote: " + q.ids.size() + " songs after the playing one, " + d[1] + " of " + d[0] + " pairs out of the order written");
                }
                int keptBefore = r.kept.size();
                List<Integer> foreign = r.foreignTail(q.ids, r.fresh);
                if (r.kept.size() > keptBefore) Log.i(TAG, "Best Mix: " + (r.kept.size() - keptBefore) + " songs the listener added kept");
                r.fresh = false;
                if (!foreign.isEmpty()) {
                    java.util.concurrent.CountDownLatch out = new java.util.concurrent.CountDownLatch(1);
                    int[] gone = new int[1];
                    main.post(() -> Automix.removeAfterCurrent(foreign, q.ids, k -> {
                        gone[0] = k;
                        out.countDown();
                    }));
                    out.await(10, java.util.concurrent.TimeUnit.SECONDS);
                    left -= gone[0];
                    Log.i(TAG, "Best Mix: " + gone[0] + " of " + foreign.size() + " songs YouTube Music added after ours taken out");
                    Automix.refreshQueueNow();
                }
                if (!BestMix.Run.due(left)) return;
                if (r.pool.isEmpty()) {
                    again = false;
                    end("every song of the playlist has been queued");
                    return;
                }
                String last = q.current;
                for (int i = 0; i < q.ids.size(); i++) if (!foreign.contains(i)) last = q.ids.get(i);
                List<String> ids = nextBlock(Automix.context(), r, last, new BestMix.Result[1]);
                block.addAll(ids);
                if (mixPlaying() || run != r) {
                    // (a mix armed while it was drawn: the block goes back, drawn again after it)
                    r.pool.addAll(ids);
                    block.clear();
                    return;
                }
                // the draw took 10-30 s: the queue read again before the append (rule 9.4, PC audit 2026-12-16)
                java.util.concurrent.CountDownLatch reread = new java.util.concurrent.CountDownLatch(1);
                Snapshot[] now = new Snapshot[1];
                readNow(j, s -> {
                    now[0] = s;
                    reread.countDown();
                });
                reread.await(10, java.util.concurrent.TimeUnit.SECONDS);
                Snapshot q2 = now[0];
                String before = q2 == null ? "wait" : r.beforeAppend(last, q2.current,
                        BestMix.shuffled(lastEarlier, q2.earlier) || r.outOfOrder(q2.ids), q2.ids);
                if (before != null || mixPlaying() || run != r) {
                    r.pool.addAll(ids);
                    block.clear();
                    if (before != null && !"wait".equals(before) && run == r) {
                        again = false;
                        end(before);
                    } else {
                        Log.i(TAG, "Best Mix: the queue changed while the block was drawn: drawn again next check");
                    }
                    return;
                }
                java.util.concurrent.CountDownLatch added = new java.util.concurrent.CountDownLatch(1);
                int[] n = new int[1];
                sent[0] = true;
                main.post(() -> Automix.appendSongs(ids, k -> {
                    n[0] = k;
                    added.countDown();
                }));
                // each song waits 3 s at most to be listed: the appends are over well before this
                if (!added.await(10, java.util.concurrent.TimeUnit.MINUTES)) Log.w(TAG, "Best Mix: the block's appends didn't end in 10 min");
                Snapshot after = null;
                for (int tries = 0; tries < 2 && after == null; tries++) { // read again once more when it fails (rule 9.4)
                    java.util.concurrent.CountDownLatch read = new java.util.concurrent.CountDownLatch(1);
                    Snapshot[] got = new Snapshot[1];
                    readNow(j, s -> {
                        got[0] = s;
                        read.countDown();
                    });
                    read.await(10, java.util.concurrent.TimeUnit.SECONDS);
                    after = got[0];
                }
                if (after == null) {
                    // not read again: none of it back to the pool, a song that did land would be queued twice (rule 9.1)
                    r.unread(ids);
                    Log.i(TAG, "Best Mix: block appended, " + n[0] + " of " + ids.size() + " sent, the queue not read again: counted as written, pool " + r.pool.size());
                    say(r.said() + ".");
                    return;
                }
                boolean ok = r.landed(ids, after.ids);
                Log.i(TAG, "Best Mix: block appended, " + n[0] + " of " + ids.size() + " added, " + (ok ? r.written.size() : 0) + " written so far, pool " + r.pool.size());
                if (!ok && r.misses >= BestMix.MISSES) {
                    again = false;
                    end("the next block could not be added");
                    return;
                }
                if (ok) say(r.said() + ".");
                Automix.refreshQueueNow();
            } catch (Throwable t) {
                Log.w(TAG, "Best Mix: the next block failed: " + t.getClass().getSimpleName());
                // drawn but never sent: back to the pool (sent: some may have landed, so not, rule 9.1)
                if (!sent[0] && !block.isEmpty()) for (String id : block) if (!r.pool.contains(id)) r.pool.add(id);
            } finally {
                boolean more = again;
                main.post(() -> {
                    busy = false;
                    if (more && run == r && gen == generation) main.postDelayed(() -> check(gen), CHECK_MS);
                });
            }
        });
    }

    /** Restore order (rule 9.6): the songs not played yet back in the playlist's order after the playing one; it ends Best Mix. */
    public static void restore(Consumer<String> done) {
        BestMix.Run r = run;
        Jam j = jam();
        if (r == null) {
            done.accept("Not restored: Best Mix is not running.");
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
        Consumer<String> finish = line -> main.post(() -> {
            busy = false;
            note = line;
            done.accept(line);
        });
        readNow(j, q -> {
            if (q == null) {
                finish.accept("Not restored: YouTube Music's queue isn't ready.");
                return;
            }
            List<String> ids = r.restore(q.current, q.ids);
            // (Best Mix held, not ended, until the order is written back: a failed write keeps it, audit B3-03)
            main.post(() -> generation++);
            List<String> queue = new ArrayList<>();
            queue.add(q.current);
            queue.addAll(ids);
            main.post(() -> Automix.freshQueue(queue, true, why -> {
                if (why != null) {
                    if (run == r) resume(r);
                    finish.accept("Not restored: " + why + ".");
                    return;
                }
                if (run == r) end("Restore order");
                Automix.refreshQueueNow();
                if (!ids.isEmpty()) Automix.askNext(ids.get(0));
                finish.accept("Best Mix: the playlist's order is back (" + ids.size() + " songs after this one).");
            }));
        });
    }

    /** The playlist the playing song was started from, or null (analyse-queue.md rule 1). */
    static String playlist() {
        return playlistId;
    }

    /**
     * analyse-queue.md rule 1: the queue now, the playing song first and then the songs after it, with
     * the queue's title and artist of each; null, null when it can't be read. [then] runs off YT's queue thread.
     */
    static void queueSongs(java.util.function.BiConsumer<List<String>, Map<String, String[]>> then) {
        Jam j = jam();
        if (j == null) {
            new Thread(() -> then.accept(null, null), "AyhamAnalyseQueue").start();
            return;
        }
        readNow(j, q -> {
            if (q == null) {
                then.accept(null, null);
                return;
            }
            List<String> ids = new ArrayList<>();
            Map<String, String[]> names = new HashMap<>();
            ids.add(q.current);
            names.put(q.current, new String[]{q.currentTitle, q.currentArtist});
            for (int i = 0; i < q.ids.size(); i++) {
                ids.add(q.ids.get(i));
                names.put(q.ids.get(i), new String[]{q.titles.get(i), q.artists.get(i)});
            }
            then.accept(ids, names);
        });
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
            Analysis a = Analyzer.savedAny(c, id);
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
