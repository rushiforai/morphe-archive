package app.hushmessenger.patches.controls

import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderPackedSwitchPayload
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.*
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import org.junit.jupiter.api.AfterEach
import kotlin.test.*
import org.junit.jupiter.api.Tag
import app.hushmessenger.patches.StockFixtureCache

class CommunityInboxTest {
    @AfterEach fun reset() { activeProfile = SYNTHETIC_PROFILE }
    private fun body(m: Method) = m.implementation!!.instructions.toList()
    private fun reference(i: Instruction) = (i as? ReferenceInstruction)?.reference
    private fun structural(i: Instruction) = listOf(i.opcode, reference(i), (i as? OneRegisterInstruction)?.registerA,
        (i as? TwoRegisterInstruction)?.registerB, (i as? NarrowLiteralInstruction)?.narrowLiteral)

    @Test fun fixtureUsesRecordedStockIdentitiesEvenWhenTheCompiledProfileDrifts() {
        val field = ControlProfile::class.java.getDeclaredField("nativeCommunityInbox").apply { isAccessible = true }
        for (profile in controlProfiles.values.toSet()) {
            activeProfile = profile
            val original = profile.nativeCommunityInbox
            try {
                field.set(profile, original.replaceFirst("->", "->changed_"))
                val contract = assertNotNull(findCommunityInbox(communityInboxFixture()))
                assertEquals(original, contract.identity, "The fixture must not repeat the changed compiled contract")
                assertFailsWith<PatchException> {
                    injectCommunityInbox(contract, contract.render as MutableMethod,
                        communityStub(JOINED_COMMUNITY_ROW), communityStub(MAIN_INBOX_SCOPE))
                }
            } finally { field.set(profile, original) }
        }
    }

    @Test fun backwardPathsMustReplaceScratchRegistersBeforeReadingThem() {
        for (register in listOf(0, 3)) for (overwritten in listOf(false, true)) for (branch in listOf("goto", "if", "switch")) {
            val classes = communityInboxFixture()
            val contract = assertNotNull(findCommunityInbox(classes))
            val render = contract.render as MutableMethod
            val at = render.communityReadSite(contract.capturedScope)
            render.replaceInstruction(49, "invoke-static {v$register}, LX/Consumer;->accept(Ljava/lang/Object;)V")
            if (overwritten) render.replaceInstruction(48, "const/4 v$register, 0x0")
            val implementation = render.implementation!!
            val target = implementation.newLabelForIndex(48)
            // v0 is written again for the viewport callback, so its backward path has to leave before that read.
            val from = if (register == 0) at + 2 else at + 15
            when (branch) {
                "goto" -> implementation.replaceInstruction(from, BuilderInstruction10t(Opcode.GOTO, target))
                "if" -> implementation.replaceInstruction(from, BuilderInstruction21t(Opcode.IF_EQZ, 2, target))
                "switch" -> {
                    val payloadAt = (at + 17..at + 18).first { body(render).take(it).sumOf { i -> i.codeUnits } % 2 == 0 }
                    val payload = implementation.newLabelForIndex(payloadAt)
                    implementation.replaceInstruction(payloadAt, BuilderPackedSwitchPayload(0, listOf(target)))
                    implementation.replaceInstruction(from, BuilderInstruction31t(Opcode.PACKED_SWITCH, 2, payload))
                }
            }
            val before = body(render).map(::structural)
            if (overwritten) assertNotNull(findCommunityInbox(classes))
            else assertNull(findCommunityInbox(classes), "v$register is live through a backward $branch")
            assertEquals(before, body(render).map(::structural))
        }
    }

    @Test fun bothProjectionPathsRestoreTheNativeListType() {
        val contract = assertNotNull(findCommunityInbox(communityInboxFixture()))
        val render = contract.render as MutableMethod
        val at = render.communityReadSite(contract.capturedScope)
        injectCommunityInbox(contract, render, communityStub(JOINED_COMMUNITY_ROW), communityStub(MAIN_INBOX_SCOPE))
        val code = body(render)
        assertEquals(at + 9, code.branchTarget(at + 6))
        assertEquals(Opcode.CHECK_CAST, code[at + 9].opcode)
        assertEquals(15, (code[at + 9] as OneRegisterInstruction).registerA)
        assertEquals(IMMUTABLE_LIST, reference(code[at + 9]).toString())
    }

    @Test fun theClosureFiltersTheListInV15AndUsesV0AndV3AsScratch() {
        val contract = assertNotNull(findCommunityInbox(communityInboxFixture()))
        val render = contract.render as MutableMethod
        val at = render.communityReadSite(contract.capturedScope)
        assertEquals(60, at)
        injectCommunityInbox(contract, render, communityStub(JOINED_COMMUNITY_ROW), communityStub(MAIN_INBOX_SCOPE))
        val code = body(render)
        val filter = code[at + 3] as FiveRegisterInstruction
        assertEquals(listOf(15, 0, 3), listOf(filter.registerC, filter.registerD, filter.registerE))
        assertEquals(Opcode.CHECK_CAST, code[at + 9].opcode)
        assertEquals(15, (code[at + 9] as OneRegisterInstruction).registerA)
        // The sink still takes the filtered v15 as its list, and the callback and data key still come from their own reads.
        assertEquals(listOf(18, 1), (code[at + 20] as TwoRegisterInstruction).let { listOf(it.registerA, it.registerB) })
        assertEquals(listOf(16, 0), (code[at + 21] as TwoRegisterInstruction).let { listOf(it.registerA, it.registerB) })
        assertEquals(15, (code[at + 22] as RegisterRangeInstruction).startRegister + 9)

        // v0 is scratch only because the closure writes it again before the sink reads it.
        val live = communityInboxFixture()
        val liveRender = assertNotNull(findCommunityInbox(live)).render as MutableMethod
        liveRender.replaceInstruction(67, "nop")
        assertNull(findCommunityInbox(live))
    }

    /**
     * The synthetic profile in 586's family B shape: the scope getter moves from the loader to the loader's
     * coordinator (347215273 named `LX/1zk;->A01()`), and the three key test IDs go. 591's builds only lose the IDs.
     */
    private fun familyBProfile() = SYNTHETIC_PROFILE.run {
        val parts = nativeCommunityInbox.split('|')
        val coordinatorGetter = "${parts[13].substringAfter(':')}->A01()${parts[2].substringAfter(')')}"
        val inlined = (parts.take(2) + coordinatorGetter + parts.subList(3, 6) + parts.drop(9)).joinToString("|")
        ControlProfile(hooks, pluginSentinel, preferenceGetter, peopleKey, peopleFlagCheck, subtabsSupplier, browserPreferenceKey,
            browserPreferenceIndex, bubbleCapabilityGetter, bubbleRolloutGetter, nativeBubbleRoutes, inlined)
    }

    @Test fun familyBFiltersTheListInV2AndKeepsTheSectionBuilderInV3() {
        // 586's family B inlined the section builder's helpers, the switch's loader getter and the joined key test. A later build may again.
        activeProfile = familyBProfile()
        val classes = communityInboxFixture()
        val contract = assertNotNull(findCommunityInbox(classes))
        assertEquals(15, contract.identity.split('|').size)
        assertEquals(activeProfile.nativeCommunityInbox, contract.identity)
        validateControls(mirroredControls(classes), setOf(COMMUNITY_INBOX))
        val render = contract.render as MutableMethod
        val at = render.communityReadSite(contract.capturedScope)
        assertEquals(76, at)
        val helpers = injectCommunityInbox(contract, render, communityStub(JOINED_COMMUNITY_ROW), communityStub(MAIN_INBOX_SCOPE))
        val code = body(render)
        val filter = code[at + 3] as FiveRegisterInstruction
        assertEquals(listOf(2, 0, 1), listOf(filter.registerC, filter.registerD, filter.registerE))
        assertEquals(Opcode.CHECK_CAST, code[at + 9].opcode)
        assertEquals(2, (code[at + 9] as OneRegisterInstruction).registerA)
        // The renderer still takes the filtered v2 as its list, and the builder in v3 is never written.
        assertEquals(listOf(18, 2), (code[at + 20] as TwoRegisterInstruction).let { listOf(it.registerA, it.registerB) })
        assertTrue(code.subList(at + 1, at + 10).none { (it as? OneRegisterInstruction)?.registerA == 3 })
        exerciseTypedHelpers(classes.flatMap { it.methods } + helpers, contract)
        exerciseNativeListProjection(render, at)

        // v1 is scratch only because the closure writes the viewport callback into it before the sink reads it.
        val live = communityInboxFixture()
        (assertNotNull(findCommunityInbox(live)).render as MutableMethod).replaceInstruction(83, "nop")
        assertNull(findCommunityInbox(live))
        // The inlined key test has to compare both community types, not one of them twice.
        val twice = communityInboxFixture()
        twice.flatMap { it.methods }.single { it.hookId() == contract.joined }.replaceInstruction(5, "sget-object v0, LX/KeyKind;->channel:LX/KeyKind;")
        assertNull(findCommunityInbox(twice))
        assertFailsWith<PatchException> { validateControls(mirroredControls(twice), setOf(COMMUNITY_INBOX)) }
    }

    @Test fun theArmeabiSwitchIsTakenOnlyInItsExactShape() {
        val inbox = assertNotNull(findCommunityInbox(communityInboxFixture(trimmedSwitch = true)))
        assertEquals(assertNotNull(findCommunityInbox(communityInboxFixture())).identity, inbox.identity)
        validateControls(mirroredControls(communityInboxFixture(trimmedSwitch = true)), setOf(COMMUNITY_INBOX))
        val switchId = inbox.identity.split('|')[3]
        val life = inbox.folderPath[3].substringAfter(':')
        val builder = "LX/InboxBuilder;"
        val changes = mapOf<String, MutableMethod.() -> Unit>(
            // 41 is one build's length, not the end of a range.
            "one longer" to { addInstruction(35, "nop") },
            "one shorter" to { removeInstruction(35) },
            "flag stored" to { replaceInstruction(29, "iput-boolean v0, v1, $builder->flag:Z") },
            "no apply" to { replaceInstruction(30, "nop") },
            "apply on the config" to { replaceInstruction(30, "invoke-virtual {v2, v1}, $life->apply($builder)V") },
            "apply swapped" to { replaceInstruction(30, "invoke-static {v1, v2}, $builder->apply($life$builder)V") },
            "apply of another type" to { replaceInstruction(30, "invoke-static {v2, v1}, $builder->apply(${life}LX/Other;)V") },
            "apply that answers" to { replaceInstruction(30, "invoke-static {v2, v1}, $builder->apply($life$builder)Z") },
            "config not made here" to { replaceInstruction(22, "nop") },
            "no return after it" to { replaceInstruction(33, "nop") },
            "tail that returns" to { replaceInstruction(40, "return-void") })
        for ((change, edit) in changes) {
            val classes = communityInboxFixture(trimmedSwitch = true)
            (classes.flatMap { it.methods }.single { it.hookId() == switchId } as MutableMethod).edit()
            val before = classes.flatMap { it.methods }.associate { it.hookId() to body(it).map(::structural) }
            assertNull(findCommunityInbox(classes), change)
            assertFailsWith<PatchException>(change) { validateControls(mirroredControls(classes), setOf(COMMUNITY_INBOX)) }
            assertEquals(before, classes.flatMap { it.methods }.associate { it.hookId() to body(it).map(::structural) }, change)
        }
    }

    @Test fun theSecondListReadIsTakenOnlyAt60() {
        assertNotNull(findCommunityInbox(communityInboxFixture(secondRead = 60)))
        // 588 read the list at 63 (the search icon flag asked inline). Every recorded build refuses a read elsewhere, and discovery fails before anything changes.
        // A family B fixture moves its read at 76 by the same amount, so it lands at 75, 77 and 79.
        for (profile in listOf(SYNTHETIC_PROFILE, familyBProfile()) + controlProfiles.values.toSet()) {
            activeProfile = profile
            for (secondRead in listOf(59, 61, 63)) {
                val classes = communityInboxFixture(secondRead = secondRead)
                val before = classes.flatMap { it.methods }.associate { it.hookId() to body(it).map(::structural) }
                assertNull(findCommunityInbox(classes), "read at $secondRead")
                assertFailsWith<PatchException> { validateControls(mirroredControls(classes), setOf(COMMUNITY_INBOX)) }
                assertEquals(before, classes.flatMap { it.methods }.associate { it.hookId() to body(it).map(::structural) })
            }
        }
    }

    @Test fun theCommunityCheckAsksTheKeysChannelTestThenComparesTheAnnouncementType() {
        val contract = assertNotNull(findCommunityInbox(communityInboxFixture()))
        // The identity names the key's channel test after the check that calls it.
        assertEquals(SYNTHETIC_PROFILE.nativeCommunityInbox, contract.identity)
        assertEquals(18, contract.identity.split('|').size)
        // 583 and 584 compared both types inline, with no channel test. That isn't taken.
        assertNull(findCommunityInbox(communityInboxFixture(inlineCheck = true)))
        // The check must ask the channel test, then compare the key's type with the announcement channel, and nothing else.
        val kind = "Lcom/facebook/messaging/model/threadkey/ThreadKey;->kind:LX/KeyKind;"
        val channel = SYNTHETIC_PROFILE.nativeCommunityInbox.split('|')[8]
        fun split(type: String = "announcement", jump: String = "if-nez", register: Int = 1, field: String = kind, call: String = channel) = """
            invoke-virtual {p0}, $call
            move-result v0
            $jump v0, :yes
            iget-object v1, p0, $field
            sget-object v0, LX/KeyKind;->$type:LX/KeyKind;
            if-eq v$register, v0, :yes
            const/4 v0, 0x0
            return v0
            :yes
            const/4 v0, 0x1
            return v0
        """.trimIndent()
        fun test(type: String = "channel", jump: String = "if-ne", field: String = kind) = """
            iget-object v1, p0, $field
            sget-object v0, LX/KeyKind;->$type:LX/KeyKind;
            $jump v1, v0, :no
            const/4 v0, 0x1
            return v0
            :no
            const/4 v0, 0x0
            return v0
        """.trimIndent()
        assertNotNull(findCommunityInbox(communityInboxFixture(anyBody = split(), channelBody = test())))
        assertNull(findCommunityInbox(communityInboxFixture(anyBody = split(type = "channel"))))
        assertNull(findCommunityInbox(communityInboxFixture(anyBody = split(jump = "if-eqz"))))
        assertNull(findCommunityInbox(communityInboxFixture(anyBody = split(register = 2))))
        // The call has to reach the key's own channel test, and that test has to compare with the channel type alone.
        assertNull(findCommunityInbox(communityInboxFixture(anyBody = split(call = "LX/OtherKey;->A1W()Z"))))
        assertNull(findCommunityInbox(communityInboxFixture(anyBody = split(call = channel.replace("A1W", "A1X")))))
        assertNull(findCommunityInbox(communityInboxFixture(channelBody = test(type = "announcement"))))
        assertNull(findCommunityInbox(communityInboxFixture(channelBody = test(jump = "if-eq"))))
        // The type has to come from the key's own field, in both methods, not another class's or a field the key doesn't have.
        for (field in listOf("LX/OtherKey;->kind:LX/KeyKind;", kind.replace("->kind", "->other"))) {
            assertNull(findCommunityInbox(communityInboxFixture(anyBody = split(field = field))), field)
            assertNull(findCommunityInbox(communityInboxFixture(channelBody = test(field = field))), field)
        }
        // Every recorded build refuses the inline form too, and discovery fails before anything changes.
        for (profile in controlProfiles.values.toSet()) {
            activeProfile = profile
            val classes = communityInboxFixture(inlineCheck = true)
            assertNull(findCommunityInbox(classes))
            assertFailsWith<PatchException> { validateControls(mirroredControls(classes), setOf(COMMUNITY_INBOX)) }
        }
    }

    @Test fun everySupportedBuildsRecordedIdsConnectThroughTheClosure() {
        for (profile in controlProfiles.values.toSet()) {
            activeProfile = profile
            val classes = communityInboxFixture()
            val contract = assertNotNull(findCommunityInbox(classes))
            assertEquals(profile.nativeCommunityInbox, contract.identity)
            validateControls(mirroredControls(classes), setOf(COMMUNITY_INBOX))
            val render = contract.render as MutableMethod
            val untouched = classes.flatMap { it.methods }.filter { it !== render }.associate { it.hookId() to body(it).map(::structural) }
            injectCommunityInbox(contract, render, communityStub(JOINED_COMMUNITY_ROW), communityStub(MAIN_INBOX_SCOPE))
            assertEquals(untouched, classes.flatMap { it.methods }.filter { it !== render }.associate { it.hookId() to body(it).map(::structural) })
        }
    }

    @Test fun theClosureConnectsTheNativeMembershipAndMainOnlyRendererBeforeEditing() {
        for (profile in listOf(SYNTHETIC_PROFILE)) {
            activeProfile = profile
            val classes = communityInboxFixture()
            val contract = assertNotNull(findCommunityInbox(classes))
            assertEquals(profile.nativeCommunityInbox, contract.identity)
            validateControls(mirroredControls(classes), setOf(COMMUNITY_INBOX))
            val render = contract.render as MutableMethod
            val before = body(render).map(::structural)
            val firstRead = body(render)[5]
            val at = render.communityReadSite(contract.capturedScope)
            val untouched = classes.flatMap { it.methods }.filter { it !== render }.associate { it.hookId() to body(it).map(::structural) }
            val helpers = injectCommunityInbox(contract, render, communityStub(JOINED_COMMUNITY_ROW), communityStub(MAIN_INBOX_SCOPE))
            val after = body(render)
            assertEquals(before, after.filterIndexed { index, _ -> index !in at + 1..at + 9 }.map(::structural))
            assertSame(firstRead, after[5])
            assertEquals(contract.capturedPrefix, reference(after[at + 1]).toString())
            assertEquals(contract.capturedScope, reference(after[at + 2]).toString())
            assertEquals("$SETTINGS->filterJoinedCommunityInboxRows(Ljava/util/List;Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/List;", reference(after[at + 3]).toString())
            assertEquals(Opcode.MOVE_RESULT_OBJECT, after[at + 4].opcode)
            assertEquals(15, (after[at + 4] as OneRegisterInstruction).registerA)
            assertEquals("${render.definingClass}->\$inboxUnitItems:$IMMUTABLE_LIST", reference(after[at + 5]).toString())
            assertEquals(at + 9, after.branchTarget(at + 6))
            assertEquals(COMMUNITY_LIST_COPY, reference(after[at + 7]).toString())
            assertEquals(Opcode.MOVE_RESULT_OBJECT, after[at + 8].opcode)
            assertEquals(untouched, classes.flatMap { it.methods }.filter { it !== render }.associate { it.hookId() to body(it).map(::structural) })
            assertEquals(setOf(JOINED_COMMUNITY_ROW, MAIN_INBOX_SCOPE), helpers.map { it.hookId() }.toSet())
            exerciseTypedHelpers(classes.flatMap { it.methods } + helpers, contract)
            exerciseNativeListProjection(render, at)
        }
    }

    @Test fun changedSnapshotScopePredicateAndForeignSearchCallerFailBeforeMutation() {
        for (change in listOf("enum_init", "channel_field", "snapshot", "scope", "loader_tail", "loader_receiver", "loader_field", "first_read", "list_written", "predicate", "null_key", "foreign_search", "captured_write", "branch", "folder_path", "folder_getter", "scratch0", "scratch3", "scratch_one", "scratch_wide", "session_slot", "sink_slot")) {
            val classes = communityInboxFixture().toMutableList()
            val valid = assertNotNull(findCommunityInbox(classes))
            val ids = valid.identity.split('|')
            val update = classes.flatMap { it.methods }.single { it.hookId() == ids[0] }
            val renderer = valid.render as MutableMethod
            val at = renderer.communityReadSite(valid.capturedScope)
            when (change) {
                "enum_init" -> classes.single { it.type == valid.requests.substringBefore("->") }.methods.removeIf { it.name == "<clinit>" }
                "channel_field" -> classes.flatMap { it.methods }.single { it.hookId() == ids[8] }.replaceInstruction(0, "const-string v1, \"changed\"")
                "snapshot" -> update.replaceInstruction(58, "move-object/from16 v26, v2")
                "scope" -> update.replaceInstruction(111, "const/16 v23, 0x0")
                // The loader's null test has to throw, and the field it tests has to be the one the getter is called on.
                "loader_tail" -> update.replaceInstruction(199, "return-void")
                "loader_receiver" -> update.replaceInstruction(108, "iget-object v5, v13, ${valid.folderPath[1]}")
                "loader_field" -> update.replaceInstruction(108, "iget-object v4, v13, ${valid.folderPath[1].substringBeforeLast(':')}:LX/OtherLoader;")
                "first_read" -> renderer.replaceInstruction(6, "invoke-virtual {v1}, Ljava/util/AbstractCollection;->isEmpty()Z")
                "list_written" -> renderer.replaceInstruction(at + 11, "move-object/from16 v15, v0")
                // 587's sink took the list as its twelfth argument.
                "sink_slot" -> renderer.replaceInstruction(at + 13, "invoke-static/range {v6 .. v18}, LX/Section;->build(LX/Session;LX/Scope;" +
                    "LX/Observer;LX/Binder;LX/Header;LX/Footer;LX/Loading;LX/Theme;LX/Publisher;Ljava/lang/String;Ljava/lang/String;" +
                    "${IMMUTABLE_LIST}Lkotlin/jvm/functions/Function1;)LX/Section;")
                "predicate" -> classes.flatMap { it.methods }.single { it.hookId() == ids[5] }.replaceInstruction(7, "const/4 v1, 0x0")
                "null_key" -> classes.flatMap { it.methods }.single { it.hookId() == ids[6] }.replaceInstruction(6, "const/4 v0, 0x1")
                "folder_path" -> classes.flatMap { it.methods }.single { it.hookId() == ids[2] }.replaceInstruction(8,
                    "iget-object v0, v0, ${valid.folderPath.last().substringBefore("->")}->missing:${valid.folderPath.last().substringAfter(':')}")
                "folder_getter" -> classes.flatMap { it.methods }.single { it.hookId() == valid.folderGetter }.replaceInstruction(13, "nop")
                "scratch0" -> renderer.replaceInstruction(at + 1, "invoke-static {v0}, LX/ScratchConsumer;->accept(Ljava/lang/Object;)V")
                "scratch3" -> renderer.replaceInstruction(at + 1, "invoke-static {v3}, LX/ScratchConsumer;->accept(Ljava/lang/Object;)V")
                "scratch_one" -> renderer.replaceInstruction(at + 1, "check-cast v3, Ljava/lang/Object;")
                "scratch_wide" -> renderer.replaceInstruction(at + 1, "long-to-int v5, v2")
                // Without the session store in slot 2 (older builds kept it in slot 8), slot 5 isn't known to hold the scope.
                "session_slot" -> classes.flatMap { it.methods }.single { it.hookId() == ids[1] }.replaceInstruction(2, "nop")
                "foreign_search" -> classes.add(fixtureClass("LX/ForeignSearch;", listOf(fixtureMethod("LX/ForeignSearch;->query()V",
                    "invoke-direct/range {v0 .. v15}, ${ids[1]}\nreturn-void", 16)), "MessagingTabbedSearchFragment"))
                "captured_write" -> classes.add(fixtureClass("LX/CacheMutation;", listOf(fixtureMethod("LX/CacheMutation;->put()V",
                    "iput-object v0, v1, ${renderer.definingClass}->\$inboxUnitItems:$IMMUTABLE_LIST\nreturn-void"))))
                "branch" -> {
                    // A branch to the sink bypasses the second read and the runtime switch.
                    renderer.implementation!!.replaceInstruction(35, com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10t(Opcode.GOTO,
                        renderer.implementation!!.newLabelForIndex(at + 11)))
                }
            }
            val before = classes.flatMap { it.methods }.associate { it.hookId() to body(it).map(::structural) }
            assertNull(findCommunityInbox(classes), change)
            assertFailsWith<PatchException>(change) { validateControls(mirroredControls(classes), setOf(COMMUNITY_INBOX)) }
            assertEquals(before, classes.flatMap { it.methods }.associate { it.hookId() to body(it).map(::structural) }, change)
        }
    }

    @Test fun aChangedExtensionOrLateRendererFailureLeavesAllTargetsStock() {
        for (change in listOf("helper", "helper_return", "private_helper", "renderer", "profile")) {
            val classes = communityInboxFixture()
            val contract = assertNotNull(findCommunityInbox(classes))
            val render = contract.render as MutableMethod
            val joined = communityStub(JOINED_COMMUNITY_ROW)
            val scope = communityStub(MAIN_INBOX_SCOPE)
            when (change) {
                "helper" -> scope.replaceInstruction(0, "const/4 v0, 0x1")
                "helper_return" -> scope.replaceInstruction(1, "return v1")
                "private_helper" -> scope.accessFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value
                "renderer" -> render.replaceInstruction(render.communityReadSite(contract.capturedScope) + 11, "move-object/from16 v15, v0")
                "profile" -> activeProfile = BASE_PROFILE
            }
            val before = listOf(render, joined, scope).map { body(it).map(::structural) }
            assertFailsWith<PatchException> { injectCommunityInbox(contract, render, joined, scope) }
            assertEquals(before, listOf(render, joined, scope).map { body(it).map(::structural) })
        }
    }

    @Test fun actualBuiltExtensionStubsRetainTheirNativeCallsAndCanBeRewritten() {
        val extension = Files.createTempFile("hush-community-extension-", ".mpe")
        try {
            javaClass.classLoader.getResourceAsStream("extensions/messenger.mpe").use { input ->
                assertNotNull(input, "The embedded release extension must be built before patch tests")
                Files.copy(input, extension, StandardCopyOption.REPLACE_EXISTING)
            }
            val dex = DexFileFactory.loadDexContainer(extension.toFile(), Opcodes.forApi(35))
            val classes = dex.dexEntryNames.flatMap { dex.getEntry(it)!!.dexFile.classes }
            val nativeCalls = classes.flatMap { it.methods }.filter { it.implementation != null }.flatMap { body(it).mapNotNull { i -> reference(i) as? MethodReference } }.map { it.toString() }.toSet()
            assertTrue(JOINED_COMMUNITY_ROW in nativeCalls)
            assertTrue(MAIN_INBOX_SCOPE in nativeCalls)
            val host = classes.single { it.type == HOST_SCREENS }
            val joined = host.methods.single { it.hookId() == JOINED_COMMUNITY_ROW }
            val scope = host.methods.single { it.hookId() == MAIN_INBOX_SCOPE }
            val profiles = controlProfiles.values.toSet()
            assertTrue(profiles.isNotEmpty())
            for (profile in profiles) {
                activeProfile = profile
                val contract = assertNotNull(findCommunityInbox(communityInboxFixture()))
                val helpers = injectCommunityInbox(contract, contract.render as MutableMethod, MutableMethod(joined), MutableMethod(scope))
                // all {} holds for an empty list too.
                assertTrue(helpers.isNotEmpty())
                assertTrue(helpers.all { AccessFlags.STATIC.isSet(it.accessFlags) && !AccessFlags.PRIVATE.isSet(it.accessFlags) })
            }
        } finally { Files.deleteIfExists(extension) }
    }

    @Test fun inaccessibleNativeClassesOrFieldsFailBeforeMutation() {
        for (change in listOf("row_class", "predicate_class", "config_class", "inbox_class", "requests_class", "inbox_field", "requests_field", "path_field", "static_getter", "copy_class", "copy_method")) {
            val classes = communityInboxFixture().toMutableList()
            val valid = assertNotNull(findCommunityInbox(classes))
            val field = when (change) {
                "requests_field" -> valid.requests
                "path_field" -> valid.folderPath.last()
                else -> valid.inbox
            }
            val type = when (change) {
                "row_class" -> valid.rowSummary.substringBefore("->")
                "predicate_class" -> valid.joined.substringBefore("->")
                "config_class", "static_getter" -> valid.folderGetter.substringBefore("->")
                "requests_class" -> valid.requests.substringBefore("->")
                "copy_class", "copy_method" -> IMMUTABLE_LIST
                else -> field.substringBefore("->")
            }
            val index = classes.indexOfFirst { it.type == type }
            val native = classes[index]
            if (change == "static_getter") native.methods.single { it.hookId() == valid.folderGetter }.accessFlags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value
            if (change == "copy_method") native.methods.single { it.hookId() == COMMUNITY_LIST_COPY }.accessFlags = AccessFlags.PUBLIC.value
            val fields = native.fields.map {
                if (change.endsWith("_field") && it.toString() == field)
                    com.android.tools.smali.dexlib2.immutable.ImmutableField(it.definingClass, it.name, it.type,
                        it.accessFlags and AccessFlags.PUBLIC.value.inv(), it.initialValue, it.annotations, it.hiddenApiRestrictions)
                else it
            }
            classes[index] = fixtureClass(type, native.methods.toList(), interfaces = native.interfaces.toList(),
                superclass = native.superclass!!, extraFields = fields, flags = if (change.endsWith("_class")) 0 else native.accessFlags)
            val before = classes.flatMap { it.methods }.associate { it.hookId() to body(it).map(::structural) }
            assertNull(findCommunityInbox(classes), change)
            assertFailsWith<PatchException>(change) { validateControls(mirroredControls(classes), setOf(COMMUNITY_INBOX)) }
            assertEquals(before, classes.flatMap { it.methods }.associate { it.hookId() to body(it).map(::structural) }, change)
        }
    }

    private data class NativeValue(val type: String, val fields: Map<String, Any?> = emptyMap())
    private class NativeImmutableList(items: Collection<Any>) : java.util.AbstractList<Any>() {
        private val rows = ArrayList(items)
        override val size get() = rows.size
        override fun get(index: Int): Any = rows[index]
    }

    /** The emitted identity branch keeps stock objects; changed projections retain the native list type. */
    private fun exerciseNativeListProjection(render: Method, at: Int) {
        val code = body(render)
        // The rows' register differs between builds; the hook works on whichever one the read fills.
        val list = (code[at] as TwoRegisterInstruction).registerA
        val stock = NativeImmutableList(listOf(Any(), Any(), Any()))
        for (projection in listOf<List<Any>>(stock, arrayListOf(stock[0], stock[2]), emptyList())) {
            val registers = mutableMapOf<Int, Any?>(list to stock)
            var result: Any? = null
            var copies = 0
            var cursor = at + 1
            while (cursor < at + 10) {
                val i = code[cursor]
                val one = i as? OneRegisterInstruction
                val two = i as? TwoRegisterInstruction
                var next = cursor + 1
                when (i.opcode) {
                    Opcode.IGET_OBJECT -> {
                        assertEquals(4, two!!.registerB)
                        registers[two.registerA] = if ((reference(i) as FieldReference).name == "\$inboxUnitItems") stock else Any()
                    }
                    Opcode.INVOKE_STATIC -> {
                        if (reference(i).toString() == COMMUNITY_LIST_COPY) {
                            assertEquals(list, (i as FiveRegisterInstruction).registerC)
                            result = NativeImmutableList((registers[list] as Collection<*>).map { assertNotNull(it) })
                            copies++
                        } else {
                            assertEquals("$SETTINGS->filterJoinedCommunityInboxRows(Ljava/util/List;Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/List;", reference(i).toString())
                            assertSame(stock, registers[(i as FiveRegisterInstruction).registerC])
                            result = projection
                        }
                    }
                    Opcode.MOVE_RESULT_OBJECT -> registers[one!!.registerA] = result
                    Opcode.CHECK_CAST -> {
                        assertEquals(IMMUTABLE_LIST, reference(i).toString())
                        assertTrue(registers[one!!.registerA] is NativeImmutableList)
                    }
                    Opcode.IF_EQ -> if (registers[two!!.registerA] === registers[two.registerB]) next = code.branchTarget(cursor)
                    else -> error("Unexpected projection instruction ${i.opcode}")
                }
                cursor = next
            }
            // A native same-signature consumer may cast its List back to the original immutable type.
            val nativeList = registers[list] as NativeImmutableList
            assertEquals(projection, nativeList)
            assertEquals(if (projection === stock) 0 else 1, copies)
            if (projection === stock) assertSame(stock, nativeList)
            else {
                assertNotSame(stock, nativeList)
                projection.forEachIndexed { index, row -> assertSame(row, nativeList[index]) }
            }
            assertEquals(3, stock.size)
        }
    }

    /** Executes the exact small native/helper bodies, so enum/null/branch regressions affect the result. */
    private fun run(methods: Map<String, Method>, id: String, value: Any?, statics: MutableMap<String, Any?>): Boolean =
        runValue(methods, id, listOf(value), statics) == true

    private fun runValue(methods: Map<String, Method>, id: String, values: List<Any?>, statics: MutableMap<String, Any?>): Any? {
        val method = methods.getValue(id)
        val c = body(method)
        val registers = arrayOfNulls<Any?>(method.implementation!!.registerCount)
        values.forEachIndexed { index, value -> registers[registers.size - values.size + index] = value }
        var result: Any? = null
        var at = 0
        repeat(40) {
            val i = c[at]
            val one = i as? OneRegisterInstruction
            val two = i as? TwoRegisterInstruction
            val ref = reference(i)
            fun bool(v: Any?) = v == true || v == 1
            var next = at + 1
            when (i.opcode) {
                Opcode.INSTANCE_OF -> registers[two!!.registerA] = (registers[two.registerB] as? NativeValue)?.type == (ref as TypeReference).type
                Opcode.CHECK_CAST -> assertEquals((ref as TypeReference).type, (registers[one!!.registerA] as NativeValue).type)
                Opcode.IGET_OBJECT, Opcode.IGET_BOOLEAN -> registers[two!!.registerA] = (registers[two.registerB] as NativeValue).fields[(ref as FieldReference).name]
                Opcode.SGET_OBJECT -> registers[one!!.registerA] = statics[ref.toString()]
                Opcode.SPUT_OBJECT -> statics[ref.toString()] = registers[one!!.registerA]
                Opcode.CONST_4 -> registers[one!!.registerA] = (i as NarrowLiteralInstruction).narrowLiteral
                // 589's string pool puts the predicate's literal past 65535, so it loads with the jumbo form.
                Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO -> registers[one!!.registerA] = (ref as StringReference).string
                Opcode.MONITOR_ENTER, Opcode.MONITOR_EXIT -> Unit
                Opcode.GOTO -> next = c.branchTarget(at)
                Opcode.IF_EQZ -> if (registers[one!!.registerA] == null || registers[one.registerA] == false || registers[one.registerA] == 0) next = c.branchTarget(at)
                Opcode.IF_NEZ -> if (registers[one!!.registerA] != null && registers[one.registerA] != false && registers[one.registerA] != 0) next = c.branchTarget(at)
                Opcode.IF_EQ -> if (registers[two!!.registerA] == registers[two.registerB]) next = c.branchTarget(at)
                Opcode.IF_NE -> if (registers[two!!.registerA] != registers[two.registerB]) next = c.branchTarget(at)
                Opcode.INVOKE_STATIC, Opcode.INVOKE_VIRTUAL -> result = runValue(methods, ref.toString(), listOf(registers[(i as FiveRegisterInstruction).registerC]), statics)
                Opcode.INVOKE_INTERFACE -> {
                    assertEquals("Ljava/util/Set;->contains(Ljava/lang/Object;)Z", ref.toString())
                    val args = i as FiveRegisterInstruction
                    result = (registers[args.registerC] as Set<*>).contains(registers[args.registerD])
                }
                Opcode.MOVE_RESULT_OBJECT -> registers[one!!.registerA] = result
                Opcode.MOVE_RESULT -> registers[one!!.registerA] = result
                Opcode.RETURN -> return bool(registers[one!!.registerA])
                Opcode.RETURN_OBJECT -> return registers[one!!.registerA]
                else -> error("Unexpected native predicate operation ${i.opcode}")
            }
            at = next
        }
        error("Native predicate did not return")
    }

    private fun exerciseTypedHelpers(all: List<Method>, contract: CommunityInboxContract) {
        val methods = all.associateBy { it.hookId() }
        val ids = contract.identity.split('|')
        val pred = body(methods.getValue(contract.joined))
        // Family B inlines the key test: the key's kind, both community types, then the subscribed flag, in 16 instructions.
        val inline = pred.size == 16
        val kindField: FieldReference
        val channelField: String
        val announcementField: String
        if (inline) {
            kindField = reference(pred[2]) as FieldReference
            channelField = reference(pred[3]).toString()
            announcementField = reference(pred[5]).toString()
        } else {
            // The community check asks the key's channel test, then compares the key type with the announcement channel.
            val any = body(methods.getValue(ids[7]))
            kindField = reference(any[3]) as FieldReference
            channelField = reference(body(methods.getValue(ids[8]))[1]).toString()
            announcementField = reference(any[4]).toString()
        }
        val scopeType = contract.requests.substringBefore("->")
        val request = NativeValue(scopeType, mapOf("kind" to "requests"))
        val ordinaryScope = NativeValue(scopeType, mapOf("kind" to "all"))
        val channelValue = NativeValue(kindField.type, mapOf("kind" to "channel"))
        val announcementValue = NativeValue(kindField.type, mapOf("kind" to "announcement"))
        val statics = mutableMapOf<String, Any?>(contract.requests to request, channelField to channelValue, announcementField to announcementValue)
        val keyField = reference(pred[0]) as FieldReference
        val subscribedField = reference(pred[if (inline) 10 else 5]) as FieldReference
        fun row(kind: Any?, subscribed: Boolean, key: Boolean = true) = NativeValue(contract.rowSummary.substringBefore("->"),
            mapOf(contract.rowSummary.substringAfter("->").substringBefore(':') to NativeValue(keyField.definingClass,
                mapOf(keyField.name to if (key) NativeValue(kindField.definingClass, mapOf(kindField.name to kind)) else null,
                    subscribedField.name to subscribed))))
        for (kind in listOf(channelValue, announcementValue)) {
            assertTrue(run(methods, JOINED_COMMUNITY_ROW, row(kind, true), statics))
            assertFalse(run(methods, JOINED_COMMUNITY_ROW, row(kind, false), statics))
        }
        for (kind in listOf(null, NativeValue(kindField.type, mapOf("kind" to "group")), NativeValue(kindField.type, mapOf("kind" to "social"))))
            assertFalse(run(methods, JOINED_COMMUNITY_ROW, row(kind, true), statics))
        assertFalse(run(methods, JOINED_COMMUNITY_ROW, row(channelValue, true, key = false), statics))
        assertFalse(run(methods, JOINED_COMMUNITY_ROW, NativeValue(contract.rowSummary.substringBefore("->")), statics))
        assertFalse(run(methods, JOINED_COMMUNITY_ROW, NativeValue("LX/OrdinaryRow;"), statics))
        assertFalse(run(methods, JOINED_COMMUNITY_ROW, null, statics))
        val folderType = contract.inbox.substringBefore("->")
        val inbox = NativeValue(folderType, mapOf("kind" to "inbox"))
        statics[contract.inbox] = inbox
        val folderCode = body(methods.getValue(contract.folderGetter))
        val keys = reference(folderCode[0]) as FieldReference
        val folder = reference(folderCode[5]) as FieldReference
        fun callback(kind: Any?, explicit: Boolean = true): NativeValue {
            var value = NativeValue(keys.definingClass, mapOf(keys.name to if (explicit) setOf("folderName") else emptySet<String>(), folder.name to kind))
            for (field in contract.folderPath.asReversed()) value = NativeValue(field.substringBefore("->"),
                mapOf(field.substringAfter("->").substringBefore(':') to value))
            return value
        }
        fun main(cb: Any?, filter: Any?) = runValue(methods, MAIN_INBOX_SCOPE, listOf(cb, filter), statics) == true
        assertTrue(main(callback(inbox), ordinaryScope))
        assertTrue(main(callback(null, explicit = false), ordinaryScope))
        for (kind in listOf(null, NativeValue(folderType, mapOf("kind" to "pending")), NativeValue(folderType, mapOf("kind" to "community"))))
            assertFalse(main(callback(kind), ordinaryScope))
        for (scope in listOf(null, request, NativeValue("LX/SearchScope;"), NativeValue("LX/FolderScope;")))
            assertFalse(main(callback(inbox), scope))
        for (cb in listOf(null, NativeValue("LX/SearchCallback;"), NativeValue(contract.folderPath.first().substringBefore("->"))))
            assertFalse(main(cb, ordinaryScope))
    }

    @Tag("native") @Test fun allExactStockInputsKeepTheSnapshotHeaderCallbacksAndNativeRoutes() {
        val apks = stockApksByProfile()
        assertEquals(controlProfiles.values.toSet().size, apks.size)
        for (apk in apks) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val expectedHash = Files.readAllLines(Path.of("../scripts/profiles/$code.txt")).single { it.startsWith("sha256 ") }.substringAfter(' ')
            val digest = MessageDigest.getInstance("SHA-256")
            Files.newInputStream(apk).use { input -> val buffer = ByteArray(1024 * 1024); while (true) { val n = input.read(buffer); if (n < 0) break; digest.update(buffer, 0, n) } }
            assertEquals(expectedHash, digest.digest().joinToString("") { "%02x".format(it) })
            val classes = StockFixtureCache.classes(apk)
            val contract = assertNotNull(findCommunityInbox(classes), apk.fileName.toString())
            assertEquals(activeProfile.nativeCommunityInbox, contract.identity)
            val render = MutableMethod(contract.render)
            val at = render.communityReadSite(contract.capturedScope)
            val before = body(render).map(::structural)
            val helpers = injectCommunityInbox(contract, render, communityStub(JOINED_COMMUNITY_ROW), communityStub(MAIN_INBOX_SCOPE))
            assertEquals(before, body(render).filterIndexed { index, _ -> index !in at + 1..at + 9 }.map(::structural))
            exerciseTypedHelpers(classes.flatMap { it.methods } + helpers, contract)
            exerciseNativeListProjection(render, at)
        }
    }
}
