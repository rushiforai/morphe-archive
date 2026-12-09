/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.interaction.gesture

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import app.morphe.util.addInstructions
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val SWIPE_TOUCH = "(Ljava/lang/Object;Landroid/view/MotionEvent;)V"

/** The one class that declares setPagingMainValve: the feed-to-profile pager's base. */
internal val onPagerBase: (Method, ClassDef) -> Boolean =
    { _, classDef -> classDef.methods.any { it.name == "setPagingMainValve" } }

/**
 * PineDrama's feed-to-profile pager, the one a left swipe on a video slides to the creator's
 * profile. Its base class is the only one that declares setPagingMainValve (`LX/0Xe0` on
 * 48.0.4), and every paging decision asks its private getIsPageEnabled: the dispatch, the
 * intercept and the pager's own onTouchEvent, each only while the valve is set
 * (SwipeLeftAnchorsTest).
 */
internal object MainPagerPageEnabledFingerprint : Fingerprint(
    classFingerprint = MainPagerDispatchFingerprint,
    name = "getIsPageEnabled",
    returnType = "Z",
    parameters = listOf(),
    custom = onPagerBase,
)

/** The base's dispatch, which sees every event first, before anything asks whether it may page. */
internal object MainPagerDispatchFingerprint : Fingerprint(
    name = "dispatchTouchEvent",
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;"),
    filters = listOf(methodCall(name = "getIsPageEnabled", returnType = "Z", parameters = listOf())),
    custom = onPagerBase,
)

/**
 * The base's intercept. It is offered each event of a gesture until the pager takes the gesture
 * or a child claims it.
 */
internal object MainPagerInterceptFingerprint : Fingerprint(
    name = "onInterceptTouchEvent",
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;"),
    filters = listOf(methodCall(name = "getIsPageEnabled", returnType = "Z", parameters = listOf())),
    custom = onPagerBase,
)

/**
 * The base's onTouchEvent, which gets the rest of a gesture once the pager has taken it. With
 * paging held, the intercept still takes a clearly leftward swipe and hands the rest here, so the
 * intercept and this together see every event of a swipe no child claimed.
 */
internal object MainPagerTouchFingerprint : Fingerprint(
    name = "onTouchEvent",
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;"),
    filters = listOf(methodCall(name = "getIsPageEnabled", returnType = "Z", parameters = listOf())),
    custom = onPagerBase,
)

/**
 * Where getIsPageEnabled hands back its answer. Each return names v0 and no branch lands on one,
 * so a call placed before it runs on every path to it (SwipeLeftAnchorsTest holds both).
 */
internal fun Method.pageEnabledReturns(): List<Int> {
    val instructions = implementation?.instructions?.toList() ?: return emptyList()
    return instructions.withIndex().filter { (_, instruction) -> instruction.opcode == Opcode.RETURN }
        .map { (index, instruction) ->
            if ((instruction as OneRegisterInstruction).registerA != 0) {
                throw PatchException("Swipe left: getIsPageEnabled returns a register other than v0 at $index.")
            }
            index
        }
}

@Suppress("unused")
val swipeLeftPatch = bytecodePatch(
    name = "Swipe-left controls",
    description = "Lets a left swipe on a video open its comments or do nothing, instead of " +
        "opening the creator's profile. Starts off. Pick an action in HushPine settings > Feed " +
        "screen.",
) {
    category("Interaction")
    compatibleWith(*AppCompatibilities.pineDrama())
    // Double-tap controls registers the comment buttons that "Open comments" presses.
    dependsOn(settingsPatch, sharedExtensionPatch, doubleTapPatch)
    execute {
        // PineDrama's own answer, at each return: the extension keeps a no and may turn a yes
        // into a no.
        MainPagerPageEnabledFingerprint.method.apply {
            val returns = pageEnabledReturns()
            if (returns.isEmpty()) throw PatchException("Swipe left: getIsPageEnabled has no return to hook.")
            returns.sortedDescending().forEach { index ->
                addInstructions(index, """
                    invoke-static { p0, v0 }, $GESTURE_ACTIONS->pagingEnabled(Ljava/lang/Object;Z)Z
                    move-result v0
                """)
            }
        }
        MainPagerDispatchFingerprint.method.addInstruction(0,
            "invoke-static/range { p0 .. p1 }, $GESTURE_ACTIONS->onMainPagerDispatch$SWIPE_TOUCH")
        MainPagerInterceptFingerprint.method.addInstruction(0,
            "invoke-static/range { p0 .. p1 }, $GESTURE_ACTIONS->onMainPagerTouch$SWIPE_TOUCH")
        MainPagerTouchFingerprint.method.addInstruction(0,
            "invoke-static/range { p0 .. p1 }, $GESTURE_ACTIONS->onMainPagerOwnTouch$SWIPE_TOUCH")
        SettingsStatusLoadFingerprint.method.addInstruction(0,
            "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableSwipeLeft()V")
    }
}
