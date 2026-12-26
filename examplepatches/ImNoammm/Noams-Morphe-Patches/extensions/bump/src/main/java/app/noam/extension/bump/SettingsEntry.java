package app.noam.extension.bump;

import android.app.Activity;
import android.content.Intent;

import kotlin.jvm.functions.Function0;

/**
 * The click of the Noam's Patches row in Bump's settings. Not every row's click is built the same way (some
 * construct a fresh click handler with a Context nearby, some just read one in from a captured field), so
 * this uses the activity Bump itself is currently showing instead of needing a Context argument at each
 * place the row is added.
 */
public final class SettingsEntry implements Function0<Object> {
    public SettingsEntry() {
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
