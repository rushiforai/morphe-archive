package tools.sites;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * `tools/sites check`: rescans the input independently and compares it with the ledger and routing record. Every
 * physical site and observation of the scan must be exactly one ledger row and the other way round; renames go only
 * to the domain target (observations to the value their contributing parts derive); every count row of the domain is
 * present with the scanned `before` and the ledger's summed `after`; every row's anchor exists and lists the row.
 */
final class Check {
    private static final Pattern ANCHOR = Pattern.compile("<a id=\"(r[0-9]{3})\"></a>");

    /** What a passing check saw, for the log. */
    record Summary(int sites, int renames, int observations, int counts, int domain, int anchors, int preconditions, int fingerprints, int cited) {}

    private Check() {}

    static Summary run(Input input, Ledger ledger, String routing) {
        if (!ledger.inputSha256.equals(input.sha256)) throw new Ledger.Invalid("binding", "inputSha256 differs from the scanned APK");
        Pre.Result pre = Pre.run(input);
        Domain domain;
        Scan scan;
        try {
            domain = Domain.of(input);
            scan = Scan.of(input, domain);
        } catch (java.io.IOException e) {
            throw new IllegalStateException("cannot read input", e);
        }
        Summary summary = compare(input, domain, scan, ledger, routing);
        return new Summary(summary.sites(), summary.renames(), summary.observations(), summary.counts(), summary.domain(), summary.anchors(), pre.counts(), pre.fingerprints(), summary.cited());
    }

    static Summary compare(Input input, Domain domain, Scan scan, Ledger ledger, String routing) {
        Map<String, Scan.Found> scanned = new LinkedHashMap<>();
        for (Scan.Found f : scan.found) {
            if (scanned.put(f.key(), f) != null) throw new IllegalStateException("scan produced a duplicate key");
        }
        Map<String, Ledger.Site> rows = new LinkedHashMap<>();
        List<Ledger.Site> splits = new ArrayList<>();
        for (Ledger.Site site : ledger.sites) {
            if (site.kind().equals(Pins.SPLIT)) splits.add(site);
            else rows.put(site.key(), site);
        }
        split(domain, splits, rows);

        for (Scan.Found f : scanned.values()) {
            if (!rows.containsKey(f.key())) throw new Ledger.Invalid("missing", describe(f.dex(), f.cls(), f.member(), f.kind(), f.locator()) + " before=" + f.before());
        }
        int renames = 0;
        int observations = 0;
        for (Ledger.Site site : rows.values()) {
            Scan.Found f = scanned.get(site.key());
            String where = describe(site.dex(), site.cls(), site.member(), site.kind(), site.locator());
            if (f == null) throw new Ledger.Invalid("extra", where);
            if (!f.before().equals(site.before())) throw new Ledger.Invalid("changed", where + " before differs from the scan");
            if (f.ordinal() != site.ordinal()) throw new Ledger.Invalid("changed", where + " ordinal differs from the scan");
            String expected;
            if (Pins.PHYSICAL.contains(site.kind())) {
                expected = site.decision().equals("keep") ? site.before() : domain.target(site.before());
                if (expected == null) throw new Ledger.Invalid("target", where + " renames a value that has no target");
            } else {
                observations++;
                expected = derived(f, rows);
            }
            if (!expected.equals(site.after())) throw new Ledger.Invalid("target", where + " after is not " + (Pins.PHYSICAL.contains(site.kind()) ? "the domain target" : "the derived value"));
            if (site.decision().equals("rename")) renames++;
        }

        TreeSet<String> values = new TreeSet<>(domain.values);
        for (Ledger.Site site : ledger.sites) {
            values.add(site.before());
            values.add(site.after());
        }
        Map<String, Integer> before = scan.beforeCounts();
        Map<String, Integer> after = new HashMap<>();
        for (Ledger.Site site : ledger.sites) {
            String kind = site.kind().equals(Pins.SPLIT) ? "const-string" : site.kind();
            after.merge(String.join("\u0000", site.dex(), kind, site.after()), 1, Integer::sum);
        }
        Records.Placement placement = Records.check(routing);
        erased(ledger, placement);
        Pre.supplement(input, values).forEach((key, delta) -> after.merge(key, delta, Integer::sum));
        TreeMap<String, int[]> expected = new TreeMap<>();
        List<String[]> order = new ArrayList<>();
        for (String dex : Pins.DEX) {
            for (String kind : Pins.KINDS) {
                for (String value : values) {
                    String key = String.join("\u0000", dex, kind, value);
                    expected.put(key, new int[] {before.getOrDefault(key, 0), after.getOrDefault(key, 0)});
                    order.add(new String[] {dex, kind, value});
                }
            }
        }
        for (String key : before.keySet()) if (!expected.containsKey(key)) throw new Ledger.Invalid("counts", "scanned value outside the domain");
        if (ledger.counts.size() != expected.size()) {
            for (Ledger.Count count : ledger.counts) {
                if (!expected.containsKey(count.key())) throw new Ledger.Invalid("counts", "row outside the domain " + count.dex() + " " + count.kind() + " " + count.value());
            }
            throw new Ledger.Invalid("counts", "expected " + expected.size() + " rows, ledger has " + ledger.counts.size());
        }
        for (Ledger.Count count : ledger.counts) {
            int[] want = expected.get(count.key());
            String where = count.dex() + " " + count.kind() + " " + count.value();
            if (want == null) throw new Ledger.Invalid("counts", "row outside the domain " + where);
            if (want[0] != count.before()) throw new Ledger.Invalid("counts", where + " before " + count.before() + " expected " + want[0]);
            if (want[1] != count.after()) throw new Ledger.Invalid("counts", where + " after " + count.after() + " expected " + want[1]);
        }

        Map<String, String> sections = sections(routing);
        int anchors = routing(ledger, scanned, sections);
        Records.fingerprints(routing);
        int cited = Records.anchors(input, routing);
        for (Ledger.Site site : splits) {
            Split.verify(input, site, sections.get(site.evidence().substring("routing.md#".length())));
            renames++;
        }
        return new Summary(ledger.sites.size(), renames, observations, ledger.counts.size(), values.size(), anchors, 0, 0, cited);
    }

    /**
     * No ledger row inside an erased slice of a frozen map, except the one nominal A2 row: `com.google` rename at
     * LoginActivity.onCreate insn/1 with the fixed reason and the login-off anchor.
     */
    private static void erased(Ledger ledger, Records.Placement placement) {
        int nominal = 0;
        for (Ledger.Site site : ledger.sites) {
            for (Pre.Slice slice : Pre.ERASED) {
                Pre.Target t = slice.target();
                if (!site.dex().equals(t.dex()) || !site.cls().equals(t.cls()) || !site.member().equals(t.member())) continue;
                if (!site.locator().startsWith("insn/")) continue;
                int i = Integer.parseInt(site.locator().substring(5).split("/")[0]);
                if (i < slice.from() || i >= slice.to()) continue;
                String where = describe(site.dex(), site.cls(), site.member(), site.kind(), site.locator());
                boolean a2 = t == Pre.A2 && site.locator().equals(Pre.A2_LOCATOR) && site.kind().equals("const-string") && site.before().equals("com.google")
                        && site.after().equals(Pins.BASE) && site.decision().equals("rename") && site.reason().equals(Pre.A2_REASON)
                        && site.evidence().equals("routing.md#" + placement.loginOff());
                if (!a2) throw new Ledger.Invalid("erased", "row inside an erased slice is not the nominal A2 row " + where);
                nominal++;
            }
        }
        if (nominal != 1) throw new Ledger.Invalid("erased", "expected the one nominal A2 row, found " + nominal);
    }

    /**
     * The split rows: exactly the pinned one, a rename to the domain target, ordinal 0, and its source site a kept
     * const-string row of the same literal at insn/M. Admissibility on the input is checked by {@link Split}.
     */
    private static void split(Domain domain, List<Ledger.Site> splits, Map<String, Ledger.Site> rows) {
        if (splits.size() != 1) throw new Ledger.Invalid("split", "expected exactly one split row, ledger has " + splits.size());
        Ledger.Site site = splits.get(0);
        String where = describe(site.dex(), site.cls(), site.member(), site.kind(), site.locator());
        if (!List.of(site.dex(), site.cls(), site.member(), site.locator(), site.before(), site.after()).equals(Pins.SPLIT_ROW)) throw new Ledger.Invalid("split", "not the pinned split row " + where);
        if (site.ordinal() != 0) throw new Ledger.Invalid("split", "ordinal is not 0 " + where);
        if (!site.after().equals(domain.target(site.before()))) throw new Ledger.Invalid("split", "after is not the domain target " + where);
        int m = Split.Locator.of(site.locator()).m();
        Ledger.Site source = rows.get(Ledger.key(site.dex(), site.cls(), site.member(), "const-string", "insn/" + m));
        if (source == null) source = rows.get(Ledger.key(site.dex(), site.cls(), site.member(), "const-string/jumbo", "insn/" + m));
        if (source == null || !source.decision().equals("keep") || !source.before().equals(site.before())) throw new Ledger.Invalid("split", "source insn/" + m + " is not a kept row of the literal " + where);
    }

    /** The value an observation takes after the reviewed physical substitutions and the application ID change. */
    private static String derived(Scan.Found f, Map<String, Ledger.Site> rows) {
        StringBuilder out = new StringBuilder();
        for (Scan.Part part : f.parts()) {
            if (part.source().equals(Scan.Part.PACKAGE) || part.source().equals(Scan.Part.DEFAULT)) {
                out.append(Pins.PACKAGE);
                continue;
            }
            Ledger.Site physical = physicalAt(f, part, rows);
            out.append(physical == null ? part.value() : physical.after());
        }
        return out.toString();
    }

    private static Ledger.Site physicalAt(Scan.Found f, Scan.Part part, Map<String, Ledger.Site> rows) {
        String cls = f.cls();
        String member = f.member();
        String locator = part.locator();
        int followed = locator.indexOf('>');
        if (followed >= 0) {
            // A part appended by a followed callee (rule 1): `insn/N>Lcls;->member/insn/K`.
            String callee = locator.substring(followed + 1);
            int arrow = callee.indexOf("->");
            int slash = callee.lastIndexOf("/insn/");
            cls = callee.substring(0, arrow);
            member = callee.substring(arrow + 2, slash);
            locator = callee.substring(slash + 1);
        }
        for (String kind : List.of("const-string", "const-string/jumbo")) {
            Ledger.Site site = rows.get(Ledger.key(f.dex(), cls, member, kind, locator));
            if (site != null) return site;
        }
        return null;
    }

    /** Each anchor once; each row's anchor section lists the row and, for an observation, its contributing parts. */
    private static Map<String, String> sections(String routing) {
        Map<String, String> sections = new HashMap<>();
        Matcher matcher = ANCHOR.matcher(routing);
        List<int[]> spans = new ArrayList<>();
        List<String> ids = new ArrayList<>();
        while (matcher.find()) {
            ids.add(matcher.group(1));
            spans.add(new int[] {matcher.start(), matcher.end()});
        }
        for (int i = 0; i < ids.size(); i++) {
            int end = i + 1 < ids.size() ? spans.get(i + 1)[0] : routing.length();
            if (sections.put(ids.get(i), routing.substring(spans.get(i)[1], end)) != null) throw new Ledger.Invalid("routing", "duplicate anchor " + ids.get(i));
        }
        return sections;
    }

    private static int routing(Ledger ledger, Map<String, Scan.Found> scanned, Map<String, String> sections) {
        for (Ledger.Site site : ledger.sites) {
            String id = site.evidence().substring("routing.md#".length());
            String section = sections.get(id);
            String where = describe(site.dex(), site.cls(), site.member(), site.kind(), site.locator());
            if (section == null) throw new Ledger.Invalid("routing", "unresolved anchor " + id + " for " + where);
            if (!section.contains(listing(site.dex(), site.cls(), site.member(), site.kind(), site.locator()))) {
                throw new Ledger.Invalid("routing", "anchor " + id + " does not list " + where);
            }
            if (!Pins.PHYSICAL.contains(site.kind()) && !site.kind().equals(Pins.SPLIT)) {
                for (Scan.Part part : scanned.get(site.key()).parts()) {
                    String text = (part.source().equals(Scan.Part.PACKAGE) ? "package@" : part.source().equals(Scan.Part.DEFAULT) ? "default@" : "const@") + part.locator();
                    if (!section.contains("`" + text + "`")) throw new Ledger.Invalid("routing", "anchor " + id + " does not list part " + text + " of " + where);
                }
            }
        }
        return sections.size();
    }

    /** How routing.md lists one row: its key in one code span. */
    static String listing(String dex, String cls, String member, String kind, String locator) {
        return "`" + String.join(" ", dex, cls, member, kind, locator) + "`";
    }

    private static String describe(String dex, String cls, String member, String kind, String locator) {
        return String.join(" ", dex, cls, member, kind, locator);
    }
}
