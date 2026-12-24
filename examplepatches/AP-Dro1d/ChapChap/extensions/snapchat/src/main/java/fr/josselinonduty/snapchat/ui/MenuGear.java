package fr.josselinonduty.snapchat.ui;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import java.lang.ref.WeakReference;

import fr.josselinonduty.snapchat.ModOverlay;

/**
 * Hidden fallback entry: long-press Snapchat's chat-header search icon to open the SnapTweaks
 * panel. No visible view is injected (the native entry is the "Patch menu" row added to the
 * Chat three-dot options sheet by ChatMenuInjector).
 */
public final class MenuGear {
    private static final String SEARCH_ID_NAME = "hova_header_search_icon";
    private static final int MAX_ATTEMPTS = 20;
    private static final long RETRY_MS = 700L;

    private MenuGear() {}

    public static void attach(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        try {
            if (activity.getClass().getName().startsWith("fr.josselinonduty.snapchat.")) return;
            final Handler handler = new Handler(Looper.getMainLooper());
            final WeakReference<Activity> ref = new WeakReference<>(activity);
            final int[] attempts = {0};
            Runnable scan = new Runnable() {
                @Override
                public void run() {
                    Activity a = ref.get();
                    if (a == null || a.isFinishing() || a.isDestroyed()) return;
                    boolean done = false;
                    try {
                        done = tryBind(a);
                    } catch (Throwable ignored) {
                    }
                    if (!done && attempts[0]++ < MAX_ATTEMPTS) {
                        handler.postDelayed(this, RETRY_MS);
                    }
                }
            };
            handler.postDelayed(scan, 400L);
        } catch (Throwable ignored) {
        }
    }

    private static boolean tryBind(final Activity activity) {
        View decor = activity.getWindow() == null ? null : activity.getWindow().getDecorView();
        if (decor == null) return false;
        int searchId = activity.getResources().getIdentifier(SEARCH_ID_NAME, "id", activity.getPackageName());
        if (searchId == 0) return true;
        View search = decor.findViewById(searchId);
        if (search == null || search.getVisibility() != View.VISIBLE) return false;
        search.setOnLongClickListener(v -> {
            ModOverlay.openPanel(activity, null);
            return true;
        });
        return true;
    }
}
