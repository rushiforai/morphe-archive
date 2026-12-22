/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.patches.pinedrama.feedfilter

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patches.pinedrama.shared.guardAtEntry
import app.morphe.util.findMutableMethodOf
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val FULL_FEED_PANEL_DESCRIPTOR = "Lcom/ss/android/ugc/aweme/feed/panel/FullFeedFragmentPanel;"
internal const val DETAIL_PANEL_DESCRIPTOR = "Lcom/ss/android/ugc/aweme/detail/panel/DetailFragmentPanel;"
private const val AWEME_DESCRIPTOR = "Lcom/ss/android/ugc/aweme/feed/model/Aweme;"
private const val STRING_DESCRIPTOR = "Ljava/lang/String;"

/** Whether a prompt raised by the trigger it's handed stays hidden. */
internal const val SHARE_PROMPT_HOOK =
    "Lapp/morphe/extension/pinedrama/feedfilter/CardFilters;->shouldHideSharePrompt(Ljava/lang/String;)Z"

/**
 * The method that loads "share_guide" (Hushfeed's Hide the share prompt after a like, upstream
 * #22). On TikTok Hushfeed returns from it early. On PineDrama 48.3.3 it is
 * `FullFeedFragmentPanel.p3`, the second loop's trigger only, and it hands its trigger's name to
 * the method that shows the prompt (`j3`). A like hands that same method "like", so the hook goes
 * on it, found through this method because R8 names it.
 */
internal object ShareGuideFingerprint : Fingerprint(
    definingClass = FULL_FEED_PANEL_DESCRIPTOR,
    returnType = "V",
    parameters = listOf("I", AWEME_DESCRIPTOR, STRING_DESCRIPTOR),
    strings = listOf("share_guide"),
)

private fun Method.instructionList() = implementation?.instructions?.toList().orEmpty()

private fun MethodReference.takesOnlyAString() =
    returnType == "V" && parameterTypes.map { it.toString() } == listOf(STRING_DESCRIPTOR)

/**
 * The prompt itself: the one `FullFeedFragmentPanel` method taking a String that the
 * share_guide method calls. It checks the video may be shared, files the trigger's name in a
 * static the share button reads, and asks the button to light up. The like, the second loop,
 * the "2s" trigger and PineDrama's own promotions all reach the share button through it.
 */
internal fun sharePromptCall(shareGuide: Method): MethodReference {
    val calls = shareGuide.instructionList()
        .filter { it.opcode == Opcode.INVOKE_VIRTUAL || it.opcode == Opcode.INVOKE_VIRTUAL_RANGE }
        .mapNotNull { it.getReference<MethodReference>() }
        .filter { it.definingClass == FULL_FEED_PANEL_DESCRIPTOR && it.takesOnlyAString() }
        .distinct()
    return calls.singleOrNull() ?: throw PatchException(
        "Feed filter: the share_guide method calls ${calls.size} panel methods taking a String, not one: " +
            calls.joinToString { it.name },
    )
}

/**
 * What makes a method the share prompt: the static check that the video may be shared, and the
 * static String it files the trigger's name in. Null when the method has either missing.
 */
internal fun sharePromptShape(prompt: Method): Pair<MethodReference, FieldReference>? {
    val instructions = prompt.instructionList()
    val check = instructions
        .filter { it.opcode == Opcode.INVOKE_STATIC }
        .mapNotNull { it.getReference<MethodReference>() }
        .firstOrNull { it.returnType == "Z" && it.parameterTypes.map { type -> type.toString() } == listOf(AWEME_DESCRIPTOR) }
        ?: return null
    val trigger = instructions
        .filter { it.opcode == Opcode.SPUT_OBJECT }
        .mapNotNull { it.getReference<FieldReference>() }
        .firstOrNull { it.type == STRING_DESCRIPTOR }
        ?: return null
    return check to trigger
}

/**
 * The detail pager's copy of the prompt, for a video opened from a profile, a sound or search:
 * the one `DetailFragmentPanel` method taking a String that checks the video and files the
 * trigger exactly as the feed's prompt does.
 */
internal fun detailSharePrompt(detailPanel: ClassDef, shape: Pair<MethodReference, FieldReference>): Method {
    val twins = detailPanel.methods.filter { it.takesOnlyAString() && sharePromptShape(it) == shape }
    return twins.singleOrNull() ?: throw PatchException(
        "Feed filter: ${twins.size} DetailFragmentPanel methods file the share prompt's trigger, not one: " +
            twins.joinToString { it.name },
    )
}

/**
 * Hide the share prompt after a like (Hushfeed's, upstream #22). PineDrama's share_guide method
 * is only one of the prompt's triggers, so the guard goes on the prompt method they all hand
 * their name to (a like hands it "like"), and on the detail pager's copy for a video opened from
 * a profile, a sound or search. Both are required. The trigger's name is `p1` at the first
 * instruction, where nothing jumps, and the range form reads it from any register.
 */
internal fun hideSharePrompts() {
    val sharePrompt = mutableClassDefBy(FULL_FEED_PANEL_DESCRIPTOR)
        .findMutableMethodOf(sharePromptCall(ShareGuideFingerprint.method))
    val promptShape = sharePromptShape(sharePrompt) ?: throw PatchException(
        "Feed filter: ${sharePrompt.name} no longer checks the video and files its trigger",
    )
    val detailPrompt = mutableClassDefBy(DETAIL_PANEL_DESCRIPTOR)
        .findMutableMethodOf(detailSharePrompt(classDefBy(DETAIL_PANEL_DESCRIPTOR), promptShape))
    for (prompt in listOf(sharePrompt, detailPrompt)) {
        prompt.guardAtEntry("Feed filter", "invoke-static/range {p1 .. p1}, $SHARE_PROMPT_HOOK", "return-void")
    }
}
