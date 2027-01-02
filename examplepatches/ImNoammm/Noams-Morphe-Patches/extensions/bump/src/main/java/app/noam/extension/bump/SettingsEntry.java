package app.noam.extension.bump;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.drawable.Icon;
import android.util.Log;

import kotlin.jvm.functions.Function0;

/**
 * Opens Noam's Patches: the click of its row in Bump's settings, and the shortcut on Bump's icon, which is there
 * whatever settings screen Bump shows. It uses the activity Bump is showing, because the places that open it have
 * no Context of their own.
 */
public final class SettingsEntry implements Function0<Object> {
    private static final String SHORTCUT = "noam_patches";
    private static boolean asked;

    public SettingsEntry() {
    }

    /** Holding Bump's icon on the home screen offers Noam's Patches. */
    static void addShortcut(Context context) {
        new Thread(() -> {
            try {
                // It goes through Bump's own screen, a new one also when Bump is open: a root install has no other one
                // Android knows.
                Intent open = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName())
                        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
                context.getSystemService(ShortcutManager.class).pushDynamicShortcut(new ShortcutInfo.Builder(context, SHORTCUT)
                        .setShortLabel("Noam's Patches")
                        .setIcon(Icon.createWithResource(context, context.getApplicationInfo().icon))
                        .setIntent(open.putExtra(SHORTCUT, true))
                        .build());
            } catch (Throwable error) {
                Log.e("NoamPatches", "No shortcut to Noam's Patches", error);
            }
        }, "NoamShortcut").start();
    }

    /** One of Bump's screens is made: whether the shortcut asked for it, and not an earlier time that's restored. */
    static void screenMade(Activity activity, boolean restored) {
        if (!restored && activity.getIntent().getBooleanExtra(SHORTCUT, false)) asked = true;
    }

    /** It's in front. Ours waits until that screen has opened: over a half-open one it stays shaded. */
    static void screenShown(Activity activity) {
        if (!asked) return;
        asked = false;
        activity.getWindow().getDecorView().postDelayed(() -> new SettingsEntry().invoke(), 700);
    }

    @Override
    public Object invoke() {
        Activity activity = Utils.resumedActivity();
        if (activity == null) return null;
        Intent intent = new Intent(activity, NoamSettingsActivity.class);
        // A root install keeps the Play copy's manifest, so Android has no record of the activity.
        if (activity.getPackageManager().resolveActivity(intent, 0) == null) {
            SettingsDialog.show(activity);
            return null;
        }
        activity.startActivity(intent);
        activity.overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        // Bump's copy of kotlin.Unit is renamed; the caller ignores the result.
        return null;
    }
}
