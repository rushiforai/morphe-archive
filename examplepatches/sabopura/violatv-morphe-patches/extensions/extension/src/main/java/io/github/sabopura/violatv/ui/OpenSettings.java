package io.github.sabopura.violatv.ui;

import android.content.Context;
import android.content.Intent;

import io.github.sabopura.violatv.core.App;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;

/**
 * The click of ViolaTV's row in Twitch's settings. The patches make this class implement the click
 * interface Twitch's row function takes (Kotlin's Function0, renamed by R8), whose one method is
 * invoke(); Java cannot name that interface, so the method is declared here and the interface added.
 */
public final class OpenSettings {
    /** Called by Twitch when the row is tapped. Opens ViolaTV's settings in Twitch's task. */
    public Object invoke() {
        try {
            Context context = App.context();
            context.startActivity(new Intent(context, SettingsActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Throwable error) {
            Guard.failed(Features.CORE_SETTINGS_ROW, error);
        }
        return null;
    }
}
