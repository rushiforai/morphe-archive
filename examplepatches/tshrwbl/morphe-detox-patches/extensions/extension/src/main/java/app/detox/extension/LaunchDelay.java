package app.detox.extension;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.SocketAddress;
import java.net.URI;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Adds a fully opaque, silent breathing pause when opening the app fresh (or returning after a cooldown),
 * without interrupting in-app navigation or quick app switches.
 */
@SuppressWarnings("unused")
public final class LaunchDelay {

    private static final String TAG = "DetoxLaunchDelay";
    private static final String PREFS_NAME = "detox_launch_delay";
    private static final String KEY_DATE = "open_date";
    private static final String KEY_COUNT = "open_count";
    private static final String OVERLAY_TAG = "detox_launch_delay_overlay";

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Proxy DEAD_PROXY = new Proxy(
            Proxy.Type.HTTP,
            InetSocketAddress.createUnresolved("127.0.0.1", 9)
    );
    private static final ProxySelector BLOCKING_PROXY_SELECTOR = new ProxySelector() {
        @Override
        public List<Proxy> select(URI uri) {
            return Collections.singletonList(DEAD_PROXY);
        }

        @Override
        public void connectFailed(URI uri, SocketAddress sa, IOException ioe) {
            // Expected while launch pause is active.
        }
    };

    private static boolean installed = false;
    private static int startedActivities = 0;
    private static long lastBackgroundElapsedMs = 0L;
    private static boolean hasCompletedFirstPause = false;
    private static boolean pausePending = false;
    private static int activeRemainingSeconds = 0;

    private static WeakReference<View> currentOverlayRef = new WeakReference<>(null);
    private static WeakReference<Activity> currentActivityRef = new WeakReference<>(null);
    private static final Map<View, Integer> hiddenSiblingVisibility = new WeakHashMap<>();

    private static Runnable activeTickRunnable = null;
    private static Animator activePulseAnimator = null;

    // Audio suppression state (idempotently restored on dismiss / background).
    private static boolean audioSilenced = false;
    private static boolean weMutedMediaStream = false;
    private static AudioManager activeAudioManager = null;
    private static AudioFocusRequest activeFocusRequest = null;

    // Best-effort in-process network block state (restored on dismiss / background).
    private static boolean networkBlocked = false;
    private static ProxySelector savedProxySelector = null;

    private LaunchDelay() {
    }

    public static void install(Application application) {
        if (application == null || installed) {
            return;
        }
        installed = true;

        try {
            application.registerActivityLifecycleCallbacks(new LifecycleHook());
            Log.d(TAG, "Installed lifecycle hook for " + application.getPackageName());
        } catch (Throwable t) {
            Log.w(TAG, "Failed to install lifecycle hook", t);
        }
    }

    private static int getDelaySeconds() {
        int seconds = LaunchDelayConfig.getDelaySeconds();
        return Math.max(1, Math.min(60, seconds));
    }

    private static long getCooldownMs() {
        int seconds = LaunchDelayConfig.getCooldownSeconds();
        return Math.max(0, seconds) * 1000L;
    }

    private static boolean shouldShowPauseOnForeground() {
        if (!hasCompletedFirstPause || pausePending) {
            return true;
        }
        long cooldownMs = getCooldownMs();
        if (cooldownMs == 0L || lastBackgroundElapsedMs <= 0L) {
            return true;
        }
        return (SystemClock.elapsedRealtime() - lastBackgroundElapsedMs) >= cooldownMs;
    }

    private static void engageGuards(Context context) {
        if (LaunchDelayConfig.getBlockNetwork() && !networkBlocked) {
            try {
                savedProxySelector = ProxySelector.getDefault();
                ProxySelector.setDefault(BLOCKING_PROXY_SELECTOR);
                networkBlocked = true;
                Log.d(TAG, "Engaged in-process network block");
            } catch (Throwable t) {
                Log.w(TAG, "Could not set blocking ProxySelector", t);
            }
        }

        if (LaunchDelayConfig.getSilenceAudio() && !audioSilenced) {
            try {
                AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
                if (am != null) {
                    activeAudioManager = am;
                    try {
                        AudioAttributes attrs = new AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                .build();
                        AudioFocusRequest request = new AudioFocusRequest.Builder(
                                AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE
                        )
                                .setAudioAttributes(attrs)
                                .setOnAudioFocusChangeListener(focusChange -> {
                                }, MAIN_HANDLER)
                                .build();
                        am.requestAudioFocus(request);
                        activeFocusRequest = request;
                    } catch (Throwable t) {
                        Log.w(TAG, "Could not request audio focus", t);
                    }

                    try {
                        if (!am.isStreamMute(AudioManager.STREAM_MUSIC)) {
                            am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_MUTE, 0);
                            weMutedMediaStream = true;
                        }
                    } catch (Throwable t) {
                        Log.w(TAG, "Could not mute media stream", t);
                    }

                    audioSilenced = true;
                    Log.d(TAG, "Silenced audio (mutedStream=" + weMutedMediaStream
                            + ", focus=" + (activeFocusRequest != null) + ")");
                }
            } catch (Throwable t) {
                Log.w(TAG, "Could not silence audio", t);
            }
        }
    }

    private static void releaseGuards() {
        if (networkBlocked) {
            try {
                ProxySelector.setDefault(savedProxySelector);
            } catch (Throwable t) {
                Log.w(TAG, "Could not restore ProxySelector", t);
            }
            savedProxySelector = null;
            networkBlocked = false;
            Log.d(TAG, "Released network block");
        }

        if (audioSilenced) {
            AudioManager am = activeAudioManager;
            if (am != null) {
                if (weMutedMediaStream) {
                    try {
                        am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_UNMUTE, 0);
                    } catch (Throwable t) {
                        Log.w(TAG, "Could not unmute media stream", t);
                    }
                }
                if (activeFocusRequest != null) {
                    try {
                        am.abandonAudioFocusRequest(activeFocusRequest);
                    } catch (Throwable ignored) {
                    }
                }
            }
            weMutedMediaStream = false;
            activeFocusRequest = null;
            activeAudioManager = null;
            audioSilenced = false;
            Log.d(TAG, "Released audio silence");
        }
    }

    private static void hideSiblings(ViewGroup root, View overlay) {
        restoreSiblings();
        int count = root.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = root.getChildAt(i);
            if (child == null || child == overlay) {
                continue;
            }
            int vis = child.getVisibility();
            if (vis != View.INVISIBLE && vis != View.GONE) {
                hiddenSiblingVisibility.put(child, vis);
                child.setVisibility(View.INVISIBLE);
            }
        }
    }

    private static void restoreSiblings() {
        if (hiddenSiblingVisibility.isEmpty()) {
            return;
        }
        for (Map.Entry<View, Integer> entry : hiddenSiblingVisibility.entrySet()) {
            View child = entry.getKey();
            if (child != null) {
                try {
                    child.setVisibility(entry.getValue());
                } catch (Throwable ignored) {
                }
            }
        }
        hiddenSiblingVisibility.clear();
    }

    private static int incrementAndGetDailyOpens(Context context) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
            String savedDate = prefs.getString(KEY_DATE, null);
            int count = today.equals(savedDate) ? prefs.getInt(KEY_COUNT, 0) + 1 : 1;
            prefs.edit()
                    .putString(KEY_DATE, today)
                    .putInt(KEY_COUNT, count)
                    .apply();
            return count;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static int getDailyOpens(Context context) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
            String savedDate = prefs.getString(KEY_DATE, null);
            return today.equals(savedDate) ? prefs.getInt(KEY_COUNT, 0) : 0;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static void showOverlay(final Activity activity, final int seconds, final boolean countAsNewOpen) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }

        final View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof FrameLayout)) {
            Log.w(TAG, "DecorView is not a FrameLayout: " + decor);
            return;
        }
        final FrameLayout root = (FrameLayout) decor;

        detachCurrentOverlay(false);
        engageGuards(activity.getApplicationContext());

        final int openCount = countAsNewOpen
                ? incrementAndGetDailyOpens(activity)
                : getDailyOpens(activity);

        activeRemainingSeconds = seconds;
        pausePending = true;

        final FrameLayout overlay = buildOverlayView(activity, seconds, openCount);
        overlay.setTag(OVERLAY_TAG);

        // Catch Back presses while paused so leaving the app is effortless.
        overlay.setOnKeyListener((v, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP) {
                activity.moveTaskToBack(true);
                return true;
            }
            return false;
        });

        try {
            root.addView(
                    overlay,
                    new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                    )
            );
            overlay.bringToFront();
            hideSiblings(root, overlay);
            overlay.requestFocus();
            Log.d(TAG, "Showing overlay for " + seconds + "s on " + activity.getClass().getSimpleName());
        } catch (Throwable t) {
            Log.w(TAG, "Failed to attach overlay", t);
            pausePending = false;
            restoreSiblings();
            releaseGuards();
            return;
        }

        currentOverlayRef = new WeakReference<>(overlay);
        currentActivityRef = new WeakReference<>(activity);

        final TextView countdownView = overlay.findViewWithTag("detox_countdown");
        final View pulseRing = overlay.findViewWithTag("detox_pulse_ring");

        if (pulseRing != null) {
            PropertyValuesHolder sx = PropertyValuesHolder.ofFloat(View.SCALE_X, 0.92f, 1.14f, 0.92f);
            PropertyValuesHolder sy = PropertyValuesHolder.ofFloat(View.SCALE_Y, 0.92f, 1.14f, 0.92f);
            PropertyValuesHolder alpha = PropertyValuesHolder.ofFloat(View.ALPHA, 0.35f, 0.72f, 0.35f);
            ObjectAnimator pulse = ObjectAnimator.ofPropertyValuesHolder(pulseRing, sx, sy, alpha);
            pulse.setDuration(3000L);
            pulse.setRepeatCount(ValueAnimator.INFINITE);
            pulse.setInterpolator(new AccelerateDecelerateInterpolator());
            pulse.start();
            activePulseAnimator = pulse;
        }

        Runnable tick = new Runnable() {
            @Override
            public void run() {
                View attached = currentOverlayRef.get();
                if (attached != overlay || activity.isFinishing() || activity.isDestroyed()) {
                    return;
                }

                if (activeRemainingSeconds <= 1) {
                    activeRemainingSeconds = 0;
                    pausePending = false;
                    hasCompletedFirstPause = true;
                    lastBackgroundElapsedMs = 0L;
                    detachCurrentOverlay(true);
                    return;
                }

                activeRemainingSeconds -= 1;
                if (countdownView != null) {
                    countdownView.setText(String.valueOf(activeRemainingSeconds));
                }
                MAIN_HANDLER.postDelayed(this, 1000L);
            }
        };

        activeTickRunnable = tick;
        MAIN_HANDLER.postDelayed(tick, 1000L);
    }

    private static void detachCurrentOverlay(boolean animateFadeOut) {
        if (activeTickRunnable != null) {
            MAIN_HANDLER.removeCallbacks(activeTickRunnable);
            activeTickRunnable = null;
        }
        if (activePulseAnimator != null) {
            activePulseAnimator.cancel();
            activePulseAnimator = null;
        }

        // Always restore hidden app views, audio, and network immediately.
        restoreSiblings();
        releaseGuards();

        final View overlay = currentOverlayRef.get();
        currentOverlayRef = new WeakReference<>(null);
        currentActivityRef = new WeakReference<>(null);

        if (overlay == null) {
            return;
        }

        if (animateFadeOut) {
            overlay.animate()
                    .alpha(0f)
                    .setDuration(260L)
                    .setListener(new AnimatorListenerAdapter() {
                        @Override
                        public void onAnimationEnd(Animator animation) {
                            removeFromParent(overlay);
                        }
                    })
                    .start();
        } else {
            overlay.animate().cancel();
            removeFromParent(overlay);
        }
    }

    private static void removeFromParent(View view) {
        try {
            if (view.getParent() instanceof ViewGroup) {
                ((ViewGroup) view.getParent()).removeView(view);
            }
        } catch (Throwable ignored) {
            // Safe cleanup if window was already torn down.
        }
    }

    private static FrameLayout buildOverlayView(final Activity activity, int seconds, int openCount) {
        // 100% opaque midnight scrim so nothing underneath (including videos or feeds) bleeds through.
        FrameLayout scrim = new FrameLayout(activity);
        scrim.setBackgroundColor(Color.parseColor("#FF0B0E14"));
        scrim.setClickable(true);
        scrim.setFocusable(true);
        scrim.setFocusableInTouchMode(true);
        scrim.setElevation(dp(activity, 1000));
        scrim.setTranslationZ(dp(activity, 1000));

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        int padH = dp(activity, 32);
        content.setPadding(padH, dp(activity, 24), padH, dp(activity, 24));

        // Soft pulsing ring around countdown number.
        FrameLayout circleContainer = new FrameLayout(activity);
        int outerSize = dp(activity, 132);
        LinearLayout.LayoutParams circleParams = new LinearLayout.LayoutParams(outerSize, outerSize);
        circleParams.bottomMargin = dp(activity, 28);
        circleContainer.setLayoutParams(circleParams);

        View pulseRing = new View(activity);
        pulseRing.setTag("detox_pulse_ring");
        GradientDrawable ringBg = new GradientDrawable();
        ringBg.setShape(GradientDrawable.OVAL);
        ringBg.setColor(Color.parseColor("#1AFFFFFF"));
        ringBg.setStroke(dp(activity, 1.5f), Color.parseColor("#66FFFFFF"));
        pulseRing.setBackground(ringBg);
        int ringSize = dp(activity, 106);
        FrameLayout.LayoutParams ringLp = new FrameLayout.LayoutParams(ringSize, ringSize, Gravity.CENTER);
        circleContainer.addView(pulseRing, ringLp);

        TextView countdown = new TextView(activity);
        countdown.setTag("detox_countdown");
        countdown.setText(String.valueOf(seconds));
        countdown.setTextColor(Color.parseColor("#F4F5F7"));
        countdown.setTextSize(TypedValue.COMPLEX_UNIT_SP, 38);
        countdown.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        countdown.setGravity(Gravity.CENTER);
        circleContainer.addView(countdown, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
        ));

        content.addView(circleContainer);

        // Prompt message.
        String prompt = LaunchDelayConfig.getPromptText();
        if (prompt == null || prompt.trim().isEmpty()) {
            prompt = "Take a breath before scrolling";
        }
        TextView promptView = new TextView(activity);
        promptView.setText(prompt);
        promptView.setTextColor(Color.parseColor("#E6E8EB"));
        promptView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        promptView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        promptView.setGravity(Gravity.CENTER);
        promptView.setLineSpacing(dp(activity, 4), 1.0f);
        content.addView(promptView);

        // Optional subtle open counter for Atomic Habits awareness.
        if (LaunchDelayConfig.getShowOpenCount() && openCount > 0) {
            TextView countView = new TextView(activity);
            String label = openCount == 1
                    ? "1st open today"
                    : "Opened " + openCount + " times today";
            countView.setText(label);
            countView.setTextColor(Color.parseColor("#9AA0A6"));
            countView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            countView.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams countLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            countLp.topMargin = dp(activity, 12);
            content.addView(countView, countLp);
        }

        // One-tap exit pill ("Make the good habit easy").
        TextView closeButton = new TextView(activity);
        closeButton.setText("Close app");
        closeButton.setTextColor(Color.parseColor("#E6E8EB"));
        closeButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        closeButton.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        closeButton.setGravity(Gravity.CENTER);
        closeButton.setPadding(dp(activity, 24), dp(activity, 11), dp(activity, 24), dp(activity, 11));
        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setShape(GradientDrawable.RECTANGLE);
        pillBg.setCornerRadius(dp(activity, 24));
        pillBg.setColor(Color.parseColor("#22FFFFFF"));
        pillBg.setStroke(dp(activity, 1), Color.parseColor("#3DFFFFFF"));
        closeButton.setBackground(pillBg);
        closeButton.setOnClickListener(v -> {
            try {
                activity.moveTaskToBack(true);
            } catch (Throwable ignored) {
                activity.finish();
            }
        });
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        btnLp.topMargin = dp(activity, 36);
        content.addView(closeButton, btnLp);

        scrim.addView(content, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
        ));
        return scrim;
    }

    private static int dp(Context context, float value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                context.getResources().getDisplayMetrics()
        ));
    }

    private static final class LifecycleHook implements Application.ActivityLifecycleCallbacks {

        @Override
        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
            if (startedActivities == 0 && shouldShowPauseOnForeground()) {
                engageGuards(activity.getApplicationContext());
            }
        }

        @Override
        public void onActivityStarted(final Activity activity) {
            boolean wasInBackground = startedActivities == 0;
            startedActivities += 1;

            if (wasInBackground && shouldShowPauseOnForeground()) {
                final boolean isNewSession = !pausePending;
                final int seconds = pausePending && activeRemainingSeconds > 0
                        ? activeRemainingSeconds
                        : getDelaySeconds();
                showOverlay(activity, seconds, isNewSession);
            }
        }

        @Override
        public void onActivityResumed(Activity activity) {
            // Re-assert overlay on top and re-hide any views added during onStart/onResume.
            View overlay = currentOverlayRef.get();
            Activity overlayActivity = currentActivityRef.get();
            if (overlay != null && overlayActivity == activity) {
                if (overlay.getParent() instanceof ViewGroup) {
                    ViewGroup root = (ViewGroup) overlay.getParent();
                    overlay.bringToFront();
                    hideSiblings(root, overlay);
                }
            }
        }

        @Override
        public void onActivityPaused(Activity activity) {
        }

        @Override
        public void onActivityStopped(Activity activity) {
            startedActivities = Math.max(0, startedActivities - 1);

            Activity overlayActivity = currentActivityRef.get();
            if (overlayActivity == activity) {
                detachCurrentOverlay(false);
            }

            if (startedActivities == 0) {
                releaseGuards();
                if (!pausePending) {
                    lastBackgroundElapsedMs = SystemClock.elapsedRealtime();
                }
            }
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
            Activity overlayActivity = currentActivityRef.get();
            if (overlayActivity == activity) {
                detachCurrentOverlay(false);
            }
        }
    }
}
