package dev.ytmruskippper.skipper;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** A snapshot of the artist cache, and its texts for the settings. */
final class CacheStatistics {
    boolean persistent;
    int artists;
    int notFound;
    int withoutCountry;
    /** Artists that are confirmed with MusicBrainz when they play next. */
    int toConfirm;
    /** When the oldest stored result was confirmed, or 0. */
    long oldest;
    long bytes;
    /** The countries with the most artists, by name, and the number of all countries. */
    final Map<String, Integer> topCountries = new LinkedHashMap<>();
    int countries;

    String artistsText() {
        if (artists == 0) return "None yet";
        return String.format(Locale.ENGLISH, "%,d in total\n%,d with a country\n%,d without a country\n%,d not on MusicBrainz",
                artists, artists - withoutCountry - notFound, withoutCountry, notFound);
    }

    String countriesText() {
        if (topCountries.isEmpty()) return "None yet";
        StringBuilder text = new StringBuilder();
        int shown = 0;
        for (Map.Entry<String, Integer> country : topCountries.entrySet()) {
            if (text.length() > 0) text.append('\n');
            text.append(String.format(Locale.ENGLISH, "%s: %,d", country.getKey(), country.getValue()));
            shown++;
        }
        if (countries > shown) text.append("\nand ").append(countries - shown).append(" more");
        return text.toString();
    }

    String storageText() {
        String text = persistent
                ? String.format(Locale.ENGLISH, "%,d KB on this device", (bytes + 1023) / 1024)
                : "Only until the app closes, since \"Remember artists\" is off";
        if (oldest > 0) text += "\nOldest result: " + PrefillStatus.date(oldest);
        return text + "\nDue for another check: " + PrefillStatus.count(toConfirm, "artist");
    }

    static String lookupsText(long cacheHits, long lookups, long failed, long since) {
        if (since == 0) return "None yet";
        long total = cacheHits + lookups + failed;
        return String.format(Locale.ENGLISH,
                "Since %s\n%,d answered by the cache (%d%%)\n%,d answered by MusicBrainz\n%,d failed, mostly when MusicBrainz is busy",
                PrefillStatus.date(since), cacheHits, total == 0 ? 0 : 100 * cacheHits / total, lookups, failed);
    }
}
