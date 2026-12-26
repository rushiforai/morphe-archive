// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.extension.messenger;

import android.app.Dialog;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.view.Window;
import android.view.WindowManager;
import java.util.ArrayList;
import java.util.List;

/** Stand-ins for dialog display and installed-app queries. */
public final class MessengerSystem {
    static final String BLUR = "blurmenus";
    static final String APP_LIST = "applist";

    private static volatile boolean blur;
    private static volatile boolean limitApps;

    private MessengerSystem() {}

    public static void enableBlur() { blur = true; }
    public static void enableAppListLimit() { limitApps = true; }

    public static void show(Dialog dialog) {
        dialog.show();
        Window window = dialog.getWindow();
        if (!blur || window == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.S || !MessengerSettings.on(BLUR)) return;
        window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
        WindowManager.LayoutParams params = window.getAttributes();
        params.setBlurBehindRadius(40);
        window.setAttributes(params);
    }

    public static List<PackageInfo> getInstalledPackages(PackageManager manager, int flags) {
        return visible(manager.getInstalledPackages(flags));
    }

    public static List<PackageInfo> getInstalledPackages(PackageManager manager, PackageManager.PackageInfoFlags flags) {
        return visible(manager.getInstalledPackages(flags));
    }

    private static List<PackageInfo> visible(List<PackageInfo> packages) {
        if (!limitApps || !MessengerSettings.on(APP_LIST)) return packages;
        List<PackageInfo> kept = new ArrayList<>();
        for (PackageInfo info : packages) {
            boolean system = info.applicationInfo != null && (info.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0;
            if (shared(info.packageName, system)) kept.add(info);
        }
        return kept;
    }

    /** System packages and the vendor's own apps stay visible; user-installed apps do not. */
    static boolean shared(String name, boolean system) {
        return system || name.startsWith("com.facebook.") || name.startsWith("com.instagram.") || name.startsWith("com.whatsapp");
    }
}
