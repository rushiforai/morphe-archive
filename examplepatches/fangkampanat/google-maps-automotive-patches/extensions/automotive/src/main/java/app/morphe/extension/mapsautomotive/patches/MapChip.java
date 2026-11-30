package app.morphe.extension.mapsautomotive.patches;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.ref.WeakReference;

/**
 * The car's speed and battery on the map (patch "Battery icon"; a switch in its Settings dialog, on by default).
 * <p>
 * One small pill at the top corner away from Maps' cards (top left on a right-hand-drive car): the display speed in
 * km/h as the dashboard shows it (BYD SDK, twice a second; none in P) and the battery as the dashboard shows it (BYD
 * battery's reading, every 10 s), drawn as the horizontal battery with the number inside, colored by level. Only on
 * MapsActivity on the car's main display, full screen or a split-screen pane at least 45% of the display wide: Maps'
 * cards and buttons take about 620 px of a pane (Quick Controls' 40:60 split), so a 50:50 pane leaves about
 * 330 px beside them for the pill and a 40% pane too little. BYD keeps both panes resumed, so the pill follows Maps'
 * resume and pause there too. Not in picture-in-picture, not in the floating window (LimitedMapsActivity, on its own
 * display) or another small window. Hidden while BYD battery has no fresh reading. A tap opens BYD battery's dialog.
 * The view is added on top of Maps' content and only draws; Maps' screens are not changed.
 * <p>
 * Nothing runs while the switch is off or BYD battery is not running in this process (not a BYD, BYD battery off, or
 * DiLink 5 by default): BYD battery starts with Maps or not at all, so the pill could never show. While it is on and
 * Maps is in front, a main-thread tick every 0.5 s does the
 * cheap checks and asks a background thread for the speed and gear; a few failed reads in a row keep the last values,
 * so one SDK miss does not make the pill jump.
 */
final class MapChip {
    private static final String TAG = "MorpheBatteryIcon";
    private static final String MAPS_ACTIVITY = "com.google.android.maps.MapsActivity";
    private static final long TICK_MS = 500, HUNG_MS = 2000;
    /** Failed reads in a row that keep the last speed, and the last gear (as the floating window). */
    private static final int SPEED_MISSES = 3, GEAR_MISSES = 5;
    /** The smallest share of the display's width and height Maps' content may have for the pill (split-screen panes). */
    private static final float MIN_WIDTH = .45f, MIN_HEIGHT = .6f;
    private static final Runnable TICK = MapChip::tick;

    // Main thread.
    private static boolean installed, ticking, reading, hungLogged;
    private static long readingSince;
    private static int screenWidth, screenHeight;
    private static Application application;
    private static Handler main, reads;
    private static WeakReference<Activity> front = new WeakReference<>(null);
    private static WeakReference<Chip> chip = new WeakReference<>(null);
    // The reading thread.
    private static BydGear gear;
    private static boolean gearTried;
    private static int lastGear = BydGear.UNKNOWN, gearMisses, speedMisses;
    private static double lastReadSpeed = Double.NaN;
    // For the report.
    private static volatile String gearStatus = "not read", hidden = "not started";
    private static volatile boolean shown;
    private static volatile int shows, hung, lastSpeed = -1, lastPercent = -1, maxSpeed = -1;

    private MapChip() {
    }

    /** From BatteryIcon's injection point at the start of MapsActivity's onCreate: follows Maps' screens from then on. */
    static void install(Activity activity) {
        try {
            if (installed || !SafeMode.on(activity, SafeMode.BATTERY_ICON)) return;
            installed = true;
            application = activity.getApplication();
            main = new Handler(Looper.getMainLooper());
            application.registerActivityLifecycleCallbacks(new Lifecycle());
            ReportLog.i(TAG, "speed and battery on the map " + (BatteryIcon.mapOn(activity) ? "on" : "off in Settings"));
        } catch (Throwable error) {
            ReportLog.w(TAG, "speed and battery on the map not installed", error);
        }
    }

    /** Whether the pill can show in this process (installed: Battery icon's switch was on when Maps started). */
    static boolean installed() {
        return installed;
    }

    /** From the dialog's switch, main thread: starts or stops at once. */
    static void switched(boolean on) {
        if (!installed) return;
        if (on) {
            if (front.get() != null) start();
        } else {
            stop();
            hide("switched off");
        }
    }

    private static boolean isMaps(Activity activity) {
        return MAPS_ACTIVITY.equals(activity.getClass().getName());
    }

    private static final class Lifecycle implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityResumed(Activity activity) {
            if (!isMaps(activity)) return;
            try {
                front = new WeakReference<>(activity);
                screenWidth = 0;
                if (BatteryIcon.mapOn(activity)) start();
            } catch (Throwable error) {
                ReportLog.w(TAG, "speed and battery on the map not started", error);
            }
        }

        @Override
        public void onActivityPaused(Activity activity) {
            if (front.get() != activity) return;
            front = new WeakReference<>(null);
            stop();
            hide("Maps paused");
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
            Chip view = chip.get();
            if (view != null && view.getContext() == activity) chip = new WeakReference<>(null);
        }

        @Override public void onActivityCreated(Activity activity, Bundle state) { }
        @Override public void onActivityStarted(Activity activity) { }
        @Override public void onActivityStopped(Activity activity) { }
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
    }

    private static void start() {
        if (ticking) return;
        if (!BydBatteryPatch.isActive()) {
            hide("BYD battery off");
            return;
        }
        ticking = true;
        main.post(TICK);
    }

    private static void stop() {
        ticking = false;
        main.removeCallbacks(TICK);
    }

    // Main thread, every TICK_MS while the switch is on and MapsActivity is resumed: the cheap checks here, the BYD
    // reads on their own thread.
    private static void tick() {
        if (!ticking) return;
        Activity activity = front.get();
        if (activity == null || activity.isFinishing()) {
            ticking = false;
            return;
        }
        main.postDelayed(TICK, TICK_MS);
        try {
            String reason = hideReason(activity);
            if (reason != null) {
                hide(reason);
                return;
            }
            if (reading) {
                // A BYD call that does not come back: the battery alone, so no old speed stays on screen.
                if (SystemClock.elapsedRealtime() - readingSince > HUNG_MS) {
                    if (!hungLogged) {
                        hungLogged = true;
                        hung++;
                        ReportLog.w(TAG, "speed read did not come back within " + HUNG_MS + " ms, battery only");
                    }
                    show(Double.NaN, BydGear.UNKNOWN, BydBatteryPatch.shownPercent());
                }
                return;
            }
            reading = true;
            readingSince = SystemClock.elapsedRealtime();
            reads().post(() -> {
                double speed = readSpeed();
                int gearRead = readGear();
                int percent = BydBatteryPatch.shownPercent();
                main.post(() -> {
                    reading = false;
                    hungLogged = false;
                    show(speed, gearRead, percent);
                });
            });
        } catch (Throwable error) {
            hide("failed");
            ReportLog.w(TAG, "speed and battery on the map failed", error);
        }
    }

    private static Handler reads() {
        if (reads == null) {
            HandlerThread thread = new HandlerThread("MorpheMapSpeed", Process.THREAD_PRIORITY_BACKGROUND);
            thread.start();
            reads = new Handler(thread.getLooper());
        }
        return reads;
    }

    /** Why the pill is hidden now, or null to show it. Main thread; no binder call after the first in a resume. */
    private static String hideReason(Activity activity) {
        if (!BatteryIcon.mapOn(activity)) return "switched off";
        if (!SafeMode.on(activity, SafeMode.BATTERY_ICON)) return "safe mode";
        if (BydBatteryPatch.shownPercent() < 0) return "no battery reading";
        Display display = activity.getWindowManager().getDefaultDisplay();
        if (display == null || display.getDisplayId() != Display.DEFAULT_DISPLAY) return "other display";
        if (activity.isInPictureInPictureMode()) return "picture in picture";
        View content = activity.findViewById(android.R.id.content);
        if (!(content instanceof FrameLayout) || content.getWidth() == 0) return "no content view";
        if (screenWidth == 0) {
            DisplayMetrics real = new DisplayMetrics();
            display.getRealMetrics(real);
            screenWidth = real.widthPixels;
            screenHeight = real.heightPixels;
        }
        // Full screen or a split-screen pane of at least 45% of the width (split panes have the full height).
        if (content.getWidth() < screenWidth * MIN_WIDTH || content.getHeight() < screenHeight * MIN_HEIGHT) return "narrow window";
        return null;
    }

    // The reading thread: the last speed for a few failed reads in a row.
    private static double readSpeed() {
        double speed;
        try {
            speed = BydBatteryPatch.speedKmh();
        } catch (Throwable error) {
            speed = Double.NaN;
        }
        if (!Double.isNaN(speed)) {
            speedMisses = 0;
            lastReadSpeed = speed;
            return speed;
        }
        return ++speedMisses < SPEED_MISSES ? lastReadSpeed : Double.NaN;
    }

    // The reading thread: the last gear for a few failed reads in a row, as the floating window does.
    private static int readGear() {
        if (!gearTried) {
            gearTried = true;
            if (BydBatteryPatch.isByd()) {
                BydGear reader = new BydGear();
                gearStatus = reader.init(application);
                if (reader.ready()) gear = reader;
            } else {
                gearStatus = "not BYD";
            }
            ReportLog.i(TAG, "gear for the speed on the map: " + gearStatus);
        }
        BydGear reader = gear;
        int read = reader != null ? reader.read() : BydGear.UNKNOWN;
        gearMisses = read == BydGear.UNKNOWN ? gearMisses + 1 : 0;
        lastGear = read != BydGear.UNKNOWN ? read : gearMisses < GEAR_MISSES ? lastGear : BydGear.UNKNOWN;
        return lastGear;
    }

    // Main thread.
    private static void show(double speed, int gearRead, int percent) {
        Activity activity = front.get();
        if (!ticking || activity == null) return;
        try {
            if (percent < 0) {
                hide("no battery reading");
                return;
            }
            String reason = hideReason(activity);
            if (reason != null) {
                hide(reason);
                return;
            }
            Chip view = attach(activity);
            if (view == null) {
                hide("no content view");
                return;
            }
            int kmh = Double.isNaN(speed) || gearRead == BydGear.PARK ? -1 : (int) Math.round(speed);
            view.set(kmh, percent, night(activity), UiDensityPatch.isThai(activity));
            place(activity, view);
            if (view.getVisibility() != View.VISIBLE) view.setVisibility(View.VISIBLE);
            lastSpeed = kmh;
            lastPercent = percent;
            if (kmh > maxSpeed) maxSpeed = kmh;
            if (!shown) {
                shown = true;
                shows++;
                hidden = null;
                ReportLog.i(TAG, "speed and battery on the map shown");
                ReportBuilder.saveSnapshot(application, false);
            }
        } catch (Throwable error) {
            hide("failed");
            ReportLog.w(TAG, "speed and battery on the map not shown", error);
        }
    }

    private static void hide(String reason) {
        Chip view = chip.get();
        if (view != null && view.getVisibility() != View.GONE) view.setVisibility(View.GONE);
        if (shown || !reason.equals(hidden)) {
            boolean was = shown;
            shown = false;
            hidden = reason;
            if (was) {
                ReportLog.i(TAG, "speed and battery on the map hidden: " + reason);
                // At most once a minute: the report then carries the speeds shown up to here.
                if (application != null) ReportBuilder.saveSnapshot(application, false);
            }
        }
    }

    private static boolean night(Context context) {
        Boolean given = ColorScheme.givenNight();
        return given != null ? given : ColorScheme.nightColors(context);
    }

    // The pill on top of Maps' content: the one already there, else a new one (again when Maps replaced its content).
    private static Chip attach(Activity activity) {
        Chip view = chip.get();
        if (view != null && view.getContext() == activity && view.getParent() != null) return view;
        View content = activity.findViewById(android.R.id.content);
        if (!(content instanceof FrameLayout)) return null;
        FrameLayout frame = (FrameLayout) content;
        for (int index = 0; index < frame.getChildCount(); index++) {
            View child = frame.getChildAt(index);
            if (child instanceof Chip) {
                chip = new WeakReference<>((Chip) child);
                return (Chip) child;
            }
        }
        view = new Chip(activity);
        frame.addView(view, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        chip = new WeakReference<>(view);
        return view;
    }

    /** Whether the pill goes top right: Maps' cards on the left, which is also Maps' layout before it read the seat. */
    static boolean onRight() {
        return !DriverSide.RIGHT.equals(DriverSide.cardsSide());
    }

    // The top corner away from Maps' cards; below a status bar only when Maps' content lies under it.
    private static void place(Activity activity, Chip view) {
        boolean right = onRight();
        int margin = view.dp(16);
        int top = margin;
        View content = activity.findViewById(android.R.id.content);
        WindowInsets insets = view.getRootWindowInsets();
        if (insets != null && content != null) {
            int[] where = new int[2];
            content.getLocationInWindow(where);
            top += Math.max(0, insets.getSystemWindowInsetTop() - where[1]);
        }
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) view.getLayoutParams();
        int gravity = Gravity.TOP | (right ? Gravity.RIGHT : Gravity.LEFT);
        if (params.gravity == gravity && params.topMargin == top && params.leftMargin == margin && params.rightMargin == margin) return;
        params.gravity = gravity;
        params.setMargins(margin, top, margin, margin);
        view.setLayoutParams(params);
    }

    private static void openBattery(Activity activity) {
        try {
            if (activity.isFinishing() || !SafeMode.on(activity, SafeMode.BYD_BATTERY)) return;
            BydBatteryPatch.getSettingsAction(activity, null).run();
        } catch (Throwable error) {
            ReportLog.w(TAG, "BYD battery dialog not opened from the map", error);
        }
    }

    /** For the problem report (main process). */
    static JSONObject report(Context context) throws JSONException {
        String reason = hidden;
        int speed = lastSpeed, percent = lastPercent, max = maxSpeed;
        return new JSONObject()
                .put("on", BatteryIcon.mapOn(context))
                .put("installed", installed)
                .put("shown", shown)
                .put("hidden", reason != null ? reason : JSONObject.NULL)
                .put("shows", shows)
                .put("hung_reads", hung)
                .put("speed_kmh", speed >= 0 ? speed : JSONObject.NULL)
                .put("max_speed_kmh", max >= 0 ? max : JSONObject.NULL)
                .put("percent", percent >= 0 ? percent : JSONObject.NULL)
                .put("gear", gearStatus);
    }

    /**
     * The pill: the speed (bold) and "km/h", a divider, then the battery with the number inside; only the battery while
     * the speed is unknown or in P. Maps' card colors, night or day; 44 dp high with a soft shadow.
     */
    static final class Chip extends View {
        private static final int NIGHT_FILL = 0xF2131314, NIGHT_TEXT = 0xFFE3E3E3, NIGHT_UNIT = 0xFF9AA0A6, NIGHT_LINE = 0xFF444746;
        private static final int DAY_FILL = 0xFFFFFFFF, DAY_TEXT = 0xFF1F1F1F, DAY_UNIT = 0xFF5F6368, DAY_LINE = 0xFFDADCE0;
        private static final String UNIT = "km/h";
        private final Paint speedPaint = new Paint(Paint.ANTI_ALIAS_FLAG), unitPaint = new Paint(Paint.ANTI_ALIAS_FLAG),
                numberPaint = new Paint(Paint.ANTI_ALIAS_FLAG), linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final GradientDrawable pill = new GradientDrawable();
        private final float height, pad, gap, lineMargin, lineWidth, lineHeight;
        private int speed = Integer.MIN_VALUE, percent = -1;
        private Boolean night;
        private String speedText = "", batteryText = "";
        private BatteryIcon.Battery battery;

        Chip(Activity activity) {
            super(activity);
            height = dp(44);
            pad = dp(14);
            gap = dp(4);
            lineMargin = dp(11);
            lineWidth = Math.max(1, dp(1.5f));
            lineHeight = dp(22);
            speedPaint.setTypeface(Typeface.DEFAULT_BOLD);
            speedPaint.setTextSize(sp(26));
            unitPaint.setTextSize(sp(14));
            numberPaint.setTextSize(sp(21));
            pill.setCornerRadius(height / 2f);
            setBackground(pill);
            setElevation(dp(3));
            setVisibility(View.GONE);
            setOnClickListener(view -> openBattery(activity));
        }

        int dp(float value) {
            return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
        }

        private float sp(float value) {
            return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value, getResources().getDisplayMetrics());
        }

        /** [kmh] -1 for none. Redraws on a change; measures again only when the speed appears or goes. */
        void set(int kmh, int level, boolean isNight, boolean thai) {
            boolean colors = night == null || night != isNight;
            if (kmh == speed && level == percent && !colors) return;
            // The width changes only when the speed appears or goes (P, or no reading); digits and levels keep it.
            boolean resize = (kmh < 0) != (speed < 0) || speed == Integer.MIN_VALUE || level != percent;
            if (level != percent) {
                battery = new BatteryIcon.Battery(level);
                batteryText = level + "%";
                percent = level;
            }
            speed = kmh;
            speedText = kmh >= 0 ? Integer.toString(kmh) : "";
            if (colors) {
                night = isNight;
                pill.setColor(isNight ? NIGHT_FILL : DAY_FILL);
                speedPaint.setColor(isNight ? NIGHT_TEXT : DAY_TEXT);
                numberPaint.setColor(isNight ? NIGHT_TEXT : DAY_TEXT);
                unitPaint.setColor(isNight ? NIGHT_UNIT : DAY_UNIT);
                linePaint.setColor(isNight ? NIGHT_LINE : DAY_LINE);
            }
            setContentDescription(kmh >= 0
                    ? (thai ? "ความเร็ว " + kmh + " กม./ชม. แบต " + level + "%" : "Speed " + kmh + " km/h, battery " + level + "%")
                    : (thai ? "แบต " + level + "%" : "Battery " + level + "%"));
            if (resize) requestLayout();
            invalidate();
        }

        // The speed's room: three digits (the SDK's speed stops at 282), the number right-aligned in it, so the pill keeps
        // one width while driving (9 to 10, 99 to 100 and back) and "km/h" never moves.
        private float speedWidth() {
            return Math.max(speedPaint.measureText(speedText), speedPaint.measureText("000"));
        }

        private float batteryWidth() {
            return battery != null ? battery.getSize(numberPaint, batteryText, 0, batteryText.length(), null) : 0;
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            float width = pad + batteryWidth() + pad;
            if (speed >= 0) width += speedWidth() + gap + unitPaint.measureText(UNIT) + 2 * lineMargin + lineWidth;
            setMeasuredDimension((int) Math.ceil(width), (int) Math.ceil(height));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float x = pad;
            if (speed >= 0) {
                float baseline = height / 2f - (speedPaint.ascent() + speedPaint.descent()) / 2f;
                float room = speedWidth();
                canvas.drawText(speedText, x + room - speedPaint.measureText(speedText), baseline, speedPaint);
                x += room + gap;
                canvas.drawText(UNIT, x, baseline, unitPaint);
                x += unitPaint.measureText(UNIT) + lineMargin;
                canvas.drawRect(x, (height - lineHeight) / 2f, x + lineWidth, (height + lineHeight) / 2f, linePaint);
                x += lineWidth + lineMargin;
            }
            if (battery != null) {
                float y = height / 2f - (numberPaint.ascent() + numberPaint.descent()) / 2f;
                battery.draw(canvas, batteryText, 0, batteryText.length(), x, 0, Math.round(y), (int) height, numberPaint);
            }
        }
    }
}
