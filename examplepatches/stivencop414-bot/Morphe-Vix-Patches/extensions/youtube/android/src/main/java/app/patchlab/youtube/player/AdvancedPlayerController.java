package app.patchlab.youtube.player;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;

import app.patchlab.settings.PatchLabPrefs;
import app.patchlab.youtube.dubbing.AiDubbingEngine;
import app.patchlab.youtube.perf.PerformanceEngine;
import app.patchlab.youtube.ryd.RydEngine;

/**
 * PatchLab Advanced Player Controller.
 *
 * Implements:
 * - Remember video quality separately on Wi-Fi vs Mobile Data
 * - Custom playback speed presets (0.25x - 4.0x)
 * - Brightness & Volume swipe gesture overlay (left=brightness, right=volume)
 * - Configurable forward/backward seek steps
 * - A-B segment loop (exact ms markers enforced on LocalDirector progress tick)
 * - Touch lock overlay with clean unlock pill
 * - Video-bound timestamped bookmarks persisted per videoId
 * - Remember playback position per videoId (resume on return)
 * - Configurable miniplayer behavior
 * - Sleep timer (minutes or end-of-video)
 * - Skip Silence toggle state
 * - Advanced Technical Stats HUD (Resolution, FPS, Bitrate, Codec, Buffer, Dropped frames, Net)
 *
 * When disabled, performs zero interference with YouTube's original player.
 */
public final class AdvancedPlayerController {
    private static final String TAG = "PatchLab-Player";
    private static final String POS_PREFS = "patchlab_video_positions";
    private static final String BM_PREFS = "patchlab_video_bookmarks";

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static volatile WeakReference<Activity> activityRef = new WeakReference<Activity>(null);

    // Live playback telemetry fed by LocalDirector & ExoPlayer hooks
    private static volatile String activeVideoId = null;
    private static volatile long currentPosMs = 0L;
    private static volatile long durationMs = 0L;
    private static volatile long bufferedPosMs = 0L;
    private static volatile String videoResolution = "Auto";
    private static volatile float videoFps = 0f;
    private static volatile int videoBitrateKbps = 0;
    private static volatile String videoCodec = "—";
    private static volatile int droppedFrames = 0;

    // Pending seek & playback speed requests executed cleanly on the next LocalDirector progress tick
    private static volatile long pendingSeekMs = -1L;
    private static volatile float pendingPlaybackSpeed = -1f;
    private static volatile long lastLoopSeekElapsedMs = 0L;

    // A-B Loop markers
    private static volatile String abVideoId = null;
    private static volatile long abStartMs = -1L;
    private static volatile long abEndMs = -1L;

    // Resume tracking
    private static final ConcurrentHashMap<String, Boolean> RESUMED_THIS_SESSION =
            new ConcurrentHashMap<String, Boolean>();
    private static volatile long lastPosSaveElapsed = 0L;

    // Sleep timer
    private static volatile long sleepDeadlineElapsedMs = 0L;
    private static volatile boolean sleepEndOfVideo = false;
    private static volatile boolean sleepTriggeredForVideo = false;

    // Touch lock & stats overlays
    private static volatile boolean touchLocked = false;
    private static volatile WeakReference<View> lockOverlayRef = new WeakReference<View>(null);
    private static volatile WeakReference<TextView> statsOverlayRef = new WeakReference<TextView>(null);
    private static volatile long lastStatsUpdateElapsed = 0L;

    private AdvancedPlayerController() {}

    public static void attachActivity(Activity activity) {
        if (activity != null) {
            activityRef = new WeakReference<Activity>(activity);
        }
    }

    /**
     * Called from LocalDirector.broadcastCurrentProgress hook.
     * Returns >= 0 if the player should seek to that exact millisecond (A-B loop, bookmark jump,
     * resume position, or configurable seek step), or -1L for no seek.
     */
    public static long onPlaybackProgress(String videoId, long posMs, long durMs) {
        if (videoId == null || videoId.isEmpty()) return -1L;
        boolean videoChanged = !videoId.equals(activeVideoId);
        activeVideoId = videoId;
        currentPosMs = posMs;
        durationMs = durMs;

        if (videoChanged) {
            // Notify RYD engine immediately on every video change!
            RydEngine.onVideoChanged(videoId);
            sleepTriggeredForVideo = false;
            lastLoopSeekElapsedMs = 0L;
            float prefSpeed = getPreferredPlaybackSpeed();
            if (Math.abs(prefSpeed - 1.0f) > 0.01f) {
                pendingPlaybackSpeed = prefSpeed;
            }
            // Reset A-B markers when switching videos
            if (abVideoId != null && !abVideoId.equals(videoId)) {
                abStartMs = -1L;
                abEndMs = -1L;
                abVideoId = null;
            }
        }

        // Notify AI Voice Dubbing engine on every tick (lock-free no-op when disabled)
        AiDubbingEngine.onPlaybackTick(videoId, posMs, durMs);

        if (!PatchLabPrefs.isPlayerMasterEnabled()) {
            return -1L;
        }

        // 1. Honor explicit user seek (bookmark jump, AI chapter timestamp, step seek)
        long reqSeek = pendingSeekMs;
        if (reqSeek >= 0L) {
            pendingSeekMs = -1L;
            return Math.max(0L, durMs > 0 ? Math.min(reqSeek, durMs - 500L) : reqSeek);
        }

        // 2. Remember playback position: resume once when video opens near 0s
        if (PatchLabPrefs.isPlayerRememberPosition()) {
            if (videoChanged && posMs < 5000L && durMs > 60_000L
                    && !Boolean.TRUE.equals(RESUMED_THIS_SESSION.get(videoId))) {
                RESUMED_THIS_SESSION.put(videoId, Boolean.TRUE);
                long saved = getSavedPositionMs(videoId);
                if (saved > 10_000L && saved < durMs - 10_000L) {
                    showToast(PatchLabPrefs.tr("Reanudando en ") + formatTime(saved));
                    return saved;
                }
            }
            long now = SystemClock.elapsedRealtime();
            if (now - lastPosSaveElapsed >= 5000L && posMs > 5000L && durMs > 30_000L) {
                lastPosSaveElapsed = now;
                if (posMs >= durMs - 8000L) {
                    savePositionMs(videoId, 0L);
                } else {
                    savePositionMs(videoId, posMs);
                }
            }
        }

        // 3. A-B Segment Loop
        if (abVideoId != null && abVideoId.equals(videoId)
                && abStartMs >= 0L && abEndMs > abStartMs + 500L
                && posMs >= abEndMs) {
            return abStartMs;
        }

        // 3b. Whole-video Loop fallback (when SponsorBlock patch is not handling checkLoopMs)
        if (!PatchLabPrefs.isPatchInstalled("sponsorblock")
                && PatchLabPrefs.isLoopVideo()
                && durMs > 3000L
                && posMs >= durMs - 900L) {
            long nowLoop = SystemClock.elapsedRealtime();
            if (nowLoop - lastLoopSeekElapsedMs >= 2500L) {
                lastLoopSeekElapsedMs = nowLoop;
                return 0L;
            }
        }

        // 4. Sleep Timer check
        checkSleepTimer(posMs, durMs);

        // 5. Update Technical Stats HUD (throttled to 1Hz)
        if (PatchLabPrefs.isPlayerStatsOverlay()) {
            long now = SystemClock.elapsedRealtime();
            if (now - lastStatsUpdateElapsed >= 1000L) {
                lastStatsUpdateElapsed = now;
                updateStatsHudOnMain();
            }
        }

        return -1L;
    }

    // ---- Seek / A-B Loop / Bookmarks / Telemetry API ----

    public static void requestSeekToMs(long ms) {
        if (ms >= 0L) {
            pendingSeekMs = ms;
        }
    }

    public static void seekRelativeSeconds(int deltaSec) {
        long target = Math.max(0L, currentPosMs + (deltaSec * 1000L));
        if (durationMs > 0) target = Math.min(target, durationMs - 500L);
        pendingSeekMs = target;
    }

    public static void markLoopA() {
        if (activeVideoId == null) return;
        abVideoId = activeVideoId;
        abStartMs = currentPosMs;
        if (abEndMs <= abStartMs) abEndMs = -1L;
        showToast(PatchLabPrefs.tr("Bucle A-B: inicio A = ", "A-B loop: start A = ") + formatTime(abStartMs));
    }

    public static void markLoopB() {
        if (activeVideoId == null) return;
        abVideoId = activeVideoId;
        if (abStartMs < 0L) abStartMs = 0L;
        abEndMs = Math.max(abStartMs + 1000L, currentPosMs);
        showToast(PatchLabPrefs.tr("Bucle A-B activo: ", "A-B loop active: ") + formatTime(abStartMs) + " → " + formatTime(abEndMs));
    }

    public static void clearLoopAB() {
        abVideoId = null;
        abStartMs = -1L;
        abEndMs = -1L;
        showToast(PatchLabPrefs.tr("Bucle A-B desactivado", "A-B loop disabled"));
    }

    public static String getLoopAbStatus() {
        if (abStartMs < 0L) return PatchLabPrefs.tr("Inactivo", "Inactive");
        if (abEndMs < 0L) return "A = " + formatTime(abStartMs) + PatchLabPrefs.tr(" (falta B)", " (set B)");
        return formatTime(abStartMs) + " → " + formatTime(abEndMs);
    }

    public static String getActiveVideoId() { return activeVideoId; }

    /** The activity currently hosting the player, for PatchLab dialogs (Downloads, etc.). */
    public static Activity getActiveActivity() { return activityRef.get(); }
    public static long getCurrentPosMs() { return currentPosMs; }
    public static long getDurationMs() { return durationMs; }

    public static void updateStreamTelemetry(String res, float fps, int bitrateKbps, String codec, long bufMs, int dropped) {
        if (res != null && !res.isEmpty()) videoResolution = res;
        if (fps > 0f) videoFps = fps;
        if (bitrateKbps > 0) videoBitrateKbps = bitrateKbps;
        if (codec != null && !codec.isEmpty()) videoCodec = codec;
        if (bufMs >= 0L) bufferedPosMs = bufMs;
        if (dropped >= 0) droppedFrames = dropped;
    }

    // ---- Video Quality memory (Wi-Fi vs Mobile Data) ----

    public static int getPreferredQualityHeight() {
        if (!PatchLabPrefs.isPlayerMasterEnabled()) return 0;
        if (PerformanceEngine.isWifi()) {
            return PatchLabPrefs.isPlayerRememberQualityWifi()
                    ? PatchLabPrefs.getInt("player_quality_wifi", 1080) : 0;
        } else {
            return PatchLabPrefs.isPlayerRememberQualityMobile()
                    ? PatchLabPrefs.getInt("player_quality_mobile", 720) : 0;
        }
    }

    public static void setPreferredQualityHeight(boolean wifi, int height) {
        PatchLabPrefs.setInt(wifi ? "player_quality_wifi" : "player_quality_mobile", height);
    }

    public static float getPreferredPlaybackSpeed() {
        if (!PatchLabPrefs.isPlayerMasterEnabled()) return 1.0f;
        float s = PatchLabPrefs.getFloat("player_custom_speed", 1.0f);
        return Math.max(0.25f, Math.min(4.0f, s));
    }

    public static void setPreferredPlaybackSpeed(float speed) {
        float clamped = Math.max(0.25f, Math.min(4.0f, speed));
        PatchLabPrefs.setFloat("player_custom_speed", clamped);
        pendingPlaybackSpeed = clamped;
    }

    /**
     * Called from LocalDirector.broadcastCurrentProgress hook.
     * Returns > 0f when a custom playback speed should be applied via LocalDirector.setPlaybackRate(float),
     * or -1f when no update is pending.
     */
    public static float consumePendingPlaybackSpeed() {
        float s = pendingPlaybackSpeed;
        if (s <= 0f) return -1f;
        pendingPlaybackSpeed = -1f;
        if (!PatchLabPrefs.isPlayerMasterEnabled()) return -1f;
        return Math.max(0.25f, Math.min(4.0f, s));
    }

    // ---- Bookmarks persisted per videoId ----

    public static final class Bookmark {
        public final String videoId;
        public final long timeMs;
        public final String label;

        public Bookmark(String videoId, long timeMs, String label) {
            this.videoId = videoId;
            this.timeMs = timeMs;
            this.label = label;
        }
    }

    public static boolean addBookmarkForCurrentVideo(String label) {
        String vid = activeVideoId;
        if (vid == null || vid.isEmpty()) return false;
        long t = currentPosMs;
        String cleanLabel = (label == null || label.trim().isEmpty())
                ? (PatchLabPrefs.tr("Marcador ", "Bookmark ") + formatTime(t)) : label.trim();
        try {
            Context ctx = PatchLabPrefs.getAppContext();
            if (ctx == null) return false;
            SharedPreferences sp = ctx.getSharedPreferences(BM_PREFS, Context.MODE_PRIVATE);
            JSONArray arr = new JSONArray(sp.getString("bm_" + vid, "[]"));
            JSONObject obj = new JSONObject();
            obj.put("ms", t);
            obj.put("label", cleanLabel);
            arr.put(obj);
            sp.edit().putString("bm_" + vid, arr.toString()).apply();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static List<Bookmark> getBookmarks(String videoId) {
        List<Bookmark> list = new ArrayList<Bookmark>();
        if (videoId == null || videoId.isEmpty()) return list;
        try {
            Context ctx = PatchLabPrefs.getAppContext();
            if (ctx == null) return list;
            SharedPreferences sp = ctx.getSharedPreferences(BM_PREFS, Context.MODE_PRIVATE);
            JSONArray arr = new JSONArray(sp.getString("bm_" + videoId, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o != null) {
                    list.add(new Bookmark(videoId, o.optLong("ms", 0L), o.optString("label", "")));
                }
            }
        } catch (Throwable ignored) {
        }
        return list;
    }

    public static void clearBookmarks(String videoId) {
        try {
            Context ctx = PatchLabPrefs.getAppContext();
            if (ctx != null && videoId != null) {
                ctx.getSharedPreferences(BM_PREFS, Context.MODE_PRIVATE).edit().remove("bm_" + videoId).apply();
            }
        } catch (Throwable ignored) {
        }
    }

    // ---- Saved positions ----

    private static void savePositionMs(String videoId, long posMs) {
        try {
            Context ctx = PatchLabPrefs.getAppContext();
            if (ctx != null) {
                ctx.getSharedPreferences(POS_PREFS, Context.MODE_PRIVATE)
                        .edit().putLong("p_" + videoId, posMs).apply();
            }
        } catch (Throwable ignored) {
        }
    }

    private static long getSavedPositionMs(String videoId) {
        try {
            Context ctx = PatchLabPrefs.getAppContext();
            if (ctx != null) {
                return ctx.getSharedPreferences(POS_PREFS, Context.MODE_PRIVATE).getLong("p_" + videoId, 0L);
            }
        } catch (Throwable ignored) {
        }
        return 0L;
    }

    // ---- Sleep Timer ----

    public static void setSleepTimerMinutes(int minutes) {
        sleepEndOfVideo = false;
        sleepTriggeredForVideo = false;
        if (minutes <= 0) {
            sleepDeadlineElapsedMs = 0L;
            showToast(PatchLabPrefs.tr("Temporizador de apagado desactivado", "Sleep timer disabled"));
        } else {
            sleepDeadlineElapsedMs = SystemClock.elapsedRealtime() + (minutes * 60_000L);
            showToast(PatchLabPrefs.tr("Temporizador activado: ", "Sleep timer set: ") + minutes + " min");
        }
    }

    public static void setSleepTimerEndOfVideo() {
        sleepDeadlineElapsedMs = 0L;
        sleepEndOfVideo = true;
        sleepTriggeredForVideo = false;
        showToast(PatchLabPrefs.tr("Pausar al finalizar el video actual", "Pause when current video ends"));
    }

    public static String getSleepTimerStatus() {
        if (sleepEndOfVideo) return PatchLabPrefs.tr("Al terminar el video", "End of video");
        if (sleepDeadlineElapsedMs <= 0L) return PatchLabPrefs.tr("Desactivado", "Off");
        long remMs = sleepDeadlineElapsedMs - SystemClock.elapsedRealtime();
        if (remMs <= 0L) return PatchLabPrefs.tr("Desactivado", "Off");
        long remMin = (remMs + 59_999L) / 60_000L;
        return remMin + PatchLabPrefs.tr(" min restantes", " min left");
    }

    private static void checkSleepTimer(long posMs, long durMs) {
        boolean fire = false;
        if (sleepDeadlineElapsedMs > 0L && SystemClock.elapsedRealtime() >= sleepDeadlineElapsedMs) {
            sleepDeadlineElapsedMs = 0L;
            fire = true;
        } else if (sleepEndOfVideo && !sleepTriggeredForVideo && durMs > 5000L && posMs >= durMs - 1500L) {
            sleepEndOfVideo = false;
            sleepTriggeredForVideo = true;
            fire = true;
        }
        if (fire) {
            pauseMediaPlayback();
            showToast(PatchLabPrefs.tr(
                    "Temporizador de PatchLab: reproducción pausada",
                    "PatchLab sleep timer: playback paused"));
        }
    }

    private static void pauseMediaPlayback() {
        try {
            Context ctx = PatchLabPrefs.getAppContext();
            if (ctx == null) return;
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am != null) {
                long t = SystemClock.uptimeMillis();
                am.dispatchMediaKeyEvent(new KeyEvent(t, t, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PAUSE, 0));
                am.dispatchMediaKeyEvent(new KeyEvent(t, t, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PAUSE, 0));
            }
        } catch (Throwable t) {
            Log.w(TAG, "Sleep pause failed: " + t.getMessage());
        }
    }

    // ---- Touch Lock overlay ----

    public static void setTouchLocked(final boolean locked) {
        touchLocked = locked;
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                Activity act = activityRef.get();
                if (act == null || act.isFinishing()) return;
                ViewGroup root = (ViewGroup) act.findViewById(android.R.id.content);
                if (root == null) return;
                View existing = lockOverlayRef.get();
                if (existing != null && existing.getParent() instanceof ViewGroup) {
                    ((ViewGroup) existing.getParent()).removeView(existing);
                }
                lockOverlayRef = new WeakReference<View>(null);
                if (!locked) return;

                float d = act.getResources().getDisplayMetrics().density;
                FrameLayout blocker = new FrameLayout(act);
                blocker.setClickable(true);
                blocker.setFocusable(true);
                blocker.setOnTouchListener(new View.OnTouchListener() {
                    @Override public boolean onTouch(View v, MotionEvent event) { return true; }
                });

                TextView unlock = new TextView(act);
                unlock.setText(PatchLabPrefs.tr("Pantalla bloqueada · Toca para desbloquear"));
                unlock.setTextColor(0xFFF1F1F1);
                unlock.setTextSize(13f);
                unlock.setPadding(Math.round(16 * d), Math.round(10 * d), Math.round(16 * d), Math.round(10 * d));
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(0xDD1D1D1D);
                bg.setCornerRadius(20 * d);
                bg.setStroke(Math.max(1, Math.round(d)), 0xFFA8C7FA);
                unlock.setBackground(bg);
                unlock.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) { setTouchLocked(false); }
                });
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                        Gravity.TOP | Gravity.CENTER_HORIZONTAL);
                lp.topMargin = Math.round(40 * d);
                blocker.addView(unlock, lp);
                root.addView(blocker, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                lockOverlayRef = new WeakReference<View>(blocker);
            }
        });
    }

    public static boolean isTouchLocked() { return touchLocked; }

    // ---- Brightness & Volume Gesture helper ----

    public static void adjustBrightness(Activity act, float deltaFraction) {
        if (act == null || !PatchLabPrefs.isPlayerGesturesEnabled()) return;
        try {
            WindowManager.LayoutParams lp = act.getWindow().getAttributes();
            float cur = lp.screenBrightness < 0f ? 0.5f : lp.screenBrightness;
            lp.screenBrightness = Math.max(0.02f, Math.min(1.0f, cur + deltaFraction));
            act.getWindow().setAttributes(lp);
        } catch (Throwable ignored) {
        }
    }

    public static void adjustVolume(Context ctx, int direction) {
        if (ctx == null || !PatchLabPrefs.isPlayerGesturesEnabled()) return;
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am != null) {
                am.adjustStreamVolume(AudioManager.STREAM_MUSIC,
                        direction > 0 ? AudioManager.ADJUST_RAISE : AudioManager.ADJUST_LOWER,
                        AudioManager.FLAG_SHOW_UI);
            }
        } catch (Throwable ignored) {
        }
    }

    // ---- Technical Stats HUD ----

    public static void refreshStatsHudVisibility() {
        if (!PatchLabPrefs.isPlayerStatsOverlay()) {
            MAIN.post(new Runnable() {
                @Override
                public void run() {
                    TextView tv = statsOverlayRef.get();
                    if (tv != null && tv.getParent() instanceof ViewGroup) {
                        ((ViewGroup) tv.getParent()).removeView(tv);
                    }
                    statsOverlayRef = new WeakReference<TextView>(null);
                }
            });
        } else {
            updateStatsHudOnMain();
        }
    }

    private static void updateStatsHudOnMain() {
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                Activity act = activityRef.get();
                if (act == null || act.isFinishing()) return;
                ViewGroup root = (ViewGroup) act.findViewById(android.R.id.content);
                if (root == null) return;
                TextView tv = statsOverlayRef.get();
                if (tv == null || tv.getParent() == null) {
                    float d = act.getResources().getDisplayMetrics().density;
                    tv = new TextView(act);
                    tv.setTextColor(0xFFE0E0E0);
                    tv.setTextSize(10.5f);
                    tv.setTypeface(Typeface.MONOSPACE);
                    tv.setPadding(Math.round(8 * d), Math.round(5 * d), Math.round(8 * d), Math.round(5 * d));
                    GradientDrawable bg = new GradientDrawable();
                    bg.setColor(0xB8101010);
                    bg.setCornerRadius(8 * d);
                    tv.setBackground(bg);
                    FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                            Gravity.TOP | Gravity.START);
                    lp.topMargin = Math.round(48 * d);
                    lp.leftMargin = Math.round(10 * d);
                    root.addView(tv, lp);
                    statsOverlayRef = new WeakReference<TextView>(tv);
                }
                Runtime rt = Runtime.getRuntime();
                long usedMb = (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
                long maxMb = rt.maxMemory() / (1024L * 1024L);
                StringBuilder sb = new StringBuilder(140);
                sb.append("ID: ").append(activeVideoId != null ? activeVideoId : "—")
                        .append(" | ").append(formatTime(currentPosMs))
                        .append('/').append(formatTime(durationMs))
                        .append(String.format(Locale.US, " | %.2fx", getPreferredPlaybackSpeed()));
                sb.append("\nRAM: ").append(usedMb).append('/').append(maxMb)
                        .append(" MB | Net: ").append(PerformanceEngine.getConnectionLabel());
                RydEngine.VoteData vd = RydEngine.getCurrentVoteData();
                if (vd != null && vd.available && vd.dislikes >= 0) {
                    sb.append("\nRYD: +").append(RydEngine.formatCount(vd.likes, false))
                            .append(" / -").append(RydEngine.formatCount(vd.dislikes, false));
                }
                if (abStartMs >= 0L && abEndMs > abStartMs) {
                    sb.append("\nA-B: ").append(formatTime(abStartMs)).append("→").append(formatTime(abEndMs));
                }
                tv.setText(sb.toString());
            }
        });
    }

    public static String formatTime(long ms) {
        if (ms < 0L) ms = 0L;
        long totalSec = ms / 1000L;
        long h = totalSec / 3600L;
        long m = (totalSec % 3600L) / 60L;
        long s = totalSec % 60L;
        if (h > 0) return String.format(Locale.US, "%d:%02d:%02d", h, m, s);
        return String.format(Locale.US, "%02d:%02d", m, s);
    }

    private static void showToast(final String msg) {
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                Context ctx = PatchLabPrefs.getAppContext();
                if (ctx != null) Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
