/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixCinemaHud.java
// Java / Android API 26+ / Read-only Live Cinema "Stats for Nerds" Playback Telemetry HUD

package app.zaxor.extension.netflix;

import android.app.Activity;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaCodecInfo;
import android.media.MediaCodecList;
import android.media.MediaDrm;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.Locale;
import java.util.UUID;

/**
 * Live read-only "Stats for Nerds" playback telemetry HUD rendered inside {@code PlayerActivity}.
 *
 * <p>Reports playback timecode, speed, active SurfaceView dimensions, zoom mode, display refresh rate,
 * thermal pressure, hardware codec/HDR readiness, read-only Widevine level, audio route/DSP,
 * network transport, manual bitrate ceiling, and Java heap footprint — 100% read-only and
 * Widevine-L1 intact (never mutates {@link MediaDrm} or secure video surfaces).</p>
 */
@SuppressWarnings("unused")
public final class NetflixCinemaHud {

    private static final String TAG_STATS_HUD = "zaxor_cinema_stats_hud";
    private static final UUID WIDEVINE_UUID = new UUID(0xEDEF8BA979D64ACEL, 0xA3C827DCD51D21EDL);

    private static volatile WeakReference<Activity> playerRef;
    private static volatile WeakReference<SurfaceView> surfaceRef;
    private static volatile Handler mainHandler;
    private static volatile long lastHudRefreshUptimeMs;
    private static volatile String cachedStaticCaps;

    private static final class Api28 {
        static void closeDrm(MediaDrm drm) {
            drm.close();
        }
    }

    private static final class Api29 {
        static boolean isHardwareAccelerated(MediaCodecInfo info) {
            return info.isHardwareAccelerated();
        }
    }

    private NetflixCinemaHud() {
    }

    private static Handler getMainHandler() {
        Handler h = mainHandler;
        if (h == null) {
            h = new Handler(Looper.getMainLooper());
            mainHandler = h;
        }
        return h;
    }

    public static void registerSurfaceView(SurfaceView sv) {
        if (sv != null) {
            surfaceRef = new WeakReference<>(sv);
        }
    }

    public static void onPlayerResumed(Activity activity) {
        if (activity == null) return;
        playerRef = new WeakReference<>(activity);
        refreshHud(activity);
    }

    public static void onPlayerDestroyed(Activity activity) {
        Activity cur = playerRef != null ? playerRef.get() : null;
        if (cur == activity) {
            playerRef = null;
            surfaceRef = null;
        }
        lastHudRefreshUptimeMs = 0L;
    }

    public static void onPlaybackHeartbeat() {
        if (!NetflixSettings.isShowCinemaStatsHud()) {
            return;
        }
        long now = SystemClock.elapsedRealtime();
        if (now - lastHudRefreshUptimeMs < 950L) {
            return;
        }
        lastHudRefreshUptimeMs = now;
        final Activity act = playerRef != null ? playerRef.get() : null;
        if (act == null || act.isFinishing() || act.isDestroyed()) {
            return;
        }
        try {
            getMainHandler().post(new Runnable() {
                @Override
                public void run() {
                    refreshHud(act);
                }
            });
        } catch (Throwable ignored) {
        }
    }

    public static void refreshActiveHud() {
        final Activity act = playerRef != null ? playerRef.get() : null;
        if (act == null || act.isFinishing() || act.isDestroyed()) {
            return;
        }
        try {
            getMainHandler().post(new Runnable() {
                @Override
                public void run() {
                    refreshHud(act);
                }
            });
        } catch (Throwable ignored) {
        }
    }

    public static void refreshHud(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_STATS_HUD);

        boolean eligible = NetflixSettings.isApplied(NetflixPatchFeature.PLAYER_AB_LOOP)
                || NetflixSettings.isApplied(NetflixPatchFeature.UNLOCK_CODECS_HDR)
                || NetflixSettings.isApplied(NetflixPatchFeature.REMOVE_BITRATE_CAP);
        boolean want = eligible
                && NetflixSettings.isShowCinemaStatsHud()
                && !NetflixPlayerToolbox.isBlackoutActive()
                && !NetflixAppLock.isLocked();
        if (!want) {
            if (existing != null) {
                root.removeView(existing);
            }
            return;
        }

        TextView hud;
        if (existing instanceof TextView) {
            hud = (TextView) existing;
        } else {
            float d = activity.getResources().getDisplayMetrics().density;
            hud = new TextView(activity);
            hud.setTag(TAG_STATS_HUD);
            hud.setClickable(true);
            hud.setFocusable(false);
            hud.setTypeface(Typeface.MONOSPACE);
            hud.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
            hud.setTextColor(0xE6EAF6FF);
            hud.setLineSpacing(1.2f * d, 1.0f);
            hud.setPadding(Math.round(8 * d), Math.round(5 * d), Math.round(8 * d), Math.round(5 * d));
            hud.setElevation(13 * d);

            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0x7A080B12);
            bg.setCornerRadius(9 * d);
            bg.setStroke(Math.max(1, Math.round(d)), 0x55E50914);
            hud.setBackground(bg);

            // 1-tap directly on HUD dismisses it so it never obstructs playback unexpectedly
            hud.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    NetflixSettings.setShowCinemaStatsHud(false);
                    refreshHud(activity);
                    try {
                        Toast.makeText(activity,
                                NetflixI18n.t("Đã ẩn bảng Aurora HUD (bật lại trong Studio Toolbox)",
                                        "Hidden Aurora Stats HUD (re-enable in Studio Toolbox)"),
                                Toast.LENGTH_SHORT).show();
                    } catch (Throwable ignored) {
                    }
                }
            });

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.START);
            lp.setMargins(Math.round(14 * d), Math.round(48 * d), 0, 0);
            root.addView(hud, lp);
        }

        hud.setText(buildHudSnapshot(activity));
    }

    public static String buildHudSnapshot(Activity activity) {
        String timeStr = NetflixPlayerToolbox.formatMs(NetflixPlayerToolbox.getCurrentPosMs());
        float speed = NetflixSettings.isActive(NetflixPatchFeature.PERSISTENT_PLAYBACK_SPEED)
                ? NetflixSettings.getPersistentSpeedX100() / 100.0f : 1.0f;

        String surfDims = resolveSurfaceDimensions(activity);
        String zoomLabel = formatZoomLabel(NetflixSettings.getVideoZoomPercent());
        String hzLabel = resolveRefreshRateLabel(activity);
        String thermalLabel = formatThermalLabel(NetflixWaveVController.readThermalStatus(activity));
        String netLabel = resolveNetworkTransport(activity);
        String bwLabel = formatBitrateCeilingLabel(NetflixSettings.getManualBitrateCeilingKbps(),
                NetflixSettings.isActive(NetflixPatchFeature.REMOVE_BITRATE_CAP));

        String route = NetflixDeviceAudioProfile.routeLabel(NetflixDeviceAudioProfile.detectCurrentRoute(activity));
        int boostDb = NetflixAudioDsp.getBoostGainMb() / 100;
        String dsp = NetflixAudioDsp.getEffectiveDspPreset();
        long heapMb = Math.max(1L, (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / (1024L * 1024L));

        String caps = getStaticDeviceCaps(activity);
        String extSub = NetflixExternalSubtitles.hasLoadedSubtitles()
                ? "SRT(" + NetflixExternalSubtitles.getLoadedCueCount() + " " + NetflixExternalSubtitles.formatOffsetLabel(NetflixExternalSubtitles.getSyncOffsetMs()) + ")"
                : "Native";

        return formatHudLines(timeStr, speed, surfDims, zoomLabel, hzLabel, thermalLabel,
                caps, netLabel, bwLabel, route, boostDb, dsp, extSub, heapMb);
    }

    public static String formatHudLines(
            String timecode,
            float speed,
            String surfaceDims,
            String zoomLabel,
            String refreshHz,
            String thermal,
            String staticCaps,
            String network,
            String bitrateCap,
            String audioRoute,
            int boostDb,
            String dspPreset,
            String subtitleInfo,
            long heapMb
    ) {
        return String.format(Locale.US,
                "Aurora HUD  %s @ %.2fx  •  %s (%s)  [✕]\n"
                        + "DISP  %s  •  Thermal: %s  •  %s\n"
                        + "NET   %s  •  Cap: %s  •  Sub: %s\n"
                        + "AUD   %s +%ddB (%s)  •  Heap %dMB",
                timecode, speed, surfaceDims, zoomLabel,
                refreshHz, thermal, staticCaps,
                network, bitrateCap, subtitleInfo,
                audioRoute, boostDb, dspPreset, heapMb);
    }

    public static String formatZoomLabel(int zoomPct) {
        if (zoomPct <= 0) return "Fill";
        if (zoomPct == 100) return "Fit 100%";
        return zoomPct + "%";
    }

    public static String formatBitrateCeilingLabel(int ceilingKbps, boolean removeCapActive) {
        if (ceilingKbps > 0) {
            return String.format(Locale.US, "%.1f Mbps", ceilingKbps / 1000.0);
        }
        return removeCapActive ? "Unlimited" : "Stock";
    }

    public static String formatThermalLabel(int thermalStatus) {
        switch (thermalStatus) {
            case 0: return "Cool";
            case 1: return "Light";
            case 2: return "Moderate";
            case 3: return "Severe";
            case 4:
            case 5:
            case 6: return "Hot!";
            default: return "N/A";
        }
    }

    private static String resolveSurfaceDimensions(Activity activity) {
        SurfaceView sv = surfaceRef != null ? surfaceRef.get() : null;
        if (sv == null && activity != null && activity.getWindow() != null) {
            View decor = activity.getWindow().getDecorView();
            if (decor instanceof ViewGroup) {
                sv = findFirstSurfaceView((ViewGroup) decor, 0);
                if (sv != null) {
                    surfaceRef = new WeakReference<>(sv);
                }
            }
        }
        if (sv != null && sv.getWidth() > 0 && sv.getHeight() > 0) {
            return sv.getWidth() + "x" + sv.getHeight();
        }
        return "DRM Surface";
    }

    private static SurfaceView findFirstSurfaceView(ViewGroup group, int depth) {
        if (group == null || depth > 10) return null;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof SurfaceView) {
                return (SurfaceView) child;
            }
            if (child instanceof ViewGroup) {
                SurfaceView found = findFirstSurfaceView((ViewGroup) child, depth + 1);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static String resolveRefreshRateLabel(Activity activity) {
        try {
            Display d = NetflixWaveVController.getDisplayCompat(activity);
            if (d != null) {
                return Math.round(d.getRefreshRate()) + "Hz";
            }
        } catch (Throwable ignored) {
        }
        return "?Hz";
    }

    private static String resolveNetworkTransport(Context ctx) {
        if (ctx == null) return "N/A";
        try {
            ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return "N/A";
            Network net = cm.getActiveNetwork();
            if (net == null) return "Offline";
            NetworkCapabilities nc = cm.getNetworkCapabilities(net);
            if (nc == null) return "Online";
            if (nc.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) return "Wi-Fi";
            if (nc.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) return "Ethernet";
            if (nc.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) return "Cellular";
            if (nc.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) return "VPN";
            return "Online";
        } catch (Throwable ignored) {
            return "N/A";
        }
    }

    private static String getStaticDeviceCaps(Activity activity) {
        String cached = cachedStaticCaps;
        if (cached != null) return cached;
        String drmLevel = probeWidevineLevelReadOnly();
        String codecs = probeHardwareCodecs();
        String hdr = probeDisplayHdr(activity);
        String built = "WV " + drmLevel + " [" + codecs + (hdr.isEmpty() ? "" : " " + hdr) + "]";
        cachedStaticCaps = built;
        return built;
    }

    @SuppressWarnings("deprecation")
    private static String probeWidevineLevelReadOnly() {
        MediaDrm drm = null;
        try {
            if (!MediaDrm.isCryptoSchemeSupported(WIDEVINE_UUID)) {
                return "N/A";
            }
            drm = new MediaDrm(WIDEVINE_UUID);
            String sec = drm.getPropertyString("securityLevel");
            return (sec != null && !sec.trim().isEmpty()) ? sec.trim() : "?";
        } catch (Throwable ignored) {
            return "?";
        } finally {
            if (drm != null) {
                try {
                    if (Build.VERSION.SDK_INT >= 28) {
                        Api28.closeDrm(drm);
                    } else {
                        drm.release();
                    }
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static String probeHardwareCodecs() {
        boolean av1 = false;
        boolean hevc = false;
        boolean dv = false;
        try {
            MediaCodecList list = new MediaCodecList(MediaCodecList.REGULAR_CODECS);
            for (MediaCodecInfo info : list.getCodecInfos()) {
                if (info.isEncoder()) continue;
                boolean hw = isHardwareDecoder(info);
                if (!hw) continue;
                for (String mime : info.getSupportedTypes()) {
                    if ("video/av01".equalsIgnoreCase(mime)) av1 = true;
                    else if ("video/hevc".equalsIgnoreCase(mime)) hevc = true;
                    else if ("video/dolby-vision".equalsIgnoreCase(mime)) dv = true;
                }
            }
        } catch (Throwable ignored) {
        }
        StringBuilder sb = new StringBuilder();
        if (av1) sb.append("AV1");
        if (hevc) {
            if (sb.length() > 0) sb.append('/');
            sb.append("HEVC");
        }
        if (dv) {
            if (sb.length() > 0) sb.append('/');
            sb.append("DV");
        }
        return sb.length() > 0 ? sb.toString() : "AVC";
    }

    private static boolean isHardwareDecoder(MediaCodecInfo info) {
        if (Build.VERSION.SDK_INT >= 29) {
            return Api29.isHardwareAccelerated(info);
        }
        String name = info.getName().toLowerCase(Locale.ROOT);
        return !name.startsWith("omx.google.") && !name.startsWith("c2.android.") && !name.contains(".sw.");
    }

    private static String probeDisplayHdr(Activity activity) {
        try {
            Display d = NetflixWaveVController.getDisplayCompat(activity);
            if (d == null) return "";
            Display.HdrCapabilities hdr = d.getHdrCapabilities();
            if (hdr == null) return "";
            int[] types = hdr.getSupportedHdrTypes();
            if (types == null || types.length == 0) return "";
            for (int t : types) {
                if (t == Display.HdrCapabilities.HDR_TYPE_DOLBY_VISION) return "HDR/DV";
            }
            return "HDR10";
        } catch (Throwable ignored) {
            return "";
        }
    }

    static void resetForTest() {
        playerRef = null;
        surfaceRef = null;
        lastHudRefreshUptimeMs = 0L;
        cachedStaticCaps = null;
    }
}
