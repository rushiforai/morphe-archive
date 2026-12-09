/*
 * Copyright (C) 2026 Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.extension.instagram.utils;

import android.content.Context;
import android.content.Intent;
import android.os.Process;

import app.morphe.extension.shared.Logger;

public final class InstaUtils {
    private InstaUtils() {}

    /**
     * Restarts the app via killProcess rather than System.exit to avoid breakpad shutdown hangs.
     */
    public static void restartApp(Context context) {
        try {
            Intent intent = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                context.startActivity(intent);
            }
        } catch (RuntimeException e) {
            Logger.printException(() -> "Failed to relaunch the app", e);
        }
        Process.killProcess(Process.myPid());
    }
}
