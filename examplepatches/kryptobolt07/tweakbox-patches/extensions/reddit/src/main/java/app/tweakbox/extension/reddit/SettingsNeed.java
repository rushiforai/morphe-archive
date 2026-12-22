package app.tweakbox.extension.reddit;

import android.content.Context;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * A setting another one only works with. A switch whose needs are off shows as off, and turning it on asks to turn
 * those on too, so no switch claims to be on while doing nothing.
 */
final class SettingsNeed {
    /** What the dialog calls it: the title of its own row. */
    final String label;
    final BooleanSupplier on;
    final Runnable turnOn;

    SettingsNeed(String label, BooleanSupplier on, Runnable turnOn) {
        this.label = label;
        this.on = on;
        this.turnOn = turnOn;
    }

    /** The switch that {@code key} does nothing without, or null when it stands on its own. */
    static String neededBy(String key) {
        switch (key) {
            case ExtraFeatures.SLIDE_CHATS:
                return ExtraFeatures.SEARCH;
            case ExtraFeatures.RECOVER_THREADS:
            case ExtraFeatures.DISCOVER:
            case ExtraFeatures.COMMUNITIES:
                return ExtraFeatures.ARCHIVE;
            default:
                return null;
        }
    }

    static List<SettingsNeed> of(Context context, String key) {
        String needed = neededBy(key);
        return needed == null ? Collections.emptyList() : Collections.singletonList(feature(context, needed));
    }

    static SettingsNeed feature(Context context, String key) {
        return new SettingsNeed(context.getString(SettingsPage.string(context, key)),
                () -> ExtraFeatures.enabled(context, key), () -> ExtraFeatures.set(context, key, true));
    }

    static boolean met(List<SettingsNeed> needs) {
        for (SettingsNeed need : needs) if (!need.on.getAsBoolean()) return false;
        return true;
    }

    /** The needs that are still off, in the order given. */
    static List<SettingsNeed> missing(List<SettingsNeed> needs) {
        List<SettingsNeed> missing = new ArrayList<>();
        for (SettingsNeed need : needs) if (!need.on.getAsBoolean()) missing.add(need);
        return missing;
    }

    static void turnOnAll(List<SettingsNeed> needs) {
        for (SettingsNeed need : needs) if (!need.on.getAsBoolean()) need.turnOn.run();
    }

    /** The titles, one per line, for the dialog. */
    static String lines(List<SettingsNeed> needs) {
        StringBuilder out = new StringBuilder();
        for (SettingsNeed need : needs) out.append("\n• ").append(need.label);
        return out.toString();
    }
}
