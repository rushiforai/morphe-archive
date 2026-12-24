package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val LOGOUT_ROUTE = "$HOST_SCREENS->logoutRoute()Ljava/lang/String;"
internal const val ACCOUNT_LOGIN_ACTIVITY = "Lcom/facebook/messaging/accountlogin/AccountLoginActivity;"
private const val CONTEXT = "Landroid/content/Context;"
private const val LOGOUT_INTENT = "(${CONTEXT}Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;"
/** 590's builder also takes a third String and a flag, which the launcher passes as null and false. */
private const val LOGOUT_INTENT_590 = "(${CONTEXT}Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Z)Landroid/content/Intent;"
/** 591's builder takes an enum second and no source, which the launcher puts on the intent itself. */
private val LOGOUT_INTENT_591 = Regex("\\(${CONTEXT}L[^;]+;(Ljava/lang/String;){3}Z\\)Landroid/content/Intent;")
private const val PUT_EXTRA = "Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;"
private const val START_INTENT = "(${CONTEXT}Landroid/content/Intent;)Z"

private fun Method.code() = implementation?.instructions?.toList().orEmpty()
private fun Method.strings() = code().mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }

/**
 * #88: Messenger's own Log out, the static (Context)V its account switcher calls. It starts AccountLoginActivity's
 * logout flow from the entry point "entry_point_logout" with "ACCOUNT_SWITCHER" as the source, and that screen runs
 * Messenger's real auth_logout. Exact shape only: straight line, those two strings in that order, the logout intent
 * built from the method's own Context and started from it. 590's builder takes two more arguments, a String and a
 * flag, and the launcher gives them null and false. 591's launcher puts the source on the built intent as
 * "logout_source" instead. Anything else is no route, so settings show the row as
 * unavailable instead of starting something else.
 */
internal fun Method.isLogoutLauncher(): Boolean {
    if (!AccessFlags.STATIC.isSet(accessFlags) || returnType != "V" || parameterTypes.map { it.toString() } != listOf(CONTEXT)) return false
    val code = code()
    val registers = implementation?.registerCount ?: return false
    if (code.isEmpty() || code.last().opcode != Opcode.RETURN_VOID || code.any { it is OffsetInstruction }) return false
    if (strings() == listOf("entry_point_logout", "ACCOUNT_SWITCHER", "logout_source")) return code.isLogoutLauncher591(registers - 1)
    if (strings() != listOf("entry_point_logout", "ACCOUNT_SWITCHER")) return false
    fun constant(value: String) = code.single { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == value }
        .let { (it as OneRegisterInstruction).registerA }
    val context = registers - 1
    val calls = code.filter { it.opcode == Opcode.INVOKE_STATIC }
    val build = calls.filter { ((it as ReferenceInstruction).reference as MethodReference).let { ref ->
        ref.definingClass == ACCOUNT_LOGIN_ACTIVITY &&
            "(${ref.parameterTypes.joinToString("")})${ref.returnType}" in setOf(LOGOUT_INTENT, LOGOUT_INTENT_590) } }
    val call = build.singleOrNull() as? FiveRegisterInstruction ?: return false
    if (call.registerCount !in setOf(3, 5) || call.registerC != context || call.registerD != constant("entry_point_logout") ||
        call.registerE != constant("ACCOUNT_SWITCHER")) return false
    val at = code.indexOf(call as Instruction)
    // The code runs straight through, so the last write before the call is the value it passes.
    fun zeroAt(register: Int) = (at - 1 downTo 0).firstOrNull { i ->
        val write = code[i] as? OneRegisterInstruction
        code[i].opcode.setsRegister() && write != null &&
            (write.registerA == register || code[i].opcode.setsWideRegister() && write.registerA + 1 == register)
    }?.let { i -> code[i].opcode == Opcode.CONST_4 && (code[i] as NarrowLiteralInstruction).narrowLiteral == 0 } == true
    if (call.registerCount == 5 && !(zeroAt(call.registerF) && zeroAt(call.registerG))) return false
    val result = code.getOrNull(at + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT } as? OneRegisterInstruction ?: return false
    val start = code.getOrNull(at + 2)?.takeIf { it.opcode == Opcode.INVOKE_STATIC } as? FiveRegisterInstruction ?: return false
    val started = (start as ReferenceInstruction).reference as MethodReference
    return "(${started.parameterTypes.joinToString("")})${started.returnType}" == START_INTENT &&
        start.registerCount == 2 && start.registerC == context && start.registerD == result.registerA
}

/** 591's launcher, whose straight-line code is given. [context] is the register its one parameter arrives in. */
private fun List<Instruction>.isLogoutLauncher591(context: Int): Boolean {
    // What the register holds at that point: the write that set it, followed back through moves, or null for the parameter.
    fun source(at: Int, register: Int): Pair<Int, Instruction?> {
        val i = (at - 1 downTo 0).firstOrNull { k ->
            val write = this[k] as? OneRegisterInstruction
            this[k].opcode.setsRegister() && write != null &&
                (write.registerA == register || this[k].opcode.setsWideRegister() && write.registerA + 1 == register)
        } ?: return register to null
        val move = (this[i] as? TwoRegisterInstruction)?.takeIf { this[i].opcode in setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16) }
        return if (move != null) source(i, move.registerB) else register to this[i]
    }
    fun isContext(at: Int, register: Int) = source(at, register) == (context to null)
    fun text(at: Int, register: Int) = ((source(at, register).second as? ReferenceInstruction)?.reference as? StringReference)?.string
    fun isZero(at: Int, register: Int) = source(at, register).second.let {
        it?.opcode == Opcode.CONST_4 && (it as NarrowLiteralInstruction).narrowLiteral == 0 }
    fun called(i: Int) = (this[i] as? ReferenceInstruction)?.reference as? MethodReference
    fun shape(ref: MethodReference) = "(${ref.parameterTypes.joinToString("")})${ref.returnType}"
    val build = indices.filter { called(it)?.definingClass == ACCOUNT_LOGIN_ACTIVITY }.singleOrNull() ?: return false
    val call = this[build].takeIf { it.opcode == Opcode.INVOKE_STATIC_RANGE } as? RegisterRangeInstruction ?: return false
    val first = call.startRegister
    if (!LOGOUT_INTENT_591.matches(shape(called(build)!!)) || !isContext(build, first) || text(build, first + 2) != "entry_point_logout" ||
        (3..5).any { !isZero(build, first + it) }) return false
    val intent = getOrNull(build + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT } ?: return false
    val put = indices.filter { called(it)?.toString() == PUT_EXTRA }.singleOrNull()?.takeIf { it > build } ?: return false
    val extra = this[put] as? FiveRegisterInstruction ?: return false
    val start = indices.filter { this[it].opcode == Opcode.INVOKE_STATIC && called(it)?.let(::shape) == START_INTENT }.singleOrNull()
        ?.takeIf { it > put } ?: return false
    val started = this[start] as FiveRegisterInstruction
    return source(put, extra.registerC).second === intent && text(put, extra.registerD) == "logout_source" &&
        text(put, extra.registerE) == "ACCOUNT_SWITCHER" && isContext(start, started.registerC) &&
        source(start, started.registerD).second === intent
}

/** The one logout launcher in [classes], or null when there's none or more than one. */
internal fun findLogoutRoute(classes: Iterable<ClassDef>): String? =
    classes.flatMap { owner -> owner.methods.filter { it.strings().contains("entry_point_logout") && it.isLogoutLauncher() } }
        .singleOrNull()?.hookId()

/** Writes [route] as what HostScreens.logoutRoute returns. Its stock body is one constant string and the return. */
internal fun MutableMethod.writeLogoutRoute(route: String) {
    val instructions = implementation?.instructions?.toList().orEmpty()
    val constant = instructions.getOrNull(0) as? OneRegisterInstruction
    val exit = instructions.getOrNull(1) as? OneRegisterInstruction
    if (hookId() != LOGOUT_ROUTE || !AccessFlags.STATIC.isSet(accessFlags) || instructions.size != 2 ||
        instructions[0].opcode != Opcode.CONST_STRING || instructions[1].opcode != Opcode.RETURN_OBJECT || constant == null ||
        constant.registerA != exit?.registerA || ((instructions[0] as? ReferenceInstruction)?.reference as? StringReference)?.string != "") {
        throw PatchException("Messenger controls: the extension's log out route differs from this patch version")
    }
    replaceInstruction(0, "const-string v${constant.registerA}, \"$route\"")
}

/** Points settings' Log out at Messenger's own, or leaves it empty with a warning so the row says it's unavailable. */
internal fun resolveLogoutRoute(classes: Iterable<ClassDef>, stub: MutableMethod?) {
    stub ?: throw PatchException("Messenger controls: the extension's log out route differs from this patch version")
    val route = findLogoutRoute(classes)
    if (route == null) {
        java.util.logging.Logger.getLogger("").warning(
            "Messenger controls: Messenger's own log out wasn't found in this build, so settings show Log out as unavailable")
        return
    }
    stub.writeLogoutRoute(route)
}
