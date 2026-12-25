package app.hushmessenger.patches.controls

import app.hushmessenger.patches.StockFixtureCache
import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import org.junit.jupiter.api.Tag

private const val LS_STATE = "LX/StatusState;"
private const val LS_STATE_INIT = "$LS_STATE-><init>(Ljava/lang/String;IIZ)V"
private const val LS_BOX = "LX/StatusBox;"
private const val LS_INPUT = "LX/StatusInput;"
private const val LS_FILTER = "LX/StatusFilter;"
private const val LS_HOOK_SIZE = 2

internal const val SYNTHETIC_STATUS_STATE = "$STATUS_VIEW_MODEL->A0D(LX/StatusSeed;)V"
internal const val SYNTHETIC_STATUS_STATE_COPY = "$STATUS_VIEW_MODEL->A0E($STATUS_VIEW_MODEL)V"
internal const val SYNTHETIC_STATUS_BOX = "$LS_BOX->invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"

/** The view model building its screen state with 60 and 40, the way 591's constructor does. */
private fun stateBody(number: Int = 0x3c, between: String = "") = """
    const-string v1, ""
    const/16 v2, 0x${number.toString(16)}
    const/16 v3, 0x28
    $between
    new-instance v0, $LS_STATE
    const/4 v4, 0x0
    invoke-direct {v0, v1, v2, v3, v4}, $LS_STATE_INIT
    return-void
""".trimIndent()

/** The second builder: the limit sits past v15 and the new object is copied to start the constructor's range. */
private fun stateCopyBody(copy: String = "move-object/from16 v26, v0") = """
    if-eqz v3, :limit
    const/4 v3, 0x0
    :limit
    const/16 v28, 0x3c
    const/16 v29, 0x28
    new-instance v0, $LS_STATE
    $copy
    const-string v27, ""
    const/16 v30, 0x0
    invoke-direct/range {v26 .. v30}, $LS_STATE_INIT
    return-void
""".trimIndent()

/** The text box building its filter from the limit it was given, with a branch landing on the read as 591 has. */
private fun boxBody(textBox: String = STATUS_TEXT_BOX, between: String = "", landing: String = ":read") = """
    const-string v5, "$textBox"
    if-eqz v6, :read
    const/4 v6, 0x0
    $landing
    iget v0, v4, $LS_INPUT->A00:I
    $between
    new-instance v10, $LS_FILTER
    invoke-direct {v10, v7, v1, v0}, $LS_FILTER-><init>(LX/1Wa;LX/1X4;I)V
    return-object v10
""".trimIndent()

/** The 478-mapped builds' text box (NDh.A08): an object argument is copied between the new-instance and its constructor. */
private fun boxCopyBody(copy: String = "move-object/from16 v1, v26") = """
    const-string v5, "$STATUS_TEXT_BOX"
    iget v0, v4, $LS_INPUT->A00:I
    new-instance v10, $LS_FILTER
    $copy
    invoke-direct {v10, v7, v1, v0}, $LS_FILTER-><init>(LX/1Wa;LX/1X4;I)V
    return-object v10
""".trimIndent()

private fun lsMethod(id: String, body: String, registers: Int = 32) =
    fixtureMethod(id, body, registers = registers, flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)

internal fun longerStatusFixture(
    state: String = stateBody(),
    stateCopy: String = stateCopyBody(),
    box: String = boxBody(),
): List<MutableClass> = listOf(
    fixtureClass(STATUS_VIEW_MODEL, listOf(lsMethod(SYNTHETIC_STATUS_STATE, state), lsMethod(SYNTHETIC_STATUS_STATE_COPY, stateCopy))),
    fixtureClass(LS_BOX, listOf(lsMethod(SYNTHETIC_STATUS_BOX, box))),
)

private fun MutableMethod.lsCode() = implementation!!.instructions.toList()

private fun Instruction.lsReference() = (this as? ReferenceInstruction)?.reference?.toString()

private fun List<MutableClass>.statusMethod(id: String) = flatMap { it.methods }.single { it.hookId() == id }

class LongerStatusTest {
    @AfterTest fun resetProfile() {
        activeProfile = SYNTHETIC_PROFILE
    }

    private fun hook(vararg methods: MutableMethod) = injectControl(LONGER_STATUS, mapOf(LONGER_STATUS to methods.toList()))

    @Test fun theFinderAndItsMirrorTakeBothHalvesOfTheStatusScreen() {
        val expected = setOf(SYNTHETIC_STATUS_STATE, SYNTHETIC_STATUS_STATE_COPY, SYNTHETIC_STATUS_BOX)
        assertEquals(expected, findLongerStatus(longerStatusFixture()).map { it.hookId() }.toSet())
        assertEquals(expected, findControls(longerStatusFixture()).getValue(LONGER_STATUS).map { it.hookId() }.toSet())
    }

    @Test fun theScreenStatesSixtyGoesThroughTheExtensionRightAfterItLoads() {
        val fixture = longerStatusFixture()
        val state = fixture.statusMethod(SYNTHETIC_STATUS_STATE)
        val copy = fixture.statusMethod(SYNTHETIC_STATUS_STATE_COPY)
        val stateLoad = state.lsCode().indexOfFirst { it.opcode == Opcode.CONST_16 }
        val copyLoad = copy.lsCode().indexOfFirst { it.opcode == Opcode.CONST_16 }
        hook(state, copy)
        for ((method, load, register) in listOf(Triple(state, stateLoad, 2), Triple(copy, copyLoad, 28))) {
            val code = method.lsCode()
            val call = code[load + 1] as RegisterRangeInstruction
            assertEquals(LONGER_STATUS_CALL, code[load + 1].lsReference())
            assertEquals(register to 1, call.startRegister to call.registerCount)
            assertEquals(Opcode.MOVE_RESULT, code[load + 2].opcode)
            assertEquals(register, (code[load + 2] as OneRegisterInstruction).registerA)
            assertEquals(Opcode.CONST_16, code[load + LS_HOOK_SIZE + 1].opcode)
        }
    }

    @Test fun theTextBoxLimitGoesThroughTheExtensionBeforeTheFilterIsBuilt() {
        val box = longerStatusFixture().statusMethod(SYNTHETIC_STATUS_BOX)
        val before = box.lsCode()
        val read = before.indexOfFirst { it.opcode == Opcode.IGET }
        hook(box)
        val code = box.lsCode()
        assertEquals(Opcode.IGET, code[read].opcode)
        assertEquals(LONGER_STATUS_CALL, code[read + 1].lsReference())
        assertEquals(0, (code[read + 1] as RegisterRangeInstruction).startRegister)
        assertEquals(0, (code[read + 2] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.NEW_INSTANCE, code[read + 3].opcode)
        assertEquals(before.size + LS_HOOK_SIZE, code.size)
        assertEquals(before.map { it.opcode }, (code.take(read + 1) + code.drop(read + 1 + LS_HOOK_SIZE)).map { it.opcode })
    }

    @Test fun onlyTheShapeOfTheStatusScreenIsTaken() {
        val refused = mapOf(
            "another number" to longerStatusFixture(state = stateBody(number = 0x50)).statusMethod(SYNTHETIC_STATUS_STATE),
            "the number rewritten before the state is built" to
                longerStatusFixture(state = stateBody(between = "const/4 v2, 0x0")).statusMethod(SYNTHETIC_STATUS_STATE),
            "a branch between the number and the state" to
                longerStatusFixture(state = stateBody(between = "if-eqz v3, :next\n:next")).statusMethod(SYNTHETIC_STATUS_STATE),
            "the new object overwritten before its constructor" to
                longerStatusFixture(stateCopy = stateCopyBody(copy = "move-object/from16 v26, v1")).statusMethod(SYNTHETIC_STATUS_STATE_COPY),
            "a jump landing between the limit and the filter" to
                longerStatusFixture(box = boxBody(between = ":late", landing = ":read\nif-eqz v6, :late")).statusMethod(SYNTHETIC_STATUS_BOX),
            "the limit rewritten before the filter" to
                longerStatusFixture(box = boxBody(between = "const/4 v0, 0x1")).statusMethod(SYNTHETIC_STATUS_BOX),
        )
        for ((why, method) in refused) assertNull(method.statusLimitSite(), why)
        for (method in longerStatusFixture().flatMap { it.methods }) assertNotNull(method.statusLimitSite(), method.hookId())
    }

    @Test fun aCopyBetweenTheFilterAndItsConstructorKeepsTheTextBox() {
        val box = longerStatusFixture(box = boxCopyBody()).statusMethod(SYNTHETIC_STATUS_BOX)
        val site = assertNotNull(box.statusLimitSite())
        assertEquals(1 to 0, site.at to site.register)
        assertEquals(3, findLongerStatus(longerStatusFixture(box = boxCopyBody())).size)
        assertEquals(3, findControls(longerStatusFixture(box = boxCopyBody())).getValue(LONGER_STATUS).size)
        for (copy in listOf("move-object/from16 v0, v26", "move-object/from16 v10, v26")) {
            assertNull(longerStatusFixture(box = boxCopyBody(copy)).statusMethod(SYNTHETIC_STATUS_BOX).statusLimitSite(), copy)
        }
    }

    @Test fun oneHalfMissingLeavesTheSwitchWithoutStatusHooks() {
        assertEquals(emptyList(), findLongerStatus(longerStatusFixture(box = boxBody(textBox = "SomeOtherTextInput"))))
        val noStates = longerStatusFixture(state = stateBody(number = 0x50), stateCopy = stateCopyBody().replace("0x3c", "0x50"))
        assertEquals(emptyList(), findLongerStatus(noStates))
        assertEquals(emptyList(), findControls(noStates).getValue(LONGER_STATUS))
    }

    @Test fun aChangedScreenRefusesTheSwitchBeforeAnyEdit() {
        val bad = longerStatusFixture(state = stateBody(number = 0x50)).statusMethod(SYNTHETIC_STATUS_STATE)
        val before = bad.lsCode()
        assertFailsWith<PatchException> { hook(bad) }
        assertEquals(before, bad.lsCode())
    }

    @Tag("native") @Test fun everyStockProfileHooksBothHalvesOfTheStatusScreen() {
        for (apk in stockApksByProfile()) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val found = findLongerStatus(StockFixtureCache.classes(apk))
            assertEquals(activeProfile.hooks.getValue(LONGER_STATUS), found.map { it.hookId() }.toSet(), code)
            for (method in found.map { MutableMethod(it) }) {
                val site = assertNotNull(method.statusLimitSite(), method.hookId())
                method.injectLongerStatus()
                assertEquals(LONGER_STATUS_CALL, method.lsCode()[site.at + 1].lsReference(), "$code ${method.hookId()}")
            }
        }
    }
}
