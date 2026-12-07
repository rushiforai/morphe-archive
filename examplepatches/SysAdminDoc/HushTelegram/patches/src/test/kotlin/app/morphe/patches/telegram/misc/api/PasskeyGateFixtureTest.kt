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
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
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
 * extension, in the same register, and the rest of each method is Telegram's code unchanged.
 */
class PasskeyGateFixtureTest {
    private fun Instruction.shape() = listOf(opcode, origRef())

    @Test
    fun `every passkey check asks the extension on each declared build`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val hosts = FixtureDex.classesWhere(build, { true }) { passkeyGates(it).isNotEmpty() }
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
                val before = stock.controlBody()
                val after = context.tgMutableClassDefBy(type).methods.single {
                    it.origName == stock.origName && it.origParameterTypes == stock.origParameterTypes && it.origReturnType == stock.origReturnType
                }.controlBody().filter { it.opcode != Opcode.NOP }
                val expected = mutableListOf<List<Any?>>()
                for ((index, instruction) in before.withIndex()) {
                    if (instruction.opcode == Opcode.NOP) continue
                    expected += instruction.shape()
                    if (index in gates) {
                        expected += listOf(Opcode.INVOKE_STATIC_RANGE, PASSKEYS_WORK)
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
                    val call = after[at] as RegisterRangeInstruction
                    assertEquals("$where: the call takes v$register", listOf(register, 1), listOf(call.startRegister, call.registerCount))
                    assertEquals("$where: the answer goes back to v$register", register, (after[at + 1] as OneRegisterInstruction).registerA)
                    assertEquals(PASSKEYS_WORK, call.controlRef())
                    at += 2
                }
            }
        }
    }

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
        assertEquals(listOf("Passkeys: 1 of 3 passkey checks have another way in, so those still offer passkeys on a " +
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
            "banner can still show on a re-signed install."), warningsFor(read))
        assertEquals(listOf("Passkeys: Telegram's passkey switch wasn't read anywhere, so a re-signed install still " +
            "offers passkey setup and the passkey step at sign-in."), warningsFor(banner))
        assertEquals(emptyList<String>(), warningsFor(read + "\n\n" + banner))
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
        const val PASSKEY_LOGIN = "Lorg/telegram/messenger/PasskeysController;->login"
        const val INIT_PASSKEY_LOGIN = "Lorg/telegram/tgnet/tl/TL_account\$initPasskeyLogin;-><init>()V"
        val TESTS = setOf(Opcode.IF_EQZ, Opcode.IF_NEZ)
        val STORES = setOf(Opcode.IPUT_BOOLEAN, Opcode.SPUT_BOOLEAN, Opcode.IPUT, Opcode.SPUT, Opcode.APUT_BOOLEAN)
    }
}
