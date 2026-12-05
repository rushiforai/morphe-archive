package app.hagiahaya.extension.jakdojade;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.drawable.Icon;
import android.os.Build;

import java.util.Collections;

import app.hagiahaya.extension.shared.Logger;

/**
 * Adds the built-in mini-game of Jakdojade to the shortcuts of the app icon.
 */
@SuppressWarnings("unused")
public final class GameShortcut {
    /**
     * ID of the shortcut, which Android keeps, so it must not change.
     */
    private static final String ID = "morphe-mini-game";
    private static final String GAME_ACTIVITY = "com.citynav.jakdojade.pl.android.common.ui.GameActivity";

    private GameShortcut() {
    }

    /**
     * Injection point. Called when the launcher activity is created.
     */
    public static void publish(Context context) {
        try {
            Context app = context.getApplicationContext();
            // The shortcut service is asked off the main thread, as the app is starting.
            new Thread(() -> addShortcut(app), "JakdojadeGameShortcut").start();
        } catch (Exception ex) {
            Logger.printException(() -> "publish failure", ex);
        }
    }

    private static synchronized void addShortcut(Context app) {
        // Dynamic shortcuts need Android 7.1, and the extension also runs in apps for older versions.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1) return;

        try {
            ShortcutManager manager = app.getSystemService(ShortcutManager.class);
            if (manager == null) return;

            for (ShortcutInfo shortcut : manager.getDynamicShortcuts()) {
                if (ID.equals(shortcut.getId())) return;
            }

            final boolean polish = "pl".equals(app.getResources().getConfiguration().getLocales().get(0).getLanguage());
            Intent intent = new Intent(Intent.ACTION_VIEW).setClassName(app, GAME_ACTIVITY);
            ShortcutInfo shortcut = new ShortcutInfo.Builder(app, ID)
                    .setShortLabel(polish ? "Minigra" : "Mini-game")
                    .setIcon(Icon.createWithResource(app, app.getApplicationInfo().icon))
                    .setIntent(intent)
                    .build();
            manager.addDynamicShortcuts(Collections.singletonList(shortcut));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            // The launcher has no room for more shortcuts, or the app is rate limited.
            Logger.printWarning(() -> "Could not add the mini-game shortcut", ex);
        } catch (Exception ex) {
            Logger.printException(() -> "addShortcut failure", ex);
        }
    }
}
