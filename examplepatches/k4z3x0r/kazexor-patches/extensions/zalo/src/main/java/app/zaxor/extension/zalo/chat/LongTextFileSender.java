/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Expands Zalo's composer character limit and optionally converts overly long text
 * messages into UTF-8 {@code .txt} attachments so long notes are never truncated.
 */
public final class LongTextFileSender {
    private static final String TAG = "LongTextFileSender";
    private static final int EXPANDED_MAX_CHARS = 100_000;
    public static final int DEFAULT_THRESHOLD_CHARS = 4_000;

    private LongTextFileSender() { }

    public static boolean isEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.SEND_LONG_TEXT_AS_FILE, true);
    }

    public static int getThresholdChars(Context context) {
        if (context == null) return DEFAULT_THRESHOLD_CHARS;
        int val = ZaxorPrefs.integer(context, ZaxorPrefs.LONG_TEXT_THRESHOLD, DEFAULT_THRESHOLD_CHARS);
        return Math.max(1_000, Math.min(20_000, val));
    }

    public static int maxComposerChars(int originalLimit) {
        Context context = ZaloEnv.appContext(Patch.SEND_LONG_TEXT_AS_FILE);
        if (isEnabled(context)) {
            return Math.max(originalLimit, EXPANDED_MAX_CHARS);
        }
        return originalLimit;
    }

    /**
     * Checks if [text] exceeds the configured threshold and writes it to a UTF-8 {@code .txt} file
     * inside cache, launching Zalo's own share-file flow when triggered.
     * Returns {@code true} if handled (caller should abort plain-text send), {@code false} otherwise.
     */
    public static boolean trySendAsFile(Context context, String text) {
        if (context == null || text == null || !isEnabled(context)) return false;
        int threshold = getThresholdChars(context);
        if (text.length() <= threshold) return false;

        try {
            File dir = new File(context.getCacheDir(), "zaxor_long_text");
            if (!dir.exists() && !dir.mkdirs()) return false;
            cleanupOldFiles(dir);

            String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
            File out = new File(dir, "message_" + stamp + ".txt");
            try (FileOutputStream fos = new FileOutputStream(out)) {
                fos.write(text.getBytes(StandardCharsets.UTF_8));
            }

            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.setPackage(context.getPackageName());
            share.putExtra(Intent.EXTRA_STREAM, Uri.fromFile(out));
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            if (!(context instanceof android.app.Activity)) {
                share.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(share);
            return true;
        } catch (Throwable err) {
            ZaxorLog.w(Patch.SEND_LONG_TEXT_AS_FILE, TAG, "Failed to export long text as .txt; sending normally", err);
            Toast.makeText(context, "Long-text export failed, sending as text", Toast.LENGTH_SHORT).show();
            return false;
        }
    }

    private static void cleanupOldFiles(File dir) {
        File[] files = dir.listFiles();
        if (files == null || files.length < 16) return;
        long cutoff = System.currentTimeMillis() - 24L * 60L * 60L * 1000L;
        for (File f : files) {
            if (f.lastModified() < cutoff) {
                //noinspection ResultOfMethodCallIgnored
                f.delete();
            }
        }
    }
}
