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
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.pinedrama.shared.requireLocals
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import app.morphe.util.addInstructionsWithLabels
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method

private const val MOTION_EVENT = "Landroid/view/MotionEvent;"
internal const val EDGE_SPEEDUP = "Lcom/ss/android/ugc/aweme/feed/longvideo/edgespeedup/EdgeSpeedupAssem;"
internal const val FEED_PAGE_PARAMS = "Lcom/ss/android/ugc/aweme/feed/model/BaseFeedPageParams;"
internal const val LANDSCAPE_CELL = "Lcom/ss/android/ugc/aweme/feed/landscape/LandscapeVideoViewCell;"

/** Whether the method is the coordinate callback: a public final one taking two floats. */
internal fun Method.isCoordinateCallback() =
    returnType == "V" &&
        parameterTypes.map(CharSequence::toString) == listOf("F", "F") &&
        accessFlags == (AccessFlags.PUBLIC.value or AccessFlags.FINAL.value)

/** Whether the class is one of the feed's coordinate listeners: it carries the feed's page params. */
internal fun ClassDef.holdsFeedPageParams() = fields.any { it.type == FEED_PAGE_PARAMS }

/**
 * The feed's two coordinate long-press listeners, found by what they are (`LX/0HNU` and
 * `LX/0HNV` on PineDrama 48.0.4). Both carry a `BaseFeedPageParams`, which kept its name, both
 * implement the same one-method interface, and that method takes the two floats. One of them
 * holds a Context and the other an int, which is the ordinary cell against the adapter's; the
 * patch hooks both the same way so it does not need to tell them apart.
 */
internal object CoordinateLongPressCallbackFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("F", "F"),
)

internal fun BytecodePatchContext.coordinateLongPressCallbacks(): List<MutableMethod> {
    val matches = CoordinateLongPressCallbackFingerprint.matchAllOrNull().orEmpty().filter { match ->
        match.originalClassDef.holdsFeedPageParams()
    }
    if (matches.size != 2) {
        throw PatchException(
            "Long-press controls: expected two feed coordinate listeners holding a " +
                "BaseFeedPageParams and one (float, float) callback, found ${matches.size}.",
        )
    }
    val shared = matches[0].originalClassDef.interfaces.toSet() intersect matches[1].originalClassDef.interfaces.toSet()
    val declaresCallback = shared.singleOrNull()?.let { type ->
        classDefByOrNull(type)?.methods?.singleOrNull { method ->
            method.returnType == "V" &&
                method.parameterTypes.map(CharSequence::toString) == listOf("F", "F")
        }
    } != null
    if (!declaresCallback) {
        throw PatchException(
            "Long-press controls: the two feed coordinate listeners no longer share one " +
                "interface declaring the (float, float) callback; they share $shared.",
        )
    }
    return matches.map { it.method }
}

internal fun MutableMethod.hookCoordinateLongPress() {
    if (!isCoordinateCallback()) throw PatchException("Long-press controls: unexpected native coordinate callback signature.")
    requireLocals("Long-press controls", 1)
    if (implementation!!.registerCount > 16) {
        throw PatchException("Long-press controls: native coordinates no longer fit the gesture hook.")
    }
    // The listener's timer supplies the local DOWN x in p1. Native p2 (y) and the body survive.
    addInstructionsWithLabels(0, """
        invoke-static { p1 }, $GESTURE_ACTIONS->onLongPress(F)Z
        move-result v0
        if-eqz v0, :native_coordinate_action
        return-void
    """, ExternalLabel("native_coordinate_action", getInstruction(0)))
}

/**
 * EdgeSpeedupAssem keeps its name and its eligibility check does not (`fk0` on PineDrama 48.0.4).
 * It is the class's only public final method taking two floats and answering a boolean, and the
 * custom clause holds it to being the only one, so a second arriving is a failure to read rather
 * than a coin toss.
 */
internal object EdgeSpeedupEligibilityFingerprint : Fingerprint(
    definingClass = EDGE_SPEEDUP,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("F", "F"),
    returnType = "Z",
    custom = { _, classDef -> classDef.methods.count { it.isEdgeSpeedupEligibility() } == 1 },
)

/** Whether the method is the edge-speedup eligibility check: public final, two floats, boolean. */
internal fun Method.isEdgeSpeedupEligibility() =
    returnType == "Z" &&
        parameterTypes.map(CharSequence::toString) == listOf("F", "F") &&
        accessFlags == (AccessFlags.PUBLIC.value or AccessFlags.FINAL.value)

internal fun MutableMethod.preserveConfiguredLongPressFromEdgeSpeedup() {
    if (definingClass != EDGE_SPEEDUP || !isEdgeSpeedupEligibility()) {
        throw PatchException("Long-press controls: unexpected native edge-speedup eligibility signature.")
    }
    requireLocals("Long-press controls", 1)
    if (implementation!!.registerCount > 16) {
        throw PatchException("Long-press controls: edge-speedup coordinates no longer fit the gesture hook.")
    }
    // The check gets the local DOWN x in p1. False stops its earlier 300 ms speedup timer.
    addInstructionsWithLabels(0, """
        invoke-static { p1 }, $GESTURE_ACTIONS->allowNativeEdgeSpeedup(F)Z
        move-result v0
        if-nez v0, :native_edge_speedup
        return v0
    """, ExternalLabel("native_edge_speedup", getInstruction(0)))
}

/**
 * The feed's gesture listener (`LX/0HT2` on PineDrama 48.0.4), which VideoViewCell and the
 * cell's gradual component install. Its class name is obfuscated, so it is found by shape: the
 * OnGestureListener whose `onDoubleTap` hands the event to the real-named
 * `handleDoubleClick(MotionEvent)`. The landscape cell's listener reaches handleDoubleClick too,
 * so it's told apart by the LandscapeVideoViewCell it holds.
 */
internal object FeedLongPressFingerprint : Fingerprint(
    classFingerprint = Fingerprint(
        name = "onDoubleTap",
        parameters = listOf(MOTION_EVENT),
        returnType = "Z",
        filters = listOf(
            methodCall(
                name = "handleDoubleClick",
                parameters = listOf(MOTION_EVENT),
                returnType = "V",
            ),
        ),
        custom = { _, classDef -> classDef.fields.none { it.type == LANDSCAPE_CELL } },
    ),
    name = "onLongPress",
    parameters = listOf(MOTION_EVENT),
    returnType = "V",
)

/**
 * Runs before PineDrama's own long press handling, the hold to speed up among it. When the
 * setting asks for something else the gesture is swallowed here, so PineDrama only ever sees a
 * long press when the setting is left on PineDrama's own action.
 */
@Suppress("unused")
val longPressPatch = bytecodePatch(
    name = "Long-press controls",
    description = "Lets a long press on a video like it, open the comments, copy the link, save " +
        "the sound or the frame on screen, or set a sleep timer, and can jump back or forward from " +
        "the edges of the video. Starts off. Pick an action in HushPine settings > Feed screen.",
) {
    category("Interaction")
    compatibleWith(*AppCompatibilities.pineDrama())
    // Double-tap controls registers the comment buttons, the hearts and the playing position the
    // actions and the edge seek read.
    dependsOn(settingsPatch, sharedExtensionPatch, doubleTapPatch)

    execute {
        EdgeSpeedupEligibilityFingerprint.method.preserveConfiguredLongPressFromEdgeSpeedup()
        coordinateLongPressCallbacks().forEach(MutableMethod::hookCoordinateLongPress)

        FeedLongPressFingerprint.method.apply {
            // v0 is scratch; the check keeps it a local rather than a parameter register.
            requireLocals("Long-press controls", 1)
            addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p1 .. p1 }, $GESTURE_ACTIONS->onLongPress($MOTION_EVENT)Z
                    move-result v0
                    if-eqz v0, :original
                    return-void
                """,
                ExternalLabel("original", getInstruction(0)),
            )
        }

        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableLongPress()V",
        )
    }
}
