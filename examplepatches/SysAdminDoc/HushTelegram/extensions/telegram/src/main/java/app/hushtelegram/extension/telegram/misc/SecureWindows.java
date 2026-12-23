/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;

/**
 * Keeps every window of the app out of screenshots, screen recordings, casts and the recent apps
 * picture. Telegram blocks capture for single screens, each in its own way: a reason object for a
 * chat, plain window flags in the photo viewer, the stories and the dialogs, and it takes the flag
 * off again where it's done. So this doesn't follow Telegram's code. Android keeps the settings of
 * all of a process's windows in one list, and reads them right after they went into it, when a
 * window opens and each time its settings change. With the switch on, that list is one that marks
 * whatever goes in as secure: chats, dialogs, menus, calls, HushTelegram's own screens and what
 * Telegram had just unmarked.
 *
 * <p>Read once as Telegram starts, before its first window. A window can't tell later whose mark it
 * carries, so taking the marks off again waits for the next start too.
 */
public final class SecureWindows {
    private static final String FAMILY = FamilyNames.SUPPRESS_SCREENSHOT_NOTIFICATION;
    private static final String GLOBAL = "android.view.WindowManagerGlobal";
    private static final String PARAMS = "mParams";

    private SecureWindows() {
    }

    /** Whether Telegram's windows stay out of screenshots, as of this start. */
    public static boolean on() {
        try {
            return Utils.settingsReady() && Settings.HIDE_FROM_SCREENSHOTS.get();
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "hide from screenshots switch read", failure);
            return false;
        }
    }

    /** Called in Telegram's main process as the application starts, before any window is there. */
    public static void onTelegramStart(Context context) {
        if (on()) start(context, GLOBAL);
    }

    /** Package-visible for a test that stands in an Android without the list. */
    static void start(Context context, String owner) {
        try {
            markEveryWindow(owner);
        } catch (Throwable failure) {
            // The screens below are still marked, so say what isn't: dialogs, menus and the viewers.
            HookStatus.missingMember(FAMILY, "field", owner, PARAMS);
        }
        // Public API only, for the screens themselves on an Android that keeps no such list.
        if (context instanceof Application) {
            ((Application) context).registerActivityLifecycleCallbacks(new Screens());
        }
    }

    @SuppressLint({"PrivateApi", "DiscouragedPrivateApi"})
    @SuppressWarnings("unchecked")
    private static void markEveryWindow(String owner) throws ReflectiveOperationException {
        Class<?> type = Class.forName(owner);
        Object global = type.getMethod("getInstance").invoke(null);
        Field field = type.getDeclaredField(PARAMS);
        field.setAccessible(true);
        ArrayList<WindowManager.LayoutParams> known = (ArrayList<WindowManager.LayoutParams>) field.get(global);
        if (known instanceof SecureParams) return;
        field.set(global, new SecureParams(known));
    }

    /** Android's list of window settings, with everything that goes in marked secure. */
    private static final class SecureParams extends ArrayList<WindowManager.LayoutParams> {
        SecureParams(Collection<WindowManager.LayoutParams> known) {
            super(known);
        }

        @Override public boolean add(WindowManager.LayoutParams params) {
            return super.add(marked(params));
        }

        // A change of settings takes the window's old ones out and puts the new ones in its place.
        @Override public void add(int index, WindowManager.LayoutParams params) {
            super.add(index, marked(params));
        }

        @Override public WindowManager.LayoutParams set(int index, WindowManager.LayoutParams params) {
            return super.set(index, marked(params));
        }

        private static WindowManager.LayoutParams marked(WindowManager.LayoutParams params) {
            if (params != null && (params.flags & WindowManager.LayoutParams.FLAG_SECURE) == 0) {
                params.flags |= WindowManager.LayoutParams.FLAG_SECURE;
                HookStatus.counted(FAMILY, "window kept out of screenshots");
            }
            return params;
        }
    }

    private static final class Screens implements Application.ActivityLifecycleCallbacks {
        private static void mark(Activity activity) {
            try {
                Window window = activity.getWindow();
                if (window != null) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            } catch (Throwable failure) {
                HookStatus.threw(FAMILY, "hide a screen from screenshots", failure);
            }
        }

        @Override public void onActivityCreated(Activity activity, Bundle state) {
            mark(activity);
        }

        @Override public void onActivityStarted(Activity activity) {
            mark(activity);
        }

        @Override public void onActivityResumed(Activity activity) {
            mark(activity);
        }

        @Override public void onActivityPaused(Activity activity) {
        }

        @Override public void onActivityStopped(Activity activity) {
        }

        @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {
        }

        @Override public void onActivityDestroyed(Activity activity) {
        }
    }
}
