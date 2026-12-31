package app.markgyoni.extension.beeper.settings;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.Toast;

import app.markgyoni.extension.beeper.SavedMessages;

/**
 * A row of the Morphe settings page that opens an activity of another app, or clears the saved messages.
 * The patch adds the obfuscated Kotlin Function0 interface to this class.
 */
@SuppressWarnings("unused")
public final class SettingsLink {
    final String section;
    final String title;
    final String summary;
    /** Null for the row that clears the saved messages. */
    private final String packageName;
    private final String activityName;
    private final String notFoundMessage;

    SettingsLink(String section, String title, String summary, String packageName, String activityName,
                 String notFoundMessage) {
        this.section = section;
        this.title = title;
        this.summary = summary;
        this.packageName = packageName;
        this.activityName = activityName;
        this.notFoundMessage = notFoundMessage;
    }

    /** The onClick action. */
    public Object invoke() {
        if (packageName == null) {
            SavedMessages.confirmClear();
            return null;
        }
        Context context = Settings.getContext();
        if (context == null) {
            return null;
        }
        try {
            context.startActivity(new Intent().setClassName(packageName, activityName)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Exception exception) {
            Log.w("MorpheSettings", "Could not open " + packageName, exception);
            Toast.makeText(context, notFoundMessage, Toast.LENGTH_LONG).show();
        }
        return null;
    }
}
