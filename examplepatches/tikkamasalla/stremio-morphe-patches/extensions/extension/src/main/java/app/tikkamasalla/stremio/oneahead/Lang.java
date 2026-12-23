package app.tikkamasalla.stremio.oneahead;

/**
 * Canonical audio-language comparison for the Detector (SP-44).
 *
 * The same language is written several ways across files: the playing file's
 * Matroska IETF tag reads {@code en-US} (MkvDemuxer lets it override the legacy
 * tag) while reference copies read {@code eng}, and other never-seen shows mix
 * {@code en} and {@code eng} the same way. Comparing the raw strings marks
 * those as cross-language, and a sub-{@code crossAloneMin} segment whose every
 * supporter is cross-language is then rejected.
 *
 * Pure; no Android, no IO. Unknown (null, {@code ""}, {@code und}, {@code mul},
 * {@code zxx}, {@code mis}) matches anything: an unlabeled track says nothing
 * about its language.
 */
public final class Lang {
    private Lang() {}

    /**
     * Canonical form of one tag: trimmed lower case, cut at the first
     * {@code -} or {@code _}, 2-letter codes via {@link java.util.Locale} ISO3,
     * 3-letter bibliographic codes mapped to terminology form. Unknown tags
     * (including null) normalise to {@code ""}.
     */
    public static String normalize(String language) {
        if (language == null) return "";
        String l = language.replace("\u0000", "").trim().toLowerCase(java.util.Locale.ROOT);
        int dash = l.indexOf('-');
        int under = l.indexOf('_');
        int cut = dash < 0 ? under : (under < 0 ? dash : Math.min(dash, under));
        if (cut > 0) l = l.substring(0, cut);
        if (l.isEmpty() || l.equals("und") || l.equals("mis") || l.equals("zxx") || l.equals("mul")) return "";
        if (l.length() == 2) {
            try {
                l = new java.util.Locale(l).getISO3Language();
            } catch (RuntimeException unknown) {
                return l;
            }
        }
        switch (l) {
            case "ger": return "deu";
            case "fre": return "fra";
            case "dut": return "nld";
            case "chi": return "zho";
            case "cze": return "ces";
            case "gre": return "ell";
            case "per": return "fas";
            case "rum": return "ron";
            case "slo": return "slk";
            case "ice": return "isl";
            case "arm": return "hye";
            case "baq": return "eus";
            case "alb": return "sqi";
            case "mac": return "mkd";
            case "may": return "msa";
            case "bur": return "mya";
            case "geo": return "kat";
            case "wel": return "cym";
            case "tib": return "bod";
            default: return l;
        }
    }

    /**
     * True when the two tags may be the same language: either side unknown, or
     * both normalise to the same code.
     */
    public static boolean same(String a, String b) {
        String na = normalize(a), nb = normalize(b);
        return na.isEmpty() || nb.isEmpty() || na.equals(nb);
    }
}
