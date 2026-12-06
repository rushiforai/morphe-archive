package app.southstar21.extension.youtubemusic.settings;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** A titled card of settings on a patch's page, e.g. "Mini player". */
public final class SettingsGroup {
    /** The small heading over the card, or null for a plain gap. */
    public final String title;
    /** Small print under the card, or null. */
    public final String footer;
    public final List<Setting> settings;
    /** What its card says while it has no settings, or null to leave it out then. */
    public String empty;

    public SettingsGroup(String title, String footer, Setting... settings) {
        this(title, footer, Arrays.asList(settings));
    }

    public SettingsGroup(String title, String footer, List<Setting> settings) {
        this.title = title;
        this.footer = footer;
        this.settings = Collections.unmodifiableList(settings);
    }

    /** Shows the card with {@code text} in it while there are no settings, e.g. no shelves seen yet. */
    public SettingsGroup whenEmpty(String text) {
        this.empty = text;
        return this;
    }
}
