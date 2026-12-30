package app.template.patches.shared

import com.android.tools.smali.dexlib2.Opcode
import java.util.EnumSet

/*
 * Opcode families by enum value.
 *
 * dexlib2's Opcode has a public `name` field holding the smali mnemonic ("if-eqz", "goto/16",
 * "move-result-wide"), and Kotlin resolves `opcode.name` to that field, not to the enum constant
 * name. A check such as `opcode.name.startsWith("IF_")` therefore never matches and a guard built on
 * it silently passes. Compare against these sets instead.
 */

private val IF_OPCODES: Set<Opcode> = EnumSet.of(
    Opcode.IF_EQ, Opcode.IF_NE, Opcode.IF_LT, Opcode.IF_GE, Opcode.IF_GT, Opcode.IF_LE,
    Opcode.IF_EQZ, Opcode.IF_NEZ, Opcode.IF_LTZ, Opcode.IF_GEZ, Opcode.IF_GTZ, Opcode.IF_LEZ,
)
private val GOTO_OPCODES: Set<Opcode> = EnumSet.of(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)
private val SWITCH_OPCODES: Set<Opcode> = EnumSet.of(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH)
private val RETURN_OPCODES: Set<Opcode> =
    EnumSet.of(Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT)
private val MOVE_RESULT_OPCODES: Set<Opcode> =
    EnumSet.of(Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_WIDE, Opcode.MOVE_RESULT_OBJECT)
private val INVOKE_OPCODES: Set<Opcode> = EnumSet.of(
    Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_SUPER, Opcode.INVOKE_DIRECT, Opcode.INVOKE_STATIC, Opcode.INVOKE_INTERFACE,
    Opcode.INVOKE_VIRTUAL_RANGE, Opcode.INVOKE_SUPER_RANGE, Opcode.INVOKE_DIRECT_RANGE, Opcode.INVOKE_STATIC_RANGE,
    Opcode.INVOKE_INTERFACE_RANGE, Opcode.INVOKE_POLYMORPHIC, Opcode.INVOKE_POLYMORPHIC_RANGE,
    Opcode.INVOKE_CUSTOM, Opcode.INVOKE_CUSTOM_RANGE,
)

/** if-eq .. if-lez. */
val Opcode.isIf: Boolean get() = this in IF_OPCODES

/** goto, goto/16, goto/32. */
val Opcode.isGoto: Boolean get() = this in GOTO_OPCODES

/** packed-switch, sparse-switch. */
val Opcode.isSwitch: Boolean get() = this in SWITCH_OPCODES

/** return-void, return, return-wide, return-object. */
val Opcode.isReturn: Boolean get() = this in RETURN_OPCODES

/** move-result, move-result-wide, move-result-object. */
val Opcode.isMoveResult: Boolean get() = this in MOVE_RESULT_OPCODES

/** Every invoke-* form, range forms included. */
val Opcode.isInvoke: Boolean get() = this in INVOKE_OPCODES

/** The two-address arithmetic forms (`add-int/2addr`, ...), which read the register they write. */
val Opcode.isTwoAddress: Boolean get() = name.endsWith("/2addr")

/**
 * The forms with a 64-bit operand or result (`move-wide`, `add-long`, `double-to-int`, ...): a register such an
 * instruction names stands for itself and the next one. Wide invoke arguments name both registers themselves.
 */
val Opcode.isWide: Boolean get() = "wide" in name || "long" in name || "double" in name
