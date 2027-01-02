package org.classicbudget.patch;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Local rules "name from the bank contains X → my payee Y" for the bank import.
 * Pure Java (host contracts). The Android budget database has no YNAB 4 rename conditions
 * (payeeTable holds only name/active), so the rules live in the add-on's own preferences.
 */
public final class PayeeRules {
    /** As many as a settings file may bring (PlusSettingsBackup). */
    public static final int MAX = 500;
    /** Shorter patterns match too much ("A", "SA"); the person can still type a longer one. */
    public static final int MIN_PATTERN = 3;

    private PayeeRules() {
    }

    public static final class Rule {
        public final String pattern;
        public final String payee;
        /** Only for payments from this budget account (GUID); null = every account (the default, 12.12). */
        public final String account;

        public Rule(String pattern, String payee) {
            this(pattern, payee, null);
        }

        public Rule(String pattern, String payee, String account) {
            this.pattern = pattern;
            this.payee = payee;
            this.account = account == null || account.trim().isEmpty() ? null : account.trim();
        }

        /** True when the rule may rename a payment from this account (unknown account: only rules for every account). */
        public boolean appliesTo(String accountGuid) {
            return account == null || account.equals(accountGuid);
        }
    }

    /** A rule may name a budget account instead of a payee: "Transfer : Revolut" makes the entry a transfer. */
    public static final String TRANSFER = "Transfer : ";

    /** The account a transfer rule names, or null for an ordinary payee. */
    public static String transferAccount(String payee) {
        if (payee == null) return null;
        String p = payee.trim();
        if (!p.toLowerCase(Locale.ROOT).startsWith("transfer :")) return null;
        String name = p.substring("transfer :".length()).trim();
        return name.isEmpty() ? null : name;
    }

    /** Case, Polish letters and spacing do not matter: "Filia-Mołdawska" matches "3111 FILIA-MOLDAWSKA". */
    public static String normalize(String text) {
        if (text == null) return "";
        String lower = text.toLowerCase(Locale.ROOT).replace('ł', 'l');
        String plain = Normalizer.normalize(lower, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        return plain.replaceAll("\\s+", " ").trim();
    }

    public static boolean valid(String pattern, String payee) {
        return normalize(pattern).length() >= MIN_PATTERN && payee != null && !payee.trim().isEmpty() && payee.trim().length() <= 240;
    }

    /**
     * A suggested pattern for a name read from a notification or the bank: the name without the company form,
     * the address and store numbers, which change between shops of the same chain
     * ("MOBILE-TRAFFIC-DATA SP. Z O. O. UL. DRUŻBICKIEGO 11" → "MOBILE-TRAFFIC-DATA", "BIEDRONKA 1234 WARSZAWA" →
     * "BIEDRONKA", "JMP S.A. BIEDRONKA 3415" → "BIEDRONKA"). The person can still edit it; a too short result falls
     * back to the whole name.
     */
    public static String suggest(String name) {
        if (name == null) return "";
        String whole = name.replaceAll("\\s+", " ").trim();
        // An owner company before the shop name ("JMP S.A. BIEDRONKA 3415"): the shop name is what stays the same.
        java.util.regex.Matcher owner = java.util.regex.Pattern.compile(
            "(?iu)^[^\\d,]{2,30}?\\s(sp\\.?\\s*z\\s*o\\.?\\s*o\\.?|sp\\.\\s*k\\.?|sp\\.\\s*j\\.?|s\\.\\s*a\\.?)\\s+(?!ul\\.|al\\.)(?=\\p{L}{3,}(\\s|$))").matcher(whole);
        if (owner.find()) {
            String shop = suggest(whole.substring(owner.end()));
            if (normalize(shop).length() >= MIN_PATTERN) return shop;
        }
        // A store number glued to the name ("Biedronka11" → "Biedronka"): the chain name is what stays the same.
        java.util.regex.Matcher glued = java.util.regex.Pattern.compile("(?u)^(\\p{L}{3,})\\d+(\\s|$)").matcher(whole);
        String cut = whole;
        java.util.regex.Matcher end = java.util.regex.Pattern.compile(
            "(?iu)(\\s+|,|^)(sp\\.?\\s*z\\s*o\\.?\\s*o\\.?|sp\\.\\s*k\\.?|sp\\.\\s*j\\.?|s\\.\\s*a\\.?(\\s|$)|spółka|sklep nr|ul\\.|al\\.|\\S*\\d)").matcher(whole);
        if (glued.find()) cut = glued.group(1);
        else if (end.find() && end.start() > 0) cut = whole.substring(0, end.start());
        cut = cut.replaceAll("[\\s,.;:/*-]+$", "").trim();
        if (cut.length() > 40) cut = cut.substring(0, 40).trim();
        return normalize(cut).length() >= MIN_PATTERN ? cut : whole;
    }

    /** The longest matching pattern wins, so a specific rule beats a general one. Null = no rule. */
    public static Rule find(String bankName, List<Rule> rules) {
        return find(bankName, rules, null, false);
    }

    /**
     * The rule for a payment from this account: rules limited to another account are skipped
     * ("Revolut" → transfer only for payments from PKO, while the Revolut fee paid from Revolut keeps its name).
     */
    public static Rule find(String bankName, List<Rule> rules, String accountGuid) {
        return find(bankName, rules, accountGuid, true);
    }

    private static Rule find(String bankName, List<Rule> rules, String accountGuid, boolean scoped) {
        String name = normalize(bankName);
        if (name.isEmpty()) return null;
        Rule best = null;
        for (Rule r : rules) {
            String p = normalize(r.pattern);
            if (p.length() < MIN_PATTERN || !name.contains(p) || scoped && !r.appliesTo(accountGuid)) continue;
            if (best == null || p.length() > normalize(best.pattern).length()) best = r;
        }
        return best;
    }

    /** Adds or replaces the rule with the same (normalized) pattern; newest first, capped at MAX. Keeps its account. */
    public static List<Rule> put(List<Rule> rules, String pattern, String payee) {
        String key = normalize(pattern), account = null;
        for (Rule r : rules) if (normalize(r.pattern).equals(key)) account = r.account;
        return put(rules, pattern, payee, account);
    }

    public static List<Rule> put(List<Rule> rules, String pattern, String payee, String account) {
        List<Rule> out = new ArrayList<>();
        out.add(new Rule(pattern.trim(), payee.trim(), account));
        String key = normalize(pattern);
        for (Rule r : rules) {
            if (!normalize(r.pattern).equals(key) && out.size() < MAX) out.add(r);
        }
        return out;
    }

    public static List<Rule> remove(List<Rule> rules, String pattern) {
        List<Rule> out = new ArrayList<>();
        String key = normalize(pattern);
        for (Rule r : rules) if (!normalize(r.pattern).equals(key)) out.add(r);
        return out;
    }

    public static String encode(List<Rule> rules) {
        List<Object> items = new ArrayList<>();
        for (Rule r : rules) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("pattern", r.pattern);
            m.put("payee", r.payee);
            if (r.account != null) m.put("account", r.account);
            items.add(m);
        }
        return EnableBankingCore.Json.write(items);
    }

    /** A rule that is not valid (or repeats another) is left out; the others stay. An import refuses such a file. */
    public static List<Rule> decode(String text) {
        List<Rule> out = new ArrayList<>();
        if (text == null || text.isEmpty()) return out;
        try {
            Object parsed = EnableBankingCore.Json.parse(text);
            if (!(parsed instanceof List)) return out;
            Set<String> seen = new HashSet<>();
            for (Object item : (List<?>) parsed) {
                if (!(item instanceof Map)) continue;
                Map<?, ?> m = (Map<?, ?>) item;
                Object pattern = m.get("pattern");
                Object payee = m.get("payee");
                if (!(pattern instanceof String) || !(payee instanceof String) || !valid((String) pattern, (String) payee)
                    || !seen.add(normalize((String) pattern))) {
                    continue;
                }
                Object account = m.get("account");
                out.add(new Rule((String) pattern, (String) payee, account instanceof String ? (String) account : null));
            }
        } catch (Exception malformed) {
            return new ArrayList<>();
        }
        return out;
    }
}
