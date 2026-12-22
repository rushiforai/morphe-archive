package app.gboardnet.extension;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

/**
 * Turns an allowlist (one rule per line, '#' starts a comment) plus the things that were blocked
 * before into checkbox rows, and applies ticks back to the allowlist text. Plain Java, no Android.
 */
final class AccessList {
    private AccessList() {
    }

    static final class Item {
        final String rule;
        final boolean allowed;

        Item(String rule, boolean allowed) {
            this.rule = rule;
            this.allowed = allowed;
        }
    }

    /** Whether an existing rule (such as a wildcard) already allows a blocked entry. */
    interface Matcher {
        boolean allows(String entry);
    }

    /** Ticked rows for every rule, then unticked rows for blocked entries no rule covers (newest first). */
    static List<Item> items(String text, Collection<String> blocked, Matcher matcher) {
        List<Item> items = new ArrayList<>();
        List<String> listed = new ArrayList<>();
        for (String line : text.split("\n")) {
            String rule = ruleOf(line);
            if (rule.isEmpty() || containsRule(listed, rule)) continue;
            listed.add(rule);
            items.add(new Item(rule, true));
        }
        List<String> newestFirst = new ArrayList<>(blocked);
        java.util.Collections.reverse(newestFirst);
        for (String entry : newestFirst) {
            String rule = ruleOf(entry);
            if (rule.isEmpty() || containsRule(listed, rule) || matcher.allows(rule)) continue;
            listed.add(rule);
            items.add(new Item(rule, false));
        }
        return items;
    }

    static String add(String text, String rule) {
        for (String line : text.split("\n")) {
            if (same(ruleOf(line), rule)) return text;
        }
        return text.isEmpty() || text.endsWith("\n") ? text + rule : text + "\n" + rule;
    }

    /** Removes every line for the rule; comments and other lines are kept. */
    static String remove(String text, String rule) {
        StringBuilder out = new StringBuilder();
        for (String line : text.split("\n")) {
            if (same(ruleOf(line), rule)) continue;
            if (out.length() > 0) out.append('\n');
            out.append(line);
        }
        return out.toString();
    }

    static String ruleOf(String line) {
        int hash = line.indexOf('#');
        return (hash >= 0 ? line.substring(0, hash) : line).trim();
    }

    private static boolean containsRule(List<String> rules, String rule) {
        for (String r : rules) if (same(r, rule)) return true;
        return false;
    }

    private static boolean same(String a, String b) {
        return a.toLowerCase(Locale.ROOT).equals(b.toLowerCase(Locale.ROOT));
    }
}
