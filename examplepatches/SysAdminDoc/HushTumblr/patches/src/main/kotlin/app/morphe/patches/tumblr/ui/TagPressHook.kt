/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.tumblr.lookup.hasShape
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.isStatic
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.mutableOf
import app.morphe.patches.tumblr.lookup.only
import app.morphe.patches.tumblr.lookup.requireExtensionHook
import app.morphe.patches.tumblr.lookup.requireShape
import app.morphe.patches.tumblr.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.tumblr.misc.extension.tumblrExtensionPatch
import app.morphe.util.isJumpTarget
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.Opcode

private const val WHAT = "Touch and hold a tag to hide it"
internal const val TAG_PRESS_HOOK = "$EXTENSION_PACKAGE/ui/TagPress;->bind(Landroid/widget/TextView;Ljava/lang/String;)V"

/** Gives each tag under a post to `TagPress` once Tumblr has written it on its chip. */
internal val tagPressHookPatch = bytecodePatch {
    dependsOn(tumblrExtensionPatch)

    execute {
        val hook = resolveTagChip()
        hook.method.addInstructions(hook.index, "invoke-static { v${hook.chip}, v${hook.tag} }, $TAG_PRESS_HOOK")
    }
}

/** The method that builds a tag's chip, the index after it writes the tag, and the registers of both. */
internal class TagChipHook(val method: MutableMethod, val index: Int, val chip: Int, val tag: Int)

/**
 * The tags row builds each chip in one method that takes the [TAG_MODEL] and returns the chip, a
 * text view of Tumblr's own from a pool. One call there writes the tag: the chip's `(String, int)`,
 * the tag and the length it's cut at (Tumblr 47.7.0.108: `PostCardWrappedTags.i`, index 65). Tumblr
 * sets no long press on a chip. Found by reading 47.7.0.108 (2026-12-25).
 */
internal fun BytecodePatchContext.resolveTagChip(): TagChipHook {
    requireExtensionHook(WHAT, TAG_PRESS_HOOK)
    val (builder, write) = classDefBy(WRAPPED_TAGS).methods
        .filter { !it.isStatic() && it.returnType.startsWith("Lcom/tumblr/ui/widget/") && TAG_MODEL in it.parameterTypes.map(CharSequence::toString) }
        .flatMap { method ->
            method.instructionList().withIndex().filter { (_, instruction) ->
                val called = instruction.methodRef()
                instruction.opcode == Opcode.INVOKE_VIRTUAL && called?.definingClass == method.returnType &&
                    called.hasShape(listOf("Ljava/lang/String;", "I"), "V")
            }.map { method to it.index }
        }
        .only(WHAT, "the call that writes a tag on its chip")
    requireShape(WHAT, classDefByOrNull(builder.returnType)?.superclass == "Landroidx/appcompat/widget/AppCompatTextView;",
        "a tag's chip isn't a text view")
    val (chip, tag) = builder.instructionList()[write].namedRegisters()
    requireShape(WHAT, chip <= 15 && tag <= 15, "the added call can't name v$chip and v$tag")
    requireShape(WHAT, !builder.isJumpTarget(write + 1), "something in the chip's builder jumps past the hook")
    return TagChipHook(mutableOf(builder), write + 1, chip, tag)
}
