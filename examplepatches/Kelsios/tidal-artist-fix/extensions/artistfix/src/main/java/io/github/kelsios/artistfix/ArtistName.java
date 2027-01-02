package io.github.kelsios.artistfix;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Compares names and titles. Greek ones are written in Greek letters in one place and in Latin
 * letters in another, and there are many ways to do the latter.
 */
final class ArtistName {

    /** What sounds alike, after each Greek letter has been replaced by a Latin one. */
    private static final String[][] SOUNDS = {
            {"th", "8"}, {"ou", "u"}, {"oy", "u"}, {"ai", "e"}, {"ei", "i"}, {"oi", "i"}, {"y", "i"},
            {"mp", "v"}, {"b", "v"}, {"nt", "d"}, {"gk", "g"}, {"gg", "g"}, {"ph", "f"},
            {"ks", "h"}, {"ch", "h"}, {"kh", "h"}, {"x", "h"}, {"w", "o"},
    };

    private static final String AND = "\\s*(?:,|&|\\+|/|\\bfeat\\.?|\\bft\\.?|\\band\\b|\\bwith\\b|\\bvs\\.?|\\bx\\b)\\s*";

    private final String normal;
    private final String sound;
    private final boolean greek;

    ArtistName(String raw) {
        normal = ArtistAlbumMatcher.normalizeTitle(raw);
        sound = sound(normal);
        greek = isGreek(raw);
    }

    /** For looking the name up. */
    String key() {
        return normal;
    }

    /** True when the first or only artist of an Apple credit goes by this name. */
    boolean isCredited(String credit) {
        return is(credit) || is(credit.split("\\s*(,|&|\\bfeat\\.?\\b)\\s*", 2)[0]);
    }

    /** True when the artist is one of those an Apple credit names, wherever in it. */
    boolean isPartOf(String credit) {
        if (is(credit)) {
            return true;
        }
        for (String part : credit.split("(?i)" + AND)) {
            if (is(part)) {
                return true;
            }
        }
        return false;
    }

    /** The others that an Apple credit names, in the form for looking names up. */
    Set<String> othersIn(String credit) {
        Set<String> out = new LinkedHashSet<>();
        for (String part : is(credit) ? new String[0] : credit.split("(?i)" + AND)) {
            if (!is(part)) {
                out.add(ArtistAlbumMatcher.normalizeTitle(part));
            }
        }
        out.remove("");
        return out;
    }

    /**
     * True when an artist at Apple is not one of this name but whom a joint release names as well.
     *
     * @param artist how Apple writes that artist's name, "" when it does not say
     * @param credit who made the release that is filed there
     */
    boolean isOther(String artist, String credit) {
        return othersIn(credit).contains(ArtistAlbumMatcher.normalizeTitle(artist));
    }

    boolean is(String raw) {
        String other = ArtistAlbumMatcher.normalizeTitle(raw);
        return normal.equals(other) || (greek || isGreek(raw)) && sound.equals(sound(other));
    }

    static boolean isGreek(String raw) {
        for (int i = 0; raw != null && i < raw.length(); i++) {
            if (Character.UnicodeScript.of(raw.charAt(i)) == Character.UnicodeScript.GREEK) {
                return true;
            }
        }
        return false;
    }

    private static String sound(String normal) {
        String s = normal;
        for (String[] rule : SOUNDS) {
            s = s.replace(rule[0], rule[1]);
        }
        StringBuilder out = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            if (i == 0 || s.charAt(i) != s.charAt(i - 1)) {
                out.append(s.charAt(i));
            }
        }
        return out.toString();
    }
}
