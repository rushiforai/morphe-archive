package app.template.extension.xswipe;

import android.app.Activity;
import android.content.Intent;

import app.morphe.extension.crimera.settings.SettingsActionHandler;

/** Settings action handlers opening the login token screen. */
public final class LoginTokenActions {
    private LoginTokenActions() { }

    public static final class Export implements SettingsActionHandler {
        @Override public void run(Activity activity) { open(activity, "export"); }
    }

    public static final class Import implements SettingsActionHandler {
        @Override public void run(Activity activity) { open(activity, "import"); }
    }

    private static void open(Activity activity, String mode) {
        if (activity == null) return;
        Intent intent = new Intent(activity, LoginTokenActivity.class);
        intent.putExtra("mode", mode);
        activity.startActivity(intent);
    }
}
