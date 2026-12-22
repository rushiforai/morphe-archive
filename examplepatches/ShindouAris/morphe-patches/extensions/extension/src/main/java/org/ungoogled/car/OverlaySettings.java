package org.ungoogled.car;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * The Waze Mod overlay on Android Auto: whether it shows, where, and how big. Set on the phone, in Customization
 * (org.ungoogled.ui.CustomizationActivity), and read live by the car screen in the same process.
 */
public final class OverlaySettings implements SharedPreferences.OnSharedPreferenceChangeListener {
    private static final String PREFERENCES = "ungoogled_car_overlay";
    private static final String ENABLED = "enabled", POSITION = "position", SCALE = "scale", STYLE = "style";
    private static final String XADAS = "xadas";
    private static final String ALERT_RAIL = "alert_rail";
    private static final String ALERT_POSITION = "alert_rail_position";
    private static final String ALERT_SCALE = "alert_scale";
    private static final String OVERSPEED_BORDER = "overspeed_border";
    private static final String ROTARY_CONTROLS = "rotary_controls";
    private static final String NATIVE_ROTARY = "native_rotary";
    private static final String DYNAMIC_SPEEDOMETER = "dynamic_speedometer";
    private static final String IGNORE_SPEEDOMETER_SAFE_ZONE = "ignore_speedometer_safe_zone";

    public static final String[] ALERT_STYLE_LABELS = {"Rail (V2)", "List (V1)"};
    public static final String ALERT_POSITION_TITLE = "Alert position";
    public static final String[] ALERT_POSITION_LABELS = {"Automatic", "Left", "Right"};
    static final int ALERTS_AUTO = 0, ALERTS_LEFT = 1, ALERTS_RIGHT = 2;
    public static final int[] ALERT_SCALES = {40, 50, 60, 70, 80, 90, 100, 110, 120, 130, 140, 150, 160, 170, 180};
    static final int DEFAULT_ALERT_SCALE = 80;

    public static boolean alertRail(Context context) {
        return preferences(context).getBoolean(ALERT_RAIL, true);
    }

    public static void setAlertRail(Context context, boolean enabled) {
        preferences(context).edit().putBoolean(ALERT_RAIL, enabled).apply();
    }

    public static int alertPosition(Context context) {
        int position = preferences(context).getInt(ALERT_POSITION, ALERTS_AUTO);
        return position == ALERTS_LEFT || position == ALERTS_RIGHT ? position : ALERTS_AUTO;
    }

    public static void setAlertPosition(Context context, int position) {
        preferences(context).edit().putInt(ALERT_POSITION, position).apply();
    }

    public static int alertScale(Context context) {
        return clampAlertScale(preferences(context).getInt(ALERT_SCALE, DEFAULT_ALERT_SCALE));
    }

    public static void setAlertScale(Context context, int value) {
        preferences(context).edit().putInt(ALERT_SCALE, clampAlertScale(value)).apply();
    }

    public static boolean overspeedBorder(Context context) {
        return preferences(context).getBoolean(OVERSPEED_BORDER, false);
    }

    public static void setOverspeedBorder(Context context, boolean enabled) {
        preferences(context).edit().putBoolean(OVERSPEED_BORDER, enabled).apply();
    }

    static boolean rotaryControls(Context context, boolean defaultEnabled) {
        return preferences(context).getBoolean(ROTARY_CONTROLS, defaultEnabled);
    }

    public static boolean nativeRotary(Context context) {
        return preferences(context).getBoolean(NATIVE_ROTARY, false);
    }

    public static void setNativeRotary(Context context, boolean enabled) {
        preferences(context).edit().putBoolean(NATIVE_ROTARY, enabled).apply();
    }

    static void setRotaryControls(Context context, boolean enabled, boolean defaultEnabled) {
        SharedPreferences.Editor editor = preferences(context).edit();
        if (enabled == defaultEnabled) editor.remove(ROTARY_CONTROLS);
        else editor.putBoolean(ROTARY_CONTROLS, enabled);
        editor.apply();
    }

    static int clampAlertScale(int value) {
        return Math.max(ALERT_SCALES[0], Math.min(ALERT_SCALES[ALERT_SCALES.length - 1], value));
    }

    public static boolean dynamicSpeedometer(Context context) {
        return preferences(context).getBoolean(DYNAMIC_SPEEDOMETER, true);
    }

    public static void setDynamicSpeedometer(Context context, boolean enabled) {
        preferences(context).edit().putBoolean(DYNAMIC_SPEEDOMETER, enabled).apply();
    }

    public static boolean ignoreSpeedometerSafeZone(Context context) {
        return preferences(context).getBoolean(IGNORE_SPEEDOMETER_SAFE_ZONE, false);
    }

    public static void setIgnoreSpeedometerSafeZone(Context context, boolean enabled) {
        preferences(context).edit().putBoolean(IGNORE_SPEEDOMETER_SAFE_ZONE, enabled).apply();
    }

    /** Whether the distance to the vehicle ahead from xADAS Pro shows too. */
    public static boolean xadas(Context context) {
        return preferences(context).getBoolean(XADAS, true);
    }

    public static void setXadas(Context context, boolean on) {
        preferences(context).edit().putBoolean(XADAS, on).apply();
    }

    /** Aligned left, with room for Maps' controls on wide displays. */
    public static final int LEFT = 0;
    /** Top right corner of Maps' part of the screen. */
    public static final int TOP_RIGHT = 1;
    public static final String[] POSITION_LABELS = {"Left edge", "Top right"};
    /** Available overlay sizes, as percentages of the default size. */
    public static final int[] SCALES = {
            60, 70, 80, 90, 100, 110, 120, 130, 140, 150, 160, 170, 180,
            190, 200, 210, 220, 230, 240, 250, 260, 270, 280, 290, 300,
    };

    public static final int STYLE_BADGE = 2, STYLE_DIAL = 3, STYLE_SIGNS = 4, STYLE_INTEGRATED = 5;
    public static final int[] STYLES = {STYLE_DIAL, STYLE_BADGE, STYLE_SIGNS, STYLE_INTEGRATED};
    public static final String[] STYLE_LABELS = {"Speed dial beside the sign", "Small speed badge on the sign",
            "Signs only", "Speedometer with alerts (V3)"};

    private static final String V3_SPEED = "v3_current_speed", PHONE_V3_SPEED = "phone_v3_current_speed";

    public static boolean showV3Speed(Context context, boolean phone) {
        return preferences(context).getBoolean(phone ? PHONE_V3_SPEED : V3_SPEED, true);
    }

    public static void setShowV3Speed(Context context, boolean phone, boolean show) {
        preferences(context).edit().putBoolean(phone ? PHONE_V3_SPEED : V3_SPEED, show).apply();
    }

    public static int style(Context context) {
        int style = preferences(context).getInt(STYLE, STYLE_DIAL);
        return style == STYLE_BADGE || style == STYLE_SIGNS || style == STYLE_INTEGRATED ? style : STYLE_DIAL;
    }

    public static void setStyle(Context context, int style) {
        preferences(context).edit().putInt(STYLE, style).apply();
    }

    private static SharedPreferences preferences(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    public static boolean enabled(Context context) {
        return preferences(context).getBoolean(ENABLED, true);
    }

    public static void setEnabled(Context context, boolean enabled) {
        preferences(context).edit().putBoolean(ENABLED, enabled).apply();
    }

    public static int position(Context context) {
        int position = preferences(context).getInt(POSITION, LEFT);
        return position == TOP_RIGHT ? TOP_RIGHT : LEFT;
    }

    public static void setPosition(Context context, int position) {
        preferences(context).edit().putInt(POSITION, position).apply();
    }

    public static int scale(Context context) {
        return Math.max(SCALES[0], Math.min(SCALES[SCALES.length - 1], preferences(context).getInt(SCALE, 100)));
    }

    public static void setScale(Context context, int scale) {
        preferences(context).edit().putInt(SCALE, scale).apply();
    }

    // What the overlay draws with, kept up to date.
    private final Context context;
    private final Runnable onChange;
    volatile boolean enabled;
    volatile int position;
    volatile int scale;
    volatile int style;
    volatile boolean showV3Speed;
    volatile boolean xadas;
    volatile boolean alertRail;
    volatile int alertPosition;
    volatile int alertScale;
    volatile boolean overspeedBorder;
    volatile boolean dynamicSpeedometer;
    volatile boolean ignoreSpeedometerSafeZone;

    /** Follows the settings; [onChange] runs when they change. */
    OverlaySettings(Context context, Runnable onChange) {
        this.context = context.getApplicationContext();
        this.onChange = onChange;
        read();
        preferences(this.context).registerOnSharedPreferenceChangeListener(this);
    }

    void close() {
        preferences(context).unregisterOnSharedPreferenceChangeListener(this);
    }

    private void read() {
        enabled = enabled(context);
        position = position(context);
        scale = scale(context);
        style = style(context);
        showV3Speed = showV3Speed(context, false);
        xadas = xadas(context);
        alertRail = alertRail(context);
        alertPosition = alertPosition(context);
        alertScale = alertScale(context);
        overspeedBorder = overspeedBorder(context);
        dynamicSpeedometer = dynamicSpeedometer(context);
        ignoreSpeedometerSafeZone = ignoreSpeedometerSafeZone(context);
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences preferences, String key) {
        read();
        onChange.run();
    }
}
