/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.aurora;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;
import android.widget.Toast;

import java.util.Collections;

/**
 * 100% clean-room Aurora X0R Settings Hub recovery helper.
 *
 * <p>Ensures users can always reopen the X0R Settings Hub via a dynamic launcher
 * long-press shortcut even if they disable the in-app floating pill.
 */
public final class AuroraHubRecovery {

    public static final String EXTRA_OPEN_X0R_HUB = "zaxor_open_hub";

    private AuroraHubRecovery() {}

    /**
     * Registers a dynamic launcher long-press shortcut pointing to the app's own launcher
     * activity with {@link #EXTRA_OPEN_X0R_HUB} set to {@code true}.
     */
    public static void registerLauncherShortcut(
            Context ctx,
            String shortcutId,
            String shortLabel,
            String longLabel
    ) {
        if (ctx == null || Build.VERSION.SDK_INT < 25) return;
        try {
            ShortcutManager sm = (ShortcutManager) ctx.getSystemService(Context.SHORTCUT_SERVICE);
            if (sm == null) return;
            Intent launch = ctx.getPackageManager().getLaunchIntentForPackage(ctx.getPackageName());
            if (launch == null) return;
            launch.setAction(Intent.ACTION_VIEW);
            launch.putExtra(EXTRA_OPEN_X0R_HUB, true);
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

            ShortcutInfo info = new ShortcutInfo.Builder(ctx, shortcutId)
                    .setShortLabel(shortLabel)
                    .setLongLabel(longLabel)
                    .setIcon(Icon.createWithResource(ctx, android.R.drawable.ic_menu_preferences))
                    .setIntent(launch)
                    .build();
            sm.addDynamicShortcuts(Collections.singletonList(info));
        } catch (Throwable ignored) {}
    }

    /**
     * Checks whether {@code intent} requests opening the X0R Hub via launcher shortcut or deep link,
     * and clears the one-shot marker so rotation/resume does not re-trigger it.
     */
    public static boolean consumeOpenHubTrigger(Intent intent, String deepLinkScheme, String deepLinkHost) {
        if (intent == null) return false;
        boolean open = false;
        try {
            if (intent.getBooleanExtra(EXTRA_OPEN_X0R_HUB, false)) {
                intent.removeExtra(EXTRA_OPEN_X0R_HUB);
                open = true;
            }
            Uri data = intent.getData();
            if (!open && data != null
                    && deepLinkScheme != null
                    && deepLinkHost != null
                    && deepLinkScheme.equalsIgnoreCase(data.getScheme())
                    && deepLinkHost.equalsIgnoreCase(data.getHost())) {
                intent.setData(null);
                open = true;
            }
        } catch (Throwable ignored) {}
        return open;
    }

    /**
     * Shows a clear recovery instruction when a user hides the floating X0R pill.
     */
    public static void notifyPillHiddenRecoveryHint(Context ctx, boolean vi) {
        if (ctx == null) return;
        try {
            String msg = vi
                    ? "Đã ẩn nút nổi X0R — Nhấn giữ icon app ngoài màn hình chính → chọn 'Cài đặt X0R' để mở lại bất kỳ lúc nào!"
                    : "Floating X0R pill hidden — Long-press the app icon on your home screen → 'X0R Settings' to reopen anytime!";
            Toast.makeText(ctx, msg, Toast.LENGTH_LONG).show();
        } catch (Throwable ignored) {}
    }
}
