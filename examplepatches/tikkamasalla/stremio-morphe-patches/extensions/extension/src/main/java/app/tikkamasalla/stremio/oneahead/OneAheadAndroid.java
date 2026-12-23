package app.tikkamasalla.stremio.oneahead;

import app.tikkamasalla.stremio.oneahead.demux.AacCore;
import app.tikkamasalla.stremio.oneahead.demux.AppFfmpegDecoder;
import app.tikkamasalla.stremio.oneahead.demux.AudioDecoder;
import app.tikkamasalla.stremio.oneahead.demux.DemuxLog;
import app.tikkamasalla.stremio.oneahead.demux.HttpRangeSource;
import app.tikkamasalla.stremio.oneahead.demux.MediaCodecAudioDecoder;
import app.tikkamasalla.stremio.oneahead.demux.SoftwareDecoders;

/** The thin Android adapter: thread priority and the decoder factory. All logic stays plain Java. */
public final class OneAheadAndroid {
    private static volatile String buildGuardSuffix = "";
    private static volatile boolean buildContextAttempted;

    private OneAheadAndroid() {}

    /**
     * SP-110c: records the installed build's crash-guard suffix once per process so main-process readers
     * (ThemeLivePrelisten, ThemeLiveStage, sp188Prewarm) use a build-keyed ffmpeg-guard-<hash>
     * directory instead of a stale unkeyed ffmpeg-guard folder from an older install.
     */
    public static void noteBuildContext(android.content.Context ctx) {
        if (ctx == null || buildContextAttempted || !buildGuardSuffix.isEmpty()) return;
        synchronized (OneAheadAndroid.class) {
            if (buildContextAttempted || !buildGuardSuffix.isEmpty()) return;
            try {
                String bid = app.tikkamasalla.stremio.creditstext.CreditsTextCrashGuard.buildId(ctx);
                if (bid != null && !bid.isEmpty()) {
                    buildGuardSuffix = "-" + Integer.toHexString(bid.hashCode());
                }
            } catch (Throwable ignored) {
            } finally {
                buildContextAttempted = true;
            }
        }
    }

    /** SP-110c: the per-codec FFmpeg crash-guard directory under storeDir. */
    public static java.io.File guardDir(java.io.File storeDir) {
        return storeDir == null ? null : new java.io.File(storeDir, "ffmpeg-guard" + buildGuardSuffix);
    }

    /** SP-110c: notes the build context and configures SoftwareDecoders with the build-keyed guard dir. */
    public static java.io.File configureGuardDir(android.content.Context ctx, java.io.File storeDir) {
        noteBuildContext(ctx);
        java.io.File dir = guardDir(storeDir);
        if (dir != null) SoftwareDecoders.setGuardDir(dir);
        return dir;
    }

    static void setBuildIdForTest(String buildId) {
        boolean has = buildId != null && !buildId.isEmpty();
        buildContextAttempted = has;
        buildGuardSuffix = has ? "-" + Integer.toHexString(buildId.hashCode()) : "";
    }

    /** Call once on the runner thread: background priority, below the player's threads. */
    public static void lowerPriority() { MediaCodecAudioDecoder.lowerThreadPriority(); }

    /** SP-363: this thread's next second or two of computing is what a jump waits for: out of the background group (TV 12-22: 7 s there). */
    static void jumpWaits() { android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_DEFAULT); }

    /** Software decoders only: a hardware Dolby decoder the player may be using is never contended. */
    public static AudioDecoder.Factory decoders(DemuxLog log) {
        return new SoftwareDecoders(new MediaCodecAudioDecoder.Factory(false), new AppFfmpegDecoder.Factory(log));
    }

    /**
     * SP-104: the same decoders for the detector's own reads, where the job's FFmpeg decodes an
     * HE-AAC track core-only (see {@link AacCore}): about a quarter of the decode work, the same
     * sound below 3.5 kHz, the same times. The detector listens to 80-1500 Hz. Every other reader
     * (theme matching, chapter borrowing, the listener) keeps {@link #decoders} and the full decode.
     */
    public static AudioDecoder.Factory detectorDecoders(DemuxLog log) {
        return new SoftwareDecoders(new MediaCodecAudioDecoder.Factory(false), new AppFfmpegDecoder.Factory(log, AacCore.ENABLED));
    }

    /** One paced connection per file. The URL is used here and never logged or stored. */
    public static HttpRangeSource source(String url, app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard guard,
                                         app.tikkamasalla.stremio.oneahead.demux.ByteBudget budget) {
        return source(url, guard, budget, OneAheadPlanner.PACE_INTERNAL_BPS);
    }

    /** One paced connection per file at an explicit rate (external players get the slower pace). */
    public static HttpRangeSource source(String url, app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard guard,
                                         app.tikkamasalla.stremio.oneahead.demux.ByteBudget budget, long paceBps) {
        return new HttpRangeSource(url, guard, budget, paceBps, null, "Stremio");
    }
}
