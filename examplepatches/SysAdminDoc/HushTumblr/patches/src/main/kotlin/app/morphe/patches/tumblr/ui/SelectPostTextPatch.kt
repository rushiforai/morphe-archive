/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tumblr.lookup.isStatic
import app.morphe.patches.tumblr.lookup.mutableOf
import app.morphe.patches.tumblr.lookup.only
import app.morphe.patches.tumblr.lookup.requireExtensionHook
import app.morphe.patches.tumblr.lookup.requireShape
import app.morphe.patches.tumblr.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.tumblr.misc.extension.enableCapability
import app.morphe.patches.tumblr.misc.extension.enableStatus
import app.morphe.patches.tumblr.misc.extension.parameterRegister
import app.morphe.patches.tumblr.misc.extension.requireLocals
import app.morphe.patches.tumblr.misc.extension.requireStatusMethod
import app.morphe.patches.tumblr.misc.extension.tumblrExtensionPatch
import app.morphe.patches.tumblr.misc.settings.EXTENSION_ROOT
import app.morphe.patches.tumblr.misc.settings.settingsPatch
import app.morphe.util.isJumpTarget
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method

private const val PATCH = "Select post text"
internal const val TEXT_TOUCH_HOOK =
    "$EXTENSION_PACKAGE/ui/SelectableText;->touch(Landroid/view/GestureDetector;Landroid/view/View;Landroid/view/MotionEvent;)Z"
internal const val TEXT_LONG_PRESS_HOOK = "$EXTENSION_PACKAGE/ui/SelectableText;->longPress(Landroid/view/MotionEvent;)Z"

internal const val GESTURE_LISTENER = "Landroid/view/GestureDetector\$SimpleOnGestureListener;"
private const val DETECTOR = "Landroid/view/GestureDetector;"
private const val VIEW = "Landroid/view/View;"
private const val EVENT = "Landroid/view/MotionEvent;"
private const val CLICKABLE = "Landroid/text/style/ClickableSpan;"

/** Tumblr's gesture code for a post's parts: its touch handling [touch] and its listener's [longPress]. */
internal class PostTextGestures(val touch: Method, val longPress: Method)

/**
 * Each paragraph of a post is a plain `TextView`, and Tumblr gives it a touch listener of its own:
 * a gesture detector whose listener opens a link on a tap, likes the post on a double tap and on a
 * long press offers to copy the paragraph (on the dashboard) or does nothing (on a blog). Its
 * `onDown` answers true, so the listener takes every touch down and the text's own selection can
 * never start.
 *
 * Two hooks go in first thing. The listener's touch handling (a static method taking the listener,
 * the detector, the view and the event) asks [TEXT_TOUCH_HOOK] about each event, and the hook can
 * keep the rest of a touch that started a selection away from Tumblr and the text. The listener's
 * `onLongPress` asks [TEXT_LONG_PRESS_HOOK], which selects the word under the finger and skips
 * Tumblr's own long press when it did. Links, taps and double taps go through as before.
 *
 * The listener is the one subclass of [GESTURE_LISTENER] that keeps a `ClickableSpan` and a view.
 * In Tumblr 47.7.0.108 it is `lhg$c` and its touch handling is `lhg.a` (2026-12-25).
 */
@Suppress("unused")
val selectPostTextPatch = bytecodePatch(
    name = PATCH,
    description = "Touch and hold a word in a post to select its text, then copy, share or translate it. Links and" +
        " taps work as before. Starts off. Turn it on in Tumblr settings > HushTumblr > Posts.",
    default = true,
) {
    category("Interface")
    dependsOn(settingsPatch, tumblrExtensionPatch)
    compatibleWith(*AppCompatibilities.tumblr())

    execute {
        requireStatusMethod("selectPostText")
        requireStatusMethod("postTextSelection")
        hookPostTextGestures(resolvePostTextGestures())
        enableCapability("postTextSelection")
        enableStatus("selectPostText")
    }
}

internal fun BytecodePatchContext.resolvePostTextGestures(): PostTextGestures {
    requireExtensionHook(PATCH, TEXT_TOUCH_HOOK)
    requireExtensionHook(PATCH, TEXT_LONG_PRESS_HOOK)
    val listeners = mutableListOf<ClassDef>()
    val touches = mutableListOf<Method>()
    classDefForEach { owner ->
        if (owner.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        if (owner.superclass == GESTURE_LISTENER && owner.fields.any { it.type == CLICKABLE } &&
            owner.fields.any { it.type == VIEW } && owner.methods.any { it.isLongPress() }
        ) {
            listeners += owner
        }
        owner.methods.filterTo(touches) { method ->
            method.isStatic() && method.returnType == "Z" && method.parameterTypes.size == 4 &&
                method.parameterTypes.drop(1).map(CharSequence::toString) == listOf(DETECTOR, VIEW, EVENT)
        }
    }
    val listener = listeners.only(PATCH, "the gesture listener behind a post's text")
    val touch = touches.filter { it.parameterTypes.first().toString() == listener.type }
        .only(PATCH, "the touch handling of a post's text")
    val longPress = listener.methods.filter { it.isLongPress() }.only(PATCH, "the long press of a post's text")
    return PostTextGestures(touch, longPress)
}

private fun Method.isLongPress(): Boolean =
    name == "onLongPress" && returnType == "V" && parameterTypes.map(CharSequence::toString) == listOf(EVENT)

/** Puts both hooks in, after checking both methods can take them, so a refusal leaves neither half in. */
internal fun BytecodePatchContext.hookPostTextGestures(found: PostTextGestures) {
    val touch = mutableOf(found.touch)
    val longPress = mutableOf(found.longPress)
    for (method in listOf(touch, longPress)) {
        requireShape(PATCH, method.implementation != null && !method.isJumpTarget(0), "Tumblr's code jumps back to the start of ${method.name}")
        method.requireLocals(PATCH, 1)
    }
    touch.answerFirst(
        "invoke-static { ${touch.parameterRegister(1)}, ${touch.parameterRegister(2)}, ${touch.parameterRegister(3)} }, $TEXT_TOUCH_HOOK",
        "return v0",
    )
    longPress.answerFirst("invoke-static { ${longPress.parameterRegister(0)} }, $TEXT_LONG_PRESS_HOOK", "return-void")
}

/** Calls [hook] first thing and returns with [returnSmali] when it answers true; on false Tumblr's code runs as it was. */
private fun MutableMethod.answerFirst(hook: String, returnSmali: String) {
    addInstructions(
        0,
        """
            $hook
            move-result v0
            if-eqz v0, :hush_tumblr
            $returnSmali
        """,
        ExternalLabel("hush_tumblr", getInstruction(0)),
    )
}
