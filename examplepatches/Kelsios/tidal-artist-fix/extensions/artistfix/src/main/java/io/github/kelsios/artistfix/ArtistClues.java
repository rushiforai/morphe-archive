package io.github.kelsios.artistfix;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Weaker evidence for when barcodes and titles do not settle who made a release. */
final class ArtistClues {

    /** Wording around label names, including misspellings seen in real copyright lines. */
    private static final String WORDING = "[,/;|&]|\\b(?:under|exclusive(?:ly)?|licen[sc]ed?|distribution|dstribution"
            + "|disribution|distributed|marketed|division|company|to|by|from|for|of|a|an)\\b";
    /** Distributors and groups that say nothing about who the artist is. */
    private static final Set<String> COMMON = new HashSet<>(Arrays.asList(
            "distrokid", "cdbaby", "tunecore", "unitedmasters", "routenote", "believe", "amuse", "ditto",
            "independent", "selfreleased", "selfrelease", "unsigned", "none", "records", "recordings", "music", "label",
            "allrightsreserved", "recordsdk"));

    private ArtistClues() {
    }

    /** Label names in a copyright line, without years, wording and the artist's own name. */
    static Set<String> labels(String copyright, String normalizedArtist) {
        Set<String> out = new HashSet<>();
        for (String part : copyright.toLowerCase(Locale.ROOT).replaceAll("\\([cp]\\)|[©℗]", " ").split(WORDING)) {
            String label = part.replaceAll("\\b(?:19|20)[0-9]{2}\\b", " ").replaceAll("[^\\p{L}\\p{N}]", "");
            if (label.length() > 2
                    && !COMMON.contains(label)
                    && !label.matches("(?:universal|warner|sony)music.*")
                    && !ArtistAlbumMatcher.normalizeTitle(label).equals(normalizedArtist)) {
                out.add(label);
            }
        }
        return out;
    }

    /** IDs of the other artists on a TIDAL release. */
    static Set<String> partners(Map<String, Object> release, String artistId) {
        Set<String> out = new HashSet<>();
        List<Object> artists = Json.arr(ArtistPage.data(release), "artists");
        if (artists != null) {
            for (Object o : artists) {
                out.add(Json.str(ArtistAlbumMatcher.asMap(o), "id", ""));
            }
        }
        out.remove(artistId);
        out.remove("");
        return out;
    }

    /** Apple's many genre names in a few groups, or "" when the name says nothing. */
    static String genre(String appleGenre) {
        String g = appleGenre.toLowerCase(Locale.ROOT);
        if (g.isEmpty() || g.matches("worldwide|music|international|unknown")) {
            return "";
        }
        String[][] groups = {
                {"african", "afro", "amapiano"},
                {"latin", "latin", "reggaeton", "baile", "brazil", "sertanejo", "bachata", "salsa", "mpb"},
                {"rap", "rap", "hip-hop", "hip hop", "trap", "drill", "grime"},
                {"electronic", "electro", "house", "techno", "dance", "trance", "drum", "jungle", "tempo", "dubstep", "garage"},
                {"rock", "rock", "metal", "punk", "alternative", "indie", "grunge", "singer/songwriter"},
                {"soul", "r&b", "soul", "funk"},
                {"pop", "pop"},
        };
        for (String[] group : groups) {
            for (int i = 1; i < group.length; i++) {
                if (g.contains(group[i])) {
                    return group[0];
                }
            }
        }
        return g;
    }

    /** Writing systems of a title other than Latin, which is common everywhere. */
    static Set<String> scripts(String title) {
        Set<String> out = new HashSet<>();
        title.codePoints().filter(Character::isLetter).forEach(c -> out.add(Character.UnicodeScript.of(c).name()));
        out.remove("LATIN");
        out.remove("COMMON");
        out.remove("INHERITED");
        return out;
    }

    /** Whether so many of the releases agree that the rest can be trusted as well: two thirds. */
    static boolean isClear(int agreeing, int total) {
        return agreeing * 3 >= total * 2;
    }

    /** The form Apple expects: 12 digits, or more when there are no leading zeros. Null if unusable. */
    static String barcode(String upc) {
        if (!upc.matches("[0-9]{8,14}")) {
            return null;
        }
        StringBuilder out = new StringBuilder(upc.replaceFirst("^0+", ""));
        while (out.length() < 12) {
            out.insert(0, '0');
        }
        return out.toString();
    }

    static boolean overlap(Set<String> a, Set<String> b) {
        for (String s : a) {
            if (b.contains(s)) {
                return true;
            }
        }
        return false;
    }
}
