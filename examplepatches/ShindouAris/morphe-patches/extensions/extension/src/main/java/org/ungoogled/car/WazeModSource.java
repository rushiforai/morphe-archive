package org.ungoogled.car;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

/** The Waze Mod install used for the overlay and its permission checks. */
public final class WazeModSource {
    static final String ACTION_BIND = "com.wazemod.api.action.BIND";
    public static final String VIETMAP = "vn.vietmap.live";
    private static final String WYN = "com.wynauto.wyn";
    static final String[] PACKAGES = {
            "com.waze", "com.chisadin.wazemod", "com.chisadin.linhtinh", "com.chisadin.rewzmap"
    };
    static final String KEY = "package";

    private WazeModSource() { }

    static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences("ungoogled_waze_source", Context.MODE_PRIVATE);
    }

    /** Empty means automatic selection in the original package order. */
    public static String selected(Context context) {
        String pkg = preferences(context).getString(KEY, "");
        // A saved selection from the WYN test build should follow WYN's regular package.
        return "com.wynauto.wyt".equals(pkg) ? WYN : pkg;
    }

    public static void select(Context context, String pkg) {
        preferences(context).edit().putString(KEY, pkg).apply();
    }

    public static List<String> available(Context context) {
        List<String> packages = new ArrayList<>();
        for (String pkg : PACKAGES) {
            if (offersDataApi(context, pkg)) packages.add(pkg);
        }
        if (VietmapWidget.available(context)) packages.add(VIETMAP);
        if (offersDataApi(context, WYN)) packages.add(WYN);
        return packages;
    }

    public static String host(Context context) {
        String selected = selected(context);
        if (VIETMAP.equals(selected)) return VietmapWidget.available(context) ? VIETMAP : null;
        if (!selected.isEmpty()) return offersDataApi(context, selected) ? selected : null;
        for (String pkg : PACKAGES) {
            if (offersDataApi(context, pkg)) return pkg;
        }
        return null;
    }

    private static boolean offersDataApi(Context context, String pkg) {
        try {
            return !context.getPackageManager().queryIntentServices(bind(pkg), 0).isEmpty();
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    static Intent bind(String pkg) {
        return new Intent(isWyn(pkg) ? pkg + ".sharealerts.BIND" : ACTION_BIND).setPackage(pkg);
    }

    static Intent requestAccess(String pkg) {
        String action = isWyn(pkg) ? pkg + ".sharealerts.REQUEST_ACCESS" : "com.wazemod.api.action.REQUEST_ACCESS";
        Intent request = new Intent(action).setPackage(pkg);
        if (isWaze(pkg)) request.putExtra("com.wazemod.api.extra.BACKGROUND_SESSION", true);
        return request;
    }

    public static boolean isWaze(String pkg) {
        for (String candidate : PACKAGES) if (candidate.equals(pkg)) return true;
        return false;
    }

    public static boolean isWyn(String pkg) {
        return WYN.equals(pkg);
    }
}
