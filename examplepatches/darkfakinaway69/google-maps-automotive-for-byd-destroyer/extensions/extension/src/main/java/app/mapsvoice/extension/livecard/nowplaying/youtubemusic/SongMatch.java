package app.mapsvoice.extension.livecard.nowplaying.youtubemusic;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Is a search result the song that is playing? By its title and artist, whatever is added to them ("Official Video", "Remastered 2009"). */
final class SongMatch {
    /** Words that say nothing about which song it is. */
    private static final Set<String> EXTRA = new HashSet<>(Arrays.asList("official", "video", "music", "lyric", "lyrics", "audio",
            "visualizer", "hd", "hq", "4k", "mv", "remaster", "remastered", "version", "live", "full"));

    private SongMatch() {
    }

    static boolean same(String title, String artist, String foundTitle, String foundArtist) {
        Set<String> theirs = artists(foundArtist);
        Set<String> names = new HashSet<>(words(artist + " " + foundArtist));
        List<String> wanted = words(bare(title)), found = words(bare(foundTitle));
        if (wanted.isEmpty() || found.isEmpty()) return false;
        boolean sameTitle = song(wanted, null).equals(song(found, null)) || song(wanted, names).equals(song(found, names));
        if (!sameTitle) return false;
        if (artist == null || artist.trim().isEmpty()) return true;
        for (String one : artists(artist)) if (theirs.contains(one)) return true;
        // A video's "artist" can be any channel: the title then names the artist.
        String all = String.join("", words(title));
        for (String one : theirs) if (one.length() > 2 && all.contains(one)) return true;
        return false;
    }

    /** A simpler search: the title without what is added to it; the artist too, unless the title names one ("Queen - ..."). */
    static String query(String title, String artist) {
        String t = String.join(" ", song(words(bare(title)), null));
        return artist == null || artist.trim().isEmpty() || title.contains(" - ") ? t : t + " " + artist.toLowerCase(Locale.ROOT);
    }

    /** "3:22" or "1:02:03" in ms; 0: not a length. */
    static long length(String text) {
        String t = text.trim();
        if (!t.matches("\\d{1,2}(:\\d{2}){1,2}")) return 0;
        long seconds = 0;
        for (String part : t.split(":")) seconds = seconds * 60 + Integer.parseInt(part);
        return seconds * 1000;
    }

    /** Without what is in brackets and the guests, unless nothing is left. */
    private static String bare(String title) {
        if (title == null) return "";
        String t = title.replaceAll("\\([^)]*\\)|\\[[^\\]]*\\]", " ").replaceAll("(?i)\\s(feat|ft)\\.?\\s.*", " ");
        return words(t).isEmpty() ? title : t;
    }

    /** The words that make the title: without the extra ones, years and [names], unless nothing is left. */
    private static List<String> song(List<String> words, Set<String> names) {
        List<String> left = new ArrayList<>();
        for (String w : words) if (!EXTRA.contains(w) && !w.matches("(19|20)\\d\\d") && (names == null || !names.contains(w))) left.add(w);
        return left.isEmpty() ? words : left;
    }

    /** Each artist as one word: "The Weeknd & Ariana Grande", "TheWeekndVEVO". */
    private static Set<String> artists(String text) {
        Set<String> all = new HashSet<>();
        if (text == null) return all;
        for (String one : text.split("(?i),|&|;|/|\\sfeat\\.?\\s|\\sft\\.?\\s|\\sx\\s|\\sand\\s")) {
            String name = String.join("", words(one)).replaceAll("(vevo|official|topic)$", "").replaceAll("^the(?=.{3})", "");
            if (!name.isEmpty()) all.add(name);
        }
        return all;
    }

    /** Lower case words without accents or signs. */
    private static List<String> words(String text) {
        List<String> all = new ArrayList<>();
        if (text == null) return all;
        String t = Normalizer.normalize(text, Normalizer.Form.NFKD).replaceAll("\\p{Mn}+", "").toLowerCase(Locale.ROOT)
                .replaceAll("['\u2019\u2018`]", "");
        for (String w : t.split("[^\\p{L}\\p{N}]+")) if (!w.isEmpty()) all.add(w);
        return all;
    }
}
