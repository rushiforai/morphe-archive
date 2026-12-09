/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 */
package app.morphe.patches.pinedrama.interaction.gesture

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.pinedrama.interaction.blockauthor.PlayerProgressAidFingerprint
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.pinedrama.shared.requireLocals
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import app.morphe.util.addInstructions
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val GESTURE_ACTIONS = "Lapp/morphe/extension/pinedrama/interaction/GestureActions;"
private const val FEED_SEEK = "Lapp/morphe/extension/pinedrama/interaction/FeedSeek;"
internal const val VIDEO_COMMENT_ASSEM = "Lcom/ss/android/ugc/aweme/feed/assem/videocomment/VideoCommentAssem;"
internal const val VIDEO_DIGG_ASSEM = "Lcom/ss/android/ugc/aweme/feed/assem/digg/VideoDiggAssem;"

/**
 * Every place a double tap on a video turns into a like. The names are real on PineDrama 48.0.4
 * as they are on TikTok.
 *
 * Guarding one of them is not enough. `BaseListFragmentPanel` is reached through an interface
 * (`LX/0HWB` on 48.0.4) from the gesture detector, but the modern feed panel never goes through
 * it: its detector (`LX/0HrO` on 48.0.4) holds the digg component and calls
 * `DiggPanelComponent.handleDoubleClick` directly, so the like happened whatever the setting said.
 * The landscape player carries a third implementation of the same gesture, and its newer cell a
 * fourth that answers whether it took the tap ([LandscapeDiggDoubleTapFingerprint]).
 */
internal val doubleTapRouteMethods = listOf(
    // The legacy feed panel, reached through the detector's interface.
    "Lcom/ss/android/ugc/aweme/feed/panel/BaseListFragmentPanel;" to "handleDoubleClick",
    // The modern feed panel. Its gesture listener calls this directly, and it is where the
    // legacy panel ends up too, so this one covers the ordinary feed on its own.
    "Lcom/ss/android/ugc/feed/platform/panel/digg/DiggPanelComponent;" to "handleDoubleClick",
    // The landscape player, which builds its own click_double_like event.
    "Lcom/ss/android/ugc/aweme/feed/landscape/LandscapeFragmentPanel;" to "handleDoubleClick",
)

internal fun doubleTapRoute(owner: String, method: String) = Fingerprint(
    definingClass = owner, name = method,
    parameters = listOf("Landroid/view/MotionEvent;"), returnType = "V",
)

internal const val LANDSCAPE_DIGG_COMPONENT =
    "Lcom/ss/android/ugc/aweme/feed/landscape/cell/assem/digg/LandscapeFeedDiggComponent;"

/**
 * The newer landscape cell's own like. Its gesture listener (`LX/0Haj` on 48.0.4) hands this a
 * copy of the tap's event, and it likes the video itself and answers true, never going through a
 * handleDoubleClick. The copy keeps the event's times, so a tap one of the routes above already
 * answered gets the same answer here.
 */
internal object LandscapeDiggDoubleTapFingerprint : Fingerprint(
    definingClass = LANDSCAPE_DIGG_COMPONENT, name = "onDoubleTap",
    parameters = listOf("Landroid/view/MotionEvent;"), returnType = "Z",
)

private const val VIEW_CONFIGURATION = "Landroid/view/ViewConfiguration;"

/**
 * The feed panel's tap timer, BaseListFragmentPanel's touch listener (#239). As a tap lifts it
 * posts the panel's pause-or-play message for `getDoubleTapTimeout()` later, and as the next
 * touch lands it asks the same timeout whether that touch is a double tap's second. The class is
 * obfuscated (`LX/0HbM` on 48.0.4), and its log line about not posting the tap names it.
 */
internal object FeedTapTimerFingerprint : Fingerprint(
    name = "onTouch",
    returnType = "Z",
    parameters = listOf("Landroid/view/View;", "Landroid/view/MotionEvent;"),
    strings = listOf("handler do not sendMessage MSG_TAG, shouldInterceptClick = "),
    filters = listOf(
        methodCall(definingClass = VIEW_CONFIGURATION, name = "getDoubleTapTimeout", returnType = "I"),
    ),
)

/** The indexes of the move-results that take each `getDoubleTapTimeout()` answer in this method. */
internal fun Method.doubleTapTimeoutReads(): List<Int> {
    val instructions = implementation?.instructions?.toList() ?: return emptyList()
    return instructions.indices.filter { index ->
        instructions[index].opcode == Opcode.INVOKE_STATIC &&
            instructions[index].getReference<MethodReference>()?.let {
                it.definingClass == VIEW_CONFIGURATION && it.name == "getDoubleTapTimeout"
            } == true &&
            instructions.getOrNull(index + 1)?.opcode == Opcode.MOVE_RESULT
    }.map { it + 1 }
}

/** The comment button's assem creating its view: the button a gesture set to comments presses. */
internal object CommentViewFingerprint : Fingerprint(
    definingClass = VIDEO_COMMENT_ASSEM, name = "onViewCreated",
    parameters = listOf("Landroid/view/View;"), returnType = "V",
)

/**
 * The comment assem's bind with the cell's item params (`LLLLLILLIL` on 48.0.4). This generic
 * callback is erased to Object in DEX.
 */
internal object CommentBindFingerprint : Fingerprint(
    definingClass = VIDEO_COMMENT_ASSEM,
    parameters = listOf("Ljava/lang/Object;"), returnType = "V",
)

/** The heart's assem creating its view: the heart Like or unlike the video presses. */
internal object LikeViewFingerprint : Fingerprint(
    definingClass = VIDEO_DIGG_ASSEM, name = "onViewCreated",
    parameters = listOf("Landroid/view/View;"), returnType = "V",
)

/**
 * The feed's comment and heart buttons, registered as each cell makes them, with the post each
 * comment button is bound to. Double-tap controls presses them, and Confirm feed interactions
 * names the post a Follow or heart was tapped on with them, since PineDrama's playing post isn't
 * tracked. It has no row of its own, so either patch can bring it without the other.
 */
internal val feedButtonsPatch = bytecodePatch {
    dependsOn(sharedExtensionPatch)
    execute {
        CommentViewFingerprint.method.addInstruction(0,
            "invoke-static/range { p0 .. p1 }, $GESTURE_ACTIONS->registerCommentView(Ljava/lang/Object;Landroid/view/View;)V")
        CommentBindFingerprint.method.addInstruction(0,
            "invoke-static/range { p0 .. p1 }, $GESTURE_ACTIONS->bindCommentView(Ljava/lang/Object;Ljava/lang/Object;)V")
        LikeViewFingerprint.method.addInstruction(0,
            "invoke-static/range { p0 .. p1 }, $GESTURE_ACTIONS->registerLikeView(Ljava/lang/Object;Landroid/view/View;)V")
    }
}

@Suppress("unused")
val doubleTapPatch = bytecodePatch(
    name = "Double-tap controls",
    description = "Lets a double tap on a video do nothing, open its comments, copy the link, save " +
        "the sound or the frame on screen, or set a sleep timer instead of liking it, so you don't " +
        "like videos by accident. Each corner of the video can get its own action too. Starts off. " +
        "Pick an action in HushPine settings > Feed screen.",
) {
    category("Interaction")
    compatibleWith(*AppCompatibilities.pineDrama())
    dependsOn(settingsPatch, sharedExtensionPatch, feedButtonsPatch)
    execute {
        doubleTapRouteMethods.forEach { (owner, name) ->
            doubleTapRoute(owner, name).method.apply {
                requireLocals("Double tap", 1)
                // The tap's event, the last register as the only parameter: it tells the extension
                // a tap a second guard sees again from a new one.
                val event = implementation!!.registerCount - 1
                addInstructionsWithLabels(0, """
                    invoke-static/range { v$event .. v$event }, $GESTURE_ACTIONS->onDoubleTap(Landroid/view/MotionEvent;)Z
                    move-result v0
                    if-eqz v0, :original
                    return-void
                """, ExternalLabel("original", getInstruction(0)))
            }
        }
        // The landscape cell's own like answers whether it took the tap, so a tap HushPine took
        // is answered as taken.
        LandscapeDiggDoubleTapFingerprint.method.apply {
            requireLocals("Double tap", 1)
            val event = implementation!!.registerCount - 1
            addInstructionsWithLabels(0, """
                invoke-static/range { v$event .. v$event }, $GESTURE_ACTIONS->onDoubleTap(Landroid/view/MotionEvent;)Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x1
                return v0
            """, ExternalLabel("original", getInstruction(0)))
        }
        // A tap acts as it lifts while every double tap does nothing (#239).
        FeedTapTimerFingerprint.method.apply {
            val reads = doubleTapTimeoutReads()
            if (reads.isEmpty()) throw PatchException("Double tap: the feed's tap timer no longer reads the double tap timeout")
            reads.asReversed().forEach { index ->
                val register = getInstruction<OneRegisterInstruction>(index).registerA
                addInstructions(index + 1, """
                    invoke-static/range { v$register .. v$register }, $GESTURE_ACTIONS->feedDoubleTapTimeout(I)I
                    move-result v$register
                """)
            }
        }
        // The playing video's position, for the frame a save names and the edge seek.
        PlayerProgressAidFingerprint.method.addInstruction(0,
            "invoke-static/range { p0 .. p5 }, $FEED_SEEK->recordProgress(Ljava/lang/Object;Ljava/lang/String;JJ)V")
        SettingsStatusLoadFingerprint.method.addInstruction(0,
            "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableDoubleTap()V")
    }
}
