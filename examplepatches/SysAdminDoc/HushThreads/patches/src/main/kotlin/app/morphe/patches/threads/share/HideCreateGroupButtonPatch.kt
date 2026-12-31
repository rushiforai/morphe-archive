/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Found by reading 457 (2026-11-27). The idea comes from HushGram's "Hide group buttons on the
 * share sheet", which does the same on Instagram's own share sheet. Contributed by NikolaJyun
 * (https://github.com/NikolaJyun) in pull request #31.
 */
package app.morphe.patches.threads.share

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.threads.feed.reaching
import app.morphe.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.threads.misc.extension.enableStatus
import app.morphe.patches.threads.misc.extension.parameterRegisterNumber
import app.morphe.patches.threads.misc.extension.requireParameterIntact
import app.morphe.patches.threads.misc.extension.requireStatusMethod
import app.morphe.patches.threads.misc.extension.threadsExtensionPatch
import app.morphe.patches.threads.misc.settings.EXTENSION_ROOT
import app.morphe.patches.threads.misc.settings.settingsPatch
import app.morphe.util.ControlFlow
import app.morphe.util.findMutableMethodOf
import app.morphe.util.getReference
import app.morphe.util.singleOrPatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PATCH = "Hide the Create group button"
internal const val CREATE_GROUP_BUTTON = "$EXTENSION_PACKAGE/share/CreateGroupButton;"
internal const val SHOW_CREATE_GROUP = "$CREATE_GROUP_BUTTON->show(Z)Z"

/** The test tag Threads puts on the share sheet's send button. Kept as is in 457. */
internal const val SEND_BUTTON_TAG = "post_share_sheet_send_button"

/** The test tag on the Create group button beside the share sheet's search box. Kept as is in 460. */
internal const val GROUPS_BUTTON_TAG = "groups_button"
internal const val SHOW_BESIDE_SEARCH = "$CREATE_GROUP_BUTTON->besideSearch(Z)Z"

private const val STRING = "Ljava/lang/String;"
private const val FUNCTION0 = "Lkotlin/jvm/functions/Function0;"

/**
 * The share sheet's bottom bar: [method], the declared parameter [parameter] that says whether the
 * Create group button goes in, and the `if-eqz` at [guard], right after the send button is drawn,
 * that skips the Create group button when it's false. [button] is the call drawing that button.
 */
internal class ShareSheetBar(val method: Method, val parameter: Int, val guard: Int, val button: Int)

/**
 * The share sheet's top row: [method] draws the search box and, when a flag allows it, the Create
 * group button tagged [GROUPS_BUTTON_TAG] beside it. The flag is one when Threads' server switch,
 * read into register [answer], says yes: `const/4 flag, 1` at [hook], `if-nez answer` past
 * `const/4 flag, 0`. [guard] is the `if-eqz flag` that skips the button.
 */
internal class ShareSheetHeader(val method: Method, val answer: Int, val hook: Int, val guard: Int)

/**
 * Hides the Create group button on the share sheet.
 *
 * Pick two people or more on a post's share sheet and Threads shows two buttons at the bottom:
 * Send separately, and Create group. One Compose function draws that bar. It first draws the send
 * button, the function that sets the test tag [SEND_BUTTON_TAG], then an `if-eqz` on a boolean
 * parameter skips the Create group button when the parameter is false, which is the path Threads
 * already takes with one person picked. The same parameter also tells the send button to read
 * Send separately instead of Send, and the function hands it on before the check, so the extension
 * is asked right in front of the check rather than first thing: the send button keeps its label
 * and still sends to each person on their own, and only the Create group button goes.
 *
 * The bar is found as the one method of the send button's class that calls the send button and
 * checks a boolean parameter right after the call, with a call to another function of that class
 * taking a label and a click action in the branch the check skips. The patch refuses rather than
 * guessing when there isn't exactly one, when anything but the send button's call leads into the
 * check, or when the parameter is written over before the check reads it.
 *
 * Threads 460 also draws a Create group button beside the sheet's search box, before anyone is
 * picked ([ShareSheetHeader]). A local flag decides it, set from a server switch (config
 * `0x810cee00004c34` on 460) and checked once to leave room in the search box and once to skip the
 * button. The extension is asked right after the switch is read, so both checks see its answer.
 */
@Suppress("unused")
val hideCreateGroupButtonPatch = patch(
    name = PATCH,
    description = "Takes the Create group buttons off the share sheet, the one beside the search box and the " +
        "one under Send separately when two people or more are picked. You can still start a group from your " +
        "messages. Starts off. Turn it on in HushThreads settings > Appearance.",
) {
    category("Interface")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("hideCreateGroupButton")
        // Both sites are read before either changes, so a refusal leaves the app as it was.
        val bar = shareSheetBar()
        val header = shareSheetHeader()
        val flag = bar.method.parameterRegisterNumber(bar.parameter)
        // Range form and move-result both reach any register, and the flag sits past v15.
        mutableClassDefBy(bar.method.definingClass).findMutableMethodOf(bar.method).addInstructions(
            bar.guard,
            """
                invoke-static/range { v$flag .. v$flag }, $SHOW_CREATE_GROUP
                move-result v$flag
            """,
        )
        mutableClassDefBy(header.method.definingClass).findMutableMethodOf(header.method).addInstructions(
            header.hook,
            """
                invoke-static/range { v${header.answer} .. v${header.answer} }, $SHOW_BESIDE_SEARCH
                move-result v${header.answer}
            """,
        )
        enableStatus("hideCreateGroupButton")
    }
}

/** A method's full signature. A Method is a MethodReference too. */
private fun Method.signature() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

internal fun Instruction.isSendButtonTag(): Boolean =
    (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) && getReference<StringReference>()?.string == SEND_BUTTON_TAG

private fun Instruction.callsStatic(): MethodReference? =
    if (opcode == Opcode.INVOKE_STATIC || opcode == Opcode.INVOKE_STATIC_RANGE) getReference<MethodReference>() else null

/** The share sheet's send button: the one method outside the extension that sets [SEND_BUTTON_TAG]. */
internal fun sendButton(): Method =
    classDefByStrings(SEND_BUTTON_TAG, StringComparisonType.EQUALS)
        .filterNot { it.type.startsWith(EXTENSION_ROOT) }
        .flatMap { it.methods }
        .distinctBy { it.signature() }
        .filter { method -> method.implementation?.instructions?.any { it.isSendButtonTag() } == true }
        .singleOrPatchException("$PATCH: the share sheet's \"$SEND_BUTTON_TAG\" tag")

/** The share sheet's bottom bar, read through the mutable copy so what's checked is what the hook goes into. */
internal fun shareSheetBar(): ShareSheetBar {
    val send = sendButton()
    val owner = mutableClassDefBy(send.definingClass)
    val sites = owner.methods.filter { it.implementation != null }.flatMap { method ->
        val body = method.implementation!!.instructions.toList()
        body.indices.filter { at ->
            body[at].callsStatic()?.let { it.definingClass == send.definingClass && it.name == send.name &&
                it.parameterTypes.map(CharSequence::toString) == send.parameterTypes.map(CharSequence::toString) } == true &&
                body.getOrNull(at + 1)?.opcode == Opcode.IF_EQZ
        }.map { method to it + 1 }
    }
    val (method, guard) = sites.singleOrPatchException("$PATCH: a check right after the share sheet's send button")
    return method.shareSheetBarAt(guard, send.definingClass)
}

/** The bar whose check sits at [guard]. Throws unless it's a check of a boolean parameter skipping a group button. */
internal fun Method.shareSheetBarAt(guard: Int, owner: String): ShareSheetBar {
    val flow = ControlFlow.of(this)
    val body = flow.instructions
    // The hook goes in front of the check, so only the send button's call may lead to it.
    val into = flow.instructions.indices.filter { from -> guard in flow.normal[from] || guard in flow.exceptional[from] }
    if (into != listOf(guard - 1)) {
        throw PatchException("$PATCH: ${signature()} reaches its check at $guard from $into, not only from the send button")
    }
    val skip = flow.normal[guard].singleOrNull { it != guard + 1 }
        ?: throw PatchException("$PATCH: the check at $guard in ${signature()} doesn't jump anywhere")
    val buttons = (guard + 1 until skip).filter { at ->
        val call = body[at].callsStatic() ?: return@filter false
        val types = call.parameterTypes.map(CharSequence::toString)
        call.definingClass == owner && call.returnType == "V" && STRING in types && FUNCTION0 in types
    }
    val button = buttons.singleOrNull()
        ?: throw PatchException("$PATCH: the check at $guard in ${signature()} skips ${buttons.size} labelled buttons, expected one")
    val register = (body[guard] as OneRegisterInstruction).registerA
    val parameter = parameterTypes.indices.firstOrNull { parameterRegisterNumber(it) == register }
        ?: throw PatchException("$PATCH: the check at $guard in ${signature()} reads v$register, which isn't a parameter")
    if (parameterTypes[parameter].toString() != "Z") {
        throw PatchException("$PATCH: the check at $guard in ${signature()} reads parameter $parameter, " +
            "a ${parameterTypes[parameter]}, not a boolean")
    }
    if (!AccessFlags.STATIC.isSet(accessFlags)) throw PatchException("$PATCH: ${signature()} isn't a static Compose function")
    requireParameterIntact(PATCH, parameter, listOf(guard))
    return ShareSheetBar(this, parameter, guard, button)
}

internal fun Instruction.isGroupsButtonTag(): Boolean =
    (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) && getReference<StringReference>()?.string == GROUPS_BUTTON_TAG

/** The share sheet's top row, read through the mutable copy so what's checked is what the hook goes into. */
internal fun shareSheetHeader(): ShareSheetHeader {
    val row = classDefByStrings(GROUPS_BUTTON_TAG, StringComparisonType.EQUALS)
        .filterNot { it.type.startsWith(EXTENSION_ROOT) }
        .flatMap { it.methods }
        .distinctBy { it.signature() }
        .filter { method -> method.implementation?.instructions?.any { it.isGroupsButtonTag() } == true }
        .singleOrPatchException("$PATCH: the share sheet's \"$GROUPS_BUTTON_TAG\" tag")
    return mutableClassDefBy(row.definingClass).findMutableMethodOf(row).shareSheetHeaderIn()
}

/**
 * The flag of this method that decides the Create group button beside the search box. Throws unless
 * exactly one `if-eqz` skips past the [GROUPS_BUTTON_TAG] on a flag that is only ever `const/4 1`,
 * kept when a boolean call's answer says yes, or `const/4 0`, and nothing jumps in between the
 * answer and the flag, where the hook goes.
 */
internal fun Method.shareSheetHeaderIn(): ShareSheetHeader {
    val flow = ControlFlow.of(this)
    val body = flow.instructions
    val tag = body.indices.singleOrNull { body[it].isGroupsButtonTag() }
        ?: throw PatchException("$PATCH: ${signature()} doesn't set \"$GROUPS_BUTTON_TAG\" exactly once")
    val sites = body.indices.mapNotNull { guard ->
        if (guard >= tag || body[guard].opcode != Opcode.IF_EQZ) return@mapNotNull null
        if (flow.normal[guard].none { it > tag }) return@mapNotNull null
        val flag = (body[guard] as OneRegisterInstruction).registerA
        val writes = reaching(guard, setOf(flag))
        val one = writes.writes.singleOrNull { body[it].isConst4(flag, 1) } ?: return@mapNotNull null
        if (writes.fromEntry || writes.writes != setOf(one, one + 2) || !body[one + 2].isConst4(flag, 0)) return@mapNotNull null
        // The answer kept with the one: if-nez answer, jumping over the zero.
        val keep = body.getOrNull(one + 1)
        if (keep?.opcode != Opcode.IF_NEZ || flow.normal[one + 1].toSet() != setOf(one + 2, one + 3)) return@mapNotNull null
        val answer = (keep as OneRegisterInstruction).registerA
        val read = body.getOrNull(one - 1)
        val call = body.getOrNull(one - 2)?.getReference<MethodReference>()
        if (read?.opcode != Opcode.MOVE_RESULT || (read as OneRegisterInstruction).registerA != answer || call?.returnType != "Z") {
            return@mapNotNull null
        }
        ShareSheetHeader(this, answer, one, guard)
    }
    val header = sites.singleOrPatchException("$PATCH: the flag that skips the Create group button in ${signature()}")
    // The hook goes in front of the one, so only the answer's move-result may lead to it.
    val into = body.indices.filter { from -> header.hook in flow.normal[from] || header.hook in flow.exceptional[from] }
    if (into != listOf(header.hook - 1)) {
        throw PatchException("$PATCH: ${signature()} reaches its flag at ${header.hook} from $into, not only from the switch's answer")
    }
    return header
}

private fun Instruction.isConst4(register: Int, value: Int) =
    opcode == Opcode.CONST_4 && (this as OneRegisterInstruction).registerA == register &&
        (this as NarrowLiteralInstruction).narrowLiteral == value
