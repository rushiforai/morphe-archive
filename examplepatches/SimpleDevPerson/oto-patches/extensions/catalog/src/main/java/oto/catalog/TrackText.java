package oto.catalog;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

public final class TrackText {
    private static final Pattern MARKS = Pattern.compile("\\p{M}+");
    private static final Pattern SEPARATORS = Pattern.compile("[^\\p{L}\\p{N}]+");

    private TrackText() {}

    public static String key(String value) {
        if (value == null || value.isEmpty()) return "";
        String text = Normalizer.normalize(value, Normalizer.Form.NFKD).toLowerCase(Locale.ROOT);
        return SEPARATORS.matcher(MARKS.matcher(text).replaceAll("")).replaceAll(" ").trim();
    }
}
