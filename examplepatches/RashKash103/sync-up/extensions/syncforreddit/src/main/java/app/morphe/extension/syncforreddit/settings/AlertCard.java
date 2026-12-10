package app.morphe.extension.syncforreddit.settings;

import android.content.Context;
import android.util.AttributeSet;

import androidx.annotation.Nullable;
import androidx.preference.Preference;
import androidx.preference.h;

/**
 * One alert at the top of the settings, drawn as Sync draws its own callouts.
 *
 * <p>Sync's *"Sync has had quite a big update!"* card is a preference of its own,
 * {@code RootLegacyTooltipPreference}, whose layout holds a {@code TooltipView}, and that view
 * inflates {@code view_tooltip}: a rounded Material card with an icon, the words, and a close
 * button, coloured from the theme. This does the same with the same layout, so an alert is
 * Sync's own card with our words in it rather than something drawn to look like one.
 * {@code TooltipView} itself cannot be used: it insists on reading a setting of Sync's by name
 * and hides itself for good once that setting says it was closed.
 *
 * <p>Built by the preference library from the settings XML, by class name, so it has to stay
 * public with this public two-argument constructor. {@code settingsAlertsPatch} checks both.
 *
 * @noinspection unused
 */
public class AlertCard extends Preference {
    @Nullable
    String id;

    SettingsAlert.Level level = SettingsAlert.Level.INFO;

    CharSequence title = "";

    CharSequence summary = "";

    @Nullable
    SettingsAlert.Tap whatToDo;

    @Nullable
    Runnable afterwards;

    public AlertCard(Context context, AttributeSet attributes) {
        super(context, attributes);
        // As Sync's own card: the row itself is never tapped, the card inside it is.
        C0(false);
    }

    /** Gives the card what it says, and draws it again where it is already on the screen. */
    void say(@Nullable String id, SettingsAlert.Level level, CharSequence title,
             CharSequence summary, @Nullable SettingsAlert.Tap whatToDo,
             @Nullable Runnable afterwards) {
        this.id = id;
        this.level = level;
        this.title = title;
        this.summary = summary;
        this.whatToDo = whatToDo;
        this.afterwards = afterwards;
        M();
    }

    @Override
    public void S(h holder) {
        super.S(holder);
        SettingsAlerts.dress(this, holder);
    }
}
