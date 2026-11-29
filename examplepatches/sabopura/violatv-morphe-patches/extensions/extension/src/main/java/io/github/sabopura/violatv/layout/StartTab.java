package io.github.sabopura.violatv.layout;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature G8. When the app opens without a place to go to, Twitch's routing hands the main screen the
 * destination "Default" (its home tab) by the destination's number. While the switch is on, that number
 * is the chosen tab's (Following or Browse) instead; any other destination (a link, a notification) stays.
 */
public final class StartTab {
    private static final int FEATURE = Features.INTERFACE_START_TAB;

    private StartTab() {
    }

    /** Hook (ReplaceCalls of the destination's Enum.ordinal() in the routing): the chosen tab's number for "Default". */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static int ordinal(Enum<?> destination) {
        try {
            String tab = on() && "Default".equals(destination.name()) ? tabName(Settings.choice(Features.CHOICE_INTERFACE_START_TAB_TAB)) : null;
            if (tab != null) return Enum.valueOf((Class) destination.getDeclaringClass(), tab).ordinal();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return destination.ordinal();
    }

    /** The name of Twitch's destination for a choice, or null for the home tab. */
    static String tabName(String choice) {
        if ("following".equals(choice)) return "Following";
        if ("browse".equals(choice)) return "Browse";
        return null;
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }
}
