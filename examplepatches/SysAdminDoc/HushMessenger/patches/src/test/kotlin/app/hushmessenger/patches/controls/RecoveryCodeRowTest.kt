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
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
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
private const val RC_BUILD = "$RC_HOST->A08(LX/MbB;Ljava/lang/String;Ljava/lang/String;Lkotlin/jvm/functions/Function0;ZZ)$RC_ROW"
private const val RC_ADD = "LX/QNd;->A0D($RC_ROW)V"
private const val RC_ACTION = "LX/YwB;"
private const val RC_ACTION_INIT = "$RC_ACTION-><init>(Ljava/lang/Object;I)V"
private const val RC_RESET_PIN = 0x7f1417f1
private const val RC_CREATE_PIN = 0x7f1417ea
private const val RC_MORE_OPTIONS = 0x7f1417c7
private const val RC_GENERATE = 0x7f1417ec
private const val RC_GENERATE_CODE = 0xa

/** The same two titles in 591's armeabi-v7a string packs, two higher than everywhere else. */
private const val RC_CREATE_PIN_V7A = 0x7f1417ec
private const val RC_GENERATE_V7A = 0x7f1417ee
private const val RC_HOOK_SIZE = 17

internal const val SYNTHETIC_RECOVERY_CODE_ROW = "$RC_HOST->render(LX/27r;)LX/1F6;"

/** The code row's registers in 591's page: v13 to v18 go to the row builder. */
private class RcRegisters(
    val flag: Int = 4,
    val text: Int = 14,
    val code: Int = 6,
    val action: Int = 4,
    val second: Int = 7,
    val off: Int = 11,
    val on: Int = 12,
    val list: Int = 2,
    val self: Int = 0,
    val owner: Int = 1,
    val row: Int = 4,
) {
    val first = text - 1
}

/** The PIN row as 591 writes it: its title, action and switches already sit where the row builder takes them. */
private val RC_PIN_ROW = """
    iget-object v4, v0, $RC_HOST->A01:$RC_STATE
    iget-boolean v4, v4, $RC_STATE->A05:Z
    if-eqz v4, :else_pin
    const v4, 0x${RC_RESET_PIN.toString(16)}
    invoke-static {v1, v4}, $RC_LABEL
    move-result-object v8
    const/16 v4, 0xb
    :add_pin
    new-instance v10, $RC_ACTION
    invoke-direct {v10, v0, v4}, $RC_ACTION_INIT
    const/4 v7, 0x0
    move-object v9, v7
    invoke-static/range {v7 .. v12}, $RC_BUILD
    move-result-object v4
    invoke-virtual {v2, v4}, $RC_ADD
""".trimIndent()

/**
 * The code row as 591 writes it: the flag's side falls into the action, the moves that stage the row builder's six
 * registers, the builder and the add, and the else side sits later and jumps back to them.
 */
private fun rcCodeRow(r: RcRegisters, build: String, secondFrom: Int) = """
    iget-object v${r.flag}, v${r.self}, $RC_HOST->A01:$RC_STATE
    iget-boolean v${r.flag}, v${r.flag}, $RC_STATE->A08:Z
    if-eqz v${r.flag}, :else_code
    const v${r.flag}, 0x${RC_MORE_OPTIONS.toString(16)}
    invoke-static {v${r.owner}, v${r.flag}}, $RC_LABEL
    move-result-object v${r.text}
    const/16 v${r.code}, 0x9
    :add_code
    new-instance v${r.action}, $RC_ACTION
    invoke-direct {v${r.action}, v${r.self}, v${r.code}}, $RC_ACTION_INIT
    const/4 v${r.first}, 0x0
    move-object/from16 v${r.first + 2}, v$secondFrom
    move/from16 v${r.first + 4}, v${r.off}
    move/from16 v${r.first + 5}, v${r.on}
    move-object/from16 v${r.first + 3}, v${r.action}
    invoke-static/range {v${r.first} .. v${r.first + 5}}, $build
    move-result-object v${r.row}
    invoke-virtual {v${r.list}, v${r.row}}, $RC_ADD
""".trimIndent()

private fun rcElse(title: Int, code: Int, name: String, flag: Int, text: Int, codeRegister: Int, owner: Int, backTo: String = name) = """
    :else_$name
    const v$flag, 0x${title.toString(16)}
    invoke-static {v$owner, v$flag}, $RC_LABEL
    move-result-object v$text
    const/16 v$codeRegister, 0x${code.toString(16)}
    goto/16 :add_$backTo
""".trimIndent()

/** The page's rows, cut down to the two picked ones. */
private fun rcBody(
    createPin: Int = RC_CREATE_PIN,
    generate: Int = RC_GENERATE,
    registers: RcRegisters = RcRegisters(),
    pinRow: Boolean = true,
    generateBackTo: String = "code",
    build: String = RC_BUILD,
    secondFrom: Int = registers.second,
    elseText: Int = registers.text,
) = buildString {
    if (pinRow) appendLine(RC_PIN_ROW)
    appendLine(rcCodeRow(registers, build, secondFrom))
    appendLine("const/4 v0, 0x0")
    appendLine("return-object v0")
    appendLine(rcElse(generate, RC_GENERATE_CODE, "code", registers.flag, elseText, registers.code, registers.owner, generateBackTo))
    if (pinRow) appendLine(rcElse(createPin, 0xc, "pin", 4, 8, 4, 1))
}

private fun rcMethod(body: String = rcBody(), id: String = SYNTHETIC_RECOVERY_CODE_ROW, flags: Int = AccessFlags.PUBLIC.value) =
    fixtureMethod(id, body, registers = 22, flags = flags)

/** The hook as the stock build writes it. */
internal fun recoveryCodeRowFixture(): List<MutableClass> = listOf(fixtureClass(RC_HOST, listOf(rcMethod())))

private fun MutableMethod.rcCode() = implementation!!.instructions.toList()

private fun Instruction.rcLiteral() = (this as? NarrowLiteralInstruction)?.narrowLiteral

private fun Instruction.rcReference() = (this as? ReferenceInstruction)?.reference?.toString()

/** Every register an instruction names, in the order it names them. */
private fun Instruction.rcRegisters(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is TwoRegisterInstruction -> listOf(registerA, registerB)
    is OneRegisterInstruction -> listOf(registerA)
    else -> emptyList()
}

/** What an instruction does, with every goto counted alike because an insert can widen one. */
private fun Instruction.rcKind(): List<Any?> = listOf(
    if (opcode == Opcode.GOTO_16 || opcode == Opcode.GOTO_32) Opcode.GOTO else opcode, rcLiteral(), rcReference(), rcRegisters(),
)

private fun List<Instruction>.rcAddress(index: Int) = take(index).sumOf { it.codeUnits }

class RecoveryCodeRowTest {
    private fun hook(method: MutableMethod) = injectControl(RECOVERY_CODE_ROW, mapOf(RECOVERY_CODE_ROW to listOf(method)))

    private fun firstAt(code: List<Instruction>, literal: Int) = code.indexOfFirst { it.rcLiteral() == literal }

    @Test fun theFinderAndItsMirrorTakeTheStockHook() {
        assertEquals(setOf(SYNTHETIC_RECOVERY_CODE_ROW), mirroredControls(recoveryCodeRowFixture()).getValue(RECOVERY_CODE_ROW).map { it.hookId() }.toSet())
    }

    @Test fun theArmeabiV7aStringPacksNumberTheTwoTitlesTwoHigher() {
        val method = rcMethod(rcBody(createPin = RC_CREATE_PIN_V7A, generate = RC_GENERATE_V7A))
        val classes = listOf(fixtureClass(RC_HOST, listOf(method)))
        assertEquals(listOf(SYNTHETIC_RECOVERY_CODE_ROW), mirroredControls(classes).getValue(RECOVERY_CODE_ROW).map { it.hookId() })
        val at = firstAt(method.rcCode(), RC_MORE_OPTIONS)
        hook(method)
        assertEquals(RC_GENERATE_V7A, method.rcCode()[at + 3].rcLiteral())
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
        // The else side's title and code, then the stock row's own code: what the page runs when the flag is off.
        val otherwise = firstAt(before, RC_GENERATE)
        val shared = before.subList(at + 4, at + 14)
        assertEquals(before.subList(otherwise, otherwise + 4).map { it.rcKind() } + shared.map { it.rcKind() },
            code.subList(at + 3, at + RC_HOOK_SIZE).map { it.rcKind() })
        assertEquals(RC_GENERATE, code[at + 3].rcLiteral())
        assertEquals(RC_GENERATE_CODE, code[at + 6].rcLiteral())
        assertEquals(RC_ADD, code[at + RC_HOOK_SIZE - 1].rcReference())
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

    @Test fun theHookUsesTheRegistersTheStockRowUses() {
        val registers = RcRegisters(flag = 5, text = 9, code = 7, action = 3, second = 15, off = 14, on = 16, list = 1, self = 6, owner = 2, row = 5)
        val method = rcMethod(rcBody(registers = registers))
        val at = firstAt(method.rcCode(), RC_MORE_OPTIONS)
        hook(method)
        val code = method.rcCode()
        assertEquals(listOf(listOf(5), listOf(5), listOf(5), listOf(2, 5), listOf(9), listOf(7), listOf(3), listOf(3, 6, 7), listOf(8), listOf(10, 15),
            listOf(12, 14), listOf(13, 16), listOf(11, 3), (8..13).toList(), listOf(5), listOf(1, 5)),
            code.subList(at + 1, at + RC_HOOK_SIZE).map { it.rcRegisters() })
    }

    @Test fun onlyTheShapeOfThisPageIsTaken() {
        val refused = mapOf(
            "no Create PIN row" to rcMethod(rcBody(pinRow = false)),
            "another title" to rcMethod(rcBody(generate = 0x7f141234)),
            "590's titles" to rcMethod(rcBody(createPin = 0x7f1417c5, generate = 0x7f1417c7)),
            "the arm64 PIN title with the armeabi-v7a code title" to rcMethod(rcBody(createPin = RC_CREATE_PIN, generate = RC_GENERATE_V7A)),
            "the armeabi-v7a PIN title with the arm64 code title" to rcMethod(rcBody(createPin = RC_CREATE_PIN_V7A, generate = RC_GENERATE)),
            "the two titles swapped" to rcMethod(rcBody(createPin = RC_GENERATE, generate = RC_CREATE_PIN)),
            "the else side adds another row" to rcMethod(rcBody(generateBackTo = "pin")),
            "the else side's title in another register" to rcMethod(rcBody(elseText = 15)),
            "another class's row builder" to rcMethod(rcBody(build = RC_BUILD.replace(RC_HOST, "LX/Tus;"))),
            "the title as the second line too" to rcMethod(rcBody(secondFrom = 14)),
            // Running the row twice would hand the second one the first one's action.
            "a second line from a register the row goes on to write" to rcMethod(rcBody(secondFrom = 16)),
            "a list in a register the row writes" to rcMethod(rcBody(registers = RcRegisters(list = 6))),
            "another method name" to rcMethod(id = SYNTHETIC_RECOVERY_CODE_ROW.replace("->render(", "->build(")),
            "a static method" to rcMethod(flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value),
            "no return value" to rcMethod(id = SYNTHETIC_RECOVERY_CODE_ROW.replace(")LX/1F6;", ")V")),
        )
        for ((why, method) in refused) {
            assertNull(method.recoveryCodeSite(), why)
            assertEquals(emptyList(), mirroredControls(listOf(fixtureClass(RC_HOST, listOf(method)))).getValue(RECOVERY_CODE_ROW), why)
        }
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
