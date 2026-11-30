package app.hushmessenger.patches.controls

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assumptions.assumeTrue
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame
import kotlin.test.assertTrue

private const val GAMES_HOST = "LX/CallGames;"
internal const val SYNTHETIC_HIDE_CALL_GAMES = "$GAMES_HOST->A00()Z"
private const val GAMES_SIBLING = "$GAMES_HOST->A01()Z"
private const val GAMES_CAPABILITY_LOAD = "const/16 v0, 0x71"
private const val GAMES_SECOND_FLAG = "const-wide v0, 0x8101ee000c14c8L"
private const val GAMES_CONVERTER = "sget-object v0, Lcom/facebook/rsys/call/gen/CallModel;->CONVERTER:LX/656;"
private val GAMES_TABLES = setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH, Opcode.FILL_ARRAY_DATA)

/**
 * The games gate as 588 writes it (eight registers, so p0 is v7), cut down: the current call's model, its capability
 * 0x71, then one flag on each branch before the gate answers yes.
 */
private val GAMES_GATE_BODY = """
    const v0, 0x1c074
    iget-object v4, v7, $GAMES_HOST->A06:Lcom/facebook/auth/usersession/FbUserSession;
    invoke-static {v4, v0}, LX/1DJ;->A01(LX/NSb;I)LX/19I;
    move-result-object v0
    iget-object v0, v0, LX/19I;->A00:LX/0MK;
    invoke-interface {v0}, LX/0MK;->get()Ljava/lang/Object;
    move-result-object v0
    check-cast v0, LX/1yE;
    invoke-virtual {v0}, LX/1yE;->A01()LX/Bwg;
    move-result-object v1
    $GAMES_CONVERTER
    invoke-virtual {v1, v0}, LX/Bwg;->A03(LX/656;)Ljava/lang/Object;
    move-result-object v1
    check-cast v1, Lcom/facebook/rsys/call/gen/CallModel;
    $GAMES_CAPABILITY_LOAD
    invoke-static {v1, v0}, LX/BW5;->A0M(Lcom/facebook/rsys/call/gen/CallModel;I)Z
    move-result v0
    const/4 v6, 0x0
    if-eqz v0, :answer
    invoke-static {}, LX/1B2;->A09()LX/5k2;
    move-result-object v2
    const-wide v0, 0x8101ee000114c7L
    invoke-static {v2, v0, v1}, LX/18k;->A1Y(Ljava/lang/Object;J)Z
    move-result v0
    if-eqz v0, :second
    const/4 v6, 0x1
    :answer
    return v6
    :second
    invoke-static {}, LX/1B2;->A09()LX/5k2;
    move-result-object v2
    $GAMES_SECOND_FLAG
    check-cast v2, Lcom/facebook/mobileconfig/factory/MobileConfigUnsafeContext;
    invoke-interface {v2, v0, v1}, Lcom/facebook/mobileconfig/factory/MobileConfigUnsafeContext;->BA3(J)Z
    move-result v0
    if-eqz v0, :answer
    const/4 v6, 0x1
    goto :answer
""".trimIndent()

/** The games disclaimer check on the same class, which reads a flag of its own and never the call model. */
private val GAMES_SIBLING_BODY = """
    invoke-static {}, LX/1B2;->A09()LX/5k2;
    move-result-object v2
    const-wide v0, 0x8101ee001114caL
    invoke-static {v2, v0, v1}, LX/18k;->A1Y(Ljava/lang/Object;J)Z
    move-result v0
    return v0
""".trimIndent()

private fun gamesGate(body: String = GAMES_GATE_BODY, id: String = SYNTHETIC_HIDE_CALL_GAMES, flags: Int = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, registers: Int = 8) =
    fixtureMethod(id, body, registers, flags)

/** The gate and its disclaimer sibling on one class. */
internal fun callGamesFixture(gate: MutableMethod = gamesGate()): List<MutableClass> =
    listOf(fixtureClass(GAMES_HOST, listOf(gate, fixtureMethod(GAMES_SIBLING, GAMES_SIBLING_BODY, 8, AccessFlags.PUBLIC.value or AccessFlags.FINAL.value))))

private fun MutableMethod.gamesCode() = implementation!!.instructions.toList()

private fun List<Instruction>.gamesNoNops() = filter { it.opcode != Opcode.NOP }

/** Where each branch lands, by index. A switch's or array fill's own offset names its table, so it's left out. */
private fun List<Instruction>.gamesBranches() = indices
    .filter { this[it] is BuilderOffsetInstruction && this[it].opcode !in GAMES_TABLES }
    .associateWith { (this[it] as BuilderOffsetInstruction).target.location.index }

/**
 * The switch went in at the top as six instructions: the key, the settings read, and a no answered while it's on. Off,
 * the branch lands on the stock first instruction, and every stock instruction and branch is where it was, six on.
 */
private fun assertGamesSwitch(method: MutableMethod, before: List<Instruction>, beforeBranches: Map<Int, Int>, label: String) {
    val after = method.gamesCode()
    assertEquals(before.gamesNoNops().size + 6, after.gamesNoNops().size, label)
    assertEquals(Opcode.CONST_STRING, after[0].opcode, label)
    assertEquals(HIDE_CALL_GAMES, ((after[0] as ReferenceInstruction).reference as StringReference).string, label)
    assertEquals("$SETTINGS->enabled(Ljava/lang/String;)Z", (after[1] as ReferenceInstruction).reference.toString(), label)
    assertEquals(Opcode.MOVE_RESULT, after[2].opcode, label)
    assertEquals(Opcode.IF_EQZ, after[3].opcode, label)
    assertEquals(6, (after[3] as BuilderOffsetInstruction).target.location.index, "$label: off goes on at the stock gate")
    assertEquals(Opcode.CONST_4, after[4].opcode, label)
    assertEquals(0, (after[4] as OneRegisterInstruction).registerA, label)
    assertEquals(Opcode.RETURN, after[5].opcode, label)
    assertEquals(0, (after[5] as OneRegisterInstruction).registerA, label)
    assertSame(before[0], after[6], label)
    assertStockKept(before.gamesNoNops(), after.drop(6).gamesNoNops(), label)
    assertEquals(beforeBranches.mapKeys { it.key + 6 }.mapValues { it.value + 6 }, after.gamesBranches() - 3, "$label: stock branches")
}

class HideCallGamesTest {
    @AfterTest fun reset() {
        activeProfile = SYNTHETIC_PROFILE
    }

    @Test fun theFinderAndItsMirrorTakeTheGateAndNotItsSibling() {
        assertEquals(setOf(SYNTHETIC_HIDE_CALL_GAMES), mirroredControls(callGamesFixture()).getValue(HIDE_CALL_GAMES).map { it.hookId() }.toSet())
        validateControls(mirroredControls(callGamesFixture()), setOf(HIDE_CALL_GAMES))
    }

    @Test fun theSwitchAnswersNoBeforeTheGateRuns() {
        val gate = gamesGate()
        val before = gate.gamesCode()
        val branches = before.gamesBranches()
        assertTrue(branches.isNotEmpty())
        injectControl(HIDE_CALL_GAMES, mapOf(HIDE_CALL_GAMES to listOf(gate)))
        assertGamesSwitch(gate, before, branches, "fixture")
    }

    @Test fun aGateWithNoFreeRegisterIsRefusedAndLeftAsItWas() {
        val starved = MutableMethod(gamesGate().starved())
        val before = starved.gamesCode()
        assertFailsWith<PatchException> { starved.validateHook(HIDE_CALL_GAMES) }
        assertFailsWith<PatchException> { injectControl(HIDE_CALL_GAMES, mapOf(HIDE_CALL_GAMES to listOf(starved))) }
        assertEquals(before, starved.gamesCode())
    }

    @Test fun aMethodOfAnotherShapeIsNotTheGate() {
        fun changed(from: String, to: String): String {
            assertEquals(1, GAMES_GATE_BODY.split(from).size - 1, from)
            return GAMES_GATE_BODY.replace(from, to)
        }
        val cases = listOf(
            "static" to gamesGate(flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value),
            "a parameter" to gamesGate(id = "$GAMES_HOST->A00(I)Z"),
            "another answer" to gamesGate(id = "$GAMES_HOST->A00()I"),
            "no call model converter" to gamesGate(changed(GAMES_CONVERTER, "sget-object v0, Lcom/facebook/rsys/call/gen/CallModel;->A00:LX/656;")),
            "another capability" to gamesGate(changed(GAMES_CAPABILITY_LOAD, "const/16 v0, 0x72")),
            "the capability loaded well before the call" to gamesGate(changed(GAMES_CAPABILITY_LOAD, "$GAMES_CAPABILITY_LOAD\n    nop\n    nop\n    nop")),
            "only one of the two flags" to gamesGate(changed(GAMES_SECOND_FLAG, "const-wide v0, 0x8101ee001114caL")),
        )
        for ((case, bad) in cases) {
            assertEquals(emptyList(), findCallGames(callGamesFixture(bad)).map { it.hookId() }, case)
            assertEquals(emptyList(), mirroredControls(callGamesFixture(bad)).getValue(HIDE_CALL_GAMES), case)
        }
    }

    @Test fun everySupportedBuildGetsTheSwitchOnItsOneGamesGate() {
        val root = System.getenv("HUSH_NATIVE_FIXTURES")
        assumeTrue(root != null, "Set HUSH_NATIVE_FIXTURES to the exact stock fixture directory")
        val apks = Files.list(Path.of(root!!)).use { it.filter { p -> p.toString().endsWith(".apk") }.sorted().toList() }
        assertEquals(controlProfiles.size, apks.size)
        for (apk in apks) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val dex = DexFileFactory.loadDexContainer(apk.toFile(), Opcodes.forApi(35))
            val classes = dex.dexEntryNames.flatMap { dex.getEntry(it)!!.dexFile.classes }
            val hooks = findCallGames(classes)
            assertEquals(1, hooks.size, code)
            assertEquals(activeProfile.hooks.getValue(HIDE_CALL_GAMES), hooks.map { it.hookId() }.toSet(), code)
            validateControls(mapOf(HIDE_CALL_GAMES to hooks), setOf(HIDE_CALL_GAMES))
            // The one gate the call menu's Games button, the shared experiences page and the call's activity list all ask.
            val id = hooks.single().hookId()
            val callers = classes.flatMap { cls -> cls.methods }.count { method ->
                method.implementation?.instructions?.any { (it as? ReferenceInstruction)?.reference?.toString() == id } == true
            }
            assertTrue(callers >= 3, "$code: $id has $callers callers")
            val gate = MutableMethod(hooks.single())
            val before = gate.gamesCode()
            val branches = before.gamesBranches()
            injectControl(HIDE_CALL_GAMES, mapOf(HIDE_CALL_GAMES to listOf(gate)))
            assertGamesSwitch(gate, before, branches, code)
        }
    }
}
