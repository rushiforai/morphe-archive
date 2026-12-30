package app.southstar21.extension.instagram.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;

import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.RestartSplash;

/** Restarting Instagram, for the menu and the studios. */
public final class Restart {
    private Restart() {
    }

    /** The restart splash in this app: it follows the system's light or dark mode. */
    public static final RestartSplash.Host SPLASH = new RestartSplash.Host() {
        @Override
        public boolean dark(Activity activity) {
            return Fluid.Palette.of(activity).dark;
        }

        @Override
        public android.graphics.drawable.Drawable logo(boolean dark) {
            return new Logo(dark);
        }

        @Override
        public void restartApp(Activity activity) {
            Restart.restartApp(activity);
        }
    };

    /**
     * Relaunches Instagram: starts its launcher activity in a fresh task while Instagram is still
     * in front, then ends the process, and Android brings that task back up in a new one. An
     * alarm firing the launch after the process is gone counts as a background start, which
     * newer Android versions block.
     */
    public static void restartApp(Context context) {
        Intent launch = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (launch == null) return;
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(launch);
        Runtime.getRuntime().exit(0);
    }
}
