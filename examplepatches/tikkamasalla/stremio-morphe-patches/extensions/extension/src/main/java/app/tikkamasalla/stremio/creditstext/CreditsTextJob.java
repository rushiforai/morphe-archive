package app.tikkamasalla.stremio.creditstext;

import app.tikkamasalla.stremio.oneahead.OneAheadPlanner;
import app.tikkamasalla.stremio.oneahead.OneAheadRunner;
import app.tikkamasalla.stremio.oneahead.demux.ByteBudget;
import app.tikkamasalla.stremio.oneahead.demux.DemuxLog;
import app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard;

import java.io.File;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

/**
 * Android side of the runner's text scan: the target URL, models dir, pace and session start
 * captured from the job, then one DemuxVideoEyes scan per run. Device-only (MediaCodec + ORT);
 * PC tests use fakes and never load this class.
 */
public final class CreditsTextJob implements OneAheadRunner.TextScan {
    /**
     * The player session start as the worker knows it right now. The job captures a value when it
     * starts, but the player state reaches the worker once a second, so a session that began (or
     * restarted) after the job started is only visible through this.
     */
    public interface SessionClock {
        long startMs();
    }

    private final String url;
    private final File modelsDir;
    private final android.content.Context appCtx;
    private final boolean enabled;
    private final long pace;
    private final long sessionStartMs;
    private final SessionClock live;
    private File resolvedDir;
    private boolean lookedUp;
    private String recWhy = "missing";
    private volatile boolean safeMode;

    private CreditsTextJob(String url, File modelsDir, android.content.Context appCtx, boolean enabled,
                           long pace, long sessionStartMs, SessionClock live) {
        this.url = url;
        this.live = live;
        this.modelsDir = modelsDir;
        this.appCtx = appCtx;
        this.enabled = enabled;
        this.pace = pace;
        this.sessionStartMs = sessionStartMs;
    }

    public static OneAheadRunner.TextScan forJob(String url, File filesDir, boolean enabled,
                                                long pace, long sessionStartMs) {
        return new CreditsTextJob(url, new File(filesDir, CreditsModels.DIR), null, enabled, pace,
                sessionStartMs, null);
    }

    public static OneAheadRunner.TextScan forJob(String url, File filesDir,
                                                android.content.Context appCtx, boolean enabled,
                                                long pace, long sessionStartMs) {
        return forJob(url, filesDir, appCtx, enabled, pace, sessionStartMs, null);
    }

    public static OneAheadRunner.TextScan forJob(String url, File filesDir,
                                                android.content.Context appCtx, boolean enabled,
                                                long pace, long sessionStartMs, SessionClock live) {
        android.content.Context c = null;
        try {
            c = appCtx == null ? null : appCtx.getApplicationContext();
        } catch (Throwable ignored) {
        }
        return new CreditsTextJob(url, new File(filesDir, CreditsModels.DIR), c, enabled, pace,
                sessionStartMs, live);
    }

    @Override
    public boolean enabled() {
        return enabled;
    }

    @Override
    public String buildId() {
        return CreditsTextCrashGuard.buildId(appCtx);
    }

    @Override
    public void setSafeMode(boolean on) {
        safeMode = on;
    }

    @Override
    public boolean modelsReady() {
        try {
            File dir = resolvedDir();
            return dir != null && CreditsModels.ready(dir) && CreditsModels.readyNative(dir);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * One source selection per job: internal when complete and verified, else copy the
     * verified app-specific external set into internal once (natives must load from
     * internal storage), else null. Logs the src/bad/rec lines once.
     */
    private synchronized File resolvedDir() {
        if (!lookedUp) {
            lookedUp = true;
            try {
                File extRoot = null;
                try {
                    if (appCtx != null) {
                        File ext = appCtx.getExternalFilesDir(null);
                        if (ext != null) {
                            extRoot = new File(ext, CreditsModels.DIR);
                        }
                    }
                } catch (Throwable ignored) {
                    extRoot = null;
                }
                CreditsModels.Selection sel = CreditsModels.ensureModels(modelsDir, extRoot);
                recWhy = sel.recWhy;
                try {
                    android.util.Log.i("credits-text",
                            CreditsModels.srcLine(sel.src, sel.files, sel.bytes));
                    for (CreditsModels.Bad b : sel.bad) {
                        android.util.Log.i("credits-text",
                                CreditsModels.badLine(b.name, b.why));
                    }
                    if (!sel.rec.isEmpty()) {
                        android.util.Log.i("credits-text", CreditsModels.recLine(sel.rec));
                    }
                } catch (Throwable ignored) {
                    // Logging only.
                }
                if (!"missing".equals(sel.src)) {
                    resolvedDir = modelsDir;
                }
            } catch (Throwable ignored) {
                resolvedDir = null;
            }
        }
        return resolvedDir;
    }

    @Override
    public long sessionStartMs() {
        // The live value wins when the worker knows one (0 = no session known); the value the
        // job started with is the fallback.
        try {
            long s = live == null ? 0L : live.startMs();
            if (s > 0L) return s;
        } catch (Throwable ignored) {
            // Fall back to the captured start.
        }
        return sessionStartMs;
    }

    @Override
    public long[] deviceMemory() {
        try {
            if (appCtx == null) return null;
            android.app.ActivityManager am = (android.app.ActivityManager)
                    appCtx.getSystemService(android.content.Context.ACTIVITY_SERVICE);
            if (am == null) return null;
            android.app.ActivityManager.MemoryInfo mi = new android.app.ActivityManager.MemoryInfo();
            am.getMemoryInfo(mi);
            return new long[]{mi.availMem, mi.lowMemory ? 1 : 0};
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Override
    public CreditsTextScan.Result run(OneAheadPlanner.FileRef target, boolean korean, double durationSec,
                                      ByteBudget slice, PlaybackGuard guard) throws Exception {
        if (url == null || !(url.startsWith("http://") || url.startsWith("https://"))) {
            throw new java.io.IOException("no target url");
        }
        // The process ABI's native pair first (verified): the ORT sessions need it.
        // Always the resolved internal dir: natives cannot load from external storage.
        File dir = resolvedDir();
        if (dir == null) {
            throw new java.io.IOException("no verified models");
        }
        CreditsModels.loadNative(dir);
        final DemuxLog log = new DemuxLog() {
            @Override
            public void log(String message) {
                try {
                    android.util.Log.i("credits-text", message);
                } catch (Throwable ignored) {
                    // Logging only.
                }
            }
        };
        log.log(CreditsModels.recChLine(recWhy));
        DemuxVideoEyes eyes = DemuxVideoEyes.open(url, "Stremio", dir, slice, guard, log,
                korean, safeMode);
        try {
            eyes.setMemoryProbe(new DemuxVideoEyes.MemoryProbe() {
                @Override
                public long[] deviceMemory() {
                    return CreditsTextJob.this.deviceMemory();
                }
            });
            double dur = eyes.durationSec() > 0 ? eyes.durationSec() : durationSec;
            List<Double> times =
                    CreditsTextScan.pickTimes(eyes.demuxer().keyframes().fromIndex(), dur);
            Collections.sort(times, Collections.<Double>reverseOrder());
            // The whole index: the scan never asks for a time past the last keyframe and
            // snaps its preview refill to real keyframes (no cluster walks between them).
            CreditsTextScan.Limits lim = new CreditsTextScan.Limits();
            lim.keyframesAsc = new java.util.ArrayList<Double>();
            for (long us : eyes.demuxer().keyframes().fromIndex()) {
                lim.keyframesAsc.add(us / 1e6);
            }
            BitstreamProfile.Profile bp = BitstreamProfile.analyze(
                    eyes.demuxer().keyframes().fromIndexWithOffsets(), dur);
            if (bp != null) {
                log.log(BitstreamProfile.logLine(bp));
                lim.bitrateCliffSec = bp.cliffSec;
                lim.bitrateCliffEndSec = bp.cliffEndSec;
            }
            return CreditsTextScan.scan(times, dur, target.videoId,
                    new HashMap<String, Double>(), eyes, lim, log, true);
        } finally {
            try {
                eyes.close();
            } catch (Exception ignored) {
                // Best effort.
            }
        }
    }
}
