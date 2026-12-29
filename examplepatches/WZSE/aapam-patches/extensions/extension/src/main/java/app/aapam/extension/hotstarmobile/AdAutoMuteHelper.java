package app.aapam.extension.hotstarmobile;

import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Automatically mutes (and optionally dims) the player during live HLS ad breaks
 * ({@code #EXT-X-CUE-OUT} .. {@code #EXT-X-CUE-IN}) using exact one-shot
 * {@link Handler#postDelayed} transitions (zero polling loop).
 *
 * <p>Each 4-second HLS playlist scan atomically replaces the active window list so
 * sliding DVR timestamp shifts ({@code -4000ms} per segment) never merge stale copies
 * into phantom future windows.
 */
public final class AdAutoMuteHelper {

    private static final String TAG = "HotstarMute";
    private static final long BATCH_GAP_MS = 500L;
    private static final long BATCH_DEBOUNCE_MS = 30L;
    private static final long DEFAULT_AD_DURATION_MS = 30_000L;
    private static final long MAX_AD_WINDOW_MS = 240_000L;
    private static final long MERGE_GAP_MS = 1_500L;
    private static final long MUTE_LEAD_MS = 250L;
    private static final long MIN_RECHECK_MS = 250L;
    private static final long MAX_SINGLE_DELAY_MS = 120_000L;
    private static final long FADE_DURATION_MS = 250L;

    private static final int OVERLAY_SCRIM_COLOR = 0xEC000000;
    private static final int PILL_BG_COLOR = 0x661C1C1E;
    private static final int PILL_TEXT_COLOR = 0xCCFFFFFF;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final List<long[]> ACTIVE_WINDOWS = new ArrayList<long[]>();
    private static final List<long[]> PENDING_BATCH = new ArrayList<long[]>();
    private static final Comparator<long[]> WINDOW_COMPARATOR = new Comparator<long[]>() {
        @Override
        public int compare(long[] a, long[] b) {
            return Long.compare(a[0], b[0]);
        }
    };

    private static volatile boolean dimScreenEnabled = true;

    private static WeakReference<Object> currentPlayerRef = new WeakReference<Object>(null);
    private static WeakReference<Activity> currentActivityRef = new WeakReference<Activity>(null);
    private static WeakReference<FrameLayout> overlayRef = new WeakReference<FrameLayout>(null);
    private static Class<?> cachedPlayerClass;
    private static Method cachedSetVolumeMethod;
    private static Method cachedGetPositionMethod;
    private static Method cachedGetContentPositionMethod;
    private static Method cachedGetPlaybackStateMethod;

    private static volatile boolean isMuted = false;
    private static boolean userDismissedCurrentBreak = false;
    private static long lastTagArrivalMs = 0L;
    private static long scheduledEdgeMs = Long.MIN_VALUE;
    private static boolean scheduledMute = false;
    private static String lastRawCueOut = "";
    private static String lastAssetCaid = "";
    private static boolean sawAssetForNextCueOut = false;
    private static boolean pendingAssetHasCreative = false;

    private static final Runnable FINALIZE_BATCH_TASK = new Runnable() {
        @Override
        public void run() {
            Object player = currentPlayerRef.get();
            if (player == null) {
                resetState();
                return;
            }
            ACTIVE_WINDOWS.clear();
            ACTIVE_WINDOWS.addAll(PENDING_BATCH);
            mergeWindows(ACTIVE_WINDOWS);
            long curPos = readPositionMs(player);
            long contentPos = readContentPositionMs(player);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < ACTIVE_WINDOWS.size(); i++) {
                long[] w = ACTIVE_WINDOWS.get(i);
                if (w[1] <= curPos) {
                    continue;
                }
                if (sb.length() > 0) sb.append(',');
                sb.append('[').append(w[0]).append("..").append(w[1]).append(']');
            }
            if (sb.length() > 0) {
                MobileLog.d(TAG, "SNAP curPos=" + curPos + " contentPos=" + contentPos
                    + " future=" + sb + " tag=" + lastRawCueOut + " caid=" + lastAssetCaid);
            }
            syncPlaybackMute(player, false);
        }
    };

    private static final Runnable TRANSITION_TASK = new Runnable() {
        @Override
        public void run() {
            scheduledEdgeMs = Long.MIN_VALUE;
            syncPlaybackMute(currentPlayerRef.get(), true);
        }
    };

    private AdAutoMuteHelper() {
    }

    public static void setActivity(final Activity activity) {
        if (activity == null) {
            return;
        }
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                Activity prev = currentActivityRef.get();
                if (prev != activity) {
                    removeOverlayView();
                    currentActivityRef = new WeakReference<Activity>(activity);
                }
                if (isMuted && dimScreenEnabled) {
                    showOverlay();
                }
            }
        });
    }

    public static void clearActivity(final Activity activity) {
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                Activity prev = currentActivityRef.get();
                if (prev == null || prev == activity) {
                    removeOverlayView();
                    if (prev == activity) {
                        currentActivityRef = new WeakReference<Activity>(null);
                    }
                }
            }
        });
    }

    public static boolean isDimScreenEnabled() {
        return dimScreenEnabled;
    }

    public static void onHlsTagAt(final Object player, final String hlsTag, final long tagPosMs) {
        if (player == null || hlsTag == null || tagPosMs < 0L) {
            return;
        }
        final boolean isCueOut = hlsTag.contains("#EXT-X-CUE-OUT") && !hlsTag.contains("#EXT-X-CUE-OUT-CONT");
        final boolean isCueIn = hlsTag.contains("#EXT-X-CUE-IN");
        final boolean isAsset = hlsTag.contains("#EXT-X-ASSET");
        if (!isCueOut && !isCueIn && !isAsset) {
            return;
        }

        final long arrivalMs = SystemClock.elapsedRealtime();
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                Object prev = currentPlayerRef.get();
                if (prev != player) {
                    resetState();
                    currentPlayerRef = new WeakReference<Object>(player);
                    lastTagArrivalMs = 0L;
                }

                // A gap > 500ms means Hotstar started a fresh 4-second playlist scan.
                // Discard the previous snapshot's shifted coordinates.
                if (arrivalMs - lastTagArrivalMs > BATCH_GAP_MS) {
                    PENDING_BATCH.clear();
                    sawAssetForNextCueOut = false;
                    pendingAssetHasCreative = false;
                }
                lastTagArrivalMs = arrivalMs;

                if (isAsset) {
                    lastAssetCaid = decodeCaid(hlsTag);
                    sawAssetForNextCueOut = true;
                    pendingAssetHasCreative = lastAssetCaid.contains(",C:");
                    return;
                }
                if (isCueOut) {
                    boolean hasAsset = sawAssetForNextCueOut;
                    boolean hasCreative = pendingAssetHasCreative;
                    sawAssetForNextCueOut = false;
                    pendingAssetHasCreative = false;
                    // Skip unfilled/unspliced SCTE-35 break markers that carry no creative ID (",C:").
                    if (hasAsset && !hasCreative) {
                        MobileLog.d(TAG, "Skipped unfilled CUE-OUT pos=" + tagPosMs + " caid=" + lastAssetCaid);
                    } else {
                        lastRawCueOut = hlsTag;
                        long durMs = parseCueOutDurationMs(hlsTag);
                        if (durMs <= 0L) {
                            durMs = DEFAULT_AD_DURATION_MS;
                        }
                        PENDING_BATCH.add(new long[] { tagPosMs, tagPosMs + durMs });
                    }
                } else {
                    closeBatchWindowAt(tagPosMs);
                }

                MAIN_HANDLER.removeCallbacks(FINALIZE_BATCH_TASK);
                MAIN_HANDLER.postDelayed(FINALIZE_BATCH_TASK, BATCH_DEBOUNCE_MS);
            }
        });
    }

    private static void closeBatchWindowAt(long cueInMs) {
        for (int i = PENDING_BATCH.size() - 1; i >= 0; i--) {
            long[] w = PENDING_BATCH.get(i);
            long span = cueInMs - w[0];
            if (span > 0L && span <= MAX_AD_WINDOW_MS) {
                w[1] = cueInMs;
                break;
            }
        }
    }

    private static void syncPlaybackMute(Object player, boolean fromTimer) {
        if (player == null) {
            resetState();
            return;
        }
        int playbackState = readPlaybackState(player);
        if (playbackState == 1 || playbackState == 4) {
            if (isMuted) {
                applyVolume(player, 1.0f, false);
                hideOverlay();
                MobileLog.d(TAG, "UNMUTE (player idle/ended)");
            }
            resetState();
            return;
        }
        long posMs = readPositionMs(player);
        if (posMs < 0L) {
            return;
        }

        long activeStart = -1L;
        long activeEnd = -1L;
        long nextStart = Long.MAX_VALUE;

        for (int i = 0; i < ACTIVE_WINDOWS.size(); i++) {
            long[] w = ACTIVE_WINDOWS.get(i);
            // Ignore windows that already ended before the current playhead.
            if (w[1] <= posMs) {
                continue;
            }
            if (posMs >= w[0] - MUTE_LEAD_MS && posMs < w[1]) {
                activeStart = w[0];
                if (w[1] > activeEnd) {
                    activeEnd = w[1];
                }
            } else if (w[0] - MUTE_LEAD_MS > posMs && w[0] < nextStart) {
                nextStart = w[0];
            }
        }

        if (activeEnd > 0L) {
            if (userDismissedCurrentBreak) {
                if (isMuted) {
                    applyVolume(player, 1.0f, false);
                    hideOverlay();
                }
                scheduleOnce(activeEnd, false, activeEnd - posMs, fromTimer);
                return;
            }
            if (!isMuted) {
                applyVolume(player, 0.0f, true);
                if (isDimScreenEnabled()) {
                    showOverlay();
                }
                MobileLog.d(TAG, "MUTE posMs=" + posMs + " window=[" + activeStart + ".." + activeEnd + "]");
            }
            scheduleOnce(activeEnd, false, activeEnd - posMs, fromTimer);
        } else {
            userDismissedCurrentBreak = false;
            if (isMuted) {
                applyVolume(player, 1.0f, false);
                hideOverlay();
                MobileLog.d(TAG, "UNMUTE posMs=" + posMs);
            }
            if (nextStart != Long.MAX_VALUE) {
                long targetMs = nextStart - MUTE_LEAD_MS;
                scheduleOnce(targetMs, true, targetMs - posMs, fromTimer);
            } else {
                MAIN_HANDLER.removeCallbacks(TRANSITION_TASK);
                scheduledEdgeMs = Long.MIN_VALUE;
            }
        }
    }

    private static void resetState() {
        MAIN_HANDLER.removeCallbacks(FINALIZE_BATCH_TASK);
        MAIN_HANDLER.removeCallbacks(TRANSITION_TASK);
        ACTIVE_WINDOWS.clear();
        PENDING_BATCH.clear();
        isMuted = false;
        userDismissedCurrentBreak = false;
        scheduledEdgeMs = Long.MIN_VALUE;
        hideOverlay();
    }

    private static void dismissCurrentBreak() {
        userDismissedCurrentBreak = true;
        Object player = currentPlayerRef.get();
        if (player != null && isMuted) {
            applyVolume(player, 1.0f, false);
        } else {
            isMuted = false;
        }
        hideOverlay();
        MobileLog.d(TAG, "User dismissed ad break mute/overlay for current segment");
    }

    private static void showOverlay() {
        try {
            Activity activity = currentActivityRef.get();
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
            if (decor == null) {
                return;
            }
            FrameLayout overlay = overlayRef.get();
            if (overlay == null || overlay.getParent() != decor) {
                removeOverlayView();
                overlay = buildOverlay(activity);
                decor.addView(
                    overlay,
                    new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                );
                overlayRef = new WeakReference<FrameLayout>(overlay);
            }
            overlay.animate().cancel();
            overlay.setVisibility(View.VISIBLE);
            overlay.bringToFront();
            overlay.animate().alpha(1.0f).setDuration(FADE_DURATION_MS).start();
        } catch (Throwable t) {
            MobileLog.d(TAG, "showOverlay failed: " + t.getMessage());
        }
    }

    private static void hideOverlay() {
        try {
            final FrameLayout overlay = overlayRef.get();
            if (overlay == null) {
                return;
            }
            overlay.animate().cancel();
            if (overlay.getVisibility() != View.VISIBLE) {
                return;
            }
            overlay.animate()
                .alpha(0.0f)
                .setDuration(FADE_DURATION_MS)
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        if (!isMuted) {
                            overlay.setVisibility(View.GONE);
                        }
                    }
                })
                .start();
        } catch (Throwable t) {
            MobileLog.d(TAG, "hideOverlay failed: " + t.getMessage());
        }
    }

    private static void removeOverlayView() {
        try {
            FrameLayout overlay = overlayRef.get();
            if (overlay != null) {
                overlay.animate().cancel();
                if (overlay.getParent() instanceof ViewGroup) {
                    ((ViewGroup) overlay.getParent()).removeView(overlay);
                }
            }
        } catch (Throwable ignored) {
        }
        overlayRef = new WeakReference<FrameLayout>(null);
    }

    private static FrameLayout buildOverlay(Activity activity) {
        FrameLayout root = new FrameLayout(activity);
        root.setBackgroundColor(OVERLAY_SCRIM_COLOR);
        root.setClickable(false);
        root.setFocusable(false);
        root.setFocusableInTouchMode(false);
        root.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        root.setAlpha(0.0f);
        root.setVisibility(View.GONE);

        TextView pill = new TextView(activity);
        pill.setText("Ad break  ·  Muted  ·  Tap to unmute");
        pill.setTextColor(PILL_TEXT_COLOR);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        pill.setLetterSpacing(0.02f);
        int padH = dp(activity, 18);
        int padV = dp(activity, 9);
        pill.setPadding(padH, padV, padH, padV);
        pill.setClickable(true);
        pill.setFocusable(false);
        pill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismissCurrentBreak();
            }
        });

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(PILL_BG_COLOR);
        bg.setCornerRadius(dp(activity, 20));
        bg.setStroke(dp(activity, 1), 0x22FFFFFF);
        pill.setBackground(bg);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lp.gravity = Gravity.CENTER;
        root.addView(pill, lp);
        return root;
    }

    private static int dp(Activity activity, int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }

    private static void scheduleOnce(long targetEdgeMs, boolean muteOnFire, long rawDelayMs, boolean fromTimer) {
        long delayMs = rawDelayMs;
        if (delayMs < MIN_RECHECK_MS) {
            delayMs = fromTimer ? MIN_RECHECK_MS : 0L;
        }
        if (delayMs > MAX_SINGLE_DELAY_MS) {
            delayMs = MAX_SINGLE_DELAY_MS;
        }
        if (!fromTimer && scheduledEdgeMs != Long.MIN_VALUE
            && scheduledMute == muteOnFire
            && Math.abs(scheduledEdgeMs - targetEdgeMs) <= 200L) {
            return;
        }
        MAIN_HANDLER.removeCallbacks(TRANSITION_TASK);
        scheduledEdgeMs = targetEdgeMs;
        scheduledMute = muteOnFire;
        MAIN_HANDLER.postDelayed(TRANSITION_TASK, delayMs);
    }

    private static void mergeWindows(List<long[]> windows) {
        if (windows.size() < 2) {
            return;
        }
        Collections.sort(windows, WINDOW_COMPARATOR);
        int write = 0;
        for (int i = 1; i < windows.size(); i++) {
            long[] cur = windows.get(write);
            long[] next = windows.get(i);
            if (next[0] <= cur[1] + MERGE_GAP_MS) {
                if (next[1] > cur[1]) {
                    cur[1] = next[1];
                }
            } else {
                write++;
                windows.set(write, next);
            }
        }
        while (windows.size() > write + 1) {
            windows.remove(windows.size() - 1);
        }
    }

    private static void applyVolume(Object player, float volume, boolean muted) {
        try {
            ensureMethods(player.getClass());
            if (cachedSetVolumeMethod != null) {
                cachedSetVolumeMethod.invoke(player, Float.valueOf(volume));
                isMuted = muted;
            }
        } catch (Throwable t) {
            MobileLog.d(TAG, "setVolume failed: " + t.getMessage());
        }
    }

    private static long readPositionMs(Object player) {
        try {
            ensureMethods(player.getClass());
            if (cachedGetPositionMethod != null) {
                Object v = cachedGetPositionMethod.invoke(player);
                if (v instanceof Number) {
                    return ((Number) v).longValue();
                }
            }
        } catch (Throwable t) {
            MobileLog.d(TAG, "getCurrentPosition failed: " + t.getMessage());
        }
        return -1L;
    }

    private static long readContentPositionMs(Object player) {
        try {
            ensureMethods(player.getClass());
            if (cachedGetContentPositionMethod != null) {
                Object v = cachedGetContentPositionMethod.invoke(player);
                if (v instanceof Number) {
                    return ((Number) v).longValue();
                }
            }
        } catch (Throwable ignored) {
        }
        return -1L;
    }

    private static int readPlaybackState(Object player) {
        try {
            ensureMethods(player.getClass());
            if (cachedGetPlaybackStateMethod != null) {
                Object v = cachedGetPlaybackStateMethod.invoke(player);
                if (v instanceof Number) {
                    return ((Number) v).intValue();
                }
            }
        } catch (Throwable ignored) {
        }
        return -1;
    }

    private static void ensureMethods(Class<?> cls) {
        if (cachedPlayerClass == cls && cachedSetVolumeMethod != null
            && cachedGetPositionMethod != null && cachedGetContentPositionMethod != null
            && cachedGetPlaybackStateMethod != null) {
            return;
        }
        try {
            cachedSetVolumeMethod = cls.getMethod("setVolume", float.class);
        } catch (Throwable t) {
            MobileLog.d(TAG, "setVolume lookup failed: " + t.getMessage());
        }
        try {
            cachedGetPositionMethod = cls.getMethod("getCurrentPosition");
        } catch (Throwable t) {
            MobileLog.d(TAG, "getCurrentPosition lookup failed: " + t.getMessage());
        }
        try {
            cachedGetContentPositionMethod = cls.getMethod("getContentPosition");
        } catch (Throwable ignored) {
        }
        try {
            cachedGetPlaybackStateMethod = cls.getMethod("getPlaybackState");
        } catch (Throwable ignored) {
        }
        cachedPlayerClass = cls;
    }

    private static String decodeCaid(String assetTag) {
        try {
            int idx = assetTag.indexOf("CAID=0x");
            if (idx < 0) return assetTag;
            String hex = assetTag.substring(idx + 7).trim();
            int len = hex.length() & ~1;
            StringBuilder out = new StringBuilder(len / 2);
            for (int i = 0; i < len; i += 2) {
                int v = Integer.parseInt(hex.substring(i, i + 2), 16);
                out.append((char) v);
            }
            return out.toString();
        } catch (Throwable ignored) {
            return assetTag;
        }
    }

    private static long parseCueOutDurationMs(String tag) {
        try {
            int start = tag.indexOf("DURATION=");
            if (start >= 0) {
                start += 9;
            } else {
                start = tag.indexOf(':');
                if (start < 0) {
                    return 0L;
                }
                start += 1;
            }
            int end = start;
            while (end < tag.length()) {
                char c = tag.charAt(end);
                if ((c >= '0' && c <= '9') || c == '.') {
                    end++;
                } else {
                    break;
                }
            }
            if (end <= start) {
                return 0L;
            }
            double seconds = Double.parseDouble(tag.substring(start, end));
            return (long) Math.ceil(seconds * 1000.0);
        } catch (Throwable ignored) {
            return 0L;
        }
    }
}
