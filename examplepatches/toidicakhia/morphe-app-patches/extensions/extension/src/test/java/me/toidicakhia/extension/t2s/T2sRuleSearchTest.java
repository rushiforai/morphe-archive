package me.toidicakhia.extension.t2s;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

class T2sRuleSearchTest {

    static final class FakeRule {
        final String a;
        final String b;
        final Object c;

        FakeRule(String a, String b, Object c) {
            this.a = a;
            this.b = b;
            this.c = c;
        }
    }

    static final class FakeEntity {
        final String e;
        final String f;

        FakeEntity(String e, String f) {
            this.e = e;
            this.f = f;
        }
    }

    @Test
    void filterCustomMatchesMatchAndReplaceTextCaseInsensitively() {
        List<Object> rules = Arrays.asList(
                new FakeRule("Hello world", "Xin chào", null),
                new FakeRule("Goodbye", "Tạm biệt", null));

        List<Object> byMatch = T2sRuleSearch.filterCustom(rules, "  HELLO ");
        assertEquals(1, byMatch.size());
        assertSame(rules.get(0), byMatch.get(0));

        List<Object> byReplace = T2sRuleSearch.filterCustom(rules, "tạm");
        assertEquals(1, byReplace.size());
        assertSame(rules.get(1), byReplace.get(0));

        assertTrue(T2sRuleSearch.filterCustom(rules, "missing").isEmpty());
    }

    @Test
    void filterCustomMatchesRuleEntityText() {
        List<Object> rules = Arrays.asList(
                new FakeRule("", "", new FakeEntity("\\bword\\b", "all usually")),
                new FakeRule("plain", "text", null));

        List<Object> byRule = T2sRuleSearch.filterCustom(rules, "word");
        assertEquals(1, byRule.size());
        assertSame(rules.get(0), byRule.get(0));

        List<Object> byTest = T2sRuleSearch.filterCustom(rules, "USUALLY");
        assertEquals(1, byTest.size());
        assertSame(rules.get(0), byTest.get(0));
    }

    @Test
    void repeatedFilterReusesCachedResultAndRebuildsOnNewList() {
        List<Object> rules = Arrays.asList(
                new FakeRule("Hello world", "Xin chào", null),
                new FakeRule("Goodbye", "Tạm biệt", null));

        List<Object> first = T2sRuleSearch.filterCustom(rules, "hello");
        List<Object> second = T2sRuleSearch.filterCustom(rules, " HELLO ");
        assertSame(first, second);
        assertEquals(1, first.size());

        List<Object> other = Arrays.asList(
                new FakeRule("Other", "value", null),
                new FakeRule("Hello again", "khác", null));
        List<Object> otherResult = T2sRuleSearch.filterCustom(other, "hello");
        assertEquals(1, otherResult.size());
        assertSame(other.get(1), otherResult.get(0));
        assertEquals(1, T2sRuleSearch.filterCustom(rules, "tạm").size());
    }

    @Test
    void filterCustomHandlesLargeRuleSet() {
        List<Object> rules = new ArrayList<>();
        for (int i = 0; i < 6000; i++) {
            rules.add(new FakeRule("(?i)\\bword" + i + "\\b", "replace " + i, null));
        }
        List<Object> filtered = T2sRuleSearch.filterCustom(rules, "word5999");
        assertEquals(1, filtered.size());
        assertSame(rules.get(5999), filtered.get(0));
        assertTrue(T2sRuleSearch.filterCustom(rules, "nomatch").isEmpty());
    }

    @Test
    void queryWithNulKeepsPerFieldMatching() {
        List<Object> rules = Arrays.asList(
                new FakeRule("alpha", "omega", null),
                new FakeRule("al\u0000pha", "beta", null));

        // A NUL query must not match across the joined index fields.
        assertTrue(T2sRuleSearch.filterCustom(rules, "alpha\u0000omega").isEmpty());
        // Leading NUL is trimmed like other whitespace, matching the old normalize().
        List<Object> trimmed = T2sRuleSearch.filterCustom(rules, "\u0000omega");
        assertEquals(1, trimmed.size());
        assertSame(rules.get(0), trimmed.get(0));
        // A field that literally contains NUL still matches through the fallback.
        List<Object> literal = T2sRuleSearch.filterCustom(rules, "al\u0000pha");
        assertEquals(1, literal.size());
        assertSame(rules.get(1), literal.get(0));
        // Normal queries are unaffected.
        assertEquals(1, T2sRuleSearch.filterCustom(rules, "OMEGA").size());
    }

    @Test
    void nullCustomListReturnsNull() {
        assertNull(T2sRuleSearch.filterCustom(null, "x"));
        assertNull(T2sRuleSearch.filterCurrent(null));
    }

    @Test
    void filterCurrentPassesListThroughWhenQueryIsBlank() {
        List<Object> rules = Arrays.asList(
                new FakeRule("alpha", "omega", null),
                new FakeRule("beta", "delta", null));
        assertSame(rules, T2sRuleSearch.filterCurrent(rules));
    }

    @Test
    void blankQueryLeavesListUntouched() {
        List<Object> rules = Arrays.asList(new FakeRule("a", "b", null));
        assertSame(rules, T2sRuleSearch.filterCustom(rules, null));
        assertSame(rules, T2sRuleSearch.filterCustom(rules, "  "));
        assertFalse(T2sRuleSearch.hasQuery("  "));
        assertTrue(T2sRuleSearch.hasQuery(" x "));
    }
}
