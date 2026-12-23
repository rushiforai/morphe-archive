package app.tikkamasalla.stremio.creditstext;

/**
 * Gate for the on-device text scan that runs after the audio detector. Pure Java (no Android,
 * no IO): the runner supplies measured facts, everything here is unit tested.
 *
 * <p>Gate order (first hit wins a skip line): the setting, the models, device memory, the day's
 * byte quota, cancellation. Playback manners (buffering, a session that just started or sought,
 * viewer yield) are the existing PlaybackGuard the runner already polls
 * (OneAheadTrigger.guardForJob): the scan waits while the guard pauses, exactly like the audio
 * job's awaitPlayback. The first 15 s of playback have no existing check (searched: the guard's
 * session-start recency is 3 s), so they are a new rule here on the worker-synced session start.
 */
public final class CreditsTextGate {
    private CreditsTextGate() {
    }

    /** Skip reasons for {@code credits-text skip reason=<...>}. */
    public static final String SETTING_OFF = "setting-off";
    public static final String MODELS_MISSING = "models-missing";
    public static final String LOW_MEMORY = "low-memory";
    public static final String QUOTA = "quota";
    public static final String CANCELLED = "cancelled";
    public static final String DECODER_BUSY = "decoder-busy";
    /** The scan killed its process: skipped for this item or, after repeated crashes, for the build. */
    public static final String NATIVE_CRASH = "native-crash";
    public static final String CRASHED_BEFORE = "crashed-before";
    public static final String MARKER_UNWRITABLE = "marker-unwritable";

    /** Playback younger than this waits before the scan (the governor's first window). */
    public static final long EARLY_PLAYBACK_MS =
            app.tikkamasalla.stremio.oneahead.PlaybackGovernor.FIRST_QUIET_MS;

    /**
     * Native-memory gate (reviewer E4, one place): the probe app peaked at 64 MB native for
     * the three sessions, so a 32-bit scan needs device headroom plus a ceiling on the
     * process's own native heap. 150 MB avail (~2.3x peak for decode + arena) and 192 MB
     * native-in-use (3x peak, 32-bit only; 64-bit has no ceiling here).
     */
    public static final long MIN_AVAIL_MB = 150L;
    public static final long MAX_NATIVE_MB_32 = 192L;
    static final long MB = 1024L * 1024L;

    /** Java-heap headroom under which a running scan stops (the runner's HeapGate floor). */
    public static final long MID_SCAN_HEAP_FLOOR = 32L * MB;

    /**
     * Mid-scan re-check: null when the scan may go on, else a short reason with the numbers.
     * Same device rules as the start gate plus the heap floor; unknown (-1) counts as fine.
     */
    public static String midScanReason(long heapHeadroom, boolean lowMemory, long availBytes,
                                       long nativeBytes, boolean is64Bit) {
        if (heapHeadroom >= 0 && heapHeadroom < MID_SCAN_HEAP_FLOOR) {
            return "heapMB=" + toMb(heapHeadroom);
        }
        if (!memoryOk(lowMemory, availBytes, nativeBytes, is64Bit)) {
            return "lowMem=" + lowMemory + " availMB=" + toMb(availBytes) + " nativeMB="
                    + toMb(nativeBytes);
        }
        return null;
    }

    /** MB for the skip line, -1 when unknown (PC fakes, Debug unknown). */
    public static long toMb(long bytes) {
        return bytes < 0 ? -1 : bytes / MB;
    }

    /**
     * Pure device-memory check: false when ActivityManager reports lowMemory, when avail
     * is below the floor, or (32-bit only) when the native heap already exceeds its ceiling.
     * Unknown (-1) counts as pass so PC fakes still run.
     */
    public static boolean memoryOk(boolean lowMemory, long availBytes, long nativeBytes,
                                   boolean is64Bit) {
        if (lowMemory) return false;
        if (availBytes >= 0 && availBytes < MIN_AVAIL_MB * MB) return false;
        if (!is64Bit && nativeBytes >= 0 && nativeBytes > MAX_NATIVE_MB_32 * MB) return false;
        return true;
    }

    /** True when this language tag is Korean (normalized "kor": "ko"/"kor" both hit). */
    public static boolean isKorean(String lang) {
        try {
            return "kor".equals(app.tikkamasalla.stremio.oneahead.demux.TrackChooser.normalize(lang));
        } catch (Throwable ignored) {
            if (lang == null) return false;
            String l = lang.trim().toLowerCase(java.util.Locale.ROOT);
            return "kor".equals(l) || "ko".equals(l);
        }
    }

    /** True when the decoded audio or any metadata language is Korean: keep rec_ko, else ch only. */
    public static boolean needsKorean(String audioLang, String... metaLangs) {
        if (isKorean(audioLang)) return true;
        if (metaLangs != null) {
            for (String m : metaLangs) {
                if (isKorean(m)) return true;
            }
        }
        return false;
    }

    /**
     * True while playback is still in its first 15 s. Unknown session start (0 or negative,
     * e.g. PC tests) counts as settled: the guard's own recency/buffering checks still apply.
     */
    public static boolean earlySession(long nowMs, long sessionStartMs) {
        return app.tikkamasalla.stremio.oneahead.PlaybackGovernor.inFirstWindow(nowMs, sessionStartMs);
    }

    /**
     * Null when the scan may start; otherwise the skip reason. Checks run in gate order, so a
     * single reason names the first failing gate.
     */
    public static String decide(boolean settingOn, boolean modelsReady, boolean heapOk,
                                boolean quotaOk, boolean cancelled) {
        if (!settingOn) return SETTING_OFF;
        if (!modelsReady) return MODELS_MISSING;
        if (!heapOk) return LOW_MEMORY;
        if (!quotaOk) return QUOTA;
        if (cancelled) return CANCELLED;
        return null;
    }
}
