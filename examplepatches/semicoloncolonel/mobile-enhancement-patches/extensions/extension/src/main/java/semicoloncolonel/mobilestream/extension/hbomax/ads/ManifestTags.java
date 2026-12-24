package semicoloncolonel.mobilestream.extension.hbomax.ads;

/**
 * Finds tags in a DASH manifest in one pass over the text. A regular expression
 * for the same tags can take quadratic time on a malformed manifest.
 */
final class ManifestTags {
    private static final String PERIOD_CLOSE = "</Period>";
    private static final String BASE_URL_CLOSE = "</BaseURL>";

    private ManifestTags() {
    }

    /** {start, end} of the next opening tag with this name, or null. The end is after its ">". */
    static int[] open(String xml, String name, int from) {
        String head = "<" + name;
        int start = xml.indexOf(head, from);
        while (start >= 0) {
            int after = start + head.length();
            if (after < xml.length() && !isNameChar(xml.charAt(after))) {
                int close = xml.indexOf('>', after);
                return close < 0 ? null : new int[] {start, close + 1};
            }
            start = xml.indexOf(head, after);
        }
        return null;
    }

    /** {start, end} of the next whole Period, from its opening tag to its closing tag, or null. */
    static int[] period(String xml, int from) {
        int[] tag = open(xml, "Period", from);
        if (tag == null) {
            return null;
        }
        int close = xml.indexOf(PERIOD_CLOSE, tag[1]);
        return close < 0 ? null : new int[] {tag[0], close + PERIOD_CLOSE.length()};
    }

    /** The text of the first BaseURL that holds only text, or null. */
    static String baseUrl(String xml) {
        int[] tag = open(xml, "BaseURL", 0);
        while (tag != null) {
            int next = xml.indexOf('<', tag[1]);
            if (next < 0) {
                return null;
            }
            if (xml.startsWith(BASE_URL_CLOSE, next)) {
                return xml.substring(tag[1], next);
            }
            tag = open(xml, "BaseURL", tag[1]);
        }
        return null;
    }

    private static boolean isNameChar(char c) {
        return c == '_' || Character.isLetterOrDigit(c);
    }
}
