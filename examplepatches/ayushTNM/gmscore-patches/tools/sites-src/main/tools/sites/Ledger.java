package tools.sites;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

/** Ledger v1 (`inventory/sites.json`): its exact shape, parsed and validated without reference to the APK. */
final class Ledger {
    /** A ledger rule the file breaks. `area` names the rule family, `detail` the first offending item. */
    static final class Invalid extends RuntimeException {
        final String area;

        Invalid(String area, String detail) {
            super(area + ": " + detail);
            this.area = area;
        }
    }

    record Site(String dex, String cls, String member, String kind, int ordinal, String locator, String before, String after, String decision, String reason, String launch, String evidence) {
        String key() {
            return Ledger.key(dex, cls, member, kind, locator);
        }

        String group() {
            return String.join("\u0000", dex, cls, member, kind, before);
        }
    }

    record Count(String dex, String kind, String value, int before, int after) {
        String key() {
            return String.join("\u0000", dex, kind, value);
        }
    }

    static final List<String> ROOT_KEYS = List.of("schema", "inputSha256", "sites", "counts");
    static final List<String> SITE_KEYS = List.of("dex", "class", "member", "kind", "ordinal", "locator", "before", "after", "decision", "reason", "launch", "evidence");
    static final List<String> COUNT_KEYS = List.of("dex", "kind", "value", "before", "after");

    static final Pattern SHA256 = Pattern.compile("[0-9a-f]{64}");
    static final Pattern EVIDENCE = Pattern.compile("routing\\.md#r[0-9]{3}");
    static final Pattern CLASS = Pattern.compile("L[^;\\s]+;");
    static final Pattern METHOD = Pattern.compile("[^(:\\s]+\\([^)\\s]*\\)[^\\s]+");
    static final Pattern FIELD = Pattern.compile("[^(:\\s]+:[^\\s]+");
    static final Pattern INSN = Pattern.compile("insn/[0-9]+");
    static final Pattern SPLIT = Pattern.compile("insn/([0-9]+)/from/([0-9]+)");
    static final Pattern OBSERVATION = Pattern.compile("insn/[0-9]+(/[0-9]+)?");
    static final Pattern CALL_SITE = Pattern.compile("insn/[0-9]+/arg/[0-9]+(/[^/]+)*");
    static final Pattern ANNOTATION = Pattern.compile("annotation/(class|field|method|param:[0-9]+)/[^/]+(/[^/]+)+");

    static final Comparator<String[]> KEY_ORDER = (a, b) -> {
        for (int i = 0; i < a.length; i++) {
            int c = a[i].compareTo(b[i]);
            if (c != 0) return c;
        }
        return 0;
    };

    final String inputSha256;
    final List<Site> sites;
    final List<Count> counts;

    private Ledger(String inputSha256, List<Site> sites, List<Count> counts) {
        this.inputSha256 = inputSha256;
        this.sites = List.copyOf(sites);
        this.counts = List.copyOf(counts);
    }

    static String key(String dex, String cls, String member, String kind, String locator) {
        return String.join("\u0000", dex, cls, member, kind, locator);
    }

    /** JSON Pointer escaping of one locator path component. */
    static String escape(String component) {
        return component.replace("~", "~0").replace("/", "~1");
    }

    /** Parses and validates the shape, sort order, uniqueness and ordinals of [bytes]. */
    static Ledger parse(byte[] bytes) {
        Object root = Json.parse(bytes);
        Map<String, Object> object = object(root, ROOT_KEYS, "root");
        if (!Long.valueOf(1).equals(object.get("schema"))) throw new Invalid("root", "schema is not 1");
        String sha = string(object.get("inputSha256"), "root", "inputSha256");
        if (!SHA256.matcher(sha).matches()) throw new Invalid("root", "inputSha256 is not 64 lowercase hex");

        List<Site> sites = new ArrayList<>();
        for (Object item : list(object.get("sites"), "sites")) sites.add(site(item));
        List<Count> counts = new ArrayList<>();
        for (Object item : list(object.get("counts"), "counts")) counts.add(count(item));

        Set<String> keys = new HashSet<>();
        for (int i = 0; i < sites.size(); i++) {
            Site site = sites.get(i);
            if (!keys.add(site.key())) throw new Invalid("sites", "duplicate key at index " + i);
            if (i > 0 && KEY_ORDER.compare(tuple(sites.get(i - 1)), tuple(site)) >= 0) throw new Invalid("sites", "not sorted at index " + i);
        }
        Map<String, TreeSet<Integer>> ordinals = new HashMap<>();
        for (Site site : sites) {
            if (!ordinals.computeIfAbsent(site.group(), g -> new TreeSet<>()).add(site.ordinal)) throw new Invalid("sites", "duplicate ordinal " + site.key());
        }
        for (TreeSet<Integer> group : ordinals.values()) {
            if (group.first() != 0 || group.last() != group.size() - 1) throw new Invalid("sites", "ordinals not contiguous from 0");
        }
        for (int i = 0; i < counts.size(); i++) {
            if (i > 0) {
                Count a = counts.get(i - 1);
                Count b = counts.get(i);
                if (KEY_ORDER.compare(new String[] {a.dex, a.kind, a.value}, new String[] {b.dex, b.kind, b.value}) >= 0) throw new Invalid("counts", "not sorted or not unique at index " + i);
            }
        }
        return new Ledger(sha, sites, counts);
    }

    static String[] tuple(Site site) {
        return new String[] {site.dex, site.cls, site.member, site.kind, site.locator};
    }

    private static Site site(Object item) {
        Map<String, Object> o = object(item, SITE_KEYS, "sites");
        String dex = string(o.get("dex"), "sites", "dex");
        String cls = string(o.get("class"), "sites", "class");
        String member = string(o.get("member"), "sites", "member");
        String kind = string(o.get("kind"), "sites", "kind");
        int ordinal = integer(o.get("ordinal"), "sites", "ordinal");
        String locator = string(o.get("locator"), "sites", "locator");
        String before = string(o.get("before"), "sites", "before");
        String after = string(o.get("after"), "sites", "after");
        String decision = string(o.get("decision"), "sites", "decision");
        String reason = string(o.get("reason"), "sites", "reason");
        String launch = string(o.get("launch"), "sites", "launch");
        String evidence = string(o.get("evidence"), "sites", "evidence");
        String where = dex + " " + cls + " " + member + " " + locator;
        if (!Pins.DEX.contains(dex)) throw new Invalid("sites", "unknown dex " + where);
        if (!Pins.KINDS.contains(kind) && !kind.equals(Pins.SPLIT)) throw new Invalid("sites", "unknown kind " + where);
        if (!CLASS.matcher(cls).matches()) throw new Invalid("sites", "bad class " + where);
        boolean memberOk =
                switch (kind) {
                    case "static-value" -> FIELD.matcher(member).matches();
                    case "annotation" -> member.equals("<class>") || FIELD.matcher(member).matches() || METHOD.matcher(member).matches();
                    default -> METHOD.matcher(member).matches();
                };
        if (!memberOk) throw new Invalid("sites", "bad member " + where);
        boolean locatorOk =
                switch (kind) {
                    case "const-string", "const-string/jumbo" -> INSN.matcher(locator).matches();
                    case Pins.SPLIT -> SPLIT.matcher(locator).matches();
                    case "constructed", "reflection" -> OBSERVATION.matcher(locator).matches();
                    case "static-value" -> locator.equals("field") || locator.matches("field(/[0-9]+)+");
                    case "call-site" -> CALL_SITE.matcher(locator).matches();
                    default -> ANNOTATION.matcher(locator).matches();
                };
        if (!locatorOk) throw new Invalid("sites", "bad locator " + where);
        if (!decision.equals("keep") && !decision.equals("rename")) throw new Invalid("sites", "unknown decision " + where);
        if (decision.equals("keep") != before.equals(after)) throw new Invalid("sites", "decision keep iff before equals after " + where);
        if (kind.equals(Pins.SPLIT) && !decision.equals("rename")) throw new Invalid("sites", "split row is not a rename " + where);
        if (!Pins.LAUNCH.contains(launch)) throw new Invalid("sites", "unknown launch " + where);
        if (!EVIDENCE.matcher(evidence).matches()) throw new Invalid("sites", "bad evidence " + where);
        return new Site(dex, cls, member, kind, ordinal, locator, before, after, decision, reason, launch, evidence);
    }

    private static Count count(Object item) {
        Map<String, Object> o = object(item, COUNT_KEYS, "counts");
        String dex = string(o.get("dex"), "counts", "dex");
        String kind = string(o.get("kind"), "counts", "kind");
        String value = string(o.get("value"), "counts", "value");
        int before = integer(o.get("before"), "counts", "before");
        int after = integer(o.get("after"), "counts", "after");
        if (!Pins.DEX.contains(dex) || !Pins.KINDS.contains(kind)) throw new Invalid("counts", "unknown dex or kind");
        return new Count(dex, kind, value, before, after);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> object(Object item, List<String> keys, String area) {
        if (!(item instanceof Map<?, ?> map)) throw new Invalid(area, "not an object");
        if (!map.keySet().equals(new HashSet<>(keys))) throw new Invalid(area, "keys differ from " + keys);
        return (Map<String, Object>) map;
    }

    @SuppressWarnings("unchecked")
    private static List<Object> list(Object item, String area) {
        if (!(item instanceof List<?> list)) throw new Invalid(area, "not an array");
        return (List<Object>) list;
    }

    private static String string(Object item, String area, String field) {
        if (!(item instanceof String s) || s.isEmpty()) throw new Invalid(area, field + " is not a nonempty string");
        return s;
    }

    private static int integer(Object item, String area, String field) {
        if (!(item instanceof Long l) || l < 0 || l > Integer.MAX_VALUE) throw new Invalid(area, field + " is not a nonnegative integer");
        return l.intValue();
    }
}
