package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import fr.josselinonduty.snapchat.Prefs;

/**
 * BC54/BC55/BC57/BC58/BC59/BC60 call tools driven by AudioManager call mode:
 * connected timer + compact overlay bar, connect/disconnect haptics with edge de-duplication,
 * keep-screen-on flag, communication audio-route picker, compact bar state and join-muted.
 * All effects are window/audio flags only; native call UI and call setup are never altered.
 */
public final class CallTools {
    private CallTools() {}

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Map<Activity, Runnable> tickers = new WeakHashMap<>();
    private static final TimerState TIMER = new TimerState();
    private static final HapticGate HAPTIC_GATE = new HapticGate();
    private static final SleepTimer SLEEP = new SleepTimer();
    private static boolean mutedByUs = false;
    private static boolean keepScreenSet = false;
    private static View callBarView;
    private static TextView timerView;
    private static TextView routeView;
    private static TextView compactView;
    private static Context overlayContext;
    private static WeakReference<Activity> lastActivity = new WeakReference<>(null);

    public static final class TimerState {
        private long startedAt = -1L;
        private long lastActiveAt = -1L;

        public long update(boolean active, long now) {
            if (active) {
                if (startedAt < 0L) startedAt = now;
                lastActiveAt = now;
            } else if (startedAt >= 0L && lastActiveAt >= 0L && now - lastActiveAt > 1500L) {
                startedAt = -1L;
                lastActiveAt = -1L;
            }
            return startedAt;
        }

        public long startedAt() { return startedAt; }
        public void reset() { startedAt = -1L; lastActiveAt = -1L; }
    }

    public static final class HapticGate {
        private boolean lastActive = false;
        /** +1 on connect edge, -1 on disconnect edge, 0 otherwise (repeated polls never duplicate). */
        public int poll(boolean active) {
            if (active && !lastActive) { lastActive = true; return 1; }
            if (!active && lastActive) { lastActive = false; return -1; }
            return 0;
        }
    }

    public static final class SleepTimer {
        private long endsAt = -1L;
        private boolean warningSent = false;
        private boolean expiredSent = false;

        public void start(int minutes, long now) {
            if (minutes <= 0) { cancel(); return; }
            endsAt = now + minutes * 60000L;
            warningSent = false;
            expiredSent = false;
        }

        public void extend(int minutes, long now) {
            if (endsAt < 0L || minutes <= 0) return;
            endsAt += minutes * 60000L;
            warningSent = false;
            expiredSent = false;
        }

        public void cancel() { endsAt = -1L; warningSent = false; expiredSent = false; }
        public boolean active() { return endsAt >= 0L; }
        public long remaining(long now) { return endsAt < 0L ? -1L : Math.max(0L, endsAt - now); }

        /** 0 = nothing, 1 = one-minute warning once, 2 = expired once. */
        public int check(long now) {
            if (endsAt < 0L) return 0;
            if (now >= endsAt) {
                if (!expiredSent) { expiredSent = true; return 2; }
                return 0;
            }
            if (!warningSent && endsAt - now <= 60000L) {
                warningSent = true;
                return 1;
            }
            return 0;
        }
    }

    public static boolean shouldKeepScreenOn(boolean prefEnabled, boolean callActive) {
        return prefEnabled && callActive;
    }

    public static String formatElapsed(long ms) {
        long total = Math.max(0L, ms) / 1000L;
        long h = total / 3600L, m = (total % 3600L) / 60L, s = total % 60L;
        if (h > 0L) return h + ":" + String.format(java.util.Locale.US, "%02d:%02d", m, s);
        return String.format(java.util.Locale.US, "%02d:%02d", m, s);
    }

    public static String audioRouteName(int type) {
        switch (type) {
            case AudioDeviceInfo.TYPE_BUILTIN_EARPIECE: return "Phone earpiece";
            case AudioDeviceInfo.TYPE_BUILTIN_SPEAKER: return "Speaker";
            case AudioDeviceInfo.TYPE_BLUETOOTH_SCO:
            case AudioDeviceInfo.TYPE_BLUETOOTH_A2DP:
            case AudioDeviceInfo.TYPE_BLE_HEADSET:
            case AudioDeviceInfo.TYPE_BLE_SPEAKER: return "Bluetooth";
            case AudioDeviceInfo.TYPE_WIRED_HEADSET:
            case AudioDeviceInfo.TYPE_WIRED_HEADPHONES: return "Wired headset";
            case AudioDeviceInfo.TYPE_USB_HEADSET:
            case AudioDeviceInfo.TYPE_USB_DEVICE: return "USB audio";
            default: return "Audio device";
        }
    }

    public static String routeLabel(AudioDeviceInfo d) {
        if (d == null) return "Audio device";
        String name = audioRouteName(d.getType());
        String p = null;
        try { p = d.getProductName() == null ? null : d.getProductName().toString(); } catch (Throwable ignored) {}
        if (p != null && !p.trim().isEmpty() && !p.equalsIgnoreCase("unknown")) return name + " (" + p.trim() + ")";
        return name;
    }

    public static List<AudioDeviceInfo> listRoutes(Context c) {
        List<AudioDeviceInfo> out = new ArrayList<>();
        if (c == null) return out;
        try {
            AudioManager am = (AudioManager) c.getApplicationContext().getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return out;
            for (AudioDeviceInfo d : am.getDevices(AudioManager.GET_DEVICES_OUTPUTS)) {
                int t = d.getType();
                if (t == AudioDeviceInfo.TYPE_BUILTIN_EARPIECE || t == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER
                        || t == AudioDeviceInfo.TYPE_BLUETOOTH_SCO || t == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP
                        || t == AudioDeviceInfo.TYPE_BLE_HEADSET || t == AudioDeviceInfo.TYPE_BLE_SPEAKER
                        || t == AudioDeviceInfo.TYPE_WIRED_HEADSET || t == AudioDeviceInfo.TYPE_WIRED_HEADPHONES
                        || t == AudioDeviceInfo.TYPE_USB_HEADSET || t == AudioDeviceInfo.TYPE_USB_DEVICE) {
                    out.add(d);
                }
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    public static boolean selectRoute(Context c, AudioDeviceInfo device) {
        if (c == null || device == null) return false;
        try {
            AudioManager am = (AudioManager) c.getApplicationContext().getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return false;
            if (Build.VERSION.SDK_INT >= 31) {
                boolean ok = am.setCommunicationDevice(device);
                if (ok) return true;
            }
            int type = device.getType();
            if (type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER) {
                am.setSpeakerphoneOn(true);
                return true;
            }
            if (type == AudioDeviceInfo.TYPE_BUILTIN_EARPIECE || type == AudioDeviceInfo.TYPE_WIRED_HEADSET) {
                am.setSpeakerphoneOn(false);
                return true;
            }
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static String currentRouteLabel(Context c) {
        try {
            AudioManager am = (AudioManager) c.getApplicationContext().getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return "route unknown";
            if (Build.VERSION.SDK_INT >= 31) {
                AudioDeviceInfo d = am.getCommunicationDevice();
                if (d != null) return routeLabel(d);
            }
            return am.isSpeakerphoneOn() ? "Speaker" : "Phone earpiece";
        } catch (Throwable ignored) {
            return "route unknown";
        }
    }

    public static void showRoutePicker(final Activity a) {
        if (a == null) return;
        final List<AudioDeviceInfo> routes = listRoutes(a);
        if (routes.isEmpty()) {
            new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Audio route picker"))
                    .setMessage(Loc.t("No audio output routes reported by the system."))
                    .setPositiveButton(Loc.t("Close"), null).show();
            return;
        }
        String current = currentRouteLabel(a);
        final String[] labels = new String[routes.size()];
        int currentIdx = -1;
        AudioDeviceInfo currentDevice = null;
        try {
            AudioManager am = (AudioManager) a.getApplicationContext().getSystemService(Context.AUDIO_SERVICE);
            if (am != null && Build.VERSION.SDK_INT >= 31) currentDevice = am.getCommunicationDevice();
        } catch (Throwable ignored) {}
        for (int i = 0; i < routes.size(); i++) {
            AudioDeviceInfo d = routes.get(i);
            boolean isCur = currentDevice != null && d.getId() == currentDevice.getId();
            if (isCur) currentIdx = i;
            labels[i] = (isCur ? "\u2713 " : "") + routeLabel(d);
        }
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Audio route picker \u00b7 ") + current)
                .setItems(labels, (d, which) -> {
                    AudioDeviceInfo chosen = routes.get(which);
                    boolean ok = selectRoute(a, chosen);
                    Toast.makeText(a, ok ? ("Route selected: " + routeLabel(chosen)) : Loc.t("Route change unavailable outside a call"), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(Loc.t("Close"), null)
                .show();
    }

    public static void showSleepTimer(final Activity a) {
        if (a == null) return;
        final int cur = Prefs.getInt(Prefs.BC_CALL_SLEEP_MINUTES, 0);
        final int[] mins = {0, 15, 30, 60, 120};
        final String[] labels = {"Off", "15 minutes", "30 minutes", "60 minutes", "120 minutes"};
        int checked = 0;
        for (int i = 0; i < mins.length; i++) if (mins[i] == cur) checked = i;
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Call sleep timer (BC56)"))
                .setSingleChoiceItems(labels, checked, (d, which) -> {
                    Prefs.setInt(Prefs.BC_CALL_SLEEP_MINUTES, mins[which]);
                    Toast.makeText(a, which == 0 ? Loc.t("Call sleep timer off") : ("Call sleep timer: " + labels[which]), Toast.LENGTH_SHORT).show();
                    d.dismiss();
                })
                .setNegativeButton(Loc.t("Close"), null)
                .show();
    }

    private static boolean tryHangUp(Activity activity) {
        try {
            if (activity == null || activity.getWindow() == null) return false;
            return clickHangUp(activity.getWindow().getDecorView(), 0);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean clickHangUp(View v, int depth) {
        if (v == null || depth > 40) return false;
        try {
            String hay = String.valueOf(v.getContentDescription()) + " " + (v instanceof TextView ? String.valueOf(((TextView) v).getText()) : "");
            hay = hay.toLowerCase(java.util.Locale.US);
            if (v.isClickable() && (hay.contains("end call") || hay.contains("hang up") || hay.contains("hangup") || hay.contains("leave call"))) {
                v.performClick();
                return true;
            }
            if (v instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) v;
                int n = Math.min(g.getChildCount(), 120);
                for (int i = 0; i < n; i++) if (clickHangUp(g.getChildAt(i), depth + 1)) return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static void showSettings(final Activity a) {
        if (a == null) return;
        final boolean[] vals = {
                Prefs.getBool(Prefs.BC_CALL_TIMER, false),
                Prefs.getBool(Prefs.BC_CALL_HAPTICS, false),
                Prefs.getBool(Prefs.BC_CALL_KEEP_SCREEN_ON, false),
                Prefs.getBool(Prefs.BC_CALL_ROUTE_PICKER, false),
                Prefs.getBool(Prefs.BC_CALL_COMPACT, false),
                Prefs.getBool(Prefs.BC_CALL_JOIN_MUTED, false)
        };
        String[] labels = {
                "Connected call timer bar \u2014 BC54",
                "Call haptics: connect/disconnect pulses \u2014 BC55",
                "Keep screen on during calls \u2014 BC57",
                "Audio route picker button in call bar \u2014 BC58",
                "Compact call bar \u2014 BC59",
                "Join calls muted (restore on hang-up) \u2014 BC60"
        };
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Call tools"))
                .setMultiChoiceItems(labels, vals, (d, which, isChecked) -> vals[which] = isChecked)
                .setPositiveButton(Loc.t("Save"), (d, w) -> {
                    Prefs.setBool(Prefs.BC_CALL_TIMER, vals[0]);
                    Prefs.setBool(Prefs.BC_CALL_HAPTICS, vals[1]);
                    Prefs.setBool(Prefs.BC_CALL_KEEP_SCREEN_ON, vals[2]);
                    Prefs.setBool(Prefs.BC_CALL_ROUTE_PICKER, vals[3]);
                    Prefs.setBool(Prefs.BC_CALL_COMPACT, vals[4]);
                    Prefs.setBool(Prefs.BC_CALL_JOIN_MUTED, vals[5]);
                    Toast.makeText(a, Loc.t("Call tools saved"), Toast.LENGTH_SHORT).show();
                })
                .setNeutralButton(Loc.t("Audio routes"), (d, w) -> showRoutePicker(a))
                .setNegativeButton(Loc.t("Close"), null)
                .show();
    }

    public static void attach(final Activity activity) {
        if (activity == null) return;
        if (activity.getClass().getName().startsWith("fr.josselinonduty.snapchat.")) return;
        lastActivity = new WeakReference<>(activity);
        synchronized (tickers) {
            if (tickers.containsKey(activity)) return;
            final WeakReference<Activity> ref = new WeakReference<>(activity);
            final Runnable tick = new Runnable() {
                @Override public void run() {
                    Activity a = ref.get();
                    if (a == null || a.isFinishing() || a.isDestroyed()) return;
                    try { pass(a); } catch (Throwable ignored) {}
                    MAIN.postDelayed(this, 700L);
                }
            };
            tickers.put(activity, tick);
            MAIN.postDelayed(tick, 500L);
        }
    }

    public static void detach(Activity activity) {
        if (activity == null) return;
        Runnable r;
        synchronized (tickers) { r = tickers.remove(activity); }
        if (r != null) MAIN.removeCallbacks(r);
        try { setKeepScreenFlag(activity, false); } catch (Throwable ignored) {}
        if (mutedByUs) {
            try {
                AudioManager am = (AudioManager) activity.getApplicationContext().getSystemService(Context.AUDIO_SERVICE);
                if (am != null) am.setMicrophoneMute(false);
            } catch (Throwable ignored) {}
            mutedByUs = false;
        }
        hideCallBar();
        SLEEP.cancel();
    }

    private static void pass(Activity activity) {
        boolean anyPref = Prefs.getBool(Prefs.BC_CALL_TIMER, false) || Prefs.getBool(Prefs.BC_CALL_HAPTICS, false)
                || Prefs.getBool(Prefs.BC_CALL_KEEP_SCREEN_ON, false) || Prefs.getBool(Prefs.BC_CALL_ROUTE_PICKER, false)
                || Prefs.getBool(Prefs.BC_CALL_COMPACT, false) || Prefs.getBool(Prefs.BC_CALL_JOIN_MUTED, false);
        AudioManager am = (AudioManager) activity.getApplicationContext().getSystemService(Context.AUDIO_SERVICE);
        int mode = 0;
        try { if (am != null) mode = am.getMode(); } catch (Throwable ignored) {}
        boolean active = mode == AudioManager.MODE_IN_CALL || mode == AudioManager.MODE_IN_COMMUNICATION;
        if (!anyPref && !active) {
            setKeepScreenFlag(activity, false);
            hideCallBar();
            return;
        }
        long now = SystemClock.elapsedRealtime();
        int edge = HAPTIC_GATE.poll(active);
        long started = TIMER.update(active, now);
        int sleepMinutes = 0;
        try { sleepMinutes = Prefs.getInt(Prefs.BC_CALL_SLEEP_MINUTES, 0); } catch (Throwable ignored) {}
        if (edge == 1) SLEEP.start(sleepMinutes, now);
        if (!active) SLEEP.cancel();
        boolean keep = shouldKeepScreenOn(Prefs.getBool(Prefs.BC_CALL_KEEP_SCREEN_ON, false), active);
        setKeepScreenFlag(activity, keep);
        if (edge == 1) {
            if (Prefs.getBool(Prefs.BC_CALL_HAPTICS, false)) haptic(activity, 45L);
            if (Prefs.getBool(Prefs.BC_CALL_JOIN_MUTED, false) && am != null) {
                try { am.setMicrophoneMute(true); mutedByUs = true; } catch (Throwable ignored) {}
            }
        } else if (edge == -1) {
            if (Prefs.getBool(Prefs.BC_CALL_HAPTICS, false)) haptic(activity, 25L);
            if (mutedByUs && am != null) {
                try { am.setMicrophoneMute(false); } catch (Throwable ignored) {}
                mutedByUs = false;
            }
        }
        if (active) {
            int sleepSignal = SLEEP.check(now);
            if (sleepSignal == 1) {
                if (Prefs.getBool(Prefs.BC_CALL_HAPTICS, false)) haptic(activity, 30L);
                Toast.makeText(activity, Loc.t("Call sleep timer: 1 minute remaining"), Toast.LENGTH_SHORT).show();
            } else if (sleepSignal == 2) {
                Toast.makeText(activity, Loc.t("Call sleep timer expired"), Toast.LENGTH_SHORT).show();
                tryHangUp(activity);
                SLEEP.cancel();
            }
        }
        boolean showBar = active && (Prefs.getBool(Prefs.BC_CALL_TIMER, false) || Prefs.getBool(Prefs.BC_CALL_ROUTE_PICKER, false));
        if (showBar) {
            long elapsed = started >= 0L ? Math.max(0L, now - started) : 0L;
            updateCallBar(activity, elapsed);
        } else {
            hideCallBar();
        }
    }

    private static void setKeepScreenFlag(Activity activity, boolean on) {
        try {
            Window w = activity.getWindow();
            if (w == null) return;
            if (on) w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            else w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            keepScreenSet = on;
        } catch (Throwable ignored) {}
    }

    private static void haptic(Context c, long ms) {
        try {
            int hf = Settings.System.getInt(c.getContentResolver(), "haptic_feedback_enabled", 1);
            if (hf == 0) return;
            Vibrator v = (Vibrator) c.getApplicationContext().getSystemService(Context.VIBRATOR_SERVICE);
            if (v == null || !v.hasVibrator()) return;
            if (Build.VERSION.SDK_INT >= 26) v.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE));
            else v.vibrate(ms);
        } catch (Throwable ignored) {
        }
    }

    private static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics()));
    }

    private static void updateCallBar(final Activity activity, long elapsedMs) {
        MAIN.post(() -> {
            try {
                boolean compact = Prefs.getBool(Prefs.BC_CALL_COMPACT, false);
                boolean routeOn = Prefs.getBool(Prefs.BC_CALL_ROUTE_PICKER, false);
                if (callBarView == null) {
                    Context app = activity.getApplicationContext();
                    if (!Settings.canDrawOverlays(app)) return;
                    overlayContext = app;
                    LinearLayout bar = new LinearLayout(app);
                    bar.setOrientation(LinearLayout.HORIZONTAL);
                    bar.setGravity(Gravity.CENTER_VERTICAL);
                    GradientDrawable bg = new GradientDrawable();
                    bg.setColor(0xEE11151F);
                    bg.setCornerRadius(dp(app, 16f));
                    bg.setStroke(Math.max(1, dp(app, 1f)), 0xFF3A4356);
                    bar.setBackground(bg);
                    bar.setContentDescription(Loc.t("Call tools bar"));
                    timerView = new TextView(app);
                    timerView.setTextColor(0xFFFFFFFF);
                    timerView.setTextSize(12f);
                    timerView.setPadding(dp(app, 12f), dp(app, 7f), dp(app, 8f), dp(app, 7f));
                    bar.addView(timerView);
                    routeView = new TextView(app);
                    routeView.setText(Loc.t("Route"));
                    routeView.setContentDescription(Loc.t("Audio route picker"));
                    routeView.setTextColor(0xFFFFFC00);
                    routeView.setTextSize(12f);
                    routeView.setPadding(dp(app, 8f), dp(app, 7f), dp(app, 8f), dp(app, 7f));
                    routeView.setClickable(true);
                    routeView.setOnClickListener(v -> {
                        Activity a = lastActivity.get();
                        if (a != null) showRoutePicker(a);
                    });
                    bar.addView(routeView);
                    compactView = new TextView(app);
                    compactView.setTextColor(0xFFFFFFFF);
                    compactView.setTextSize(12f);
                    compactView.setPadding(dp(app, 8f), dp(app, 7f), dp(app, 12f), dp(app, 7f));
                    compactView.setClickable(true);
                    compactView.setOnClickListener(v -> {
                        boolean next = !Prefs.getBool(Prefs.BC_CALL_COMPACT, false);
                        Prefs.setBool(Prefs.BC_CALL_COMPACT, next);
                        updateCallBar(activity, 0L);
                    });
                    bar.addView(compactView);
                    WindowManager wm = (WindowManager) app.getSystemService(Context.WINDOW_SERVICE);
                    if (wm == null) return;
                    int type = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                            ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                            : WindowManager.LayoutParams.TYPE_PHONE;
                    WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                            WindowManager.LayoutParams.WRAP_CONTENT,
                            WindowManager.LayoutParams.WRAP_CONTENT,
                            type,
                            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                            PixelFormat.TRANSLUCENT);
                    lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
                    lp.y = dp(app, 78f);
                    wm.addView(bar, lp);
                    callBarView = bar;
                }
                if (timerView != null) {
                    String label = "Call " + formatElapsed(elapsedMs);
                    long now = SystemClock.elapsedRealtime();
                    if (SLEEP.active()) label += " \u00b7 Sleep " + formatElapsed(SLEEP.remaining(now));
                    timerView.setText(label);
                }
                if (routeView != null) routeView.setVisibility((routeOn && !compact) ? View.VISIBLE : View.GONE);
                if (compactView != null) {
                    compactView.setText(compact ? Loc.t("\u25B8") : Loc.t("\u25BE"));
                    compactView.setContentDescription(compact ? Loc.t("Expand call bar") : Loc.t("Compact call bar"));
                }
            } catch (Throwable ignored) {
            }
        });
    }

    private static void hideCallBar() {
        MAIN.post(() -> {
            if (callBarView == null) return;
            try {
                if (overlayContext != null) {
                    WindowManager wm = (WindowManager) overlayContext.getSystemService(Context.WINDOW_SERVICE);
                    if (wm != null) wm.removeView(callBarView);
                }
            } catch (Throwable ignored) {}
            callBarView = null;
            timerView = null;
            routeView = null;
            compactView = null;
        });
    }

    public static String runSelfTest() {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        try {
            TimerState ts = new TimerState();
            long s1 = ts.update(true, 1000L);
            ts.update(true, 1700L);
            ts.update(false, 2000L);
            long s2 = ts.update(true, 2100L);
            long s3 = ts.update(false, 5000L);
            long s4 = ts.update(true, 6000L);
            boolean timerOk = s1 == 1000L && s2 == 1000L && s3 == -1L && s4 == 6000L;
            sb.append((timerOk ? "PASS " : "FAIL ") + "call_timer_reconnect_grace_static\n");
            if (timerOk) pass++; else fail++;

            HapticGate hg = new HapticGate();
            boolean hapticOk = hg.poll(true) == 1 && hg.poll(true) == 0 && hg.poll(true) == 0
                    && hg.poll(false) == -1 && hg.poll(false) == 0 && hg.poll(true) == 1;
            sb.append((hapticOk ? "PASS " : "FAIL ") + "call_haptics_edges_no_duplicates\n");
            if (hapticOk) pass++; else fail++;

            boolean fmt = "00:00".equals(formatElapsed(0L)) && "01:05".equals(formatElapsed(65000L))
                    && "1:01:01".equals(formatElapsed(3661000L)) && "00:00".equals(formatElapsed(-9L));
            sb.append((fmt ? "PASS " : "FAIL ") + "call_timer_format_mmss_hhmmss\n");
            if (fmt) pass++; else fail++;

            boolean routes = "Phone earpiece".equals(audioRouteName(AudioDeviceInfo.TYPE_BUILTIN_EARPIECE))
                    && "Speaker".equals(audioRouteName(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER))
                    && "Bluetooth".equals(audioRouteName(AudioDeviceInfo.TYPE_BLUETOOTH_SCO))
                    && "Wired headset".equals(audioRouteName(AudioDeviceInfo.TYPE_WIRED_HEADSET))
                    && "Audio device".equals(audioRouteName(99999));
            boolean keep = shouldKeepScreenOn(true, true) && !shouldKeepScreenOn(true, false)
                    && !shouldKeepScreenOn(false, true);
            sb.append((routes && keep ? "PASS " : "FAIL ") + "call_route_names_and_keep_screen_gate\n");
            if (routes && keep) pass++; else fail++;

            SleepTimer sl = new SleepTimer();
            sl.start(15, 0L);
            boolean sWarn = sl.remaining(14 * 60000L) == 60000L && sl.check(14 * 60000L) == 1
                    && sl.check(14 * 60000L) == 0 && sl.check(15 * 60000L) == 2 && sl.check(15 * 60000L) == 0;
            SleepTimer sl2 = new SleepTimer();
            sl2.start(15, 0L);
            sl2.extend(10, 60000L);
            boolean sExt = sl2.remaining(60000L) == 24 * 60000L;
            sl2.cancel();
            boolean sCancel = !sl2.active() && sl2.check(0L) == 0;
            boolean sOff = new SleepTimer().check(1000L) == 0;
            boolean sleepOk = sWarn && sExt && sCancel && sOff;
            sb.append((sleepOk ? "PASS " : "FAIL ") + "call_sleep_timer_warning_extend_cancel\n");
            if (sleepOk) pass++; else fail++;
        } catch (Throwable e) {
            sb.append("FAIL call_tools_exception_" + e.getClass().getSimpleName() + "\n");
            fail++;
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }
}
