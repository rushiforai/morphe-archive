package app.hushmessenger.patches.controls

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val RC_HOST = "LX/Tur;"
private const val RC_STATE = "LX/TiW;"
private const val RC_ROW = "LX/QNe;"
private const val RC_LABEL = "LX/2n8;->A0H(LX/DxG;I)Ljava/lang/String;"
private const val RC_BUILD = "$RC_HOST->A07(Ljava/lang/String;Ljava/lang/String;Lkotlin/jvm/functions/Function0;Z)$RC_ROW"
private const val RC_ADD = "LX/QNd;->A0B($RC_ROW)V"
private const val RC_CHOSEN_ACTION = "LX/YwB;"
private const val RC_ELSE_ACTION = "LX/YwC;"
private const val RC_RESET_PIN = 0x7f1417cc
private const val RC_CREATE_PIN = 0x7f1417c5
private const val RC_MORE_OPTIONS = 0x7f141796
private const val RC_GENERATE = 0x7f1417c7
private const val RC_CREATE_PIN_504 = 0x7f1417c8
private const val RC_GENERATE_504 = 0x7f1417ca
private const val RC_GENERATE_CODE = 0x9
private const val RC_HOOK_SIZE = 13

internal const val SYNTHETIC_RECOVERY_CODE_ROW = "$RC_HOST->render(LX/27r;)LX/1F6;"

private class RcRegisters(
    val flag: Int = 2,
    val text: Int = 6,
    val action: Int = 3,
    val enabled: Int = 1,
    val none: Int = 8,
    val list: Int = 0,
    val self: Int = 11,
    val owner: Int = 13,
)

/**
 * One picked row as 590 writes it: the flag's side falls into the row builder and the add, the else side sits later and
 * jumps back to them. Each side makes its own tap action from the page and the row code.
 */
private fun rcPick(field: String, title: Int, code: Int, name: String, r: RcRegisters, none: Int = r.none) = """
    iget-object v${r.flag}, v${r.self}, $RC_HOST->A01:$RC_STATE
    iget-boolean v${r.flag}, v${r.flag}, $RC_STATE->$field:Z
    if-eqz v${r.flag}, :else_$name
    const v${r.flag}, 0x${title.toString(16)}
    invoke-static {v${r.owner}, v${r.flag}}, $RC_LABEL
    move-result-object v${r.text}
    const/16 v${r.flag}, 0x${code.toString(16)}
    new-instance v${r.action}, $RC_CHOSEN_ACTION
    invoke-direct {v${r.action}, v${r.self}, v${r.flag}}, $RC_CHOSEN_ACTION-><init>(Ljava/lang/Object;I)V
    :add_$name
    const/4 v$none, 0x0
    invoke-static {v${r.text}, v$none, v${r.action}, v${r.enabled}}, $RC_BUILD
    move-result-object v${r.flag}
    invoke-virtual {v${r.list}, v${r.flag}}, $RC_ADD
""".trimIndent()

private fun rcElse(title: Int, code: Int, name: String, r: RcRegisters, backTo: String = name) = """
    :else_$name
    const v${r.flag}, 0x${title.toString(16)}
    invoke-static {v${r.owner}, v${r.flag}}, $RC_LABEL
    move-result-object v${r.text}
    const/16 v${r.flag}, 0x${code.toString(16)}
    new-instance v${r.action}, $RC_ELSE_ACTION
    invoke-direct {v${r.action}, v${r.self}, v${r.flag}}, $RC_ELSE_ACTION-><init>(Ljava/lang/Object;I)V
    goto/16 :add_$backTo
""".trimIndent()

/** The page's rows, cut down to the two picked ones, with the numbers of the arm64 builds unless a test says otherwise. */
private fun rcBody(
    createPin: Int = RC_CREATE_PIN,
    generate: Int = RC_GENERATE,
    generateCode: Int = RC_GENERATE_CODE,
    registers: RcRegisters = RcRegisters(),
    pinRow: Boolean = true,
    generateBackTo: String = "code",
) = buildString {
    // As in 590, the PIN row loads its null into the flag and the code row into a register of its own.
    if (pinRow) appendLine(rcPick("A07", RC_RESET_PIN, 0xf, "pin", registers, none = registers.flag))
    appendLine(rcPick("A0A", RC_MORE_OPTIONS, 0xe, "code", registers))
    appendLine("const/4 v${registers.flag}, 0x0")
    appendLine("return-object v${registers.flag}")
    appendLine(rcElse(generate, generateCode, "code", registers, generateBackTo))
    if (pinRow) appendLine(rcElse(createPin, 0xa, "pin", registers))
}

private fun rcMethod(body: String = rcBody(), id: String = SYNTHETIC_RECOVERY_CODE_ROW, flags: Int = AccessFlags.PUBLIC.value) =
    fixtureMethod(id, body, registers = 16, flags = flags)

/** The hook as the stock build writes it. */
internal fun recoveryCodeRowFixture(): List<MutableClass> = listOf(fixtureClass(RC_HOST, listOf(rcMethod())))

private fun MutableMethod.rcCode() = implementation!!.instructions.toList()

private fun Instruction.rcLiteral() = (this as? NarrowLiteralInstruction)?.narrowLiteral

private fun Instruction.rcReference() = (this as? ReferenceInstruction)?.reference?.toString()

private fun Instruction.rcArguments() = (this as FiveRegisterInstruction).let {
    listOf(it.registerC, it.registerD, it.registerE, it.registerF, it.registerG).take(it.registerCount)
}

/** What an instruction does, with every goto counted alike because an insert can widen one. */
private fun Instruction.rcKind(): List<Any?> = listOf(
    if (opcode == Opcode.GOTO_16 || opcode == Opcode.GOTO_32) Opcode.GOTO else opcode, rcLiteral(), rcReference(),
)

private fun List<Instruction>.rcAddress(index: Int) = take(index).sumOf { it.codeUnits }

class RecoveryCodeRowTest {
    private fun hook(method: MutableMethod) = injectControl(RECOVERY_CODE_ROW, mapOf(RECOVERY_CODE_ROW to listOf(method)))

    private fun firstAt(code: List<Instruction>, literal: Int) = code.indexOfFirst { it.rcLiteral() == literal }

    @Test fun theFinderAndItsMirrorTakeTheStockHook() {
        assertEquals(setOf(SYNTHETIC_RECOVERY_CODE_ROW), mirroredControls(recoveryCodeRowFixture()).getValue(RECOVERY_CODE_ROW).map { it.hookId() }.toSet())
    }

    @Test fun withTheSwitchOnTheCodeRowIsAddedRightBeforeMoreOptions() {
        val method = rcMethod()
        val before = method.rcCode()
        val at = firstAt(before, RC_MORE_OPTIONS)
        hook(method)
        val code = method.rcCode()
        assertEquals(before.size + RC_HOOK_SIZE, code.size)
        assertEquals(RECOVERY_CODE_ROW_CALL, code[at].rcReference())
        assertEquals(Opcode.MOVE_RESULT, code[at + 1].opcode)
        assertEquals(Opcode.IF_EQZ, code[at + 2].opcode)
        assertEquals(RC_GENERATE, code[at + 3].rcLiteral())
        assertEquals(RC_LABEL, code[at + 4].rcReference())
        assertEquals(Opcode.MOVE_RESULT_OBJECT, code[at + 5].opcode)
        assertEquals(RC_GENERATE_CODE, code[at + 6].rcLiteral())
        assertEquals(RC_ELSE_ACTION, code[at + 7].rcReference())
        assertEquals("$RC_ELSE_ACTION-><init>(Ljava/lang/Object;I)V", code[at + 8].rcReference())
        assertEquals(Opcode.CONST_4, code[at + 9].opcode)
        assertEquals(0, code[at + 9].rcLiteral())
        assertEquals(RC_BUILD, code[at + 10].rcReference())
        assertEquals(Opcode.MOVE_RESULT_OBJECT, code[at + 11].opcode)
        assertEquals(RC_ADD, code[at + 12].rcReference())
        assertEquals(RC_MORE_OPTIONS, code[at + RC_HOOK_SIZE].rcLiteral())
    }

    @Test fun withTheSwitchOffTheHookJumpsStraightToMoreOptions() {
        val method = rcMethod()
        val at = firstAt(method.rcCode(), RC_MORE_OPTIONS)
        hook(method)
        val code = method.rcCode()
        val skip = code[at + 2] as OffsetInstruction
        assertEquals(code.rcAddress(at + RC_HOOK_SIZE), code.rcAddress(at + 2) + skip.codeOffset)
    }

    @Test fun everyStockInstructionStaysInOrder() {
        val method = rcMethod()
        val before = method.rcCode()
        val at = firstAt(before, RC_MORE_OPTIONS)
        hook(method)
        val code = method.rcCode()
        assertEquals(before.map { it.rcKind() }, (code.take(at) + code.drop(at + RC_HOOK_SIZE)).map { it.rcKind() })
    }

    @Test fun theCreatePinRowIsLeftAlone() {
        val method = rcMethod()
        hook(method)
        val code = method.rcCode()
        assertEquals(1, code.count { it.rcLiteral() == RC_CREATE_PIN })
        assertEquals(2, code.count { it.rcLiteral() == RC_GENERATE })
        assertTrue(firstAt(code, RC_RESET_PIN) < code.indexOfFirst { it.rcReference() == RECOVERY_CODE_ROW_CALL })
    }

    @Test fun the504BuildsNumbersPickTheCodeRow() {
        // 348023504's string pack numbers both titles three higher than the other 590 builds'.
        val method = rcMethod(rcBody(createPin = RC_CREATE_PIN_504, generate = RC_GENERATE_504, generateCode = 0x95))
        val at = firstAt(method.rcCode(), RC_MORE_OPTIONS)
        hook(method)
        val code = method.rcCode()
        assertEquals(RC_GENERATE_504, code[at + 3].rcLiteral())
        assertEquals(0x95, code[at + 6].rcLiteral())
    }

    @Test fun theHookUsesTheRegistersTheStockRowUses() {
        val registers = RcRegisters(flag = 5, text = 7, action = 4, enabled = 8, none = 10, list = 1, self = 9, owner = 11)
        val method = rcMethod(rcBody(registers = registers))
        val at = firstAt(method.rcCode(), RC_MORE_OPTIONS)
        hook(method)
        val code = method.rcCode()
        assertEquals(5, (code[at + 1] as OneRegisterInstruction).registerA)
        assertEquals(5, (code[at + 2] as OneRegisterInstruction).registerA)
        assertEquals(5, (code[at + 3] as OneRegisterInstruction).registerA)
        assertEquals(listOf(11, 5), code[at + 4].rcArguments())
        assertEquals(7, (code[at + 5] as OneRegisterInstruction).registerA)
        assertEquals(5, (code[at + 6] as OneRegisterInstruction).registerA)
        assertEquals(4, (code[at + 7] as OneRegisterInstruction).registerA)
        assertEquals(listOf(4, 9, 5), code[at + 8].rcArguments())
        assertEquals(10, (code[at + 9] as OneRegisterInstruction).registerA)
        assertEquals(listOf(7, 10, 4, 8), code[at + 10].rcArguments())
        assertEquals(5, (code[at + 11] as OneRegisterInstruction).registerA)
        assertEquals(listOf(1, 5), code[at + 12].rcArguments())
    }

    @Test fun onlyTheShapeOfThisPageIsTaken() {
        val refused = mapOf(
            "no Create PIN row" to rcMethod(rcBody(pinRow = false)),
            "another title" to rcMethod(rcBody(generate = 0x7f141234)),
            "the two titles swapped" to rcMethod(rcBody(createPin = RC_GENERATE, generate = RC_CREATE_PIN)),
            "the else side adds another row" to rcMethod(rcBody(generateBackTo = "pin")),
            "another method name" to rcMethod(id = SYNTHETIC_RECOVERY_CODE_ROW.replace("->render(", "->build(")),
            "a static method" to rcMethod(flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value),
            "no return value" to rcMethod(id = SYNTHETIC_RECOVERY_CODE_ROW.replace(")LX/1F6;", ")V")),
        )
        for ((why, method) in refused) assertNull(method.recoveryCodeSite(), why)
        assertNotNull(rcMethod().recoveryCodeSite())
    }

    @Test fun aChangedPageRefusesTheSwitchBeforeAnyEdit() {
        val bad = rcMethod(rcBody(generate = 0x7f141234))
        val before = bad.rcCode()
        assertFailsWith<PatchException> { hook(bad) }
        assertEquals(before, bad.rcCode())
    }

    @Test fun twoMethodsWithTheShapeLeaveTheSwitchWithoutAHook() {
        // A whole copy in a class of its own: the page reads its own fields, so the copy reads the copy's.
        val other = fixtureClass("LX/Tus;", listOf(rcMethod(body = rcBody().replace(RC_HOST, "LX/Tus;"),
            id = SYNTHETIC_RECOVERY_CODE_ROW.replace(RC_HOST, "LX/Tus;"))))
        assertEquals(emptyList(), findRecoveryCodeRow(recoveryCodeRowFixture() + other))
    }
}
