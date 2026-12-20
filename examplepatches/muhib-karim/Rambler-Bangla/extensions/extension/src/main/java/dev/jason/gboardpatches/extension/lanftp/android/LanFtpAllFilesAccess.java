package dev.jason.gboardpatches.extension.lanftp.android;

import android.content.Context;
import android.os.Build;
import android.os.Environment;

public final class LanFtpAllFilesAccess {
    private LanFtpAllFilesAccess() {}

    public static boolean isGranted(Context context) {
        if (context == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return false;
        }
        try { return Environment.isExternalStorageManager(); } catch (Throwable ignored) { return false; }
    }
}
