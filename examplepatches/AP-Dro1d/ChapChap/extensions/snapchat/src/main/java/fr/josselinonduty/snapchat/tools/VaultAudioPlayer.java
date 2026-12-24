package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.content.Context;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * BC51 mini player for eligible saved audio in Music/SnapVault. Playback continues across screens
 * through a small overlay bar (when overlay permission exists) with pause/play and close, stops on
 * account change, completion/error or when the playing file is removed, and only accepts saved
 * SnapVault files (never ephemeral Snaps).
 */
public final class VaultAudioPlayer {
    private VaultAudioPlayer() {}

    public static final int IDLE = 0, PLAYING = 1, PAUSED = 2;

    public static final class StateMachine {
        private int state = IDLE;
        public int start() { state = PLAYING; return state; }
        public int pause() { if (state == PLAYING) state = PAUSED; return state; }
        public int toggle() {
            if (state == PLAYING) state = PAUSED;
            else if (state == PAUSED) state = PLAYING;
            return state;
        }
        public int stop() { state = IDLE; return state; }
        public int state() { return state; }
    }

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static MediaPlayer player;
    private static Context appContext;
    private static String trackName = "";
    private static String trackUri = "";
    private static String startAccount = "";
    private static boolean preparing, playing, paused;
    private static android.view.View overlayView;
    private static TextView trackView, timeView, toggleView;

    private static final Runnable ticker = new Runnable() {
        @Override public void run() {
            try {
                if (player == null) return;
                if (shouldStopForAccount(startAccount, DeletedItems.accountKey())) {
                    stopInternal();
                    return;
                }
                updateTime();
                MAIN.postDelayed(this, 500L);
            } catch (Throwable ignored) {
            }
        }
    };

    public static String formatTime(int ms) {
        int total = Math.max(0, ms) / 1000;
        return (total / 60) + ":" + String.format(java.util.Locale.US, "%02d", total % 60);
    }

    public static boolean shouldStopForAccount(String start, String now) {
        return start != null && now != null && !start.equals(now);
    }

    public static String displayName(String name) {
        return (name == null || name.trim().isEmpty()) ? "Saved audio" : name.trim();
    }

    public static synchronized void play(Context context, Uri uri, String name) {
        if (context == null || uri == null) return;
        final Context app = context.getApplicationContext();
        stopInternal();
        appContext = app;
        trackName = displayName(name);
        trackUri = uri.toString();
        startAccount = DeletedItems.accountKey();
        try {
            MediaPlayer mp = new MediaPlayer();
            mp.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build());
            mp.setDataSource(app, uri);
            mp.setOnPreparedListener(m -> {
                try {
                    if (player != m) return;
                    preparing = false;
                    playing = true;
                    paused = false;
                    m.start();
                    updateOverlay();
                    MAIN.removeCallbacks(ticker);
                    MAIN.post(ticker);
                } catch (Throwable ignored) {
                    stopInternal();
                }
            });
            mp.setOnCompletionListener(m -> stopInternal());
            mp.setOnErrorListener((m, what, extra) -> {
                stopInternal();
                return true;
            });
            player = mp;
            preparing = true;
            playing = false;
            paused = false;
            mp.prepareAsync();
            showOverlay(app);
        } catch (Throwable t) {
            stopInternal();
        }
    }

    public static synchronized void toggle() {
        try {
            if (player == null) return;
            if (playing) {
                player.pause();
                playing = false;
                paused = true;
            } else if (paused) {
                player.start();
                playing = true;
                paused = false;
            }
            updateOverlay();
        } catch (Throwable ignored) {
        }
    }

    public static synchronized void stop() {
        stopInternal();
    }

    public static synchronized void stopIfUri(Uri uri) {
        if (uri == null) return;
        if (uri.toString().equals(trackUri)) stopInternal();
    }

    public static boolean isActive() {
        return player != null;
    }

    private static void stopInternal() {
        MAIN.removeCallbacks(ticker);
        try {
            if (player != null) {
                try { player.stop(); } catch (Throwable ignored) {}
                player.release();
            }
        } catch (Throwable ignored) {
        }
        player = null;
        preparing = false;
        playing = false;
        paused = false;
        trackName = "";
        trackUri = "";
        dismissOverlay();
    }

    private static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics()));
    }

    private static void showOverlay(final Context app) {
        MAIN.post(() -> {
            try {
                dismissOverlay();
                if (!Settings.canDrawOverlays(app)) return;
                LinearLayout bar = new LinearLayout(app);
                bar.setOrientation(LinearLayout.HORIZONTAL);
                bar.setGravity(Gravity.CENTER_VERTICAL);
                bar.setPadding(dp(app, 14f), dp(app, 8f), dp(app, 10f), dp(app, 8f));
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(0xEE11151F);
                bg.setCornerRadius(dp(app, 16f));
                bg.setStroke(Math.max(1, dp(app, 1f)), 0xFF3A4356);
                bar.setBackground(bg);
                bar.setContentDescription(Loc.t("Vault mini player"));
                trackView = new TextView(app);
                trackView.setText(trackName);
                trackView.setTextColor(0xFFFFFFFF);
                trackView.setTextSize(13f);
                trackView.setSingleLine(true);
                trackView.setEllipsize(TextUtils.TruncateAt.MIDDLE);
                bar.addView(trackView, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                timeView = new TextView(app);
                timeView.setTextColor(0xFFBFC4D6);
                timeView.setTextSize(11f);
                timeView.setPadding(dp(app, 8f), 0, dp(app, 8f), 0);
                bar.addView(timeView);
                toggleView = new TextView(app);
                toggleView.setText(Loc.t("Pause"));
                toggleView.setContentDescription(Loc.t("Pause audio"));
                toggleView.setTextColor(0xFFFFFC00);
                toggleView.setTextSize(13f);
                toggleView.setPadding(dp(app, 10f), dp(app, 8f), dp(app, 10f), dp(app, 8f));
                toggleView.setClickable(true);
                toggleView.setOnClickListener(v -> toggle());
                bar.addView(toggleView);
                TextView close = new TextView(app);
                close.setText(Loc.t("Close"));
                close.setContentDescription(Loc.t("Close audio player"));
                close.setTextColor(0xFFFFFFFF);
                close.setTextSize(13f);
                close.setPadding(dp(app, 10f), dp(app, 8f), dp(app, 10f), dp(app, 8f));
                close.setClickable(true);
                close.setOnClickListener(v -> stop());
                bar.addView(close);
                WindowManager wm = (WindowManager) app.getSystemService(Context.WINDOW_SERVICE);
                if (wm == null) return;
                int type = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                        ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                        : WindowManager.LayoutParams.TYPE_PHONE;
                WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                        WindowManager.LayoutParams.MATCH_PARENT,
                        WindowManager.LayoutParams.WRAP_CONTENT,
                        type,
                        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                        PixelFormat.TRANSLUCENT);
                lp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
                lp.y = dp(app, 64f);
                wm.addView(bar, lp);
                overlayView = bar;
                updateOverlay();
            } catch (Throwable ignored) {
                overlayView = null;
            }
        });
    }

    private static void dismissOverlay() {
        if (overlayView == null) return;
        try {
            if (appContext != null) {
                WindowManager wm = (WindowManager) appContext.getSystemService(Context.WINDOW_SERVICE);
                if (wm != null) wm.removeView(overlayView);
            }
        } catch (Throwable ignored) {
        }
        overlayView = null;
        trackView = null;
        timeView = null;
        toggleView = null;
    }

    private static void updateOverlay() {
        MAIN.post(() -> {
            try {
                if (overlayView == null) return;
                if (trackView != null) trackView.setText(trackName);
                if (toggleView != null) {
                    if (preparing) {
                        toggleView.setText(Loc.t("\u2026"));
                        toggleView.setContentDescription(Loc.t("Audio loading"));
                    } else if (playing) {
                        toggleView.setText(Loc.t("Pause"));
                        toggleView.setContentDescription(Loc.t("Pause audio"));
                    } else {
                        toggleView.setText(Loc.t("Play"));
                        toggleView.setContentDescription(Loc.t("Play audio"));
                    }
                }
                updateTime();
            } catch (Throwable ignored) {
            }
        });
    }

    private static void updateTime() {
        try {
            if (timeView == null) return;
            if (preparing || player == null) {
                timeView.setText(Loc.t("Loading"));
                return;
            }
            int pos = player.getCurrentPosition();
            int dur = player.getDuration();
            timeView.setText(formatTime(pos) + Loc.t(" / ") + formatTime(dur));
        } catch (Throwable ignored) {
        }
    }

    public static String runSelfTest() {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        try {
            boolean fmt = "0:00".equals(formatTime(0)) && "1:05".equals(formatTime(65000))
                    && "61:01".equals(formatTime(3661000)) && "0:00".equals(formatTime(-50));
            sb.append((fmt ? "PASS " : "FAIL ") + "mini_player_time_format\n");
            if (fmt) pass++; else fail++;

            boolean guard = !shouldStopForAccount("acct-a", "acct-a")
                    && shouldStopForAccount("acct-a", "acct-b") && !shouldStopForAccount(null, "acct-a");
            sb.append((guard ? "PASS " : "FAIL ") + "mini_player_account_switch_stop\n");
            if (guard) pass++; else fail++;

            StateMachine sm = new StateMachine();
            boolean states = sm.start() == PLAYING && sm.pause() == PAUSED && sm.toggle() == PLAYING
                    && sm.toggle() == PAUSED && sm.stop() == IDLE && sm.pause() == IDLE;
            sb.append((states ? "PASS " : "FAIL ") + "mini_player_state_machine\n");
            if (states) pass++; else fail++;

            boolean names = "Saved audio".equals(displayName("")) && "Saved audio".equals(displayName(null))
                    && "tone.wav".equals(displayName("  tone.wav "));
            sb.append((names ? "PASS " : "FAIL ") + "mini_player_track_name_fallback\n");
            if (names) pass++; else fail++;
        } catch (Throwable e) {
            sb.append("FAIL mini_player_exception_" + e.getClass().getSimpleName() + "\n");
            fail++;
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }
}
