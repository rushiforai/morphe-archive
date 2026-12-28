package xyz.urro.motioncues;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewManager;
import android.view.WindowManager;

/**
 * Files, Settings and permission prompts tell Android to hide every ordinary overlay. An accessibility
 * overlay is exempt, so the cues move to one whenever the service is on, and back when it isn't.
 */
public final class Cues {
    private static final String TAG = "MotionCuesOverlay";
    private static OverlayService service;
    /** The cues while they're on screen, where they're shown now, and how the app would show them. */
    private static View cues;
    private static ViewManager current, ordinary;
    private static WindowManager.LayoutParams layout;
    private static boolean inSettings;

    private Cues() {}

    /** Everything here runs on the main thread, like the app's own overlay code. */
    static void connected(OverlayService now) {
        service = now;
        if (cues == null) return;
        remove();
        add();
    }

    public static void show(ViewManager manager, View view, ViewGroup.LayoutParams params) {
        cues = view;
        ordinary = manager;
        layout = (WindowManager.LayoutParams) params;
        add();
    }

    public static void hide(ViewManager manager, View view) {
        remove();
        cues = null;
        ordinary = null;
        layout = null;
    }

    private static void add() {
        if (service != null) try {
            add(service.getSystemService(WindowManager.class), WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY);
            return;
        } catch (RuntimeException e) {
            Log.w(TAG, "Couldn't use the accessibility overlay", e);
        }
        add(ordinary, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY);
    }

    private static void add(ViewManager manager, int type) {
        WindowManager.LayoutParams params = new WindowManager.LayoutParams();
        params.copyFrom(layout);
        params.type = type;
        params.token = null; // Belongs to whichever window manager was used before.
        manager.addView(cues, params);
        current = manager;
    }

    private static void remove() {
        try {
            if (current instanceof WindowManager) ((WindowManager) current).removeViewImmediate(cues);
        } catch (RuntimeException e) {
            // Android already closed the window along with the service.
            Log.i(TAG, "The overlay was already gone");
        }
        current = null;
    }

    /** Every time the app is opened, except when coming straight back from the settings below. */
    public static void ask(Activity activity) {
        boolean returned = inSettings;
        inSettings = false;
        if (returned || enabled(activity)) return;
        activity.getWindow().getDecorView().post(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            new AlertDialog.Builder(activity)
                .setTitle("Show cues over every app?")
                .setMessage("Some apps, like Files and Settings, hide the cues. To keep them visible there, turn on "
                    + "\"Motion Cues overlay\" in Accessibility settings.\n\nIt's only used to draw the cues. "
                    + "It doesn't read your screen or what you type.")
                .setPositiveButton("Open settings", (dialog, which) -> open(activity))
                .setNegativeButton("Not now", null)
                .show();
        });
    }

    private static void open(Activity activity) {
        try {
            activity.startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            inSettings = true;
        } catch (RuntimeException e) {
            Log.w(TAG, "Couldn't open Accessibility settings", e);
        }
    }

    private static boolean enabled(Context context) {
        String services = Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if (services == null) return false;
        ComponentName own = new ComponentName(context, OverlayService.class);
        for (String name : services.split(":")) if (own.equals(ComponentName.unflattenFromString(name))) return true;
        return false;
    }
}
