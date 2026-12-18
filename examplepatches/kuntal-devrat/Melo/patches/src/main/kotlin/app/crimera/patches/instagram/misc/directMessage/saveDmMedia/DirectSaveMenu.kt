/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Moving the chat menu's Save hook into its own helper is jizzy002's, from PR #1040:
 * https://github.com/SysAdminDoc/HushGram/pull/1040
 * Ported for Melo. See the included NOTICE file for GPLv3 §7(b) terms.
 */

package app.crimera.patches.instagram.misc.directMessage.saveDmMedia

import app.crimera.patches.instagram.utils.Constants.USER_SESSION_CLASS
import app.crimera.patches.instagram.utils.bytecode.ControlFlow
import app.crimera.patches.instagram.utils.bytecode.classesCreating
import app.crimera.patches.instagram.utils.bytecode.classesLoadingString
import app.crimera.patches.instagram.utils.bytecode.jumpTargets
import app.crimera.patches.instagram.utils.bytecode.loadsString
import app.crimera.patches.instagram.utils.bytecode.localRegisterCount
import app.crimera.patches.instagram.utils.bytecode.parameterRegister
import app.crimera.patches.instagram.utils.bytecode.readOnly
import app.crimera.patches.instagram.utils.bytecode.stringLoadedAt
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val MESSAGE_MENU = "DirectThreadFragment.showMessageActionDialog"
private const val SAVE_ACTION = "SaveMedia"
private const val STRING = "Ljava/lang/String;"

private val COPIES = setOf(
    Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16,
    Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16,
)

internal class SaveOffer(
    val messageType: String,
    val method: MutableMethod,
    val at: Int,
    val answer: Int,
    val message: Int,
)

private fun refuse(why: String): Nothing = throw PatchException("$DM_MEDIA_PATCH: $why")

internal fun BytecodePatchContext.findSaveFlag(): Pair<String, FieldReference> {
    val menus = classesLoadingString(MESSAGE_MENU).flatMap { host ->
        host.methods.filter { loadsString(it, MESSAGE_MENU) }
    }
    val menu = menus.singleOrNull() ?: refuse("expected one method loading \"$MESSAGE_MENU\", found ${menus.size}")
    val code = menu.code()
    val loads = code.indices.filter { stringLoadedAt(code, it) == MESSAGE_MENU }
    val load = loads.singleOrNull() ?: refuse("expected one load of \"$MESSAGE_MENU\", found ${loads.size}")
    val name = (code[load] as OneRegisterInstruction).registerA
    var at = load + 1
    while (code.getOrNull(at)?.let { it.opcode in COPIES && (it as OneRegisterInstruction).registerA != name } == true) at++
    val lookup = code.getOrNull(at)
    val message = lookup?.call()?.returnType
    if (lookup?.call() == null ||
        name !in lookup.arguments() ||
        message == null ||
        !message.startsWith("L") ||
        code.getOrNull(at + 1)?.opcode != Opcode.MOVE_RESULT_OBJECT
    ) {
        refuse("\"$MESSAGE_MENU\" isn't handed to the call that looks the message up")
    }

    val named = classesLoadingString(SAVE_ACTION).filter { action ->
        action.fields.any { AccessFlags.STATIC.isSet(it.accessFlags) && it.type == action.type } &&
            action.methods.any { it.name == "toString" && it.returnType == STRING && loadsString(it, SAVE_ACTION) }
    }.mapTo(HashSet()) { it.type }
    val singletons = code.indices.filter { index ->
        code[index].opcode == Opcode.SGET_OBJECT &&
            code[index].field()?.let { it.definingClass == it.type && it.type in named } == true
    }
    val actions = singletons.mapTo(HashSet()) { code[it].field()!!.type }
    val action = actions.singleOrNull()
        ?: refuse("expected the menu to add one Save action named \"$SAVE_ACTION\", found ${actions.size}")
    val sites = singletons.filter { code[it].field()!!.type == action }

    val models = menu.parameters().toSet()
    val flags = mutableSetOf<String>()
    var flag: FieldReference? = null
    val flagRegisters = mutableSetOf<Int>()
    val guards = sites.map { site ->
        var cursor = site - 1
        val tests = mutableListOf<Instruction>()
        while (cursor >= 0 && (code[cursor].opcode == Opcode.IF_EQZ || code[cursor].opcode == Opcode.IF_NEZ)) {
            tests += code[cursor--]
        }
        val read = code.getOrNull(cursor)
        val field = read?.field()
        val hasFlagRead = read?.opcode == Opcode.IGET_BOOLEAN && field != null && field.definingClass in models
        if (hasFlagRead) {
            flags += field.toString()
            flag = field
            flagRegisters += (read as TwoRegisterInstruction).registerA
        }
        tests to hasFlagRead
    }
    if (flags.size != 1) refuse("expected one boolean of the menu's model guarding Save, found ${flags.size}")
    guards.forEachIndexed { index, (tests, hasFlagRead) ->
        val guarded = tests.any { it.opcode == Opcode.IF_EQZ && (it as OneRegisterInstruction).registerA in flagRegisters }
        // Piko's internal saveAllMessagesPatch removes the IF_EQZ right after IGET_BOOLEAN of the flag.
        if (!guarded && !hasFlagRead) {
            refuse("Save at instruction ${sites[index]} isn't added only when $flag is true")
        }
    }
    return message to flag!!
}

internal fun BytecodePatchContext.findSaveOffer(message: String, flag: FieldReference): SaveOffer {
    val model = classDefByOrNull(flag.definingClass) ?: refuse("the menu's model ${flag.definingClass} isn't in the app")
    val stores = model.methods.filter { it.name == "<init>" }.flatMap { init ->
        val code = init.code()
        code.indices.filter { code[it].opcode == Opcode.IPUT_BOOLEAN && code[it].field()?.toString() == flag.toString() }
            .map { init to it }
    }
    val (init, store) = stores.singleOrNull() ?: refuse("expected one constructor storing $flag, found ${stores.size}")
    val parameter = init.storedParameter(store)
    if (init.parameters()[parameter] != "Z") refuse("$flag is stored from a parameter that isn't a boolean")
    val slot = init.parameterRegister(parameter).removePrefix("p").toInt()
    val initParameters = init.parameters()

    val candidates = classesCreating(model.type).flatMap { builder ->
        builder.methods.flatMap { method ->
            val code = method.code()
            code.indices.filter { at ->
                val call = code[at].call()
                (code[at].opcode == Opcode.INVOKE_DIRECT || code[at].opcode == Opcode.INVOKE_DIRECT_RANGE) &&
                    call?.definingClass == model.type &&
                    call.name == "<init>" &&
                    call.parameters() == initParameters
            }.mapNotNull { at -> offerAt(builder, method, code, code[at].arguments()[slot], message) }
        }
    }
    val (builder, method, at) = candidates.distinct().singleOrNull()
        ?: refuse("expected one place the model's builder asks whether a message can be saved, found ${candidates.size}")
    val mutable = mutableClassDefBy(builder.type).methods.single {
        it.name == method.name && it.parameters() == method.parameters() && it.returnType == method.returnType
    }
    val test = mutable.getInstruction(at) as OneRegisterInstruction
    val ask = mutable.getInstruction(at - 2)
    val held = ask.arguments()[2]
    if (test.registerA > 15 || held > 15) refuse("builder keeps answer or message past v15")
    if (test.registerA == held) refuse("builder's answer lands in the message's register")
    if (at in mutable.jumpTargets()) refuse("something jumps to the builder's check of the answer")
    return SaveOffer(message, mutable, at, test.registerA, held)
}

internal fun applyDirectSaveOffer(offer: SaveOffer) {
    offer.method.addInstructions(
        offer.at,
        """
            invoke-static { v${offer.answer}, v${offer.message} }, $OFFER_DM_MEDIA
            move-result v${offer.answer}
        """,
    )
}

private fun offerAt(
    builder: ClassDef,
    method: Method,
    code: List<Instruction>,
    flag: Int,
    message: String,
): Triple<ClassDef, Method, Int>? {
    val sets = code.indices.filter { code[it].setsLiteral(flag, 1) }
    val set = sets.singleOrNull() ?: return null
    val asks = (0 until set).filter { at ->
        val call = code[at].call()
        code[at].opcode == Opcode.INVOKE_INTERFACE && call?.returnType == "Z" && call.parameters() == listOf(USER_SESSION_CLASS, message)
    }
    val ask = asks.lastOrNull() ?: return null
    val result = code.getOrNull(ask + 1)
    val test = code.getOrNull(ask + 2)
    if (result?.opcode != Opcode.MOVE_RESULT ||
        test?.opcode != Opcode.IF_EQZ ||
        (test as OneRegisterInstruction).registerA != (result as OneRegisterInstruction).registerA
    ) {
        return null
    }
    val no = ControlFlow.of(method).normal[ask + 2].firstOrNull() ?: return null
    if (!code[no].setsLiteral(flag, 0)) return null
    return Triple(builder, method, ask + 2)
}

private fun Method.storedParameter(store: Int): Int {
    val code = code()
    if (jumpTargets().any { it <= store }) refuse("$definingClass's constructor branches before storing the flag")
    var register = (code[store] as TwoRegisterInstruction).registerA
    for (at in store - 1 downTo 0) {
        val instruction = code[at]
        val written = (instruction as? OneRegisterInstruction)?.registerA
        if (!instruction.opcode.setsRegister() || written == null) continue
        if (instruction.opcode.setsWideRegister() && written + 1 == register) {
            refuse("$definingClass's constructor writes over the flag's register")
        }
        if (written != register) continue
        if (instruction.opcode !in setOf(Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16)) {
            refuse("$definingClass's constructor doesn't store the flag straight from a parameter")
        }
        register = (instruction as TwoRegisterInstruction).registerB
    }
    val locals = localRegisterCount()
    val self = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    val parameter = parameters().indices.firstOrNull { parameterRegister(it) == "p${register - locals}" }
    if (register < locals + self || parameter == null) {
        refuse("$definingClass's constructor doesn't store the flag from a parameter")
    }
    return parameter
}

private fun Instruction.setsLiteral(register: Int, value: Int): Boolean =
    (opcode == Opcode.CONST_4 || opcode == Opcode.CONST_16 || opcode == Opcode.CONST) &&
        (this as OneRegisterInstruction).registerA == register &&
        (this as NarrowLiteralInstruction).narrowLiteral == value

private fun Method.code(): List<Instruction> = readOnly().implementation?.instructions?.toList().orEmpty()
private fun Method.parameters(): List<String> = parameterTypes.map { it.toString() }
private fun Instruction.reference() = (this as? ReferenceInstruction)?.reference
private fun Instruction.call() = reference() as? MethodReference
private fun Instruction.field() = reference() as? FieldReference
private fun MethodReference.parameters(): List<String> = parameterTypes.map { it.toString() }
private fun Instruction.arguments(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> emptyList()
}
