/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tumblr.lookup.appClassesWithString
import app.morphe.patches.tumblr.lookup.fieldRef
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.mutableOf
import app.morphe.patches.tumblr.lookup.only
import app.morphe.patches.tumblr.lookup.requireExtensionHook
import app.morphe.patches.tumblr.lookup.requireShape
import app.morphe.patches.tumblr.lookup.stringRef
import app.morphe.patches.tumblr.lookup.strings
import app.morphe.patches.tumblr.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.tumblr.misc.extension.enableCapability
import app.morphe.patches.tumblr.misc.extension.enableStatus
import app.morphe.patches.tumblr.misc.extension.requireStatusMethod
import app.morphe.patches.tumblr.misc.extension.tumblrExtensionPatch
import app.morphe.patches.tumblr.misc.settings.settingsPatch
import app.morphe.util.isJumpTarget
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val PATCH = "Open replies without the keyboard"
internal const val REPLY_FOCUS_HOOK = "$EXTENSION_PACKAGE/ui/ReplyKeyboard;->focus(I)Z"

/** How the name ends that a notes screen's arguments keep "start in the reply box" under. */
internal const val REPLY_FOCUS_KEY = ".autofocus_reply_field"

private const val TEXT_TYPE = "Ljava/lang/String;"

/** Where a notes screen's arguments take the reply box flag: the hook goes in at [put], on the flag in [flag]. */
internal class ReplyFocus(val method: Method, val put: Int, val flag: Int)

/**
 * A post's notes open through one arguments builder, which keeps whether the screen should start
 * with the cursor in the reply box and hands that to the screen under a name ending in
 * [REPLY_FOCUS_KEY]. The comment button sets it, and the screen then opens with the keyboard over
 * the replies. The flag goes through the extension right before it's put with the arguments, and
 * the extension answers no when its switch is on, so the replies open with the keyboard down. Both
 * the notes screen and a community post's notes read the same name.
 *
 * The builder is the one class that makes that name, in its static initializer, and keeps it in a
 * field of its own. The flag is the builder's boolean read right after that field and passed with
 * it. In Tumblr 47.7.0.108 the builder is `uog`, the name is in `P` and the flag `m` is put in `h`
 * (2026-12-25).
 */
@Suppress("unused")
val openRepliesWithoutKeyboardPatch = bytecodePatch(
    name = PATCH,
    description = "Opens a post's replies with the keyboard down, so you can read them first. Starts off. Turn it on in Tumblr" +
        " settings > HushTumblr > Posts.",
    default = true,
) {
    category("Navigation")
    dependsOn(settingsPatch, tumblrExtensionPatch)
    compatibleWith(*AppCompatibilities.tumblr())

    execute {
        requireStatusMethod("noReplyKeyboard")
        requireStatusMethod("replyKeyboard")
        hookReplyFocus(resolveReplyFocus())
        enableCapability("replyKeyboard")
        enableStatus("noReplyKeyboard")
    }
}

internal fun BytecodePatchContext.resolveReplyFocus(): ReplyFocus {
    requireExtensionHook(PATCH, REPLY_FOCUS_HOOK)
    val owner = appClassesWithString(REPLY_FOCUS_KEY).only(PATCH, "the notes screen's arguments")
    val start = owner.methods.filter { it.name == "<clinit>" && REPLY_FOCUS_KEY in it.strings() }
        .only(PATCH, "where the notes screen's argument names are made").instructionList()
    val named = start.indexOfFirst { it.stringRef() == REPLY_FOCUS_KEY }
    val stored = (named + 1 until start.size).firstOrNull { start[it].stringRef() != null || start[it].opcode == Opcode.SPUT_OBJECT }
    val key = stored?.let { start[it] }?.takeIf { it.opcode == Opcode.SPUT_OBJECT }?.fieldRef()
        ?.takeIf { it.definingClass == owner.type && it.type == TEXT_TYPE }
    requireShape(PATCH, key != null, "the reply box's argument name isn't kept in a field of its own")

    val found = mutableListOf<Pair<Method, Int>>()
    owner.methods.forEach { method ->
        val body = method.instructionList()
        for (at in 0 until body.size - 2) {
            val name = body[at].takeIf { it.opcode == Opcode.SGET_OBJECT } as? OneRegisterInstruction ?: continue
            if (body[at].fieldRef()?.let { it.definingClass == owner.type && it.name == key!!.name } != true) continue
            val flag = body[at + 1].takeIf { it.opcode == Opcode.IGET_BOOLEAN } as? OneRegisterInstruction ?: continue
            if (body[at + 1].fieldRef()?.definingClass != owner.type) continue
            val call = body[at + 2].methodRef() ?: continue
            if (call.parameterTypes.map(CharSequence::toString) != listOf(TEXT_TYPE, "Z")) continue
            val passed = body[at + 2].namedRegisters()
            if (passed.size != 3 || passed[1] != name.registerA || passed[2] != flag.registerA) continue
            found += method to at
        }
    }
    val (method, at) = found.only(PATCH, "where a notes screen is told to start in the reply box")
    val flag = (method.instructionList()[at + 1] as OneRegisterInstruction).registerA
    requireShape(PATCH, !method.isJumpTarget(at + 2), "something jumps past the reply box flag on its way to the notes screen")
    return ReplyFocus(method, at + 2, flag)
}

/** Hands the flag to [REPLY_FOCUS_HOOK] right before it's put with the arguments, and puts the hook's answer in its place. */
internal fun BytecodePatchContext.hookReplyFocus(found: ReplyFocus) {
    mutableOf(found.method).addInstructions(
        found.put,
        "invoke-static/range { v${found.flag} .. v${found.flag} }, $REPLY_FOCUS_HOOK\n" +
            "move-result v${found.flag}",
    )
}
