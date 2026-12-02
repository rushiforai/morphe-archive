/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Ported from Hushfeed (https://github.com/SysAdminDoc/hushfeed) at b05529fe9, the TikTok 48.0.2 build.
 */
package app.czyeru.patches.tiktok.misc.commentpublish

// Hushfeed's Comment publish diagnostics patch only feeds its report; czyeru keeps the publish
// entry fingerprint and helpers that Comment send fix needs.

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.czyeru.patches.shared.compat.AppCompatibilities
import app.czyeru.patches.tiktok.misc.extension.sharedExtensionPatch
import app.czyeru.util.addInstructionsAtControlFlowLabel
import app.czyeru.util.findMutableMethodOf
import app.czyeru.util.getReference
import app.czyeru.util.numberOfParameterRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val PUBLISH_VIEW_MODEL_SUFFIX = "/commentlist/viewmodel/CommentPublishViewModel;"
private const val COMMENT = "Lcom/ss/android/ugc/aweme/comment/model/Comment;"
private const val FUNCTION1 = "Lkotlin/jvm/functions/Function1;"
private const val EXTENSION = "Lapp/czyeru/extension/tiktok/comment/CommentPublishDiagnostics;"

/** The event the entry logs on the way in, on every build. */
internal const val CLICK_EVENT = "click_comment_send"

/** The event the checks log when they refuse, on every build. */
private const val REFUSAL_EVENT = "invalid_post_comment"

/** Exit numbers from the second part of a split entry start here. */
internal const val PART_STRIDE = 1000

internal fun Method.stringConstants(): Set<String> =
    implementation?.instructions?.mapNotNull { it.getReference<StringReference>()?.string }?.toSet()
        ?: emptySet()

/**
 * A part of the publish entry: an instance method of the publish view model taking the publish
 * parameters, the comment being replied to and a completion callback, whose body logs either the
 * send click or a refusal.
 *
 * <p>On 46.2.3 one method does both. 46.7.3 and 46.8.3 split it: one method logs the click and
 * runs the first checks, then calls a second of the same shape that runs the rest and hands the
 * comment to the request. Their names are R8's and change with every build; the shape and the
 * two event names do not.
 */
internal fun Method.isPublishEntryPart(): Boolean {
    if (returnType != "V" || parameterTypes.size != 3) return false
    if (parameterTypes[1].toString() != COMMENT || parameterTypes[2].toString() != FUNCTION1) return false
    val strings = stringConstants()
    return CLICK_EVENT in strings || REFUSAL_EVENT in strings
}

/**
 * A call from the entry into the request builder of its own class: the method that takes the
 * comment replied to, the publish parameters and a flag. Everything before it is a check that
 * can return without a word; from it on, the comment is on its way to the server.
 */
internal fun Instruction.isHandOff(owner: String): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return false
    val target = getReference<MethodReference>() ?: return false
    val parameters = target.parameterTypes.map(CharSequence::toString)
    return target.definingClass == owner && parameters.size == 3 &&
        parameters[0] == COMMENT && parameters[2] == "Z"
}

internal object CommentPublishPartFingerprint : Fingerprint(
    definingClass = PUBLISH_VIEW_MODEL_SUFFIX,
    returnType = "V",
    parameters = listOf("L", COMMENT, FUNCTION1),
    custom = { method, _ -> method.isPublishEntryPart() },
)
