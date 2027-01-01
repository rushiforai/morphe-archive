package app.voidhack.extension.applemusic.discord;

import app.voidhack.extension.applemusic.shared.MusicReflection;
import app.voidhack.extension.applemusic.shared.MusicLibrary;

import java.util.Locale;

public final class DiscordStorefront {
    private DiscordStorefront() {}

    public static String country() {
        Object country = null;
        try {
            Object library = MusicLibrary.sharedLibrary();
            if (library != null) {
                Object bag = library.getClass().getField("z").get(library);
                country = MusicReflection.call(bag, "call", "countryCode");
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // The store bag may not be populated before sign-in.
        }
        return country(country, Locale.getDefault().getCountry());
    }

    static String country(Object store, String device) {
        String region = store instanceof String && ((String) store).matches("[a-zA-Z]{2}") ? (String) store : device;
        return region != null && region.matches("[a-zA-Z]{2}") ? region.toLowerCase(Locale.ROOT) : "us";
    }
}
