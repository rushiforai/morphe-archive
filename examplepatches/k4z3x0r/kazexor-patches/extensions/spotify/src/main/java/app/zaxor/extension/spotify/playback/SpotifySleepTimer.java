// extensions/spotify/src/main/java/app/zaxor/extension/spotify/playback/SpotifySleepTimer.java
// Java / Android API 26+ / Bilingual circular Sleep Timer dial, end-of-track mode & smooth 30s fade-out

package app.zaxor.extension.spotify.playback;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

import app.zaxor.extension.spotify.SpotifyI18n;
import app.zaxor.extension.spotify.SpotifyLogger;
import app.zaxor.extension.spotify.ui.SpotifyWaveVHelpers;
import app.zaxor.extension.spotify.SpotifyRuntime;
import app.zaxor.extension.spotify.SpotifySettings;

@SuppressWarnings("unused")
public final class SpotifySleepTimer {

    private static final int ACCENT = 0xFF1ED760;
    private static final long FADE_WINDOW_MS = 30_000L;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static volatile Runnable finishTask;
    private static Runnable fadeTask;
    private static long endAtUptimeMs;
    private static volatile boolean endOfTrackArmed;
    private static volatile String armedTrackUid;
    private static int savedVolumeBeforeFade = -1;

    private SpotifySleepTimer() {
    }

    public static boolean isRunning() {
        return finishTask != null || endOfTrackArmed;
    }

    public static boolean isEndOfTrackArmed() {
        return endOfTrackArmed;
    }

    public static long remainingMillis() {
        return finishTask == null ? 0L : Math.max(0L, endAtUptimeMs - SystemClock.uptimeMillis());
    }

    public static String formatMinutes(int minutes, boolean vi) {
        if (minutes < 60) {
            return minutes + (vi ? " phút" : " min");
        }
        int h = minutes / 60;
        int m = minutes % 60;
        if (m == 0) return h + (vi ? " giờ" : " hr");
        return h + (vi ? "g " : "h ") + m + (vi ? "p" : "m");
    }

    public static void start(Context context, int minutes) {
        if (context == null || minutes <= 0 || !SpotifySettings.isActive("sleep_timer_studio")) return;
        Context app = context.getApplicationContext();
        cancelInternal(app);
        SpotifySettings.setSleepLastMinutes(minutes);
        long delayMs = minutes * 60_000L;
        endAtUptimeMs = SystemClock.uptimeMillis() + delayMs;
        schedule(app, delayMs);
        SpotifyRuntime.updateFloatingPillBadge();
        String fmt = formatMinutes(minutes, SpotifyI18n.isVietnamese());
        Toast.makeText(app, SpotifyI18n.t("Sleep timer: pausing in " + fmt, "Hẹn giờ ngủ: dừng nhạc sau " + fmt),
                Toast.LENGTH_SHORT).show();
        SpotifyLogger.info("Sleep timer started for " + minutes + " min");
    }

    public static void startEndOfTrack(Context context) {
        if (context == null || !SpotifySettings.isActive("sleep_timer_studio")) return;
        Context app = context.getApplicationContext();
        cancelInternal(app);
        endOfTrackArmed = true;
        SpotifyEsperanto.PlayerState st = SpotifyPlayerBridge.lastState();
        armedTrackUid = st != null ? st.trackUid : null;
        SpotifyRuntime.updateFloatingPillBadge();
        Toast.makeText(app, SpotifyI18n.t("Will pause at the end of this track", "Sẽ tự dừng khi hết bài hiện tại"),
                Toast.LENGTH_SHORT).show();
        SpotifyLogger.info("Sleep timer armed for end of current track");
    }

    public static void extend(Context context, int minutes) {
        if (context == null || minutes <= 0 || finishTask == null || !SpotifySettings.isActive("sleep_timer_studio")) return;
        Context app = context.getApplicationContext();
        long left = remainingMillis();
        cancelInternal(app);
        long nextDelay = left + minutes * 60_000L;
        endAtUptimeMs = SystemClock.uptimeMillis() + nextDelay;
        schedule(app, nextDelay);
        SpotifyRuntime.updateFloatingPillBadge();
        Toast.makeText(app, SpotifyI18n.t("Sleep timer extended +" + minutes + " min", "Đã gia hạn thêm +" + minutes + " phút"),
                Toast.LENGTH_SHORT).show();
    }

    public static void cancelSilently(Context context) {
        Context app = context != null ? context.getApplicationContext() : SpotifySettings.getAppContext();
        cancelInternal(app);
        SpotifyRuntime.updateFloatingPillBadge();
    }

    public static void stop(Context context) {
        Context app = context != null ? context.getApplicationContext() : SpotifySettings.getAppContext();
        boolean wasRunning = isRunning();
        cancelInternal(app);
        SpotifyRuntime.updateFloatingPillBadge();
        if (app != null) {
            Toast.makeText(app, wasRunning
                    ? SpotifyI18n.t("Sleep timer stopped", "Đã tắt hẹn giờ ngủ")
                    : SpotifyI18n.t("Sleep timer is not running", "Hẹn giờ ngủ chưa bật"), Toast.LENGTH_SHORT).show();
        }
    }

    /** Cancels any active timer silently when Sleep Timer feature is disabled or Master Paused. */
    public static void cancelIfDisabled() {
        if (!SpotifySettings.isActive("sleep_timer_studio") && isRunning()) {
            cancelInternal(SpotifySettings.getAppContext());
            SpotifyRuntime.updateFloatingPillBadge();
        }
    }

    static void onPlayerState(SpotifyEsperanto.PlayerState state) {
        if (!SpotifySettings.isActive("sleep_timer_studio")) {
            cancelIfDisabled();
            return;
        }
        if (!endOfTrackArmed || state == null || state.trackUid == null) return;
        if (armedTrackUid == null) {
            armedTrackUid = state.trackUid;
            return;
        }
        if (!armedTrackUid.equals(state.trackUid)) {
            endOfTrackArmed = false;
            armedTrackUid = null;
            Context app = SpotifySettings.getAppContext();
            MAIN.post(() -> {
                SpotifyRuntime.updateFloatingPillBadge();
                SpotifyPlaybackExtras.pausePlayback(app);
                if (app != null) {
                    Toast.makeText(app, SpotifyI18n.t("Sleep timer: paused at end of track",
                            "Hẹn giờ ngủ: đã dừng ở cuối bài"), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private static int[] parseFavoriteMinutes(String csv) {
        java.util.List<Integer> list = new java.util.ArrayList<>();
        if (csv != null) {
            for (String part : csv.split(",")) {
                try {
                    int m = Integer.parseInt(part.trim());
                    if (m >= 1 && m <= 180 && !list.contains(m)) {
                        list.add(m);
                        if (list.size() >= 6) break;
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        if (list.isEmpty()) return new int[]{15, 30, 45, 60};
        int[] out = new int[list.size()];
        for (int i = 0; i < list.size(); i++) out[i] = list.get(i);
        return out;
    }

    private static void schedule(Context app, long delayMs) {
        finishTask = () -> {
            if (!SpotifySettings.isActive("sleep_timer_studio")) {
                cancelSilently(app);
                return;
            }
            finishTask = null;
            if (fadeTask != null) {
                MAIN.removeCallbacks(fadeTask);
                fadeTask = null;
            }
            SpotifyPlaybackExtras.pausePlayback(app);
            SpotifyRuntime.updateFloatingPillBadge();
            MAIN.postDelayed(() -> restoreVolume(app), 1000L);
            SpotifyLogger.info("Sleep timer expired and paused playback");
        };
        MAIN.postDelayed(finishTask, delayMs);

        fadeTask = new Runnable() {
            @Override public void run() {
                if (finishTask == null) return;
                if (!SpotifySettings.isActive("sleep_timer_studio")) {
                    cancelSilently(app);
                    return;
                }
                long left = remainingMillis();
                SpotifyRuntime.updateFloatingPillBadge();
                if (left <= 0L) return;
                long fadeWindow = SpotifyWaveVHelpers.getEffectiveFadeWindowMs();
                boolean gentleActive = SpotifySettings.isActive("sleep_timer_gentle_fadeout");
                if ((SpotifySettings.isSleepFadeOutEnabled() || gentleActive) && left <= fadeWindow) {
                    float gain = SpotifyWaveVHelpers.computeGentleCosineGain(left);
                    applyFadeVolume(app, Math.max(0.02f, gain));
                    MAIN.postDelayed(this, gentleActive ? 500L : 1000L);
                } else {
                    MAIN.postDelayed(this, Math.min(15_000L, Math.max(1000L, left - fadeWindow)));
                }
            }
        };
        MAIN.postDelayed(fadeTask, Math.min(1000L, delayMs));
    }

    private static void cancelInternal(Context app) {
        if (finishTask != null) {
            MAIN.removeCallbacks(finishTask);
            finishTask = null;
        }
        if (fadeTask != null) {
            MAIN.removeCallbacks(fadeTask);
            fadeTask = null;
        }
        endOfTrackArmed = false;
        armedTrackUid = null;
        endAtUptimeMs = 0L;
        restoreVolume(app);
    }

    private static void applyFadeVolume(Context app, float fraction) {
        if (app == null) return;
        try {
            AudioManager am = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;
            if (savedVolumeBeforeFade < 0) {
                savedVolumeBeforeFade = am.getStreamVolume(AudioManager.STREAM_MUSIC);
            }
            int target = Math.max(0, Math.round(savedVolumeBeforeFade * fraction));
            am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0);
        } catch (Throwable ignored) {
        }
    }

    private static void restoreVolume(Context app) {
        if (savedVolumeBeforeFade < 0 || app == null) return;
        int orig = savedVolumeBeforeFade;
        savedVolumeBeforeFade = -1;
        try {
            AudioManager am = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
            if (am != null) am.setStreamVolume(AudioManager.STREAM_MUSIC, orig, 0);
        } catch (Throwable ignored) {
        }
    }

    /** Displays the interactive Spotify-Emerald circular Sleep Timer dialog. */
    public static void showDialog(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!SpotifySettings.isActive("sleep_timer_studio")) {
            cancelIfDisabled();
            Toast.makeText(activity, SpotifyI18n.t(
                    "Sleep Timer Studio is disabled or Master Paused",
                    "Hẹn giờ ngủ đang tắt hoặc đang bật Tạm dừng toàn bộ"), Toast.LENGTH_SHORT).show();
            return;
        }
        final float density = activity.getResources().getDisplayMetrics().density;
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(density, 20), dp(density, 18), dp(density, 20), dp(density, 18));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF121614);
        bg.setCornerRadius(dp(density, 24));
        bg.setStroke(dp(density, 1), 0xFF1F2D26);
        root.setBackground(bg);

        TextView title = new TextView(activity);
        title.setText(SpotifyI18n.t("Sleep Timer Studio", "Đồng hồ Hẹn giờ ngủ"));
        title.setTextColor(Color.WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        final int[] selectedMinutes = {SpotifySettings.getSleepLastMinutes()};
        CircularDialView dial = new CircularDialView(activity, selectedMinutes[0]);
        int dialPx = dp(density, 220);
        LinearLayout.LayoutParams dialLp = new LinearLayout.LayoutParams(dialPx, dialPx);
        dialLp.gravity = Gravity.CENTER_HORIZONTAL;
        dialLp.topMargin = dp(density, 12);
        root.addView(dial, dialLp);

        dial.setOnMinutesChanged(m -> selectedMinutes[0] = m);
        dial.setOnCenterClick(() -> {
            if (isRunning()) {
                stop(activity);
            } else {
                start(activity, selectedMinutes[0]);
            }
            dialog.dismiss();
        });

        // Quick preset chips parsed from configurable SpotifySettings.getSleepFavorites()
        LinearLayout presets = new LinearLayout(activity);
        presets.setOrientation(LinearLayout.HORIZONTAL);
        presets.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams presetsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        presetsLp.topMargin = dp(density, 10);
        int[] favoriteMins = parseFavoriteMinutes(SpotifySettings.getSleepFavorites());
        for (int min : favoriteMins) {
            TextView chip = makeChip(activity, density, min + (SpotifyI18n.isVietnamese() ? "p" : "m"), 0xFF1E2622, Color.WHITE);
            chip.setOnClickListener(v -> {
                selectedMinutes[0] = min;
                dial.setMinutes(min);
            });
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.leftMargin = dp(density, 5);
            clp.rightMargin = dp(density, 5);
            presets.addView(chip, clp);
        }
        root.addView(presets, presetsLp);

        CheckBox fadeBox = new CheckBox(activity);
        fadeBox.setText(SpotifyI18n.t("Smooth 30s audio fade-out", "Giảm dần âm lượng êm ái 30 giây cuối"));
        fadeBox.setTextColor(0xFFD0DCD4);
        fadeBox.setButtonTintList(android.content.res.ColorStateList.valueOf(ACCENT));
        fadeBox.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        fadeBox.setChecked(SpotifySettings.isSleepFadeOutEnabled());
        fadeBox.setOnCheckedChangeListener((b, checked) -> SpotifySettings.setSleepFadeOutEnabled(checked));
        LinearLayout.LayoutParams fadeLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        fadeLp.topMargin = dp(density, 8);
        root.addView(fadeBox, fadeLp);

        // Action row: End of track | +5 min | Start / Stop
        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams actLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actLp.topMargin = dp(density, 12);

        TextView eotBtn = makeChip(activity, density,
                SpotifyI18n.t("End of track", "Hết bài này"), 0xFF23302A, Color.WHITE);
        eotBtn.setOnClickListener(v -> {
            startEndOfTrack(activity);
            dialog.dismiss();
        });
        actions.addView(eotBtn);

        if (finishTask != null) {
            TextView extBtn = makeChip(activity, density, "+5m", 0xFF23302A, ACCENT);
            LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            elp.leftMargin = dp(density, 8);
            extBtn.setOnClickListener(v -> {
                extend(activity, 5);
                dialog.dismiss();
            });
            actions.addView(extBtn, elp);
        }

        TextView goBtn = makeChip(activity, density,
                isRunning() ? SpotifyI18n.t("Stop", "Tắt hẹn giờ") : SpotifyI18n.t("Start", "Bắt đầu"),
                ACCENT, 0xFF0A120D);
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        glp.leftMargin = dp(density, 8);
        goBtn.setOnClickListener(v -> {
            if (isRunning()) stop(activity); else start(activity, selectedMinutes[0]);
            dialog.dismiss();
        });
        actions.addView(goBtn, glp);
        root.addView(actions, actLp);

        dialog.setContentView(root);
        Window w = dialog.getWindow();
        if (w != null) {
            DisplayMetrics dm = activity.getResources().getDisplayMetrics();
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setLayout(Math.min(dp(density, 360), dm.widthPixels - dp(density, 28)), ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        app.zaxor.extension.spotify.ui.SpotifyAppLock.secureDialog(dialog);
        dialog.show();
    }

    private static TextView makeChip(Context ctx, float d, String text, int fill, int fg) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(fg);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(dp(d, 14), dp(d, 8), dp(d, 14), dp(d, 8));
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(d, 16));
        tv.setBackground(g);
        return tv;
    }

    private static int dp(float d, float v) {
        return Math.round(v * d);
    }

    public static final class CircularDialView extends View {
        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint knobPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint subPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF oval = new RectF();
        private int minutes;
        private java.util.function.IntConsumer onMinutesChanged;
        private Runnable onCenterClick;
        private final Runnable tickRunnable = new Runnable() {
            @Override
            public void run() {
                if (isAttachedToWindow() && isRunning() && !isEndOfTrackArmed()) {
                    invalidate();
                    postDelayed(this, 1000L);
                }
            }
        };

        public CircularDialView(Context context, int initialMinutes) {
            super(context);
            this.minutes = Math.max(5, Math.min(180, initialMinutes));
            float d = context.getResources().getDisplayMetrics().density;
            trackPaint.setStyle(Paint.Style.STROKE);
            trackPaint.setStrokeWidth(14 * d);
            trackPaint.setColor(0xFF222E27);

            arcPaint.setStyle(Paint.Style.STROKE);
            arcPaint.setStrokeCap(Paint.Cap.ROUND);
            arcPaint.setStrokeWidth(14 * d);
            arcPaint.setColor(ACCENT);

            knobPaint.setStyle(Paint.Style.FILL);
            knobPaint.setColor(Color.WHITE);

            textPaint.setColor(Color.WHITE);
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setTextSize(28 * d);
            textPaint.setTypeface(Typeface.DEFAULT_BOLD);

            subPaint.setColor(0xFF9EB3A6);
            subPaint.setTextAlign(Paint.Align.CENTER);
            subPaint.setTextSize(11.5f * d);
        }

        public void setMinutes(int m) {
            this.minutes = Math.max(5, Math.min(180, m));
            invalidate();
        }

        public void setOnMinutesChanged(java.util.function.IntConsumer listener) {
            this.onMinutesChanged = listener;
        }

        public void setOnCenterClick(Runnable listener) {
            this.onCenterClick = listener;
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (isRunning() && !isEndOfTrackArmed()) {
                removeCallbacks(tickRunnable);
                postDelayed(tickRunnable, 1000L);
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            removeCallbacks(tickRunnable);
            super.onDetachedFromWindow();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            float cx = w / 2f;
            float cy = h / 2f;
            float pad = trackPaint.getStrokeWidth() + 10f;
            float radius = Math.min(cx, cy) - pad;
            oval.set(cx - radius, cy - radius, cx + radius, cy + radius);

            canvas.drawCircle(cx, cy, radius, trackPaint);
            float sweep = (minutes / 180f) * 360f;
            canvas.drawArc(oval, -90f, sweep, false, arcPaint);

            double rad = Math.toRadians(-90.0 + sweep);
            float kx = cx + (float) (radius * Math.cos(rad));
            float ky = cy + (float) (radius * Math.sin(rad));
            canvas.drawCircle(kx, ky, trackPaint.getStrokeWidth() * 0.45f, knobPaint);

            String label = isRunning()
                    ? (isEndOfTrackArmed() ? "EoT" : formatRemaining())
                    : formatMinutes(minutes, SpotifyI18n.isVietnamese());
            canvas.drawText(label, cx, cy + textPaint.getTextSize() * 0.25f, textPaint);
            canvas.drawText(
                    isRunning() ? SpotifyI18n.t("Tap to stop", "Chạm để tắt") : SpotifyI18n.t("Drag ring · Tap center", "Xoay vòng · Chạm tâm"),
                    cx, cy + textPaint.getTextSize() * 0.95f, subPaint);
        }

        private String formatRemaining() {
            long secs = remainingMillis() / 1000L;
            return String.format(Locale.US, "%02d:%02d", secs / 60L, secs % 60L);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            float dx = event.getX() - getWidth() / 2f;
            float dy = event.getY() - getHeight() / 2f;
            float dist = (float) Math.hypot(dx, dy);
            float innerRadius = Math.min(getWidth(), getHeight()) * 0.27f;
            if (event.getAction() == MotionEvent.ACTION_UP && dist < innerRadius) {
                if (onCenterClick != null) onCenterClick.run();
                return true;
            }
            if (event.getAction() == MotionEvent.ACTION_DOWN || event.getAction() == MotionEvent.ACTION_MOVE) {
                if (dist >= innerRadius) {
                    double deg = Math.toDegrees(Math.atan2(dy, dx)) + 90.0;
                    if (deg < 0) deg += 360.0;
                    int mins = Math.max(5, Math.min(180, (int) (Math.round((deg / 360.0) * 36.0) * 5)));
                    if (mins != minutes) {
                        minutes = mins;
                        if (onMinutesChanged != null) onMinutesChanged.accept(mins);
                        invalidate();
                    }
                    return true;
                }
            }
            return true;
        }
    }
}
