package app.morphe.extension.syncforreddit.ui.feedback.record;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Takes out of a log, or anything else written for a report, what must never leave the phone.
 *
 * <p>Two kinds of thing are taken out. <b>What this copy actually holds</b> — every secret this
 * bundle stores, the reader's account names, and the hosts of servers they run — is handed in
 * by value and removed wherever it appears, in any case. <b>What has a recognisable shape</b> —
 * an authorisation header, a token in an address, a certificate, an email address, an address
 * on a private network — is removed by pattern, so that a secret nobody thought to hand in is
 * still caught by what it looks like.
 *
 * <p>Plain Java on purpose, with no Android in it, so that the offline tests run it exactly as
 * the app does.
 */
public final class Scrub {
    public static final String REMOVED = "[removed]";

    public static final String YOU = "[you]";

    public static final String YOUR_SERVER = "[your server]";

    /** A value this short is too likely to be an ordinary word to be removed wherever it is. */
    private static final int SHORTEST_SECRET = 6;

    private static final int SHORTEST_NAME = 3;

    private static final Pattern CERTIFICATE = Pattern.compile(
            "-----BEGIN [A-Z0-9 ]+-----[\\s\\S]*?-----END [A-Z0-9 ]+-----");

    /** A header line naming a credential, written as a header or as a field. */
    private static final Pattern HEADER = Pattern.compile(
            "(?i)\\b(authorization|proxy-authorization|cookie|set-cookie|x-api-key"
                    + "|deepl-auth-key|x-goog-api-key|x-amz-security-token)(\\s*[:=]\\s*)"
                    + "[^\\r\\n]*");

    /**
     * A scheme and its credential, wherever it was written. The credential has to look like
     * one — a digit or base64's punctuation in it, or too long to be a word — so that prose
     * such as "HTTP Basic authentication" on a settings row is left as it is.
     */
    private static final Pattern SCHEME = Pattern.compile(
            "(?i)\\b(bearer|basic|DeepL-Auth-Key)(\\s+)"
                    + "(?:(?=[A-Za-z0-9._~+/=:-]*[0-9+/=])[A-Za-z0-9._~+/=:-]{8,}"
                    + "|[A-Za-z0-9._~+/=:-]{20,})");

    /** A credential carried in an address. */
    private static final Pattern IN_AN_ADDRESS = Pattern.compile(
            "(?i)([?&;](?:access_token|refresh_token|id_token|token|code|key|api_key|apikey"
                    + "|client_secret|password|passphrase|sig|signature|x-amz-signature"
                    + "|x-amz-credential|x-amz-security-token|auth)=)[^&\\s\"'<>]+");

    /** A credential carried in JSON. */
    private static final Pattern IN_JSON = Pattern.compile(
            "(?i)(\"(?:access_token|refresh_token|id_token|token|password|passphrase|secret"
                    + "|api_key|apikey|client_secret|authorization|cookie)\"\\s*:\\s*\")"
                    + "(?:[^\"\\\\]|\\\\.)*(\")");

    /** Credentials written into an address before its host, as user:password@host. */
    private static final Pattern IN_AN_AUTHORITY = Pattern.compile(
            "(?i)(\\b[a-z][a-z0-9+.-]*://)[^/\\s@:]+:[^/\\s@]+@");

    private static final Pattern EMAIL = Pattern.compile(
            "\\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\\b");

    /** An address on a private network, which says where somebody's own machines are. */
    private static final Pattern PRIVATE_ADDRESS = Pattern.compile(
            "\\b(?:10\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}"
                    + "|192\\.168\\.\\d{1,3}\\.\\d{1,3}"
                    + "|172\\.(?:1[6-9]|2\\d|3[01])\\.\\d{1,3}\\.\\d{1,3}"
                    + "|100\\.(?:6[4-9]|[7-9]\\d|1[01]\\d|12[0-7])\\.\\d{1,3}\\.\\d{1,3})\\b");

    /** A Firebase messaging token, which identifies this one installation. */
    private static final Pattern PUSH_TOKEN = Pattern.compile(
            "\\b[A-Za-z0-9_-]{11,}:APA91b[A-Za-z0-9_-]{20,}");

    private final List<String> secrets;

    private final List<Pattern> names;

    private final List<String> hosts;

    /** Each value above, compiled once, with what it is replaced by. Hosts, secrets, names. */
    private final List<Pattern> literals = new ArrayList<>();

    private final List<String> replacements = new ArrayList<>();

    /** Every value in lower case, for a quick look before anything is matched. */
    private final List<String> lowered = new ArrayList<>();

    /**
     * @param secrets Values to remove wherever they appear: keys, passwords, tokens.
     * @param names   The reader's own account names, replaced as whole names.
     * @param hosts   The hosts of servers the reader runs, replaced wherever they appear.
     */
    public Scrub(Collection<String> secrets, Collection<String> names, Collection<String> hosts) {
        this.secrets = longestFirst(secrets, SHORTEST_SECRET);
        this.hosts = longestFirst(hosts, SHORTEST_NAME);
        this.names = new ArrayList<>();
        for (String name : longestFirst(names, SHORTEST_NAME)) {
            // A whole name only: a reader called "dan" must not take every "danger" with them.
            Pattern whole = Pattern.compile("(?i)(?<![A-Za-z0-9_-])" + Pattern.quote(name)
                    + "(?![A-Za-z0-9_-])");
            this.names.add(whole);
            lowered.add(name.toLowerCase(Locale.ROOT));
        }
        for (String host : this.hosts) {
            literals.add(ignoringCase(host));
            replacements.add(YOUR_SERVER);
            lowered.add(host.toLowerCase(Locale.ROOT));
        }
        for (String secret : this.secrets) {
            literals.add(ignoringCase(secret));
            replacements.add(REMOVED);
            lowered.add(secret.toLowerCase(Locale.ROOT));
        }
        for (Pattern name : this.names) {
            literals.add(name);
            replacements.add(YOU);
        }
    }

    private static Pattern ignoringCase(String value) {
        return Pattern.compile(Pattern.quote(value),
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    }

    /** @return Whether the text holds anything this copy keeps, which is cheap to ask. */
    public boolean mentions(CharSequence text) {
        if (text == null || text.length() == 0 || lowered.isEmpty()) {
            return false;
        }
        String looking = text.toString().toLowerCase(Locale.ROOT);
        for (String value : lowered) {
            if (looking.contains(value)) {
                return true;
            }
        }
        return false;
    }

    /** One stretch of a text to replace, and what to put there. */
    public static final class Edit {
        public final int start;
        public final int end;
        public final String with;

        Edit(int start, int end, String with) {
            this.start = start;
            this.end = end;
            this.with = with;
        }
    }

    /**
     * What to replace in a text so that nothing this copy holds — names, hosts, secrets — is in
     * it, worked out on the text as it is. Nothing found by shape is included: this is for what
     * is drawn on the screen, where a post's own words must be left as they are.
     *
     * @return The edits, in order and not overlapping, so that applying them from the last to
     *         the first keeps every earlier one where it was found. Empty where there is none.
     */
    public List<Edit> edits(CharSequence text) {
        List<Edit> found = new ArrayList<>();
        if (!mentions(text)) {
            return found;
        }
        for (int at = 0; at < literals.size(); at++) {
            Matcher matching = literals.get(at).matcher(text);
            while (matching.find()) {
                Edit edit = new Edit(matching.start(), matching.end(), replacements.get(at));
                boolean overlaps = false;
                for (Edit already : found) {
                    if (edit.start < already.end && already.start < edit.end) {
                        overlaps = true;
                        break;
                    }
                }
                // Hosts first, then secrets, then names: a host inside a longer secret is
                // already covered by whichever was found first.
                if (!overlaps) {
                    found.add(edit);
                }
            }
        }
        Collections.sort(found, new Comparator<Edit>() {
            @Override
            public int compare(Edit one, Edit other) {
                return one.start - other.start;
            }
        });
        return found;
    }

    /** @return The text with everything private taken out. */
    public String clean(String text) {
        if (text == null || text.isEmpty()) {
            return text == null ? "" : text;
        }
        String said = text;

        // Whole certificates first, before anything inside one is matched piecemeal.
        said = CERTIFICATE.matcher(said).replaceAll("[removed certificate]");

        // Hosts before whole values, so that an address reads as one on a server of the
        // reader's rather than vanishing: https://[your server]/a/x says what was asked.
        for (int at = 0; at < literals.size(); at++) {
            said = literals.get(at).matcher(said)
                    .replaceAll(Matcher.quoteReplacement(replacements.get(at)));
        }

        said = HEADER.matcher(said).replaceAll("$1$2" + REMOVED);
        said = SCHEME.matcher(said).replaceAll("$1$2" + REMOVED);
        said = IN_AN_AUTHORITY.matcher(said).replaceAll("$1" + REMOVED + "@");
        said = IN_AN_ADDRESS.matcher(said).replaceAll("$1" + REMOVED);
        said = IN_JSON.matcher(said).replaceAll("$1" + REMOVED + "$2");
        said = PUSH_TOKEN.matcher(said).replaceAll(REMOVED);
        said = EMAIL.matcher(said).replaceAll("[removed email]");
        said = PRIVATE_ADDRESS.matcher(said).replaceAll("[local address]");
        return said;
    }

    /** The longest first, so that a value containing another is removed whole. */
    private static List<String> longestFirst(Collection<String> values, int shortest) {
        List<String> kept = new ArrayList<>();
        if (values == null) {
            return kept;
        }
        for (String value : values) {
            if (value == null) {
                continue;
            }
            String trimmed = value.trim();
            if (trimmed.length() >= shortest && !kept.contains(trimmed)) {
                kept.add(trimmed);
            }
        }
        Collections.sort(kept, new Comparator<String>() {
            @Override
            public int compare(String one, String other) {
                return other.length() - one.length();
            }
        });
        return kept;
    }

    /**
     * @return The host of an address, in lower case, or the text itself where it has no scheme.
     */
    public static String hostOf(String address) {
        if (address == null) {
            return "";
        }
        String rest = address.trim();
        int scheme = rest.indexOf("://");
        if (scheme >= 0) {
            rest = rest.substring(scheme + 3);
        }
        int at = rest.lastIndexOf('@');
        int slash = rest.indexOf('/');
        if (at >= 0 && (slash < 0 || at < slash)) {
            rest = rest.substring(at + 1);
        }
        for (char end : new char[]{'/', '?', '#'}) {
            int cut = rest.indexOf(end);
            if (cut >= 0) {
                rest = rest.substring(0, cut);
            }
        }
        int port = rest.lastIndexOf(':');
        if (port > 0 && rest.indexOf(':') == port) {
            rest = rest.substring(0, port);
        }
        return rest.toLowerCase(Locale.ROOT);
    }
}
