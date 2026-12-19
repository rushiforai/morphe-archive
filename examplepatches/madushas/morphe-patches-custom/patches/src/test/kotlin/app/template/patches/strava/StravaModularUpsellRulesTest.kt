package app.template.patches.strava

import app.morphe.patcher.util.smali.InlineSmaliCompiler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import app.template.patches.strava.upsell.*

/**
 * Regression coverage for the modular upsell dispatcher gate.
 *
 * The gate is emitted as smali, so these tests assert on the generated
 * instruction text: every rule must be present, the match operator must be
 * the one the rule declares, and the gate must only reach the module through
 * public accessors. The element and parentEntry fields of
 * GenericLayoutModule are private, and reading them from the dispatcher
 * class throws IllegalAccessError at runtime.
 */
class StravaModularUpsellRulesTest {

    private companion object {
        /** Any direct field access on another object. */
        val FIELD_ACCESS = Regex("""\b(i|s)(get|put)-""")

        /**
         * The type rules, with the operator each one has to use.
         *
         * The operator decides how much the rule over-matches, and that is a
         * behavioural property of the patch: an EQUALS rule that silently
         * became a CONTAINS rule would start hiding unrelated module types
         * (and a CONTAINS rule that became an EQUALS rule would stop hiding
         * the variants it was written for). Asserting the emitted operator
         * against the DECLARED operator cannot catch that, because both sides
         * move together — so the declared rules are pinned here.
         */
        val EXPECTED_TYPE_RULES = listOf(
            "upsell" to UpsellMatch.CONTAINS,
            "sub-preview-banner" to UpsellMatch.CONTAINS,
            "subscriber-feature-header" to UpsellMatch.EQUALS,
            "recap-progress-entrypoint" to UpsellMatch.EQUALS,
            "yis-2026" to UpsellMatch.CONTAINS,
            "year-in-sport-2026" to UpsellMatch.CONTAINS,
            "runna-banner" to UpsellMatch.CONTAINS,
            "sponsored" to UpsellMatch.CONTAINS,
            "promoted" to UpsellMatch.CONTAINS,
            "advertisement" to UpsellMatch.CONTAINS,
            "feed-ad" to UpsellMatch.CONTAINS,
            "native-ad" to UpsellMatch.CONTAINS,
            "dfp" to UpsellMatch.CONTAINS,
            "promo" to UpsellMatch.CONTAINS,
            "prediction" to UpsellMatch.CONTAINS,
            "year-in-sport" to UpsellMatch.CONTAINS,
            "yis" to UpsellMatch.CONTAINS,
            "recap" to UpsellMatch.CONTAINS,
            "mega-share" to UpsellMatch.CONTAINS,
            SUGGESTION_CAROUSEL_TYPE to UpsellMatch.EQUALS,
        )

        /**
         * The name rules, with the operator each one has to use.
         *
         * These are De-Vanced's default-on key set. "promo" is an exact
         * match on purpose: a CONTAINS rule would hide any element or page
         * whose name merely starts with "promo", which is not what the
         * upstream filter does.
         */
        val EXPECTED_NAME_RULES = listOf(
            "_upsell" to UpsellMatch.CONTAINS,
            "promo" to UpsellMatch.EQUALS,
            "top_of_tab_promo" to UpsellMatch.EQUALS,
            "suggested_follows" to UpsellMatch.EQUALS,
            "suggested_challenges" to UpsellMatch.EQUALS,
        )
    }

    /**
     * The declared rule set is pinned, needle by needle.
     *
     * Without this, changing an operator in the rule data was invisible: the
     * emitted-operator assertion compares the gate against the declared
     * rules, so both sides moved together and the suite stayed green.
     */
    @Test
    fun `the declared type rules keep their needles and operators`() {
        assertEquals(
            "the type rule set changed",
            EXPECTED_TYPE_RULES,
            MODULAR_UPSELL_TYPE_RULES.map { it.needle to it.match },
        )
    }

    @Test
    fun `the declared name rules keep their needles and operators`() {
        assertEquals(
            "the name rule set changed",
            EXPECTED_NAME_RULES,
            MODULAR_UPSELL_NAME_RULES.map { it.needle to it.match },
        )
    }

    /**
     * The exact-match rules must not over-match.
     *
     * The name set's "promo" rule is an exact match, so a suffixed element
     * name is not a promo banner and has to stay visible.
     */
    @Test
    fun `the exact-match rules do not over-match a suffixed variant`() {
        assertFalse(
            "the name rule \"promo\" is an exact match and must not hide " +
                "\"promo-v2\"",
            MODULAR_UPSELL_NAME_RULES.matches("promo-v2"),
        )
        assertFalse(
            "the type rule \"subscriber-feature-header\" is an exact match " +
                "and must not hide \"subscriber-feature-header-v2\"",
            MODULAR_UPSELL_TYPE_RULES.matches("subscriber-feature-header-v2"),
        )
        assertFalse(
            "the type rule \"$SUGGESTION_CAROUSEL_TYPE\" is an exact match " +
                "and must not hide \"$SUGGESTION_CAROUSEL_TYPE-large\"",
            MODULAR_UPSELL_TYPE_RULES.matches("$SUGGESTION_CAROUSEL_TYPE-large"),
        )
    }

    private fun List<UpsellRule>.matches(value: String): Boolean = any { rule ->
        when (rule.match) {
            UpsellMatch.CONTAINS -> value.contains(rule.needle)
            UpsellMatch.EQUALS -> value == rule.needle
        }
    }

    @Test
    fun `type rules hide the server-driven suggestion carousel`() {
        assertTrue(MODULAR_UPSELL_TYPE_RULES.matches("suggestion-carousel"))
        // Exact match only: a longer, different module type is not covered.
        assertFalse(MODULAR_UPSELL_TYPE_RULES.matches("suggestion-carousel-large"))
    }

    @Test
    fun `type rules keep the previously shipped coverage`() {
        assertTrue(MODULAR_UPSELL_TYPE_RULES.matches("data-peek-upsell"))
        assertTrue(MODULAR_UPSELL_TYPE_RULES.matches("sub-preview-banner-large"))
        assertTrue(MODULAR_UPSELL_TYPE_RULES.matches("activity-replay-upsell-card"))
        assertTrue(MODULAR_UPSELL_TYPE_RULES.matches("subscriber-feature-header"))
        assertTrue(MODULAR_UPSELL_TYPE_RULES.matches("recap-progress-entrypoint"))
        assertTrue(MODULAR_UPSELL_TYPE_RULES.matches("year-in-sport-2026"))
        assertTrue(MODULAR_UPSELL_TYPE_RULES.matches("runna-banner"))
    }

    @Test
    fun `name rules cover the proven promo vocabulary`() {
        assertTrue(MODULAR_UPSELL_NAME_RULES.matches("top_of_tab_promo"))
        assertTrue(MODULAR_UPSELL_NAME_RULES.matches("suggested_follows"))
        assertTrue(MODULAR_UPSELL_NAME_RULES.matches("suggested_challenges"))
        assertTrue(MODULAR_UPSELL_NAME_RULES.matches("promo"))
        assertTrue(MODULAR_UPSELL_NAME_RULES.matches("subscription_upsell"))
    }

    @Test
    fun `name rules leave the real destination pages alone`() {
        assertFalse(MODULAR_UPSELL_NAME_RULES.matches("challenge"))
        assertFalse(MODULAR_UPSELL_NAME_RULES.matches("club"))
    }

    /**
     * The operator has to be the one each rule declares.
     *
     * Asserting that "contains" and "equals" both appear somewhere in the
     * gate is not enough: the same needle ("promo") is a CONTAINS rule in the
     * type set and an EQUALS rule in the name set, so a generator that
     * swapped the operators would still show both method names in the file.
     *
     * The emitted rules appear in a fixed order — type rules first, then the
     * element rules and then the page rules — so the sequence of
     * (needle, operator) pairs can be compared positionally.
     */
    @Test
    fun `generated gate emits every rule with its declared operator`() {
        val smali = buildModularUpsellGateSmali()

        MODULAR_UPSELL_TYPE_RULES.forEach { rule ->
            assertTrue(
                "missing type rule ${rule.needle}",
                smali.contains("const-string v2, \"${rule.needle}\""),
            )
        }
        MODULAR_UPSELL_NAME_RULES.forEach { rule ->
            assertTrue(
                "missing name rule ${rule.needle}",
                smali.contains("const-string v2, \"${rule.needle}\""),
            )
        }

        assertTrue(smali.contains("Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z"))
        assertTrue(smali.contains("Ljava/lang/String;->equals(Ljava/lang/Object;)Z"))
        assertTrue(smali.contains("const-string v1, \"$MODULAR_PROMO_PREF_KEY\""))

        val expected = MODULAR_UPSELL_TYPE_RULES.map { it.needle to operatorOf(it.match) } +
            MODULAR_UPSELL_NAME_RULES.map { it.needle to operatorOf(it.match) } +
            MODULAR_UPSELL_NAME_RULES.map { it.needle to operatorOf(it.match) }

        assertEquals(
            "the emitted rules do not match the declared rules, position by position",
            expected,
            emittedRuleOperators(smali),
        )
    }

    private fun operatorOf(match: UpsellMatch): String = when (match) {
        UpsellMatch.CONTAINS -> "contains"
        UpsellMatch.EQUALS -> "equals"
    }

    /**
     * The (needle, operator) pairs the gate emits, in emission order.
     *
     * A rule block is a `const-string` of the needle followed by the invoke
     * that applies the operator, so the pairs can be read straight off the
     * instruction stream. The other string constants in the gate (the
     * preferences name, the veto key prefix, the global veto key) are not
     * followed by an operator invoke and are therefore skipped.
     */
    private fun emittedRuleOperators(smali: String): List<Pair<String, String>> {
        val instructions = GateControlFlowAnalysis(smali).instructions
        val pairs = mutableListOf<Pair<String, String>>()

        instructions.forEachIndexed { index, instruction ->
            if (instruction.opcode != "const-string") return@forEachIndexed
            val needle = instruction.operands.getOrNull(1)
                ?.removeSurrounding("\"")
                ?: return@forEachIndexed
            val next = instructions.getOrNull(index + 1) ?: return@forEachIndexed
            val operator = when {
                next.text.contains("->contains(") -> "contains"
                next.text.contains("->equals(") -> "equals"
                else -> return@forEachIndexed
            }
            pairs += needle to operator
        }

        return pairs
    }

    @Test
    fun `generated gate never touches another class's fields directly`() {
        val smali = buildModularUpsellGateSmali()

        // The element and parentEntry fields of GenericLayoutModule are
        // private. Reading them from the dispatcher class compiles fine and
        // passes every smali-level check, but ART enforces field access at
        // runtime and throws IllegalAccessError the first time the gate runs
        // (which is as soon as the server delivers a module).
        assertFalse(
            "the gate must not read or write another class's fields directly:\n$smali",
            FIELD_ACCESS.containsMatchIn(smali),
        )
        assertTrue(
            "the element name must come from the public accessor",
            smali.contains(
                "Lcom/strava/modularframework/data/GenericLayoutModule;->getElement()Ljava/lang/String;",
            ),
        )
        assertTrue(
            "the parent entry must come from the public accessor",
            smali.contains(
                "Lcom/strava/modularframework/data/GenericLayoutModule;->" +
                    "getParentEntry\$modular_framework()Lcom/strava/modularframework/data/ModularEntry;",
            ),
        )
    }

    @Test
    fun `generated gate skips the name predicates without a parent entry`() {
        val smali = buildModularUpsellGateSmali()
        val flow = GateControlFlowAnalysis(smali)

        // getElement() and getPage() walk up to the parent entry and throw
        // when there is none, so the name predicates are only reached when
        // the public parent accessor returned an entry.
        assertTrue(
            smali.contains(
                "invoke-virtual {p1}, " +
                    "Lcom/strava/modularframework/data/GenericLayoutModule;->" +
                    "getParentEntry\$modular_framework()Lcom/strava/modularframework/data/ModularEntry;",
            ),
        )
        assertTrue(smali.contains("if-eqz v6, :morphe_no_name_check"))

        // The parent null check must DOMINATE both name getters: every path
        // that reaches them has to pass the check first. A substring check
        // cannot see this - moving the getters above the check would keep
        // every needle in the file intact and still crash the app.
        val parentCheck = flow.instructions.indexOfFirst {
            it.opcode == "if-eqz" && it.operands.getOrNull(0) == "v6" &&
                it.operands.getOrNull(1) == ":morphe_no_name_check"
        }
        assertTrue("the parent null check is missing", parentCheck >= 0)

        val elementGetter = flow.instructions.indexOfFirst {
            it.text.contains("->getElement()Ljava/lang/String;")
        }
        val pageGetter = flow.instructions.indexOfFirst {
            it.text.contains("->getPage()Ljava/lang/String;")
        }
        assertTrue("the element accessor is missing", elementGetter >= 0)
        assertTrue("the page accessor is missing", pageGetter >= 0)

        // The parent entry has to be READ before it can be checked: the
        // accessor, the move-result that stores it and the null check have to
        // come first, and the check has to look at the register the accessor
        // wrote. A check on a different register would pass the dominance
        // assertions below while still calling the getters on a parentless
        // module.
        val parentAccessor = flow.instructions.indexOfFirst {
            it.text.contains("->getParentEntry\$modular_framework()")
        }
        assertTrue("the parent accessor is missing", parentAccessor >= 0)

        val parentMove = flow.instructions.indexOfFirst {
            it.opcode == "move-result-object" && it.operands.getOrNull(0) == "v6" &&
                it.index > parentAccessor
        }
        assertTrue("the parent accessor result is not stored in v6", parentMove >= 0)

        assertTrue(
            "the parent accessor must run before the parent null check",
            parentAccessor < parentCheck,
        )
        assertTrue(
            "the parent null check must read the register the accessor wrote",
            flow.instructions[parentCheck].operands.getOrNull(0) == "v6" &&
                parentMove < parentCheck,
        )

        assertTrue(
            "the parent null check must dominate getElement()",
            flow.dominates(parentCheck, elementGetter),
        )
        assertTrue(
            "the parent null check must dominate getPage()",
            flow.dominates(parentCheck, pageGetter),
        )
    }

    @Test
    fun `generated gate keeps the per-type user override`() {
        val smali = buildModularUpsellGateSmali()

        assertTrue(smali.contains("const-string v2, \"morphe.hide.\""))
        assertTrue(
            smali.contains(
                "invoke-interface {v0, v1, v2}, " +
                    "Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z",
            ),
        )
    }

    @Test
    fun `each veto is only consulted for the modules it applies to`() {
        val smali = buildModularUpsellGateSmali()
        val flow = GateControlFlowAnalysis(smali)

        // The per-type veto is skipped when no type rule matched.
        assertTrue(smali.contains("if-eqz v3, :morphe_type_decided"))
        // The name veto is skipped when no name rule matched, so a default-true
        // toggle can never hide modules that matched nothing.
        assertTrue(smali.contains("if-eqz v4, :morphe_name_decided"))
        // A module that matched neither rule is shown before any veto lookup.
        assertTrue(smali.contains("if-eqz v5, :morphe_show"))

        // Substring checks cannot see the ORDER of the guards. The veto
        // lookups have to be DOMINATED by their match guard, and they must
        // not be reachable at all from the "no match" path: moving a
        // getBoolean() above its guard would otherwise stay green.
        val typeGuard = flow.instructions.indexOfFirst {
            it.opcode == "if-eqz" && it.operands.getOrNull(0) == "v3" &&
                it.operands.getOrNull(1) == ":morphe_type_decided"
        }
        val nameGuard = flow.instructions.indexOfFirst {
            it.opcode == "if-eqz" && it.operands.getOrNull(0) == "v4" &&
                it.operands.getOrNull(1) == ":morphe_name_decided"
        }
        val noMatchGuard = flow.instructions.indexOfFirst {
            it.opcode == "if-eqz" && it.operands.getOrNull(0) == "v5" &&
                it.operands.getOrNull(1) == ":morphe_show"
        }
        assertTrue("the type-veto guard is missing", typeGuard >= 0)
        assertTrue("the name-veto guard is missing", nameGuard >= 0)
        assertTrue("the no-match guard is missing", noMatchGuard >= 0)

        // The two getBoolean() lookups: one for the per-type veto, one for
        // the global name veto.
        val getBooleans = flow.instructions
            .filter { it.text.contains("SharedPreferences;->getBoolean") }
            .map { it.index }
        assertEquals("expected exactly two veto lookups", 2, getBooleans.size)

        // Which lookup is which has to be decided by the KEY it reads, not by
        // the order the two blocks happen to be emitted in: swapping them is
        // semantically neutral and must not fail the suite.
        val globalKey = flow.instructions.indexOfFirst {
            it.opcode == "const-string" &&
                it.operands.getOrNull(1) == "\"$MODULAR_PROMO_PREF_KEY\""
        }
        assertTrue("the global veto key is missing", globalKey >= 0)
        val nameVeto = requireNotNull(getBooleans.firstOrNull { it > globalKey }) {
            "the global veto lookup is missing"
        }
        val typeVeto = getBooleans.first { it != nameVeto }

        // The per-type veto is dominated by the type-match guard.
        assertTrue(
            "the type-match guard must dominate the per-type veto lookup",
            flow.dominates(typeGuard, typeVeto),
        )
        // The global veto is dominated by the name-match guard.
        assertTrue(
            "the name-match guard must dominate the global veto lookup",
            flow.dominates(nameGuard, nameVeto),
        )
        // Every path to a veto lookup passes the "did anything match?" check
        // first, so a veto can never be consulted before the gate knows
        // whether the module matched a rule at all.
        assertTrue(
            "the no-match guard must dominate both veto lookups",
            flow.dominates(noMatchGuard, typeVeto) && flow.dominates(noMatchGuard, nameVeto),
        )
        // Whether the veto is SKIPPED for a non-matching module is a
        // data-flow property, not a control-flow one: the guard skips the
        // lookup by branching over it. That is asserted behaviourally by the
        // GateSimulator scenarios, which assert that an unmatched module
        // reads no preference at all.
    }

    @Test
    fun `every generated label is unique`() {
        val smali = buildModularUpsellGateSmali()
        val labels = Regex("(?m)^\\s*:([A-Za-z0-9_]+)$").findAll(smali)
            .map { it.groupValues[1] }
            .toList()

        assertEquals("duplicate labels in generated gate", labels.size, labels.distinct().size)
        assertTrue("gate must branch to the show label", smali.contains(":morphe_show"))
    }

    /**
     * The gate is compiled by Morphe's inline smali compiler.
     *
     * `addInstructionsWithLabels()` appends the external label definition to
     * the instruction text before compiling it, so the gate must not define
     * `:morphe_show` itself: a duplicate label makes the compiler return a
     * null ClassDef and the patch aborts with an NPE.
     */
    @Test
    fun `gate text compiles with Morphe's smali compiler`() {
        val text = buildModularUpsellGateSmali() + "\n:morphe_show\nnop\n"

        val compiled = InlineSmaliCompiler.Companion.compile(
            text,
            "Lcom/strava/modularframework/data/GenericLayoutModule;",
            9,
            false,
        )

        assertTrue("gate did not compile", compiled.isNotEmpty())
    }

    /**
     * Behavioural coverage: the gate's decisions, not its text.
     *
     * The scenarios below are the properties the gate must have:
     *   - a module that matches no rule is shown and NO preference is read,
     *   - a type-matched module only consults the per-type veto,
     *   - a name-matched module only consults the global veto,
     *   - a module matching both consults both,
     *   - a user override on the matching veto shows the module again.
     */
    @Test
    fun `gate shows unmatched modules without reading any preference`() {
        val simulator = GateSimulator(buildModularUpsellGateSmali())

        val outcome = simulator.run(
            module = GateSimulator.Module(
                moduleType = "training-plan",
                parentPresent = true,
                elementName = "feed",
                pageName = "home",
            ),
            prefs = GateSimulator.Prefs(),
        )

        assertEquals(GateSimulator.Outcome.SHOWN, outcome)
        assertEquals(
            "an unmatched module must not consult any veto",
            emptyList<String>(),
            simulator.preferenceReads(),
        )
    }

    @Test
    fun `gate hides a type-matched module through the per-type veto only`() {
        val simulator = GateSimulator(buildModularUpsellGateSmali())

        val outcome = simulator.run(
            module = GateSimulator.Module(
                moduleType = SUGGESTION_CAROUSEL_TYPE,
                parentPresent = true,
                elementName = "feed",
                pageName = "home",
            ),
            prefs = GateSimulator.Prefs(),
        )

        assertEquals(GateSimulator.Outcome.HIDDEN, outcome)
        assertEquals(
            "a type match must only consult the per-type veto",
            listOf("morphe.hide.$SUGGESTION_CAROUSEL_TYPE"),
            simulator.preferenceReads(),
        )
    }

    @Test
    fun `gate hides a name-matched module through the global veto only`() {
        val simulator = GateSimulator(buildModularUpsellGateSmali())

        val outcome = simulator.run(
            module = GateSimulator.Module(
                moduleType = "training-plan",
                parentPresent = true,
                elementName = "suggested_challenges",
                pageName = "home",
            ),
            prefs = GateSimulator.Prefs(),
        )

        assertEquals(GateSimulator.Outcome.HIDDEN, outcome)
        assertEquals(
            "a name match must only consult the global veto",
            listOf(MODULAR_PROMO_PREF_KEY),
            simulator.preferenceReads(),
        )
    }

    @Test
    fun `gate consults both vetoes for a module that matches both rule sets`() {
        val simulator = GateSimulator(buildModularUpsellGateSmali())

        val outcome = simulator.run(
            module = GateSimulator.Module(
                moduleType = SUGGESTION_CAROUSEL_TYPE,
                parentPresent = true,
                elementName = "suggested_challenges",
                pageName = "home",
            ),
            prefs = GateSimulator.Prefs(),
        )

        assertEquals(GateSimulator.Outcome.HIDDEN, outcome)
        val reads = simulator.preferenceReads()
        assertEquals(
            "a module matching both rule sets must consult exactly two vetoes",
            2,
            reads.size,
        )
        assertEquals(
            "a module matching both rule sets must consult both vetoes",
            setOf("morphe.hide.$SUGGESTION_CAROUSEL_TYPE", MODULAR_PROMO_PREF_KEY),
            reads.toSet(),
        )
    }

    /**
     * A module can match BOTH rule sets: its type is upsell-shaped and the
     * server named it as a promo. The two vetoes then both apply, and the
     * user has to be able to turn the module back on with either toggle.
     *
     * With an OR-combination the default-true global veto silently overrode
     * the per-type override, so the Extra Settings row for that module type
     * did nothing and turning the global "hide promos" toggle off did not
     * bring the module back either.
     */
    @Test
    fun `gate shows a doubly-matched module when its per-type veto is off`() {
        val simulator = GateSimulator(buildModularUpsellGateSmali())

        val outcome = simulator.run(
            module = GateSimulator.Module(
                moduleType = SUGGESTION_CAROUSEL_TYPE,
                parentPresent = true,
                elementName = "suggested_challenges",
                pageName = "home",
            ),
            prefs = GateSimulator.Prefs(
                mapOf("morphe.hide.$SUGGESTION_CAROUSEL_TYPE" to false),
            ),
        )

        assertEquals(GateSimulator.Outcome.SHOWN, outcome)
    }

    @Test
    fun `gate shows a doubly-matched module when the global veto is off`() {
        val simulator = GateSimulator(buildModularUpsellGateSmali())

        val outcome = simulator.run(
            module = GateSimulator.Module(
                moduleType = SUGGESTION_CAROUSEL_TYPE,
                parentPresent = true,
                elementName = "suggested_challenges",
                pageName = "home",
            ),
            prefs = GateSimulator.Prefs(mapOf(MODULAR_PROMO_PREF_KEY to false)),
        )

        assertEquals(GateSimulator.Outcome.SHOWN, outcome)
    }

    @Test
    fun `gate shows a type-matched module when its own veto is off`() {
        val simulator = GateSimulator(buildModularUpsellGateSmali())

        val outcome = simulator.run(
            module = GateSimulator.Module(
                moduleType = SUGGESTION_CAROUSEL_TYPE,
                parentPresent = true,
                elementName = "feed",
                pageName = "home",
            ),
            prefs = GateSimulator.Prefs(
                mapOf("morphe.hide.$SUGGESTION_CAROUSEL_TYPE" to false),
            ),
        )

        assertEquals(GateSimulator.Outcome.SHOWN, outcome)
    }

    @Test
    fun `gate shows a name-matched module when the global veto is off`() {
        val simulator = GateSimulator(buildModularUpsellGateSmali())

        val outcome = simulator.run(
            module = GateSimulator.Module(
                moduleType = "training-plan",
                parentPresent = true,
                elementName = "suggested_challenges",
                pageName = "home",
            ),
            prefs = GateSimulator.Prefs(mapOf(MODULAR_PROMO_PREF_KEY to false)),
        )

        assertEquals(GateSimulator.Outcome.SHOWN, outcome)
    }

    @Test
    fun `gate never reaches a name getter without a parent entry`() {
        val simulator = GateSimulator(buildModularUpsellGateSmali())

        // The fake module throws from getElement()/getPage() when there is no
        // parent entry, exactly like the real API. A gate that reached a name
        // getter here would blow up instead of silently passing.
        val outcome = simulator.run(
            module = GateSimulator.Module(
                moduleType = "training-plan",
                parentPresent = false,
            ),
            prefs = GateSimulator.Prefs(),
        )

        assertEquals(GateSimulator.Outcome.SHOWN, outcome)
        assertEquals(
            "a parentless module must not consult any veto",
            emptyList<String>(),
            simulator.preferenceReads(),
        )
    }

    /**
     * The name set's "promo" rule is an exact match.
     *
     * An element named "promo_banner" is not one of De-Vanced's promo keys,
     * so the gate has to leave it alone. A CONTAINS rule would hide it, and
     * that over-match was invisible to the emitted-operator assertion because
     * the emitted operator followed the declared one.
     */
    @Test
    fun `gate leaves a suffixed promo element name alone`() {
        val simulator = GateSimulator(buildModularUpsellGateSmali())

        val outcome = simulator.run(
            module = GateSimulator.Module(
                moduleType = "training-plan",
                parentPresent = true,
                elementName = "promo_banner",
                pageName = "home",
            ),
            prefs = GateSimulator.Prefs(),
        )

        assertEquals(GateSimulator.Outcome.SHOWN, outcome)
        assertEquals(
            "an element that does not match a name rule must not consult a veto",
            emptyList<String>(),
            simulator.preferenceReads(),
        )
    }

    /**
     * The gate bails out when there is no application.
     *
     * `ActivityThread.currentApplication()` can be null very early in the
     * process lifetime, and the gate has to show the module in that case
     * rather than dereference null — and it must not consult a preference it
     * has no preferences object for.
     */
    @Test
    fun `gate shows the module when there is no application`() {
        val simulator = GateSimulator(buildModularUpsellGateSmali())

        val outcome = simulator.run(
            module = GateSimulator.Module(
                moduleType = SUGGESTION_CAROUSEL_TYPE,
                parentPresent = true,
                elementName = "feed",
                pageName = "home",
            ),
            prefs = GateSimulator.Prefs(),
            applicationPresent = false,
        )

        assertEquals(GateSimulator.Outcome.SHOWN, outcome)
        assertEquals(
            "without an application there are no preferences to consult",
            emptyList<String>(),
            simulator.preferenceReads(),
        )
    }
}
