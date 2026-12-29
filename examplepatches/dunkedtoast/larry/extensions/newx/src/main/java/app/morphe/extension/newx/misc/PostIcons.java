package app.morphe.extension.newx.misc;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.newx.settings.NewXLogger;

/** Decides which extra icons a post shows. */
public final class PostIcons {
    private static final String HIDE_GROK = "newx.post_actions_media.hide_post_grok";
    private static final String DOWNLOAD_ONLY_OPENED = "newx.post_actions_media.download_only_opened";

    private PostIcons() {
    }

    /** Injection point: each flag that adds a Grok icon to a post. */
    public static boolean showGrok(boolean stock) {
        return stock && !enabled(HIDE_GROK);
    }

    /** Injection point: the action bar of a post in a timeline or of a reply, but not of an opened post. */
    public static Object timelineActions(Object bar) {
        if (bar == null || !enabled(DOWNLOAD_ONLY_OPENED)) return bar;
        try {
            List<?> entries = entries(bar);
            if (entries == null) return bar;
            List<Object> kept = new ArrayList<>(entries.size());
            for (Object entry : entries) {
                if (!InlineDownloadButton.isDownloadAction(entry)) kept.add(entry);
            }
            return kept.size() == entries.size() ? bar : copy(bar, kept);
        } catch (RuntimeException exception) {
            NewXLogger.printException(() -> "Failed to remove the download icon from a post", exception);
            return bar;
        }
    }

    private static boolean enabled(String setting) {
        try {
            return SettingsRegistry.getBooleanOrDefault(setting, true);
        } catch (RuntimeException exception) {
            NewXLogger.printException(() -> "Failed to read " + setting, exception);
            return true;
        }
    }

    /** Replaced by the patch. */
    public static List<?> entries(Object bar) {
        return null;
    }

    /** Replaced by the patch. */
    public static Object copy(Object bar, List<?> entries) {
        return bar;
    }
}
