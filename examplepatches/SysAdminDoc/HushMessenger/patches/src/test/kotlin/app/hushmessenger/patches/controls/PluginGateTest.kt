package app.hushmessenger.patches.controls

import app.hushmessenger.patches.StockFixtureCache
import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.junit.jupiter.api.Tag

private const val GATE = "LX/PgGate;"
private const val QR_CHECK = "LX/QrCheck;"
private const val QR_BUTTON = "LX/QrButton;"
private const val QR_BAR = "LX/QrBar;"
private const val SESSION = "Lcom/facebook/auth/usersession/FbUserSession;"
internal const val SYNTHETIC_PLUGIN_GATE = "$GATE->A00(Ljava/lang/String;)Ljava/lang/Boolean;"
internal const val SYNTHETIC_SEARCH_QR = "$QR_CHECK->A01($SESSION)Z"
private const val STATIC = 0x9

/** 591's gate cut down: the allowlist check that traces under the tag, and null for everything else (p1 is v6). */
private val GATE_BODY = """
    const/4 v4, 0x0
    if-eqz p1, :none
    sget-object v0, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;
    invoke-interface {v0, p1}, Ljava/util/List;->contains(Ljava/lang/Object;)Z
    move-result v0
    if-nez v0, :none
    const-string v1, "$PLUGIN_GATE_TAG"
    invoke-static {v4}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
    move-result-object v0
    return-object v0
    :none
    const/4 v1, 0x0
    return-object v1
""".trimIndent()

/** 591's search QR check: its sibling's capability test, then a flag (here a constant). */
private val CHECK_BODY = """
    invoke-static {p0}, $QR_CHECK->A00($SESSION)Z
    move-result v0
    if-eqz v0, :no
    const/4 v0, 0x1
    return v0
    :no
    const/4 v0, 0x0
    return v0
""".trimIndent()

/** The search bar as 591's builder makes it: another session check first, then the QR check right before the button. */
private val BAR_BODY = """
    const/4 v1, 0x0
    invoke-static {p0}, LX/QrOther;->A05($SESSION)Z
    move-result v0
    if-eqz v0, :end
    invoke-static {p0}, $QR_CHECK->A01($SESSION)Z
    move-result v0
    if-eqz v0, :end
    new-instance v1, $QR_BUTTON
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V
    :end
    return-object v1
""".trimIndent()

private fun gate(body: String = GATE_BODY) = fixtureMethod(SYNTHETIC_PLUGIN_GATE, body, 7)
private fun check(body: String = CHECK_BODY) = fixtureMethod(SYNTHETIC_SEARCH_QR, body, 3, STATIC)

internal fun pluginGateFixture(method: MutableMethod = gate()): List<MutableClass> = listOf(fixtureClass(GATE, listOf(method)))

internal fun searchQrFixture(method: MutableMethod = check(), bar: String = BAR_BODY): List<MutableClass> = listOf(
    fixtureClass(QR_CHECK, listOf(method, fixtureMethod("$QR_CHECK->A00($SESSION)Z", "const/4 v0, 0x1\nreturn v0", 3, STATIC))),
    fixtureClass(QR_BUTTON, listOf(fixtureMethod("$QR_BUTTON->render(LX/QrContext;)Ljava/lang/Object;",
        "const-string v0, \"$QR_SEARCH_BUTTON_MARK\"\nconst/4 v0, 0x0\nreturn-object v0", 2))),
    fixtureClass(QR_BAR, listOf(fixtureMethod("$QR_BAR->A00($SESSION)Ljava/lang/Object;", bar, 6, STATIC))),
)

private fun MutableMethod.code(): List<Instruction> = implementation!!.instructions.toList()

private fun target(instruction: Instruction) = (instruction as BuilderOffsetInstruction).target.location.index

/** The gate asks first, each answer lands where it should, and the stock body follows untouched. */
private fun assertGateHook(method: MutableMethod, before: List<Instruction>, label: String) {
    val after = method.code()
    assertEquals(PLUGIN_GATE_HELPER, (after[0] as ReferenceInstruction).reference.toString(), label)
    assertEquals(listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.IF_GTZ, Opcode.SGET_OBJECT, Opcode.RETURN_OBJECT,
        Opcode.SGET_OBJECT, Opcode.RETURN_OBJECT), after.take(8).map { it.opcode }, label)
    assertEquals("Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;", (after[4] as ReferenceInstruction).reference.toString(), label)
    assertEquals("Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;", (after[6] as ReferenceInstruction).reference.toString(), label)
    assertEquals(8, target(after[2]), label)
    assertEquals(6, target(after[3]), label)
    assertEquals(before.map { it.opcode }, after.drop(8).map { it.opcode }, label)
}

private fun assertQrHook(method: MutableMethod, before: List<Instruction>, label: String) {
    val after = method.code()
    assertEquals(SEARCH_QR_HELPER, (after[0] as ReferenceInstruction).reference.toString(), label)
    assertEquals(listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.CONST_4, Opcode.RETURN), after.take(5).map { it.opcode }, label)
    assertEquals(5, target(after[2]), label)
    assertEquals(before.map { it.opcode }, after.drop(5).map { it.opcode }, label)
}

class PluginGateTest {
    @AfterTest fun reset() {
        activeProfile = SYNTHETIC_PROFILE
    }

    @Test fun theGateAndTheSearchBarCheckAskTheExtensionFirstAndTheGateGoesInOnce() {
        val gate = gate()
        val check = check()
        assertEquals(listOf(SYNTHETIC_PLUGIN_GATE), findPluginGate(pluginGateFixture(gate)).map { it.hookId() })
        assertEquals(listOf(SYNTHETIC_SEARCH_QR), findSearchQr(searchQrFixture(check)).map { it.hookId() })
        val mirrored = findControls(pluginGateFixture() + searchQrFixture())
        assertEquals(listOf(SYNTHETIC_PLUGIN_GATE), mirrored.getValue(PLUGIN_GATE).map { it.hookId() })
        assertEquals(listOf(SYNTHETIC_SEARCH_QR), mirrored.getValue(SEARCH_QR).map { it.hookId() })
        val gateBefore = gate.code()
        val checkBefore = check.code()
        injectControl("qr_code", mapOf(PLUGIN_GATE to listOf(gate), SEARCH_QR to listOf(check)))
        assertGateHook(gate, gateBefore, "gate")
        assertQrHook(check, checkBefore, "search bar")
        // Show People tab and Hide the Get started tip share the gate and find it in place.
        injectControl("get_started_tip", mapOf(PLUGIN_GATE to listOf(gate)))
        injectControl("tab_people_show", mapOf(PLUGIN_GATE to listOf(gate)))
        assertGateHook(gate, gateBefore, "gate after the other two")
    }

    @Test fun aChangedGateOrSearchBarIsNotTakenAndABranchOntoTheStartIsRefusedBeforeAnyEdit() {
        for ((case, fixture) in listOf(
            "the gate became static" to pluginGateFixture(fixtureMethod(SYNTHETIC_PLUGIN_GATE, GATE_BODY, 7, STATIC)),
            "a second method traces under the tag" to pluginGateFixture() + fixtureClass("LX/PgOther;",
                listOf(fixtureMethod("LX/PgOther;->A00(Ljava/lang/String;)Ljava/lang/Boolean;", GATE_BODY, 7))),
        )) assertEquals(emptyList(), findPluginGate(fixture).map { it.hookId() }, case)
        for ((case, fixture) in listOf(
            "the QR check's answer doesn't skip the button" to searchQrFixture(bar = """
                const/4 v1, 0x0
                invoke-static {p0}, $QR_CHECK->A01($SESSION)Z
                move-result v0
                if-eqz v0, :make
                :make
                new-instance v1, $QR_BUTTON
                invoke-direct {v1}, Ljava/lang/Object;-><init>()V
                return-object v1
            """.trimIndent()),
            "another place asks a different check" to searchQrFixture() + fixtureClass("LX/QrBar2;", listOf(fixtureMethod(
                "LX/QrBar2;->A00($SESSION)Ljava/lang/Object;", BAR_BODY.replace("$QR_CHECK->A01", "LX/QrOther;->A06"), 6, STATIC))),
        )) assertEquals(emptyList(), findSearchQr(fixture).map { it.hookId() }, case)
        // Both throw before either method changes.
        val looping = gate(GATE_BODY.replace("const/4 v4, 0x0\n", ":top\nconst/4 v4, 0x0\nif-eqz v0, :top\n"))
        val check = check()
        val before = looping.code() to check.code()
        assertFailsWith<PatchException> { injectControl("qr_code", mapOf(PLUGIN_GATE to listOf(looping), SEARCH_QR to listOf(check))) }
        assertEquals(before, looping.code() to check.code())
    }

    @Tag("native") @Test fun everySupportedBuildAsksAtTheGateAndAtTheSearchBarCheck() {
        for (apk in stockApksByProfile()) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val classes = StockFixtureCache.classes(apk)
            val gates = findPluginGate(classes)
            val checks = findSearchQr(classes)
            assertEquals(activeProfile.hooks.getValue(PLUGIN_GATE), gates.map { it.hookId() }.toSet(), code)
            assertEquals(activeProfile.hooks.getValue(SEARCH_QR), checks.map { it.hookId() }.toSet(), code)
            val gate = MutableMethod(gates.single())
            val check = MutableMethod(checks.single())
            val before = gate.code() to check.code()
            injectControl("qr_code", mapOf(PLUGIN_GATE to listOf(gate), SEARCH_QR to listOf(check)))
            assertGateHook(gate, before.first, "$code gate")
            assertQrHook(check, before.second, "$code search bar")
        }
    }
}
