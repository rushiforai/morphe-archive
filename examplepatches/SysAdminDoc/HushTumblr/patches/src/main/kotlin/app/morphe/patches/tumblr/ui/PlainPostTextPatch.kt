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
import app.morphe.patches.tumblr.lookup.hasShape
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
import app.morphe.patches.tumblr.misc.extension.parameterRegister
import app.morphe.patches.tumblr.misc.extension.requireStatusMethod
import app.morphe.patches.tumblr.misc.extension.tumblrExtensionPatch
import app.morphe.patches.tumblr.misc.settings.settingsPatch
import app.morphe.util.isJumpTarget
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val PATCH = "Plain post text"
private const val PLAIN_POST_TEXT = "$EXTENSION_PACKAGE/ui/PlainPostText;"
private const val LIST = "Ljava/util/List;"
private const val TYPEFACE = "Landroid/graphics/Typeface;"
private const val CONTEXT = "Landroid/content/Context;"

internal const val POST_FONT_HOOK = "$PLAIN_POST_TEXT->font(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"
internal const val POST_FORMATS_HOOK = "$PLAIN_POST_TEXT->formats($LIST)$LIST"

/** What Tumblr logs when a color in a post can't be read. Only the method that puts formats on post text has it. */
internal const val COLOR_FAILURE = "Failed to parse color from "

/** The format that colors words. A model of Tumblr's API, so its name is kept. */
internal const val COLOR_FORMAT = "Lcom/tumblr/rumblr/model/post/blocks/format/ColorFormat;"

/** Tumblr's fonts are an enum in this package. The enum's own name is R8's. */
private const val FONTS = "Lcom/tumblr/font/"

/** The constants the extension tells apart, by the names their enums give them. */
private const val PLAIN_FONT = "FAVORIT"
private const val CODE_STYLE = "CODE"

/**
 * Where Tumblr gets a paragraph's font: the hook goes at [at], after the paragraph's [style]
 * answers its [font] and before a typeface is made of it. [type] is the font enum.
 */
internal class PostFontSite(val method: MutableMethod, val at: Int, val style: Int, val font: Int, val type: String)

/** The method that puts a paragraph's formats on its text, which takes them as declared parameter [formats]. */
internal class PostTextPlan(val formatter: MutableMethod, val formats: Int, val fonts: List<PostFontSite>)

/**
 * Draws post text in Tumblr's own font and color, whatever its author picked.
 *
 * One class draws a post's paragraphs and measures them ahead of time. It has the only method that
 * loads [COLOR_FAILURE], which walks a paragraph's formats and puts each on its text: that method's
 * list goes through `PlainPostText.formats` first thing. The two methods that draw and measure a
 * paragraph each ask its style for its font and make a typeface of it at once, and the font goes
 * through `PlainPostText.font` in between, with the style, since code keeps its font.
 *
 * In Tumblr 47.7.0.108 the class is `zim` with `a` for the formats and `e` and `j` for the fonts,
 * the style enum is `kzm` and the font enum `font.a` (2026-12-25). The post editor and the small
 * previews on the activity screen draw their text elsewhere and keep the author's picks.
 */
@Suppress("unused")
val plainPostTextPatch = bytecodePatch(
    name = PATCH,
    description = "Shows the text of every post in Tumblr's own font and color, or in App font's when that's on," +
        " instead of the ones its author picked. Sizes, bold, links and code stay as they are. Starts off. Turn it on" +
        " in Tumblr settings > HushTumblr > Interface.",
    default = true,
) {
    category("Appearance")
    dependsOn(settingsPatch, tumblrExtensionPatch)
    compatibleWith(*AppCompatibilities.tumblr())

    execute {
        requireStatusMethod("plainPostText")
        requireStatusMethod("postTextStyle")
        val plan = resolvePostText()
        for (site in plan.fonts) site.method.addInstructions(
            site.at,
            """
                invoke-static { v${site.style}, v${site.font} }, $POST_FONT_HOOK
                move-result-object v${site.font}
                check-cast v${site.font}, ${site.type}
            """,
        )
        val formats = plan.formatter.parameterRegister(plan.formats)
        plan.formatter.addInstructions(
            0,
            """
                invoke-static/range { $formats .. $formats }, $POST_FORMATS_HOOK
                move-result-object $formats
            """,
        )
        enableCapability("postTextStyle")
        enableStatus("plainPostText")
    }
}

/** A call that makes a typeface of one of Tumblr's fonts: static, from a Context and the font. */
private fun Instruction.makesTypeface(): Boolean = opcode == Opcode.INVOKE_STATIC && methodRef()?.let {
    it.returnType == TYPEFACE && it.parameterTypes.size == 2 && it.parameterTypes[0].toString() == CONTEXT &&
        it.parameterTypes[1].startsWith(FONTS)
} == true

/** Finds both font sites and the formatter, and checks them all before any edit. */
internal fun BytecodePatchContext.resolvePostText(): PostTextPlan {
    requireExtensionHook(PATCH, POST_FONT_HOOK)
    requireExtensionHook(PATCH, POST_FORMATS_HOOK)
    val formatter = appClassesWithString(COLOR_FAILURE).flatMap { it.methods }.filter { COLOR_FAILURE in it.strings() }
        .only(PATCH, "the method that puts formats on post text")
    val lists = formatter.parameterTypes.indices.filter { formatter.parameterTypes[it].toString() == LIST }
    requireShape(PATCH, formatter.returnType == "V" && lists.size == 1, "the post text formatter doesn't take one list")
    requireShape(PATCH, !formatter.isJumpTarget(0), "the post text formatter jumps back to its start")

    val owner = classDefBy(formatter.definingClass)
    val fonts = owner.methods.flatMap { method ->
        val steps = method.instructionList()
        steps.indices.filter { steps[it].makesTypeface() }.map { make ->
            val landed = steps.getOrNull(make - 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT } as? OneRegisterInstruction
            val asked = steps.getOrNull(make - 2)?.takeIf { it.opcode == Opcode.INVOKE_VIRTUAL }
            val type = steps[make].methodRef()!!.parameterTypes[1].toString()
            requireShape(PATCH, landed != null && asked?.methodRef()?.hasShape(emptyList(), type) == true,
                "${owner.type}->${method.name} doesn't ask a paragraph's style for the font right before its typeface")
            val style = asked!!.namedRegisters().single()
            val font = landed!!.registerA
            requireShape(PATCH, steps[make].namedRegisters().getOrNull(1) == font && style != font && style < 16 && font < 16 &&
                !method.isJumpTarget(make), "${owner.type}->${method.name} doesn't make its typeface of the style's font")
            requireNames(asked.methodRef()!!.definingClass, CODE_STYLE)
            requireNames(type, PLAIN_FONT)
            PostFontSite(mutableOf(method), make, style, font, type)
        }
    }
    requireShape(PATCH, fonts.size == 2 && fonts.map { it.method.name }.distinct().size == 2,
        "post text gets its font in ${fonts.size} places in this build instead of two")
    return PostTextPlan(mutableOf(formatter), lists.single(), fonts)
}

/** Refuses unless the enum [type] still gives a constant the name [constant], which the extension looks for. */
private fun BytecodePatchContext.requireNames(type: String, constant: String) {
    val names = classDefByOrNull(type)?.methods?.singleOrNull { it.name == "<clinit>" && it.isStatic() }?.strings().orEmpty()
    requireShape(PATCH, constant in names, "$type has no $constant")
}
