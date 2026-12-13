package app.hushmessenger.patches.controls

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull

private const val SS_HOST = "LX/Wkj;"
private const val SS_STATE = "LX/XQp;"
private const val SS_LABEL = "LX/2n8;->A0H(LX/DxG;I)Ljava/lang/String;"
private const val SS_SECTION = "LX/QNd;->A08(I)V"
private const val SS_MANAGE = 0x7f1417b2
private const val SS_TURN_OFF = 0x7f1417cf
private const val SS_DELETE = 0x7f1417a3
private const val SS_MANAGE_504 = 0x7f1417b5
private const val SS_TURN_OFF_504 = 0x7f1417d2
private const val SS_DELETE_504 = 0x7f1417a6

internal const val SYNTHETIC_SECURE_STORAGE_ROWS = "$SS_HOST->render(LX/2SX;)LX/1HR;"

/**
 * The page's Manage secure storage section as 590 writes it: the shown check, the flag read into v3 with a second flag
 * that also lets the section through, then Turn off (skipped again while v3 holds the flag) or Delete.
 */
private fun ssBody(
    manage: Int = SS_MANAGE,
    turnOff: Int = SS_TURN_OFF,
    delete: Int = SS_DELETE,
    flag: Int = 3,
    secondTarget: String = "section",
    againOn: Int = flag,
) = """
    iget-object v6, v11, $SS_HOST->A01:$SS_STATE
    iget-boolean v2, v6, $SS_STATE->A0C:Z
    if-eqz v2, :past
    iget-boolean v$flag, v6, $SS_STATE->A09:Z
    if-eqz v$flag, :section
    iget-boolean v2, v6, $SS_STATE->A0F:Z
    if-nez v2, :$secondTarget
    goto/16 :past
    :other
    const/4 v5, 0x1
    goto :past
    :section
    iget-boolean v2, v6, $SS_STATE->A0B:Z
    if-eqz v2, :delete
    if-nez v$againOn, :past
    const v2, 0x${manage.toString(16)}
    invoke-virtual {v0, v2}, $SS_SECTION
    const v2, 0x${turnOff.toString(16)}
    invoke-static {v13, v2}, $SS_LABEL
    move-result-object v7
    goto :past
    :delete
    iget-object v12, v4, LX/1Os;->A0B:Landroid/content/Context;
    const v15, 0x7f1417a1
    const v2, 0x${manage.toString(16)}
    invoke-virtual {v0, v2}, $SS_SECTION
    const v2, 0x${delete.toString(16)}
    invoke-static {v13, v2}, $SS_LABEL
    move-result-object v7
    :past
    const/4 v0, 0x0
    return-object v0
""".trimIndent()

private fun ssMethod(body: String = ssBody(), id: String = SYNTHETIC_SECURE_STORAGE_ROWS, flags: Int = AccessFlags.PUBLIC.value) =
    fixtureMethod(id, body, registers = 16, flags = flags)

/** The hook as the stock build writes it. */
internal fun secureStorageRowsFixture(): List<MutableClass> = listOf(fixtureClass(SS_HOST, listOf(ssMethod())))

private fun MutableMethod.ssCode() = implementation!!.instructions.toList()

private fun Instruction.ssReference() = (this as? ReferenceInstruction)?.reference?.toString()

private fun Instruction.ssKind(): List<Any?> = listOf(
    if (opcode == Opcode.GOTO_16 || opcode == Opcode.GOTO_32) Opcode.GOTO else opcode,
    (this as? NarrowLiteralInstruction)?.narrowLiteral, ssReference(),
)

/** Index of the flag read: the second boolean read of the page state. */
private fun List<Instruction>.ssRead() = withIndex().filter { it.value.opcode == Opcode.IGET_BOOLEAN }[1].index

class SecureStorageRowsTest {
    private fun hook(method: MutableMethod) = injectControl(SECURE_STORAGE_ROWS, mapOf(SECURE_STORAGE_ROWS to listOf(method)))

    @Test fun theFinderAndItsMirrorTakeTheStockHook() {
        assertEquals(setOf(SYNTHETIC_SECURE_STORAGE_ROWS),
            mirroredControls(secureStorageRowsFixture()).getValue(SECURE_STORAGE_ROWS).map { it.hookId() }.toSet())
    }

    @Test fun theFlagGoesThroughTheSwitchRightAfterItIsRead() {
        val method = ssMethod()
        val before = method.ssCode()
        val read = before.ssRead()
        hook(method)
        val code = method.ssCode()
        assertEquals(before.size + 2, code.size)
        assertEquals(SECURE_STORAGE_ROWS_CALL, code[read + 1].ssReference())
        assertEquals(Opcode.INVOKE_STATIC, code[read + 1].opcode)
        assertEquals(1, (code[read + 1] as FiveRegisterInstruction).registerCount)
        assertEquals(3, (code[read + 1] as FiveRegisterInstruction).registerC)
        assertEquals(Opcode.MOVE_RESULT, code[read + 2].opcode)
        assertEquals(3, (code[read + 2] as OneRegisterInstruction).registerA)
        // Both of the page's checks on the flag read the answer.
        assertEquals(Opcode.IF_EQZ, code[read + 3].opcode)
        assertEquals(3, (code[read + 3] as OneRegisterInstruction).registerA)
        assertEquals(1, code.count { it.opcode == Opcode.IF_NEZ && (it as OneRegisterInstruction).registerA == 3 })
    }

    @Test fun everyStockInstructionStaysInOrder() {
        val method = ssMethod()
        val before = method.ssCode()
        val read = before.ssRead()
        hook(method)
        val code = method.ssCode()
        assertEquals(before.map { it.ssKind() }, (code.take(read + 1) + code.drop(read + 3)).map { it.ssKind() })
    }

    @Test fun theHookUsesTheRegisterThePageReadTheFlagInto() {
        val method = ssMethod(ssBody(flag = 9))
        val read = method.ssCode().ssRead()
        hook(method)
        val code = method.ssCode()
        assertEquals(9, (code[read + 1] as FiveRegisterInstruction).registerC)
        assertEquals(9, (code[read + 2] as OneRegisterInstruction).registerA)
    }

    @Test fun the504BuildsNumbersAreTaken() {
        // 348023504's string pack numbers all three titles three higher than the other 590 builds'.
        assertNotNull(ssMethod(ssBody(SS_MANAGE_504, SS_TURN_OFF_504, SS_DELETE_504)).secureStorageSite())
    }

    @Test fun onlyTheShapeOfThisPageIsTaken() {
        val refused = mapOf(
            "another Delete title" to ssMethod(ssBody(delete = 0x7f141234)),
            "titles from two builds" to ssMethod(ssBody(turnOff = SS_TURN_OFF_504)),
            "Turn off not checked against the flag again" to ssMethod(ssBody(againOn = 2)),
            "the second flag lands somewhere else" to ssMethod(ssBody(secondTarget = "other")),
            "another method name" to ssMethod(id = SYNTHETIC_SECURE_STORAGE_ROWS.replace("->render(", "->build(")),
            "a static method" to ssMethod(flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value),
            "no return value" to ssMethod(id = SYNTHETIC_SECURE_STORAGE_ROWS.replace(")LX/1HR;", ")V")),
        )
        for ((why, method) in refused) assertNull(method.secureStorageSite(), why)
        assertNotNull(ssMethod().secureStorageSite())
    }

    @Test fun aChangedPageRefusesTheSwitchBeforeAnyEdit() {
        val bad = ssMethod(ssBody(delete = 0x7f141234))
        val before = bad.ssCode()
        assertFailsWith<PatchException> { hook(bad) }
        assertEquals(before, bad.ssCode())
    }

    @Test fun twoMethodsWithTheShapeLeaveTheSwitchWithoutAHook() {
        val other = fixtureClass("LX/Wkk;", listOf(ssMethod(body = ssBody().replace(SS_HOST, "LX/Wkk;"),
            id = SYNTHETIC_SECURE_STORAGE_ROWS.replace(SS_HOST, "LX/Wkk;"))))
        assertEquals(emptyList(), findSecureStorageRows(secureStorageRowsFixture() + other))
    }
}
