package me.toidicakhia.extension.t2s;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

class T2sRuleNumbersTest {

    static final class FakeModel {
        final FakeLiveData customRules;

        FakeModel(FakeLiveData customRules) {
            this.customRules = customRules;
        }

        public FakeLiveData w0() {
            return customRules;
        }
    }

    static final class FakeLiveData {
        Object value;

        FakeLiveData(Object value) {
            this.value = value;
        }

        public Object getValue() {
            return value;
        }
    }

    static final class FakeOwner {
        final Object a;

        FakeOwner(Object model) {
            this.a = model;
        }
    }

    static final class FakeRowLambda {
        final Object E;
        final Object F;

        FakeRowLambda(Object owner, Object rule) {
            this.E = owner;
            this.F = rule;
        }
    }

    @Test
    void prefixedAddsNumericOrderOnlyWhenNumberPresent() {
        assertEquals("1. Replace", T2sRuleNumbers.prefixed(1, "Replace"));
        assertEquals("12. Do not read", T2sRuleNumbers.prefixed(12, "Do not read"));
        assertEquals("Replace", T2sRuleNumbers.prefixed(0, "Replace"));
        assertEquals("Replace", T2sRuleNumbers.prefixed(-1, "Replace"));
        assertNull(T2sRuleNumbers.prefixed(1, null));
    }

    @Test
    void premadeIndexUsesIdentityPosition() {
        Object first = new Object();
        Object second = new Object();
        List<Object> rules = Arrays.asList(first, second);
        assertEquals(1, T2sRuleNumbers.premadeIndex(rules, first));
        assertEquals(2, T2sRuleNumbers.premadeIndex(rules, second));
        assertEquals(0, T2sRuleNumbers.premadeIndex(rules, new Object()));
        assertEquals(0, T2sRuleNumbers.premadeIndex(null, first));
        assertEquals(0, T2sRuleNumbers.premadeIndex(rules, null));
    }

    @Test
    void customNumberFindsRulePositionInFullListAndHandlesChanges() {
        Object first = new Object();
        Object second = new Object();
        List<Object> rules = new ArrayList<>();
        rules.add(first);
        rules.add(second);
        FakeLiveData live = new FakeLiveData(rules);
        FakeRowLambda row = new FakeRowLambda(new FakeOwner(new FakeModel(live)), second);
        assertEquals(2, T2sRuleNumbers.customNumber(row));

        // The full LiveData list is used, so a filtered display keeps the original number.
        assertEquals(2, T2sRuleNumbers.customNumber(row));

        // Replacing the LiveData list rebuilds the identity index.
        Object third = new Object();
        List<Object> updated = new ArrayList<>();
        updated.add(first);
        updated.add(third);
        updated.add(second);
        live.value = updated;
        assertEquals(3, T2sRuleNumbers.customNumber(row));

        // Removed rules and non-rule lambdas yield no number.
        updated.remove(second);
        assertEquals(0, T2sRuleNumbers.customNumber(row));
        assertEquals(0, T2sRuleNumbers.customNumber(new Object()));
        assertEquals(0, T2sRuleNumbers.customNumber(null));
    }
}
