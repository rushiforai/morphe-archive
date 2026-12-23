package app.tikkamasalla.stremio.introskip;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import app.tikkamasalla.stremio.diag.PlaybackDiary;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Auto-picks the top ranked stream when an episode or movie is opened.
 * Fail soft: any problem leaves the full stream list on screen.
 */
public final class StreamAutoPick {
    private static final String TAG = "AutoPick";
    private static final long WAIT_MS = 4000L;
    private static final long WAIT_NOCACHE_MS = 8000L;
    // Once every addon has answered the pick does not wait for the timers above, once the list
    // proved stable: complete on two consecutive checks at least STABLE_GAP_MS apart with the same
    // size, and at least FAST_DWELL_MS from first sight (the short window to press Back or any key
    // first stays for lists still changing). POLL_MS: how often a classic screen is re-checked for that.
    private static final long MIN_DWELL_MS = 1200L;
    private static final long POLL_MS = 250L;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Map<Object, String> FIRST_SEEN = Collections.synchronizedMap(
            new WeakHashMap<Object, String>());
    private static final Map<Object, Long> FIRST_AT = Collections.synchronizedMap(
            new WeakHashMap<Object, Long>());
    private static final Map<Object, Boolean> TIMER_4 = Collections.synchronizedMap(
            new WeakHashMap<Object, Boolean>());
    private static final Map<Object, Boolean> TIMER_8 = Collections.synchronizedMap(
            new WeakHashMap<Object, Boolean>());
    // Last stability check per classic stream screen: whether the list was complete, its size, and
    // when. Two consecutive complete checks with the same size prove every addon answered for good.
    // MAIN thread only (observer emissions and timer-1 polls both run there).
    private static final Map<Object, Long> STABLE_AT = Collections.synchronizedMap(
            new WeakHashMap<Object, Long>());
    private static final Map<Object, Integer> STABLE_SIZE = Collections.synchronizedMap(
            new WeakHashMap<Object, Integer>());
    private static final Map<Object, Boolean> STABLE_WAS = Collections.synchronizedMap(
            new WeakHashMap<Object, Boolean>());
    // View object and time of each stream screen's first observation, and the time any player last
    // started: a different view later, or a player started since, means the screen came back from a player.
    private static final Map<Object, java.lang.ref.WeakReference<Object>> FIRST_VIEW =
            Collections.synchronizedMap(new WeakHashMap<Object, java.lang.ref.WeakReference<Object>>());
    private static final Map<Object, Long> FIRST_CALL = Collections.synchronizedMap(
            new WeakHashMap<Object, Long>());
    private static volatile long lastPlayerStartAt;
    // Episode the user long-pressed: its stream list stays on screen even with auto-pick on.
    private static volatile String forceListVideoId = "";
    // Uptime of the last remote key or touch on the window (fed by PortWatch with the event's
    // own time). Classic picks compare it with FIRST_UPTIME; timers keep using wall time.
    private static volatile long lastKeyAtUptime;
    private static final Map<Object, Long> FIRST_UPTIME = Collections.synchronizedMap(
            new WeakHashMap<Object, Long>());

    // ---- Stream ranking off the main thread (classic stream list) ---------------------------
    // The observer and the timers run on the main thread; they only copy the stream fields into plain
    // data (toRanker plus the two cached lookups). The regex-heavy rank runs on ONE background thread;
    // a generation counter keeps only the latest update's result, older queued ones are dropped.
    private static final java.util.concurrent.ExecutorService RANK_EXEC =
            java.util.concurrent.Executors.newSingleThreadExecutor(new java.util.concurrent.ThreadFactory() {
                @Override
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r, "AutoPickRank");
                    t.setDaemon(true);
                    t.setPriority(Thread.NORM_PRIORITY - 1);
                    return t;
                }
            });
    private static final Object RANK_LOCK = new Object();
    private static volatile long rankGen;
    private static java.util.concurrent.Future<?> rankQueued; // guarded by RANK_LOCK

    private StreamAutoPick() {
    }

    /** Pure decision logic (no android classes), unit tested standalone. */
    static final class Gate {
        private Gate() {
        }

        /**
         * True when this stream screen is a replay after a player, not a fresh navigation: its view
         * object changed since the first observation, a player started after that observation, or
         * an external player returned for this same video moments ago (the activity can be recreated
         * on return, which makes a new fragment for the same episode).
         */
        static boolean returnedFromPlayer(boolean viewChanged, long firstCallAt, long lastPlayerStartAt,
                                          boolean recentExternalReturn) {
            if (viewChanged) return true;
            if (firstCallAt > 0L && lastPlayerStartAt >= firstCallAt) return true;
            return recentExternalReturn;
        }

        /** Auto-pick may navigate now: not forced to the list, not left/returned, wait elapsed. */
        static boolean shouldAutoPick(boolean returned, boolean alreadyPicked, boolean forceList,
                                      long elapsedMs, boolean anyCached) {
            if (returned || alreadyPicked || forceList) return false;
            if (elapsedMs < WAIT_MS) return false;
            return anyCached || elapsedMs >= WAIT_NOCACHE_MS;
        }

        /**
         * As above; a complete list (every addon answered) may be picked after the short dwell.
         * While incomplete (an addon is still loading), wait for completion or WAIT_NOCACHE_MS (8 s)
         * even if a cached row has already arrived.
         */
        static boolean shouldAutoPick(boolean returned, boolean alreadyPicked, boolean forceList,
                                      long elapsedMs, boolean anyCached, boolean listComplete) {
            if (returned || alreadyPicked || forceList) return false;
            if (listComplete && elapsedMs >= MIN_DWELL_MS) return true;
            return elapsedMs >= WAIT_NOCACHE_MS;
        }

        /** As above; a key pressed on the list since it opened blocks the pick at any elapsed time. */
        static boolean shouldAutoPick(boolean returned, boolean alreadyPicked, boolean forceList,
                                      long elapsedMs, boolean anyCached, boolean listComplete,
                                      boolean userKeyed) {
            return !userKeyed && shouldAutoPick(returned, alreadyPicked, forceList, elapsedMs, anyCached, listComplete);
        }

        /**
         * Complete list on the Compose path (the page reports loading == 0, so no stability pair is
         * needed): may be picked once FAST_DWELL_MS passed from the page's arming. The cancel window
         * is that floor, not MIN_DWELL_MS. Anything not complete follows the timed rules above.
         * The fast branch fires only with a usable row (production passes the background-usable
         * count as anyCached); the fallthrough below still picks after 8 s when nothing is usable.
         */
        static boolean shouldAutoPickCompleteFast(boolean returned, boolean alreadyPicked, boolean forceList,
                                                  long elapsedMs, boolean anyCached, boolean listComplete) {
            if (returned || alreadyPicked || forceList) return false;
            if (listComplete && elapsedMs >= FAST_DWELL_MS && anyCached) return true;
            return shouldAutoPick(returned, alreadyPicked, forceList, elapsedMs, anyCached, listComplete);
        }

        /**
         * Strict complete flag for the fast pick: a complete list stays complete for the
         * wait gate below only with a usable row, or when the slow rule would fire anyway
         * (the gate then fires on its slow branch, unchanged). Production narrows the flag
         * with this before the untouched 6-arg rule; the slow 8 s rule is unchanged.
         */
        static boolean completeForPick(boolean listComplete, boolean anyUsable, long elapsedMs, boolean anyCached) {
            if (!listComplete) return false;
            if (anyUsable) return true;
            return shouldAutoPick(false, false, false, elapsedMs, anyCached);
        }

        /** Fast floor (from first sight) for a proven-stable complete list. */
        static final long FAST_DWELL_MS = 300L;
        /** Minimum gap between the two consecutive complete checks that prove stability. */
        static final long STABLE_GAP_MS = 150L;

        /**
         * Fast path: the list is complete now and already was at the previous check at least
         * STABLE_GAP_MS ago with the same size: every addon answered and nothing changed since,
         * so pick at once once FAST_DWELL_MS elapsed from first sight (instead of the dwell above).
         */
        static boolean shouldPickStableComplete(boolean completeNow, boolean completePrev,
                                                int sizeNow, int sizePrev,
                                                long gapMs, long elapsedMs) {
            if (!completeNow || !completePrev) return false;
            if (sizeNow != sizePrev) return false;
            if (gapMs < STABLE_GAP_MS) return false;
            return elapsedMs >= FAST_DWELL_MS;
        }
    }

    /** Called when any player starts a stream (ExternalProgress.maybeBinge): its stream screen is now behind it. */
    public static void notePlayerStart() {
        lastPlayerStartAt = System.currentTimeMillis();
    }

    /** True once this stream screen was left for a player and came back (or a player returned for it). */
    private static boolean returnedFromPlayer(Object fragment, String videoId) {
        try {
            java.lang.ref.WeakReference<Object> ref = FIRST_VIEW.get(fragment);
            Object view = call(fragment, "getView");
            boolean viewChanged = ref != null && view != null && ref.get() != view;
            Long firstCall = FIRST_CALL.get(fragment);
            return Gate.returnedFromPlayer(viewChanged, firstCall == null ? 0L : firstCall,
                    lastPlayerStartAt,
                    app.tikkamasalla.stremio.progress.ExternalProgress.returnedRecently(videoId));
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Remembers the fragment's first view and call time (once), before any early return. */
    private static void observe(Object fragment) {
        try {
            if (FIRST_CALL.containsKey(fragment)) return;
            FIRST_CALL.put(fragment, System.currentTimeMillis());
            Object view = call(fragment, "getView");
            if (view != null) FIRST_VIEW.put(fragment, new java.lang.ref.WeakReference<Object>(view));
        } catch (Throwable ignored) {
            // No view tracking; the other signals still apply.
        }
    }

    /**
     * PortWatch: any key-down or touch-down on the window, with the event's uptime.
     * The 0 reduces interactionCancels to its key filter (volume, power and home do not count).
     */
    static void noteWindowKey(int keyCode, long eventTime) {
        if (PortGate.interactionCancels(keyCode, eventTime, 0L)) lastKeyAtUptime = eventTime;
    }

    /** True when the viewer pressed a key after this stream screen first showed its list. */
    private static boolean userKeyed(Object fragment) {
        Long firstAt = FIRST_UPTIME.get(fragment);
        return firstAt != null && lastKeyAtUptime > firstAt;
    }

    /** Classic screens have no other window hook: watch the fragment activity's keys from here. */
    private static void watchKeys(Object fragment) {
        try {
            Object activity = call(fragment, "getActivity");
            if (!(activity instanceof android.app.Activity)) return;
            final android.app.Activity watched = (android.app.Activity) activity;
            MAIN.post(new Runnable() {
                @Override
                public void run() {
                    PortWatch.install(watched);
                }
            });
        } catch (Throwable ignored) {
            // No watcher; picks behave as before.
        }
    }

    /**
     * Hook at the start of StreamsListFragment list observer. Takes the observer
     * lambda (p0) so no new registers are needed; fragment and state come from
     * its this$0 and L$0 fields.
     */
    public static void onStreams(Object lambda) {
        long t0 = System.nanoTime();
        long[] snap = new long[2]; // snapshot ns, rows
        try {
            onStreamsBody(lambda, snap);
        } finally {
            Object fragment = lambda == null ? null : field(lambda, "this$0");
            noteMain(fragment, "observer", System.nanoTime() - t0 - snap[0], 0);
            noteMain(fragment, "snap", snap[0], (int) snap[1]);
            flushMeter(fragment, false);
        }
    }

    private static void onStreamsBody(Object lambda, long[] snap) {
        try {
            if (lambda == null) return;
            rememberAddons(field(lambda, "L$0"));
            if (!IntroSkipPrefs.isAutoPickEnabled(appContext())) return;
            if (IntroSkipPrefs.isShowListEnabled(appContext())) return;
            Object fragment = field(lambda, "this$0");
            Object state = field(lambda, "L$0");
            if (fragment == null || state == null) return;
            String videoId = str(call(state, "getVideoId"));
            if (videoId.length() == 0) return;
            String seen = FIRST_SEEN.get(fragment);
            if (seen != null && !seen.equals(videoId) && !seen.equals(videoId + "#picked")) {
                // The same screen now shows another episode: the old episode's first call / view must not
                // make it look like a return from a player. (seen == null is left alone: a forced list
                // never sets it, and resetting there would auto-pick on Back.)
                FIRST_SEEN.remove(fragment);
                FIRST_CALL.remove(fragment);
                FIRST_VIEW.remove(fragment);
            }
            observe(fragment);
            watchKeys(fragment);
            if (videoId.equals(forceListVideoId)) {
                FIRST_SEEN.put(fragment, videoId + "#picked");
                sp193Reset();
                return;
            }
            if (!(videoId + "#picked").equals(FIRST_SEEN.get(fragment)) && !returnedFromPlayer(fragment, videoId)) {
                // Next episode prepared while the last one played: start it now, before any addon answers.
                String link = NextPrep.takeLink(appContext(), videoId);
                if (link.length() > 0 && navigateLink(fragment, link)) {
                    FIRST_SEEN.put(fragment, videoId + "#picked");
                    markAutoPlaying(fragment); // the stock binge auto-play must not open a second player
                    Log.i(TAG, "pick(prepared) " + videoId);
                    return;
                }
                TwinLookup.start(videoId, ""); // ALT-1: the episode's other catalogue identity, while the addons answer
                prewarmScreen(fragment, videoId); // SP-150: the neighbour lists are asked while the addons still answer
                try { // SP-196: the first opening song of an anime, from the list on (once the title is known)
                    IntroSkipBridge.sp196ScreenSong(appContext(), videoId, metaNameOf(state));
                } catch (Throwable ignored) {
                    // the player asks later, as before
                }
            }
            List<Object> streams = list(call(state, "getStreams"));
            if (streams == null || streams.isEmpty()) {
                Long first0 = FIRST_AT.get(fragment);
                if (first0 != null) {
                    long now0 = System.currentTimeMillis();
                    noteStableCheck(fragment, false, streams == null ? 0 : streams.size(), now0, now0 - first0);
                }
                return;
            }
            seen = FIRST_SEEN.get(fragment);
            if ((videoId + "#picked").equals(seen)) return;
            if (returnedFromPlayer(fragment, videoId)) {
                // Back from a player (however it was entered): never auto-pick this screen again.
                FIRST_SEEN.put(fragment, videoId + "#picked");
                sp193Reset();
                Log.i(TAG, "skip " + videoId + " (returned from player)");
                PlaybackDiary.ev(appContext(), "pick.skip", "vid", videoId, "why", "returned from player");
                return;
            }
            long now = System.currentTimeMillis();
            Long firstAt = FIRST_AT.get(fragment);
            if (seen == null || !seen.equals(videoId)) {
                FIRST_SEEN.put(fragment, videoId);
                FIRST_AT.put(fragment, now);
                FIRST_UPTIME.put(fragment, android.os.SystemClock.uptimeMillis());
                METERS.put(fragment, new MainTimeMeter());
                TIMER_4.put(fragment, false);
                TIMER_8.put(fragment, false);
                resetStable(fragment);
                // First sight counts as the first check of the stability pair: a list already complete now
                // and unchanged at the FAST_DWELL_MS timer is proven stable there, no extra poll needed.
                noteStableCheck(fragment, listComplete(state), streams.size(), now, 0L);
                prefetchAliases(metaNameOf(state));
                schedule(fragment, videoId, WAIT_MS, 4);
                schedule(fragment, videoId, WAIT_NOCACHE_MS, 8);
                schedule(fragment, videoId, Gate.FAST_DWELL_MS, 1);
                return;
            }
            if (firstAt == null) firstAt = now;
            long elapsed = now - firstAt;
            boolean keyed = userKeyed(fragment);
            if (keyed) {
                FIRST_SEEN.put(fragment, videoId + "#picked");
                Log.i(TAG, "cancel " + videoId + " (key pressed)");
                return;
            }
            boolean complete = listComplete(state);
            boolean stable = noteStableCheck(fragment, complete, streams.size(), now, elapsed);
            // Main thread: only take the list's references (no per-row work). The row copy and the rank
            // run on the background thread (submitRank), which posts the pick decision back here.
            long s0 = System.nanoTime();
            List<Object> rows = new ArrayList<Object>(streams);
            String metaName = metaNameOf(state);
            snap[0] = System.nanoTime() - s0;
            snap[1] = rows.size();
            submitRank(fragment, videoId, videoId, state, rows, metaName, isMovie(state), elapsed, complete,
                    stable, 0);
        } catch (Throwable ignored) {
            // Full list stays on screen.
        }
    }

    /**
     * Hook at the start of the episode list's selection callback (holder is the leanback
     * Presenter.ViewHolder, item the VideoModel). Makes the selected tile long-pressable: a long
     * press opens that episode's stream list instead of auto-picking. Each new selection clears
     * the previous long-press. Fail soft.
     */
    public static void onEpisodeSelected(Object holder, Object item) {
        try {
            forceListVideoId = "";
            sp193Reset();
            // A new selection is a genuine navigation: the just-returned episode may auto-pick again.
            app.tikkamasalla.stremio.progress.ExternalProgress.clearReturnGuard();
            if (holder == null || item == null) return;
            Object tile = field(holder, "view");
            if (!(tile instanceof android.view.View)) return;
            Object video = call(item, "getVideo");
            final String videoId = video == null ? "" : str(call(video, "getId"));
            if (videoId.length() == 0) return;
            if (IntroSkipPrefs.isAutoPickEnabled(appContext()) && !IntroSkipPrefs.isShowListEnabled(appContext()))
                TwinLookup.focus(videoId); // ALT-2: its other listing is asked while the viewer still looks at the show's page
            ((android.view.View) tile).setOnLongClickListener(new android.view.View.OnLongClickListener() {
                @Override
                public boolean onLongClick(android.view.View view) {
                    try {
                        forceListVideoId = videoId;
                        sp193Reset();
                        Log.i(TAG, "long-press: stream list for " + videoId);
                        return view.performClick();
                    } catch (Throwable ignored) {
                        return false;
                    }
                }
            });
        } catch (Throwable ignored) {
            // Long-press stays off; a normal press still works.
        }
    }

    /** ALT-2: reads the add-ons saved by the last app run when none is known yet (off the main thread). */
    static void restoreSavedAddons() {
        android.content.Context app = appContext();
        if (app != null) NextPrep.restoreAddons(app.getFilesDir());
    }

    private static void schedule(final Object fragment, final String videoId,
                                 long delayMs, final int timer) {
        try {
            if (timer != 1) {
                Map<Object, Boolean> map = timer == 4 ? TIMER_4 : TIMER_8;
                if (Boolean.TRUE.equals(map.get(fragment))) return;
                map.put(fragment, true);
            }
            MAIN.postDelayed(new Runnable() {
                @Override
                public void run() {
                    long t0 = System.nanoTime();
                    long[] snap = new long[2];
                    try {
                        if (!isActive(fragment)) return;
                        if (!IntroSkipPrefs.isAutoPickEnabled(appContext())) return;
                        if (IntroSkipPrefs.isShowListEnabled(appContext())) return;
                        if (videoId.equals(forceListVideoId)) { sp193Reset(); return; }
                        String seen = FIRST_SEEN.get(fragment);
                        if (seen == null || !seen.equals(videoId)) return;
                        if (userKeyed(fragment)) {
                            FIRST_SEEN.put(fragment, videoId + "#picked");
                            sp193Reset();
                            Log.i(TAG, "cancel(timer" + timer + ") " + videoId + " (key pressed)");
                            return;
                        }
                        if (returnedFromPlayer(fragment, videoId)) {
                            FIRST_SEEN.put(fragment, videoId + "#picked");
                            sp193Reset();
                            Log.i(TAG, "skip(timer" + timer + ") " + videoId + " (returned from player)");
                            return;
                        }
                        Object state = currentState(fragment);
                        List<Object> streams = state == null ? null : list(call(state, "getStreams"));
                        long nowMs = System.currentTimeMillis();
                        if (streams == null || streams.isEmpty()) return;
                        boolean stable = false;
                        if (timer == 1) {
                            Long firstT = FIRST_AT.get(fragment);
                            long elapsedT = firstT == null ? 0L : nowMs - firstT;
                            boolean completeT = streams != null && !streams.isEmpty() && listComplete(state);
                            stable = noteStableCheck(fragment, completeT,
                                    streams == null ? 0 : streams.size(), nowMs, elapsedT);
                            if (!completeT || (!stable && elapsedT < MIN_DWELL_MS)) {
                                // Poll until every addon has answered and the list proved stable,
                                // within the long wait; the dwell stays the backstop.
                                if (firstT != null && elapsedT < WAIT_NOCACHE_MS) {
                                    MAIN.postDelayed(this, POLL_MS);
                                }
                                return;
                            }
                        }
                        String vid = currentVideoId(fragment);
                        // Main thread: only take the list's references (no per-row work); the row copy and
                        // the rank run on the background thread (submitRank) with the timer's old meaning
                        // kept at delivery.
                        long s0 = System.nanoTime();
                        List<Object> rows = new ArrayList<Object>(streams);
                        String metaName = metaNameOf(state);
                        snap[0] = System.nanoTime() - s0;
                        snap[1] = rows.size();
                        Long first = FIRST_AT.get(fragment);
                        long elapsed = first == null ? 0L : System.currentTimeMillis() - first;
                        submitRank(fragment, videoId, vid, state, rows, metaName, isMovieId(vid),
                                elapsed, listComplete(state), stable, timer);
                    } catch (Throwable ignored) {
                        // Full list stays on screen.
                    } finally {
                        noteMain(fragment, "timer", System.nanoTime() - t0 - snap[0], 0);
                        noteMain(fragment, "snap", snap[0], (int) snap[1]);
                        flushMeter(fragment, timer == 8);
                    }
                }
            }, delayMs);
        } catch (Throwable ignored) {
            // No timer; later observer calls still pick.
        }
    }

    /**
     * Ranks the copied candidates on the single background thread, then posts the existing
     * shouldAutoPick + navigate decision back to the main thread. Only the latest update's result
     * navigates: an older queued rank is dropped here, a stale running one at delivery.
     * timer 0 is the observer path; 4/8/1 are the wait timers with their old meanings.
     */
    private static void submitRank(final Object fragment, final String videoId, final String reqVideoId,
                                   final Object state, final List<Object> streams, final String metaName,
                                   final boolean movie, final long elapsedMs, final boolean complete,
                                   final boolean stableComplete, final int timer) {
        // Catalogue year for this open (main thread, once per submit, not per row): the rank
        // thread below reads it through rankSnapshot. A newer submit overwrites it; a stale
        // running rank keeps the newest value, but its result is dropped by the generation
        // check at delivery, so the wrong-year context never navigates.
        sWant = new Want(metaYearOf(state, reqVideoId), null);
        sWantKey = normKey(metaName);
        final int submitYear = sWant.year;
        final long gen;
        synchronized (RANK_LOCK) {
            gen = ++rankGen;
            if (rankQueued != null && !rankQueued.isDone()) rankQueued.cancel(false);
            rankQueued = RANK_EXEC.submit(new Runnable() {
                @Override
                public void run() {
                    List<StreamRanker.Ranked> ranked = Collections.<StreamRanker.Ranked>emptyList();
                    Object picked = null;
                    List<StreamRanker.Ranked> tieRead = null;
                    try {
                        // Everything per row happens here: the row copy (reflection), the title match, the rank.
                        List<StreamRanker.Stream> candidates =
                                toRanker(streams, metaName, cachedAddonNames(fragment, state, videoId));
                        if (!candidates.isEmpty()) {
                            int[] req = StreamRanker.requestOf(reqVideoId);
                            int abs = req[0] < 2 ? 0 : StreamRanker.absoluteEpisode(req[0], req[1],
                                    cachedSeasonCounts(fragment, state, videoId));
                            ranked = rankSnapshot(candidates, movie, req[0], req[1], abs);
                            ranked = gateTitles(ranked, metaName, submitYear, movie, req[0], req[1], abs);
                            if (!ranked.isEmpty()) {
                                // Wrong-cut veto: the winner's probed container duration must match
                                // the per-episode cut length (a 67-min cut for a 45-min numbering is
                                // never auto-picked). Contradicting top rows fall through to the
                                // next usable one; a unanimous reject leaves the list on screen.
                                // Bounded head probes on this thread, never on the main thread
                                // (the MenuLag source scan pins that); P2P rows cannot be probed
                                // and are kept. Skipped when the delivery gate is already closed
                                // (early/incomplete update: a later submit re-vets with more time).
                                boolean anyCachedPre = false;
                                boolean anyUsablePre = false;
                                boolean onlyCachedPre = IntroSkipPrefs.isOnlyCachedList(appContext());
                                for (StreamRanker.Ranked r : ranked) {
                                    if (r.meta.cached) anyCachedPre = true;
                                    if (StreamRanker.backgroundUsable(r.meta, onlyCachedPre)) anyUsablePre = true;
                                    if (anyCachedPre && anyUsablePre) break;
                                }
                                boolean narrowed = Gate.completeForPick(complete, anyUsablePre, elapsedMs, anyCachedPre);
                                boolean open = Gate.shouldAutoPick(false, false, false, elapsedMs, anyCachedPre,
                                        narrowed) || (stableComplete && anyUsablePre);
                                if (open) {
                                    if (!movie) ranked = TwinLookup.merge(reqVideoId, "", candidates, ranked, metaName,
                                            TwinLookup.PICK_WAIT_MS, 1, rows -> gateTitles(rankSnapshot(rows, false, req[0], req[1], abs),
                                                    metaName, submitYear, false, req[0], req[1], abs), // ALT-1
                                            // ALT-2: a key, a stream picked by hand or a left screen ends the hold
                                            () -> userKeyed(fragment) || !videoId.equals(FIRST_SEEN.get(fragment)) || !isActive(fragment));
                                    int keep = NextPrep.runtimeGate(reqVideoId,
                                            NextPrepCore.metaIdOf(reqVideoId), ranked, 0, onlyCachedPre);
                                    if (keep < 0) {
                                        Log.i(TAG, "skip " + reqVideoId + " (runtime veto)");
                                        ranked = Collections.<StreamRanker.Ranked>emptyList();
                                    } else if (keep > 0) {
                                        ranked = rotated(ranked, keep);
                                    }
                                }
                            }
                            if (!ranked.isEmpty()) {
                                // Chapter tie-break among equal files, from the cache (a preferences read: here, not on
                                // the main thread). An unknown file means one bounded read before the pick (below).
                                List<StreamRanker.Ranked> tie = chapterTie(reqVideoId, ranked, abs);
                                if (tie.size() > 1) {
                                    int c = ChapterPick.cachedChoice(tie, new ChapterPick.PrefsStore(appContext()));
                                    if (c < 0) tieRead = tie;
                                    else if (c > 0) {
                                        List<StreamRanker.Ranked> promoted =
                                                ChapterPick.promote(ranked, tie.get(c));
                                        int keep2 = NextPrep.runtimeGate(reqVideoId,
                                                NextPrepCore.metaIdOf(reqVideoId), promoted, 0,
                                                IntroSkipPrefs.isOnlyCachedList(appContext()));
                                        if (keep2 < 0) {
                                            Log.i(TAG, "skip " + reqVideoId + " (runtime veto)");
                                            ranked = Collections.<StreamRanker.Ranked>emptyList();
                                        } else if (keep2 > 0) {
                                            ranked = rotated(promoted, keep2);
                                        } else {
                                            ranked = promoted;
                                        }
                                    }
                                }
                                if (!ranked.isEmpty()) picked = streamFor(streams, ranked.get(0).stream);
                            }
                        }
                    } catch (Throwable ignored) {
                        ranked = Collections.<StreamRanker.Ranked>emptyList();
                        picked = null;
                        tieRead = null;
                    }
                    final List<StreamRanker.Ranked> toRead = tieRead;
                    final List<StreamRanker.Ranked> result = ranked;
                    final Object best = picked;
                    MAIN.post(new Runnable() {
                        @Override
                        public void run() {
                            deliverRank(gen, fragment, videoId, best, result, streams, toRead, elapsedMs,
                                    complete, stableComplete, timer);
                        }
                    });
                }
            });
        }
    }

    /** The background step: pure ranking of already-copied data (also used by the self-test). */
    static List<StreamRanker.Ranked> rankSnapshot(List<StreamRanker.Stream> candidates, boolean movie,
                                                 int reqSeason, int reqEpisode, int absEpisode) {
        if (candidates == null || candidates.isEmpty()) return Collections.<StreamRanker.Ranked>emptyList();
        Want want = sWant;
        int year = want == null ? 0 : want.year;
        String lang = want == null ? null : want.lang;
        return sp193Demote(StreamRanker.rank(candidates, movie, reqSeason, reqEpisode, absEpisode, DecodeLimit.DEFAULT,
                year, lang, profileAudioLang(), want == null ? null : sWantKey)); // SP-193: a failed start ranks behind the others
    }

    /**
     * The viewer's profile audio language for ranking (English when unreadable): the PK-06/PK-15
     * preferred language. A volatile read only, safe off the main thread and in plain Java tests.
     */
    static String profileAudioLang() {
        try {
            String p = app.tikkamasalla.stremio.progress.ExternalProgress.profileAudioLang();
            if (p != null && p.trim().length() > 0) return p;
        } catch (Throwable ignored) {
            // Default below.
        }
        return "eng";
    }

    /** Catalogue year keyed by the request's own meta name: an explicit name suffix wins, else the stored open (same show only). */
    static int wantedYearFor(String metaName) {
        int suffix = StreamRanker.metaYearOfName(metaName == null ? "" : metaName);
        if (suffix > 0) return suffix;
        Want w = sWant;
        if (w != null && w.year > 0 && normKey(metaName).equals(sWantKey)) return w.year;
        return 0;
    }

    /**
     * Post-rank show gate (PK-13/14): drops title-ineligible rows only after the ranker's
     * episode/source/year checks, rebuilding the Seen so the pick log still explains.
     * altTitles is the PK-07 exception list (empty today).
     */
    static List<StreamRanker.Ranked> gateTitles(List<StreamRanker.Ranked> ranked, String metaName, int wantedYear,
                                               boolean movie, int reqSeason, int reqEpisode, int absEpisode) {
        if (ranked == null || ranked.isEmpty() || ranked instanceof StreamRanker.NoneRanked
                || metaName == null || metaName.length() == 0) return ranked;
        List<String> aliases = aliasesFor(metaName);
        StreamRanker.TitleMatcher gate = new StreamRanker.TitleMatcher(aliases,
                StreamRanker.gatedMains(metaName), nativeAliasesFor(metaName), metaName, wantedYear,
                aliases);
        StreamRanker.Seen seen = ranked.get(0).seen;
        List<StreamRanker.Ranked> keep = new ArrayList<StreamRanker.Ranked>(ranked.size());
        List<StreamRanker.Dropped> extra = new ArrayList<StreamRanker.Dropped>();
        for (StreamRanker.Ranked r : ranked) {
            if (r != null && gate.strictEligible(r.stream)) keep.add(r);
            else if (r != null) extra.add(new StreamRanker.Dropped(r.stream, "title"));
        }
        if (extra.isEmpty()) return ranked;
        List<StreamRanker.Dropped> all = new ArrayList<StreamRanker.Dropped>();
        if (seen != null) all.addAll(seen.dropped);
        all.addAll(extra);
        int total = seen == null ? ranked.size() : seen.total;
        StreamRanker.Seen merged = new StreamRanker.Seen(total, all, movie, reqSeason, reqEpisode, absEpisode);
        if (keep.isEmpty()) return new StreamRanker.NoneRanked(merged);
        List<StreamRanker.Ranked> out = new ArrayList<StreamRanker.Ranked>(keep.size());
        for (StreamRanker.Ranked r : keep) out.add(new StreamRanker.Ranked(r.stream, r.score, r.reason, r.meta, merged));
        return out;
    }

    /** Catalogue identity for one rank: production year and original audio language (null = unknown). */
    static final class Want {
        final int year;
        final String lang;

        Want(int year, String lang) {
            this.year = year;
            this.lang = lang;
        }
    }

    /**
     * The open's catalogue identity, read on the main thread before the rank is submitted
     * (the rank thread must not touch app objects). The original language has no catalogue
     * source yet and stays null; the year comes from the catalogue and wins over row noise.
     */
    static volatile Want sWant = new Want(0, null);
    /** Meta key {@link #sWant} belongs to (the year is keyed per request, never a bare global). */
    static volatile String sWantKey = "";

    /**
     * Production year the catalogue gives for a video id: for a series the series premiere
     * (meta-level year, name suffix, earliest video year), falling back to the requested
     * episode's release date; for a movie the requested video's date. 0 when the catalogue
     * names none (the rank then behaves exactly as before). Defensive: any missing getter
     * or odd shape gives 0, never throws.
     */
    static int metaYearOf(Object state, String videoId) {
        try {
            Object meta = state == null ? null : call(state, "getMeta");
            return metaYearOfMeta(meta, videoId);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /** As above from the meta object itself (the Compose path carries the pieces separately). */
    static int metaYearOfMeta(Object meta, String videoId) {
        try {
            if (meta == null) return 0;
            int[] req = StreamRanker.requestOf(videoId);
            boolean series = req[0] > 0 || req[1] > 0;
            List<Object> videos = list(call(meta, "getVideos"));
            if (series) {
                // Series premiere first: the requested episode's air year is later for S02+.
                int my = StreamRanker.yearOfReleased(str(call(meta, "getYear")));
                if (my <= 0) my = StreamRanker.yearOfReleased(str(call(meta, "getReleaseInfo")));
                if (my <= 0) my = StreamRanker.yearOfReleased(str(call(meta, "getReleased")));
                if (my > 0) return my;
                int suffix = StreamRanker.metaYearOfName(str(call(meta, "getName")));
                if (suffix > 0) return suffix;
                int earliest = seriesYearOf(videos);
                if (earliest > 0) return earliest;
            }
            int y = videoYearOf(videos, req[0], req[1]);
            if (y > 0) return y;
            if (series) return 0;
            // Meta-level year (movies carry it on the meta itself).
            int my = StreamRanker.yearOfReleased(str(call(meta, "getYear")));
            if (my <= 0) my = StreamRanker.yearOfReleased(str(call(meta, "getReleaseInfo")));
            if (my <= 0) my = StreamRanker.yearOfReleased(str(call(meta, "getReleased")));
            if (my > 0) return my;
            return StreamRanker.metaYearOfName(str(call(meta, "getName")));
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /** As above from a snapshot's pieces (Compose path): the series premiere, never the episode air year. */
    static int snapYearOf(String metaName, Object videos, String videoId) {
        try {
            int[] req = StreamRanker.requestOf(videoId);
            List<Object> list = list(videos);
            if (req[0] > 0 || req[1] > 0) {
                int suffix = StreamRanker.metaYearOfName(metaName == null ? "" : metaName);
                if (suffix > 0) return suffix;
                int earliest = seriesYearOf(list);
                if (earliest > 0) return earliest;
            }
            int y = videoYearOf(list, req[0], req[1]);
            if (y > 0) return y;
            return StreamRanker.metaYearOfName(metaName == null ? "" : metaName);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /** Earliest catalogue video year across all episodes (the series premiere); 0 when none. */
    static int seriesYearOf(List<Object> videos) {
        try {
            if (videos == null) return 0;
            int best = 0;
            for (Object video : videos) {
                if (video == null) continue;
                try {
                    int y = StreamRanker.yearOfReleased(str(call(video, "getReleased")));
                    if (y <= 0) y = StreamRanker.yearOfReleased(str(call(video, "getReleaseDate")));
                    if (y <= 0) y = StreamRanker.yearOfReleased(str(call(video, "getFirstAired")));
                    if (y > 0 && (best == 0 || y < best)) best = y;
                } catch (Throwable ignored) {
                    // Next video.
                }
            }
            return best;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /** Release year of the requested episode's video (0 when the catalogue names none). */
    static int videoYearOf(List<Object> videos, int reqSeason, int reqEpisode) {
        try {
            if (videos == null) return 0;
            for (Object video : videos) {
                if (video == null) continue;
                try {
                    Object info = call(video, "getSeriesInfo");
                    Object season = info == null ? null : call(info, "getSeason");
                    Object episode = info == null ? null : call(info, "getEpisode");
                    int s = season instanceof Number ? ((Number) season).intValue() : -1;
                    int e = episode instanceof Number ? ((Number) episode).intValue() : -1;
                    boolean seasonOk = reqSeason <= 0 || s == reqSeason;
                    if (seasonOk && e == reqEpisode && e > 0) {
                        int y = StreamRanker.yearOfReleased(str(call(video, "getReleased")));
                        if (y <= 0) y = StreamRanker.yearOfReleased(str(call(video, "getReleaseDate")));
                        if (y <= 0) y = StreamRanker.yearOfReleased(str(call(video, "getFirstAired")));
                        if (y > 0) return y;
                    }
                } catch (Throwable ignored) {
                    // Next video.
                }
            }
            return 0;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /**
     * Survivor first and vetoed rows dropped (a copy; the Ranked objects are shared, so reasons
     * still describe each row's own attributes). keep at most 0 returns the list unchanged.
     * Dropping matters: vetoed rows must not re-enter through the chapter tie-break.
     */
    static List<StreamRanker.Ranked> rotated(List<StreamRanker.Ranked> ranked, int keep) {
        try {
            if (ranked == null || keep <= 0 || keep >= ranked.size()) return ranked;
            return new ArrayList<StreamRanker.Ranked>(ranked.subList(keep, ranked.size()));
        } catch (Throwable ignored) {
            return ranked;
        }
    }

    /**
     * Pure delivery gate: the result navigates only when its generation is still the latest, the
     * fragment is still active, the prefs still allow auto-pick, and the viewer has not acted since
     * (forced list, returned from player, episode changed, or this screen already picked).
     */
    static boolean shouldDeliver(long gen, long latest, boolean active, boolean autoPick, boolean showList,
                                 String seen, String videoId, boolean forcedList, boolean returned,
                                 String currentVideo) {
        if (gen != latest) return false;
        if (!active) return false;
        if (!autoPick || showList) return false;
        if (seen == null || !seen.equals(videoId)) return false;
        if (forcedList || returned) return false;
        return videoId.equals(currentVideo);
    }

    /** Main thread: the existing pick decision, only when this result is still the latest. Fail soft. */
    private static void deliverRank(long gen, Object fragment, String videoId, Object best,
                                    List<StreamRanker.Ranked> ranked, List<Object> streams,
                                    List<StreamRanker.Ranked> tieRead, long elapsedMs, boolean complete,
                                    boolean stableComplete, int timer) {
        long t0 = System.nanoTime();
        try {
            if (videoId.equals(forceListVideoId) || returnedFromPlayer(fragment, videoId)
                    || IntroSkipPrefs.isShowListEnabled(appContext())) sp193Reset();
            if (!shouldDeliver(gen, rankGen, isActive(fragment),
                    IntroSkipPrefs.isAutoPickEnabled(appContext()), IntroSkipPrefs.isShowListEnabled(appContext()),
                    FIRST_SEEN.get(fragment), videoId, videoId.equals(forceListVideoId),
                    returnedFromPlayer(fragment, videoId), currentVideoId(fragment))) return;
            if (ranked == null || ranked.isEmpty()) {
                if (complete && ranked != null) logTop(ranked);
                return;
            }
            boolean anyCached = false;
            boolean anyUsable = false;
            boolean onlyCached = IntroSkipPrefs.isOnlyCachedList(appContext());
            for (StreamRanker.Ranked r : ranked) {
                if (r.meta.cached) {
                    anyCached = true;
                }
                if (StreamRanker.backgroundUsable(r.meta, onlyCached)) {
                    anyUsable = true;
                }
                if (anyCached && anyUsable) break;
            }
            if (timer == 4 && !anyCached) return;
            if (userKeyed(fragment)) {
                FIRST_SEEN.put(fragment, videoId + "#picked");
                sp193Reset();
                Log.i(TAG, "cancel" + (timer == 0 ? "" : "(timer" + timer + ")") + " " + videoId + " (key pressed)");
                return;
            }
            // Strict fast-complete rule: without a usable row the complete flag below is kept
            // only when the slow rule would fire anyway (8 s), so the fast paths (300-1200 ms)
            // never pick a list with nothing background-usable; the stable flag likewise.
            complete = Gate.completeForPick(complete, anyUsable, elapsedMs, anyCached);
            stableComplete = stableComplete && anyUsable;
            if (!Gate.shouldAutoPick(false, false, false, elapsedMs, anyCached, complete)
                    && !stableComplete) return;
            if (best == null) return;
            if (tieRead != null) {
                // Equal files whose chapter state is not cached: one bounded read off the main thread, then the pick.
                FIRST_SEEN.put(fragment, videoId + "#picked"); // the observer must not pick again while the read runs
                startChapterRead(fragment, videoId, streams, ranked, tieRead, timer, complete, elapsedMs);
                return;
            }
            commitPick(fragment, videoId, best, ranked, timer, complete, elapsedMs, streams);
        } catch (Throwable ignored) {
            // Full list stays on screen.
        } finally {
            noteMain(fragment, "deliver", System.nanoTime() - t0, 0);
            flushMeter(fragment, false);
        }
    }

    // ---- Main-thread time of the hooks, one line per open (MainTimeMeter) -----------------------
    private static final Map<Object, MainTimeMeter> METERS = Collections.synchronizedMap(
            new WeakHashMap<Object, MainTimeMeter>());

    private static MainTimeMeter meterOf(Object fragment) {
        MainTimeMeter m = METERS.get(fragment);
        if (m == null) {
            m = new MainTimeMeter();
            METERS.put(fragment, m);
        }
        return m;
    }

    private static void noteMain(Object fragment, String part, long ns, int rows) {
        try {
            if (fragment != null) meterOf(fragment).add(part, ns, rows);
        } catch (Throwable ignored) {
            // Timing only.
        }
    }

    /** Logs the open's line (once, only over the threshold) when its pick ended, or when forced (last timer). */
    private static void flushMeter(Object fragment, boolean force) {
        try {
            if (fragment == null) return;
            String seen = FIRST_SEEN.get(fragment);
            if (!force && (seen == null || !seen.endsWith("#picked"))) return;
            String line = meterOf(fragment).line();
            if (line != null) Log.i(TAG, line);
        } catch (Throwable ignored) {
            // Logging only.
        }
    }

    static String pickLogLine(int timer, String videoId, Object stream, boolean complete, long waitedMs) {
        return "pick" + (timer == 0 ? "" : "(timer" + timer + ")") + " " + videoId
                + " -> " + stream + " complete=" + complete + " waited=" + waitedMs;
    }

    /** The pick itself: navigate to best (ranked[0]'s row, looked up off the main thread) and log it. Main thread. */
    private static void commitPick(Object fragment, String videoId, Object best,
                                   List<StreamRanker.Ranked> ranked, int timer,
                                   boolean complete, long waitedMs, List<Object> streams) {
        if (best == null) return;
        FIRST_SEEN.put(fragment, videoId + "#picked");
        notePk15Pick(videoId, ranked, streams);
        Log.i(TAG, pickLogLine(timer, videoId, ranked.get(0).stream, complete, waitedMs));
        PlaybackDiary.ev(appContext(), "pick", "vid", videoId, "timer", timer, "n", ranked.size(),
                "why", ranked.get(0).reason);
        logTop(ranked);
        prewarmPick(videoId, ranked);
        if (best instanceof String && navigateLink(fragment, (String) best)) { // ALT-1: a twin row starts as pick(prepared) does
            markAutoPlaying(fragment);
            return;
        }
        // The link did not open: the best row of the app's own list.
        for (int i = 1; best instanceof String && i < ranked.size(); i++) best = streamFor(streams, ranked.get(i).stream);
        if (best != null && !(best instanceof String)) navigate(fragment, best);
    }

    /**
     * Records an auto-pick for the PK-15 post-playback guard (player links per ranked row, best
     * effort: rows without one can never be switched to). Fail soft: no record, no switch.
     */
    static void notePk15Pick(String videoId, List<StreamRanker.Ranked> ranked, List<Object> streams) {
        try {
            List<String> links = new ArrayList<String>();
            int n = Math.min(ranked == null ? 0 : ranked.size(), Pk15Switch.MAX_ROWS);
            for (int i = 0; i < n; i++) {
                String link = "";
                try {
                    link = portPlayerLink(streamFor(streams, ranked.get(i).stream));
                } catch (Throwable ignored) {
                    // Row without a player link can never be switched to.
                }
                links.add(link == null ? "" : link);
            }
            Pk15Switch.notePick(videoId, ranked, links);
            FailedStart.notePick(videoId, ranked, links, FailedStart.mono()); // SP-193
        } catch (Throwable ignored) {
            // No record; playback keeps playing as before.
        }
    }

    private static final Map<Object, String> SCREEN_PREWARM = Collections.synchronizedMap(
            new WeakHashMap<Object, String>());

    /**
     * SP-150: once per screen and episode, at its first observation (the list is still empty then): the one-ahead
     * neighbour lists start now and not at the pick, 8 to 9.5 s later. Only reached where the automatic pick is
     * armed for this screen (not a forced list, not a return from a player, no prepared link).
     */
    private static void prewarmScreen(Object fragment, String videoId) {
        try {
            if (fragment == null || videoId == null || videoId.equals(SCREEN_PREWARM.get(fragment))) return;
            SCREEN_PREWARM.put(fragment, videoId);
            NextPrep.Addons a = NextPrep.addonsOf(NextPrepCore.metaIdOf(videoId));
            app.tikkamasalla.stremio.oneahead.OneAheadTrigger.onStreamScreen(
                    appContext(), videoId, a == null ? "" : a.metaTransport);
        } catch (Throwable ignored) {
            // optional: the pick starts it, as before
        }
    }

    private static void prewarmPick(String videoId, List<StreamRanker.Ranked> ranked) {
        NextPrep.Addons a = NextPrep.addonsOf(NextPrepCore.metaIdOf(videoId));
        app.tikkamasalla.stremio.oneahead.OneAheadTrigger.onStreamPick(
                appContext(), videoId, ranked, a == null ? "" : a.metaTransport);
    }

    /** ranked[0] plus eligible equal files for the chapter tie-break; size 1 when off, or nothing to decide. */
    private static List<StreamRanker.Ranked> chapterTie(String videoId, List<StreamRanker.Ranked> ranked, int abs) {
        try {
            if (!IntroSkipPrefs.isChapterPickEnabled(appContext())) return ranked.subList(0, 1);
            int[] req = StreamRanker.requestOf(videoId);
            return FailedStart.withoutFailedTies(ChapterPick.tieGroup(ranked, req[0], req[1], abs),
                    System.currentTimeMillis()); // SP-193: the tie-break must not bring a failed row back
        } catch (Throwable ignored) {
            return ranked.subList(0, 1);
        }
    }

    /**
     * SP-193: links whose start showed no picture in the last six hours go behind the other rows (demoted, never
     * refused). Every ranking of the stream choice passes here.
     */
    static List<StreamRanker.Ranked> sp193Demote(List<StreamRanker.Ranked> ranked) {
        try {
            long now = System.currentTimeMillis();
            List<StreamRanker.Ranked> out = FailedStart.demote(ranked, now);
            if (out != ranked) {
                try {
                    Log.i(TAG, "sp193 demoted failed-start rows=" + FailedStart.demotedIn(ranked, now) + " of " + ranked.size());
                } catch (Throwable ignored) {
                    // Off the box: no log.
                }
            }
            return out;
        } catch (Throwable ignored) {
            return ranked;
        }
    }

    /**
     * SP-193 (review 2): wherever the PK-15 record is dropped here (the viewer came back from a player, forced the
     * list, pressed a key, chose an episode, or nothing was opened), the failed-start pick and wait go with it.
     */
    private static void sp193Reset() {
        Pk15Switch.reset();
        FailedStart.clearPick(FailedStart.mono());
    }

    /** SP-193b: uptime of the viewer's last key or touch on the window (PortWatch; volume, power, home excluded). */
    static long sp193LastKeyUptime() {
        return lastKeyAtUptime;
    }

    /** Reads the unknown files within ChapterPick.BUDGET_MS off the main thread, then picks on the main thread. */
    private static void startChapterRead(final Object fragment, final String videoId, final List<Object> streams,
                                         final List<StreamRanker.Ranked> ranked,
                                         final List<StreamRanker.Ranked> tie, final int timer,
                                         final boolean complete, final long waitedMs) {
        final long startedAt = android.os.SystemClock.uptimeMillis();
        ChapterPick.EXEC.execute(new Runnable() {
            @Override
            public void run() {
                ChapterPick.Outcome o;
                try {
                    o = ChapterPick.resolveEx(tie, new ChapterPick.PrefsStore(appContext()), ChapterPick.BRIDGE_PROBER,
                            ChapterPick.REAL_CLOCK, ChapterPick.BUDGET_MS);
                } catch (Throwable ignored) {
                    o = new ChapterPick.Outcome(0, false);
                }
                final int chosen = o.index;
                final boolean cutOff = o.cut;
                // The row lookup of the promoted file also stays off the main thread.
                // Wrong-cut veto on the promoted order too: a unanimous reject leaves the
                // list on screen instead of auto-picking the wrong file. Already vetted
                // when the tie-break keeps the winner (chosen 0): no second probe then.
                final List<StreamRanker.Ranked> promoted0 = ChapterPick.promote(ranked, tie.get(chosen));
                final int keep;
                if (chosen == 0) {
                    keep = 0;
                } else {
                    keep = NextPrep.runtimeGate(videoId, NextPrepCore.metaIdOf(videoId), promoted0, 0,
                            IntroSkipPrefs.isOnlyCachedList(appContext()));
                }
                final List<StreamRanker.Ranked> promoted;
                final Object bestRow;
                if (keep < 0) {
                    Log.i(TAG, "skip " + videoId + " (runtime veto)");
                    promoted = promoted0;
                    bestRow = null;
                } else {
                    promoted = rotated(promoted0, keep);
                    bestRow = streamFor(streams, promoted.get(0).stream);
                }
                MAIN.post(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            Log.i(TAG, "chapters " + videoId + " tie=" + tie.size() + " pick=" + chosen + " in "
                                    + (android.os.SystemClock.uptimeMillis() - startedAt) + " ms"
                                    + (cutOff ? " cut=1" : " cut=0"));
                            if (!isActive(fragment) || !videoId.equals(currentVideoId(fragment))
                                    || !IntroSkipPrefs.isAutoPickEnabled(appContext())
                                    || IntroSkipPrefs.isShowListEnabled(appContext())
                                    || videoId.equals(forceListVideoId)) { sp193Reset(); return; }
                            if (userKeyed(fragment)) {
                                sp193Reset();
                                Log.i(TAG, "cancel " + videoId + " (key pressed)");
                                return;
                            }
                            commitPick(fragment, videoId, bestRow, promoted, timer, complete, waitedMs, streams);
                        } catch (Throwable ignored) {
                            // Full list stays on screen.
                        }
                    }
                });
            }
        });
    }

    private static final class AddonNamesCache {
        final String videoId;
        final int groups, rows;
        final Map<String, String> names;

        AddonNamesCache(String videoId, int groups, int rows, Map<String, String> names) {
            this.videoId = videoId;
            this.groups = groups;
            this.rows = rows;
            this.names = names;
        }
    }

    private static final Map<Object, AddonNamesCache> ADDON_NAMES_CACHE =
            Collections.synchronizedMap(new WeakHashMap<Object, AddonNamesCache>());

    /** addonNamesOf per fragment + video id; recomputed only when the groups or row counts change. */
    static Map<String, String> cachedAddonNames(Object fragment, Object state, String videoId) {
        try {
            List<Object> groups = list(call(state, "getAddonStreams"));
            int g = groups == null ? 0 : groups.size();
            int rows = 0;
            if (groups != null) {
                for (Object group : groups) {
                    List<Object> s = group == null ? null : list(call(group, "getStreams"));
                    if (s != null) rows += s.size();
                }
            }
            AddonNamesCache hit = fragment == null ? null : ADDON_NAMES_CACHE.get(fragment);
            if (hit != null && hit.videoId.equals(videoId) && hit.groups == g && hit.rows == rows) {
                return hit.names;
            }
            Map<String, String> names = addonNamesOf(state);
            if (fragment != null) ADDON_NAMES_CACHE.put(fragment, new AddonNamesCache(videoId, g, rows, names));
            return names;
        } catch (Throwable ignored) {
            return addonNamesOf(state);
        }
    }

    private static final class SeasonCache {
        final String videoId;
        final int size;
        final Map<Integer, Integer> counts;

        SeasonCache(String videoId, int size, Map<Integer, Integer> counts) {
            this.videoId = videoId;
            this.size = size;
            this.counts = counts;
        }
    }

    private static final Map<Object, SeasonCache> SEASON_CACHE =
            Collections.synchronizedMap(new WeakHashMap<Object, SeasonCache>());

    /** seasonCountsOf per fragment + video id; the meta videos never change while a video id is shown. */
    static Map<Integer, Integer> cachedSeasonCounts(Object fragment, Object state, String videoId) {
        try {
            Object meta = call(state, "getMeta");
            List<Object> videos = meta == null ? null : list(call(meta, "getVideos"));
            int size = videos == null ? 0 : videos.size();
            SeasonCache hit = fragment == null ? null : SEASON_CACHE.get(fragment);
            if (hit != null && hit.videoId.equals(videoId) && hit.size == size) return hit.counts;
            Map<Integer, Integer> counts = seasonCountsOf(videos);
            if (fragment != null) SEASON_CACHE.put(fragment, new SeasonCache(videoId, size, counts));
            return counts;
        } catch (Throwable ignored) {
            return seasonCountsOf(null);
        }
    }

    private static void logTop(List<StreamRanker.Ranked> ranked) {
        try {
            for (int i = 0; i < ranked.size() && i < 5; i++) {
                StreamRanker.Ranked r = ranked.get(i);
                Log.i(TAG, "rank " + (i + 1) + ": " + r.stream + " | " + r.reason);
            }
            for (String line : StreamRanker.explainLines(ranked)) {
                Log.i(TAG, line);
            }
        } catch (Throwable ignored) {
            // Logging only.
        }
    }

    private static volatile Method currentApplication;

    private static android.content.Context appContext() {
        try {
            Method current = currentApplication;
            if (current == null) {
                current = Class.forName("android.app.ActivityThread").getMethod("currentApplication");
                currentApplication = current;
            }
            return (android.app.Application) current.invoke(null);
        } catch (Throwable ignored) {
            return null;
        }
    }

    // Reflection handles are looked up once per class and name; every later row, open or emission
    // reuses them (a miss is remembered too). LOOKUPS counts the real lookups (the self-test reads it).
    private static final Object NONE = new Object();
    private static final java.util.concurrent.ConcurrentHashMap<Class<?>, Map<String, Object>> GETTERS =
            new java.util.concurrent.ConcurrentHashMap<Class<?>, Map<String, Object>>();
    private static final java.util.concurrent.ConcurrentHashMap<Class<?>, Map<String, Object>> FIELDS =
            new java.util.concurrent.ConcurrentHashMap<Class<?>, Map<String, Object>>();
    private static final java.util.concurrent.atomic.AtomicInteger LOOKUPS =
            new java.util.concurrent.atomic.AtomicInteger();

    static int reflectionLookups() {
        return LOOKUPS.get();
    }

    private static Object cached(java.util.concurrent.ConcurrentHashMap<Class<?>, Map<String, Object>> table,
                                 Class<?> c, String name, boolean isField) {
        Map<String, Object> byName = table.get(c);
        if (byName == null) {
            byName = new java.util.concurrent.ConcurrentHashMap<String, Object>();
            Map<String, Object> raced = table.putIfAbsent(c, byName);
            if (raced != null) byName = raced;
        }
        Object hit = byName.get(name);
        if (hit == null) {
            LOOKUPS.incrementAndGet();
            hit = NONE;
            try {
                if (isField) {
                    for (Class<?> k = c; k != null && hit == NONE; k = k.getSuperclass()) {
                        try {
                            Field f = k.getDeclaredField(name);
                            f.setAccessible(true);
                            hit = f;
                        } catch (NoSuchFieldException ignored) {
                            // Superclass next.
                        }
                    }
                } else {
                    hit = c.getMethod(name);
                }
            } catch (Throwable ignored) {
                hit = NONE;
            }
            byName.put(name, hit);
        }
        return hit;
    }

    private static Method getter(Class<?> c, String name) {
        Object hit = cached(GETTERS, c, name, false);
        return hit == NONE ? null : (Method) hit;
    }

    private static Object field(Object holder, String name) {
        try {
            Object hit = cached(FIELDS, holder.getClass(), name, true);
            return hit == NONE ? null : ((Field) hit).get(holder);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object call(Object target, String method) {
        try {
            Method m = getter(target.getClass(), method);
            return m == null ? null : m.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Like call, but a missing method or a throw propagates (the callers have a fallback). */
    private static Object callOrThrow(Object target, String method) throws Exception {
        Method m = getter(target.getClass(), method);
        if (m == null) throw new NoSuchMethodException(method);
        return m.invoke(target);
    }

    private static String str(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    @SuppressWarnings("unchecked")
    private static List<Object> list(Object value) {
        if (value instanceof List) return (List<Object>) value;
        return null;
    }

    private static boolean isMovie(Object state) {
        try {
            return isMovieId(str(call(state, "getVideoId")));
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isMovieId(String videoId) {
        if (videoId == null || videoId.length() == 0) return false;
        return !videoId.contains(":");
    }

    /** The fragment's current MetaDetailsState (what the observer lambda carries as L$0); null when unavailable. */
    private static Object currentState(Object fragment) {
        try {
            Object viewModel = null;
            try {
                viewModel = callOrThrow(fragment, "getViewModel");
            } catch (Throwable ignored) {
                Object delegate = field(fragment, "viewModel$delegate");
                if (delegate != null) {
                    viewModel = callOrThrow(delegate, "getValue");
                }
            }
            if (viewModel == null) return null;
            Object flow = callOrThrow(viewModel, "getState");
            return callOrThrow(flow, "getValue");
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * True when the classic stream screen has no "still loading" label, so every addon answered. Its label is
     * null once all have; false when the state has no such getter (the timed waits then apply).
     */
    private static boolean listComplete(Object state) {
        try {
            Object label = callOrThrow(state, "getStreamsLabel");
            return label == null || String.valueOf(label).length() == 0;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Records this check (complete/size/now) for the fragment; true when it and the previous check
     * form a stable pair (Gate.shouldPickStableComplete). Every observation counts, including an
     * empty or still-loading one, so a list that changed in between never looks stable.
     * MAIN thread only. The pure rule is unit tested; this is only its memory.
     */
    static boolean noteStableCheck(Object fragment, boolean complete, int size, long nowMs, long elapsedMs) {
        boolean prev = false;
        int prevSize = -1;
        long gap = -1L;
        if (fragment != null) {
            Long at = STABLE_AT.get(fragment);
            Integer sz = STABLE_SIZE.get(fragment);
            Boolean was = STABLE_WAS.get(fragment);
            if (at != null && sz != null && was != null) {
                gap = nowMs - at;
                prev = was.booleanValue();
                prevSize = sz.intValue();
            }
        }
        boolean stable = Gate.shouldPickStableComplete(complete, prev, size, prevSize, gap, elapsedMs);
        if (fragment != null) {
            STABLE_AT.put(fragment, nowMs);
            STABLE_SIZE.put(fragment, size);
            STABLE_WAS.put(fragment, complete);
        }
        return stable;
    }

    /** Forgets the stability memory (a new episode on the same screen starts unproven). */
    private static void resetStable(Object fragment) {
        STABLE_AT.remove(fragment);
        STABLE_SIZE.remove(fragment);
        STABLE_WAS.remove(fragment);
    }

    private static String streamKey(String name, String description) {
        return name + "\n" + description;
    }

    /** Stream (name + description) to the title of the addon that returned it, from the classic state's per-addon lists. */
    static Map<String, String> addonNamesOf(Object state) {
        Map<String, String> out = new java.util.HashMap<String, String>();
        try {
            List<Object> groups = list(call(state, "getAddonStreams"));
            if (groups == null) return out;
            for (Object group : groups) {
                String title = str(call(call(group, "getAddon"), "getTitle"));
                List<Object> streams = list(call(group, "getStreams"));
                if (title.length() == 0 || streams == null) continue;
                for (Object s : streams) {
                    if (s == null) continue;
                    String key = streamKey(str(call(s, "getName")), descriptionOf(s));
                    if (!out.containsKey(key)) out.put(key, title);
                }
            }
        } catch (Throwable ignored) {
            // No addon names; the stream names alone decide.
        }
        return out;
    }

    /** Episodes per season (season 1 and up): the highest episode number in the meta's videos (seriesInfo.season/episode). */
    private static Map<Integer, Integer> seasonCountsOf(Object videos) {
        Map<Integer, Integer> out = new java.util.HashMap<Integer, Integer>();
        try {
            List<Object> all = list(videos);
            if (all == null) return out;
            for (Object video : all) {
                Object info = call(video, "getSeriesInfo");
                Object season = call(info, "getSeason");
                Object episode = call(info, "getEpisode");
                if (!(season instanceof Number) || !(episode instanceof Number)) continue;
                int s = ((Number) season).intValue();
                int e = ((Number) episode).intValue();
                if (s < 1 || e < 1) continue;
                Integer n = out.get(s);
                if (n == null || e > n) out.put(s, e); // highest number, so a gap in the meta does not shift the total
            }
        } catch (Throwable ignored) {
            // Absolute numbering stays unknown.
        }
        return out;
    }

    /** Absolute episode number of the request {season, episode} from the meta's videos; 0 when unknown or season 1. */
    private static int absEpisodeOf(Object meta, int[] req) {
        try {
            if (meta == null || req[0] < 2) return 0;
            return StreamRanker.absoluteEpisode(req[0], req[1], seasonCountsOf(call(meta, "getVideos")));
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static String metaNameOf(Object state) {
        try {
            Object meta = call(state, "getMeta");
            return meta == null ? "" : str(call(meta, "getName"));
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static final Map<String, List<String>> ALIAS_CACHE =
            new java.util.concurrent.ConcurrentHashMap<String, List<String>>();
    private static final java.util.Set<String> ALIAS_INFLIGHT =
             java.util.Collections.synchronizedSet(new java.util.HashSet<String>());
    // Titles of the same AniList answer in the show's own script (native title, East Asian synonyms), as
    // StreamRanker.nativeKey strings that passed usableNativeAlias. Same key and same lifetime as ALIAS_CACHE.
    private static final Map<String, List<String>> NATIVE_CACHE =
            new java.util.concurrent.ConcurrentHashMap<String, List<String>>();

    private static final String[][] STATIC_ALIASES = new String[][] {
        {"attack on titan", "shingeki no kyojin"},
        {"demon slayer", "kimetsu no yaiba"},
        {"my hero academia", "boku no hero academia"},
        {"frieren beyond journeys end", "sousou no frieren"},
        {"fullmetal alchemist", "hagane no renkinjutsushi"},
        {"hunter x hunter", "hxh"},
        {"one punch man", "wanpanman"},
        {"mob psycho 100", "mob psycho hyaku"},
        {"apothecary diaries", "kusuriya no hitorigoto"},
        {"solo leveling", "ore dake level up na ken"},
        {"delicious in dungeon", "dungeon meshi"},
        {"parasyte", "kiseijuu"},
        {"erased", "boku dake ga inai machi"},
        {"promised neverland", "yakusoku no neverland"},
        {"rascal does not dream", "seishun buta yarou"},
        {"assassination classroom", "ansatsu kyoushitsu"},
        {"food wars", "shokugeki no souma"},
        {"seven deadly sins", "nanatsu no taizai"},
        {"fire force", "enen no shouboutai"},
        {"hells paradise", "jigokuraku"},
        {"kaiju no 8", "kaijuu 8 gou"},
        {"neon genesis evangelion", "shin seiki evangelion"},
        {"konosuba", "kono subarashii sekai ni shukufuku wo"},
        {"reincarnated as a slime", "tensei shitara slime datta ken"},
        {"dan da dan", "dandadan"}
    };

    private static String normKey(String s) {
        if (s == null) return "";
        return StreamRanker.normalizeTitle(
                s.replaceAll("\\s*[(\\[]\\s*(?:19|20)\\d{2}[^)\\]]*[)\\]]\\s*$", ""));
    }

    private static List<String> aliasesFor(String metaName) {
        String key = normKey(metaName);
        List<String> list = new ArrayList<String>();
        if (key.length() == 0) return list;
        list.add(key);
        for (int i = 0; i < STATIC_ALIASES.length; i++) {
            String a = STATIC_ALIASES[i][0];
            String b = STATIC_ALIASES[i][1];
            if (key.contains(a) || a.contains(key)) list.add(b);
            if (key.contains(b) || b.contains(key)) list.add(a);
        }
        List<String> dynamic = ALIAS_CACHE.get(key);
        if (dynamic != null) {
            for (String d : dynamic) {
                if (!list.contains(d)) list.add(d);
            }
        }
        return list;
    }

    /** Native-script aliases of a show learned by the AniList lookup (empty until it answered; the next pick has them). */
    private static List<String> nativeAliasesFor(String metaName) {
        List<String> list = NATIVE_CACHE.get(normKey(metaName));
        return list == null ? new ArrayList<String>() : list;
    }

    /**
     * Queries AniList for the canonical romaji + english titles during the 4 s auto-pick wait window, and in the
     * same request the native title and the synonyms. Latin synonyms are NOT used (so Italian/French/German dub
     * titles stay filtered out); only synonyms in Japanese, Chinese or Korean script are kept, as native aliases.
     */
    private static void prefetchAliases(final String metaName) {
        final String key = normKey(metaName);
        if (key.length() < 2 || ALIAS_CACHE.containsKey(key) || !ALIAS_INFLIGHT.add(key)) return;
        new Thread(new Runnable() {
            @Override
            public void run() {
                java.net.HttpURLConnection conn = null;
                try {
                    String clean = metaName.replaceAll("\\s*[(\\[]\\s*(?:19|20)\\d{2}[^)\\]]*[)\\]]\\s*$", "").trim();
                    org.json.JSONObject body = new org.json.JSONObject()
                            .put("query", "query ($s: String) { Page(perPage: 5) { media(search: $s, type: ANIME) { title { romaji english native } synonyms } } }")
                            .put("variables", new org.json.JSONObject().put("s", clean));
                    conn = (java.net.HttpURLConnection) new java.net.URL("https://graphql.anilist.co").openConnection();
                    conn.setRequestMethod("POST");
                    conn.setConnectTimeout(2500);
                    conn.setReadTimeout(2500);
                    conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                    conn.setRequestProperty("Accept", "application/json");
                    conn.setDoOutput(true);
                    byte[] payload = body.toString().getBytes("UTF-8");
                    java.io.OutputStream os = conn.getOutputStream();
                    os.write(payload);
                    os.close();
                    if (conn.getResponseCode() != 200) return;
                    java.io.BufferedReader br = new java.io.BufferedReader(
                            new java.io.InputStreamReader(conn.getInputStream(), "UTF-8"));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line);
                    br.close();
                    storeAliases(metaName, key, sb.toString());
                } catch (Throwable ignored) {
                } finally {
                    ALIAS_INFLIGHT.remove(key);
                    if (conn != null) {
                        try { conn.disconnect(); } catch (Throwable ignored) {}
                    }
                }
            }
        }, "AutoPickAlias").start();
    }

    /** One media entry of the AniList answer: the title fields and the synonyms. */
    static final class AniMedia {
        final String romaji, english, nativeTitle;
        final List<String> synonyms = new ArrayList<String>();

        AniMedia(String romaji, String english, String nativeTitle) {
            this.romaji = romaji == null ? "" : romaji;
            this.english = english == null ? "" : english;
            this.nativeTitle = nativeTitle == null ? "" : nativeTitle;
        }
    }

    /**
     * Reads one AniList answer (the JSON text) for the show and stores its aliases (storeAliasEntries).
     * Throws on malformed JSON (the caller ignores it, as before).
     */
    static void storeAliases(String metaName, String key, String json) throws Exception {
        org.json.JSONObject data = new org.json.JSONObject(json).optJSONObject("data");
        org.json.JSONObject page = data == null ? null : data.optJSONObject("Page");
        org.json.JSONArray media = page == null ? null : page.optJSONArray("media");
        if (media == null) {
            // An error answer ("data": null): remember "nothing" so the next pick does not ask again.
            storeAliasEntries(metaName, key, new ArrayList<AniMedia>());
            return;
        }
        List<AniMedia> entries = new ArrayList<AniMedia>();
        for (int i = 0; i < media.length(); i++) {
            org.json.JSONObject m = media.optJSONObject(i);
            org.json.JSONObject t = m == null ? null : m.optJSONObject("title");
            if (t == null) continue;
            AniMedia e = new AniMedia(t.optString("romaji", ""), t.optString("english", ""), t.optString("native", ""));
            org.json.JSONArray syn = m.optJSONArray("synonyms");
            for (int j = 0; syn != null && j < syn.length(); j++) e.synonyms.add(syn.optString(j, ""));
            entries.add(e);
        }
        storeAliasEntries(metaName, key, entries);
    }

    /**
     * Stores the aliases of the entries that are this show: romaji and english titles in ALIAS_CACHE, native-script
     * titles in NATIVE_CACHE. Package-private so the self-test feeds recorded answers.
     */
    static void storeAliasEntries(String metaName, String key, List<AniMedia> media) {
        List<String> found = new ArrayList<String>();
        List<String> nativeFound = new ArrayList<String>();
        for (AniMedia m : media) {
            String eng = normKey(m.english);
            String rom = normKey(m.romaji);
            if (eng.equals(key) || rom.equals(key)
                    || (eng.length() > 3 && eng.startsWith(key))
                    || (rom.length() > 3 && rom.startsWith(key))) {
                if (rom.length() > 0 && !found.contains(rom)) found.add(rom);
                if (eng.length() > 0 && !found.contains(eng)) found.add(eng);
                // Native titles of a prefix-only match ("Monster" -> "Monster Musume") belong to another show,
                // unless the rest of its title is a season or part marker ("Overlord IV").
                if (eng.equals(key) || rom.equals(key) || seasonRest(eng, key) || seasonRest(rom, key)) {
                    addNativeAlias(nativeFound, m.nativeTitle, false);
                    for (String syn : m.synonyms) addNativeAlias(nativeFound, syn, true);
                }
            }
        }
        NATIVE_CACHE.put(key, nativeFound);
        ALIAS_CACHE.put(key, found);
        if (!found.isEmpty() || !nativeFound.isEmpty()) {
            Log.i(TAG, "aliases for '" + metaName + "': " + found
                    + (nativeFound.isEmpty() ? "" : " native: " + nativeFound));
        }
    }

    /** True when title is key followed only by season/part words or numbers ("overlord iv", "x 2nd season part 2"). */
    static boolean seasonRest(String title, String key) {
        if (!title.startsWith(key + " ")) return false;
        boolean marker = false;
        for (String t : title.substring(key.length()).trim().split(" ")) {
            if (t.equals("the") || t.length() == 0) continue;
            if (!t.matches("season|part|cour|final|first|second|third|fourth|fifth|s\\d{1,2}|\\d{1,2}(?:st|nd|rd|th)?|[ivx]{1,4}")) return false;
            marker = true;
        }
        return marker;
    }

    /** Adds the native-script key of a title when it may accept rows (usableNativeAlias); synonyms must be East Asian script. */
    private static void addNativeAlias(List<String> out, String title, boolean eastAsianOnly) {
        String k = StreamRanker.nativeKey(title);
        if (!StreamRanker.usableNativeAlias(k) || out.contains(k)) return;
        if (eastAsianOnly && !StreamRanker.hasEastAsianLetter(k)) return;
        out.add(k);
    }

    /**
     * Addons sometimes return streams of other titles (a search for a short name). A stream is
     * eligible when it matches the title or its canonical Romaji/English alias; foreign dub
     * titles ("L'attacco Dei Giganti") are still rejected.
     */
    static boolean matchesMeta(String streamText, String metaName) {
        return StreamRanker.titleMatches(streamText, aliasesFor(metaName), StreamRanker.mainTitles(metaName));
    }

    private static String currentVideoId(Object fragment) {
        Object state = currentState(fragment);
        return state == null ? "" : str(call(state, "getVideoId"));
    }

    // Title-match answer per row text (with the meta name and alias set it was asked for): a list is
    // re-ranked on every addon answer with mostly the same rows. Also logs a dropped row once, not per pass.
    private static final Map<String, Boolean> ROW_MATCH = new java.util.HashMap<String, Boolean>();
    private static final int ROW_MATCH_MAX = 1024;

    private static boolean rowMatches(StreamRanker.TitleMatcher matcher, String memoPrefix, String name,
                                      String title, String fileName, String metaName) {
        String key = memoPrefix + name + " " + title + "\u0001" + fileName;
        synchronized (ROW_MATCH) {
            Boolean hit = ROW_MATCH.get(key);
            if (hit != null) return hit;
        }
        String via = matcher.matchVia(name + " " + title, fileName);
        boolean ok = via != null;
        synchronized (ROW_MATCH) {
            if (ROW_MATCH.size() >= ROW_MATCH_MAX) ROW_MATCH.clear();
            ROW_MATCH.put(key, ok);
        }
        if (!ok) {
            Log.i(TAG, "drop(meta mismatch vs '" + metaName + "'): ["
                    + name.replace("\n", " | ") + "] " + title.split("\\r?\\n", 2)[0]);
        } else if (via.length() > 0) {
            // Accepted only through the show's native-script title (the row names the show in that script).
            Log.i(TAG, "accept(native title '" + via + "' vs '" + metaName + "'): ["
                    + name.replace("\n", " | ") + "] " + title.split("\\r?\\n", 2)[0]);
        }
        return ok;
    }

    /**
     * The title acceptance of toRanker/portCandidates for a row that does not come from the app's list (the next
     * episode's preparation): same alias caches, same matcher, same file-name source, same memo and log.
     */
    static boolean rowAccepted(String name, String title, String fileName, String metaName) {
        List<String> aliases = aliasesFor(metaName);
        List<String> nativeAliases = nativeAliasesFor(metaName);
        int wy = wantedYearFor(metaName);
        StreamRanker.TitleMatcher matcher = new StreamRanker.TitleMatcher(aliases, StreamRanker.gatedMains(metaName),
                nativeAliases, metaName, wy, java.util.Collections.<String>emptyList());
        String memoPrefix = metaName + "\u0001" + aliases + "\u0001" + nativeAliases + "\u0001" + wy + "\u0001";
        return rowMatches(matcher, memoPrefix, name == null ? "" : name, title == null ? "" : title,
                fileName == null ? "" : fileName, metaName);
    }

    /** Background step (reads the app's row objects, builds plain data). Package-private for the self-test. */
    static List<StreamRanker.Stream> toRanker(List<Object> streams, String metaName,
                                              Map<String, String> addonNames) {
        List<StreamRanker.Stream> out = new ArrayList<StreamRanker.Stream>();
        List<String> aliases = aliasesFor(metaName);
        List<String> nativeAliases = nativeAliasesFor(metaName);
        int wy = wantedYearFor(metaName);
        StreamRanker.TitleMatcher matcher = new StreamRanker.TitleMatcher(aliases, StreamRanker.gatedMains(metaName),
                nativeAliases, metaName, wy, java.util.Collections.<String>emptyList());
        String memoPrefix = metaName + "\u0001" + aliases + "\u0001" + nativeAliases + "\u0001" + wy + "\u0001";
        for (Object s : streams) {
            if (s == null) continue;
            if (!isPlayable(s)) continue;
            try {
                String name = str(call(s, "getName"));
                String title = descriptionOf(s);
                String url = "";
                try {
                    Object u = call(s, "getUrl");
                    if (u != null) {
                        try {
                            url = str(callOrThrow(u, "getUrl"));
                        } catch (Throwable ignored) {
                            url = str(u);
                        }
                    }
                    // Do not copy torrent infoHash into url: a non-empty url signals a direct
                    // HTTP/debrid stream in StreamRanker.parse(), whereas getTorrent()-only is P2P.
                } catch (Throwable ignored) {
                    url = "";
                }
                String fileName = fileNameOf(s);
                if (!rowMatches(matcher, memoPrefix, name, title, fileName, metaName)) continue;
                String addon = addonNames == null ? null : addonNames.get(streamKey(name, title));
                out.add(new StreamRanker.Stream(name, title, url, addon == null ? "" : addon, fileName));
            } catch (Throwable ignored) {
                // Skip unusable entries.
            }
        }
        return out;
    }

    /** Only streams the player can open directly: a URL or a torrent. Web links, YouTube and frames open other apps. */
    private static boolean isPlayable(Object stream) {
        try {
            if (call(stream, "getExternalUrl") != null || call(stream, "getYouTube") != null) {
                return false;
            }
            String name = str(call(stream, "getName"));
            if (name.contains("⚠")) {
                return false; // addon warning/promo card
            }
            return call(stream, "getUrl") != null || call(stream, "getTorrent") != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isActive(Object fragment) {
        try {
            return fragment != null
                    && Boolean.TRUE.equals(call(fragment, "isAdded"))
                    && Boolean.TRUE.equals(call(fragment, "isResumed"));
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** The file the addon selected inside a pack (behaviorHints.filename); "" when absent. */
    private static String fileNameOf(Object stream) {
        return str(call(call(stream, "getBehaviorHints"), "getFilename"));
    }

    private static String descriptionOf(Object stream) {
        String desc = str(call(stream, "getDescription"));
        if (desc.length() == 0) desc = str(call(stream, "getTitle"));
        return desc;
    }

    /** The app's own row of a ranked stream, or the player link of a twin row (ALT-1), which the app's list does not hold. */
    static Object streamFor(List<Object> streams, StreamRanker.Stream best) {
        if (best == null) return null;
        String twin = TwinLookup.link(best);
        if (twin.length() > 0) return twin;
        for (Object s : streams) {
            try {
                String name = str(call(s, "getName"));
                String title = descriptionOf(s);
                if (name.equals(best.name) && title.equals(best.title)) return s;
            } catch (Throwable ignored) {
                // Continue.
            }
        }
        return null;
    }

    private static void navigate(Object fragment, Object stream) {
        try {
            Method navigate = null;
            try {
                navigate = fragment.getClass().getDeclaredMethod("navigateToStream", stream.getClass());
            } catch (Throwable ignored) {
                for (Method m : fragment.getClass().getDeclaredMethods()) {
                    if ("navigateToStream".equals(m.getName()) && m.getParameterTypes().length == 1) {
                        navigate = m;
                        break;
                    }
                }
            }
            if (navigate == null) return;
            navigate.setAccessible(true);
            navigate.invoke(fragment, stream);
        } catch (Throwable ignored) {
            // User picks manually from the list.
        }
    }

    /** True when a streams-page row has a direct HTTP(S) URL and is not an external/YouTube/frame/warning card. */
    static boolean isUsableDirectStream(Object stream) {
        try {
            if (stream == null) return false;
            Object u = call(stream, "getUrl");
            if (u == null) return false;
            String url;
            try {
                url = str(callOrThrow(u, "getUrl"));
            } catch (Throwable ignored) {
                url = str(u);
            }
            String lower = url.trim().toLowerCase(java.util.Locale.ROOT);
            if (!lower.startsWith("http://") && !lower.startsWith("https://")) return false;
            Object extUrl = call(stream, "getExternalUrl");
            if (call(stream, "getExternal") != null
                    || (extUrl != null && str(extUrl).length() > 0)
                    || call(stream, "getYouTube") != null
                    || call(stream, "getPlayerFrame") != null) {
                return false;
            }
            String name = str(call(stream, "getName"));
            String desc = descriptionOf(stream);
            return !name.contains("⚠") && !name.contains("⛔")
                    && !desc.contains("⚠") && !desc.contains("⛔");
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** True when at least one row in an addon's streams list is a usable direct HTTP(S) stream. */
    static boolean hasUsableDirectStream(List<Object> streams) {
        if (streams == null || streams.isEmpty()) return false;
        for (Object s : streams) {
            if (isUsableDirectStream(s)) return true;
        }
        return false;
    }

    /** Classic streams page: addons that returned >=1 usable direct HTTP stream (filtered off main thread). */
    private static void rememberAddons(Object state) {
        try {
            List<Object> groups = state == null ? null : list(call(state, "getAddonStreams"));
            if (groups == null || groups.isEmpty()) return;
            final String metaId = str(call(state, "getId"));
            if (metaId.length() == 0) return;
            final List<Object[]> pending = new ArrayList<Object[]>();
            for (Object group : groups) {
                if (group == null) continue;
                Object addon = call(group, "getAddon");
                String transport = str(call(addon, "getTransportUrl"));
                if (NextPrepCore.addonBase(transport).length() == 0) continue;
                List<Object> streams = list(call(group, "getStreams"));
                if (streams == null || streams.isEmpty()) continue;
                pending.add(new Object[]{str(call(addon, "getTitle")), transport, new ArrayList<Object>(streams)});
            }
            if (pending.isEmpty()) return;
            RANK_EXEC.execute(new Runnable() {
                @Override
                public void run() {
                    try {
                        List<String[]> out = new ArrayList<String[]>();
                        for (Object[] entry : pending) {
                            @SuppressWarnings("unchecked")
                            List<Object> rows = (List<Object>) entry[2];
                            if (!hasUsableDirectStream(rows)) continue;
                            String transport = (String) entry[1];
                            out.add(new String[]{(String) entry[0], transport});
                            NextPrep.noteAddonUsable(transport);
                        }
                        if (!out.isEmpty()) NextPrep.rememberAddons(metaId, out, "");
                    } catch (Throwable ignored) {
                        // No addon memory; the player's own addon is still asked.
                    }
                }
            });
        } catch (Throwable ignored) {
            // No addon memory; the player's own addon is still asked.
        }
    }

    /** Sets StreamsListFragment.isAutoPlayingStream, the flag its own auto-play collector checks before navigating. */
    private static void markAutoPlaying(Object fragment) {
        try {
            Field f = fragment.getClass().getDeclaredField("isAutoPlayingStream");
            f.setAccessible(true);
            f.setBoolean(fragment, true);
        } catch (Throwable ignored) {
            // Field absent: the stock auto-play only runs with Stremio's own binge setting.
        }
    }

    /** Starts a player deep link the way the stock stream click does (the fragment's NavController). */
    private static boolean navigateLink(Object fragment, String link) {
        android.net.Uri uri = android.net.Uri.parse(link);
        try {
            ClassLoader cl = fragment.getClass().getClassLoader();
            Class<?> host = Class.forName("androidx.navigation.fragment.NavHostFragment", false, cl);
            Class<?> fragmentClass = Class.forName("androidx.fragment.app.Fragment", false, cl);
            Object controller = host.getMethod("findNavController", fragmentClass).invoke(null, fragment);
            controller.getClass().getMethod("navigate", android.net.Uri.class).invoke(controller, uri);
            Log.i(TAG, "launch via fragment nav controller");
            return true;
        } catch (Throwable ignored) {
            // Shape lookup below.
        }
        try {
            Object activity = call(fragment, "getActivity");
            return activity instanceof android.app.Activity
                    && RealEnv.viaNavController((android.app.Activity) activity, uri);
        } catch (Throwable ignored) {
            return false;
        }
    }

    // ---- Compose builds (TV 1.12.x, phone 2.x) ---------------------------------------------------
    // No stream-list fragment there: Core.dispatch says when a streams page opens (ActionLoad.MetaDetails with
    // a stream path), the decoded MetaDetails model carries the streams, and the pick starts the player
    // through the stream's own deep link. Fail soft: any problem leaves the stream list on screen.

    /** What the Compose path needs from the device; replaced by the unit tests. */
    interface PortEnv {
        long now();

        boolean autoPickOn();

        boolean showListOn();

        boolean windowFocused();

        boolean externalReturned(String videoId);

        /** Starts the player deep link; true when handed to the app. */
        boolean open(String link);
    }

    static PortEnv portEnv = new RealEnv();
    private static final Object PORT_LOCK = new Object();
    private static volatile boolean portArmed;
    static volatile int portGen;
    // portId: streams page video id; portDoneId: ended (picked/cancelled) until the page is left;
    // portPickedId: a player started for it.
    private static volatile String portId = "", portDoneId = "", portPickedId = "";
    // Last streams page the viewer cancelled with a key, and when (uptime). Survives
    // portLeftDetails: a page that closes and reopens at once is still being browsed.
    private static volatile String portCancelId = "";
    private static volatile long portCancelAt;
    private static volatile long portArmedAt, portEvalAt, portLongOkAt, portNextAt, portPlayerEndAt;
    private static volatile String portNextId = "", portPlayerId = "", portAliasFor = "";
    private static volatile boolean portPlayerLoaded;
    private static volatile PortSnapshot portLast;
    private static volatile java.lang.ref.WeakReference<android.app.Activity> portActivity;

    /** MainActivity.onCreate (TV and phone), index 0: the window for the key watcher and the launch. */
    public static void onMainActivity(Object activity) {
        if (activity instanceof android.app.Activity) {
            portActivity = new java.lang.ref.WeakReference<android.app.Activity>((android.app.Activity) activity);
        }
    }

    /** PortHooks.playNext: the next episode's streams page is about to open; it may be picked right away. */
    public static void noteNextEpisode(String videoId) {
        portNextId = videoId == null ? "" : videoId;
        portNextAt = portEnv.now();
    }

    /** Core.dispatch(Action, Field), index 0. */
    public static void onCoreDispatch(Object action, Object field) {
        try {
            if (action == null) return;
            Object load = call(action, "getLoad");
            if (load != null) {
                Object details = call(load, "getMetaDetails");
                Object player = details == null ? call(load, "getPlayer") : null;
                if (details != null) portOnStreamsPage(details);
                else if (player != null) portOnPlayerLoad(player);
            } else if (call(action, "getUnload") != null) {
                String name = field == null ? "" : field.getClass().getName();
                if (name.endsWith("$PLAYER")) {
                    portPlayerLoaded = false;
                    portPlayerEndAt = portEnv.now();
                } else if (name.endsWith("$META_DETAILS")) {
                    portLeftDetails();
                }
            }
        } catch (Throwable ignored) {
            // Observer only.
        }
    }

    /** Meta_detailsKt.decodeWithImpl(MetaDetails.Companion, decoder), before each return: the decoded model. */
    public static void onMetaDetails(Object model) {
        try {
            portRememberAddons(model);
            if (!portArmed) return;
            PortSnapshot snap = portSnapshot(model);
            if (snap == null || !snap.streamId.equals(portId)) return;
            portLast = snap;
            if (snap.metaName.length() > 0 && !snap.metaName.equals(portAliasFor)) {
                portAliasFor = snap.metaName;
                prefetchAliases(snap.metaName);
            }
            long now = portEnv.now();
            if (snap.total > 0 && snap.loading == 0) {
                // Every addon answered: evaluate once the short dwell is over instead of waiting for the timers.
                if (now - portEvalAt >= 300L) {
                    portEvalAt = now;
                    postEvaluate(portGen, Math.max(0L, Gate.FAST_DWELL_MS - (now - portArmedAt)));
                }
            } else if (now - portArmedAt >= WAIT_NOCACHE_MS && now - portEvalAt >= 1500L) {
                portEvalAt = now;
                postEvaluate(portGen, 0L);
            }
        } catch (Throwable ignored) {
            // Observer only.
        }
    }

    private static volatile long portAddonsAt;

    /** Compose streams page: the addons that answered with streams (title, transport URL) and the meta addon. */
    private static void portRememberAddons(Object model) {
        try {
            long now = System.currentTimeMillis();
            if (now - portAddonsAt < 1000L) return;
            Object selected = model == null ? null : call(model, "getSelected");
            Object streamPath = selected == null ? null : call(selected, "getStreamPath");
            if (streamPath == null) return;
            // (throttle stamped below, once an addon has answered)
            List<String[]> out = new ArrayList<String[]>();
            List<Object> loadables = list(call(model, "getStreams"));
            for (Object loadable : loadables == null ? new ArrayList<Object>() : loadables) {
                Object ready = loadable == null ? null : call(loadable, "getReady");
                if (ready == null) {
                    continue;
                }
                List<Object> streams = list(call(ready, "getStreams"));
                if (!hasUsableDirectStream(streams)) continue;
                String base = str(call(call(loadable, "getRequest"), "getBase"));
                if (NextPrepCore.addonBase(base).length() == 0) continue;
                out.add(new String[]{str(call(loadable, "getTitle")), base});
                NextPrep.noteAddonUsable(base);
            }
            // Stamp the throttle only once an addon has answered with a usable row:
            // a still-loading first emission (empty) and an answered-but-useless one
            // (P2P-only, external, warning cards) must not close the 1 s window, or a
            // slow good addon answering inside it (or another video's page opening
            // inside it) would be dropped and never remembered. Useless rows already
            // cost ~1 reflective call each after the URL-first check, so leaving the
            // window open for them is bounded: only a remembered addon stamps.
            if (!out.isEmpty()) {
                portAddonsAt = now;
            }
            String meta = str(call(call(call(model, "getMetaItem"), "getRequest"), "getBase"));
            NextPrep.rememberAddons(NextPrepCore.metaIdOf(str(call(streamPath, "getId"))), out, meta);
        } catch (Throwable ignored) {
            // No addon memory; the player's own addon is still asked.
        }
    }

    private static void postEvaluate(final int gen, long delayMs) {
        MAIN.postDelayed(new Runnable() {
            @Override
            public void run() {
                portEvaluate(gen);
            }
        }, delayMs);
    }

    /** A key went down on the window (ACTION_DOWN only). A held OK key marks the next page as "show the list". */
    static void portKey(int keyCode, int repeat, boolean longPress, long eventTime) {
        if ((keyCode == android.view.KeyEvent.KEYCODE_DPAD_CENTER || keyCode == android.view.KeyEvent.KEYCODE_ENTER
                || keyCode == android.view.KeyEvent.KEYCODE_NUMPAD_ENTER) && (longPress || repeat > 0)) {
            portLongOkAt = eventTime;
        }
        if (portArmed && PortGate.interactionCancels(keyCode, eventTime, portArmedAt)) {
            portCancel(keyCode == android.view.KeyEvent.KEYCODE_BACK || keyCode == android.view.KeyEvent.KEYCODE_ESCAPE
                    ? "back" : "key " + keyCode);
        } else if (!portArmed && portId.equals(portCancelId)
                && PortGate.interactionCancels(keyCode, eventTime, portCancelAt)) {
            portCancelAt = eventTime; // still browsing the cancelled page: keep it unarmed
        }
    }

    /** A finger went down on the window. */
    static void portTouch(long eventTime) {
        if (portArmed && PortGate.interactionCancels(0, eventTime, portArmedAt)) portCancel("touch");
        else if (!portArmed && portId.equals(portCancelId)
                && PortGate.interactionCancels(0, eventTime, portCancelAt)) portCancelAt = eventTime;
    }

    /** Forgets all Compose-path state (tests). */
    static void portReset() {
        synchronized (PORT_LOCK) {
            portArmed = false;
            portGen++;
            portId = portDoneId = portPickedId = portNextId = portPlayerId = portAliasFor = portCancelId = "";
            portArmedAt = portEvalAt = portLongOkAt = portNextAt = portPlayerEndAt = portCancelAt = 0L;
            portPlayerLoaded = false;
            portLast = null;
        }
    }

    static boolean portIsArmed() {
        return portArmed;
    }

    private static void portCancel(String why) {
        sp193Reset();
        synchronized (PORT_LOCK) {
            if (!portArmed) return;
            portArmed = false;
            portGen++;
            portDoneId = portId;
            if ("back".equals(why) || "touch".equals(why) || why.startsWith("key")) {
                portCancelId = portId;
                portCancelAt = portEnv.now();
            }
            Log.i(TAG, "cancel " + portId + " (" + why + ")");
        }
    }

    private static void portLeftDetails() {
        synchronized (PORT_LOCK) {
            portCancel("left details");
            portId = portDoneId = "";
            // While a player is loaded the page is behind it: keep what says "this video was just played".
            if (!portPlayerLoaded) portPlayerId = portPickedId = "";
        }
    }

    private static void portOnPlayerLoad(Object selected) {
        Object request = call(selected, "getStreamRequest");
        Object path = request == null ? null : call(request, "getPath");
        String id = path == null ? "" : str(call(path, "getId"));
        synchronized (PORT_LOCK) {
            portPlayerLoaded = true;
            portPlayerId = id;
            if (id.length() > 0 && id.equals(portId)) portPickedId = id;
            portCancel("player started");
        }
    }

    /** ActionLoad.MetaDetails: a streams page opened (stream path set) or closed (no stream path). */
    private static void portOnStreamsPage(Object selected) {
        Object path = call(selected, "getStreamPath");
        String id = path == null ? "" : str(call(path, "getId"));
        if (id.length() == 0) {
            portLeftDetails();
            return;
        }
        synchronized (PORT_LOCK) {
            if (id.equals(portId) && (portArmed || id.equals(portDoneId))) return;
            portCancel("new page");
            long now = portEnv.now();
            portId = id;
            boolean next = id.equals(portNextId) && now - portNextAt < 20000L;
            boolean returned = PortGate.returnedFromPlayer(id, portPlayerId, portPlayerLoaded,
                    portPlayerEndAt == 0L ? -1L : now - portPlayerEndAt, portEnv.externalReturned(id), next)
                    || (!next && id.equals(portPickedId));
            boolean forced = PortGate.isForcedList(now, portLongOkAt);
            boolean keyCancelled = id.equals(portCancelId) && now - portCancelAt < WAIT_NOCACHE_MS;
            boolean on = portEnv.autoPickOn();
            boolean show = portEnv.showListOn();
            if (forced) portLongOkAt = 0L;
            // No `next` requirement here: takeLink itself only fires for the episode a Next
            // expected (pill, end of file, external binge), exactly as on Classic.
            if (PortGate.shouldArm(on, show, forced, returned, keyCancelled)) {
                // Next episode prepared while the last one played: start it now, before any addon answers.
                final String link = NextPrep.takeLink(appContext(), id);
                if (link.length() > 0) {
                    portDoneId = id;
                    portPickedId = id;
                    Log.i(TAG, "pick(prepared) " + id);
                    final String fid = id;
                    final Object page = selected;
                    PhoneOverlay.afterOutgoingGone(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                boolean opened = false;
                                try {
                                    opened = portEnv.open(link);
                                } catch (Throwable ignored) {
                                    // Falls through to arming below.
                                }
                                if (opened) {
                                    Log.i(TAG, "open prepared");
                                    return;
                                }
                                // As on Classic (a failed navigation falls through): arm normal
                                // auto-pick again, unless the page or the player moved on.
                                boolean again;
                                synchronized (PORT_LOCK) {
                                    again = fid.equals(portId) && fid.equals(portDoneId)
                                            && !(portPlayerLoaded && fid.equals(portPlayerId));
                                    if (again) {
                                        portDoneId = "";
                                        portPickedId = "";
                                    }
                                }
                                Log.i(TAG, "open prepared failed" + (again ? ": arming auto-pick" : ": stream list stays"));
                                if (again) portOnStreamsPage(page);
                            } catch (Throwable ignored) {
                                // Stream list stays.
                            }
                        }
                    });
                    return;
                }
            }
            if (!PortGate.shouldArm(on, show, forced, returned, keyCancelled)) {
                if (on && !show) Log.i(TAG, "skip " + id + (keyCancelled ? " (key pressed)" : returned ? " (returned from player)" : " (long-press: stream list)"));
                if (keyCancelled) portDoneId = id;
                sp193Reset();
                return;
            }
            portArmed = true;
            portArmedAt = now;
            portLast = null;
            portAliasFor = "";
            int gen = ++portGen;
            Log.i(TAG, "arm " + id + (next ? " (next episode)" : ""));
            postEvaluate(gen, WAIT_MS + 50L);
            postEvaluate(gen, WAIT_NOCACHE_MS + 50L);
            final android.app.Activity watched = portActivity == null ? null : portActivity.get();
            MAIN.post(new Runnable() {
                @Override
                public void run() {
                    PortWatch.install(watched);
                }
            });
        }
    }

    /** Ranks the latest streams and starts the best one when the wait rules allow it. Main thread. */
    static void portEvaluate(int gen) {
        Runnable due = portVetFallback; // a check still running at its 6 s bound: commit (re-checked under the lock)
        if (gen == portVetGen && gen == portGen && due != null && portEnv.now() - portVetAt >= PORT_VET_MAX_MS) {
            due.run();
            return;
        }
        synchronized (PORT_LOCK) {
            try {
                if (!portArmed || gen != portGen || gen == portVetGen) return;
                String id = portId;
                long elapsed = portEnv.now() - portArmedAt;
                if (!portEnv.autoPickOn() || portEnv.showListOn()) {
                    portCancel("setting changed");
                    return;
                }
                if (elapsed > PortGate.PENDING_MAX_MS) {
                    portCancel("expired");
                    return;
                }
                PortSnapshot snap = portLast;
                if (snap == null || snap.streams.isEmpty()) return;
                int snapYear = snapYearOf(snap.metaName, snap.videos, id);
                sWant = new Want(snapYear, null);
                sWantKey = normKey(snap.metaName);
                List<StreamRanker.Stream> candidates = portCandidates(snap.streams, snap.metaName, snap.addonNames);
                if (candidates.isEmpty()) return;
                int[] req = StreamRanker.requestOf(id);
                int absEp = req[0] < 2 ? 0 : StreamRanker.absoluteEpisode(req[0], req[1], seasonCountsOf(snap.videos));
                List<StreamRanker.Ranked> ranked = StreamRanker.rank(candidates, isMovieId(id), req[0], req[1], absEp,
                        DecodeLimit.DEFAULT, snapYear, null, profileAudioLang(), snap.metaName);
                ranked = sp193Demote(ranked); // SP-193: this path ranks by itself
                ranked = gateTitles(ranked, snap.metaName, snapYear, isMovieId(id), req[0], req[1], absEp);
                if (ranked.isEmpty()) {
                    if (snap.total > 0 && snap.loading == 0) logTop(ranked);
                    return;
                }
                // Chapter tie-break from the cache only (no read, no wait on this path).
                List<StreamRanker.Ranked> tie = chapterTie(id, ranked, absEp);
                if (tie.size() > 1) {
                    int c = ChapterPick.cachedChoice(tie, new ChapterPick.PrefsStore(appContext()));
                    if (c > 0) ranked = ChapterPick.promote(ranked, tie.get(c));
                }
                boolean anyCached = false;
                boolean anyUsable = false;
                boolean onlyCached = IntroSkipPrefs.isOnlyCachedList(appContext());
                for (StreamRanker.Ranked r : ranked) {
                    anyCached |= r.meta.cached;
                    anyUsable |= StreamRanker.backgroundUsable(r.meta, onlyCached);
                }
                boolean complete = snap.total > 0 && snap.loading == 0;
                complete = Gate.completeForPick(complete, anyUsable, elapsed, anyCached);
                if (!PortGate.shouldPickNowFast(true, false, false, portEnv.windowFocused(), elapsed, anyCached, complete)) return;
                // PK-01 #5: the Fragment path's wrong-cut veto (runtimeGate) on RANK_EXEC, never on this thread. Timers
                // and updates of this page wait for it (new gen); a key, touch, setting or new page still cancels.
                final int g = portVetGen = ++portGen;
                final String vid = id;
                final PortSnapshot vs = snap;
                final List<StreamRanker.Ranked> vr = ranked;
                final boolean oc = onlyCached, vc = complete;
                final long ve = elapsed;
                // No answer within 6 s: lengths count as unknown and the unchecked top row goes on, as on the main line.
                portVetAt = portEnv.now();
                portVetFallback = new Runnable() {
                    @Override
                    public void run() {
                        portCommit(g, vid, vs, vr, vc, ve);
                    }
                };
                postEvaluate(g, PORT_VET_MAX_MS);
                portGateExec.execute(new Runnable() {
                    @Override
                    public void run() {
                        if (g != portGen) return; // cancelled before it started: no length request
                        int k;
                        try { k = NextPrep.runtimeGate(vid, NextPrepCore.metaIdOf(vid), vr, 0, oc); } catch (Throwable t) { k = 0; }
                        final List<StreamRanker.Ranked> kept = k < 0 ? null : rotated(vr, k);
                        portMainExec.execute(new Runnable() {
                            @Override
                            public void run() {
                                portCommit(g, vid, vs, kept, vc, ve);
                            }
                        });
                    }
                });
            } catch (Throwable ignored) {
                // Stream list stays.
            }
        }
    }

    static java.util.concurrent.Executor portGateExec = RANK_EXEC, portMainExec = new java.util.concurrent.Executor() {
        @Override
        public void execute(Runnable r) {
            MAIN.post(r);
        }
    };
    private static volatile int portVetGen = -1;
    static final long PORT_VET_MAX_MS = 6000L;
    private static volatile Runnable portVetFallback; // the check's unchecked main-line pick, due 6 s after portVetAt
    private static volatile long portVetAt;

    /** Main thread, after the runtime check: opens the kept winner; a unanimous veto (null) leaves the list. */
    static void portCommit(int gen, String id, PortSnapshot snap, List<StreamRanker.Ranked> ranked, boolean complete,
                           long elapsed) {
        String link;
        synchronized (PORT_LOCK) {
            try {
                if (!portArmed || gen != portGen || !id.equals(portId)) return;
                if (!portEnv.windowFocused()) { // left the app during the check: drop it; a later update may pick
                    portGen++;
                    portVetGen = -1;
                    return;
                }
                if (ranked == null || ranked.isEmpty()) {
                    portArmed = false;
                    portGen++;
                    portDoneId = id;
                    Log.i(TAG, "skip " + id + " (runtime veto): stream list stays");
                    sp193Reset();
                    return;
                }
                Object best = streamFor(snap.streams, ranked.get(0).stream);
                link = best == null ? "" : portPlayerLink(best);
                portArmed = false;
                portGen++;
                portDoneId = id;
                if (link.length() == 0) {
                    Log.i(TAG, "no player link for " + id + ": stream list stays");
                    return;
                }
                portPickedId = id;
                Log.i(TAG, pickLogLine(0, id, ranked.get(0).stream, complete, elapsed));
                PlaybackDiary.ev("pick", "vid", id, "port", true, "n", ranked.size(), "why", ranked.get(0).reason);
                logTop(ranked);
                prewarmPick(id, ranked);
                notePk15Pick(id, ranked, snap.streams);
            } catch (Throwable ignored) {
                return;
            }
        }
        boolean opened = false;
        try {
            opened = portEnv.open(link);
            Log.i(TAG, opened ? "open " + link : "open failed: stream list stays");
        } catch (Throwable ignored) {
            // Stream list stays.
        }
        if (!opened) sp193Reset();
    }

    /** One streams page of the MetaDetails model: ready streams of all addons plus load progress. */
    static final class PortSnapshot {
        final String streamId, streamType, metaName, metaType;
        final List<Object> streams;
        final int total, loading;
        /** Addon title of each entry of streams (same index; "" when unknown) and the meta's videos (season counts). */
        final List<String> addonNames;
        final Object videos;

        PortSnapshot(String streamId, String streamType, String metaName, String metaType, List<Object> streams,
                     int total, int loading) {
            this(streamId, streamType, metaName, metaType, streams, total, loading, null, null);
        }

        PortSnapshot(String streamId, String streamType, String metaName, String metaType, List<Object> streams,
                     int total, int loading, List<String> addonNames, Object videos) {
            this.addonNames = addonNames;
            this.videos = videos;
            this.streamId = streamId;
            this.streamType = streamType;
            this.metaName = metaName;
            this.metaType = metaType;
            this.streams = streams;
            this.total = total;
            this.loading = loading;
        }
    }

    /** The model's open streams page; null when no stream path is selected. */
    static PortSnapshot portSnapshot(Object model) {
        try {
            Object selected = model == null ? null : call(model, "getSelected");
            Object streamPath = selected == null ? null : call(selected, "getStreamPath");
            if (streamPath == null) return null;
            Object metaItem = call(model, "getMetaItem");
            Object meta = metaItem == null ? null : call(metaItem, "getReady");
            List<Object> all = new ArrayList<Object>();
            List<String> addons = new ArrayList<String>();
            int total = 0, loading = 0;
            List<Object> loadables = list(call(model, "getStreams"));
            for (Object loadable : loadables == null ? new ArrayList<Object>() : loadables) {
                if (loadable == null) continue;
                total++;
                if (call(loadable, "getLoading") != null) loading++;
                Object ready = call(loadable, "getReady");
                List<Object> streams = ready == null ? null : list(call(ready, "getStreams"));
                if (streams == null) continue;
                String addon = str(call(loadable, "getTitle"));
                for (Object s : streams) {
                    if (s == null) continue;
                    all.add(s);
                    addons.add(addon);
                }
            }
            return new PortSnapshot(str(call(streamPath, "getId")), str(call(streamPath, "getType")),
                    meta == null ? "" : str(call(meta, "getName")), meta == null ? "" : str(call(meta, "getType")),
                    all, total, loading, addons, meta == null ? null : call(meta, "getVideos"));
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** A plain URL stream: no browser link, YouTube, web frame or addon warning card. */
    static boolean isPlayablePort(Object stream) {
        try {
            if (stream == null || call(stream, "getUrl") == null) return false;
            if (call(stream, "getExternal") != null || call(stream, "getYouTube") != null
                    || call(stream, "getPlayerFrame") != null) {
                return false;
            }
            String desc = str(call(stream, "getDescription"));
            return !str(call(stream, "getName")).contains("⚠") && !desc.contains("⚠") && !desc.contains("⛔");
        } catch (Throwable ignored) {
            return false;
        }
    }

    static List<StreamRanker.Stream> portCandidates(List<Object> streams, String metaName) {
        return portCandidates(streams, metaName, null);
    }

    /** addonNames: addon title per entry of streams (same index), or null. */
    static List<StreamRanker.Stream> portCandidates(List<Object> streams, String metaName, List<String> addonNames) {
        List<StreamRanker.Stream> out = new ArrayList<StreamRanker.Stream>();
        List<Object> source = streams == null ? new ArrayList<Object>() : streams;
        List<String> aliases = aliasesFor(metaName);
        List<String> nativeAliases = nativeAliasesFor(metaName);
        int wy = wantedYearFor(metaName);
        StreamRanker.TitleMatcher matcher = new StreamRanker.TitleMatcher(aliases, StreamRanker.gatedMains(metaName),
                nativeAliases, metaName, wy, java.util.Collections.<String>emptyList());
        String memoPrefix = metaName + "\u0001" + aliases + "\u0001" + nativeAliases + "\u0001" + wy + "\u0001";
        for (int i = 0; i < source.size(); i++) {
            Object s = source.get(i);
            if (s == null || !isPlayablePort(s)) continue;
            try {
                String name = str(call(s, "getName"));
                String title = descriptionOf(s);
                String fileName = fileNameOf(s);
                if (!rowMatches(matcher, memoPrefix, name, title, fileName, metaName)) continue;
                String addon = addonNames != null && i < addonNames.size() ? addonNames.get(i) : "";
                out.add(new StreamRanker.Stream(name, title, str(call(call(s, "getUrl"), "getUrl")), addon, fileName));
            } catch (Throwable ignored) {
                // Skip unusable entries.
            }
        }
        return out;
    }

    /** The stream's own player deep link (stremio:///player/...); "" when it has none. */
    static String portPlayerLink(Object stream) {
        if (stream instanceof String) return (String) stream; // a twin row's link (ALT-1)
        try {
            Object links = stream == null ? null : call(stream, "getDeepLinks");
            String link = links == null ? "" : str(call(links, "getPlayer")).trim();
            return link.toLowerCase(java.util.Locale.US).startsWith("stremio:") ? link : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    /** Pure decisions of the Compose path (no android classes), unit tested standalone. */
    static final class PortGate {
        static final long RETURN_WINDOW_MS = 4000L;
        static final long PENDING_MAX_MS = 45000L;

        private PortGate() {
        }

        /**
         * True when this streams page replays after the player: the same video is still loaded in the player
         * or ended moments ago, or an external player just returned for it. A page the app opened itself as
         * the next episode is always fresh.
         */
        static boolean returnedFromPlayer(String id, String lastPlayerId, boolean playerLoaded,
                                          long sinceLastPlayerEndMs, boolean externalReturnedRecently,
                                          boolean expectedNext) {
            if (expectedNext) return false;
            if (externalReturnedRecently) return true;
            if (id == null || id.length() == 0 || !id.equals(lastPlayerId)) return false;
            return playerLoaded || (sinceLastPlayerEndMs >= 0 && sinceLastPlayerEndMs < RETURN_WINDOW_MS);
        }

        static boolean shouldArm(boolean autoPickOn, boolean showListOn, boolean forced, boolean returned,
                                 boolean keyCancelled) {
            return autoPickOn && !showListOn && !forced && !returned && !keyCancelled;
        }

        static boolean shouldPickNow(boolean armed, boolean cancelled, boolean playerStartedSinceArm,
                                     boolean windowFocused, long elapsedMs, boolean anyCached) {
            if (!armed || cancelled || playerStartedSinceArm || !windowFocused || elapsedMs > PENDING_MAX_MS) {
                return false;
            }
            return Gate.shouldAutoPick(false, false, false, elapsedMs, anyCached);
        }

        /** As above; a complete list (every addon answered) may be picked after the short dwell. */
        static boolean shouldPickNow(boolean armed, boolean cancelled, boolean playerStartedSinceArm,
                                     boolean windowFocused, long elapsedMs, boolean anyCached, boolean listComplete) {
            if (!armed || cancelled || playerStartedSinceArm || !windowFocused || elapsedMs > PENDING_MAX_MS) {
                return false;
            }
            return Gate.shouldAutoPick(false, false, false, elapsedMs, anyCached, listComplete);
        }

        /** As above for the Compose page: a complete list is picked after the short floor, not the long dwell. */
        static boolean shouldPickNowFast(boolean armed, boolean cancelled, boolean playerStartedSinceArm,
                                         boolean windowFocused, long elapsedMs, boolean anyCached, boolean listComplete) {
            if (!armed || cancelled || playerStartedSinceArm || !windowFocused || elapsedMs > PENDING_MAX_MS) {
                return false;
            }
            return Gate.shouldAutoPickCompleteFast(false, false, false, elapsedMs, anyCached, listComplete);
        }

        /** A held OK key just before the page opened keeps the stream list (the 1.6.12 long-press). */
        static boolean isForcedList(long nowMs, long lastLongOkAtMs) {
            return lastLongOkAtMs > 0L && nowMs - lastLongOkAtMs >= 0L && nowMs - lastLongOkAtMs <= 2500L;
        }

        /** Any key after the page opened means the user is browsing; volume, power and home do not count. */
        static boolean interactionCancels(int keyCode, long eventTimeMs, long armedAtMs) {
            if (keyCode == 24 || keyCode == 25 || keyCode == 164 || keyCode == 26 || keyCode == 3) return false;
            return eventTimeMs >= armedAtMs;
        }
    }

    /** The real device: prefs, window focus, launch through the app's own navigation. */
    private static final class RealEnv implements PortEnv {
        @Override
        public long now() {
            return android.os.SystemClock.uptimeMillis();
        }

        @Override
        public boolean autoPickOn() {
            return IntroSkipPrefs.isAutoPickEnabled(appContext());
        }

        @Override
        public boolean showListOn() {
            return IntroSkipPrefs.isShowListEnabled(appContext());
        }

        @Override
        public boolean windowFocused() {
            android.app.Activity a = portActivity == null ? null : portActivity.get();
            return a != null && !a.isFinishing() && a.hasWindowFocus();
        }

        @Override
        public boolean externalReturned(String videoId) {
            return app.tikkamasalla.stremio.progress.ExternalProgress.returnedRecently(videoId);
        }

        @Override
        public boolean open(String link) {
            android.app.Activity a = portActivity == null ? null : portActivity.get();
            android.net.Uri uri = android.net.Uri.parse(link);
            android.content.Context context = a != null && !a.isFinishing() ? a : appContext();
            if (context == null) return false;
            if (context == a && viaNavController(a, uri)) {
                Log.i(TAG, "launch via nav controller");
                return true;
            }
            try {
                android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_VIEW, uri);
                intent.setPackage(context.getPackageName());
                if (context != a) intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
                Log.i(TAG, "launch via intent");
                return true;
            } catch (Throwable t) {
                Log.w(TAG, "launch failed", t);
                return false;
            }
        }

        /**
         * The stock stream click calls NavController.navigate(Uri) on the controller the nav host tags on its
         * view, so Back from the player lands on the streams page. Found by shape (the class is obfuscated);
         * null or ambiguous means the caller falls back to an intent.
         */
        private static boolean viaNavController(android.app.Activity a, android.net.Uri uri) {
            try {
                int tag = a.getResources().getIdentifier("nav_controller_view_tag", "id", a.getPackageName());
                Object controller = tag == 0 ? null : findTagged(a.getWindow().getDecorView(), tag, 0);
                if (controller == null) return false;
                Method target = null;
                for (Method m : controller.getClass().getMethods()) {
                    Class<?>[] p = m.getParameterTypes();
                    if (p.length == 1 && p[0] == android.net.Uri.class && m.getReturnType() == void.class) {
                        if (target != null) return false;
                        target = m;
                    }
                }
                if (target == null) return false;
                target.invoke(controller, uri);
                return true;
            } catch (Throwable ignored) {
                return false;
            }
        }

        private static Object findTagged(android.view.View view, int tag, int depth) {
            Object found = view.getTag(tag);
            if (found != null || depth > 8 || !(view instanceof android.view.ViewGroup)) return found;
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount() && found == null; i++) {
                found = findTagged(group.getChildAt(i), tag, depth + 1);
            }
            return found;
        }
    }

    /** Window.Callback proxy that reports key-down and touch-down to the pending pick; everything is forwarded. */
    private static final class PortWatch implements java.lang.reflect.InvocationHandler {
        private final android.view.Window.Callback inner;

        private PortWatch(android.view.Window.Callback inner) {
            this.inner = inner;
        }

        static void install(android.app.Activity a) {
            try {
                android.view.Window.Callback current = a == null ? null : a.getWindow().getCallback();
                if (current == null || (java.lang.reflect.Proxy.isProxyClass(current.getClass())
                        && java.lang.reflect.Proxy.getInvocationHandler(current) instanceof PortWatch)) {
                    return;
                }
                a.getWindow().setCallback((android.view.Window.Callback) java.lang.reflect.Proxy.newProxyInstance(
                        android.view.Window.Callback.class.getClassLoader(),
                        new Class<?>[] {android.view.Window.Callback.class}, new PortWatch(current)));
            } catch (Throwable ignored) {
                // No watcher: the settings and the dispatch signals still apply.
            }
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            try {
                Object arg = args != null && args.length == 1 ? args[0] : null;
                if (arg instanceof android.view.KeyEvent && "dispatchKeyEvent".equals(method.getName())) {
                    android.view.KeyEvent e = (android.view.KeyEvent) arg;
                    if (e.getAction() == android.view.KeyEvent.ACTION_DOWN) {
                        noteWindowKey(e.getKeyCode(), e.getEventTime());
                        portKey(e.getKeyCode(), e.getRepeatCount(), e.isLongPress(), e.getEventTime());
                    }
                } else if (arg instanceof android.view.MotionEvent && "dispatchTouchEvent".equals(method.getName())
                        && ((android.view.MotionEvent) arg).getActionMasked() == android.view.MotionEvent.ACTION_DOWN) {
                    noteWindowKey(0, ((android.view.MotionEvent) arg).getEventTime());
                    portTouch(((android.view.MotionEvent) arg).getEventTime());
                }
            } catch (Throwable ignored) {
                // Watching must never break input.
            }
            try {
                return method.invoke(inner, args);
            } catch (java.lang.reflect.InvocationTargetException e) {
                throw e.getCause() != null ? e.getCause() : e;
            }
        }
    }
}
