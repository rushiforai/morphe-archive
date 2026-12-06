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
    public static final int MAX = 200;
    /** Shorter patterns match too much ("A", "SA"); the person can still type a longer one. */
    public static final int MIN_PATTERN = 3;

    private PayeeRules() {
    }

    public static final class Rule {
        public final String pattern;
        public final String payee;

        public Rule(String pattern, String payee) {
            this.pattern = pattern;
            this.payee = payee;
        }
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

    /** The longest matching pattern wins, so a specific rule beats a general one. Null = no rule. */
    public static Rule find(String bankName, List<Rule> rules) {
        String name = normalize(bankName);
        if (name.isEmpty()) return null;
        Rule best = null;
        for (Rule r : rules) {
            String p = normalize(r.pattern);
            if (p.length() < MIN_PATTERN || !name.contains(p)) continue;
            if (best == null || p.length() > normalize(best.pattern).length()) best = r;
        }
        return best;
    }

    /** Adds or replaces the rule with the same (normalized) pattern; newest first, capped at MAX. */
    public static List<Rule> put(List<Rule> rules, String pattern, String payee) {
        List<Rule> out = new ArrayList<>();
        out.add(new Rule(pattern.trim(), payee.trim()));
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
            items.add(m);
        }
        return EnableBankingCore.Json.write(items);
    }

    /** Malformed storage is dropped as a whole, never partially trusted. */
    public static List<Rule> decode(String text) {
        List<Rule> out = new ArrayList<>();
        if (text == null || text.isEmpty()) return out;
        try {
            Object parsed = EnableBankingCore.Json.parse(text);
            if (!(parsed instanceof List)) return out;
            Set<String> seen = new HashSet<>();
            for (Object item : (List<?>) parsed) {
                if (!(item instanceof Map)) return new ArrayList<>();
                Map<?, ?> m = (Map<?, ?>) item;
                Object pattern = m.get("pattern");
                Object payee = m.get("payee");
                if (!(pattern instanceof String) || !(payee instanceof String) || !valid((String) pattern, (String) payee)
                    || !seen.add(normalize((String) pattern))) {
                    return new ArrayList<>();
                }
                out.add(new Rule((String) pattern, (String) payee));
            }
        } catch (Exception malformed) {
            return new ArrayList<>();
        }
        return out;
    }
}
