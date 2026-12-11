/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/4148
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavinhoque33, 2026-11-25.
 * Modified by lavinhoque33, 2026-12-11.
 */

package app.morphe.extension.youtube.patches;

import android.app.Activity;
import android.view.View;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/**
 * Runs commands with the command router of an activity, the same as the commands of server responses.
 */
@SuppressWarnings("unused")
public final class CommandRouterPatch {

    /**
     * Interface to use the obfuscated command router of an activity.
     */
    public interface CommandRouter {
        // Method is added during patching.
        void patch_executeCommand(byte[] command, Map<String, Object> context);
    }

    /**
     * Each activity has its own router, which can only run commands in that activity.
     * The routers hold their activity, so they are not kept strongly by the key.
     */
    private static final Map<Activity, WeakReference<CommandRouter>> routers = new WeakHashMap<>();

    /**
     * Runs a command in the activity that is shown, the same as a command of a server response.
     * Must be called from the main thread.
     *
     * @param context Values the command is run with, such as the interaction logger.
     *                The app can add values to it.
     * @return If an activity is shown, and the command was run.
     */
    public static boolean executeCommand(byte[] command, Map<String, Object> context) {
        return executeCommandInWindow(command, context, null);
    }

    /** Runs the command only in the activity that holds the sender view. */
    public static boolean executeCommand(byte[] command, Map<String, Object> context, View sender) {
        return executeCommandInWindow(command, context, sender.getRootView());
    }

    private static boolean executeCommandInWindow(byte[] command, Map<String, Object> context,
                                                  @Nullable View senderRoot) {
        for (Map.Entry<Activity, WeakReference<CommandRouter>> entry : routers.entrySet()) {
            Activity activity = entry.getKey();
            CommandRouter router = entry.getValue().get();
            // Stopped behind another screen, such as the Morphe settings, or in the background,
            // where nobody would see the result of the command.
            if (router == null || activity == null || activity.isFinishing()) {
                continue;
            }

            View decor = activity.getWindow().getDecorView();
            if (!decor.isShown() || (senderRoot != null && decor != senderRoot)) {
                continue;
            }

            router.patch_executeCommand(command, context);
            return true;
        }

        return false;
    }

    /**
     * @return The command router of the activity, or null if it has none yet. Must be called from the main thread.
     */
    @Nullable
    public static CommandRouter getCommandRouter(Activity activity) {
        WeakReference<CommandRouter> router = routers.get(activity);

        return router == null ? null : router.get();
    }

    /**
     * Injection point.
     * <p>
     * Called when an activity creates its command router.
     */
    public static void setCommandRouter(CommandRouter router, Activity activity) {
        try {
            Utils.runOnMainThreadNowOrLater(() -> routers.put(activity, new WeakReference<>(router)));
        } catch (Exception ex) {
            Logger.printException(() -> "setCommandRouter failure", ex);
        }
    }
}
