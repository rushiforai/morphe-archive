package app.mapsvoice.extension.livecard.nowplaying;

import static app.mapsvoice.words.Words.t;

import android.media.MediaMetadata;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The car's radio on the music card. BYD's Media Center plays it like a song whose title is the station: "FM 89.1 MHz", or
 * "RDS" and the station's name where it sends one. Such a "song" has no length, no artist and no lyrics. It also says that
 * it is the radio ({@link #MODE}), whatever the head unit's language.
 */
final class RadioStation {
    /** BYD's own apps: only there does "RDS" at the start mean a station. */
    private static final String BYD = "com.byd.";
    /** What BYD's Media Center plays: 0 the radio, 1 music. */
    private static final String MODE = "com.byd.mediacenter.metadata.MEDIA_MODE";
    private static final Pattern FREQUENCY =
            Pattern.compile("(FM|AM)\\s*\\d{2,4}(?:[.,]\\d{1,2})?\\s*(MHz|kHz)?", Pattern.CASE_INSENSITIVE);
    private static final Pattern NAMED = Pattern.compile("RDS(?:\\s+(.*))?", Pattern.CASE_INSENSITIVE);

    /** What the card's two lines say. */
    final String name, band;

    private RadioStation(String name, String band) {
        this.name = name;
        this.band = band;
    }

    /** Media Center says that it is music, not the radio. */
    static boolean isMusic(MediaMetadata song) {
        return song != null && song.containsKey(MODE) && song.getLong(MODE) != 0;
    }

    /** The station [title] of the app [pkg] is, or null: a song. */
    static RadioStation of(String pkg, String title, MediaMetadata song) {
        if (title == null) return null;
        boolean says = song != null && song.containsKey(MODE);
        if (says && song.getLong(MODE) != 0) return null;
        String t = title.trim();
        Matcher m = FREQUENCY.matcher(t);
        boolean byd = pkg != null && pkg.startsWith(BYD);
        // Elsewhere only with its unit: "FM 84" is also a band.
        if (m.matches() && (byd || m.group(2) != null)) return new RadioStation(t, t(m.group(1).toUpperCase(java.util.Locale.ROOT) + " radio"));
        if (!byd) return null;
        m = NAMED.matcher(t);
        if (!m.matches()) return says ? new RadioStation(t, t("Radio")) : null;
        String name = m.group(1) == null ? "" : m.group(1).trim();
        return name.isEmpty() ? new RadioStation(t("Radio"), t("FM radio")) : new RadioStation(name, t("FM radio"));
    }
}
