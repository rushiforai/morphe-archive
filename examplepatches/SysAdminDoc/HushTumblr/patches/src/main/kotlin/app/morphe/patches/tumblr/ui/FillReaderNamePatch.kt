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
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tumblr.lookup.appClassesWithString
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.isStatic
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.mutableOf
import app.morphe.patches.tumblr.lookup.only
import app.morphe.patches.tumblr.lookup.requireExtensionHook
import app.morphe.patches.tumblr.lookup.requireShape
import app.morphe.patches.tumblr.lookup.strings
import app.morphe.patches.tumblr.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.tumblr.misc.extension.enableCapability
import app.morphe.patches.tumblr.misc.extension.enableStatus
import app.morphe.patches.tumblr.misc.extension.parameterRegisterNumber
import app.morphe.patches.tumblr.misc.extension.requireParameterIntact
import app.morphe.patches.tumblr.misc.extension.requireStatusMethod
import app.morphe.patches.tumblr.misc.extension.tumblrExtensionPatch
import app.morphe.patches.tumblr.misc.settings.settingsPatch
import app.morphe.patches.tumblr.timeline.TEXT_BLOCK
import app.morphe.util.isJumpTarget
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val PATCH = "Fill in Y/N"
private const val READER_NAME = "$EXTENSION_PACKAGE/ui/ReaderName;"
private const val FACTORY = "Landroid/text/Spannable\$Factory;"
private const val SPANNABLE = "Landroid/text/Spannable;"

internal const val READER_NAME_HOOK = "$READER_NAME->factory(${FACTORY}Ljava/lang/Object;)$FACTORY"

/** Where a paragraph's text is made: the hook goes at [at], with the factory in [factory] and the block in [block]. */
internal class ReaderNameSite(val method: MutableMethod, val at: Int, val factory: Int, val block: Int)

/**
 * Shows a name you set in place of Y/N in reader-insert fics.
 *
 * The class that draws a post's paragraphs and measures them ahead of time (the one with the method
 * that loads [COLOR_FAILURE], see Plain post text) makes each paragraph's text in one method of its
 * own, from the paragraph's `TextBlock`: it gets the platform's `Spannable.Factory` and has it make
 * the text of the block's string. Both drawing and measuring go through it. The factory goes through
 * `ReaderName.factory` with the block as soon as it's got, so the text made is filled in, and the
 * formats Tumblr puts on it after are moved to match. The post itself isn't changed.
 *
 * In Tumblr 47.7.0.108 the class is `zim` and the method `m` (2026-12-25).
 */
@Suppress("unused")
val fillReaderNamePatch = bytecodePatch(
    name = PATCH,
    description = "Shows Y/N, y/n and (Y/N) in post text as a name you set, for reader-insert fics. What you copy," +
        " reblog or edit keeps Y/N. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface.",
    default = true,
) {
    category("Appearance")
    dependsOn(settingsPatch, tumblrExtensionPatch)
    compatibleWith(*AppCompatibilities.tumblr())

    execute {
        requireStatusMethod("fillReaderName")
        requireStatusMethod("readerNameText")
        val site = resolveReaderNameSite()
        site.method.addInstructions(
            site.at,
            """
                invoke-static { v${site.factory}, v${site.block} }, $READER_NAME_HOOK
                move-result-object v${site.factory}
            """,
        )
        enableCapability("readerNameText")
        enableStatus("fillReaderName")
    }
}

/** Finds where a paragraph's text is made and checks it before any edit. */
internal fun BytecodePatchContext.resolveReaderNameSite(): ReaderNameSite {
    requireExtensionHook(PATCH, READER_NAME_HOOK)
    val formatter = appClassesWithString(COLOR_FAILURE).flatMap { it.methods }.filter { COLOR_FAILURE in it.strings() }
        .only(PATCH, "the method that puts formats on post text")
    val maker = classDefBy(formatter.definingClass).methods.filter {
        !it.isStatic() && it.returnType == SPANNABLE && it.parameterTypes.map(Any::toString) == listOf(TEXT_BLOCK)
    }.only(PATCH, "the method that makes a paragraph's text")
    val steps = maker.instructionList()
    val gets = steps.indices.filter {
        steps[it].opcode == Opcode.INVOKE_STATIC && steps[it].methodRef()?.let { ref ->
            ref.definingClass == FACTORY && ref.name == "getInstance" && ref.parameterTypes.isEmpty()
        } == true
    }
    requireShape(PATCH, gets.size == 1, "a paragraph's text gets the factory ${gets.size} times instead of once")
    val landed = steps.getOrNull(gets.single() + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT } as? OneRegisterInstruction
    requireShape(PATCH, landed != null, "a paragraph's text doesn't keep the factory it gets")
    val factory = landed!!.registerA
    val at = gets.single() + 2
    val makes = steps.indices.filter {
        it >= at && steps[it].opcode == Opcode.INVOKE_VIRTUAL && steps[it].methodRef()?.let { ref ->
            ref.definingClass == FACTORY && ref.name == "newSpannable"
        } == true
    }
    requireShape(PATCH, makes.size == 1 && steps[makes.single()].namedRegisters().firstOrNull() == factory,
        "a paragraph's text isn't made by the factory it gets")
    val block = maker.parameterRegisterNumber(0)
    maker.requireParameterIntact("$PATCH: the paragraph's block", 0, listOf(at))
    requireShape(PATCH, factory != block && factory < 16 && block < 16 && !maker.isJumpTarget(at),
        "a paragraph's text can't take the hook after it gets the factory")
    return ReaderNameSite(mutableOf(maker), at, factory, block)
}
