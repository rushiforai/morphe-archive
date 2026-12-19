package widgetify.extension;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Only remove the legacy experimental suffix from the two known action labels. */
public final class LegacyActionLabels {
    private static final Pattern LABEL = Pattern.compile(
        "^([ \t]*(?:Widget[ \t]+Manager|Share(?:[ \t]+this[ \t]+widget)?)(?:[ \t]*(?:\u2026|\\.\\.\\.))?)[ \t]*\\([ \t]*Experimental[ \t]*\\)[ \t]*$",
        Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private LegacyActionLabels() {}
    /** The ManageActivity toolbar uses a separate subtitle, not an action label. */
    public static boolean isExperimentalManagerSubtitle(CharSequence value) {
        return value != null && "Experimental".equalsIgnoreCase(value.toString().trim());
    }
    public static String clean(String value) {
        if (value == null) return null;
        Matcher match = LABEL.matcher(value);
        return match.matches() ? match.group(1).trim() : value;
    }
}
