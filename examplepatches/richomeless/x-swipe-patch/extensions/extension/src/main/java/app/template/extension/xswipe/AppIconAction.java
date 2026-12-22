package app.template.extension.xswipe;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;

import app.morphe.extension.crimera.settings.SettingsActionHandler;

/** Settings action opening X's own app-icon picker by its settings route. */
public final class AppIconAction implements SettingsActionHandler {
    @Override public void run(Activity activity) {
        if (activity == null) return;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://x.com/settings/app_icon"));
            intent.setPackage(activity.getPackageName());
            activity.startActivity(intent);
        } catch (Throwable ignored) { }
    }
}
