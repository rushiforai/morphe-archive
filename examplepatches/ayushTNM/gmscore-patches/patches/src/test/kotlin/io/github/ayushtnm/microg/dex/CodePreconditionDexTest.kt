package io.github.ayushtnm.microg.dex

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21s
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction51l
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import io.github.ayushtnm.microg.core.assertFailure
import io.github.ayushtnm.microg.core.since19
import org.junit.Assert.assertEquals
import org.junit.Test
import io.github.ayushtnm.microg.dex.CodeSites as Release

/**
 * The DEX preconditions on decoded input views: each counted unit missing, duplicated and shifted intact,
 * value-only drift, class, member and added-method drift, site and logical count drift, split admissibility,
 * and precedence between earlier and later failures. A failure names only its stage, reason and counts.
 */
class CodePreconditionDexTest {
    private val view = DexHarness.view

    private fun count(
        expected: Int,
        observed: Int,
    ) = "MG1 stage=dex reason=site-count expected=$expected observed=$observed"

    private val value = "MG1 stage=dex reason=site-value expected=1 observed=0"

    private fun fails(
        message: String,
        changed: CodeObservation,
    ) = assertFailure(message) { checkCode(changed) }

    // Edits on a builder copy of one method.
    private fun CodeObservation.nopAt(
        type: String,
        member: String,
        vararg indexes: Int,
    ) = edit(type, member) { code -> indexes.forEach { code.replaceInstruction(it, BuilderInstruction10x(Opcode.NOP)) } }

    private fun CodeObservation.nopBefore(
        type: String,
        member: String,
        index: Int,
    ) = edit(type, member) { it.addInstruction(index, BuilderInstruction10x(Opcode.NOP)) }

    /** Inserts an identical copy of instructions [from, from + length) immediately after them. */
    private fun CodeObservation.duplicate(
        type: String,
        member: String,
        from: Int,
        length: Int = 1,
    ): CodeObservation {
        val copies = (0 until length).map { copyOf(type, member, from + it) }
        return edit(type, member) { code -> copies.forEachIndexed { offset, copy -> code.addInstruction(from + length + offset, copy) } }
    }

    private fun CodeObservation.replace(
        type: String,
        member: String,
        index: Int,
        instruction: BuilderInstruction,
    ) = edit(type, member) { it.replaceInstruction(index, instruction) }

    /** A copy with method [member] of [type] renamed, so the member is missing. */
    private fun CodeObservation.withoutMember(
        type: String,
        member: String,
    ) = with(
        type,
        withMethods(classDef(type)!!) { method ->
            if (memberKey(method) != member) {
                method
            } else {
                ImmutableMethod(
                    method.definingClass,
                    method.name + "Moved",
                    method.parameters,
                    method.returnType,
                    method.accessFlags,
                    method.annotations,
                    method.hiddenApiRestrictions,
                    method.implementation,
                )
            }
        },
    )

    /** A copy with one added method of [type]. */
    private fun CodeObservation.withMethod(
        type: String,
        name: String,
        parameters: List<String>,
        returnType: String,
        flags: Int,
        registers: Int,
        vararg body: BuilderInstruction,
    ): CodeObservation {
        val code = MutableMethodImplementation(registers)
        body.forEach(code::addInstruction)
        val method =
            ImmutableMethod(type, name, parameters.map { ImmutableMethodParameter(it, null, null) }, returnType, flags, null, null, code)
        val copy: ClassDef = classDef(type)!!
        return with(
            type,
            ImmutableClassDef(copy.type, copy.accessFlags, copy.superclass, copy.interfaces, copy.sourceFile, copy.annotations, copy.fields, copy.methods + method),
        )
    }

    private fun CodeObservation.withA8() = withMethod(Release.LOGIN, "onNewIntent", listOf("Landroid/content/Intent;"), "V", 0x4, 2, BuilderInstruction10x(Opcode.RETURN_VOID))

    private fun CodeObservation.withG() = withMethod(
        Release.SERVICE,
        Release.GCM_G_NAME,
        listOf(Release.SERVICE, "Landroid/accounts/AccountManager;", "Landroid/accounts/Account;", "Lorg/microg/gms/gcm/NotificationData;"),
        "Ljava/lang/Object;",
        0x1008,
        4,
        BuilderInstruction11x(Opcode.RETURN_OBJECT, 0),
    )

    @Test
    fun castResponseRequiresTheExactBrokerIncludingBothChecksAndOriginalRejection() {
        fails(count(1, 0), view.withoutMember(Release.BROKER, Release.GET_SERVICE))
        for (index in listOf(1, 6, 11, 13, 29, 30)) fails(value, view.nopAt(Release.BROKER, Release.GET_SERVICE, index))
    }

    @Test
    fun selfVersionRequiresTheOriginalReflectionBody() {
        fails(value, view.nopAt(Release.ABOUT, Release.SELF_VERSION, 2))
    }

    @Test
    fun personalEntryRequiresTheExactUpstreamSetupImportBoundaryAndNavigation() {
        for (index in since19(listOf(33, 34, 109, 110, 117, 121), listOf(33, 34, 66, 67, 74, 78))) fails(value, view.nopAt(Release.LOGIN, Release.A2, index))
        fails(count(1, 0), view.withoutMember(Release.LOGIN_CLIENT, Release.CLIENT_MEMBER))
        for (index in listOf(13, 39, 40, 42)) fails(value, view.nopAt(Release.LOGIN_CLIENT, Release.CLIENT_MEMBER, index))
    }

    @Test
    fun accountChangeCutRequiresTheExactResultAndStandaloneNotification() {
        val member = Release.LOGIN_SUCCESS
        fails(count(1, 0), view.withoutMember(Release.LOGIN, member))
        for (index in listOf(7, 19, 23, 26, 28)) fails(value, view.nopAt(Release.LOGIN, member, index))
        fails(value, view.replace(Release.LOGIN, member, 29, BuilderInstruction11x(Opcode.MOVE_RESULT, 0)))
    }

    @Test
    fun legacyVisibilityRequiresOneExactGroupWriteInTheOriginalCallback() {
        val type = Release.LOGIN_CALLBACK
        val member = Release.LOGIN_RESPONSE
        fails(count(1, 0), view.withoutMember(type, member))
        fails(count(1, 0), view.nopAt(type, member, 26))
        fails(count(1, 0), view.replace(type, member, 27, BuilderInstruction11n(Opcode.CONST_4, 2, 3))) // NOT_VISIBLE
        fails(count(1, 0), view.nopAt(type, member, 28))
        fails(count(1, 2), view.duplicate(type, member, 26, 3))
        fails(value, view.nopBefore(type, member, 26))
        fails(value, view.replace(type, member, 29, BuilderInstruction11x(Opcode.MOVE_RESULT, 4)))
    }

    @Test
    fun automaticVisibilityRequiresTheExactPositiveRequestsAndUnconsumedResults() {
        fails(value, view.replace(Release.AUTH_MANAGER, Release.SET_TOKEN, 17, BuilderInstruction11n(Opcode.CONST_4, 1, 3))) // NOT_VISIBLE
        fails(value, view.replace(Release.AUTH_MANAGER, Release.SET_PERMITTED, 19, BuilderInstruction11x(Opcode.MOVE_RESULT, 0)))
        fails(value, view.nopAt(Release.AUTH_SERVICE, Release.REQUEST_ACCESS, 2)) // caller permission check
        fails(value, view.nopAt(Release.AUTH_SERVICE, Release.REQUEST_ACCESS, 38)) // original Ok
        fails(value, view.nopAt(Release.AUTH_SERVICE, Release.GET_ACCOUNTS, 2)) // caller permission check
        fails(value, view.nopAt(Release.AUTH_MANAGER, Release.REQUEST_AUTH, 59)) // app identity
        fails(value, view.nopAt(Release.ACCOUNT_PROVIDER, Release.PROVIDER_CALL, 103)) // preference guard
        fails(value, view.nopAt(Release.ACCOUNT_PROVIDER, Release.PROVIDER_CALL, 115))
    }

    @Test
    fun theStandardInputPasses() {
        checkCode(view)
        assertEquals(1, pageRegions(view.method(Release.CLIENT, Release.CLIENT_MEMBER)!!).size)
        assertEquals(21 until 45, pageRegions(view.method(Release.CLIENT, Release.CLIENT_MEMBER)!!).single())
        assertEquals(listOf(41, 96, 116), windows(view.method(Release.CLIENT, Release.CLIENT_MEMBER)!!, Release.PAGE_UNIT))
    }

    @Test
    fun authManagerTreeBaseLoadIsCountedFirst() {
        val method = view.method(Release.AUTH_MANAGER, Release.AUTH_MANAGER_MEMBER)!!
        val index = instructions(method).indexOfFirst { loadedString(it, Opcode.CONST_STRING) == Release.TREE_BASE }
        assertEquals(10, index)
        val register = (instructions(method)[index] as OneRegisterInstruction).registerA
        val sentinel = BuilderInstruction21c(Opcode.CONST_STRING, register, ImmutableStringReference("test.invalid.sentinel"))
        fails(count(1, 0), view.replace(Release.AUTH_MANAGER, Release.AUTH_MANAGER_MEMBER, index, sentinel))
        val twice = view.duplicate(Release.AUTH_MANAGER, Release.AUTH_MANAGER_MEMBER, index)
        fails(count(1, 2), twice)
        // Before every route failure.
        fails(count(1, 2), twice.with(Release.HISTORY))
    }

    @Test
    fun routeClassesAndMembersAreUnique() {
        fails(count(1, 0), view.with(Release.HISTORY))
        val history = view.classDef(Release.HISTORY)!!
        fails(count(1, 2), view.with(Release.HISTORY, history, history))
        fails(count(1, 0), view.withoutMember(Release.CLIENT, Release.CLIENT_MEMBER))
        fails(count(1, 0), view.with(Release.SHARING))
        fails(count(1, 0), view.withoutMember(Release.SHARING, Release.SHARING_MEMBER))
    }

    @Test
    fun historyUnit() {
        val (type, member) = Release.HISTORY to Release.HISTORY_MEMBER
        fails(count(1, 0), view.nopAt(type, member, 26))
        fails(count(1, 2), view.duplicate(type, member, 26))
        fails(value, view.nopBefore(type, member, 26))
        fails(value, view.nopBefore(type, member, 28))
    }

    @Test
    fun pageRegionAndUnit() {
        val (type, member) = Release.CLIENT to Release.CLIENT_MEMBER
        // No qualifying region: the parse changed.
        val parse = view.copyOf(type, member, 21) as BuilderInstruction35c
        val otherParse = BuilderInstruction35c(Opcode.INVOKE_STATIC, 2, 14, 8, 0, 0, 0, parse.reference)
        fails(count(1, 0), view.replace(type, member, 21, otherParse))
        // A second qualifying region: a separate Exception range around a second parse.
        val second =
            view.edit(type, member) { code ->
                code.addInstruction(6, view.copyOf(type, member, 21))
                code.addCatch("Ljava/lang/Exception;", code.newLabelForIndex(6), code.newLabelForIndex(7), code.newLabelForIndex(47))
            }
        fails(count(1, 2), second)
        // A second parse in the same region is fingerprint drift, not a count.
        fails(value, view.edit(type, member) { it.addInstruction(22, view.copyOf(type, member, 21)) })
        // The unit: missing, duplicated inside the region, shifted intact.
        fails(count(1, 0), view.nopAt(type, member, 44))
        fails(count(1, 2), view.duplicate(type, member, 41, 4))
        fails(value, view.nopBefore(type, member, 41))
        // A relabeled shifted region keeps its count.
        fails(value, view.nopBefore(type, member, 0))
        // Lookalike-only drift is a value failure, not a Page count.
        fails(value, view.nopAt(type, member, 99))
        fails(value, view.nopAt(type, member, 119))
    }

    @Test
    fun viewFiltersAndSharingUnits() {
        val (type, member) = Release.CLIENT to Release.CLIENT_MEMBER
        val added = Release.CLIENT_ADDED
        fails(count(1, 0), view.nopAt(type, member, 191 + added))
        fails(count(1, 2), view.duplicate(type, member, 189 + added, 5))
        fails(value, view.nopBefore(type, member, 189 + added))
        fails(count(1, 0), view.nopAt(type, member, 168 + added))
        fails(count(1, 2), view.duplicate(type, member, 166 + added, 4))
        fails(value, view.nopBefore(type, member, 166 + added))
        // Changed launch and receiver predicates are fingerprint drift.
        fails(value, view.nopAt(type, member, 183 + added))
        fails(value, view.nopAt(type, member, 198 + added))
        fails(count(1, 0), view.nopAt(Release.SHARING, Release.SHARING_MEMBER, 36))
        fails(count(1, 2), view.duplicate(Release.SHARING, Release.SHARING_MEMBER, 36))
        fails(value, view.nopBefore(Release.SHARING, Release.SHARING_MEMBER, 36))
        fails(value, view.nopAt(Release.SHARING, Release.SHARING_MEMBER, 10))
    }

    @Test
    fun loginOffClassesMembersAndAbsentA8() {
        fails(count(1, 0), view.with(Release.AUTHENTICATOR))
        val login = view.classDef(Release.LOGIN)!!
        fails(count(1, 2), view.with(Release.LOGIN, login, login))
        Release.LOGIN_OFF.forEach { (type, member, _) -> fails(count(1, 0), view.withoutMember(type, member)) }
        fails(count(0, 1), view.withA8())
    }

    @Test
    fun loginOffUnits() {
        val units = mapOf(Release.P1 to 8, Release.P2 to 4, Release.A1 to 3, Release.A2 to 2, Release.A3 to 4, Release.A4 to 6, Release.A5 to 1, Release.A6 to 11, Release.A7 to 6)
        Release.LOGIN_OFF.forEach { (type, member, unit) ->
            val index = units.getValue(member)
            assertEquals(unit, instructionText(instructions(view.method(type, member)!!)[index]))
            fails(count(1, 0), view.nopAt(type, member, index))
            fails(count(1, 2), view.duplicate(type, member, index))
        }
        // Shifted intact: a nop before the selected original return of each producer and of A5.
        fails(value, view.nopBefore(Release.AUTHENTICATOR, Release.P1, 18))
        fails(value, view.nopBefore(Release.AUTHENTICATOR, Release.P2, 19))
        fails(value, view.nopBefore(Release.LOGIN, Release.A5, 2))
        // Value-only literals.
        fails(value, view.replace(Release.LOGIN, Release.A1, 7, BuilderInstruction11n(Opcode.CONST_4, 0, 1)))
        val a2 = instructions(view.method(Release.LOGIN, Release.A2)!!)[15] as OneRegisterInstruction
        assertEquals("const/4 v1 #0", instructionText(a2))
        fails(value, view.replace(Release.LOGIN, Release.A2, 15, BuilderInstruction11n(Opcode.CONST_4, 1, 1)))
        fails(value, view.replace(Release.LOGIN, Release.A3, 1, BuilderInstruction21s(Opcode.CONST_16, 2, 1002)))
        fails(value, view.replace(Release.LOGIN, Release.A4, 4, BuilderInstruction11n(Opcode.CONST_4, 1, 0)))
        fails(value, view.replace(Release.LOGIN, Release.A6, 0, BuilderInstruction11n(Opcode.CONST_4, 0, 3)))
        fails(value, view.replace(Release.LOGIN, Release.A7, 2, BuilderInstruction11n(Opcode.CONST_4, 1, 0)))
    }

    @Test
    fun paymentW() {
        val (type, member) = Release.PAYMENT to Release.W
        fails(count(1, 0), view.with(type))
        fails(count(1, 0), view.withoutMember(type, member))
        fails(count(1, 0), view.nopAt(type, member, 38))
        fails(count(1, 2), view.duplicate(type, member, 38))
        fails(value, view.nopBefore(type, member, 38))
        val prefix = BuilderInstruction21c(Opcode.CONST_STRING, 3, ImmutableStringReference("Failed to acquire OAuth token for"))
        fails(value, view.replace(type, member, 31, prefix))
        // Operand drift of the unit: the warning without its throwable.
        val drift = BuilderInstruction35c(Opcode.INVOKE_STATIC, 3, 2, 0, 5, 0, 0, (view.copyOf(type, member, 38) as ReferenceInstruction).reference)
        fails(count(1, 0), view.replace(type, member, 38, drift))
    }

    @Test
    fun gcmLookupStop() {
        fails(count(1, 0), view.with(Release.SERVICE))
        val lookup = view.classDef(Release.LOOKUP)!!
        fails(count(1, 2), view.with(Release.LOOKUP, lookup, lookup))
        Release.GCM.forEach { (type, member, _) -> fails(count(1, 0), view.withoutMember(type, member)) }
        fails(count(0, 1), view.withG())
        val units = mapOf(Release.GCM_A to 2, Release.GCM_R to 10, Release.GCM_C to 1, Release.GCM_K1 to 33, Release.GCM_S1 to 52)
        val returns = mapOf(Release.GCM_A to 2, Release.GCM_R to 66, Release.GCM_C to 30, Release.GCM_K1 to 46, Release.GCM_S1 to 276)
        Release.GCM.forEach { (type, member, unit) ->
            val index = units.getValue(member)
            assertEquals(unit, instructionText(instructions(view.method(type, member)!!)[index]))
            fails(count(1, 0), view.nopAt(type, member, index))
            fails(count(1, 2), view.duplicate(type, member, index))
            fails(value, view.nopBefore(type, member, returns.getValue(member)))
        }
    }

    @Test
    fun remainingSiteMultiplicities() {
        // A site load whose literal changed, and a duplicated site load, in a method without a fingerprint.
        val site = Release.SITES.first { it.kind == "const-string" && it.dex == "classes.dex" }
        val rows = Release.SITES.count { it.type == site.type && it.member == site.member && it.kind == site.kind && it.before == site.before }
        val index = instructionIndex(site.locator)
        val register = (instructions(view.method(site.type, site.member)!!)[index] as OneRegisterInstruction).registerA
        val changed = BuilderInstruction21c(Opcode.CONST_STRING, register, ImmutableStringReference("test.invalid.sentinel"))
        fails(count(rows, rows - 1), view.replace(site.type, site.member, index, changed))
        fails(count(rows, rows + 1), view.duplicate(site.type, site.member, index))
        // A missing site class or member.
        fails(count(1, 0), view.with(site.type))
        fails(count(1, 0), view.withoutMember(site.type, site.member))
        // The split source changed: its keep row's load is missing.
        val split = Release.SITES.single { it.kind == "split" }
        val source = BuilderInstruction21c(Opcode.CONST_STRING, 6, ImmutableStringReference("test.invalid.sentinel"))
        fails(count(1, 0), view.replace(split.type, split.member, 21, source))
    }

    @Test
    fun logicalCountsIncludeEveryClass() {
        // An extra domain load in a non-site method of a partitioned class: that logical count grows.
        val type = Release.AUTH_MANAGER
        val member = view.classDef(type)!!.methods.first { method ->
            method.implementation != null && Release.SITES.none { it.type == type && it.member == memberKey(method) }
        }.let(::memberKey)
        val key = countKey("classes5.dex", "const-string", "com.google")
        val before = Release.BEFORE_COUNTS.getValue(key)
        val load = BuilderInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference("com.google"))
        fails(count(before, before + 1), view.edit(type, member) { it.addInstruction(0, load) })
        // A domain load in a class outside the frozen partition counts under an unknown source, before any fingerprint.
        fails(count(0, 1), view.edit(Release.HISTORY, Release.HISTORY_MEMBER) { it.addInstruction(0, load) })
    }

    @Test
    fun siteValues() {
        // Counts intact, position shifted.
        val site = Release.SITES.first { it.kind == "const-string" && it.dex == "classes.dex" }
        fails(value, view.nopBefore(site.type, site.member, 0))
        // A constructed sink changed.
        val sink = Release.SITES.first { it.kind == "constructed" }
        val index = instructionIndex(sink.locator)
        val toString = view.copyOf(sink.type, sink.member, index) as BuilderInstruction35c
        val other = BuilderInstruction35c(Opcode.INVOKE_VIRTUAL, 1, toString.registerC + 1, 0, 0, 0, 0, toString.reference)
        fails(value, view.replace(sink.type, sink.member, index, other))
    }

    @Test
    fun splitAdmissibility() {
        val split = Release.SITES.single { it.kind == "split" }
        val (type, member) = split.type to split.member
        // Register drift at M: the literal still loads once, into another register.
        fails(value, view.replace(type, member, 21, BuilderInstruction21c(Opcode.CONST_STRING, 7, ImmutableStringReference(split.before))))
        // A write strictly between M and N, and after N.
        fails(value, view.replace(type, member, 137, BuilderInstruction11n(Opcode.CONST_4, 6, 0)))
        fails(value, view.replace(type, member, 150, BuilderInstruction11n(Opcode.CONST_4, 6, 0)))
        // A wide write covering the register.
        fails(value, view.replace(type, member, 137, BuilderInstruction51l(Opcode.CONST_WIDE, 5, 0L)))
        // The consumer moved: N is no longer the first rename consumer.
        fails(value, view.nopBefore(type, member, 141))
        // A branch target at N, and a try range ending at N.
        fails(value, view.edit(type, member) { it.replaceInstruction(137, BuilderInstruction10t(Opcode.GOTO, it.newLabelForIndex(141))) })
        fails(value, view.edit(type, member) { it.addCatch("Ljava/lang/Exception;", it.newLabelForIndex(140), it.newLabelForIndex(141), it.newLabelForIndex(89)) })
        // A rename consumer before N.
        val read = BuilderInstruction35c(Opcode.INVOKE_STATIC, 1, 6, 0, 0, 0, 0, ImmutableMethodReference("Ltest/Invalid;", "use", listOf("Ljava/lang/String;"), "V"))
        fails(value, view.replace(type, member, 137, read))
    }

    @Test
    fun countsPrecedeFingerprintsAndBlocksKeepTheirOrder() {
        // A later count failure wins over an earlier fingerprint drift.
        fails(count(1, 0), view.nopBefore(Release.HISTORY, Release.HISTORY_MEMBER, 28).nopAt(Release.SHARING, Release.SHARING_MEMBER, 36))
        // Routes before login-off.
        fails(count(1, 2), view.duplicate(Release.HISTORY, Release.HISTORY_MEMBER, 26).nopAt(Release.AUTHENTICATOR, Release.P1, 8))
        // Login-off before W.
        fails(count(0, 1), view.withA8().duplicate(Release.PAYMENT, Release.W, 38))
        // W before GCM.
        fails(count(1, 0), view.nopAt(Release.PAYMENT, Release.W, 38).withG())
        // GCM before the remaining multiplicities.
        val site = Release.SITES.first { it.kind == "const-string" && it.dex == "classes.dex" }
        fails(count(1, 2), view.duplicate(Release.LOOKUP, Release.GCM_K1, 33).with(site.type))
        // Remaining multiplicities before every fingerprint and value.
        fails(count(1, 0), view.nopBefore(Release.SERVICE, Release.GCM_S1, 276).with(site.type))
    }

    @Test
    fun mixedLiteralsAreCheckedByPosition() {
        // One member with keep, rename and keep loads of three different literals: swapped loads keep every count.
        val type = "Lorg/microg/gms/common/MultiConnectionKeeper;"
        val member = "getTargetPackageWithoutPref()Ljava/lang/String;"
        assertEquals(
            listOf(false, true, false),
            (0..2).map { index -> Release.SITES.single { it.type == type && it.member == member && it.locator == "insn/$index" }.rename },
        )
        fails(value, view.edit(type, member) { it.swapInstructions(0, 1) })
    }

    @Test
    fun dormantTargetsAndPerDexCounts() {
        val type = Release.AUTH_MANAGER
        val member =
            view.classDef(type)!!.methods.first { method ->
                method.implementation != null && Release.SITES.none { it.type == type && it.member == memberKey(method) }
            }.let(::memberKey)
        // A target value already present on the input is a count failure (its before count is zero).
        val target = BuilderInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference("app.revanced"))
        assertEquals(null, Release.BEFORE_COUNTS[countKey("classes5.dex", "const-string", "app.revanced")])
        fails(count(0, 1), view.edit(type, member) { it.addInstruction(0, target) })
        // The same literal counts under the logical source DEX of its class.
        val other = Release.CLASS_DEX.entries.first { (_, dex) -> dex == "classes.dex" }.key
        val otherMember =
            view.classDef(other)!!.methods.first { method ->
                method.implementation.let { it != null && it.registerCount > 0 } && Release.SITES.none { it.type == other && it.member == memberKey(method) }
            }.let(::memberKey)
        val gms = BuilderInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference("com.google.android.gms"))
        val before = Release.BEFORE_COUNTS.getValue(countKey("classes.dex", "const-string", "com.google.android.gms"))
        fails(count(before, before + 1), view.edit(other, otherMember) { it.addInstruction(0, gms) })
    }

    @Test
    fun aSiteMovedToAnotherMemberIsMissing() {
        val site = Release.SITES.first { it.kind == "const-string" && it.dex == "classes.dex" }
        val index = instructionIndex(site.locator)
        val register = (instructions(view.method(site.type, site.member)!!)[index] as OneRegisterInstruction).registerA
        val sentinel = BuilderInstruction21c(Opcode.CONST_STRING, register, ImmutableStringReference("test.invalid.sentinel"))
        val other = view.classDef(site.type)!!.methods.first { memberKey(it) != site.member && it.implementation != null }.let(::memberKey)
        val moved =
            view.replace(site.type, site.member, index, sentinel)
                .edit(site.type, other) { it.addInstruction(0, BuilderInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference(site.before))) }
        val rows = Release.SITES.count { it.type == site.type && it.member == site.member && it.kind == site.kind && it.before == site.before }
        fails(count(rows, rows - 1), moved)
    }

    @Test
    fun rootRegisterAndHandlerDrift() {
        val history = view.copyOf(Release.HISTORY, Release.HISTORY_MEMBER, 26) as BuilderInstruction35c
        val wrong = BuilderInstruction35c(Opcode.INVOKE_VIRTUAL, 2, 3, 2, 0, 0, 0, history.reference)
        fails(count(1, 0), view.replace(Release.HISTORY, Release.HISTORY_MEMBER, 26, wrong))
        val sharing = view.copyOf(Release.SHARING, Release.SHARING_MEMBER, 36) as BuilderInstruction35c
        val wrongSharing = BuilderInstruction35c(Opcode.INVOKE_VIRTUAL, 2, 4, 3, 0, 0, 0, sharing.reference)
        fails(count(1, 0), view.replace(Release.SHARING, Release.SHARING_MEMBER, 36, wrongSharing))
        fails(
            value,
            view.edit(Release.SHARING, Release.SHARING_MEMBER) {
                it.addCatch("Ljava/lang/Throwable;", it.newLabelForIndex(11), it.newLabelForIndex(12), it.newLabelForIndex(37))
            },
        )
    }
}
