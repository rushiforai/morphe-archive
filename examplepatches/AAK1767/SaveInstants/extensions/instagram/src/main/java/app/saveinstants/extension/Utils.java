/*
 * Copyright 2026 Save Instants contributors
 *
 * Replaces the small part of HushGram's shared Utils that the Saved Instants code uses.
 */
package app.saveinstants.extension;

import android.app.Application;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;

/** Application context holder and the few thread and toast helpers the extension needs. */
public final class Utils {
    private static volatile Context context;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService BACKGROUND = Executors.newFixedThreadPool(3, runnable -> {
        Thread thread = new Thread(runnable, "SaveInstants-worker");
        thread.setDaemon(true);
        return thread;
    });

    private Utils() {
    }

    /** Called by the patch at the start of the application's onCreate. */
    public static void setContext(Context application) {
        if (application == null) return;
        context = application;
        if (application instanceof Application) {
            try {
                Viewer.watch((Application) application);
            } catch (Throwable failure) {
                Logger.printException(() -> "Save Instants: could not follow the screen", failure);
            }
        }
    }

    public static Context getContext() {
        return context;
    }

    /** Whether the application context has arrived, so preferences can be read. */
    public static boolean settingsReady() {
        return context != null;
    }

    /** Runs [work] off the main thread. False when it could not be queued. */
    public static boolean runOnBackgroundThread(Runnable work) {
        try {
            BACKGROUND.execute(work);
            return true;
        } catch (RejectedExecutionException failure) {
            return false;
        }
    }

    public static void runOnMainThread(Runnable work) {
        if (Looper.myLooper() == Looper.getMainLooper()) work.run();
        else MAIN.post(work);
    }

    public static void showToastShort(String message) {
        Context app = context;
        if (app == null) return;
        runOnMainThread(() -> Toast.makeText(app, message, Toast.LENGTH_SHORT).show());
    }

    public static void setClipboard(Context from, String label, String text) {
        ClipboardManager clipboard = (ClipboardManager) from.getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) clipboard.setPrimaryClip(ClipData.newPlainText(label, text));
    }
}