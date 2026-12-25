package app.hushmessenger.extension;

import org.robolectric.RuntimeEnvironment;

/**
 * Settings open on the main page's rows of categories. A test that reads rows inside the categories turns on the long
 * list first, the way a person taps "Show all settings as a list", so every category's rows sit on the main page.
 */
final class OpenSections {
    private OpenSections() { }

    /** Every category's rows on the main page, set before the screen is built. */
    static void all() { list(true); }

    /** The long list when any category is named, or the main page's rows of categories when none is. */
    static void only(String... ids) { list(ids.length > 0); }

    static void list(boolean on) {
        RuntimeEnvironment.getApplication().getSharedPreferences(SettingsActivity.SECTIONS_STORE, 0).edit()
            .putBoolean(SettingsActivity.LIST_VIEW, on).commit();
    }
}
