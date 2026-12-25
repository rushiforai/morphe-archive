package app.hushmessenger.patches.controls

import app.hushmessenger.patches.MessengerTarget
import app.hushmessenger.tools.recordableHooks
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

/** Controls whose hook count follows where Redex copied one flag read, so it differs between 591's mappings. */
private val INLINED_READS = setOf(OLD_ICONS)

class ControlProfileTest {
    @AfterTest fun reset() {
        activeProfile = SYNTHETIC_PROFILE
    }

    @Test fun eachBuildListsTheSameControlsWithTheSameNumberOfHooks() {
        for (profile in controlProfiles.values) {
            assertEquals(BASE_PROFILE.hooks.keys, profile.hooks.keys)
            for (key in BASE_PROFILE.hooks.keys - INLINED_READS) {
                assertEquals(BASE_PROFILE.hooks.getValue(key).size, profile.hooks.getValue(key).size, key)
            }
            assertEquals(ExpectedTotals.HOOKS_591, profile.hooks.filterKeys { it !in INLINED_READS }.values.sumOf { it.size })
        }
        // 591 reads each of the redesign's two flags in a getter of its own, which the renderer calls by id (#348).
        assertEquals(2, BASE_PROFILE.hooks.getValue(EMOJI_DRAWER).size)
        // Keep the old icons hooks every method that reads the redrawn icon set's flag: four mappings read it in 14,
        // and two, where Redex copied the getter into one more caller, in 15 (#386).
        assertEquals(listOf(14, 14, 14, 14, 15, 15), controlProfiles.values.distinct().map { it.hooks.getValue(OLD_ICONS).size }.sorted())
    }

    @Test fun theVersionCodePicksTheProfile() {
        assertEquals(MessengerTarget.VERSION_CODES.toSet(), controlProfiles.keys)
        assertSame(PROFILE_348119500, BASE_PROFILE)
        // 590's builds are no longer supported, so they get the base profile, whose exact hooks then refuse them.
        for (code in listOf("348119500", "348023504", "348023594", null)) {
            assertSame(BASE_PROFILE, controlProfileFor(code))
        }
        // 591's 23 builds share 6 mappings, no arm64 build with an armeabi-v7a one.
        assertEquals(6, controlProfiles.values.distinct().size)
        for ((code, profile) in controlProfiles) {
            val shared = controlProfiles.filterValues { it === profile }.keys
            assertEquals(1, shared.map { MessengerTarget.ABIS.getValue(it) }.distinct().size, "$code")
        }
        val profiles = controlProfiles + (348000001 to SYNTHETIC_PROFILE)
        assertSame(SYNTHETIC_PROFILE, controlProfileFor("348000001", profiles))
        assertSame(BASE_PROFILE, controlProfileFor("348119500", profiles))
    }

    @Test fun aSecondVersionNameUsesItsOwnBuildsProfile() {
        val versions = MessengerTarget.VERSIONS + ("591.0.0.1.91" to listOf(348000001))
        val profiles = controlProfiles + (348000001 to SYNTHETIC_PROFILE)
        assertSame(SYNTHETIC_PROFILE, controlProfileFor("348000001", profiles))
        assertSame(BASE_PROFILE, controlProfileFor("348119500", profiles))
        val found = mapOf("ad_context_banner" to SYNTHETIC_PROFILE.hooks.getValue("ad_context_banner").map { id ->
            fixtureMethod(id, "const/4 v0, 0x0\nreturn v0")
        })
        activeProfile = controlProfileFor("348000001", profiles)
        validateControls(found, setOf("ad_context_banner"), versions)
        activeProfile = controlProfileFor("348119500", profiles)
        val failure = assertFailsWith<PatchException> { validateControls(found, setOf("ad_context_banner"), versions) }
        assertContains(failure.message.orEmpty(),
            "Use an unmodified Messenger ${MessengerTarget.supportedApks()} or 591.0.0.1.91 APK (version code 348000001).")
    }

    @Test fun validationFollowsTheActiveBuild() {
        fun found(ids: Set<String>) = mapOf("ad_context_banner" to ids.map { id ->
            fixtureMethod(id, "const/4 v0, 0x0\nreturn v0")
        })
        activeProfile = BASE_PROFILE
        val base = found(BASE_PROFILE.hooks.getValue("ad_context_banner"))
        val other = found(SYNTHETIC_PROFILE.hooks.getValue("ad_context_banner"))
        validateControls(base, setOf("ad_context_banner"))
        assertFailsWith<PatchException> { validateControls(other, setOf("ad_context_banner")) }
        activeProfile = SYNTHETIC_PROFILE
        validateControls(other, setOf("ad_context_banner"))
        assertFailsWith<PatchException> { validateControls(base, setOf("ad_context_banner")) }
    }

    @Test fun theSameClassesPassDiscoveryAndValidationOnlyForTheBuildTheyMatch() {
        val banner = pluginGates.getValue(AD_CONTEXT_BANNER).anchors.single()
        val gate = fixtureMethod(SYNTHETIC_AD_BANNER_GATE, pluginBody(banner))
        val classes = listOf(fixtureClass(gate.definingClass, listOf(gate)))
        for (profile in listOf(SYNTHETIC_PROFILE, BASE_PROFILE)) {
            activeProfile = profile
            val found = findControls(classes)
            assertEquals(BASE_PROFILE.hooks.keys, found.keys)
            assertEquals(listOf(SYNTHETIC_AD_BANNER_GATE), found.getValue(AD_CONTEXT_BANNER).map { it.hookId() })
            if (profile === SYNTHETIC_PROFILE) validateControls(found, setOf(AD_CONTEXT_BANNER))
            else assertFailsWith<PatchException> { validateControls(found, setOf(AD_CONTEXT_BANNER)) }
        }
    }

    private val builder = "Lcom/google/common/collect/ImmutableList${'$'}Builder;"
    private val addAll = "$builder->addAll(Ljava/lang/Iterable;)$builder"
    private val build = "$builder->build()Lcom/google/common/collect/ImmutableList;"
    private val copy = "LX/35T;->A01(${builder}Ljava/lang/Iterable;)Lcom/google/common/collect/ImmutableList;"

    // Shaped like 587's BaseXappComposerConfigurationFactory.A0R, where one static call takes the fresh builder and the
    // local list, adds it all and builds, and the method returns the built list, as 583 did. [addAllCopy] is 588's
    // A0Y instead: the builder's own addAll, then its build.
    private fun inlineTabs(
        extraCopy: Boolean = false,
        branchIntoCopy: Boolean = false,
        switchIntoCopy: Boolean = false,
        catchIntoCopy: Boolean = false,
        addAllCopy: Boolean = false,
        rangeCopy: Boolean = false,
        apart: Boolean = false,
        otherBuilder: Boolean = false,
    ) = fixtureMethod("$COMPOSER_FACTORY->A0S()$IMMUTABLE_LIST", """
            new-instance v12, Ljava/util/ArrayList;
            invoke-direct {v12}, Ljava/util/ArrayList;-><init>()V
            const/4 v4, 0x0
            ${if (branchIntoCopy) "if-eqz v4, :copy" else "nop"}
            ${if (switchIntoCopy) "packed-switch v4, :cases" else "nop"}
            invoke-static {}, Lcom/google/common/collect/ImmutableList;->builder()$builder
            move-result-object v2
            :copy
            ${when {
                addAllCopy -> "invoke-virtual {v2, v12}, $addAll\ninvoke-virtual {v2}, $build"
                rangeCopy -> "move-object/from16 v3, v12\ninvoke-static/range {v2 .. v3}, $copy"
                apart -> "const/4 v4, 0x0\ninvoke-static {v2, v12}, $copy"
                otherBuilder -> "invoke-static {v12, v2}, $copy"
                else -> "invoke-static {v2, v12}, $copy"
            }}
            move-result-object v3
            ${if (extraCopy) "invoke-static {v2, v12}, $copy" else "nop"}
            sget-object v0, $AVATAR_TAB_EVENT->A00:$AVATAR_TAB_EVENT
            return-object v3
            ${if (switchIntoCopy) ":cases\n.packed-switch 0x1\n:copy\n.end packed-switch" else ""}
        """.trimIndent(), registers = 16).apply {
            // Instruction snippets carry no try blocks, so the handler is added directly.
            if (catchIntoCopy) implementation!!.run {
                val copyIndex = instructions.indexOfFirst { (it as? ReferenceInstruction)?.reference.toString() == copy }
                addCatch(newLabelForIndex(2), newLabelForIndex(4), newLabelForIndex(copyIndex))
            }
        }

    @Test fun anInlineTabListIsFilteredJustBeforeItsOneCopyAddsIt() {
        val method = inlineTabs()
        val copyIndex = method.implementation!!.instructions.indexOfFirst {
            (it as? ReferenceInstruction)?.reference.toString() == copy
        }
        method.injectKeyboardTabsInline()
        val call = method.getInstruction(copyIndex)
        assertEquals(Opcode.INVOKE_STATIC_RANGE, call.opcode)
        assertEquals("$SETTINGS->removeAvatarTabs(Ljava/lang/Iterable;)V", (call as ReferenceInstruction).reference.toString())
        // The hook gets the Iterable (v12), not the Builder (v2).
        val range = call as com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
        assertEquals(12, range.startRegister)
        assertEquals(1, range.registerCount)
        assertEquals(copy, (method.getInstruction(copyIndex + 1) as ReferenceInstruction).reference.toString())
    }

    @Test fun anInlineTabListWithTwoCopiesOrAJumpIntoTheCopyIsRefused() {
        assertFailsWith<PatchException> { inlineTabs(extraCopy = true).injectKeyboardTabsInline() }
        assertFailsWith<PatchException> { inlineTabs(branchIntoCopy = true).injectKeyboardTabsInline() }
        assertFailsWith<PatchException> { inlineTabs(switchIntoCopy = true).injectKeyboardTabsInline() }
        assertFailsWith<PatchException> { inlineTabs(catchIntoCopy = true).injectKeyboardTabsInline() }
    }

    @Test fun a588TabListAddedThroughTheBuildersAddAllIsFilteredJustBeforeIt() {
        val method = inlineTabs(addAllCopy = true)
        val addAt = method.implementation!!.instructions.indexOfFirst {
            (it as? ReferenceInstruction)?.reference.toString() == addAll
        }
        method.injectKeyboardTabsInline()
        val call = method.getInstruction(addAt)
        assertEquals("$SETTINGS->removeAvatarTabs(Ljava/lang/Iterable;)V", (call as ReferenceInstruction).reference.toString())
        assertEquals(12, (call as com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction).startRegister)
        assertEquals(addAll, (method.getInstruction(addAt + 1) as ReferenceInstruction).reference.toString())
    }

    @Test fun compatToolRecordsTheTabListOnlyWhereThePatchCanFilterIt() {
        // The patch finds the method, then validates it just before its edit; CompatTool records it only through that check.
        fun takenBy(method: com.android.tools.smali.dexlib2.iface.Method): Pair<Boolean, Boolean> {
            val classes = listOf(fixtureClass(COMPOSER_FACTORY, listOf(method)))
            val found = findControls(classes)["avatar_tabs"].orEmpty()
            val patch = found.size == 1 && runCatching { (found.single() as MutableMethod).validateKeyboardTabsInline() }.isSuccess
            return patch to recordableHooks(classes, "avatar_tabs").isNotEmpty()
        }
        assertEquals(true to true, takenBy(inlineTabs()))
        assertEquals(true to true, takenBy(inlineTabs(addAllCopy = true)))
        for ((name, refused) in mapOf(
            "two copies" to inlineTabs(extraCopy = true), "a branch into the copy" to inlineTabs(branchIntoCopy = true),
            "a switch case into the copy" to inlineTabs(switchIntoCopy = true), "a catch into the copy" to inlineTabs(catchIntoCopy = true),
            "the range form" to inlineTabs(rangeCopy = true),
            "a copy apart from its builder" to inlineTabs(apart = true), "the builder in the list's place" to inlineTabs(otherBuilder = true),
        )) assertEquals(false to false, takenBy(refused), name)
    }
}
