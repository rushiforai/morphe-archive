package dev.filmcraft.extension.neofilm;

import java.lang.reflect.Field;

/**
 * Evaluates whether an automatic NeoFilm update reminder can be skipped when
 * "Remind once per version" is enabled, without suppressing Play Core immediate
 * flows, active downloads, or downloaded-update completion prompts.
 */
public final class UpdateReminder {
    private UpdateReminder() {
    }

    private static Field field(Object play, String name) throws ReflectiveOperationException {
        Field field = play.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    public static boolean skip(Object update, String dismissedKey) {
        if (!NeoFilmPrefs.remindOnce() || dismissedKey == null || update == null) {
            return false;
        }
        try {
            Class<?> type = update.getClass();
            if (!dismissedKey.equals(type.getMethod("getDismissKey").invoke(update))) {
                return false;
            }
            Object play = type.getMethod("getPlayUpdateInfo").invoke(update);
            if (play == null) {
                return true;
            }
            int status = field(play, FilmCraftConfig.updateStatusField()).getInt(play);
            // UNKNOWN (0) and INSTALLED (4) are idle. Preserve pending, downloading, installing, and downloaded.
            return (status == 0 || status == 4) &&
                field(play, FilmCraftConfig.updateAvailabilityField()).getInt(play) == 2 &&
                !field(play, FilmCraftConfig.updateStartedField()).getBoolean(play) &&
                field(play, FilmCraftConfig.flexibleIntentField()).get(play) != null;
        } catch (ReflectiveOperationException | RuntimeException unknown) {
            return false;
        }
    }
}
