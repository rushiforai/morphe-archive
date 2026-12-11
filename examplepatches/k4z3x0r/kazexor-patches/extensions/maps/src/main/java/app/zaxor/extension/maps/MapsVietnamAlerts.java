/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * VietMap Live, WYN Auto, Waze Mod & xADAS driving-alert companion detector & permission setup.
 * Uses strictly scoped manifest <queries> entries for the 5 known provider packages
 * (zero QUERY_ALL_PACKAGES, zero unverified Binder IPC; launches explicit zero-extra setup intents).
 */
public final class MapsVietnamAlerts {
    public static final String PKG_VIETMAP = "vn.vietmap.live";
    public static final String PKG_WYN = "com.wynauto.wyn";
    public static final String PKG_WAZE_MOD = "com.chisadin.wazemod";
    public static final String PKG_WAZE_MOD_ALT = "com.chisadin.linhtinh";
    public static final String PKG_XADAS = "com.kaibatech.drivedeck.xadas";

    public static final String ACTION_WAZE_MOD_BIND = "com.wazemod.api.action.BIND";
    public static final String ACTION_WAZE_MOD_ACCESS = "com.wazemod.api.action.REQUEST_ACCESS";
    public static final String ACTION_XADAS_BIND = "com.kaibatech.drivedeck.xadas.action.BIND_LINK";

    private static final Map<String, String> DISPLAY_NAMES;
    static {
        Map<String, String> m = new LinkedHashMap<>();
        m.put(PKG_VIETMAP, "VIETMAP LIVE");
        m.put(PKG_WYN, "WYN Auto");
        m.put(PKG_WAZE_MOD, "Waze Mod");
        m.put(PKG_WAZE_MOD_ALT, "Waze Mod (Alt)");
        m.put(PKG_XADAS, "xADAS DriveDeck");
        DISPLAY_NAMES = Collections.unmodifiableMap(m);
    }

    private MapsVietnamAlerts() {}

    public static List<String> supportedPackages() {
        return new ArrayList<>(DISPLAY_NAMES.keySet());
    }

    public static boolean isSupportedPackage(String pkg) {
        return pkg != null && DISPLAY_NAMES.containsKey(pkg);
    }

    public static String displayName(String pkg) {
        if (pkg == null || pkg.isEmpty()) return "Auto";
        String name = DISPLAY_NAMES.get(pkg);
        return name != null ? name : pkg;
    }

    /** Returns the provider-specific service bind action for an allowlisted package, or null. */
    public static String bindActionFor(String pkg) {
        if (!isSupportedPackage(pkg)) return null;
        if (PKG_VIETMAP.equals(pkg) || PKG_WYN.equals(pkg)) return pkg + ".sharealerts.BIND";
        if (PKG_XADAS.equals(pkg)) return ACTION_XADAS_BIND;
        return ACTION_WAZE_MOD_BIND;
    }

    /** Returns the provider-specific alert-sharing access request action, or null if unsupported. */
    public static String requestAccessActionFor(String pkg) {
        if (!isSupportedPackage(pkg)) return null;
        if (PKG_VIETMAP.equals(pkg) || PKG_WYN.equals(pkg)) return pkg + ".sharealerts.REQUEST_ACCESS";
        if (PKG_XADAS.equals(pkg)) return null;
        return ACTION_WAZE_MOD_ACCESS;
    }

    public static Intent bindIntent(String pkg) {
        String action = bindActionFor(pkg);
        return action != null ? new Intent(action).setPackage(pkg) : null;
    }

    public static Intent requestAccessIntent(String pkg) {
        String action = requestAccessActionFor(pkg);
        return action != null ? new Intent(action).setPackage(pkg) : null;
    }

    public static boolean isProviderInstalled(Context ctx, String pkg) {
        if (ctx == null || !isSupportedPackage(pkg)) return false;
        try {
            PackageManager pm = ctx.getPackageManager();
            Intent bind = bindIntent(pkg);
            if (bind != null && !pm.queryIntentServices(bind, 0).isEmpty()) return true;
            pm.getPackageInfo(pkg, 0);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean offersAlertBridge(Context ctx, String pkg) {
        if (ctx == null || !isSupportedPackage(pkg)) return false;
        try {
            Intent bind = bindIntent(pkg);
            return bind != null && !ctx.getPackageManager().queryIntentServices(bind, 0).isEmpty();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static List<String> discoverInstalled(Context ctx) {
        List<String> out = new ArrayList<>();
        if (ctx == null) return out;
        for (String pkg : DISPLAY_NAMES.keySet()) {
            if (isProviderInstalled(ctx, pkg)) out.add(pkg);
        }
        return out;
    }

    public static String statusSummary(Context ctx) {
        if (ctx == null) return "";
        if (!ZaxorMapsPrefs.vietMapAlertsPatched() || ZaxorMapsPrefs.isMasterPaused()) {
            return MapsI18n.t(ctx, "Đang tạm dừng", "Paused");
        }
        String selected = ZaxorMapsPrefs.VIETMAP_PROVIDER;
        List<String> installed = discoverInstalled(ctx);
        if (installed.isEmpty()) {
            return MapsI18n.t(ctx,
                    "Chưa phát hiện VIETMAP LIVE / WYN / Waze Mod / xADAS trên máy",
                    "No VIETMAP LIVE / WYN / Waze Mod / xADAS app detected");
        }
        StringBuilder sb = new StringBuilder();
        if (selected != null && !selected.isEmpty() && isSupportedPackage(selected)) {
            sb.append(MapsI18n.t(ctx, "Đang chọn: ", "Selected: ")).append(displayName(selected)).append(" \u00B7 ");
        }
        sb.append(MapsI18n.t(ctx, "Phát hiện: ", "Detected: "));
        for (int i = 0; i < installed.size(); i++) {
            if (i > 0) sb.append(", ");
            String p = installed.get(i);
            sb.append(displayName(p));
            if (PKG_VIETMAP.equals(p)) {
                if (MapsVietmapWidget.isWidgetBound(ctx)) {
                    sb.append(" [Widget Live]");
                } else if (MapsVietmapWidget.isWidgetAvailable(ctx)) {
                    sb.append(" [Widget Ready]");
                }
            } else if (offersAlertBridge(ctx, p)) {
                sb.append(" [API]");
            }
        }
        return sb.toString();
    }

    /** Launches the provider's alert-sharing permission screen (or app launcher fallback). */
    public static boolean openAccessScreen(Activity activity, String pkg) {
        if (activity == null || !isSupportedPackage(pkg)) return false;
        if (!ZaxorMapsPrefs.vietMapAlertsPatched() || ZaxorMapsPrefs.isMasterPaused()) {
            Toast.makeText(activity,
                    MapsI18n.t(activity, "Đang tạm dừng (Master Pause)", "Paused (Master Pause)"),
                    Toast.LENGTH_SHORT).show();
            return false;
        }
        ZaxorMapsPrefs.recordHit("vietmap_alerts.access_request");
        Intent access = requestAccessIntent(pkg);
        if (access != null) {
            try {
                activity.startActivity(access);
                return true;
            } catch (Throwable ignored) {}
        }
        try {
            Intent launch = activity.getPackageManager().getLaunchIntentForPackage(pkg);
            if (launch != null) {
                activity.startActivity(launch);
                return true;
            }
        } catch (Throwable ignored) {}
        Toast.makeText(activity,
                MapsI18n.t(activity, "Không mở được màn hình cấp quyền của " + displayName(pkg),
                        "Cannot open permission screen for " + displayName(pkg)),
                Toast.LENGTH_SHORT).show();
        return false;
    }
}
