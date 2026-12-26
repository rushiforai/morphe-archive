package tools.sites;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The fixed literal records of `inventory/routing.md`: the five `route-v1` lines (Decision 16, CONTRACT *Route records
 * and composed method maps*), the `login-off-v1` line (Decision 17) and the census records `payment-warning-v1` and
 * `gcm-cancel-v2`; plus the frozen fingerprint listings and the input anchors cited by the census.
 */
final class Records {
    private Records() {}

    static final List<String> ROUTES = List.of(
            "route-v1 history classes3.dex Lcom/google/android/location/settings/LocationHistorySettingsActivity; onCreate(Landroid/os/Bundle;)V insn/1-26 end-history",
            "route-v1 page classes5.dex Lorg/microg/gms/accountsettings/ui/WebViewHelper$openWebView$2; shouldOverrideUrlLoading(Landroid/webkit/WebView;Ljava/lang/String;)Z insn/16,44,50 consume-intent",
            "route-v1 view classes5.dex Lorg/microg/gms/accountsettings/ui/WebViewHelper$openWebView$2; shouldOverrideUrlLoading(Landroid/webkit/WebView;Ljava/lang/String;)Z insn/189-193 end-self-error",
            "route-v1 filters classes5.dex Lorg/microg/gms/accountsettings/ui/WebViewHelper$openWebView$2; shouldOverrideUrlLoading(Landroid/webkit/WebView;Ljava/lang/String;)Z insn/169,183,198 consume-own-view-matches",
            "route-v1 sharing classes5.dex Lorg/microg/gms/ui/LocationSettingsActivity; onCreate(Landroid/os/Bundle;)V insn/11-36 end-sharing");
    static final String LOGIN_OFF = "login-off-v1 classes5.dex producer-cancel 2 activity-inert 7 1";
    static final String PAYMENT = "payment-warning-v1 classes5.dex invokeSuspend 30 38 warn 1";
    static final String GCM = "gcm-cancel-v2 classes5.dex lookupIdentifierOrStop 3 36 220 1";

    private static final Pattern ANCHOR = Pattern.compile("<a id=\"(r[0-9]{3})\"></a>");
    /** Full anchor grammar: one of the six pinned DEX, a class, a whole member name(params)return, an index, the rendering. */
    private static final Pattern INSN = Pattern.compile("`insn (classes[2-6]?\\.dex) (L[^ `]+;)->([^ `(]+\\([^ `)]*\\)[^ `]+) ([0-9]+) ([^`]+)`");
    private static final List<String> TAGS = List.of("route-v1", "login-off-v1", "payment-warning-v1", "gcm-cancel-v2");

    /** One anchored section: id, body text after the anchor, in document order. */
    record Section(String id, String text) {
        /** First nonblank line after the section heading. */
        String first() {
            boolean heading = false;
            for (String line : text.split("\n", -1)) {
                if (line.isBlank()) continue;
                if (!heading && line.startsWith("#")) {
                    heading = true;
                    continue;
                }
                return line;
            }
            return "";
        }

        boolean hasLine(String line) {
            for (String l : text.split("\n", -1)) if (l.equals(line)) return true;
            return false;
        }
    }

    static List<Section> sections(String routing) {
        List<Section> out = new ArrayList<>();
        Matcher m = ANCHOR.matcher(routing);
        List<int[]> spans = new ArrayList<>();
        List<String> ids = new ArrayList<>();
        while (m.find()) {
            ids.add(m.group(1));
            spans.add(new int[] {m.start(), m.end()});
        }
        for (int i = 0; i < ids.size(); i++) {
            int end = i + 1 < ids.size() ? spans.get(i + 1)[0] : routing.length();
            out.add(new Section(ids.get(i), routing.substring(spans.get(i)[1], end)));
        }
        return out;
    }

    /** What the records resolved to. */
    record Placement(List<String> routes, String loginOff, String census) {}

    /**
     * Exact records, once each, in order, each the first content of its own unique section: five routes, then the
     * login-off section immediately after the fifth, then the census section immediately after it, holding exactly
     * one Payment then one GCM record as standalone lines, each the first line of its row (A12, A13). No other record
     * lines anywhere: an indented, list-prefixed, quoted, table-cell, heading, emphasised or code-span copy, with any
     * separator after the tag, counts as an occurrence and is rejected.
     */
    static Placement check(String routing) {
        List<Section> sections = sections(routing);
        String[] all = routing.split("\n", -1);
        for (String tag : TAGS) {
            int n = 0;
            List<String> loose = new ArrayList<>();
            for (int i = 0; i < all.length; i++) {
                if (!occurrence(all[i], tag)) continue;
                n++;
                if (!standalone(all[i], tag)) loose.add("line " + (i + 1) + " `" + all[i].strip() + "`");
            }
            int want = tag.equals("route-v1") ? ROUTES.size() : 1;
            if (n != want) throw new Ledger.Invalid("records", "expected " + want + " " + tag + " lines, found " + n + (loose.isEmpty() ? "" : "; not standalone: " + String.join(", ", loose)));
        }
        List<String> routeIds = new ArrayList<>();
        int last = -1;
        for (String record : ROUTES) {
            int at = -1;
            for (int i = 0; i < sections.size(); i++) if (sections.get(i).first().equals(record)) at = i;
            if (at < 0) throw new Ledger.Invalid("records", "missing or not first content of a section: " + record);
            if (at <= last) throw new Ledger.Invalid("records", "route record out of order: " + record);
            routeIds.add(sections.get(at).id());
            last = at;
        }
        if (last + 2 >= sections.size()) throw new Ledger.Invalid("records", "no login-off and census sections after the fifth route section");
        Section login = sections.get(last + 1);
        if (!login.first().equals(LOGIN_OFF)) throw new Ledger.Invalid("records", "the section after the fifth route section " + login.id() + " does not start with " + LOGIN_OFF);
        Section census = sections.get(last + 2);
        int payment = lineIndex(census, PAYMENT);
        int gcm = lineIndex(census, GCM);
        if (payment < 0 || gcm < 0) throw new Ledger.Invalid("records", "census section " + census.id() + " lacks the standalone W or GCM record");
        if (gcm < payment) throw new Ledger.Invalid("records", "GCM record precedes the W record in " + census.id());
        placed(census);
        for (int i = 0; i < all.length; i++) {
            for (String tag : TAGS) {
                if (occurrence(all[i], tag) && !standalone(all[i], tag)) throw new Ledger.Invalid("records", "malformed record copy at line " + (i + 1) + ": " + all[i].strip());
            }
        }
        return new Placement(routeIds, login.id(), census.id());
    }

    /** Row headings of the census that hold the W and GCM records (bytecode-6 item 1). */
    static final String A12 = "**A12 — ";
    static final String A13 = "**A13 — ";

    /**
     * W is the first nonblank line after the A12 row heading, the A13 heading follows the W row's last line (its
     * verdict line) directly, and GCM is the first nonblank line after the A13 heading; A12 precedes A13.
     */
    private static void placed(Section census) {
        String[] lines = census.text().split("\n", -1);
        int a12 = heading(lines, A12, census.id());
        int a13 = heading(lines, A13, census.id());
        if (a13 < a12) throw new Ledger.Invalid("records", "displaced rows: the A12 row heading does not precede the A13 row heading in " + census.id());
        int w = next(lines, a12);
        if (w < 0 || !lines[w].equals(PAYMENT)) throw new Ledger.Invalid("records", "displaced W record: not the first line after the A12 row heading in " + census.id());
        int verdict = -1;
        for (int i = w + 1; i < lines.length && verdict < 0; i++) if (lines[i].startsWith("Verdicts")) verdict = i;
        int before = a13 - 1;
        while (before >= 0 && lines[before].isBlank()) before--;
        if (verdict < 0 || before != verdict) throw new Ledger.Invalid("records", "displaced A13 row heading: it does not directly follow the W row's verdict line in " + census.id());
        int g = next(lines, a13);
        if (g < 0 || !lines[g].equals(GCM)) throw new Ledger.Invalid("records", "displaced GCM record: not the first line after the A13 row heading in " + census.id());
    }

    private static int heading(String[] lines, String prefix, String id) {
        int at = -1;
        int n = 0;
        for (int i = 0; i < lines.length; i++) {
            if (lines[i].startsWith(prefix)) {
                at = i;
                n++;
            }
        }
        if (n != 1) throw new Ledger.Invalid("records", "displaced rows: expected 1 row heading " + prefix.strip() + " in " + id + ", found " + n);
        return at;
    }

    private static int next(String[] lines, int from) {
        for (int i = from + 1; i < lines.length; i++) if (!lines[i].isBlank()) return i;
        return -1;
    }

    /**
     * A line holds a record occurrence when, after leading blanks and Markdown markers ({@link #stripMarkers}), it
     * starts with the tag, or when a code span on it starts with the tag. What follows the tag does not matter: a
     * space, a TAB, a no-break or other Unicode blank, the end of the line or any other character. So a copy with a
     * different separator, or a tag run into the next character, is a malformed occurrence, never ignored; only the
     * exact standalone line is a record (bytecode-6 item 2, L3b-1).
     */
    static boolean occurrence(String line, String tag) {
        return stripMarkers(line).startsWith(tag) || line.contains("`" + tag);
    }

    /** A character that renders as no text: Unicode whitespace, a space separator (NBSP included) or a format character. */
    static boolean blank(char c) {
        return Character.isWhitespace(c) || Character.isSpaceChar(c) || Character.getType(c) == Character.FORMAT;
    }

    /** The exact standalone record line for this tag. */
    private static boolean standalone(String line, String tag) {
        return switch (tag) {
            case "route-v1" -> ROUTES.contains(line);
            case "login-off-v1" -> line.equals(LOGIN_OFF);
            case "payment-warning-v1" -> line.equals(PAYMENT);
            default -> line.equals(GCM);
        };
    }

    /**
     * Strips, repeatedly from the start of the line: blanks; a quote marker {@code >}; a list marker {@code -},
     * {@code *} or {@code +} followed by a blank or the end; an ordered-list number {@code N.} or {@code N)}; and the
     * residual copy shapes of L3a-4: a table-cell bar {@code |}, heading hashes {@code #} and bold or italic markers
     * {@code *} and {@code _}.
     */
    static String stripMarkers(String line) {
        int i = 0;
        while (i < line.length()) {
            char c = line.charAt(i);
            if (blank(c) || c == '>') {
                i++;
            } else if ((c == '-' || c == '*' || c == '+') && (i + 1 == line.length() || blank(line.charAt(i + 1)))) {
                i++;
            } else if (SHAPES.indexOf(c) >= 0) {
                i++;
            } else {
                int k = i;
                while (k < line.length() && Character.isDigit(line.charAt(k))) k++;
                if (k == i || k == line.length() || (line.charAt(k) != '.' && line.charAt(k) != ')')) break;
                i = k + 1;
            }
        }
        return line.substring(i);
    }

    /** Table-cell, heading and emphasis markers stripped before the tag test (L3a-4). */
    private static final String SHAPES = "|#*_";

    private static int lineIndex(Section section, String line) {
        String[] lines = section.text().split("\n", -1);
        for (int i = 0; i < lines.length; i++) if (lines[i].equals(line)) return i;
        return -1;
    }

    /** Each fingerprint once as {@code `fingerprint NAME DEX CLS->MEMBER SHA`}. */
    static int fingerprints(String routing) {
        for (Pre.Fingerprint f : Pre.FINGERPRINTS) {
            Pre.Target t = f.target();
            String span = "`fingerprint " + t.name() + " " + t.dex() + " " + t.cls() + "->" + t.member() + " " + f.sha256() + "`";
            int n = count(routing, span);
            if (n != 1) throw new Ledger.Invalid("records", "fingerprint " + t.name() + " listed " + n + " times with the pinned value");
        }
        if (count(routing, "`fingerprint ") != Pre.FINGERPRINTS.size()) throw new Ledger.Invalid("records", "extra fingerprint listing");
        return Pre.FINGERPRINTS.size();
    }

    /** Every cited input anchor {@code `insn DEX CLS->MEMBER N RENDERED`} matches the decoded input. */
    static int anchors(Input input, String routing) {
        strict(routing);
        Canon.Dexes dexes = new Canon.Dexes(input);
        Matcher m = INSN.matcher(routing);
        int n = 0;
        while (m.find()) {
            var methods = Canon.concrete(dexes.cls(m.group(1), m.group(2)), m.group(3));
            String where = m.group(1) + " " + m.group(2) + "->" + m.group(3) + " insn/" + m.group(4);
            if (methods.size() != 1) throw new Ledger.Invalid("records", "anchor names no unique concrete member: " + where);
            Canon.Body body = new Canon.Body(methods.get(0).getImplementation());
            int i = Integer.parseInt(m.group(4));
            if (i >= body.insns.size() || !body.render(i).equals(m.group(5))) {
                throw new Ledger.Invalid("records", "anchor differs from the input: " + where + " is " + (i < body.insns.size() ? body.render(i) : "outside the method"));
            }
            n++;
        }
        return n;
    }

    /** Every code span that begins with `insn ` matches the full anchor grammar (bytecode-6 item 3). */
    static void strict(String routing) {
        for (int i = routing.indexOf("`insn "); i >= 0; i = routing.indexOf("`insn ", i + 1)) {
            int end = routing.indexOf('`', i + 1);
            String span = end < 0 ? routing.substring(i) : routing.substring(i, end + 1);
            if (end < 0 || !INSN.matcher(span).matches()) {
                int line = 1;
                for (int k = 0; k < i; k++) if (routing.charAt(k) == '\n') line++;
                throw new Ledger.Invalid("records", "malformed anchor at line " + line + ": " + span);
            }
        }
    }

    private static int count(String text, String needle) {
        int n = 0;
        for (int i = text.indexOf(needle); i >= 0; i = text.indexOf(needle, i + 1)) n++;
        return n;
    }
}
