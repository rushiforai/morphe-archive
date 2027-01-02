package app.aapam.extension.sunnxt;

import android.app.Activity;
import android.content.Context;
import android.media.AudioManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.WeakHashMap;

/**
 * Handles live ad-break detection for Sun NXT Android TV across both multi-period MPEG-DASH
 * (SCTE-35 {@code EventStream} and SSAI {@code _csmm_}/{@code slate_}/{@code crash_out_} periods)
 * and HLS manifests ({@code #EXT-X-CUE-OUT}/SCTE-35).
 *
 * <ul>
 *   <li><b>Auto-skip</b> ({@link #isAutoSkipEnabled()}): when watching behind live in the timeshift
 *       buffer and a later show period already exists, seeks straight to the next show period.</li>
 *   <li><b>Auto-mute</b> ({@link #isAutoMuteEnabled()}): uses Android TV's system media mute
 *       ({@link AudioManager#STREAM_MUSIC}) so the user can override it anytime with the TV remote.</li>
 * </ul>
 *
 * <p>When both patches are enabled, auto-skip takes precedence behind live (with no mute flash)
 * and auto-mute handles ad breaks at the live edge.
 */
@SuppressWarnings("unused")
public final class SunNxtLiveAdHelper {

    private static final String TAG = "SunNxtLiveAds";
    private static final long DEFAULT_AD_DURATION_MS = 30_000L;
    private static final long MAX_AD_WINDOW_MS = 240_000L;
    private static final long MERGE_GAP_MS = 1_500L;
    private static final long MUTE_LEAD_MS = 250L;
    private static final long MAX_SINGLE_DELAY_MS = 120_000L;
    private static final long SKIP_COOLDOWN_MS = 3_000L;
    private static final long SKIP_SEEK_MARGIN_MS = 500L;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final List<long[]> ACTIVE_HLS_WINDOWS = new ArrayList<>();
    private static final Comparator<long[]> WINDOW_COMPARATOR = (a, b) -> Long.compare(a[0], b[0]);
    private static final WeakHashMap<Object, Boolean> ATTACHED_PLAYERS = new WeakHashMap<>();

    private static WeakReference<Activity> currentActivityRef = new WeakReference<>(null);
    private static Context appContext;

    private static volatile boolean isInAdBreak = false;
    private static volatile boolean weMutedStream = false;
    private static volatile boolean dashPeriodAd = false;
    private static String lastDashPeriodKey = "";
    private static long lastSkipMs = 0L;
    private static long skipInFlightUntilMs = 0L;
    private static long scheduledEdgeMs = Long.MIN_VALUE;
    private static boolean scheduledMute = false;

    private static final Runnable HLS_TRANSITION_TASK = () -> {
        scheduledEdgeMs = Long.MIN_VALUE;
        syncHlsMuteState(true);
    };

    private SunNxtLiveAdHelper() {
    }

    /** Patched to {@code return true} by the {@code Auto-mute live ads} patch. */
    public static boolean isAutoMuteEnabled() {
        return false;
    }

    /** Patched to {@code return true} by the {@code Auto-skip ad breaks} patch. */
    public static boolean isAutoSkipEnabled() {
        return false;
    }

    public static void setActivity(final Activity activity) {
        if (activity == null) return;
        currentActivityRef = new WeakReference<>(activity);
        appContext = activity.getApplicationContext();
        MAIN_HANDLER.post(() -> syncHlsMuteState(false));
    }

    public static void clearActivity(final Activity activity) {
        Activity cur = currentActivityRef.get();
        if (cur == activity) {
            cancelHlsScheduled();
            ACTIVE_HLS_WINDOWS.clear();
            dashPeriodAd = false;
            lastDashPeriodKey = "";
            skipInFlightUntilMs = 0L;
            if (isInAdBreak || weMutedStream) {
                isInAdBreak = false;
                restoreTvMuteIfOwned("activity-stop");
            }
            currentActivityRef = new WeakReference<>(null);
        }
    }

    public static void attachExoPlayer(final Object exoPlayer) {
        if (exoPlayer == null) return;
        synchronized (ATTACHED_PLAYERS) {
            if (ATTACHED_PLAYERS.containsKey(exoPlayer)) return;
            ATTACHED_PLAYERS.put(exoPlayer, Boolean.TRUE);
        }
        try {
            ClassLoader cl = exoPlayer.getClass().getClassLoader();
            Class<?> listenerClass = cl.loadClass("androidx.media3.common.Player$Listener");
            Method addListener = exoPlayer.getClass().getMethod("addListener", listenerClass);
            Object proxy = Proxy.newProxyInstance(
                    cl,
                    new Class<?>[]{listenerClass},
                    (p, method, args) -> {
                        String name = method.getName();
                        if ("onTimelineChanged".equals(name)
                                || "onPositionDiscontinuity".equals(name)
                                || "onMediaItemTransition".equals(name)
                                || "onPlaybackStateChanged".equals(name)) {
                            inspectDashPlayer(exoPlayer, name);
                        } else if ("hashCode".equals(name)) {
                            return System.identityHashCode(p);
                        } else if ("equals".equals(name)) {
                            return args != null && args.length == 1 && p == args[0];
                        } else if ("toString".equals(name)) {
                            return "SunNxtDashAdListener";
                        }
                        return null;
                    }
            );
            addListener.invoke(exoPlayer, proxy);
        } catch (Throwable t) {
            Log.w(TAG, "attachExoPlayer failed", t);
        }
    }

    private static void inspectDashPlayer(final Object exoPlayer, final String trigger) {
        try {
            Object manifest = invokeNoArg(exoPlayer, "getCurrentManifest");
            if (manifest == null || !manifest.getClass().getName().endsWith(".DashManifest")) {
                return;
            }
            Object countObj = invokeNoArg(manifest, "getPeriodCount");
            Object idxObj = invokeNoArg(exoPlayer, "getCurrentPeriodIndex");
            if (!(countObj instanceof Number) || !(idxObj instanceof Number)) return;
            int periodCount = ((Number) countObj).intValue();
            int periodIdx = ((Number) idxObj).intValue();
            if (periodIdx < 0 || periodIdx >= periodCount) return;

            Method getPeriod = manifest.getClass().getMethod("getPeriod", int.class);
            Object period = getPeriod.invoke(manifest, periodIdx);
            if (period == null) return;

            String periodId = String.valueOf(readField(period, "id"));
            String adReason = detectDashAdPeriodReason(period, periodId);
            boolean isAdPeriod = adReason != null;

            String key = periodIdx + ":" + periodId + ":" + isAdPeriod + ":" + periodCount;
            if (!key.equals(lastDashPeriodKey)) {
                lastDashPeriodKey = key;
                Log.i(TAG, "DASH_PERIOD trigger=" + trigger
                        + " idx=" + periodIdx + "/" + periodCount
                        + " id=" + periodId
                        + " isAd=" + isAdPeriod
                        + (isAdPeriod ? " reason=" + adReason : ""));
            }

            long now = System.currentTimeMillis();
            if (!isAdPeriod) {
                skipInFlightUntilMs = 0L;
            } else if (isAutoSkipEnabled()) {
                int nextProgramIdx = findNextProgramPeriodIndex(manifest, getPeriod, periodIdx, periodCount);
                if (nextProgramIdx >= 0) {
                    if (now < skipInFlightUntilMs) {
                        // Seek past this ad period is already in flight; avoid flashing TV mute.
                        return;
                    }
                    if (trySkipToPeriod(exoPlayer, manifest, getPeriod, periodIdx, periodId, nextProgramIdx, now)) {
                        return;
                    }
                }
            }

            if (!isAutoMuteEnabled()) {
                dashPeriodAd = isAdPeriod;
                return;
            }

            if (isAdPeriod != dashPeriodAd) {
                dashPeriodAd = isAdPeriod;
                final boolean enterAd = isAdPeriod;
                final String logReason = isAdPeriod ? ("DASH " + adReason) : "DASH program period";
                MAIN_HANDLER.post(() -> {
                    Activity activity = currentActivityRef.get();
                    if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
                    isInAdBreak = enterAd;
                    if (enterAd) {
                        muteTvForAd(logReason);
                    } else {
                        restoreTvMuteIfOwned(logReason);
                    }
                });
            }
        } catch (Throwable t) {
            Log.w(TAG, "inspectDashPlayer error", t);
        }
    }

    private static String detectDashAdPeriodReason(Object period, String periodId) {
        if (period == null) return null;
        Object esObj = readField(period, "eventStreams");
        if (esObj instanceof List) {
            for (Object es : (List<?>) esObj) {
                if (es == null) continue;
                Object schemeObj = readField(es, "schemeIdUri");
                String scheme = schemeObj != null ? schemeObj.toString() : "";
                if (scheme.toLowerCase().contains("scte35")) {
                    return scheme;
                }
            }
        }
        if (periodId != null) {
            String lower = periodId.toLowerCase();
            if (lower.contains("_csmm_")
                    || lower.startsWith("slate_")
                    || lower.startsWith("crash_out_")
                    || lower.startsWith("ad_")
                    || lower.contains("_ad_")) {
                return "ssai-id:" + periodId;
            }
        }
        return null;
    }

    private static int findNextProgramPeriodIndex(
            Object manifest,
            Method getPeriod,
            int currentIdx,
            int periodCount
    ) {
        try {
            for (int i = currentIdx + 1; i < periodCount; i++) {
                Object p = getPeriod.invoke(manifest, i);
                if (p == null) continue;
                String pid = String.valueOf(readField(p, "id"));
                if (detectDashAdPeriodReason(p, pid) == null) {
                    return i;
                }
            }
        } catch (Throwable ignored) {
        }
        return -1;
    }

    private static boolean trySkipToPeriod(
            Object exoPlayer,
            Object manifest,
            Method getPeriod,
            int currentIdx,
            String currentId,
            int nextProgramIdx,
            long now
    ) {
        if (now - lastSkipMs < SKIP_COOLDOWN_MS) {
            return false;
        }
        try {
            Object nextPeriod = getPeriod.invoke(manifest, nextProgramIdx);
            String nextProgramId = nextPeriod != null ? String.valueOf(readField(nextPeriod, "id")) : "";

            Object timeline = invokeNoArg(exoPlayer, "getCurrentTimeline");
            if (timeline == null) return false;
            ClassLoader cl = exoPlayer.getClass().getClassLoader();
            Class<?> tlPeriodClass = cl.loadClass("androidx.media3.common.Timeline$Period");
            Object tlPeriod = tlPeriodClass.getConstructor().newInstance();
            Method tlGetPeriod = timeline.getClass().getMethod("getPeriod", int.class, tlPeriodClass);
            tlGetPeriod.invoke(timeline, nextProgramIdx, tlPeriod);

            Object posInWinObj = invokeNoArg(tlPeriod, "getPositionInWindowMs");
            Object curPosObj = invokeNoArg(exoPlayer, "getCurrentPosition");
            if (!(posInWinObj instanceof Number) || !(curPosObj instanceof Number)) return false;

            long targetPosMs = ((Number) posInWinObj).longValue() + SKIP_SEEK_MARGIN_MS;
            long curPosMs = ((Number) curPosObj).longValue();
            if (targetPosMs <= curPosMs) {
                return false;
            }

            lastSkipMs = now;
            skipInFlightUntilMs = now + SKIP_COOLDOWN_MS;
            Log.i(TAG, "SKIP_AD fromIdx=" + currentIdx + "(" + currentId + ")"
                    + " -> toIdx=" + nextProgramIdx + "(" + nextProgramId + ")"
                    + " curPosMs=" + curPosMs + " seekToMs=" + targetPosMs);

            final long seekMs = targetPosMs;
            MAIN_HANDLER.post(() -> {
                try {
                    Method seekTo = exoPlayer.getClass().getMethod("seekTo", long.class);
                    seekTo.invoke(exoPlayer, seekMs);
                } catch (Throwable t) {
                    skipInFlightUntilMs = 0L;
                    Log.w(TAG, "SKIP_AD seekTo failed", t);
                }
            });
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "trySkipToPeriod failed", t);
            return false;
        }
    }

    public static void onManifestParsed(final Object manifest) {
        if (!isAutoMuteEnabled() || manifest == null) return;
        final List<long[]> parsed = new ArrayList<>();
        try {
            Field breaksField = manifest.getClass().getDeclaredField("b");
            breaksField.setAccessible(true);
            Object breaksObj = breaksField.get(manifest);
            if (!(breaksObj instanceof List)) return;
            List<?> breaks = (List<?>) breaksObj;
            long nowMs = System.currentTimeMillis();
            for (Object item : breaks) {
                if (item == null) continue;
                double durSec = readDouble(item, "a", 0.0d);
                Date startDate = readDate(item, "b");
                if (startDate == null) continue;
                long startMs = startDate.getTime();
                long durMs = durSec > 0.0d ? (long) (durSec * 1000.0d) : DEFAULT_AD_DURATION_MS;
                if (durMs > MAX_AD_WINDOW_MS) {
                    durMs = MAX_AD_WINDOW_MS;
                }
                long endMs = startMs + durMs;
                if (endMs > nowMs - 5_000L) {
                    parsed.add(new long[]{startMs, endMs});
                }
            }
            mergeWindows(parsed);
        } catch (Throwable t) {
            Log.w(TAG, "onManifestParsed error", t);
            return;
        }

        MAIN_HANDLER.post(() -> {
            ACTIVE_HLS_WINDOWS.clear();
            ACTIVE_HLS_WINDOWS.addAll(parsed);
            syncHlsMuteState(false);
        });
    }

    private static void syncHlsMuteState(boolean fromTransition) {
        if (!isAutoMuteEnabled() || (ACTIVE_HLS_WINDOWS.isEmpty() && dashPeriodAd)) {
            return;
        }
        Activity activity = currentActivityRef.get();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            cancelHlsScheduled();
            return;
        }
        long now = System.currentTimeMillis();
        long[] current = null;
        long[] next = null;
        for (long[] w : ACTIVE_HLS_WINDOWS) {
            if (now >= w[0] - MUTE_LEAD_MS && now < w[1]) {
                current = w;
                break;
            }
            if (w[0] - MUTE_LEAD_MS > now && next == null) {
                next = w;
            }
        }

        if (current != null) {
            if (!isInAdBreak) {
                isInAdBreak = true;
                muteTvForAd("HLS CUE-OUT");
            }
            scheduleHlsTransition(current[1], false);
        } else {
            if (isInAdBreak && !dashPeriodAd) {
                isInAdBreak = false;
                restoreTvMuteIfOwned(fromTransition ? "HLS end" : "HLS sync");
            }
            if (next != null) {
                scheduleHlsTransition(next[0] - MUTE_LEAD_MS, true);
            } else {
                cancelHlsScheduled();
            }
        }
    }

    private static AudioManager getAudioManager() {
        Activity activity = currentActivityRef.get();
        Context ctx = activity != null ? activity : appContext;
        if (ctx == null) return null;
        return (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
    }

    private static boolean isStreamMuted(AudioManager am) {
        if (am == null) return false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return am.isStreamMute(AudioManager.STREAM_MUSIC);
        }
        return am.getStreamVolume(AudioManager.STREAM_MUSIC) == 0;
    }

    @SuppressWarnings("deprecation")
    private static void setLegacyStreamMute(AudioManager am, boolean mute) {
        am.setStreamMute(AudioManager.STREAM_MUSIC, mute);
    }

    private static void muteTvForAd(String reason) {
        AudioManager am = getAudioManager();
        if (am == null) return;
        try {
            if (isStreamMuted(am)) {
                weMutedStream = false;
                return;
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_MUTE, AudioManager.FLAG_SHOW_UI);
            } else {
                setLegacyStreamMute(am, true);
            }
            weMutedStream = true;
            Log.i(TAG, "TV MUTE ON (" + reason + ")");
        } catch (Throwable t) {
            Log.w(TAG, "muteTvForAd failed", t);
        }
    }

    private static void restoreTvMuteIfOwned(String reason) {
        if (!weMutedStream) return;
        weMutedStream = false;
        AudioManager am = getAudioManager();
        if (am == null) return;
        try {
            if (!isStreamMuted(am)) {
                return;
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_UNMUTE, AudioManager.FLAG_SHOW_UI);
            } else {
                setLegacyStreamMute(am, false);
            }
            Log.i(TAG, "TV MUTE OFF (" + reason + ")");
        } catch (Throwable t) {
            Log.w(TAG, "restoreTvMuteIfOwned failed", t);
        }
    }

    private static void scheduleHlsTransition(long targetMs, boolean mute) {
        if (scheduledEdgeMs == targetMs && scheduledMute == mute) {
            return;
        }
        cancelHlsScheduled();
        long now = System.currentTimeMillis();
        long delay = Math.max(100L, Math.min(targetMs - now, MAX_SINGLE_DELAY_MS));
        scheduledEdgeMs = targetMs;
        scheduledMute = mute;
        MAIN_HANDLER.postDelayed(HLS_TRANSITION_TASK, delay);
    }

    private static void cancelHlsScheduled() {
        MAIN_HANDLER.removeCallbacks(HLS_TRANSITION_TASK);
        scheduledEdgeMs = Long.MIN_VALUE;
    }

    private static Object invokeNoArg(Object target, String name) {
        if (target == null) return null;
        try {
            return target.getClass().getMethod(name).invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object readField(Object target, String name) {
        if (target == null) return null;
        try {
            Field f = target.getClass().getField(name);
            return f.get(target);
        } catch (Throwable ignored) {
            try {
                Field f = target.getClass().getDeclaredField(name);
                f.setAccessible(true);
                return f.get(target);
            } catch (Throwable ignored2) {
                return null;
            }
        }
    }

    private static void mergeWindows(List<long[]> windows) {
        if (windows.size() <= 1) return;
        Collections.sort(windows, WINDOW_COMPARATOR);
        List<long[]> merged = new ArrayList<>();
        long[] cur = windows.get(0);
        for (int i = 1; i < windows.size(); i++) {
            long[] w = windows.get(i);
            if (w[0] <= cur[1] + MERGE_GAP_MS) {
                if (w[1] > cur[1]) cur[1] = w[1];
            } else {
                merged.add(cur);
                cur = w;
            }
        }
        merged.add(cur);
        windows.clear();
        windows.addAll(merged);
    }

    private static double readDouble(Object target, String name, double def) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.getDouble(target);
        } catch (Throwable ignored) {
            return def;
        }
    }

    private static Date readDate(Object target, String name) {
        try {
            Field f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            Object v = f.get(target);
            return v instanceof Date ? (Date) v : null;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
