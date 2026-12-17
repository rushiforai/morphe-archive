/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 */
package app.morphe.patches.pinedrama.interaction.confirmation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.pinedrama.interaction.gesture.VIDEO_DIGG_ASSEM
import app.morphe.patches.pinedrama.interaction.gesture.feedButtonsPatch
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.pinedrama.shared.requireLocals
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.findFreeRegister
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal const val TAP_CONFIRMATION = "Lapp/morphe/extension/pinedrama/interaction/TapConfirmation;"

/**
 * The feed's Follow button. Its click names the report and DM guide events it may raise, which
 * no other click does (`LX/0BM0` on 48.2.4, the listener FeedAvatarDefaultAssem sets).
 */
internal object FollowClickFingerprint : Fingerprint(
    strings = listOf("VIDEO_CANCEL_REPORT_SKIP_BEHAVIOR", "click_add", "guide_dm"),
    parameters = listOf("Landroid/view/View;"),
    returnType = "V",
    custom = { method, _ -> method.name == "onClick" },
)

/** The heart's click, which logs a tap and a long press like apart (`pE` on 48.0.4). */
internal object LikeClickFingerprint : Fingerprint(
    definingClass = VIDEO_DIGG_ASSEM,
    strings = listOf("click_like", "long_press_like"),
    parameters = listOf("Landroid/view/View;", "Ljava/lang/String;"),
    returnType = "V",
)

/** PineDrama logs this as a comment's like is tapped, from each of the three comment like controls. */
internal const val COMMENT_LIKE_LOG = "onLikeClicked: comment id "
internal const val COMMENT_MODEL = "Lcom/ss/android/ugc/aweme/comment/model/Comment;"

/** What the comment list's like handler takes: where the like came from up to 48.1.5, nothing on 48.2.3. */
internal val COMMENT_LIKE_PARAMETERS = listOf(listOf("Ljava/lang/String;"), emptyList())

/**
 * The comment list's like and dislike view, a FrameLayout of its own (`LX/0K71` on 48.2.4). Up to
 * 48.1.5 its like handler took where the like came from, a tap on the heart or a double tap on the
 * comment. 48.2.3 dropped that argument (`LJFF()V`), and the tap and both double tap animations
 * still call it.
 */
internal object CommentLikeClickFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf(COMMENT_LIKE_LOG),
    custom = { method, classDef ->
        classDef.superclass == "Landroid/widget/FrameLayout;" &&
            method.parameterTypes.map(CharSequence::toString) in COMMENT_LIKE_PARAMETERS
    },
)

internal const val PHOTO_COMMENT_DIGG_ASSEM = "Lcom/ss/android/ugc/aweme/comment/photocomment/CommentInnerDiggAssem;"

/**
 * A photo post's comment like. Up to 48.0.4 it was the assem's handler `TC`, kept in a second
 * version of the assem too. 48.1.5 dropped the second version and moved the handler into a merged
 * click listener the assem makes once in onViewCreated, which takes the assem out of the listener
 * first. It doesn't keep the comment where the list's view does: it reads it off what the assem is
 * bound to, before anything else happens.
 */
internal object PhotoCommentLikeClickFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf(COMMENT_LIKE_LOG),
    custom = { method, classDef ->
        classDef.type == PHOTO_COMMENT_DIGG_ASSEM || method.implementation?.instructions?.any {
            it.opcode == Opcode.CHECK_CAST && it.getReference<TypeReference>()?.type == PHOTO_COMMENT_DIGG_ASSEM
        } == true
    },
)

/** p0's register: `this` in an instance method, the first argument in a static one. */
internal fun Method.firstParameterRegister(): Int {
    val words = parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
    val self = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    return implementation!!.registerCount - words - self
}

/** The first read of a comment in this method, or -1. */
internal fun Method.firstCommentRead(): Int = implementation?.instructions?.indexOfFirst {
    it.opcode == Opcode.IGET_OBJECT && it.getReference<FieldReference>()?.type == COMMENT_MODEL
} ?: -1

/** Asks with the comment the method has just read, before it has done anything else. */
internal fun MutableMethod.hookAfterCommentRead() {
    val read = firstCommentRead()
    if (read < 0) throw PatchException("Confirm interactions: $definingClass no longer reads the comment it likes")
    val comment = getInstruction<TwoRegisterInstruction>(read).registerA
    // p0 is the assem up to 48.0.4 and the listener after; either is made once per row.
    val owner = firstParameterRegister()
    if (comment > 15 || owner > 15) {
        throw PatchException("Confirm interactions: $definingClass keeps its comment or itself past v15")
    }
    val at = read + 1
    val answer = findFreeRegister(at, comment, owner)
    addInstructionsWithLabels(at, """
        invoke-static { p0, v$comment }, $TAP_CONFIRMATION->commentLike(Ljava/lang/Object;Ljava/lang/Object;)Z
        move-result v$answer
        if-nez v$answer, :allow_comment_like
        return-void
    """, ExternalLabel("allow_comment_like", getInstruction(at)))
}

@Suppress("unused")
val confirmInteractionsPatch = bytecodePatch(
    name = "Confirm feed interactions",
    description = "Asks for a second tap before Follow or a like goes through, so a stray tap " +
        "doesn't count. Starts off. Turn it on in HushPine settings > Feed screen.",
) {
    category("Interaction")
    compatibleWith(*AppCompatibilities.pineDrama())
    // The feed's comment buttons and their bindings name the video a Follow or heart was tapped on.
    dependsOn(settingsPatch, sharedExtensionPatch, feedButtonsPatch)
    execute {
        listOf(FollowClickFingerprint to "follow", LikeClickFingerprint to "like").forEach { (fingerprint, callback) ->
            fingerprint.method.apply {
                requireLocals("Confirm interactions", 1)
                addInstructionsWithLabels(0, """
                    invoke-static/range { p1 .. p1 }, $TAP_CONFIRMATION->$callback(Landroid/view/View;)Z
                    move-result v0
                    if-nez v0, :original
                    return-void
                """, ExternalLabel("original", getInstruction(0)))
            }
        }
        // The comment list's like view reads its comment late, after its tracing has started, so
        // it asks on the way in and the extension reads the comment off the view.
        CommentLikeClickFingerprint.method.apply {
            requireLocals("Confirm interactions", 1)
            addInstructionsWithLabels(0, """
                invoke-static/range { p0 .. p0 }, $TAP_CONFIRMATION->commentLike(Ljava/lang/Object;)Z
                move-result v0
                if-nez v0, :original
                return-void
            """, ExternalLabel("original", getInstruction(0)))
        }
        PhotoCommentLikeClickFingerprint.method.hookAfterCommentRead()
        SettingsStatusLoadFingerprint.method.addInstruction(0,
            "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableConfirmInteractions()V")
    }
}
