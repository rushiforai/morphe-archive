/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.api

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.injection.assemble
import app.morphe.util.injection.hostClass
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import app.morphe.util.names.origRef
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origType
import app.morphe.util.names.origReturnType
import app.morphe.util.names.tgMutableClassDefBy

/**
 * The passkey gate on each declared build: Telegram's five reads of BuildVars.SUPPORTS_PASSKEYS
 * (passkey creation, passkey login, the privacy settings row and its tap, and the sign-in screen's
 * passkey step) and the chat list's SETUP_PASSKEY banner check each hand their answer to the
 * extension, in the same register, and the rest of each method is Telegram's code unchanged. The
 * privacy page's two also hand over the page, whose list says whether the account has passkeys.
 */
class PasskeyGateFixtureTest {
    private fun Instruction.shape() = listOf(opcode, origRef())

    @Test
    fun `every passkey check asks the extension on each declared build`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val hosts = FixtureDex.classesWhere(build, { true }) { passkeyGates(it).isNotEmpty() || passkeyListEnd(it) != null }
            val gated = hosts.flatMap { host -> host.methods.filter { passkeyGates(it).isNotEmpty() }.map { host.origType to it } }
            val reads = gated.flatMap { (type, method) ->
                passkeyGates(method).filter { method.controlBody()[it].opcode == Opcode.SGET_BOOLEAN }.map { "$type->${method.origName}" }
            }
            // 13.2 inlines passkey login into the sign-in screen's passkey step, whose own read
            // already holds the extension's answer when the inlined login tests it again.
            val loginInlined = gated.none { (type, method) -> "$type->${method.origName}" == PASSKEY_LOGIN }
            if (loginInlined) assertInlinedLoginRetestsStepRead(name, gated.map { it.second })
            // Plus Messenger reads it twice more: as the default of its settings_display_passkeys
            // server config, and in the chat list's banner after the SETUP_PASSKEY check.
            val plus = name.startsWith("plus-")
            val readCount = (if (loginInlined) 4 else 5) + if (plus) 2 else 0
            assertEquals("$name: SUPPORTS_PASSKEYS reads", readCount, reads.size)
            assertEquals("$name: Plus's config default reads it: $reads", plus, "Lorg/telegram/messenger/AppGlobalConfig;-><init>" in reads)
            assertTrue("$name: creation and login read it: $reads", reads.containsAll(
                if (loginInlined) listOf("Lorg/telegram/messenger/PasskeysController;->create") else listOf("Lorg/telegram/messenger/PasskeysController;->create", PASSKEY_LOGIN)))
            assertEquals("$name: the privacy row and its tap: $reads", 2,
                reads.count { it.startsWith("Lorg/telegram/ui/PrivacySettingsActivity;->") })
            assertEquals("$name: one SETUP_PASSKEY banner check", readCount + 1, gated.sumOf { passkeyGates(it.second).size })
            assertTrue("$name: BuildVars' own write stays", gated.none { it.first == "Lorg/telegram/messenger/BuildVars;" })

            val context = PatchContexts.of(ExtensionDex.classes() + hosts)
            assertEquals("$name: no warning", emptyList<String>(), PatchLogCapture.warnings { passkeyGatePatch.execute(context) })

            for ((type, stock) in gated) {
                val where = "$name: $type->${stock.name}"
                val gates = passkeyGates(stock).toSet()
                val onPage = type == PRIVACY_PAGE
                val before = stock.controlBody()
                val after = context.tgMutableClassDefBy(type).methods.single {
                    it.origName == stock.origName && it.origParameterTypes == stock.origParameterTypes && it.origReturnType == stock.origReturnType
                }.controlBody().filter { it.opcode != Opcode.NOP }
                val expected = mutableListOf<List<Any?>>()
                for ((index, instruction) in before.withIndex()) {
                    if (instruction.opcode == Opcode.NOP) continue
                    expected += instruction.shape()
                    if (index in gates) {
                        expected += when {
                            !onPage -> listOf(Opcode.INVOKE_STATIC_RANGE, PASSKEYS_WORK)
                            before[index + 2].opcode == Opcode.IGET_OBJECT -> listOf(Opcode.INVOKE_STATIC, PASSKEYS_TAPPED)
                            else -> listOf(Opcode.INVOKE_STATIC, PASSKEYS_LISTED)
                        }
                        expected += listOf(Opcode.MOVE_RESULT, null)
                    }
                }
                assertEquals("$where: hooked after each gate, stock otherwise", expected, after.map { it.shape() })
                // The hook reads and writes back the gate's own register.
                var at = 0
                for ((index, instruction) in before.withIndex()) {
                    if (instruction.opcode == Opcode.NOP) continue
                    at++
                    if (index !in gates) continue
                    val register = (instruction as OneRegisterInstruction).registerA
                    if (onPage) {
                        val page = (before[index + 2] as TwoRegisterInstruction).registerB
                        val call = after[at] as FiveRegisterInstruction
                        assertEquals("$where: the call takes v$register and the page", listOf(2, register, page),
                            listOf(call.registerCount, call.registerC, call.registerD))
                    } else {
                        val call = after[at] as RegisterRangeInstruction
                        assertEquals("$where: the call takes v$register", listOf(register, 1), listOf(call.startRegister, call.registerCount))
                    }
                    assertEquals("$where: the answer goes back to v$register", register, (after[at + 1] as OneRegisterInstruction).registerA)
                    at += 2
                }
            }
        }
    }

    @Test
    fun `passkeys already on the account show with nothing about making one on each declared build`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val found = FixtureDex.classesWhere(build, { true }) { method ->
                passkeyGates(method).isNotEmpty() || passkeyListEnd(method) != null || method.controlBody().any { it.controlRef() in LIST_USES }
            }
            val page = found.single { it.origType == PRIVACY_PAGE }
            val (tap, row) = page.methods.filter { passkeyGates(it).isNotEmpty() }.partition { opens(it) }
                .let { (tap, row) -> tap.single() to row.single() }
            val list = tap.controlBody()[passkeyGates(tap).single() + 2].controlRef()!!
            assertTrue("$name: the tap reads a list next: $list", list.startsWith("$PRIVACY_PAGE->") && list.endsWith(":Ljava/util/ArrayList;"))
            val opened = tap.controlBody().let { body -> body[body.indexOfFirst { it.controlRef() == OPEN_PASSKEYS } - 1] }
            assertEquals("$name: the Passkeys page opens with that list", list, opened.controlRef())

            // The server's answer goes in that list and the rows are built again, which is when the row turns up.
            val answers = found.flatMap { it.methods }.flatMap { method ->
                val body = method.controlBody()
                body.indices.filter { body[it].opcode == Opcode.IPUT_OBJECT && body[it].controlRef() == list && body[it - 1].controlRef() == SERVER_LIST }
                    .map { (body[it + 1] as ReferenceInstruction).reference.toString() }
            }
            assertEquals("$name: the answer rebuilds the rows", listOf(row.toString()), answers)

            // Deleting one is a request to Telegram, with no check of ours in the way.
            val delete = found.single { it.origType == PASSKEYS_PAGE }.methods.single { method ->
                method.controlBody().any { it.controlRef() == DELETE_PASSKEY }
            }
            assertTrue("$name: deleting asks Telegram's server", delete.controlBody().any { "ConnectionsManager;->sendRequest" in it.controlRef().orEmpty() })
            assertEquals("$name: deleting has no passkey check", emptyList<Int>(), passkeyGates(delete))

            val context = PatchContexts.of(ExtensionDex.classes() + found)
            assertEquals("$name: no warning", emptyList<String>(), PatchLogCapture.warnings { passkeyGatePatch.execute(context) })
            val stub = context.tgMutableClassDefBy(SIGN_IN_HELP).methods.single { it.name == "savedPasskeys" }.controlBody()
            assertEquals("$name: the stub reads the page's list", listOf(PRIVACY_PAGE, list, null), stub.map { it.controlRef() })

            val owner = found.single { cls -> cls.methods.any { passkeyListEnd(it) != null } }
            val filler = owner.methods.single { passkeyListEnd(it) != null }
            val before = filler.controlBody()
            val end = passkeyListEnd(filler)!!
            val after = context.tgMutableClassDefBy(owner.origType).methods.single { it.name == filler.name && it.parameterTypes == filler.parameterTypes }
                .controlBody()
            val hook = after.indexOfFirst { it.controlRef() == PASSKEYS_ADDABLE }
            assertEquals("$name: the check goes where the list ends", end.index, hook)
            assertEquals("$name: Telegram's rows are all still there", before.map { it.shape() }.filter { it[0] != Opcode.NOP },
                (after.take(hook) + after.drop(hook + 3)).map { it.shape() }.filter { it[0] != Opcode.NOP })
            assertEquals("$name: the loop over the passkeys comes out at the check", hook,
                after.filter { it.opcode == Opcode.IF_GE }.map { (it as BuilderOffsetInstruction).target.location.index }.single())
            val skip = after[hook + 2]
            assertEquals("$name: a no is what skips", Opcode.IF_EQZ, skip.opcode)
            assertEquals(end.free, (skip as OneRegisterInstruction).registerA)
            val landing = (skip as BuilderOffsetInstruction).target.location.index
            assertEquals("$name: straight to the end", Opcode.RETURN_VOID, after[landing].opcode)
            val added = "Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z"
            assertTrue("$name: the Add button and the text come between", (hook until landing).count { after[it].controlRef() == added } >= 2)
            assertTrue("$name: no row comes after it", (landing until after.size).none { after[it].controlRef() == added })
        }
    }

    private fun opens(method: com.android.tools.smali.dexlib2.iface.Method) = method.controlBody().any { it.controlRef() == OPEN_PASSKEYS }

    private val read = """
        .method public static plain()Z
            .registers 1
            sget-boolean v0, Lorg/telegram/messenger/BuildVars;->SUPPORTS_PASSKEYS:Z
            return v0
        .end method
    """.trimIndent()

    private val banner = """
        .method public static banner(Ljava/util/Set;)Z
            .registers 2
            const-string v0, "SETUP_PASSKEY"
            invoke-interface {p0, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z
            move-result v0
            return v0
        .end method
    """.trimIndent()

    private fun warningsFor(smali: String): List<String> {
        val host = ImmutableClassDef.of(assemble(hostClass("Lcom/example/Host;", smali)))
        return PatchLogCapture.warnings { passkeyGatePatch.execute(PatchContexts.of(ExtensionDex.classes() + host)) }
    }

    @Test
    fun `a check something else jumps onto is left alone and named`() {
        val host = ImmutableClassDef.of(assemble(hostClass("Lcom/example/Host;", read + "\n\n" + banner + "\n\n" + """
            .method public static loop()V
                .registers 1
                sget-boolean v0, Lorg/telegram/messenger/BuildVars;->SUPPORTS_PASSKEYS:Z
                :check
                if-nez v0, :done
                const/4 v0, 0x1
                goto :check
                :done
                return-void
            .end method
        """.trimIndent())))
        val context = PatchContexts.of(ExtensionDex.classes() + host)
        val warnings = PatchLogCapture.warnings { passkeyGatePatch.execute(context) }
        assertEquals(listOf(NO_LIST, "Passkeys: 1 of 3 passkey checks have another way in, so those still offer passkeys on a " +
            "re-signed install."), warnings)
        val patched = context.tgMutableClassDefBy("Lcom/example/Host;").methods.associateBy { it.name }
        assertEquals(PASSKEYS_WORK, patched.getValue("plain").controlBody()[1].controlRef())
        assertEquals(PASSKEYS_WORK, patched.getValue("banner").controlBody()[3].controlRef())
        assertEquals(listOf(Opcode.SGET_BOOLEAN, Opcode.IF_NEZ, Opcode.CONST_4, Opcode.GOTO, Opcode.RETURN_VOID),
            patched.getValue("loop").controlBody().map { it.opcode })
    }

    @Test
    fun `a build that lost one kind of check says which`() {
        assertEquals(listOf("Passkeys: the chat list's check for the set up a passkey banner wasn't found, so the " +
            "banner can still show on a re-signed install.", NO_LIST), warningsFor(read))
        assertEquals(listOf("Passkeys: Telegram's passkey switch wasn't read anywhere, so a re-signed install still " +
            "offers passkey setup and the passkey step at sign-in.", NO_LIST), warningsFor(banner))
        assertEquals(listOf(NO_LIST), warningsFor(read + "\n\n" + banner))
    }

    @Test
    fun `a build without passkey checks patches on and says so`() {
        val context = PatchContexts.of(ExtensionDex.classes())
        val warnings = PatchLogCapture.warnings { passkeyGatePatch.execute(context) }
        assertEquals(1, warnings.size)
        assertTrue(warnings.single(), warnings.single().startsWith("Passkeys:"))
    }

    /**
     * The one method that builds the passkey login request holds the step's switch read, and the
     * inlined login's own test reads that register again with nothing writing it in between, so the
     * extension's answer from the step's hook is what lets the login request go out.
     */
    private fun assertInlinedLoginRetestsStepRead(name: String, gated: List<com.android.tools.smali.dexlib2.iface.Method>) {
        val step = gated.single { method -> method.controlBody().any { it.origRef() == INIT_PASSKEY_LOGIN } }
        val body = step.controlBody()
        val gate = passkeyGates(step).single { body[it].opcode == Opcode.SGET_BOOLEAN }
        val register = (body[gate] as OneRegisterInstruction).registerA
        val request = body.indexOfFirst { it.origRef() == INIT_PASSKEY_LOGIN }
        val tests = (gate + 1 until request).filter { body[it].opcode in TESTS && (body[it] as OneRegisterInstruction).registerA == register }
        assertEquals("$name: the step's check and the inlined login's check test v$register", 2, tests.size)
        // Since 13.4 the request itself can go in v$register once the login's check has read it.
        val writes = (gate + 1 until tests.last()).map { body[it] }
            .filter { it.opcode !in TESTS && it is OneRegisterInstruction && it.registerA == register && it.opcode !in STORES }
        assertEquals("$name: nothing writes v$register between the read and the login's check", emptyList<Opcode>(), writes.map { it.opcode })
    }

    private companion object {
        const val NO_LIST = "Passkeys: the privacy page's list of passkeys wasn't found where it's expected, so passkeys already on the " +
            "account stay out of sight on a re-signed install."
        const val PASSKEYS_PAGE = "Lorg/telegram/ui/PasskeysActivity;"
        const val OPEN_PASSKEYS = "$PASSKEYS_PAGE-><init>(Ljava/util/ArrayList;)V"
        const val SERVER_LIST = "Lorg/telegram/tgnet/tl/TL_account\$Passkeys;->passkeys:Ljava/util/ArrayList;"
        const val DELETE_PASSKEY = "Lorg/telegram/tgnet/tl/TL_account\$deletePasskey;-><init>()V"
        val LIST_USES = setOf(SERVER_LIST, DELETE_PASSKEY)
        const val PASSKEY_LOGIN = "Lorg/telegram/messenger/PasskeysController;->login"
        const val INIT_PASSKEY_LOGIN = "Lorg/telegram/tgnet/tl/TL_account\$initPasskeyLogin;-><init>()V"
        val TESTS = setOf(Opcode.IF_EQZ, Opcode.IF_NEZ)
        val STORES = setOf(Opcode.IPUT_BOOLEAN, Opcode.SPUT_BOOLEAN, Opcode.IPUT, Opcode.SPUT, Opcode.APUT_BOOLEAN)
    }
}
