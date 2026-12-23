/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.ui

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tumblr.lookup.fieldRef
import app.morphe.patches.tumblr.lookup.hasShape
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.isStatic
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.mutableOf
import app.morphe.patches.tumblr.lookup.only
import app.morphe.patches.tumblr.lookup.requireExtensionHook
import app.morphe.patches.tumblr.lookup.requireShape
import app.morphe.patches.tumblr.lookup.sameAs
import app.morphe.patches.tumblr.lookup.strings
import app.morphe.patches.tumblr.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.tumblr.misc.extension.enableCapability
import app.morphe.patches.tumblr.misc.extension.enableStatus
import app.morphe.patches.tumblr.misc.extension.liveAcrossInjection
import app.morphe.patches.tumblr.misc.extension.localRegisterCount
import app.morphe.patches.tumblr.misc.extension.patchLog
import app.morphe.patches.tumblr.misc.extension.requireStatusMethod
import app.morphe.patches.tumblr.misc.extension.tumblrExtensionPatch
import app.morphe.patches.tumblr.misc.settings.EXTENSION_ROOT
import app.morphe.patches.tumblr.misc.settings.settingsPatch
import app.morphe.util.isJumpTarget
import app.morphe.util.writesRegister
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PATCH = "Fix hard-to-read text"
internal const val READABLE_TEXT = "$EXTENSION_PACKAGE/ui/ReadableText;"
internal const val RELATED_TAG_HEIGHT_HOOK = "$READABLE_TEXT->relatedTagHeight(Landroid/view/View;I)I"
internal const val BLOG_SEARCH_BOX_HOOK = "$READABLE_TEXT->blogSearchBox(Landroid/graphics/drawable/Drawable;II)I"
internal const val TAB_ROW_HOOK = "$READABLE_TEXT->tabRow(Landroid/view/View;)V"
internal const val ENGAGEMENT_COUNT_HOOK = "$READABLE_TEXT->engagementCount(Ljava/lang/String;)V"
internal const val COUNT_AUTO_SIZE_HOOK =
    "$READABLE_TEXT->countAutoSize(Ljava/lang/String;Ljava/lang/Object;J)Ljava/lang/Object;"

/** Compose's name for the count beside a footer button, found like the buttons by its source note. */
internal const val ENGAGEMENT_COUNT = "EngagementCount"

/** Where Compose's source note in Material 3's `Text` for a String starts. R8 leaves the text. */
internal const val MATERIAL_TEXT_NOTE = "androidx.compose.material3.Text ("

/** Where Compose's source note in each `BasicText` starts. */
internal const val BASIC_TEXT_NOTE = "androidx.compose.foundation.text.BasicText ("

/** Where the checks in Compose's step-based text auto size start, in its constructor. */
internal const val STEP_BASED_NOTE = "AutoSize.StepBased: "

/** The start of the error Compose's auto size throws when it reads a style's font size it can't use. */
internal const val AUTO_SIZE_FONT_NOTE = "InternalAutoSize -> toPx(): Cannot convert Em to Px"

private val STATIC_CALLS = setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)
private val NARROW_CONSTANTS = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST)

/** The row of related tags under a trending topic. A view named in Tumblr's layouts, so R8 keeps its name. */
internal const val TAG_CAROUSEL = "Lcom/tumblr/ui/widget/TagCarousel;"

/** Tumblr's dimensions. The class and its field names are kept. */
internal const val TUMBLR_DIMENS = "Lcom/tumblr/R\$dimen;"

/** The fixed height the row gives each tag, 23.5 dp. */
internal const val RELATED_TAG_HEIGHT = "dashboard_card_carousel_tag_height"

/** The results of a search inside a blog. An activity in the manifest, so its name is kept. */
internal const val BLOG_SEARCH = "Lcom/tumblr/ui/activity/GraywaterBlogSearchActivity;"

/**
 * The screen that search is typed on, the one fragment `InblogSearchActivity` shows. It colors its
 * own box, with the same steps the results screen uses.
 */
internal const val BLOG_SEARCH_TYPING = "Lcom/tumblr/ui/widget/blogpages/search/InblogSearchTabbedFragment;"

/** 0.2 as a float, the strength of the tint Tumblr gives the search box. */
internal const val SEARCH_BOX_TINT = 0x3e4ccccd

/** The screen with tabs across its top that the dashboard, Explore and a community build on. Its name is kept. */
internal const val TAB_HOST = "Lcom/tumblr/tabbedhost/fragment/TabHostFragment;"

private const val LAYOUT_PARAMS = "Landroid/view/ViewGroup\$LayoutParams;"
private const val SET_LAYOUT_PARAMS = "Landroid/view/View;->setLayoutParams($LAYOUT_PARAMS)V"
private const val SET_TINT = "Landroid/graphics/drawable/Drawable;->setTint(I)V"
private const val SET_HINT_COLOR = "Landroid/widget/TextView;->setHintTextColor(I)V"
private const val MUTATE = "Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;"

/** The tag row's builder: the hook goes at [at], before the height in [height] is stored, and reads the tag in [tag]. */
internal class RelatedTagSite(val method: MutableMethod, val at: Int, val tag: Int, val height: Int)

/**
 * A blog search screen's color method: the hook goes at [at], before `setTint`, and reads the box's
 * background in [box], the text color in [text] and Tumblr's tint in [tint].
 */
internal class SearchBoxSite(val method: MutableMethod, val at: Int, val box: Int, val text: Int, val tint: Int)

/** The footer's count function: the hook goes at [at], before its `Text` call, and reads the count's text in [count]. */
internal class FooterCountSite(val method: MutableMethod, val at: Int, val count: Int)

/**
 * The `BasicText` that Material's `Text` calls and the call it makes to the overload taking an auto
 * size: the hook goes at [at], before that call. The call hands on the text in [text], the style in
 * [style], soft wrap in [softWrap], the auto size in [autoSize] and the defaults mask in [defaults].
 * [sizes] and the pair from [size] are locals free there. The auto size maker is the [companion]
 * object in [companionField] of the [autoSizeType] interface, and [fontSize] is the style's getter.
 */
internal class CountAutoSizeSite(
    val method: MutableMethod,
    val at: Int,
    val text: Int,
    val style: Int,
    val softWrap: Int,
    val autoSize: Int,
    val defaults: Int,
    val sizes: Int,
    val size: Int,
    val companion: String,
    val companionField: String,
    val fontSize: String,
    val autoSizeType: String,
)

/** Both places the counts under a post are kept on one line, found before either is changed. */
internal class ReadableCountsPlan(val count: FooterCountSite, val text: CountAutoSizeSite)

/**
 * Four places where Tumblr's layout leaves text unreadable, each fixed where the value is set.
 *
 * [TAG_CAROUSEL] builds each related tag under a trending topic with a `LinearLayout.LayoutParams`
 * whose height is the fixed [RELATED_TAG_HEIGHT], while the tag's text is sized in sp. At a bigger
 * font the text is taller than its view and the bottom is cut off. The height goes through
 * `ReadableText.relatedTagHeight` on its way into the params, which answers wrap content and keeps
 * Tumblr's height as the least.
 *
 * A search inside a blog is two screens, [BLOG_SEARCH_TYPING] where it's typed and [BLOG_SEARCH]
 * for its results, and both are themed by the blog: with a header image, the top bar is that image
 * blurred and the text color is always white. The box typed in is a 20% white shape under a 20%
 * tint of the text color, so over a bright header white text has nothing behind it. On each screen
 * the tint goes through `ReadableText.blogSearchBox` on its way into `setTint`, with the box's
 * drawable and the text color.
 *
 * Each count beside a footer button ([ENGAGEMENT_COUNT]) is a Material `Text` with soft wrap on and
 * no line limit, in a third of the footer, so at a bigger font "123.5K" breaks onto two lines. The
 * count function hands its text to `ReadableText.engagementCount` before drawing it, and the
 * `BasicText` that `Text` calls asks `ReadableText.countAutoSize` about each text it's given. For a
 * count it answers Compose's own step-based auto size, built from the style's font size, so the
 * count goes on one line with soft wrap off and shrinks only as far as it must. Any other text, or
 * a null answer, keeps Tumblr's call as it was. A soft site ([keepCountsOnOneLine]): when it's
 * missing, the rest of the patch still goes in and the build reports the counts as not handled.
 *
 * [TAB_HOST] keeps the row of tabs each screen built on it gets from its layout in a field, through
 * one setter it calls as the view is made. The row is as tall as an action bar in every layout, so
 * at the biggest text sizes its names are cut off. `ReadableText.tabRow` gets the row first thing
 * in the setter and makes it taller when a name needs it. A soft site too ([growTabRows]).
 */
@Suppress("unused")
val fixHardToReadTextPatch = bytecodePatch(
    name = PATCH,
    description = "Fits the related tags under a trending topic at bigger text sizes, where Tumblr cuts them in" +
        " half, and keeps the counts under a post on one line, a little smaller when there's no room, so their last" +
        " digits don't wrap onto a second line. It also shades the box you type in when you search a blog so the" +
        " words show over a bright header. The row of tabs across the top of a screen grows when their names don't" +
        " fit. On by default. Turn it off in Tumblr settings > HushTumblr > Interface.",
    default = true,
) {
    category("Appearance")
    dependsOn(settingsPatch, tumblrExtensionPatch)
    compatibleWith(*AppCompatibilities.tumblr())

    execute {
        requireStatusMethod("fixHardToReadText")
        requireStatusMethod("readableText")
        requireStatusMethod("readableCounts")
        requireStatusMethod("readableTabs")
        // Both found and checked before any edit, so a refusal leaves the APK as it was.
        val tag = resolveRelatedTagHeight()
        val boxes = resolveBlogSearchBoxes()
        tag.method.addInstructions(
            tag.at,
            "invoke-static { v${tag.tag}, v${tag.height} }, $RELATED_TAG_HEIGHT_HOOK\n" +
                "move-result v${tag.height}",
        )
        for (box in boxes) box.method.addInstructions(
            box.at,
            "invoke-static { v${box.box}, v${box.text}, v${box.tint} }, $BLOG_SEARCH_BOX_HOOK\n" +
                "move-result v${box.tint}",
        )
        enableCapability("readableText")
        // A soft site: without it, the tags and the search boxes are still fixed and counts wrap as Tumblr has them.
        if (keepCountsOnOneLine()) enableCapability("readableCounts")
        // And without this one, a row of tabs keeps its height.
        if (growTabRows()) enableCapability("readableTabs")
        enableStatus("fixHardToReadText")
    }
}

/**
 * Hands the row of tabs of each screen built on [TAB_HOST] to the extension, or leaves it alone with
 * a warning when this build's host keeps its row another way. True when the hook went in.
 */
internal fun BytecodePatchContext.growTabRows(): Boolean {
    val setter = try {
        resolveTabRowSetter()
    } catch (refused: PatchException) {
        patchLog.warning("${refused.message}, so the tabs across the top keep Tumblr's height")
        return false
    }
    setter.addInstructions(0, "invoke-static/range { p1 .. p1 }, $TAB_ROW_HOOK")
    return true
}

/** The one method of [TAB_HOST] that takes the row of tabs, returns nothing and stores that row in a field. */
internal fun BytecodePatchContext.resolveTabRowSetter(): MutableMethod {
    requireExtensionHook(PATCH, TAB_ROW_HOOK)
    val host = classDefByOrNull(TAB_HOST)
    requireShape(PATCH, host != null, "there's no $TAB_HOST")
    val setter = host!!.methods.filter { method ->
        val row = method.implementation?.let { it.registerCount - 1 }
        !method.isStatic() && method.hasShape(listOf(TAB_LAYOUT), "V") && method.instructionList().any {
            it.opcode == Opcode.IPUT_OBJECT && (it as TwoRegisterInstruction).registerA == row && it.fieldRef()?.type == TAB_LAYOUT
        }
    }.only(PATCH, "the tab host's setter for its row of tabs")
    requireShape(PATCH, !setter.isJumpTarget(0), "the tab host's setter jumps back to its start")
    return mutableOf(setter)
}

/**
 * Hands each count under a post to the extension and gives `BasicText` the auto size it answers,
 * or leaves both alone with a warning when this build's count, `Text` or `BasicText` changed shape.
 * True when both edits went in.
 */
internal fun BytecodePatchContext.keepCountsOnOneLine(): Boolean {
    val plan = try {
        resolveReadableCounts()
    } catch (refused: PatchException) {
        patchLog.warning("${refused.message}, so the counts under a post keep Tumblr's wrapping")
        return false
    }
    val count = plan.count
    count.method.addInstructions(count.at, "invoke-static { v${count.count} }, $ENGAGEMENT_COUNT_HOOK")
    val text = plan.text
    text.method.addInstructions(
        text.at,
        """
            sget-object v${text.sizes}, ${text.companion}->${text.companionField}:${text.companion}
            invoke-virtual { v${text.style} }, ${text.fontSize}
            move-result-wide v${text.size}
            invoke-static { v${text.text}, v${text.sizes}, v${text.size}, v${text.size + 1} }, $COUNT_AUTO_SIZE_HOOK
            move-result-object v${text.sizes}
            if-eqz v${text.sizes}, :hush_wrap
            check-cast v${text.sizes}, ${text.autoSizeType}
            move-object/from16 v${text.autoSize}, v${text.sizes}
            const/16 v${text.softWrap}, 0x0
            const/16 v${text.defaults}, 0x0
        """,
        ExternalLabel("hush_wrap", text.method.getInstruction(text.at)),
    )
    return true
}

private fun Instruction.calls(signature: String): Boolean = methodRef()?.let {
    "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == signature
} == true

private fun Instruction.loadsTagHeight(): Boolean =
    opcode == Opcode.SGET && fieldRef()?.let { it.definingClass == TUMBLR_DIMENS && it.name == RELATED_TAG_HEIGHT } == true

private fun MutableMethod.requireNoJumpTo(at: Int, what: String) = requireShape(
    PATCH,
    !isJumpTarget(at),
    "Tumblr's code jumps to $what",
)

/**
 * Where the tag row stores a tag's fixed height, throwing when this build has none, several, or one
 * of another shape.
 *
 * The builder reads [RELATED_TAG_HEIGHT], turns it into pixels with a static call, stores the
 * answer in the params' `height`, and then hands the params to the tag with `setLayoutParams`. The
 * tag is the receiver of that call, so it's a view, and nothing may write its register between the
 * hook and the call.
 */
internal fun BytecodePatchContext.resolveRelatedTagHeight(): RelatedTagSite {
    requireExtensionHook(PATCH, RELATED_TAG_HEIGHT_HOOK)
    val builder = (classDefByOrNull(TAG_CAROUSEL)?.methods ?: emptyList<Method>())
        .filter { method -> method.instructionList().any { it.loadsTagHeight() } }
        .only(PATCH, "the related tags row's tag builder")
    val steps = builder.instructionList()
    val load = steps.indices.filter { steps[it].loadsTagHeight() }.only(PATCH, "the related tag height's read")
    requireShape(PATCH, load + 3 < steps.size, "the related tag height is read at the end of its method")
    val pixels = steps[load + 1]
    val answer = steps[load + 2]
    val store = steps[load + 3]
    requireShape(
        PATCH,
        pixels.opcode == Opcode.INVOKE_STATIC && pixels.methodRef()?.returnType == "I" &&
            answer.opcode == Opcode.MOVE_RESULT && store.opcode == Opcode.IPUT &&
            store.fieldRef()?.let { it.name == "height" && it.type == "I" } == true,
        "the related tag height no longer goes straight into the tag's layout params",
    )
    val height = (answer as OneRegisterInstruction).registerA
    val params = (store as TwoRegisterInstruction).registerB
    requireShape(PATCH, store.registerA == height, "the tag's layout params take another value as their height")
    val handed = (load + 4 until steps.size).firstOrNull { steps[it].calls(SET_LAYOUT_PARAMS) }
    requireShape(PATCH, handed != null, "the tag's layout params are never handed to the tag")
    val hand = steps[handed!!] as FiveRegisterInstruction
    requireShape(PATCH, hand.registerCount == 2 && hand.registerD == params, "another view takes the tag's layout params")
    val tag = hand.registerC
    requireShape(PATCH, tag != height && tag != params, "the tag shares a register with its height or params")
    requireShape(PATCH, tag < 16 && height < 16, "the tag or its height sits past what the added call can name")
    requireShape(
        PATCH,
        steps.subList(load, handed).none { writesRegister(it, tag) },
        "the tag is made after its height is read",
    )
    val method = mutableOf(builder)
    for (at in load + 1..handed) method.requireNoJumpTo(at, "the middle of the tag's height being set")
    return RelatedTagSite(method, load + 3, tag, height)
}

/**
 * Where the two blog search screens tint their boxes, the typing screen first, throwing when either
 * has none, several, or one of another shape.
 */
internal fun BytecodePatchContext.resolveBlogSearchBoxes(): List<SearchBoxSite> {
    requireExtensionHook(PATCH, BLOG_SEARCH_BOX_HOOK)
    return listOf(
        resolveSearchBox(BLOG_SEARCH_TYPING, "the blog search typing screen"),
        resolveSearchBox(BLOG_SEARCH, "the blog search results screen"),
    )
}

/**
 * Where the screen in [owner] tints its box.
 *
 * The screen's color method takes the text color, sets the hint color, and tints the box's own
 * background: `mutate()`, the 0.2 float, a static call that fades the text color by it, and
 * `setTint` with the answer.
 */
private fun BytecodePatchContext.resolveSearchBox(owner: String, screen: String): SearchBoxSite {
    val colors = (classDefByOrNull(owner)?.methods ?: emptyList<Method>())
        .filter { method ->
            !method.isStatic() && method.hasShape(listOf("I"), "V") &&
                method.instructionList().let { steps -> steps.any { it.calls(SET_TINT) } && steps.any { it.calls(SET_HINT_COLOR) } }
        }
        .only(PATCH, "$screen's color method")
    val steps = colors.instructionList()
    val set = steps.indices.filter { steps[it].calls(SET_TINT) }.only(PATCH, "$screen's box tint")
    requireShape(PATCH, set >= 5, "$screen tints its box at the start of its method")
    val mutate = steps[set - 5]
    val mutated = steps[set - 4]
    val strength = steps[set - 3]
    val fade = steps[set - 2]
    val faded = steps[set - 1]
    requireShape(
        PATCH,
        mutate.calls(MUTATE) && mutated.opcode == Opcode.MOVE_RESULT_OBJECT &&
            strength.opcode == Opcode.CONST && (strength as NarrowLiteralInstruction).narrowLiteral == SEARCH_BOX_TINT &&
            fade.opcode == Opcode.INVOKE_STATIC && fade.methodRef()?.hasShape(listOf("I", "F"), "I") == true &&
            faded.opcode == Opcode.MOVE_RESULT,
        "$screen's box tint is no longer the text color at 20%",
    )
    val box = (mutated as OneRegisterInstruction).registerA
    val tint = (faded as OneRegisterInstruction).registerA
    val text = (fade as FiveRegisterInstruction).registerC
    val tinted = steps[set] as FiveRegisterInstruction
    requireShape(
        PATCH,
        tinted.registerCount == 2 && tinted.registerC == box && tinted.registerD == tint &&
            fade.registerCount == 2 && fade.registerD == (strength as OneRegisterInstruction).registerA,
        "$screen's box tint goes to another drawable",
    )
    requireShape(PATCH, setOf(box, tint, text).size == 3, "$screen's box, its tint and the text color share a register")
    requireShape(PATCH, box < 16 && tint < 16 && text < 16, "$screen's box tint sits past what the added call can name")
    val method = mutableOf(colors)
    for (at in set - 4..set) method.requireNoJumpTo(at, "the middle of $screen's box tint")
    return SearchBoxSite(method, set, box, text, tint)
}

/** The method [call] names, as this build has it, or null when it isn't in the app. */
private fun BytecodePatchContext.calledMethod(call: Instruction): Method? {
    val called = call.methodRef() ?: return null
    return classDefByOrNull(called.definingClass)?.methods?.firstOrNull { it.sameAs(called) }
}

/** Whether [method] carries a Compose source note starting with [note]. */
private fun Method.carries(note: String): Boolean = strings().any { it.startsWith(note) }

/** The first register an invoke hands on, for both its forms. */
private fun Instruction.firstArgument(): Int =
    (this as? RegisterRangeInstruction)?.startRegister ?: (this as FiveRegisterInstruction).registerC

/**
 * Both places [keepCountsOnOneLine] edits, throwing when this build has none, several, or one of
 * another shape, so a refusal leaves both as they were.
 *
 * The footer's count function calls Material's `Text` once, with the count's text first, and that
 * `Text` calls one `BasicText` taking a String. That `BasicText` calls the overload with the same
 * parameters plus an auto size, in one range call, with the auto size null and its bit alone in the
 * defaults mask, both set as constants right before the call. The style is the parameter whose
 * `()J` getter Compose's auto size reads as the font size, and soft wrap is the one boolean. The auto
 * size's interface keeps its companion in a static field set in its static initializer, and the
 * companion's one `(JJJ)` method makes the step-based auto size, the class carrying [STEP_BASED_NOTE].
 */
internal fun BytecodePatchContext.resolveReadableCounts(): ReadableCountsPlan {
    requireExtensionHook(PATCH, ENGAGEMENT_COUNT_HOOK)
    requireExtensionHook(PATCH, COUNT_AUTO_SIZE_HOOK)
    val counter = resolveFooterControl(PATCH, ENGAGEMENT_COUNT)
    requireShape(PATCH, counter.isStatic() && counter.returnType == "V",
        "the footer's $ENGAGEMENT_COUNT isn't a static function returning nothing")
    val counterSteps = counter.instructionList()
    val drawn = counterSteps.indices
        .filter { at -> counterSteps[at].opcode in STATIC_CALLS && calledMethod(counterSteps[at])?.carries(MATERIAL_TEXT_NOTE) == true }
        .only(PATCH, "the footer count's Material Text")
    val material = calledMethod(counterSteps[drawn])!!
    requireShape(PATCH, material.parameterTypes.firstOrNull()?.toString() == "Ljava/lang/String;",
        "the footer count's Material Text doesn't take its text first")
    val count = counterSteps[drawn].firstArgument()
    requireShape(PATCH, count < 16, "the footer count's text sits past what the added call can name")
    val countMethod = mutableOf(counter)
    countMethod.requireNoJumpTo(drawn, "the footer count's Text")

    val materialSteps = material.instructionList()
    val plain = materialSteps
        .mapNotNull { step -> step.takeIf { it.opcode in STATIC_CALLS }?.let { calledMethod(it) } }
        .filter { it.carries(BASIC_TEXT_NOTE) && it.parameterTypes.firstOrNull()?.toString() == "Ljava/lang/String;" }
        .distinctBy { "${it.definingClass}->${it.name}${it.parameterTypes.joinToString("")}" }
        .only(PATCH, "the BasicText that Material's Text calls")
    val plainTypes = plain.parameterTypes.map { it.toString() }
    val steps = plain.instructionList()
    fun inserted(called: Method): Int? {
        val types = called.parameterTypes.map { it.toString() }
        if (types.size != plainTypes.size + 1) return null
        return types.indices.singleOrNull { types.toMutableList().apply { removeAt(it) } == plainTypes }
    }
    val at = steps.indices
        .filter { index ->
            steps[index].opcode in STATIC_CALLS &&
                calledMethod(steps[index])?.let { it.carries(BASIC_TEXT_NOTE) && inserted(it) != null } == true
        }
        .only(PATCH, "BasicText's call to the overload taking an auto size")
    val sized = calledMethod(steps[at])!!
    val sizedTypes = sized.parameterTypes.map { it.toString() }
    val slot = inserted(sized)!!
    val autoSizeType = sizedTypes[slot]
    requireShape(PATCH, steps[at].opcode == Opcode.INVOKE_STATIC_RANGE && sizedTypes.none { it == "J" || it == "D" },
        "BasicText hands on its parameters in another way")
    requireShape(PATCH, sizedTypes.last() == "I" && slot < 31, "BasicText's overload has no defaults mask after the auto size")
    val start = steps[at].firstArgument()

    val fontReads = classDefByStrings(AUTO_SIZE_FONT_NOTE, StringComparisonType.STARTS_WITH)
        .filter { !it.type.startsWith(EXTENSION_ROOT) }
        .distinctBy { it.type }
        .flatMap { owner -> owner.methods.filter { it.carries(AUTO_SIZE_FONT_NOTE) } }
        .flatMap { it.instructionList() }
        .mapNotNull { step ->
            step.takeIf { it.opcode == Opcode.INVOKE_VIRTUAL }?.methodRef()
                ?.takeIf { it.hasShape(emptyList(), "J") && it.definingClass in sizedTypes }
        }
        .distinctBy { "${it.definingClass}->${it.name}" }
        .only(PATCH, "the style's font size that Compose's auto size reads")
    val style = start + sizedTypes.indices.filter { sizedTypes[it] == fontReads.definingClass }
        .only(PATCH, "BasicText's style")
    val softWrap = start + sizedTypes.indices.filter { sizedTypes[it] == "Z" }.only(PATCH, "BasicText's soft wrap")
    val autoSize = start + slot
    val defaults = start + sizedTypes.lastIndex
    val text = start
    requireShape(PATCH, text < 16 && style < 16, "BasicText's text or style sits past what the added calls can name")
    // The added code sets these with const/16 and move-object/from16, which name a register in 8 bits.
    requireShape(PATCH, maxOf(softWrap, autoSize, defaults) <= 255,
        "BasicText's soft wrap, auto size or defaults sit past what the added constants can name")

    val method = mutableOf(plain)
    fun lastConstant(register: Int, value: Int, what: String) {
        val written = (at - 1 downTo 0).firstOrNull { writesRegister(steps[it], register) }
        requireShape(
            PATCH,
            written != null && steps[written].opcode in NARROW_CONSTANTS &&
                (steps[written] as NarrowLiteralInstruction).narrowLiteral == value,
            "BasicText no longer sets $what as a constant before the call",
        )
        for (index in written!! + 1..at) method.requireNoJumpTo(index, "BasicText between $what and the call")
    }
    lastConstant(autoSize, 0, "a null auto size")
    lastConstant(defaults, 1 shl slot, "the auto size as the only default")

    val sizes = classDefByOrNull(autoSizeType)
    val initializer = sizes?.methods?.singleOrNull { it.name == "<clinit>" }
    val companionRead = initializer?.instructionList().orEmpty()
        .filter { it.opcode == Opcode.SGET_OBJECT }
        .mapNotNull { it.fieldRef() }
        .only(PATCH, "the auto size's companion")
    val companion = companionRead.type
    requireShape(PATCH, companionRead.definingClass == companion, "the auto size's companion isn't its own static field")
    val makers = (classDefByOrNull(companion)?.methods ?: emptyList<Method>()).filter { maker ->
        !maker.isStatic() && maker.parameterTypes.map { it.toString() } == listOf("J", "J", "J") &&
            maker.returnType.let { it.startsWith("L") || it.startsWith("[") }
    }
    val maker = makers.only(PATCH, "the auto size companion's maker")
    requireShape(PATCH, maker.returnType == autoSizeType, "the auto size companion's maker answers another type")
    val stepBased = classDefByStrings(STEP_BASED_NOTE, StringComparisonType.STARTS_WITH)
        .filter { !it.type.startsWith(EXTENSION_ROOT) && autoSizeType in it.interfaces }
        .distinctBy { it.type }
        .only(PATCH, "Compose's step-based auto size")
    requireShape(
        PATCH,
        maker.instructionList().any {
            it.opcode == Opcode.NEW_INSTANCE && ((it as ReferenceInstruction).reference as? TypeReference)?.type == stepBased.type
        },
        "the auto size companion's maker doesn't make the step-based auto size",
    )

    val live = plain.liveAcrossInjection(at) + setOf(text, style)
    val free = (0 until minOf(plain.localRegisterCount(), 16)).filter { it !in live }
    val size = free.firstOrNull { it + 1 in free }
    val scratch = size?.let { pair -> free.firstOrNull { it != pair && it != pair + 1 } }
    requireShape(PATCH, size != null && scratch != null, "BasicText has no free locals for the auto size it asks about")

    return ReadableCountsPlan(
        FooterCountSite(countMethod, drawn, count),
        CountAutoSizeSite(
            method, at, text, style, softWrap, autoSize, defaults, scratch!!, size!!,
            companion, companionRead.name, "${fontReads.definingClass}->${fontReads.name}()J", autoSizeType,
        ),
    )
}
