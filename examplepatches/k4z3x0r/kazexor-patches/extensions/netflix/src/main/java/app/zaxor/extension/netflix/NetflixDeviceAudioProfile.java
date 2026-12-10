/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixDeviceAudioProfile.java
package app.zaxor.extension.netflix;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioDeviceCallback;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 100% Non-Root Per-Device Audio Profile auto-switcher (API 26+ AudioDeviceCallback).
 * Remembers independent Boost dB (0..15) and Cinema DSP presets (Off / Night DRC / Dialogue / Bass)
 * per output route (Bluetooth, Wired/USB, Speaker) WITHOUT mutating global Audio Boost/DSP preferences.
 */
@SuppressWarnings("unused")
public final class NetflixDeviceAudioProfile {

    public static final String ROUTE_BLUETOOTH = "bluetooth";
    public static final String ROUTE_WIRED = "wired";
    public static final String ROUTE_SPEAKER = "speaker";

    // Numeric constants avoid AnimalSniffer API 26 symbol errors on API 28/31 device types.
    private static final int TYPE_HEARING_AID_API28 = 23;
    private static final int TYPE_BLE_HEADSET_API31 = 26;

    private static final AtomicBoolean REGISTERED = new AtomicBoolean(false);
    private static volatile Handler mainHandler;
    private static volatile String activeRoute = ROUTE_SPEAKER;

    private NetflixDeviceAudioProfile() {
    }

    private static Handler getMainHandler() {
        Handler h = mainHandler;
        if (h == null) {
            h = new Handler(Looper.getMainLooper());
            mainHandler = h;
        }
        return h;
    }

    public static void register(Context context) {
        if (context == null) {
            return;
        }
        try {
            if (Process.isIsolated()) {
                return;
            }
        } catch (Throwable ignored) {
        }
        if (!REGISTERED.compareAndSet(false, true)) {
            return;
        }
        final Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        try {
            AudioManager am = (AudioManager) appCtx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) {
                REGISTERED.set(false);
                return;
            }
            activeRoute = detectCurrentRoute(appCtx);
            if (NetflixSettings.isActive(NetflixPatchFeature.PER_DEVICE_AUDIO_PROFILES)) {
                applyRouteProfile(appCtx, activeRoute, false);
            }
            am.registerAudioDeviceCallback(new AudioDeviceCallback() {
                @Override
                public void onAudioDevicesAdded(AudioDeviceInfo[] addedDevices) {
                    handleRouteChange(appCtx);
                }

                @Override
                public void onAudioDevicesRemoved(AudioDeviceInfo[] removedDevices) {
                    handleRouteChange(appCtx);
                }
            }, getMainHandler());
        } catch (Throwable t) {
            REGISTERED.set(false);
            NetflixLogger.warn("NetflixDeviceAudioProfile register skipped: " + t.getMessage());
        }
    }

    private static void handleRouteChange(Context appCtx) {
        String next = detectCurrentRoute(appCtx);
        String prev = activeRoute;
        activeRoute = next;
        if (!next.equals(prev) && NetflixSettings.isActive(NetflixPatchFeature.PER_DEVICE_AUDIO_PROFILES)) {
            applyRouteProfile(appCtx, next, true);
        }
    }

    public static String getActiveRoute() {
        return activeRoute;
    }

    static void setActiveRouteForTest(String route) {
        if (ROUTE_BLUETOOTH.equals(route) || ROUTE_WIRED.equals(route) || ROUTE_SPEAKER.equals(route)) {
            activeRoute = route;
        }
    }

    public static String detectCurrentRoute(Context ctx) {
        if (ctx == null) {
            return ROUTE_SPEAKER;
        }
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) {
                return ROUTE_SPEAKER;
            }
            AudioDeviceInfo[] devices = am.getDevices(AudioManager.GET_DEVICES_OUTPUTS);
            if (devices == null) {
                return ROUTE_SPEAKER;
            }
            int[] types = new int[devices.length];
            for (int i = 0; i < devices.length; i++) {
                types[i] = devices[i] != null ? devices[i].getType() : -1;
            }
            return classifyDeviceTypes(types);
        } catch (Throwable ignored) {
            return ROUTE_SPEAKER;
        }
    }

    /** Pure route classifier (Bluetooth > Wired/USB > Speaker). */
    static String classifyDeviceTypes(int[] outputTypes) {
        if (outputTypes == null) {
            return ROUTE_SPEAKER;
        }
        boolean hasBt = false;
        boolean hasWired = false;
        for (int t : outputTypes) {
            if (t == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP
                    || t == AudioDeviceInfo.TYPE_BLUETOOTH_SCO
                    || t == TYPE_BLE_HEADSET_API31
                    || t == TYPE_HEARING_AID_API28) {
                hasBt = true;
            } else if (t == AudioDeviceInfo.TYPE_WIRED_HEADPHONES
                    || t == AudioDeviceInfo.TYPE_WIRED_HEADSET
                    || t == AudioDeviceInfo.TYPE_USB_HEADSET
                    || t == AudioDeviceInfo.TYPE_USB_DEVICE) {
                hasWired = true;
            }
        }
        if (hasBt) {
            return ROUTE_BLUETOOTH;
        }
        if (hasWired) {
            return ROUTE_WIRED;
        }
        return ROUTE_SPEAKER;
    }

    /** Returns true when audio is routed to personal headphones, earbuds, USB DAC, or hearing aid. */
    public static boolean isPersonalHeadphoneRoute(Context ctx) {
        String r = detectCurrentRoute(ctx);
        activeRoute = r;
        return ROUTE_BLUETOOTH.equals(r) || ROUTE_WIRED.equals(r);
    }

    public static void applyCurrentRouteNow(Context ctx) {
        if (ctx == null) {
            return;
        }
        String r = detectCurrentRoute(ctx);
        activeRoute = r;
        if (NetflixSettings.isActive(NetflixPatchFeature.PER_DEVICE_AUDIO_PROFILES)) {
            applyRouteProfile(ctx, r, false);
        }
    }

    /**
     * Activates the route's saved profile without overwriting global Audio Boost / DSP settings.
     * {@link NetflixAudioDsp} reads directly from the active route profile when this feature is ON.
     */
    public static void applyRouteProfile(Context ctx, String route, boolean notifyToast) {
        if (route == null) {
            return;
        }
        activeRoute = route;
        int db = NetflixSettings.getDeviceProfileBoostDb(route);
        String dsp = NetflixSettings.getDeviceProfileDspPreset(route);
        NetflixAudioDsp.refresh();
        NetflixLogger.info("Switched audio profile [" + route + "]: +" + db + " dB, DSP=" + dsp);
        if (notifyToast && ctx != null && NetflixNoisyGuard.isPlayerForeground() && !NetflixAppLock.isLocked()) {
            try {
                final Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
                final String msg = NetflixI18n.t(
                        "Âm thanh " + routeLabel(route) + ": +" + db + " dB · " + dspLabel(dsp),
                        routeLabel(route) + " Audio: +" + db + " dB · " + dspLabel(dsp));
                getMainHandler().post(new Runnable() {
                    @Override
                    public void run() {
                        if (NetflixAppLock.isLocked()) {
                            return;
                        }
                        try {
                            Toast.makeText(appCtx, msg, Toast.LENGTH_SHORT).show();
                        } catch (Throwable ignored) {
                        }
                    }
                });
            } catch (Throwable ignored) {
            }
        }
    }

    public static String routeLabel(String route) {
        if (ROUTE_BLUETOOTH.equals(route)) {
            return "Bluetooth";
        }
        if (ROUTE_WIRED.equals(route)) {
            return NetflixI18n.t("Tai nghe dây / USB", "Wired / USB");
        }
        return NetflixI18n.t("Loa ngoài", "Speaker");
    }

    private static String dspLabel(String preset) {
        if (NetflixAudioDsp.PRESET_NIGHT_DRC.equals(preset)) {
            return NetflixI18n.t("Đêm DRC", "Night DRC");
        }
        if (NetflixAudioDsp.PRESET_DIALOGUE.equals(preset)) {
            return NetflixI18n.t("Thoại rõ", "Dialogue");
        }
        if (NetflixAudioDsp.PRESET_CINEMA_BASS.equals(preset)) {
            return "Cinema Bass";
        }
        return NetflixI18n.t("Tắt DSP", "DSP Off");
    }

    public static void showDialog(final Activity activity, final Runnable onChanged) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || NetflixAppLock.isLocked()) {
            return;
        }

        final ScrollView scroll = new ScrollView(activity);
        scroll.setBackgroundColor(0xFF141414);
        final LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(activity, 16);
        root.setPadding(pad, pad, pad, pad);
        scroll.addView(root);

        final Runnable[] rebuild = new Runnable[1];
        rebuild[0] = new Runnable() {
            @Override
            public void run() {
                root.removeAllViews();
                final String curDetected = detectCurrentRoute(activity);
                activeRoute = curDetected;
                boolean featureActive = NetflixSettings.isActive(NetflixPatchFeature.PER_DEVICE_AUDIO_PROFILES);

                TextView title = new TextView(activity);
                title.setText(NetflixI18n.t("Hồ sơ Âm thanh theo Thiết bị", "Per-Device Audio Profiles"));
                title.setTextColor(Color.WHITE);
                title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
                title.setTypeface(Typeface.DEFAULT_BOLD);
                root.addView(title);

                TextView sub = new TextView(activity);
                sub.setText(NetflixI18n.t(
                        "Trạng thái: " + (featureActive ? "ĐANG BẬT" : "ĐANG TẮT (bật công tắc trong Hub)")
                                + "\nNgõ ra hiện tại: " + routeLabel(curDetected) + " • Tự đổi Boost & DSP khi cắm/kết nối tai nghe.",
                        "Status: " + (featureActive ? "ACTIVE" : "OFF (enable switch in Hub)")
                                + "\nActive output: " + routeLabel(curDetected) + " • Auto-switches Boost & DSP on route change."));
                sub.setTextColor(0xFFB3B3B3);
                sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                sub.setPadding(0, dp(activity, 4), 0, dp(activity, 10));
                root.addView(sub);

                String[] routes = {ROUTE_BLUETOOTH, ROUTE_WIRED, ROUTE_SPEAKER};
                for (final String route : routes) {
                    LinearLayout card = new LinearLayout(activity);
                    card.setOrientation(LinearLayout.VERTICAL);
                    GradientDrawable cbg = new GradientDrawable();
                    cbg.setColor(0xFF1E1E1E);
                    cbg.setCornerRadius(dp(activity, 10));
                    if (route.equals(curDetected)) {
                        cbg.setStroke(dp(activity, 1), 0xFFE50914);
                    }
                    card.setBackground(cbg);
                    int cp = dp(activity, 12);
                    card.setPadding(cp, cp, cp, cp);
                    LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    clp.bottomMargin = dp(activity, 10);
                    card.setLayoutParams(clp);

                    final int curDb = NetflixSettings.getDeviceProfileBoostDb(route);
                    final String curDsp = NetflixSettings.getDeviceProfileDspPreset(route);

                    TextView rt = new TextView(activity);
                    rt.setText(routeLabel(route)
                            + (route.equals(curDetected) ? NetflixI18n.t(" (Đang dùng)", " (Active)") : "")
                            + "  •  +" + curDb + " dB · " + dspLabel(curDsp));
                    rt.setTextColor(Color.WHITE);
                    rt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                    rt.setTypeface(Typeface.DEFAULT_BOLD);
                    card.addView(rt);

                    // Boost dB row
                    final int[] dbs = {0, 3, 6, 9, 12, 15};
                    String[] dbLabels = new String[dbs.length];
                    Runnable[] dbActions = new Runnable[dbs.length];
                    for (int i = 0; i < dbs.length; i++) {
                        final int v = dbs[i];
                        dbLabels[i] = (curDb == v ? "● " : "") + (v == 0 ? "0 dB" : "+" + v + " dB");
                        dbActions[i] = new Runnable() {
                            @Override
                            public void run() {
                                if (NetflixAppLock.isLocked()) {
                                    return;
                                }
                                NetflixSettings.setDeviceProfileBoostDb(route, v);
                                if (route.equals(activeRoute)
                                        && NetflixSettings.isActive(NetflixPatchFeature.PER_DEVICE_AUDIO_PROFILES)) {
                                    applyRouteProfile(activity, route, false);
                                }
                                rebuild[0].run();
                                if (onChanged != null) {
                                    onChanged.run();
                                }
                            }
                        };
                    }
                    card.addView(makeChipRow(activity, dbLabels, dbActions));

                    // DSP preset row
                    final String[] dsps = {
                            NetflixAudioDsp.PRESET_OFF,
                            NetflixAudioDsp.PRESET_NIGHT_DRC,
                            NetflixAudioDsp.PRESET_DIALOGUE,
                            NetflixAudioDsp.PRESET_CINEMA_BASS
                    };
                    String[] dspLabels = new String[dsps.length];
                    Runnable[] dspActions = new Runnable[dsps.length];
                    for (int i = 0; i < dsps.length; i++) {
                        final String p = dsps[i];
                        dspLabels[i] = (p.equals(curDsp) ? "● " : "") + dspLabel(p);
                        dspActions[i] = new Runnable() {
                            @Override
                            public void run() {
                                if (NetflixAppLock.isLocked()) {
                                    return;
                                }
                                NetflixSettings.setDeviceProfileDspPreset(route, p);
                                if (route.equals(activeRoute)
                                        && NetflixSettings.isActive(NetflixPatchFeature.PER_DEVICE_AUDIO_PROFILES)) {
                                    applyRouteProfile(activity, route, false);
                                }
                                rebuild[0].run();
                                if (onChanged != null) {
                                    onChanged.run();
                                }
                            }
                        };
                    }
                    card.addView(makeChipRow(activity, dspLabels, dspActions));
                    root.addView(card);
                }
            }
        };
        rebuild[0].run();

        AlertDialog dialog = new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_NoActionBar)
                .setView(scroll)
                .setPositiveButton(NetflixI18n.t("Xong", "Done"), null)
                .create();
        NetflixAppLock.secureAndTrackDialog(dialog);
        dialog.show();
    }

    private static View makeChipRow(Context ctx, String[] labels, final Runnable[] actions) {
        HorizontalScrollView hsv = new HorizontalScrollView(ctx);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setHorizontalFadingEdgeEnabled(true);
        hsv.setFadingEdgeLength(dp(ctx, 20));
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.topMargin = dp(ctx, 8);
        hsv.setLayoutParams(hlp);

        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            Button b = new Button(ctx);
            b.setText(labels[i]);
            b.setAllCaps(false);
            b.setTextColor(Color.WHITE);
            b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xFF2B2B2B);
            bg.setCornerRadius(dp(ctx, 8));
            b.setBackground(bg);
            b.setMinHeight(0);
            b.setMinimumHeight(0);
            b.setMinWidth(0);
            b.setMinimumWidth(0);
            b.setPadding(dp(ctx, 10), dp(ctx, 6), dp(ctx, 10), dp(ctx, 6));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) {
                lp.leftMargin = dp(ctx, 6);
            }
            b.setLayoutParams(lp);
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    actions[idx].run();
                }
            });
            row.addView(b);
        }
        hsv.addView(row);
        return hsv;
    }

    private static int dp(Context ctx, int v) {
        return Math.round(v * ctx.getResources().getDisplayMetrics().density);
    }

    static void resetForTest() {
        REGISTERED.set(false);
        activeRoute = ROUTE_SPEAKER;
    }
}
