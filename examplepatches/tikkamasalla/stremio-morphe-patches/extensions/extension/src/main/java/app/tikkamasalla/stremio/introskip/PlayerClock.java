package app.tikkamasalla.stremio.introskip;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.format.DateFormat;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.media3.common.PlaybackParameters;
import androidx.media3.common.Player;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceScreen;

import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Stremio 1.10+-style player clock overlay for Stremio 1.6.12: displays the current wall-clock time
 * and estimated finish time ("Ends at HH:MM") in the top-right corner of the player, matching the
 * layout and fade behavior of Stremio's native Compose player clock. Pure helpers are unit tested
 * on PC; all Android hooks fail soft and never steal D-pad focus.
 */
public final class PlayerClock {
    public static final String T_CLOCK = "Show clock in player";
    public static final String S_CLOCK_CONTROLS = "Show current time and 'Ends at' while controls are visible";
    public static final String S_CLOCK_ALWAYS = "Keep current time and 'Ends at' visible during playback";
    public static final String S_CLOCK_OFF = "Do not show the clock in the player";

    private static final String PREF_ROW_KEY = "introskip_player_clock";
    private static final long TICK_MS = 500L;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static Controller active;

    private PlayerClock() {
    }

    // ---- pure helpers (unit tested off-device) ----

    /** Normalises a stored clock mode value to one of the three known tokens (default: with_controls). */
    public static String normalizeMode(String raw) {
        return IntroSkipPrefs.normalizeClockMode(raw);
    }

    /** True when the clock overlay should currently be visible for the chosen mode and controls state. */
    public static boolean shouldShow(String mode, boolean controlsVisible) {
        String m = normalizeMode(mode);
        if (IntroSkipPrefs.CLOCK_OFF.equals(m)) return false;
        if (IntroSkipPrefs.CLOCK_ALWAYS.equals(m)) return true;
        return controlsVisible;
    }

    /**
     * Computes estimated finish epoch-ms from nowMs + remaining/speed, or -1L when duration is
     * unknown/invalid (e.g. live stream or duration not loaded yet). Pure.
     */
    public static long endsAtMs(long nowMs, long posMs, long durMs, float speed) {
        if (durMs <= 0L) return -1L;
        long pos = Math.max(0L, Math.min(posMs, durMs));
        long rem = durMs - pos;
        float spd = (Float.isFinite(speed) && speed >= 0.25f && speed <= 4.0f) ? speed : 1.0f;
        long scaledRem = Math.round(rem / (double) spd);
        return nowMs + Math.max(0L, scaledRem);
    }

    /** Formats a wall-clock epoch-ms matching Stremio's 12h/24h formatting ("HH:mm" or "h:mm a"). Pure. */
    public static String formatClock(long epochMs, boolean is24Hour, Locale locale) {
        Locale loc = locale == null ? Locale.US : locale;
        SimpleDateFormat fmt = new SimpleDateFormat(is24Hour ? "HH:mm" : "h:mm a", loc);
        return fmt.format(new Date(epochMs));
    }

    /** Builds the second line ("Ends at ...") or empty string when finish time is unavailable. Pure. */
    public static String formatEndsAt(long endsAtEpochMs, boolean is24Hour, Locale locale) {
        if (endsAtEpochMs < 0L) return "";
        return "Ends at " + formatClock(endsAtEpochMs, is24Hour, locale);
    }

    // ---- Android hooks (1.6.12 PlayerFragment & PreferencesFragment) ----

    /** Called from PlayerFragment.startStreamPlayback on 1.6.12 right after this.player is stored. */
    public static void onFragmentPlayerSet(final Object fragmentObj, final Object playerObj) {
        if (fragmentObj == null || !(playerObj instanceof Player)) return;
        final Player player = (Player) playerObj;
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                try {
                    View anchor = null;
                    try {
                        Object v = fragmentObj.getClass().getMethod("getView").invoke(fragmentObj);
                        if (v instanceof View) anchor = (View) v;
                    } catch (Throwable ignored) {
                    }
                    if (anchor != null) {
                        attach(fragmentObj, anchor, player);
                    }
                } catch (Throwable ignored) {
                    // Fail-soft: never disturb playback.
                }
            }
        });
    }

    /** Fallback hook when called with (View anchor, Player player). */
    public static void onPlayerSet(final View anchor, final Player player) {
        if (anchor == null || player == null) return;
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                try {
                    attach(null, anchor, player);
                } catch (Throwable ignored) {
                    // Fail-soft: never disturb playback.
                }
            }
        });
    }

    /** Adds the "Show clock in player" preference row to 1.6.12 Stremio Settings > Playback. */
    public static void addSettingsRow(PreferenceFragmentCompat fragment) {
        try {
            if (fragment == null || fragment.getActivity() == null) return;
            if (fragment.findPreference(PREF_ROW_KEY) != null) return;
            PreferenceScreen root = fragment.getPreferenceScreen();
            if (root == null) return;
            PreferenceScreen target;
            Preference playback = fragment.findPreference("prefs_playback");
            if (playback instanceof PreferenceScreen) target = (PreferenceScreen) playback;
            else if (root.getKey() == null) target = root;
            else return;
            Context ctx = fragment.getPreferenceManager().getContext();
            if (ctx == null) return;

            PreferenceCategory section = (PreferenceCategory) target.findPreference("player_clock_category");
            if (section == null) {
                section = new PreferenceCategory(ctx);
                section.setKey("player_clock_category");
                section.setTitle("Player clock");
                target.addPreference(section);
            }
            ListPreference row = new ListPreference(ctx);
            row.setKey(PREF_ROW_KEY);
            row.setTitle(T_CLOCK);
            row.setDialogTitle(T_CLOCK);
            row.setEntries(new CharSequence[]{"With controls", "Always", "Off"});
            row.setEntryValues(new CharSequence[]{
                    IntroSkipPrefs.CLOCK_CONTROLS, IntroSkipPrefs.CLOCK_ALWAYS, IntroSkipPrefs.CLOCK_OFF});
            row.setPersistent(false);
            String cur = IntroSkipPrefs.playerClockMode(ctx);
            row.setValue(cur);
            row.setSummary(modeSummary(cur));
            row.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() {
                @Override
                public boolean onPreferenceChange(Preference preference, Object newValue) {
                    String next = normalizeMode(String.valueOf(newValue));
                    try {
                        IntroSkipPrefs.prefs(preference.getContext()).edit()
                                .putString(IntroSkipPrefs.KEY_PLAYER_CLOCK, next).apply();
                    } catch (Throwable ignored) {
                        return false;
                    }
                    preference.setSummary(modeSummary(next));
                    return true;
                }
            });
            section.addPreference(row);
        } catch (Throwable ignored) {
            // Fail-soft: never break Settings screen.
        }
    }

    public static String modeSummary(String mode) {
        String m = normalizeMode(mode);
        if (IntroSkipPrefs.CLOCK_ALWAYS.equals(m)) return S_CLOCK_ALWAYS;
        if (IntroSkipPrefs.CLOCK_OFF.equals(m)) return S_CLOCK_OFF;
        return S_CLOCK_CONTROLS;
    }

    private static void attach(Object fragmentObj, View anchor, Player player) {
        if (active != null) {
            active.detach();
            active = null;
        }
        Activity activity = findActivity(anchor);
        if (activity == null || activity.isFinishing()) return;
        if (Build.VERSION.SDK_INT >= 17 && activity.isDestroyed()) return;
        FrameLayout host = findHost(anchor, activity);
        if (host == null) return;
        Controller c = new Controller(activity, host, fragmentObj, anchor, player);
        active = c;
        c.start();
    }

    private static Activity findActivity(View v) {
        Context ctx = v == null ? null : v.getContext();
        while (ctx instanceof ContextWrapper) {
            if (ctx instanceof Activity) return (Activity) ctx;
            ctx = ((ContextWrapper) ctx).getBaseContext();
        }
        return null;
    }

    private static FrameLayout findHost(View anchor, Activity activity) {
        try {
            View content = activity.findViewById(android.R.id.content);
            if (content instanceof FrameLayout) return (FrameLayout) content;
        } catch (Throwable ignored) {
        }
        View cur = anchor;
        while (cur != null) {
            if (cur instanceof FrameLayout) return (FrameLayout) cur;
            ViewParent p = cur.getParent();
            cur = p instanceof View ? (View) p : null;
        }
        return null;
    }

    private static final class Controller implements View.OnAttachStateChangeListener {
        private final Activity activity;
        private final FrameLayout host;
        private final View anchor;
        private final Player player;
        private final LinearLayout container;
        private final TextView timeView;
        private final TextView endsView;
        private final GradientDrawable scrimControls;
        private final GradientDrawable scrimAlways;
        private Object fragment;
        private Method controlsVisibleMethod;
        private boolean closed;
        private boolean shown;
        private boolean lastAlwaysLightScrim;
        private String lastTimeText = "";
        private String lastEndsText = "";

        private final Runnable tick = new Runnable() {
            @Override
            public void run() {
                if (closed) return;
                try {
                    if (activity.isFinishing()
                            || (Build.VERSION.SDK_INT >= 17 && activity.isDestroyed())
                            || (Build.VERSION.SDK_INT >= 19 && !anchor.isAttachedToWindow())) {
                        detach();
                        return;
                    }
                    update();
                } catch (Throwable ignored) {
                }
                if (!closed) MAIN.postDelayed(this, TICK_MS);
            }
        };

        Controller(Activity activity, FrameLayout host, Object fragmentObj, View anchor, Player player) {
            this.activity = activity;
            this.host = host;
            this.fragment = fragmentObj;
            this.anchor = anchor;
            this.player = player;
            if (fragmentObj != null) {
                try {
                    this.controlsVisibleMethod = fragmentObj.getClass().getMethod("isControlsOverlayVisible");
                } catch (Throwable ignored) {
                }
            }

            float dp = activity.getResources().getDisplayMetrics().density;
            Typeface font = SkipButton.playerFont(activity);

            scrimControls = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{0x99000000, 0x00000000});
            scrimAlways = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{0x44000000, 0x00000000});

            container = new LinearLayout(activity);
            container.setOrientation(LinearLayout.VERTICAL);
            container.setGravity(Gravity.END);
            container.setPadding(px(dp, 25), px(dp, 12), px(dp, 25), px(dp, 20));
            container.setBackground(scrimControls);
            container.setFocusable(false);
            container.setFocusableInTouchMode(false);
            container.setClickable(false);
            container.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            if (Build.VERSION.SDK_INT >= 21) container.setElevation(12f * dp);
            container.setAlpha(0f);
            container.setVisibility(View.GONE);

            timeView = new TextView(activity);
            timeView.setTypeface(font);
            timeView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
            timeView.setTextColor(0xFFFFFFFF);
            timeView.setGravity(Gravity.END);
            timeView.setSingleLine(true);
            timeView.setShadowLayer(4f * dp, 0f, 1f * dp, 0x99000000);
            container.addView(timeView, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            endsView = new TextView(activity);
            endsView.setTypeface(font);
            endsView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            endsView.setTextColor(0xCCFFFFFF);
            endsView.setGravity(Gravity.END);
            endsView.setSingleLine(true);
            endsView.setShadowLayer(3f * dp, 0f, 1f * dp, 0x99000000);
            LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            elp.topMargin = px(dp, 2.5f);
            container.addView(endsView, elp);
        }

        void start() {
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP);
            host.addView(container, lp);
            anchor.addOnAttachStateChangeListener(this);
            update();
            MAIN.postDelayed(tick, TICK_MS);
        }

        private void update() {
            String mode = IntroSkipPrefs.playerClockMode(activity);
            boolean ctrlUp = controlsVisible();
            boolean want = shouldShow(mode, ctrlUp);
            if (!want) {
                setShown(false);
                return;
            }
            boolean lightScrim = IntroSkipPrefs.CLOCK_ALWAYS.equals(mode) && !ctrlUp;
            if (lightScrim != lastAlwaysLightScrim) {
                lastAlwaysLightScrim = lightScrim;
                container.setBackground(lightScrim ? scrimAlways : scrimControls);
            }
            long nowMs = System.currentTimeMillis();
            boolean is24 = DateFormat.is24HourFormat(activity);
            Locale loc = Locale.getDefault();
            String nowText = formatClock(nowMs, is24, loc);
            if (!nowText.equals(lastTimeText)) {
                lastTimeText = nowText;
                timeView.setText(nowText);
            }
            long posMs = -1L;
            long durMs = -1L;
            float speed = 1.0f;
            try {
                posMs = player.getCurrentPosition();
                durMs = player.getDuration();
                PlaybackParameters pp = player.getPlaybackParameters();
                if (pp != null) speed = pp.speed;
            } catch (Throwable ignored) {
            }
            String endsText = formatEndsAt(endsAtMs(nowMs, posMs, durMs, speed), is24, loc);
            if (!endsText.equals(lastEndsText)) {
                lastEndsText = endsText;
                if (endsText.isEmpty()) {
                    endsView.setVisibility(View.GONE);
                } else {
                    endsView.setText(endsText);
                    endsView.setVisibility(View.VISIBLE);
                }
            }
            setShown(true);
        }

        private void setShown(boolean visible) {
            if (visible == shown) return;
            shown = visible;
            container.animate().cancel();
            if (visible) {
                container.setVisibility(View.VISIBLE);
                container.animate().alpha(1f).setDuration(160L).start();
            } else {
                container.animate().alpha(0f).setDuration(180L).withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        if (!shown) container.setVisibility(View.GONE);
                    }
                }).start();
            }
        }

        private boolean controlsVisible() {
            try {
                if (fragment == null && anchor != null) {
                    Class<?> manager = Class.forName("androidx.fragment.app.FragmentManager",
                            false, activity.getClassLoader());
                    fragment = manager.getMethod("findFragment", View.class).invoke(null, anchor);
                    if (fragment != null) {
                        controlsVisibleMethod = fragment.getClass().getMethod("isControlsOverlayVisible");
                    }
                }
                if (fragment == null || controlsVisibleMethod == null) return false;
                return Boolean.TRUE.equals(controlsVisibleMethod.invoke(fragment));
            } catch (Throwable ignored) {
                fragment = this;
                controlsVisibleMethod = null;
                return false;
            }
        }

        void detach() {
            if (closed) return;
            closed = true;
            MAIN.removeCallbacks(tick);
            try { anchor.removeOnAttachStateChangeListener(this); } catch (Throwable ignored) { }
            try { container.animate().cancel(); } catch (Throwable ignored) { }
            try { host.removeView(container); } catch (Throwable ignored) { }
            if (active == this) active = null;
        }

        @Override public void onViewAttachedToWindow(View v) { }
        @Override public void onViewDetachedFromWindow(View v) { detach(); }

        private static int px(float dp, float val) {
            return Math.round(val * dp);
        }
    }
}
