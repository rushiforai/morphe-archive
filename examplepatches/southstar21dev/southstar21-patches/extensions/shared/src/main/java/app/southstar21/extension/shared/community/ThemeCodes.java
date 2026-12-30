package app.southstar21.extension.shared.community;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Whose theme a code is, and what it is in this app. Every app writes its bar's look as a code of its own.
 * The glass of Instagram, Reddit, X, YouTube and Pinterest has the same settings with the same ranges, and
 * their codes differ in the app's letter only, so one can be read as another's. YouTube Music's glass has
 * others: it only takes its own.
 */
final class ThemeCodes {
    static final String INSTAGRAM = "instagram", YOUTUBE_MUSIC = "youtubemusic"; // i18n: skip
    /** What the server calls the apps, their names and their codes' letters. */
    private static final String[][] APPS = {{INSTAGRAM, "Instagram", ""}, {YOUTUBE_MUSIC, "YouTube Music", "M"}, // i18n: skip
            {"reddit", "Reddit", "R"}, {"x", "X", "X"}, {"youtube", "YouTube", "Y"}, {"pinterest", "Pinterest", "P"}}; // i18n: skip
    private static final Pattern CODE = Pattern.compile("(?<![A-Za-z0-9])SS21([-\\s]*)([MRXYP]?)G(?=[-\\s]*[1IL])", // i18n: skip
            Pattern.CASE_INSENSITIVE);
    private static final Pattern START = Pattern.compile("(?<![A-Za-z0-9])SS21[-\\s]*[MRXYP]?G(?=[-\\s]*(?:[0-9IL]|$))", // i18n: skip
            Pattern.CASE_INSENSITIVE);
    /** The glass's Tint, and the last one all apps have: the codes have room for more. */
    private static final String TINT = "liquid_glass_tint";
    private static final int LAST_TINT = 8;

    private ThemeCodes() {
    }

    private static String[] of(String app) {
        for (String[] one : APPS) if (one[0].equals(app)) return one;
        return null;
    }

    /** The name of {@code app} as people know it. */
    static String name(String app) {
        String[] one = of(app);
        return one != null ? one[1] : app;
    }

    /** The app a code was made in, or null if {@code text} has none in it. */
    static String app(String text) {
        Matcher code = CODE.matcher(text == null ? "" : text);
        if (!code.find()) return null;
        for (String[] one : APPS) if (one[2].equalsIgnoreCase(code.group(2))) return one[0];
        return null;
    }

    /** Whether {@code text} has the start of a glass bar's code in it, one cut short or from a newer version too. */
    static boolean looksLikeCode(String text) {
        return START.matcher(text == null ? "" : text).find();
    }

    static List<String> all() {
        List<String> apps = new ArrayList<>();
        for (String[] one : APPS) apps.add(one[0]);
        return apps;
    }

    /** The other apps whose themes can fit {@code app}'s bar. */
    static List<String> others(String app) {
        if (YOUTUBE_MUSIC.equals(app)) return Collections.emptyList();
        List<String> apps = all();
        apps.removeAll(Arrays.asList(app, YOUTUBE_MUSIC));
        return apps;
    }

    /**
     * The code in {@code text} as one of {@code app}'s own, written the one way, or null if it doesn't read or
     * holds something this app's bar can't show.
     */
    static String own(String text, String app, CommunityApp.Looks looks) {
        String from = app(text);
        if (from == null || looks == null) return null;
        if (from.equals(app)) return looks.canonical(text);
        if (!others(app).contains(from)) return null;
        String code = looks.canonical(in(text, app));
        Map<String, Integer> values = code != null ? looks.values(code) : null;
        if (values == null) return null;
        Integer tint = values.get(TINT);
        return tint != null && tint > LAST_TINT ? null : code;
    }

    /** The same look as every app writes it that has this glass, for finding it whoever shared it. */
    static List<String> everywhere(String code, String app) {
        List<String> codes = new ArrayList<>();
        codes.add(code);
        for (String other : others(app)) codes.add(in(code, other));
        return codes;
    }

    private static String in(String text, String app) {
        return CODE.matcher(text).replaceFirst("SS21$1" + of(app)[2] + "G");
    }
}
