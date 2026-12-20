package app.template.extension;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.media.audiofx.LoudnessEnhancer;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;

/**
 * Vertical swipes on the player: right half = volume (up to 150%), left half = brightness
 * (swiping below the minimum switches to automatic brightness).
 */
@SuppressWarnings("unused")
public final class SwipeGestures {
    private static final float MAX_LEVEL_WITH_BOOST = 1.5f;
    private static final int MILLIBELS_PER_BOOST_PERCENT = 7;
    private static final float AUTO_BRIGHTNESS_LEVEL = -0.08f;
    private static final long HUD_HIDE_DELAY_MS = 900L;

    private static final int ACCENT = 0xFF9D7BFF;
    private static final int AMBER = 0xFFFFB74D;

    private static final int MODE_NONE = 0;
    private static final int MODE_IGNORED = 1;
    private static final int MODE_VOLUME = 2;
    private static final int MODE_BRIGHTNESS = 3;

    private static final Handler HANDLER = new Handler(Looper.getMainLooper());

    private static long gestureStart = -1L;
    private static int mode = MODE_NONE;
    private static float level;

    private static int audioSessionId = 0;
    private static LoudnessEnhancer enhancer;
    private static int enhancerSession = -1;
    private static int boostPercent = 0;

    private static WeakReference<HudPill> hudRef = new WeakReference<HudPill>(null);

    private static final Runnable HIDE_HUD = new Runnable() {
        @Override
        public void run() {
            HudPill pill = hudRef.get();
            if (pill != null) pill.setVisibility(View.GONE);
        }
    };

    private SwipeGestures() {
    }

    /** Called by the patch right after the player creates its audio session id. */
    public static void onAudioSessionId(int sessionId) {
        try {
            audioSessionId = sessionId;
            if (enhancer != null && enhancerSession != sessionId) {
                try {
                    enhancer.release();
                } catch (Throwable ignored) {
                }
                enhancer = null;
                enhancerSession = -1;
            }
            // Keep the chosen boost for the next video, which gets a new player and audio session.
            if (boostPercent > 0 && sessionId != 0 && ensureEnhancerForSession(sessionId)) {
                applyBoost(boostPercent);
            }
        } catch (Throwable ignored) {
        }
    }

    /** Called from CinemanaPlayerView.onScroll. Returns true when the swipe was used. */
    public static boolean onScroll(View view, MotionEvent e1, MotionEvent e2, float distanceX, float distanceY) {
        try {
            if (e1 == null || e2 == null || e2.getPointerCount() > 1) return false;

            if (e1.getEventTime() != gestureStart) {
                gestureStart = e1.getEventTime();
                mode = startGesture(view, e1, e2);
            }

            if (mode == MODE_VOLUME || mode == MODE_BRIGHTNESS) {
                float fraction=Preferences84.get(view.getContext(),mode==MODE_VOLUME
                        ?Preferences84.Option.VOLUME_SENSITIVITY:Preferences84.Option.BRIGHTNESS_SENSITIVITY)/100f;
                float height = view.getHeight() * fraction;
                if (height <= 0f) return false;
                float delta = distanceY / height;
                if (mode == MODE_VOLUME) {
                    changeVolume(view, delta);
                } else {
                    changeBrightness(view, delta);
                }
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static int startGesture(View view, MotionEvent e1, MotionEvent e2) {
        float margin = dp(view.getContext(), Preferences84.get(view.getContext(),Preferences84.Option.EDGE));
        float x = e1.getX();
        int width = view.getWidth();
        if (x < margin || x > width - margin) return MODE_IGNORED;

        float dx = Math.abs(e2.getX() - e1.getX());
        float dy = Math.abs(e2.getY() - e1.getY());
        if (dy <= dx) return MODE_IGNORED;

        if ((x < width / 2f) != Preferences84.enabled(view.getContext(),Preferences84.Option.SWAP_SIDES)) {
            if(!Preferences84.enabled(view.getContext(),Preferences84.Option.BRIGHTNESS))return MODE_IGNORED;
            Activity activity = findActivity(view.getContext());
            if (activity == null) return MODE_IGNORED;
            float current = activity.getWindow().getAttributes().screenBrightness;
            level = current < 0f ? systemBrightness(view.getContext()) : current;
            return MODE_BRIGHTNESS;
        }

        if(!Preferences84.enabled(view.getContext(),Preferences84.Option.VOLUME))return MODE_IGNORED;
        AudioManager am = (AudioManager) view.getContext().getSystemService(Context.AUDIO_SERVICE);
        if (am == null) return MODE_IGNORED;
        int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        float base = max > 0 ? am.getStreamVolume(AudioManager.STREAM_MUSIC) / (float) max : 0f;
        level = base >= 1f && boostPercent > 0 ? 1f + boostPercent / 100f : base;
        return MODE_VOLUME;
    }

    private static void changeVolume(View view, float delta) {
        AudioManager am = (AudioManager) view.getContext().getSystemService(Context.AUDIO_SERVICE);
        if (am == null) return;

        boolean boostOk = Preferences84.enabled(view.getContext(),Preferences84.Option.BOOST) && ensureEnhancer();
        float maxLevel = boostOk ? MAX_LEVEL_WITH_BOOST : 1f;
        level = Math.max(0f, Math.min(maxLevel, level + delta));

        int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        am.setStreamVolume(AudioManager.STREAM_MUSIC, Math.round(Math.min(level, 1f) * max), 0);

        boostPercent = Math.round(Math.max(0f, level - 1f) * 100f);
        applyBoost(boostPercent);

        showHud(view,
                level <= 0.001f ? IconView.VOLUME_OFF : IconView.VOLUME,
                level / maxLevel,
                level > 1f ? AMBER : Appearance85.playerAccent(ACCENT),
                Math.round(level * 100f) + "%");
    }

    private static void changeBrightness(View view, float delta) {
        Activity activity = findActivity(view.getContext());
        if (activity == null) return;

        level = Math.max(Preferences84.enabled(view.getContext(),Preferences84.Option.AUTO_BRIGHTNESS)?AUTO_BRIGHTNESS_LEVEL:0.01f, Math.min(1f, level + delta));
        Window window = activity.getWindow();
        WindowManager.LayoutParams params = window.getAttributes();

        if (level < 0f) {
            params.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
            window.setAttributes(params);
            String auto = "ar".equals(activity.getResources().getConfiguration().getLocales().get(0).getLanguage()) ? "\u062A\u0644\u0642\u0627\u0626\u064A" : "Auto";
            showHud(view, IconView.BRIGHTNESS_AUTO, 0f, Appearance85.playerAccent(ACCENT), auto);
        } else {
            float value = Math.max(0.01f, level);
            params.screenBrightness = value;
            window.setAttributes(params);
            showHud(view, IconView.BRIGHTNESS, value, Appearance85.playerAccent(ACCENT), Math.round(value * 100f) + "%");
        }
    }

    private static float systemBrightness(Context context) {
        try {
            int value = Settings.System.getInt(context.getContentResolver(), Settings.System.SCREEN_BRIGHTNESS);
            return Math.max(0.01f, Math.min(1f, value / 255f));
        } catch (Throwable t) {
            return 0.5f;
        }
    }

    // ---------------------------------------------------------------- volume boost

    private static boolean ensureEnhancer() {
        return audioSessionId != 0 && ensureEnhancerForSession(audioSessionId);
    }

    private static boolean ensureEnhancerForSession(int session) {
        if (enhancer != null && enhancerSession == session) return true;
        try {
            if (enhancer != null) enhancer.release();
        } catch (Throwable ignored) {
        }
        try {
            enhancer = new LoudnessEnhancer(session);
            enhancerSession = session;
            return true;
        } catch (Throwable t) {
            enhancer = null;
            enhancerSession = -1;
            return false;
        }
    }

    static void clearBoost84(){boostPercent=0;applyBoost(0);}

    private static void applyBoost(int percent) {
        if (enhancer == null) return;
        try {
            if (percent > 0) {
                enhancer.setTargetGain(percent * MILLIBELS_PER_BOOST_PERCENT);
                enhancer.setEnabled(true);
            } else {
                enhancer.setEnabled(false);
            }
        } catch (Throwable ignored) {
        }
    }

    // ---------------------------------------------------------------- HUD

    private static void showHud(View view, int icon, float fraction, int barColor, String label) {
        if (!(view instanceof ViewGroup)) return;
        ViewGroup parent = (ViewGroup) view;

        HudPill pill = hudRef.get();
        if (pill == null || pill.getParent() != parent) {
            pill = new HudPill(view.getContext());
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.CENTER_HORIZONTAL);
            params.topMargin = dp(view.getContext(), 36f);
            parent.addView(pill, params);
            hudRef = new WeakReference<HudPill>(pill);
        }

        pill.icon.setType(icon);
        pill.bar.set(fraction, barColor);
        pill.label.setText(label);
        pill.setVisibility(View.VISIBLE);
        pill.bringToFront();
        HANDLER.removeCallbacks(HIDE_HUD);
        HANDLER.postDelayed(HIDE_HUD, HUD_HIDE_DELAY_MS);
    }

    /** Glass pill: icon, thin progress bar and percentage, like the HUD of the local player app. */
    private static final class HudPill extends LinearLayout {
        final IconView icon;
        final BarView bar;
        final TextView label;

        HudPill(Context context) {
            super(context);
            setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
            setOrientation(HORIZONTAL);
            setGravity(Gravity.CENTER_VERTICAL);
            float density = context.getResources().getDisplayMetrics().density;
            setPadding(dp(context, 16f), dp(context, 10f), dp(context, 16f), dp(context, 10f));

            GradientDrawable background = new GradientDrawable();
            background.setColor(0xC715151C);
            background.setCornerRadius(dp(context, 20f));
            background.setStroke(Math.max(1, Math.round(0.75f * density)), 0x24FFFFFF);
            setBackground(background);
            setElevation(dp(context, 6f));

            icon = new IconView(context);
            addView(icon, new LinearLayout.LayoutParams(dp(context, 20f), dp(context, 20f)));

            bar = new BarView(context);
            LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(dp(context, 116f), dp(context, 4f));
            barParams.leftMargin = dp(context, 12f);
            barParams.rightMargin = dp(context, 12f);
            addView(bar, barParams);

            label = new TextView(context);
            label.setTextColor(Color.WHITE);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            label.setTypeface(Typeface.DEFAULT_BOLD);
            label.setMinWidth(dp(context, 40f));
            addView(label, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
    }

    private static final class BarView extends View {
        private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float fraction;

        BarView(Context context) {
            super(context);
            track.setColor(0x33FFFFFF);
            fill.setColor(Appearance85.playerAccent(ACCENT));
        }

        void set(float fraction, int color) {
            this.fraction = Math.max(0f, Math.min(1f, fraction));
            fill.setColor(color);
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            float r = h / 2f;
            canvas.drawRoundRect(0f, 0f, w, h, r, r, track);
            if (fraction > 0f) {
                canvas.drawRoundRect(0f, 0f, Math.max(h, w * fraction), h, r, r, fill);
            }
        }
    }

    /** Small icons drawn in code (speaker, muted speaker, sun, sun with A). */
    private static final class IconView extends View {
        static final int VOLUME = 0;
        static final int VOLUME_OFF = 1;
        static final int BRIGHTNESS = 2;
        static final int BRIGHTNESS_AUTO = 3;

        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int type = VOLUME;

        IconView(Context context) {
            super(context);
            fill.setColor(Color.WHITE);
            fill.setStyle(Paint.Style.FILL);
            stroke.setColor(Color.WHITE);
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeCap(Paint.Cap.ROUND);
            stroke.setStrokeWidth(2f);
            text.setColor(Color.WHITE);
            text.setTextAlign(Paint.Align.CENTER);
            text.setTypeface(Typeface.DEFAULT_BOLD);
            text.setTextSize(8.5f);
        }

        void setType(int type) {
            if (this.type != type) {
                this.type = type;
                invalidate();
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float scale = Math.min(getWidth(), getHeight()) / 24f;
            canvas.save();
            canvas.scale(scale, scale);
            if (type == VOLUME || type == VOLUME_OFF) {
                drawSpeaker(canvas);
            } else {
                drawSun(canvas, type == BRIGHTNESS_AUTO);
            }
            canvas.restore();
        }

        private void drawSpeaker(Canvas canvas) {
            Path body = new Path();
            body.moveTo(3f, 9f);
            body.lineTo(7f, 9f);
            body.lineTo(12f, 4f);
            body.lineTo(12f, 20f);
            body.lineTo(7f, 15f);
            body.lineTo(3f, 15f);
            body.close();
            canvas.drawPath(body, fill);

            if (type == VOLUME_OFF) {
                canvas.drawLine(15.5f, 9.5f, 21f, 15f, stroke);
                canvas.drawLine(21f, 9.5f, 15.5f, 15f, stroke);
            } else {
                canvas.drawArc(new RectF(12f - 4.5f, 12f - 4.5f, 12f + 4.5f, 12f + 4.5f), -45f, 90f, false, stroke);
                canvas.drawArc(new RectF(12f - 8f, 12f - 8f, 12f + 8f, 12f + 8f), -45f, 90f, false, stroke);
            }
        }

        private void drawSun(Canvas canvas, boolean auto) {
            for (int i = 0; i < 8; i++) {
                double angle = i * Math.PI / 4.0;
                float cos = (float) Math.cos(angle);
                float sin = (float) Math.sin(angle);
                canvas.drawLine(12f + cos * 7.6f, 12f + sin * 7.6f, 12f + cos * 10.4f, 12f + sin * 10.4f, stroke);
            }
            if (auto) {
                canvas.drawCircle(12f, 12f, 5.2f, stroke);
                float y = 12f - (text.ascent() + text.descent()) / 2f;
                canvas.drawText("A", 12f, y, text);
            } else {
                canvas.drawCircle(12f, 12f, 4.4f, fill);
            }
        }
    }

    // ---------------------------------------------------------------- helpers

    private static Activity findActivity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    private static int dp(Context context, float value) {
        return (int) (value * context.getResources().getDisplayMetrics().density + 0.5f);
    }
}
