package app.morphe.extension.twitch.base;

import android.app.Activity;
import android.widget.LinearLayout;

/**
 * A block of settings contributed by a feature patch. The base Simon's Patch Settings
 * extension discovers implementations through reflection, so a section only
 * appears when the matching feature extension was merged into the app.
 */
public interface SimonSettingsSection {

    /** Adds this section's views to the Simon's Patch Settings dialog. */
    void addTo(Activity activity, LinearLayout parent);

    /** Category used to group this section in the dialog. */
    String category();
}
