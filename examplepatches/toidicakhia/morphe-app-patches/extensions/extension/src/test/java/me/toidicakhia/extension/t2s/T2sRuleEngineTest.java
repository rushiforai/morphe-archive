package me.toidicakhia.extension.t2s;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

class T2sRuleEngineTest {

    static final class FakeRuleData {
        final int b;
        final String c;
        final String d;

        FakeRuleData(int flag, String match, String replace) {
            this.b = flag;
            this.c = match;
            this.d = replace;
        }
    }

    static final class FakeRuleObject {
        final FakeRuleData D;
        final Pattern E;

        FakeRuleObject(FakeRuleData data, Pattern pattern) {
            this.D = data;
            this.E = pattern;
        }
    }

    static final class FakeContainer {
        final List<FakeRuleObject> D;

        FakeContainer(FakeRuleObject... rules) {
            this.D = new ArrayList<>(Arrays.asList(rules));
        }
    }

    static final class FakeText {
        CharSequence D;
        StringBuilder G;
        int[] H;
        boolean E = true;
        boolean F = true;

        FakeText(String value) {
            this.D = value;
        }

        @Override
        public String toString() {
            return E ? D.toString() : G.toString();
        }
    }

    static final class FakeLeaf {
        int calls;

        public void l(Object text) {
            calls++;
        }
    }

    static final class FakeListItem {
        final FakeRuleObject c;

        FakeListItem(FakeRuleObject c) {
            this.c = c;
        }
    }

    static final class FakeLeafContainer {
        final List<FakeLeaf> D;

        FakeLeafContainer(FakeLeaf... leaves) {
            this.D = new ArrayList<>(Arrays.asList(leaves));
        }
    }

    private static FakeRuleObject rule(String match, String replacement) {
        return rule(match, replacement, 1, Pattern.compile(match));
    }

    private static FakeRuleObject rule(String match, String replacement, int flag) {
        return rule(match, replacement, flag, Pattern.compile(match));
    }

    private static FakeRuleObject rule(String match, String replacement, int flag, Pattern pattern) {
        return new FakeRuleObject(new FakeRuleData(flag, match, replacement), pattern);
    }

    @Test
    void longestMatchWinsOverEarlierRuleOrder() {
        FakeText text = new FakeText("category cat");
        FakeContainer container = new FakeContainer(
                rule("cat", "dog"),
                rule("category", "animal"));

        T2sRuleEngine.applyContainer(container, text);

        assertEquals("animal dog", text.toString());
        assertFalse(text.E);
        assertFalse(text.F);
    }

    @Test
    void replacementsAreNotRescannedByLaterRules() {
        FakeText text = new FakeText("foo bar");
        FakeContainer container = new FakeContainer(
                rule("foo", "bar"),
                rule("bar", "baz"));

        T2sRuleEngine.applyContainer(container, text);

        assertEquals("bar baz", text.toString());
    }

    @Test
    void identicalPatternsKeepFirstRule() {
        FakeText text = new FakeText("hello");
        FakeContainer container = new FakeContainer(
                rule("hello", "first"),
                rule("hello", "second"));

        T2sRuleEngine.applyContainer(container, text);

        assertEquals("first", text.toString());
    }

    @Test
    void disabledRulesAreSkipped() {
        FakeText text = new FakeText("cat");
        FakeContainer container = new FakeContainer(
                rule("cat", "dog", 0),
                rule("cat", "kitten", 1));

        T2sRuleEngine.applyContainer(container, text);

        assertEquals("kitten", text.toString());
    }

    @Test
    void longerMatchStartingLaterBeatsShorterMatchStartingEarlier() {
        FakeText text = new FakeText("abcd");
        FakeContainer container = new FakeContainer(
                rule("ab", "X"),
                rule("bcd", "Y"));

        T2sRuleEngine.applyContainer(container, text);

        assertEquals("aY", text.toString());
    }

    @Test
    void longerWordBeatsShorterPrefixRegardlessOfOrder() {
        FakeText text = new FakeText("fuck");
        FakeContainer container = new FakeContainer(
                rule("fu", "A"),
                rule("fuc", "B"),
                rule("fuck", "C"));

        T2sRuleEngine.applyContainer(container, text);

        assertEquals("C", text.toString());
    }

    @Test
    void literalRuleBeatsRegexRuleOnSameSpan() {
        FakeText text = new FakeText("fuck");
        FakeRuleObject regexRule = new FakeRuleObject(
                new FakeRuleData(1 | 2, "\\w+", "R"),
                Pattern.compile("(?i)\\w+"));
        FakeRuleObject literalRule = new FakeRuleObject(
                new FakeRuleData(1, "fuck", "L"),
                Pattern.compile("(?i)" + Pattern.quote("fuck")));
        FakeContainer container = new FakeContainer(regexRule, literalRule);

        T2sRuleEngine.applyContainer(container, text);

        assertEquals("L", text.toString());
    }

    @Test
    void earlierStartWinsWhenMatchesOverlap() {
        FakeText text = new FakeText("abc");
        FakeContainer container = new FakeContainer(
                rule("ab", "X"),
                rule("bc", "Y"));

        T2sRuleEngine.applyContainer(container, text);

        assertEquals("Xc", text.toString());
    }

    @Test
    void regexLongerMatchWinsAndAdjacentMatchesBothApply() {
        FakeText text = new FakeText("foo bar baz");
        FakeContainer container = new FakeContainer(
                rule("\\bfoo\\b", "short"),
                rule("\\bfoo bar\\b", "long"),
                rule("baz", "qux"));

        T2sRuleEngine.applyContainer(container, text);

        assertEquals("long qux", text.toString());
    }

    @Test
    void maintainsIndexMapForInsertions() {
        FakeText text = new FakeText("abc");
        FakeContainer container = new FakeContainer(rule("b", "XY"));

        T2sRuleEngine.applyContainer(container, text);

        assertEquals("aXYc", text.toString());
        assertEquals('a', text.G.charAt(0));
        assertEquals(0, text.H[0]);
        assertEquals(-1, text.H[1]);
        assertEquals(-1, text.H[2]);
        assertEquals(2, text.H[3]);
    }

    @Test
    void maintainsIndexMapForDeletions() {
        FakeText text = new FakeText("abcd");
        FakeContainer container = new FakeContainer(rule("bc", ""));

        T2sRuleEngine.applyContainer(container, text);

        assertEquals("ad", text.toString());
        assertEquals(0, text.H[0]);
        assertEquals(3, text.H[1]);
    }

    @Test
    void leavesTextUntouchedWhenNothingMatches() {
        FakeText text = new FakeText("abc");
        FakeContainer container = new FakeContainer(rule("zzz", "x"));

        T2sRuleEngine.applyContainer(container, text);

        assertEquals("abc", text.toString());
        assertTrue(text.E);
        assertTrue(text.F);
    }

    @Test
    void specsFromRuleObjectsReadsDirectAndWrappedRules() {
        FakeRuleObject literal = rule("FU", "FE");
        FakeRuleObject regex = new FakeRuleObject(
                new FakeRuleData(1 | 2 | 4, "\\bFUCK\\b", "F U C K"),
                Pattern.compile("\\bFUCK\\b"));

        List<T2sRuleEngine.RuleSpec> specs = T2sRuleEngine.specsFromRuleObjects(
                Arrays.asList(literal, new FakeListItem(regex)));

        assertEquals(2, specs.size());
        assertEquals("FU", specs.get(0).match);
        assertFalse(specs.get(0).regex);
        assertEquals("F U C K", specs.get(1).replacement);
        assertTrue(specs.get(1).regex);
        assertTrue(specs.get(1).matchCase);
        assertTrue(specs.get(1).enabled);
    }

    @Test
    void detectsDuplicateLiteralOverlapRegexAndInvalidRules() {
        List<T2sRuleEngine.RuleSpec> specs = Arrays.asList(
                new T2sRuleEngine.RuleSpec(1, 0, "FU", "FE", false, false, true),
                new T2sRuleEngine.RuleSpec(2, 1, "FUCK", "F U C K", false, false, true),
                new T2sRuleEngine.RuleSpec(3, 2, "cat", "dog", false, false, true),
                new T2sRuleEngine.RuleSpec(4, 3, "cat", "kitten", false, false, true),
                new T2sRuleEngine.RuleSpec(5, 4, "\\bfuck\\b", "X", true, false, true),
                new T2sRuleEngine.RuleSpec(6, 5, "(unclosed", "Y", true, false, true),
                new T2sRuleEngine.RuleSpec(7, 6, "disabled", "Z", false, false, false));

        List<String> conflicts = T2sRuleEngine.detectConflicts(specs);
        assertFalse(conflicts.isEmpty());
        boolean duplicate = false;
        boolean literalOverlap = false;
        boolean regexOverlap = false;
        boolean invalid = false;
        for (String conflict : conflicts) {
            if (conflict.contains("same pattern but different replacements")) duplicate = true;
            if (conflict.contains("\"FU\"") && conflict.contains("\"FUCK\"")) literalOverlap = true;
            if (conflict.contains("/\\bfuck\\b/")) regexOverlap = true;
            if (conflict.contains("Invalid regex")) invalid = true;
            assertFalse(conflict.contains("disabled"));
        }
        assertTrue(duplicate);
        assertTrue(literalOverlap);
        assertTrue(regexOverlap);
        assertTrue(invalid);
    }

    @Test
    void detectConflictsReportsNoConflictForDistinctRuleSets() {
        List<T2sRuleEngine.RuleSpec> specs = Arrays.asList(
                new T2sRuleEngine.RuleSpec(1, 0, "foo", "x", false, false, true),
                new T2sRuleEngine.RuleSpec(2, 1, "bar", "y", false, false, true));
        assertTrue(T2sRuleEngine.detectConflicts(specs).isEmpty());
    }

    @Test
    void previewReportShowsLongestRuleRegardlessOfOrder() {
        List<T2sRuleEngine.RuleSpec> specs = Arrays.asList(
                new T2sRuleEngine.RuleSpec(1, 0, "FU", "FE", false, false, true),
                new T2sRuleEngine.RuleSpec(2, 1, "FUC", "F U C", false, false, true),
                new T2sRuleEngine.RuleSpec(3, 2, "FUCK", "F U C K", false, false, true));

        String report = T2sRuleEngine.previewReport(specs, "FUCK");
        assertTrue(report.contains("Original:\nFUCK"));
        assertTrue(report.contains("Matches: 1"));
        assertTrue(report.contains("FUCK -> F U C K"));
        assertTrue(report.contains("Conflicts:"));
        assertTrue(report.contains("Final:\nF U C K"));

        java.util.Collections.reverse(specs);
        String reversed = T2sRuleEngine.previewReport(specs, "FUCK");
        assertTrue(reversed.contains("Final:\nF U C K"));
    }

    @Test
    void previewReportReportsRuntimeOverlapConflict() {
        List<T2sRuleEngine.RuleSpec> specs = Arrays.asList(
                new T2sRuleEngine.RuleSpec(1, 0, "foo", "a", false, false, true),
                new T2sRuleEngine.RuleSpec(2, 1, "foobar", "b", false, false, true));

        String report = T2sRuleEngine.previewReport(specs, "foobar");
        assertTrue(report.contains("Final:\nb"));
        assertTrue(report.contains("On this text:"));
        assertTrue(report.contains("\"foobar\" wins over \"foo\""));
    }

    @Test
    void regexRuleRepeatedWithDifferentCaseIsReportedAndMatchesPreview() {
        List<T2sRuleEngine.RuleSpec> specs = Arrays.asList(
                new T2sRuleEngine.RuleSpec(1, 0, "(?i)\\bfu\\b", "FE", true, false, true),
                new T2sRuleEngine.RuleSpec(2, 1, "(?i)\\bfu\\b", "FE2", true, true, true));

        List<String> conflicts = T2sRuleEngine.detectConflicts(specs);
        boolean repeated = false;
        for (String conflict : conflicts) {
            if (conflict.contains("repeated with different Match case settings")) repeated = true;
        }
        assertTrue(repeated);

        String report = T2sRuleEngine.previewReport(specs, "fu");
        assertTrue(report.contains("Final:\nFE"));
        assertTrue(report.contains("different Match case settings"));
        assertTrue(report.contains("(rule 1)"));
        assertTrue(report.contains("(rule 2)"));
    }

    @Test
    void regexAndLiteralOnSameSpanPreferLiteralAndDoNotRescanReplacement() {
        List<T2sRuleEngine.RuleSpec> specs = Arrays.asList(
                new T2sRuleEngine.RuleSpec(1, 0, "(?i)\\bfuck\\b", "F U C K", true, false, true),
                new T2sRuleEngine.RuleSpec(2, 1, "fuck", "F*U*C*K", false, true, true),
                new T2sRuleEngine.RuleSpec(3, 2, "\\bF U C K\\b", "RESCANNED", true, false, true));

        String report = T2sRuleEngine.previewReport(specs, "FUCK fuck");
        // "FUCK" only matches the regex rule (literal is case-sensitive);
        // lowercase "fuck" matches both and the literal rule wins the tie.
        // The generated "F U C K" replacement is not re-scanned by rule 3.
        assertTrue(report.contains("1. (?i)\\bfuck\\b -> F U C K [0-4]"));
        assertTrue(report.contains("2. fuck -> F*U*C*K [5-9]"));
        assertFalse(report.contains("RESCANNED"));
        assertTrue(report.contains("Final:\nF U C K F*U*C*K"));
    }

    @Test
    void nonCustomContainersKeepSequentialDispatch() {
        FakeLeaf first = new FakeLeaf();
        FakeLeaf second = new FakeLeaf();
        FakeText text = new FakeText("abc");

        T2sRuleEngine.applyContainer(new FakeLeafContainer(first, second), text);

        assertEquals(1, first.calls);
        assertEquals(1, second.calls);
    }
}
