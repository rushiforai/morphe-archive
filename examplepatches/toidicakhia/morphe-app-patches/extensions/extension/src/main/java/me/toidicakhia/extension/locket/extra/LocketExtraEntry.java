package me.toidicakhia.extension.locket.extra;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutManager;
import android.net.Uri;

import java.lang.ref.WeakReference;
import java.util.Collections;

import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;

/**
 * Opens the Locket Extra dialog from Locket's settings (profile menu).
 *
 * <p>The patch inserts a second row after the original "Try new features early"
 * row and points its handler at {@code com.locket.locket://x/extras}. That
 * scheme is already handled by Locket's exported AppEntry alias, which targets
 * MainActivity. MainActivity is singleTask, so the intent arrives through
 * onNewIntent while Locket is running; onResume is kept as a fallback for the
 * cold-start path.
 */
@SuppressWarnings("unused")
public final class LocketExtraEntry {

    private static final String LEGACY_SHORTCUT_ID = "locket_extra_menu";

    private static WeakReference<LocketExtraDialog> dialogRef = new WeakReference<>(null);

    private LocketExtraEntry() {
    }

    /** Called from MainActivity.onResume by the bytecode patch. */
    public static void install(Activity activity) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        LocketSettings.init(activity);
        removeLegacyShortcut(activity);
        handleIntent(activity, activity.getIntent());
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
        LocketSettings.init(activity);

        LocketExtraDialog current = dialogRef.get();
        if (current != null && current.isShowing()) {
            return;
        }
        LocketLogger.d("LocketExtra", "Opened the Extra menu");

        LocketExtraDialog dialog = new LocketExtraDialog(activity);
        dialog.setOnDismissListener(ignored -> {
            if (dialogRef.get() == dialog) {
                dialogRef.clear();
            }
        });
        dialogRef = new WeakReference<>(dialog);
        try {
            dialog.show();
        } catch (RuntimeException ignored) {
            dialogRef.clear();
        }
    }

    /** Removes the shortcut published by older builds of this bundle. */
    private static void removeLegacyShortcut(Context context) {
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
}
