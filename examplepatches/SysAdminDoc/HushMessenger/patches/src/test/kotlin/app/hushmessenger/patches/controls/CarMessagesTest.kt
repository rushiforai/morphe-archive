package app.hushmessenger.patches.controls

import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore
import com.android.tools.smali.dexlib2.writer.pool.DexPool
import java.lang.ref.WeakReference
import java.nio.ByteBuffer
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.jupiter.api.Tag
import app.hushmessenger.patches.StockFixtureCache

private const val CAR_EXTENDER = "LX/0Qq;"
private const val BUILDER = "LX/0M6;"
internal const val SYNTHETIC_CAR_EXTEND = "$CAR_EXTENDER->AhZ($BUILDER)V"

/**
 * The extender's extend as 585 ships it, cut to the car bundle: the chat goes in under car_conversation when there is
 * one, then the bundle goes into the builder's extras under android.car.EXTENSIONS. Five registers, p0 is v3.
 */
private val EXTEND_BODY = """
    new-instance v2, Landroid/os/Bundle;
    invoke-direct {v2}, Landroid/os/Bundle;-><init>()V
    iget-object v0, p0, $CAR_EXTENDER->A02:LX/0Qr;
    if-eqz v0, :no_chat
    invoke-static {v0}, $CAR_EXTENDER->A00(LX/0Qr;)Landroid/os/Bundle;
    move-result-object v1
    const-string v0, "$CAR_CONVERSATION"
    invoke-virtual {v2, v0, v1}, Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V
    :no_chat
    iget-object v1, p1, $BUILDER->A0E:Landroid/os/Bundle;
    if-nez v1, :has_extras
    new-instance v1, Landroid/os/Bundle;
    invoke-direct {v1}, Landroid/os/Bundle;-><init>()V
    iput-object v1, p1, $BUILDER->A0E:Landroid/os/Bundle;
    :has_extras
    const-string v0, "$CAR_EXTENSIONS"
    invoke-virtual {v1, v0, v2}, Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V
    return-void
""".trimIndent()

private fun extend(body: String = EXTEND_BODY, flags: Int = AccessFlags.PUBLIC.value, id: String = SYNTHETIC_CAR_EXTEND): MutableMethod =
    fixtureMethod(id, body, registers = 5, flags = flags)

/** The bundle maker beside it writes the chat's read and reply intents, and never stores the car bundle itself. */
private fun conversationBundle() = fixtureMethod("$CAR_EXTENDER->A00(LX/0Qr;)Landroid/os/Bundle;", """
    new-instance v0, Landroid/os/Bundle;
    invoke-direct {v0}, Landroid/os/Bundle;-><init>()V
    const-string v1, "on_read"
    return-object v0
""".trimIndent(), registers = 3, flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)

private const val CAR_GATE_OWNER = "LX/A7a;"
internal const val SYNTHETIC_CAR_GATE = "$CAR_GATE_OWNER->A00(Landroid/graphics/Bitmap;)V"
private const val CONFIG = "Lcom/facebook/mobileconfig/factory/MobileConfigUnsafeContext;"

private const val FLAG_HELPER = "LX/18A;->A1Z(Ljava/lang/Object;J)Z"

/**
 * The notification's bitmap callback as 587 ships it, cut to the flag check: the server flag's answer skips the whole
 * car extender block when it's off. Six registers, p0 is v4.
 */
private val GATE_BODY = """
    iget-object v1, p0, $CAR_GATE_OWNER->A00:Ljava/lang/Object;
    const-wide v2, 0x0081026700011820L
    invoke-static {v1, v2, v3}, $FLAG_HELPER
    move-result v1
    if-eqz v1, :no_car
    const-string v2, "$CAR_EXTENSION_STEP"
    new-instance v1, $CAR_EXTENDER
    invoke-direct {v1}, $CAR_EXTENDER-><init>()V
    :no_car
    return-void
""".trimIndent()

/** 586 cast the config and asked it directly instead of going through the static helper. */
private val CAST_GATE_BODY = """
    iget-object v1, p0, $CAR_GATE_OWNER->A00:Ljava/lang/Object;
    const-wide v2, 0x0081026700011820L
    check-cast v1, $CONFIG
    invoke-interface {v1, v2, v3}, $CONFIG->B1R(J)Z
    move-result v1
    if-eqz v1, :no_car
    const-string v2, "$CAR_EXTENSION_STEP"
    new-instance v1, $CAR_EXTENDER
    invoke-direct {v1}, $CAR_EXTENDER-><init>()V
    :no_car
    return-void
""".trimIndent()

/** 591 asks whether a car is connected between the flag's branch and the step, and skips the step without one. */
private val CAR_CHECK_GATE_BODY = """
    iget-object v1, p0, $CAR_GATE_OWNER->A00:Ljava/lang/Object;
    const-wide v2, 0x0081026700011820L
    invoke-static {v1, v2, v3}, $FLAG_HELPER
    move-result v1
    if-eqz v1, :no_car
    iget-boolean v1, p0, $CAR_GATE_OWNER->A01:Z
    if-eqz v1, :no_car
    const-string v2, "$CAR_EXTENSION_STEP"
    new-instance v1, $CAR_EXTENDER
    invoke-direct {v1}, $CAR_EXTENDER-><init>()V
    :no_car
    return-void
""".trimIndent()

private fun gate(body: String = GATE_BODY, id: String = SYNTHETIC_CAR_GATE): MutableMethod = fixtureMethod(id, body, registers = 6)

internal fun carMessagesFixture(extendMethod: MutableMethod = extend(), gateMethod: MutableMethod = gate()): List<MutableClass> =
    listOf(fixtureClass(CAR_EXTENDER, listOf(extendMethod, conversationBundle())), fixtureClass(CAR_GATE_OWNER, listOf(gateMethod)))

private fun Method.code() = implementation!!.instructions.toList()

class CarMessagesTest {
    @AfterTest fun reset() {
        activeProfile = SYNTHETIC_PROFILE
    }

    private fun found(classes: List<MutableClass>) = mirroredControls(classes).getValue(CAR_MESSAGES).map { it.hookId() }

    @Test fun theExtendIsTheOneMethodThatWritesTheChatAndStoresTheCarBundle() {
        assertEquals(listOf(SYNTHETIC_CAR_EXTEND), found(carMessagesFixture()))
        validateControls(mirroredControls(carMessagesFixture()), setOf(CAR_MESSAGES))
        assertEquals(setOf(SYNTHETIC_CAR_EXTEND), SYNTHETIC_PROFILE.hooks.getValue(CAR_MESSAGES))
        assertEquals(setOf("LX/0Os;->Av7(LX/0JO;)V"), BASE_PROFILE.hooks.getValue(CAR_MESSAGES))
    }

    @Test fun lookalikesAreNotTheExtender() {
        val cases = mapOf(
            "static" to carMessagesFixture(extend(flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)),
            "no chat key" to carMessagesFixture(extend(EXTEND_BODY.replace("\"$CAR_CONVERSATION\"", "\"car_other\""))),
            "the bundle stored under another key" to carMessagesFixture(extend(EXTEND_BODY.replace("\"$CAR_EXTENSIONS\"", "\"android.wearable.EXTENSIONS\""))),
            "the key loaded into another register" to carMessagesFixture(extend(EXTEND_BODY.replace(
                "const-string v0, \"$CAR_EXTENSIONS\"", "const-string v0, \"$CAR_EXTENSIONS\"\nmove-object v0, v1"))),
            "work after the store" to carMessagesFixture(extend(EXTEND_BODY.replace("return-void", "const/4 v2, 0x0\nreturn-void"))),
            "a jump to the return" to carMessagesFixture(extend(EXTEND_BODY.replace("if-nez v1, :has_extras", "if-nez v1, :has_extras\nif-eqz v2, :done")
                .replace("return-void", ":done\nreturn-void"))),
            "two writers" to carMessagesFixture() + listOf(fixtureClass("LX/Other;", listOf(extend(id = "LX/Other;->AhZ($BUILDER)V")))),
            "no extender" to listOf(fixtureClass("LX/Unrelated;")),
        )
        for ((case, classes) in cases) {
            assertTrue(found(classes).isEmpty(), case)
            assertFailsWith<PatchException>(case) { validateControls(mirroredControls(classes), setOf(CAR_MESSAGES)) }
        }
    }

    @Test fun theCarBundleGoesToTheExtensionRightBeforeTheReturn() {
        val method = extend()
        val before = method.code()
        injectControl(CAR_MESSAGES, mapOf(CAR_MESSAGES to listOf(method)))
        val code = method.code()
        assertEquals(before.size + 1, code.size)
        assertEquals(before.dropLast(1), code.dropLast(2))
        val call = code[code.size - 2]
        assertEquals(Opcode.INVOKE_STATIC_RANGE, call.opcode)
        assertEquals(CAR_MESSAGES_CALL, (call as ReferenceInstruction).reference.toString())
        assertEquals(2, (call as RegisterRangeInstruction).startRegister)
        assertEquals(1, call.registerCount)
        assertEquals(Opcode.RETURN_VOID, code.last().opcode)
    }

    @Test fun anUnusableExtendRefusesTheSwitchBeforeAnyEdit() {
        val cases = mapOf(
            "work after the store" to extend(EXTEND_BODY.replace("return-void", "const/4 v2, 0x0\nreturn-void")),
            "no chat key" to extend(EXTEND_BODY.replace("\"$CAR_CONVERSATION\"", "\"car_other\"")),
            "the bundle maker" to conversationBundle(),
        )
        for ((case, bad) in cases) {
            val badBefore = bad.code()
            assertFailsWith<PatchException>(case) { injectControl(CAR_MESSAGES, mapOf(CAR_MESSAGES to listOf(bad))) }
            assertEquals(badBefore, bad.code(), case)
        }
    }

    private fun foundGate(classes: List<MutableClass>) = mirroredControls(classes).getValue(CAR_EXTENSION_GATE).map { it.hookId() }

    @Test fun theGateIsTheOneFlagCheckInFrontOfTheCarExtender() {
        assertEquals(listOf(SYNTHETIC_CAR_GATE), foundGate(carMessagesFixture()))
        assertEquals(listOf(SYNTHETIC_CAR_GATE), foundGate(carMessagesFixture(gateMethod = gate(CAST_GATE_BODY))), "586's cast read")
        assertEquals(listOf(SYNTHETIC_CAR_GATE), foundGate(carMessagesFixture(gateMethod = gate(CAR_CHECK_GATE_BODY))), "591's car check")
        validateControls(mirroredControls(carMessagesFixture()), setOf(CAR_MESSAGES, CAR_EXTENSION_GATE))
        assertEquals(setOf(SYNTHETIC_CAR_GATE), SYNTHETIC_PROFILE.hooks.getValue(CAR_EXTENSION_GATE))
        assertEquals(setOf("LX/A0x;->A00(Landroid/graphics/Bitmap;)V"),
            BASE_PROFILE.hooks.getValue(CAR_EXTENSION_GATE))
    }

    /** The gate scan on classes read back from a dex file, the way the patcher reads Messenger's. */
    private fun scanGateInDex(): WeakReference<DexBackedDexFile> {
        val pool = DexPool(Opcodes.getDefault())
        carMessagesFixture().forEach { pool.internClass(it) }
        val store = MemoryDataStore()
        pool.writeTo(store)
        val dex = DexBackedDexFile(Opcodes.getDefault(), ByteBuffer.wrap(store.data))
        val gates = findCarExtensionGate(dex.classes)
        assertEquals(listOf(SYNTHETIC_CAR_GATE), gates.map { it.hookId() })
        assertNotNull(gates.single().carExtensionGate())
        return WeakReference(dex)
    }

    @Test fun theGateScanLetsGoOfTheDexFileItRead() {
        val dex = scanGateInDex()
        var tries = 0
        while (dex.get() != null && tries++ < 20) {
            System.gc()
            Thread.sleep(50)
        }
        assertNull(dex.get(), "the gate scan still holds the dex file it read")
    }

    @Test fun lookalikeFlagChecksAreNotTheGate() {
        val cases = mapOf(
            "another flag" to GATE_BODY.replace("0x0081026700011820L", "0x0081027700011859L"),
            "the id in other registers" to GATE_BODY.replace("invoke-static {v1, v2, v3}", "invoke-static {v1, v3, v4}"),
            "a helper of another signature" to GATE_BODY.replace(FLAG_HELPER, "LX/18A;->A1Z(LX/Other;J)Z"),
            "an instance helper" to GATE_BODY.replace("invoke-static {v1, v2, v3}", "invoke-virtual {v1, v2, v3}"),
            "work between the id and the helper" to GATE_BODY.replace("invoke-static", "nop\ninvoke-static"),
            "a cast read with the id in other registers" to CAST_GATE_BODY.replace("invoke-interface {v1, v2, v3}", "invoke-interface {v1, v3, v4}"),
            "another config" to CAST_GATE_BODY.replace("invoke-interface {v1, v2, v3}, $CONFIG", "invoke-interface {v1, v2, v3}, LX/Other;"),
            "no cast" to CAST_GATE_BODY.replace("check-cast v1, $CONFIG", "nop"),
            "the branch on another register" to GATE_BODY.replace("if-eqz v1, :no_car", "if-eqz v0, :no_car"),
            "an if-nez" to GATE_BODY.replace("if-eqz v1", "if-nez v1"),
            "a jump straight to the branch" to GATE_BODY.replace("iget-object v1, p0", "if-nez p1, :check\niget-object v1, p0")
                .replace("if-eqz v1, :no_car", ":check\nif-eqz v1, :no_car"),
            "the step logged twice" to GATE_BODY.replace("return-void", "const-string v2, \"$CAR_EXTENSION_STEP\"\nreturn-void"),
            "the step ahead of the flag's branch" to GATE_BODY.replace("const-string v2, \"$CAR_EXTENSION_STEP\"\n", "")
                .replace("iget-object v1, p0", "const-string v2, \"$CAR_EXTENSION_STEP\"\niget-object v1, p0"),
            "the flag read twice" to CAR_CHECK_GATE_BODY.replace("iget-boolean v1, p0, $CAR_GATE_OWNER->A01:Z",
                "const-wide v2, 0x0081026700011820L\ninvoke-static {v1, v2, v3}, $FLAG_HELPER\nmove-result v1"),
        )
        for ((case, body) in cases) {
            val classes = carMessagesFixture(gateMethod = gate(body))
            assertTrue(foundGate(classes).isEmpty(), case)
            assertFailsWith<PatchException>(case) { validateControls(mirroredControls(classes), setOf(CAR_EXTENSION_GATE)) }
        }
        val two = carMessagesFixture() + listOf(fixtureClass("LX/Other;", listOf(gate(id = "LX/Other;->A00(Landroid/graphics/Bitmap;)V"))))
        assertTrue(foundGate(two).isEmpty(), "two methods log the step")
    }

    @Test fun theFlagsAnswerGoesThroughTheExtensionBeforeTheBranch() {
        val method = gate()
        val before = method.code()
        injectControl(CAR_EXTENSION_GATE, mapOf(CAR_EXTENSION_GATE to listOf(method)))
        val code = method.code()
        val at = before.indexOfFirst { it.opcode == Opcode.MOVE_RESULT } + 1
        assertEquals(before.size + 2, code.size)
        assertEquals(before.take(at), code.take(at))
        assertEquals(before.drop(at), code.drop(at + 2))
        val call = code[at]
        assertEquals(Opcode.INVOKE_STATIC_RANGE, call.opcode)
        assertEquals(CAR_EXTENSION_CALL, (call as ReferenceInstruction).reference.toString())
        assertEquals(1, (call as RegisterRangeInstruction).startRegister)
        assertEquals(1, call.registerCount)
        assertEquals(Opcode.MOVE_RESULT, code[at + 1].opcode)
        assertEquals(1, (code[at + 1] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.IF_EQZ, code[at + 2].opcode)
    }

    @Test fun anUnusableGateRefusesTheSwitchBeforeAnyEdit() {
        val cases = mapOf(
            "another flag" to gate(GATE_BODY.replace("0x0081026700011820L", "0x0081027700011859L")),
            "the extender" to extend(),
        )
        for ((case, bad) in cases) {
            val badBefore = bad.code()
            assertFailsWith<PatchException>(case) { injectControl(CAR_EXTENSION_GATE, mapOf(CAR_EXTENSION_GATE to listOf(bad))) }
            assertEquals(badBefore, bad.code(), case)
        }
    }

    @Tag("native") @Test fun everySupportedBuildGatesItsCarBundleOnceAndHandsItOverFromOneExtend() {
        val apks = stockApksByProfile()
        for (apk in apks) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val classes = StockFixtureCache.classes(apk)
            val extenders = findCarMessages(classes)
            val gates = findCarExtensionGate(classes)
            assertEquals(activeProfile.hooks.getValue(CAR_MESSAGES), extenders.map { it.hookId() }.toSet(), code)
            assertEquals(activeProfile.hooks.getValue(CAR_EXTENSION_GATE), gates.map { it.hookId() }.toSet(), code)
            validateControls(mapOf(CAR_MESSAGES to extenders, CAR_EXTENSION_GATE to gates), setOf(CAR_MESSAGES, CAR_EXTENSION_GATE))
            val method = MutableMethod(extenders.single())
            val before = method.code()
            method.injectCarMessages()
            val after = method.code()
            assertEquals(before.dropLast(1).map { it.opcode }, after.dropLast(2).map { it.opcode }, code)
            assertEquals(CAR_MESSAGES_CALL, (after[after.size - 2] as ReferenceInstruction).reference.toString(), code)
            assertEquals(Opcode.RETURN_VOID, after.last().opcode, code)
            val gate = MutableMethod(gates.single())
            val gateBefore = gate.code()
            gate.injectCarExtensionGate()
            val gateAfter = gate.code()
            val at = gateAfter.indexOfFirst { (it as? ReferenceInstruction)?.reference?.toString() == CAR_EXTENSION_CALL }
            assertEquals(gateBefore.size + 2, gateAfter.size, code)
            assertEquals(Opcode.MOVE_RESULT, gateAfter[at - 1].opcode, code)
            assertEquals(Opcode.MOVE_RESULT, gateAfter[at + 1].opcode, code)
            assertEquals(Opcode.IF_EQZ, gateAfter[at + 2].opcode, code)
            // 591 asks whether a car is connected between the branch and the step.
            assertEquals(1, gateAfter.drop(at + 3).count { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == CAR_EXTENSION_STEP }, code)
        }
    }
}
