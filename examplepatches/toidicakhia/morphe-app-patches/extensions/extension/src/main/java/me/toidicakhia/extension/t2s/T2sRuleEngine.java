package me.toidicakhia.extension.t2s;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Runtime support for the T2S "Fix text rule conflicts" patch.
 *
 * <p>T2S stores user-defined text processors in the order they are listed in
 * the database and applies them one after another, each rule matching the
 * output of the previous one. Overlapping rules therefore depend on list
 * order, and an earlier replacement can be rewritten again by a later rule.
 * This engine replaces the custom-rule pass with a deterministic single-pass
 * application:</p>
 *
 * <ul>
 *   <li>every enabled rule matches the original text of the segment;</li>
 *   <li>the most specific match wins globally: a longer match beats a shorter
 *       one even when the shorter one starts earlier, and on equal spans a
 *       literal rule beats a regex rule (remaining ties keep the earlier
 *       rule, matching the stock first-rule-wins behaviour for duplicate
 *       patterns);</li>
 *   <li>selected matches are non-overlapping and replacements are never
 *       scanned again, so replacements cannot cascade into other rules.</li>
 * </ul>
 *
 * <p>The patched container dispatcher hands over the rule container
 * (T2S's custom-rule list holder) and the mutable text object. Everything is
 * accessed through reflection so this extension stays free of compile-time
 * references to the obfuscated app classes, while the text index map is
 * maintained exactly like {@code ka4.d(String, Pattern)} does so sentence
 * position tracking keeps working.</p>
 *
 * <p>The same matching code powers {@link #detectConflicts(List)} and
 * {@link #previewReport(List, String)}, which the patch surfaces in the rule
 * list screen (conflict warning) and the rule edit test area (preview of
 * original text, matches, conflicts and final text).</p>
 */
public final class T2sRuleEngine {

    private static final ConcurrentHashMap<Class<?>, RuleAccess> RULE_ACCESS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, TextAccess> TEXT_ACCESS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, Field> LIST_FIELDS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, Method> FORWARD_METHODS = new ConcurrentHashMap<>();

    private static final int MAX_REPORTED_CONFLICTS = 20;

    /**
     * Specificity order: longer matches first, then literal rules over regex
     * rules on the same span, then the earlier rule in the list (stock
     * first-rule-wins for duplicate patterns), then the earlier start.
     */
    private static final Comparator<Candidate> CANDIDATE_ORDER = new Comparator<Candidate>() {
        @Override
        public int compare(Candidate left, Candidate right) {
            int leftLength = left.end - left.start;
            int rightLength = right.end - right.start;
            if (leftLength != rightLength) {
                return leftLength > rightLength ? -1 : 1;
            }
            if (left.literal != right.literal) {
                return left.literal ? -1 : 1;
            }
            if (left.order != right.order) {
                return left.order < right.order ? -1 : 1;
            }
            if (left.start != right.start) {
                return left.start < right.start ? -1 : 1;
            }
            return 0;
        }
    };

    private T2sRuleEngine() {
    }

    /**
     * Immutable snapshot of a custom rule, as read from the live rule list or
     * the rule editor. Used by conflict detection and preview report.
     */
    public static final class RuleSpec {
        public final long id;
        public final int order;
        public final String match;
        public final String replacement;
        public final boolean regex;
        public final boolean matchCase;
        public final boolean enabled;

        public RuleSpec(long id, int order, String match, String replacement,
                boolean regex, boolean matchCase, boolean enabled) {
            this.id = id;
            this.order = order;
            this.match = match == null ? "" : match;
            this.replacement = replacement == null ? "" : replacement;
            this.regex = regex;
            this.matchCase = matchCase;
            this.enabled = enabled;
        }
    }

    /**
     * Patched replacement for {@code sx5.l(ja4)}: resolve custom rules in one
     * pass, or keep the stock sequential dispatch for the built-in rule
     * containers.
     */
    public static void applyContainer(Object container, Object text) {
        if (container == null || text == null) {
            return;
        }
        List<?> rules;
        try {
            Field listField = listField(container.getClass());
            if (listField == null) {
                return;
            }
            rules = (List<?>) listField.get(container);
        } catch (Throwable ignored) {
            return;
        }
        if (rules == null || rules.isEmpty()) {
            return;
        }
        Object first = null;
        for (int i = 0; i < rules.size(); i++) {
            Object rule = rules.get(i);
            if (rule != null) {
                first = rule;
                break;
            }
        }
        if (first == null) {
            return;
        }
        RuleAccess firstAccess = ruleAccess(first.getClass());
        if (firstAccess.ruleLike) {
            applyCustomRules(rules, text, first, firstAccess);
        } else {
            forwardRules(rules, text);
        }
    }

    private static void applyCustomRules(List<?> rules, Object text, Object firstRule, RuleAccess firstAccess) {
        String source;
        try {
            source = text.toString();
        } catch (Throwable ignored) {
            return;
        }
        if (source == null || source.isEmpty()) {
            return;
        }
        TextAccess textAccess = textAccess(text.getClass());
        if (textAccess == null) {
            // Unknown text implementation: keep the stock sequential behaviour.
            forwardRules(rules, text);
            return;
        }

        Class<?> firstClass = firstRule.getClass();
        ArrayList<CompiledRule> compiled = new ArrayList<>();
        int order = 0;
        for (int i = 0, size = rules.size(); i < size; i++) {
            Object rule = rules.get(i);
            if (rule != null) {
                try {
                    RuleAccess access = rule.getClass() == firstClass ? firstAccess : ruleAccess(rule.getClass());
                    CompiledRule loaded = compileFromAccess(rule, access, order);
                    if (loaded != null) {
                        compiled.add(loaded);
                    }
                } catch (Throwable ignored) {
                    // Ignore malformed individual rules exactly like the stock pass.
                }
            }
            order++;
        }
        if (compiled.isEmpty()) {
            return;
        }
        Selection selection = select(collectCandidates(compiled, source));
        if (!selection.chosen.isEmpty()) {
            applyReplacements(text, source, selection.chosen, textAccess);
        }
    }

    private static CompiledRule compileFromAccess(Object rule, RuleAccess access, int order) throws Exception {
        if (access == null || !access.ruleLike) {
            return null;
        }
        Object data = access.ruleData.get(rule);
        if (data == null) {
            return null;
        }
        int flag = ((Number) access.flag.get(data)).intValue();
        if ((flag & 1) == 0) {
            return null;
        }
        Pattern pattern = (Pattern) access.pattern.get(rule);
        if (pattern == null) {
            return null;
        }
        String match = access.match.get(data) instanceof String ? (String) access.match.get(data) : "";
        String replacement = access.replace.get(data) instanceof String ? (String) access.replace.get(data) : "";
        long id = 0L;
        if (access.id != null) {
            Object value = access.id.get(data);
            if (value instanceof Number) {
                id = ((Number) value).longValue();
            }
        }
        boolean literal = (flag & 2) == 0;
        boolean matchCase = (flag & 4) != 0;
        return new CompiledRule(order, id, match, replacement, literal, matchCase, pattern);
    }

    private static CompiledRule compileSpec(RuleSpec spec, int order) {
        if (spec == null || !spec.enabled || spec.match.isEmpty()) {
            return null;
        }
        String patternText = spec.regex ? spec.match : Pattern.quote(spec.match);
        if (!spec.matchCase) {
            patternText = "(?i)" + patternText;
        }
        try {
            return new CompiledRule(order, spec.id, spec.match, spec.replacement,
                    !spec.regex, spec.matchCase, Pattern.compile(patternText));
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static ArrayList<Candidate> collectCandidates(List<CompiledRule> rules, String source) {
        ArrayList<Candidate> candidates = new ArrayList<>();
        for (int i = 0, size = rules.size(); i < size; i++) {
            CompiledRule rule = rules.get(i);
            if (rule == null || rule.pattern == null) {
                continue;
            }
            try {
                Matcher matcher = rule.pattern.matcher(source);
                while (matcher.find()) {
                    int start = matcher.start();
                    int end = matcher.end();
                    if (end > start) {
                        candidates.add(new Candidate(start, end, rule));
                    }
                }
            } catch (Throwable ignored) {
                // Ignore rules whose pattern fails at match time.
            }
        }
        return candidates;
    }

    private static Selection select(ArrayList<Candidate> candidates) {
        if (candidates.isEmpty()) {
            return new Selection(new ArrayList<Candidate>(), new ArrayList<Overlap>());
        }
        Collections.sort(candidates, CANDIDATE_ORDER);
        // Pick the most specific candidates first, skipping any that overlap an
        // already selected match, then emit the selection in text order.
        TreeMap<Integer, Candidate> selected = new TreeMap<>();
        ArrayList<Overlap> overlaps = new ArrayList<>();
        for (int i = 0, size = candidates.size(); i < size; i++) {
            Candidate candidate = candidates.get(i);
            Candidate hit = overlappingCandidate(selected, candidate.start, candidate.end);
            if (hit != null) {
                overlaps.add(new Overlap(hit, candidate));
                continue;
            }
            selected.put(candidate.start, candidate);
        }
        return new Selection(new ArrayList<>(selected.values()), overlaps);
    }

    private static void applyReplacements(Object text, String source, List<Candidate> chosen, TextAccess access) {
        try {
            StringBuilder builder = new StringBuilder(source);
            int finalLength = source.length();
            for (int i = 0, size = chosen.size(); i < size; i++) {
                Candidate candidate = chosen.get(i);
                finalLength += candidate.rule.replacement.length() - (candidate.end - candidate.start);
            }
            boolean unmapped = access.unmapped.getBoolean(text);
            int[] map = unmapped ? null : (int[]) access.map.get(text);
            if (map == null) {
                int length = Math.max(finalLength, source.length());
                map = new int[length];
                for (int i = 0; i < length; i++) {
                    map[i] = i;
                }
            } else if (map.length < finalLength) {
                map = Arrays.copyOf(map, finalLength);
            }
            int delta = 0;
            for (int i = 0, size = chosen.size(); i < size; i++) {
                Candidate candidate = chosen.get(i);
                int begin = candidate.start + delta;
                int end = candidate.end + delta;
                String replacement = candidate.rule.replacement;
                int removed = candidate.end - candidate.start;
                int inserted = replacement.length();
                int change = inserted - removed;
                int currentLength = builder.length();
                int needed = currentLength + change;
                if (needed > map.length) {
                    map = Arrays.copyOf(map, needed);
                }
                System.arraycopy(map, end, map, end + change, currentLength - end);
                for (int j = begin; j < begin + inserted; j++) {
                    map[j] = -1;
                }
                builder.replace(begin, end, replacement);
                delta += change;
            }
            access.stringBuilder.set(text, builder);
            access.usingOriginal.setBoolean(text, false);
            access.unmapped.setBoolean(text, false);
            access.map.set(text, map);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Reads custom rule objects (T2S {@code gg6} instances, or UI list items
     * wrapping one in a {@code c} field) into snapshots.
     */
    public static List<RuleSpec> specsFromRuleObjects(List<?> items) {
        ArrayList<RuleSpec> specs = new ArrayList<>();
        if (items == null) {
            return specs;
        }
        int order = 0;
        for (int i = 0, size = items.size(); i < size; i++) {
            Object item = items.get(i);
            Object rule = item;
            if (item != null) {
                try {
                    RuleAccess access = ruleAccess(item.getClass());
                    if (!access.ruleLike) {
                        Field inner = LIST_ITEM_FIELDS.get(item.getClass());
                        if (inner == null) {
                            inner = findField(item.getClass(), "c");
                            if (inner != null) {
                                inner.setAccessible(true);
                                LIST_ITEM_FIELDS.put(item.getClass(), inner);
                            }
                        }
                        if (inner != null) {
                            Object candidate = inner.get(item);
                            if (candidate != null && ruleAccess(candidate.getClass()).ruleLike) {
                                rule = candidate;
                            }
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
            if (rule != null) {
                try {
                    RuleAccess access = ruleAccess(rule.getClass());
                    if (access.ruleLike) {
                        Object data = access.ruleData.get(rule);
                        if (data != null) {
                            int flag = ((Number) access.flag.get(data)).intValue();
                            String match = access.match.get(data) instanceof String
                                    ? (String) access.match.get(data) : "";
                            String replacement = access.replace.get(data) instanceof String
                                    ? (String) access.replace.get(data) : "";
                            long id = 0L;
                            if (access.id != null) {
                                Object value = access.id.get(data);
                                if (value instanceof Number) {
                                    id = ((Number) value).longValue();
                                }
                            }
                            specs.add(new RuleSpec(id, order, match, replacement,
                                    (flag & 2) != 0, (flag & 4) != 0, (flag & 1) != 0));
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
            order++;
        }
        return specs;
    }

    /**
     * Static conflict report for a set of enabled rules: duplicate patterns,
     * literal rules overlapping each other, literal rules contained in a
     * regex pattern, and invalid regex patterns. Returned strings are
     * human-readable and de-duplicated.
     */
    public static List<String> detectConflicts(List<RuleSpec> specs) {
        ArrayList<String> conflicts = new ArrayList<>();
        if (specs == null || specs.isEmpty()) {
            return conflicts;
        }
        HashSet<String> seen = new HashSet<>();
        ArrayList<RuleSpec> active = new ArrayList<>();
        ArrayList<Pattern> patterns = new ArrayList<>();
        for (int i = 0, size = specs.size(); i < size; i++) {
            RuleSpec spec = specs.get(i);
            if (spec == null || !spec.enabled || spec.match.isEmpty()) {
                continue;
            }
            if (spec.regex) {
                try {
                    patterns.add(Pattern.compile(spec.matchCase ? spec.match : "(?i)" + spec.match));
                } catch (Throwable ignored) {
                    addConflict(conflicts, seen, "Invalid regex rule: " + quote(spec.match));
                    continue;
                }
            } else {
                patterns.add(null);
            }
            active.add(spec);
        }

        // Identical pattern + flags.
        HashMap<String, ArrayList<RuleSpec>> groups = new HashMap<>();
        for (int i = 0, size = active.size(); i < size; i++) {
            RuleSpec spec = active.get(i);
            String key = (spec.regex ? "1" : "0") + (spec.matchCase ? "1" : "0") + "|" + spec.match;
            ArrayList<RuleSpec> group = groups.get(key);
            if (group == null) {
                group = new ArrayList<>();
                groups.put(key, group);
            }
            group.add(spec);
        }
        for (Map.Entry<String, ArrayList<RuleSpec>> entry : groups.entrySet()) {
            ArrayList<RuleSpec> group = entry.getValue();
            if (group.size() < 2) {
                continue;
            }
            RuleSpec first = group.get(0);
            boolean differing = false;
            for (int i = 1, size = group.size(); i < size; i++) {
                RuleSpec other = group.get(i);
                if (!first.replacement.equals(other.replacement)) {
                    differing = true;
                    addConflict(conflicts, seen, "Rules " + quote(display(first))
                            + " and " + quote(display(other))
                            + " have the same pattern but different replacements");
                }
            }
            if (!differing) {
                addConflict(conflicts, seen, "Duplicate rule " + quote(display(first))
                        + " repeated " + group.size() + " times");
            }
        }

        // Literal rules that contain / overlap each other.
        for (int i = 0, size = active.size(); i < size; i++) {
            RuleSpec left = active.get(i);
            if (left.regex) {
                continue;
            }
            String leftText = left.matchCase ? left.match : left.match.toLowerCase();
            for (int j = i + 1; j < size; j++) {
                RuleSpec right = active.get(j);
                if (right.regex) {
                    continue;
                }
                String rightText = right.matchCase ? right.match : right.match.toLowerCase();
                boolean insensitive = !left.matchCase || !right.matchCase;
                String a = insensitive ? leftText.toLowerCase() : leftText;
                String b = insensitive ? rightText.toLowerCase() : rightText;
                if (a.equals(b)) {
                    continue;
                }
                if (a.length() < b.length() && b.contains(a)) {
                    addConflict(conflicts, seen, "Rule " + quote(display(left))
                            + " overlaps rule " + quote(display(right))
                            + " (one literal is inside the other)");
                } else if (b.length() < a.length() && a.contains(b)) {
                    addConflict(conflicts, seen, "Rule " + quote(display(right))
                            + " overlaps rule " + quote(display(left))
                            + " (one literal is inside the other)");
                }
            }
        }

        // Literal rules whose text appears inside a regex pattern.
        for (int i = 0, size = active.size(); i < size; i++) {
            RuleSpec literal = active.get(i);
            if (literal.regex) {
                continue;
            }
            String literalText = (literal.matchCase ? literal.match : literal.match.toLowerCase()).toLowerCase();
            if (literalText.isEmpty()) {
                continue;
            }
            for (int j = 0, count = active.size(); j < count; j++) {
                RuleSpec regex = active.get(j);
                if (!regex.regex) {
                    continue;
                }
                String patternText = (regex.matchCase ? regex.match : regex.match.toLowerCase()).toLowerCase();
                if (patternText.contains(literalText)) {
                    addConflict(conflicts, seen, "Rule " + quote(display(literal))
                            + " overlaps regex rule " + quote(display(regex)));
                }
            }
        }

        // Same regex pattern with different flags.
        HashMap<String, ArrayList<RuleSpec>> regexGroups = new HashMap<>();
        for (int i = 0, size = active.size(); i < size; i++) {
            RuleSpec spec = active.get(i);
            if (!spec.regex) {
                continue;
            }
            ArrayList<RuleSpec> group = regexGroups.get(spec.match);
            if (group == null) {
                group = new ArrayList<>();
                regexGroups.put(spec.match, group);
            }
            group.add(spec);
        }
        for (Map.Entry<String, ArrayList<RuleSpec>> entry : regexGroups.entrySet()) {
            ArrayList<RuleSpec> group = entry.getValue();
            if (group.size() < 2) {
                continue;
            }
            boolean flagsDiffer = false;
            for (int i = 1, size = group.size(); i < size; i++) {
                if (group.get(i).matchCase != group.get(0).matchCase) {
                    flagsDiffer = true;
                    break;
                }
            }
            if (flagsDiffer) {
                addConflict(conflicts, seen, "Regex rule " + quote("/" + group.get(0).match + "/")
                        + " is repeated with different Match case settings");
            }
        }
        return conflicts;
    }

    /**
     * Builds a preview report for the given snapshot rules and sample text:
     * original text, matched rules, detected conflicts (static and for this
     * sample) and the final processed text.
     */
    public static String previewReport(List<RuleSpec> specs, String source) {
        String original = source == null ? "" : source;
        ArrayList<CompiledRule> compiled = new ArrayList<>();
        if (specs != null) {
            int order = 0;
            for (int i = 0, size = specs.size(); i < size; i++) {
                RuleSpec spec = specs.get(i);
                if (spec == null) {
                    continue;
                }
                CompiledRule rule = compileSpec(spec, order);
                if (rule != null) {
                    compiled.add(rule);
                }
                order++;
            }
        }
        Selection selection = select(collectCandidates(compiled, original));
        String finalText = buildFinalText(original, selection.chosen);
        List<String> conflicts = detectConflicts(specs);

        StringBuilder report = new StringBuilder();
        report.append("Original:\n").append(original).append("\n\n");
        report.append("Matches: ").append(selection.chosen.size()).append('\n');
        for (int i = 0, size = selection.chosen.size(); i < size && i < 20; i++) {
            Candidate candidate = selection.chosen.get(i);
            report.append(i + 1).append(". ")
                    .append(clip(candidate.rule.match, 60)).append(" -> ")
                    .append(clip(candidate.rule.replacement, 60))
                    .append(" [").append(candidate.start).append('-').append(candidate.end).append("]\n");
        }
        if (selection.chosen.size() > 20) {
            report.append("... ").append(selection.chosen.size() - 20).append(" more matches\n");
        }
        report.append('\n');

        // Static conflicts are reported in full by the rule list warning; in
        // the preview only surface the ones involving a rule that matched this
        // sample, plus every overlap found on the sample itself.
        HashSet<String> matchedDisplays = new HashSet<>();
        for (int i = 0, size = selection.chosen.size(); i < size; i++) {
            matchedDisplays.add(display(selection.chosen.get(i)));
        }
        ArrayList<String> relevant = new ArrayList<>();
        for (int i = 0, size = conflicts.size(); i < size; i++) {
            String conflict = conflicts.get(i);
            for (String display : matchedDisplays) {
                if (conflict.contains(quote(display))) {
                    relevant.add(conflict);
                    break;
                }
            }
        }
        HashSet<String> added = new HashSet<>(relevant);
        for (int i = 0, size = selection.overlaps.size(); i < size; i++) {
            Overlap overlap = selection.overlaps.get(i);
            String message = "On this text: " + overlapLabel(overlap.winner, overlap.loser)
                    + " wins over " + overlapLabel(overlap.loser, overlap.winner)
                    + " at [" + overlap.loser.start + '-' + overlap.loser.end + "]";
            if (added.add(message)) {
                relevant.add(message);
            }
        }
        report.append("Conflicts: ").append(relevant.size());
        if (conflicts.size() > relevant.size()) {
            report.append(" involving this sample (").append(conflicts.size())
                    .append(" in all rules)");
        }
        report.append('\n');
        for (int i = 0, size = relevant.size(); i < size && i < MAX_REPORTED_CONFLICTS; i++) {
            report.append("- ").append(relevant.get(i)).append('\n');
        }
        if (relevant.size() > MAX_REPORTED_CONFLICTS) {
            report.append("- ... ").append(relevant.size() - MAX_REPORTED_CONFLICTS).append(" more conflicts\n");
        }
        report.append("\nFinal:\n").append(finalText);
        return report.toString();
    }

    private static String buildFinalText(String source, List<Candidate> chosen) {
        if (chosen.isEmpty()) {
            return source;
        }
        StringBuilder builder = new StringBuilder(source.length() + 32);
        int cursor = 0;
        for (int i = 0, size = chosen.size(); i < size; i++) {
            Candidate candidate = chosen.get(i);
            if (candidate.start > cursor) {
                builder.append(source, cursor, candidate.start);
            }
            builder.append(candidate.rule.replacement);
            cursor = candidate.end;
        }
        if (cursor < source.length()) {
            builder.append(source, cursor, source.length());
        }
        return builder.toString();
    }

    private static void addConflict(List<String> conflicts, HashSet<String> seen, String message) {
        if (seen.add(message)) {
            conflicts.add(message);
        }
    }

    private static String display(RuleSpec spec) {
        return spec.regex ? "/" + spec.match + "/" : spec.match;
    }

    private static String display(CompiledRule rule) {
        return rule.literal ? rule.match : "/" + rule.match + "/";
    }

    private static String display(Candidate candidate) {
        return display(candidate.rule);
    }

    /**
     * When both sides print the same pattern (for example two regex rules that
     * only differ in Match case), add the rule number so the conflict message
     * is still actionable.
     */
    private static String overlapLabel(Candidate candidate, Candidate other) {
        String display = display(candidate);
        String label = quote(display);
        if (display.equals(display(other))) {
            label += " (rule " + (candidate.rule.order + 1) + ")";
        }
        return label;
    }

    private static String quote(String text) {
        return "\"" + text + "\"";
    }

    private static String clip(String text, int limit) {
        String singleLine = text.replace('\n', ' ');
        return singleLine.length() <= limit ? singleLine : singleLine.substring(0, limit - 3) + "...";
    }

    private static void forwardRules(List<?> rules, Object text) {
        for (int i = 0, size = rules.size(); i < size; i++) {
            Object rule = rules.get(i);
            if (rule != null) {
                forwardRule(rule, text);
            }
        }
    }

    private static void forwardRule(Object rule, Object text) {
        Class<?> ruleClass = rule.getClass();
        Method method = FORWARD_METHODS.get(ruleClass);
        try {
            if (method == null) {
                Method[] candidates = ruleClass.getMethods();
                for (int i = 0; i < candidates.length; i++) {
                    Method candidate = candidates[i];
                    Class<?>[] parameters = candidate.getParameterTypes();
                    if ("l".equals(candidate.getName()) && parameters.length == 1
                            && parameters[0].isInstance(text)) {
                        method = candidate;
                        break;
                    }
                }
                if (method == null) {
                    return;
                }
                method.setAccessible(true);
                Method existing = FORWARD_METHODS.putIfAbsent(ruleClass, method);
                if (existing != null) {
                    method = existing;
                }
            }
            method.invoke(rule, text);
        } catch (Throwable ignored) {
        }
    }

    private static Field listField(Class<?> containerClass) {
        Field field = LIST_FIELDS.get(containerClass);
        if (field != null) {
            return field;
        }
        field = findField(containerClass, "D");
        if (field == null || !List.class.isAssignableFrom(field.getType())) {
            return null;
        }
        Field existing = LIST_FIELDS.putIfAbsent(containerClass, field);
        return existing != null ? existing : field;
    }

    private static RuleAccess ruleAccess(Class<?> ruleClass) {
        RuleAccess access = RULE_ACCESS.get(ruleClass);
        if (access != null) {
            return access;
        }
        Field ruleData = findField(ruleClass, "D");
        Field pattern = findField(ruleClass, "E");
        RuleAccess created;
        if (ruleData == null || pattern == null || !Pattern.class.isAssignableFrom(pattern.getType())) {
            created = new RuleAccess(false, null, null, null, null, null, null);
        } else {
            Class<?> dataClass = ruleData.getType();
            Field flag = findField(dataClass, "b");
            Field match = findField(dataClass, "c");
            Field replace = findField(dataClass, "d");
            Field id = findField(dataClass, "a");
            if (id != null && id.getType() != long.class && id.getType() != Long.class) {
                id = null;
            }
            created = new RuleAccess(flag != null && match != null && replace != null,
                    ruleData, pattern, flag, match, replace, id);
        }
        RuleAccess existing = RULE_ACCESS.putIfAbsent(ruleClass, created);
        return existing != null ? existing : created;
    }

    private static TextAccess textAccess(Class<?> textClass) {
        TextAccess access = TEXT_ACCESS.get(textClass);
        if (access != null) {
            return access;
        }
        Field stringBuilder = findField(textClass, "G");
        Field map = findField(textClass, "H");
        Field usingOriginal = findField(textClass, "E");
        Field unmapped = findField(textClass, "F");
        TextAccess created = null;
        if (stringBuilder != null && map != null && usingOriginal != null && unmapped != null
                && StringBuilder.class.isAssignableFrom(stringBuilder.getType())
                && map.getType() == int[].class
                && usingOriginal.getType() == boolean.class
                && unmapped.getType() == boolean.class) {
            created = new TextAccess(stringBuilder, map, usingOriginal, unmapped);
        }
        if (created == null) {
            return null;
        }
        TextAccess existing = TEXT_ACCESS.putIfAbsent(textClass, created);
        return existing != null ? existing : created;
    }

    private static final ConcurrentHashMap<Class<?>, Field> LIST_ITEM_FIELDS = new ConcurrentHashMap<>();

    private static Field findField(Class<?> type, String name) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }

    private static Candidate overlappingCandidate(TreeMap<Integer, Candidate> selected, int start, int end) {
        Map.Entry<Integer, Candidate> floor = selected.floorEntry(start);
        if (floor != null && floor.getValue().end > start) {
            return floor.getValue();
        }
        Map.Entry<Integer, Candidate> ceiling = selected.ceilingEntry(start);
        if (ceiling != null && ceiling.getKey() < end) {
            return ceiling.getValue();
        }
        return null;
    }

    private static final class CompiledRule {
        final int order;
        final long id;
        final String match;
        final String replacement;
        final boolean literal;
        final boolean matchCase;
        final Pattern pattern;

        CompiledRule(int order, long id, String match, String replacement,
                boolean literal, boolean matchCase, Pattern pattern) {
            this.order = order;
            this.id = id;
            this.match = match;
            this.replacement = replacement;
            this.literal = literal;
            this.matchCase = matchCase;
            this.pattern = pattern;
        }
    }

    private static final class Candidate {
        final int start;
        final int end;
        final int order;
        final boolean literal;
        final CompiledRule rule;

        Candidate(int start, int end, CompiledRule rule) {
            this.start = start;
            this.end = end;
            this.order = rule.order;
            this.literal = rule.literal;
            this.rule = rule;
        }
    }

    private static final class Overlap {
        final Candidate winner;
        final Candidate loser;

        Overlap(Candidate winner, Candidate loser) {
            this.winner = winner;
            this.loser = loser;
        }
    }

    private static final class Selection {
        final ArrayList<Candidate> chosen;
        final ArrayList<Overlap> overlaps;

        Selection(ArrayList<Candidate> chosen, ArrayList<Overlap> overlaps) {
            this.chosen = chosen;
            this.overlaps = overlaps;
        }
    }

    private static final class RuleAccess {
        final boolean ruleLike;
        final Field ruleData;
        final Field pattern;
        final Field flag;
        final Field match;
        final Field replace;
        final Field id;

        RuleAccess(boolean ruleLike, Field ruleData, Field pattern, Field flag,
                Field match, Field replace, Field id) {
            this.ruleLike = ruleLike;
            this.ruleData = ruleData;
            this.pattern = pattern;
            this.flag = flag;
            this.match = match;
            this.replace = replace;
            this.id = id;
        }
    }

    private static final class TextAccess {
        final Field stringBuilder;
        final Field map;
        final Field usingOriginal;
        final Field unmapped;

        TextAccess(Field stringBuilder, Field map, Field usingOriginal, Field unmapped) {
            this.stringBuilder = stringBuilder;
            this.map = map;
            this.usingOriginal = usingOriginal;
            this.unmapped = unmapped;
        }
    }
}
