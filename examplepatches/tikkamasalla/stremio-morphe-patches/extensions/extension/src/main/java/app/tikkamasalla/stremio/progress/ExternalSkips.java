package app.tikkamasalla.stremio.progress;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import app.tikkamasalla.stremio.introskip.IntroSkipPrefs;
import app.tikkamasalla.stremio.introskip.TestSources;
import app.tikkamasalla.stremio.oneahead.OneAheadShow;
import app.tikkamasalla.stremio.oneahead.OneAheadTrigger;

/**
 * VIMU-1: the box's own detection while Vimu plays an episode. Vimu cannot read Stremio's results, so one thread per
 * launch does what the internal player's poll does: it sends the stored ranges of the playing file when they appear or
 * change (a broadcast to Vimu's package that names the launch) and starts the playing episode's search when no player
 * of ours did. It runs only while Vimu's journal says that this launch plays. Fail soft: Vimu plays on without it.
 */
final class ExternalSkips {
    private static final String TAG = "ExtProgress";
    static final long TICK_MS = 2_000L;
    /** Vimu may be starting or paused when a send goes out, so the ranges are repeated; it ignores what it has. */
    static final long REPEAT_MS = 10_000L;
    private static final long PROBE_RETRY_MS = 30_000L;
    private static final int PROBE_TRIES = 3;

    private ExternalSkips() {
    }

    /** Something Vimu does not have from the launch, sent now or again after {@link #REPEAT_MS}. Pure. */
    static boolean sendDue(String attached, String text, long sentAt, long now) {
        return text != null && !text.equals(attached) && (sentAt == 0L || now - sentAt >= REPEAT_MS);
    }

    /**
     * What Vimu is to have after a look at the store: {@code found} when it holds something, or when it now holds no
     * range and one was handed over ({@code had}): the correction. Else {@code had} stays (nothing known takes nothing
     * back, like the internal player's fetch). {@code mode}: the test setting's filter. Pure.
     */
    static String next(String had, String found, String mode) {
        if (found == null) return had;
        String kept = TestSources.filterHandoff(mode, found);
        if (kept == null) kept = OneAheadShow.withoutRanges(found);
        return "none".equals(OneAheadShow.rangesOf(kept)) && "none".equals(OneAheadShow.rangesOf(had)) ? had : kept;
    }

    static void start(final Context ctx, final int gen, final String launchId, final String target, final String vid,
                      final String url, final String[] loadArgs, final String attached) {
        if (vid == null || vid.indexOf(':') < 0 || !IntroSkipPrefs.isEnabled(ctx)) return;
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    follow(ctx, gen, launchId, target, vid, url, loadArgs, attached);
                } catch (Throwable error) {
                    Log.w(TAG, "external skips " + error.getClass().getSimpleName());
                }
            }
        }, "ExtSkips");
        thread.setDaemon(true);
        thread.start();
    }

    private static void follow(Context ctx, int gen, String launchId, String target, String vid, String url,
                               String[] loadArgs, String attached) throws InterruptedException {
        String text = attached;
        long[] id = null;
        long sentAt = 0L, probedAt = 0L;
        int probes = 0;
        while (true) {
            Thread.sleep(TICK_MS);
            if (!ExternalProgress.sessionOpen(gen)) return;
            JournalPolicy.Row row = JournalClient.query(ctx);
            if (JournalPolicy.reject(row, launchId, 0L) != null) continue; // Vimu does not play this launch yet
            long now = System.currentTimeMillis();
            if (OneAheadTrigger.hasResultFile(ctx, vid)) { // two small files: read each time, so no correction is missed
                if (id == null) id = OneAheadTrigger.playingIdentity(vid, url);
                if (id == null && probes < PROBE_TRIES && now - probedAt >= PROBE_RETRY_MS) {
                    probes++;
                    probedAt = now;
                    id = OneAheadTrigger.probeIdentity(ctx, url);
                    if (id != null) OneAheadTrigger.notePlayingIdentity(vid, url, id[0], id[1]);
                }
                if (id != null) {
                    String hand = next(text, OneAheadTrigger.storedHandoff(ctx, vid, url, id, row.durationMs / 1000.0),
                            IntroSkipPrefs.testSources(ctx));
                    if (hand != null && !hand.equals(text)) {
                        text = hand;
                        sentAt = 0L;
                        Log.i(TAG, "one-ahead push vid=" + vid + " pos=" + row.positionMs + " ranges=" + OneAheadShow.rangesOf(text));
                    }
                }
            }
            if (sendDue(attached, text, sentAt, now)) {
                sentAt = now;
                attached = null; // from here on Vimu may hold something else than the launch's ranges: always repeat
                ctx.sendBroadcast(new Intent(OneAheadShow.PUSH_ACTION).setPackage(target)
                        .putExtra(OneAheadShow.LAUNCH_ID, launchId).putExtra(OneAheadShow.EXTRA, text));
            }
            if (OneAheadTrigger.playingWorkDue(ctx, vid)) {
                search(ctx, gen, vid, url, loadArgs, row, OneAheadShow.rangesOf(text).contains("credits"));
            }
        }
    }

    /** The internal player's own poll call; on the main thread like there. The trigger's gates decide and latch. */
    private static void search(final Context ctx, final int gen, final String vid, final String url,
                               final String[] loadArgs, final JournalPolicy.Row row, final boolean credits) {
        final String streams = loadArgs == null || loadArgs[1] == null ? "" : loadArgs[1];
        final String meta = loadArgs == null || loadArgs[2] == null ? "" : loadArgs[2];
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                if (!ExternalProgress.sessionOpen(gen)) return;
                OneAheadTrigger.onPlayingTick(ctx, vid, true, url, row.positionMs / 1000.0, row.durationMs / 1000.0,
                        credits, OneAheadTrigger.hasTextResultFile(ctx, vid), streams, meta);
            }
        });
    }
}
