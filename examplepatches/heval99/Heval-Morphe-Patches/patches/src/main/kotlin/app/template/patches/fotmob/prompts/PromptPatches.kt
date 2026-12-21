package app.template.patches.fotmob.prompts

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.template.patches.shared.findFreeRegisterChecked
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.fotmob.controls.FotMobControlsCategory
import app.template.patches.fotmob.controls.fotMobControls
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.HEVAL_SETTINGS_CLASS
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val PROMPT_QUEUE = "Lapp/template/extension/fotmob/PromptQueue;"

/** The enum constant name of "this prompt did not take its turn" (the queue moves on). */
private const val SKIPPED_CONSTANT = "HAS_NOT_TAKEN_TURN"
private const val NOTIFICATIONS_PERMISSION = "android.permission.POST_NOTIFICATIONS"

internal val HIDE_ONBOARDING_SHEETS = HevalFeature(
    id = "fotmob.hide_onboarding_sheets",
    name = "Hide onboarding sheets",
    description = "Hides the welcome, onboarding and offer pop-ups.",
    category = FotMobControlsCategory.POPUPS,
)

internal val HIDE_NOTIFICATION_PERMISSION_PROMPT = HevalFeature(
    id = "fotmob.hide_notification_permission_prompt",
    name = "Hide notification permission prompt",
    description = "Stops the app asking for notification permission.",
    category = FotMobControlsCategory.POPUPS,
    default = false,
)

/**
 * The static field that holds the prompt result enum's "has not taken turn" constant: R8 renames
 * the enum and its fields but keeps the constant names that the enum's `<clinit>` passes to
 * `Enum.<init>(String, int)`.
 */
private fun BytecodePatchContext.skippedConstant(enumType: String): FieldReference {
    val clinit = classDefBy(enumType).methods.firstOrNull { it.name == "<clinit>" }?.implementation
        ?: throw PatchException("$enumType has no <clinit>")
    val code = clinit.instructions.toList()
    val named = code.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == SKIPPED_CONSTANT }
    if (named < 0) throw PatchException("$enumType does not hold the constant $SKIPPED_CONSTANT")
    val store = code.drop(named).firstOrNull { it.opcode == Opcode.SPUT_OBJECT }
        ?: throw PatchException("$enumType: no static store after $SKIPPED_CONSTANT")
    val field = (store as ReferenceInstruction).reference as FieldReference
    if (field.definingClass != enumType || field.type != enumType) {
        throw PatchException("$enumType: $SKIPPED_CONSTANT is stored to $field, not a constant of the enum")
    }
    return field
}

// Hide onboarding sheets (2026-12-01, 242): MainActivity's prompt queue observer calls
// prompt.d(host) for every queued prompt. Right before that call, the prompt's tag (the interface's
// no-argument String method, null for untagged prompts) goes to PromptQueue.skips; while the switch
// is on and the tag is an onboarding tag, the observer uses the enum's "has not taken turn"
// constant instead of calling d, so the queue moves on, as for a prompt that decided not to show.
@Suppress("unused")
val hideOnboardingSheetsPatch = fotMobControls.featurePatch(HIDE_ONBOARDING_SHEETS) {
    // Loud failure when extensions/fotmob.mpe lacks the class.
    classDefBy(PROMPT_QUEUE)

    val observer = PromptQueueObserverFingerprint.method
    val code = observer.implementation ?: throw PatchException("${observer.definingClass}->${observer.name} has no code")
    val instructions = observer.instructions.toList()

    // The prompt call: the only interface call with one parameter whose result is an object that
    // is moved into a register.
    val calls = instructions.withIndex().filter { (index, instruction) ->
        val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        (instruction.opcode == Opcode.INVOKE_INTERFACE || instruction.opcode == Opcode.INVOKE_INTERFACE_RANGE) &&
            call != null && call.parameterTypes.size == 1 && call.returnType.startsWith("L") &&
            !call.returnType.startsWith("Ljava/") &&
            instructions.getOrNull(index + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT
    }
    val (callIndex, call) = calls.singleOrNull()
        ?: throw PatchException("${observer.definingClass}->${observer.name}: expected one prompt call, found ${calls.size}")
    val promptCall = (call as ReferenceInstruction).reference as MethodReference
    val prompt = when (call) {
        is FiveRegisterInstruction -> call.registerC
        is RegisterRangeInstruction -> call.startRegister
        else -> throw PatchException("${observer.definingClass}: unexpected prompt call format ${call.opcode}")
    }
    val result = (instructions[callIndex + 1] as OneRegisterInstruction).registerA

    // The tag getter of the prompt interface and the "not taken turn" constant.
    val promptInterface = classDefBy(promptCall.definingClass)
    val tagGetters = promptInterface.methods.filter {
        !AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
    }
    val tagGetter = tagGetters.singleOrNull()
        ?: throw PatchException("${promptInterface.type} has ${tagGetters.size} no-argument String methods, expected the tag")
    val skipped = skippedConstant(promptCall.returnType)

    observer.requireNoBranchTargetAt(callIndex, "prompt queue hook")
    val done = instructions.getOrNull(callIndex + 2)
        ?: throw PatchException("${observer.definingClass}->${observer.name}: nothing after the prompt call")
    if (code.registerCount > 255 || result > 255 || prompt > 255) {
        throw PatchException("${observer.definingClass}->${observer.name}: registers above v255")
    }
    // The stock call reuses the prompt's register for its result (`d(host)` then `move-result-object`
    // into the receiver), so the prompt and the host must stay intact on the keep path: the tag and
    // the boolean go into a register that is dead here.
    val host = when (call) {
        is FiveRegisterInstruction -> call.registerD
        is RegisterRangeInstruction -> call.startRegister + 1
        else -> throw PatchException("unreachable")
    }
    val scratch = observer.findFreeRegisterChecked(callIndex)
    if (scratch == prompt || scratch == host || scratch == result || scratch !in 0..255 ||
        scratch >= code.registerCount - observer.parameterTypes.size - 1
    ) {
        throw PatchException("${observer.definingClass}->${observer.name}: no dead local register for the hook (got v$scratch)")
    }
    observer.addInstructionsWithLabelsChecked(
        callIndex,
        """
            invoke-interface/range { v$prompt .. v$prompt }, ${promptCall.definingClass}->${tagGetter.name}()Ljava/lang/String;
            move-result-object v$scratch
            invoke-static/range { v$scratch .. v$scratch }, $PROMPT_QUEUE->skips(Ljava/lang/String;)Z
            move-result v$scratch
            if-eqz v$scratch, :heval_keep
            sget-object v$result, ${skipped.definingClass}->${skipped.name}:${skipped.type}
            goto :heval_done
        """.trimIndent(),
        ExternalLabel("heval_keep", observer.getInstruction(callIndex)),
        ExternalLabel("heval_done", observer.getInstruction(callIndex + 2)),
    )
}

// Hide notification permission prompt (2026-12-01, 242): the queue's notification permission prompt
// (the one that requests POST_NOTIFICATIONS) answers "has not taken turn" without asking, as it does
// when the permission is already granted. The permission can still be granted in system settings or
// from the app's own notification settings; those paths are not queue prompts and stay stock.
@Suppress("unused")
val hideNotificationPermissionPromptPatch = fotMobControls.featurePatch(
    HIDE_NOTIFICATION_PERMISSION_PROMPT,
    default = false,
) {
    val prompt = NotificationPermissionPromptFingerprint.method
    val match = NotificationPermissionPromptFingerprint.instructionMatches
    val check = (prompt.getInstruction(match.first().index) as ReferenceInstruction).reference as MethodReference

    // The (Context)Z call must be the notification permission check.
    val checkMethods = classDefBy(check.definingClass).methods.filter {
        it.name == check.name && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;")
    }
    val checksPermission = checkMethods.singleOrNull()?.implementation?.instructions?.any {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == NOTIFICATIONS_PERMISSION
    } == true
    if (!checksPermission) {
        throw PatchException("${prompt.definingClass}->${prompt.name}: its permission check does not read $NOTIFICATIONS_PERMISSION")
    }

    val skipped = skippedConstant(prompt.returnType)

    // The method has no local register (stock: p0 this, p1 the host), so the gate uses p0, which
    // is free here: the prompt is an instance method that never reads `this`.
    val code = prompt.implementation!!
    if (AccessFlags.STATIC.isSet(prompt.accessFlags) || code.registerCount != 2 || prompt.parameterTypes.size != 1) {
        throw PatchException("${prompt.definingClass}->${prompt.name}: expected an instance method with only p0 and p1")
    }
    fun Instruction.mentionsThis() = when (this) {
        is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount).contains(0)
        is RegisterRangeInstruction -> 0 in startRegister until startRegister + registerCount
        is ThreeRegisterInstruction -> registerA == 0 || registerB == 0 || registerC == 0
        is TwoRegisterInstruction -> registerA == 0 || registerB == 0
        is OneRegisterInstruction -> registerA == 0
        else -> false
    }
    // The first instruction that names p0 must only write it (a move-result or a static get), with
    // no branch before it, so every path overwrites `this` before reading it.
    val body = prompt.instructions.toList()
    val firstUse = body.indexOfFirst { it.mentionsThis() }
    val writesFirst = firstUse >= 0 && (body[firstUse].opcode == Opcode.MOVE_RESULT_OBJECT || body[firstUse].opcode == Opcode.MOVE_RESULT ||
        body[firstUse].opcode == Opcode.SGET_OBJECT) && body.take(firstUse).none { it is OffsetInstruction }
    if (!writesFirst) throw PatchException("${prompt.definingClass}->${prompt.name}: p0 is read before it is written, the gate needs it")
    prompt.requireNoBranchTargetAt(0, "notification permission prompt gate")
    prompt.addInstructionsWithLabelsChecked(
        0,
        """
            const-string p0, "${HIDE_NOTIFICATION_PERMISSION_PROMPT.id}"
            invoke-static/range { p0 .. p0 }, $HEVAL_SETTINGS_CLASS->isEnabled(Ljava/lang/String;)Z
            move-result p0
            if-eqz p0, :heval_stock
            sget-object p0, ${skipped.definingClass}->${skipped.name}:${skipped.type}
            return-object p0
        """.trimIndent(),
        ExternalLabel("heval_stock", prompt.getInstruction(0)),
    )
}
