package me.toidicakhia.extension.locket.extra;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutManager;
import android.net.Uri;

import java.lang.ref.WeakReference;
import java.util.Collections;

import kotlin.jvm.functions.Function1;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;

/**
 * Opens the Locket Extra dialog from a row in Locket's profile menu.
 *
 * <p>Locket 2.2.3 renders the profile/settings sheet with Jetpack Compose.
 * {@code LocketExtraMenuPatch} inserts an extra {@code adf.c} row call into
 * the Support section lambda, after "Report a problem", with
 * {@link #menuAction()} as its click handler. The row uses the same
 * icon/text/tint path as the stock rows and opens the native Extra dialog.
 *
 * <p>The {@code com.locket.locket://x/extras} deep link is kept as a fallback
 * entry point. The activity reference set by {@link #install(Activity)} is
 * needed because the menu click arrives outside the extension's own views.
 */
@SuppressWarnings("unused")
public final class LocketExtraEntry {

    private static final String LEGACY_SHORTCUT_ID = "locket_extra_menu";

    private static final Function1<Object, Object> MENU_ACTION = new MenuAction();

    private static final WeakReference<LocketExtraDialog> NO_DIALOG =
            new WeakReference<>(null);

    private static WeakReference<Activity> activityRef = new WeakReference<>(null);
    private static WeakReference<LocketExtraDialog> dialogRef = NO_DIALOG;

    private LocketExtraEntry() {
    }

    /** Called from MainActivity.onResume by the bytecode patch. */
    public static void install(Activity activity) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        activityRef = new WeakReference<>(activity);
        LocketSettings.init(activity);
        removeLegacyShortcut(activity);
        // Firebase is initialized by the time the activity resumes; warm the
        // username-search auth token cache on a background thread.
        try {
            me.toidicakhia.extension.locket.friends.LocketUsernameLookup.warmUp();
        } catch (Throwable ignored) {
            // Username lookup patch absent or already warm.
        }
        handleIntent(activity, activity.getIntent());
    }

    /** Click handler for the injected Locket Extra menu row. */
    public static Function1<Object, Object> menuAction() {
        return MENU_ACTION;
    }

    private static void showCurrentActivity() {
        Activity activity = activityRef.get();
        if (activity != null) {
            show(activity);
        }
    }

    /** Called from MainActivity.onNewIntent and from install() on a cold start. */
    public static void handleIntent(Activity activity, Intent intent) {
        if (activity == null || intent == null) {
            return;
        }

        Uri data = intent.getData();
        boolean requested = data != null
                && "com.locket.locket".equals(data.getScheme())
                && "x".equals(data.getHost())
                && "/extras".equals(data.getPath());
        if (!requested) {
            return;
        }

        // Clear the synthetic URL before MainActivity.onNewIntent calls super,
        // so React Native's Linking module does not also process it.
        intent.setData(null);
        intent.setAction(null);
        show(activity);
    }

    /** Shows the menu unless a dialog for this activity is already open. */
    public static void show(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        activityRef = new WeakReference<>(activity);
        LocketSettings.init(activity);

        LocketExtraDialog current = dialogRef.get();
        if (current != null && current.isShowing()) {
            return;
        }
        LocketLogger.d("LocketExtra", "Opened the Extra menu");

        LocketExtraDialog dialog = new LocketExtraDialog(activity);
        dialog.setOnDismissListener(ignored -> {
            if (dialogRef.get() == dialog) {
                dialogRef = NO_DIALOG;
            }
        });
        dialogRef = new WeakReference<>(dialog);
        try {
            dialog.show();
        } catch (RuntimeException ignored) {
            dialogRef = NO_DIALOG;
        }
    }

    private static volatile boolean legacyShortcutRemovalAttempted;

    /** Removes the shortcut published by older builds of this bundle. */
    private static void removeLegacyShortcut(Context context) {
        // install() runs on every resume; the removal IPC only needs to
        // happen once per process.
        if (legacyShortcutRemovalAttempted) {
            return;
        }
        legacyShortcutRemovalAttempted = true;
        ShortcutManager manager = context.getSystemService(ShortcutManager.class);
        if (manager == null) {
            return;
        }
        try {
            manager.removeDynamicShortcuts(Collections.singletonList(LEGACY_SHORTCUT_ID));
        } catch (RuntimeException ignored) {
            // The shortcut was already gone, or the launcher does not support them.
        }
    }

    private static final class MenuAction implements Function1<Object, Object> {
        @Override
        public Object invoke(Object argument) {
            showCurrentActivity();
            // The row composable ignores the handler's return value, and
            // returning kotlin.Unit.INSTANCE can fail when R8 strips the
            // field, so null is enough.
            return null;
        }
    }
}
