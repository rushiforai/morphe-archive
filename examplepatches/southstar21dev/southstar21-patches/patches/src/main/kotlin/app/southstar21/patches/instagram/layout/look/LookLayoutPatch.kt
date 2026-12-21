package app.southstar21.patches.instagram.layout.look

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.southstar21.patches.instagram.misc.extension.sharedExtensionPatch
import app.southstar21.util.optionalHook
import app.southstar21.util.reportHook
import app.southstar21.util.reportedAsHook
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val HOME_HEADER = "Lapp/southstar21/extension/instagram/look/HomeHeader;"
private const val LAYOUT_SPACING = "Lapp/southstar21/extension/instagram/look/LayoutSpacing;"
private const val LAYOUT_STORIES = "Lapp/southstar21/extension/instagram/look/LayoutStories;"
private const val COMPONENT_HOST = "Lcom/facebook/litho/ComponentHost;"
private const val COMPONENT_TREE = "Lcom/facebook/litho/ComponentTree;"
private const val VIEW = "Landroid/view/View;"
private const val TITLE_SWITCHER = "Lcom/instagram/actionbar/ActionBarTitleViewSwitcher;"
private const val REEL_AVATAR_VIEW = "Linstagram/features/stories/ui/views/reelavatar/RecyclerReelAvatarView;"

/**
 * The header title switcher's two ways of showing a title, the logo (A05) and a label (A06), and
 * the label it stages behind the logo (A04).
 */
private fun titleSwitcher(vararg parameters: String) = Fingerprint(
    definingClass = TITLE_SWITCHER,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = parameters.toList(),
)

internal val TitleLogoFingerprint = titleSwitcher("Ljava/lang/String;", "Ljava/lang/String;", "Z", "Z")
internal val TitleTextFingerprint = titleSwitcher("Z", "Ljava/lang/String;")
internal val TitleStagedFingerprint = titleSwitcher("Ljava/lang/String;")

/** Litho's view measures its component here. Every Litho row of the feed is one, the gap rows too. */
internal val LithoViewOnMeasureFingerprint = Fingerprint(
    definingClass = "Lcom/facebook/litho/LithoView;",
    name = "onMeasure",
    returnType = "V",
    parameters = listOf("I", "I"),
)

/** True for [instruction] calling View.[name] on a view. */
private fun isViewCall(instruction: Instruction, name: String): Boolean {
    if (instruction.opcode != Opcode.INVOKE_VIRTUAL) return false
    val reference = (instruction as ReferenceInstruction).reference as? MethodReference ?: return false
    return reference.definingClass == VIEW && reference.name == name
}

/** Look's layout hooks: the Home header's greeting or text, the gap between posts and large stories. */
internal val lookLayoutPatch = bytecodePatch {
    // The posts patch adds the Litho host's onViewAdded that Spacing hooks into.
    dependsOn(sharedExtensionPatch, lookPostsPatch)

    execute {
        // Each part is optional, like the rest of Look: a build where one doesn't match keeps the others.
        optionalHook(LOOK_PATCH, "home header") { hookHomeHeader() }
        val spacing = optionalHook(LOOK_PATCH, "spacing") { hookSpacing() } != null
        hookSpacingPostRows(spacing)
        optionalHook(LOOK_PATCH, "large stories") { hookLargeStories() }
    }
}

/** The Home header: the greeting or text instead of the logo. All three methods are found before any changes. */
private fun BytecodePatchContext.hookHomeHeader() {
    val logo = TitleLogoFingerprint.method
    val text = TitleTextFingerprint.method
    val staged = TitleStagedFingerprint.method
    // The logo call on Home's main bar shows the greeting and returns at once (no flip at all).
    // v0 is free at the start; p4 says whether the logo has its chevron.
    logo.apply {
        addInstructionsWithLabels(
            0,
            """
                invoke-static { p0, p4 }, $HOME_HEADER->onLogo(Landroid/view/View;Z)Z
                move-result v0
                if-eqz v0, :keep
                return-void
            """,
            ExternalLabel("keep", instructions[0]),
        )
    }
    // A label: the extension notes which one (p2) at the start, and at the end puts the greeting
    // over the default feed's, with its chevron as Instagram shows it (p1). Other labels stay.
    text.apply {
        val returns = instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
        for (index in returns.reversed()) {
            addInstructions(index, "invoke-static { p0, p1 }, $HOME_HEADER->onLabelShown(Landroid/view/View;Z)V")
        }
        addInstructions(
            0,
            "invoke-static { p0, p2 }, $HOME_HEADER->onLabel(Landroid/view/View;Ljava/lang/String;)V",
        )
    }
    // A label staged behind the logo writes into the greeting's text view: put the greeting back.
    staged.apply {
        val returns = instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
        // Backwards, so the indexes stay right.
        for (index in returns.reversed()) {
            addInstructions(index, "invoke-static { p0 }, $HOME_HEADER->onStagedLabel(Landroid/view/View;)V")
        }
    }
}

/** Spacing: the gap between posts. Fails, changing nothing, when LithoView.onMeasure isn't as expected. */
private fun BytecodePatchContext.hookSpacing() {
    // Once Litho has measured a row, the extension may give a Home feed gap row or a
    // post's last row another height. The return is replaced in place, so the branches that jump to it reach
    // the hook too. v0 and v1 are free there, and p2 is still a height spec.
    LithoViewOnMeasureFingerprint.method.apply {
        val returns = instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
        if (returns.size != 1) throw IllegalStateException("LithoView.onMeasure has ${returns.size} returns")
        val index = returns.single()
        replaceInstruction(index, "invoke-static { p0, p2 }, $LAYOUT_SPACING->height(Landroid/view/View;I)I")
        addInstructionsWithLabels(
            index + 1,
            """
                move-result v0
                if-ltz v0, :keep
                invoke-virtual { p0 }, Landroid/view/View;->getMeasuredWidth()I
                move-result v1
                invoke-virtual { p0, v1, v0 }, Landroid/view/View;->setMeasuredDimension(II)V
                :keep
                return-void
            """,
        )
    }

    // Litho commits a new layout of a row in place only while the row's measured size is the
    // layout's, else it lays the row out again. Where it reads the measured height for that
    // (right after the width, on a background layout's commit and on attach), it gets the
    // height without what Spacing added, so a resized row is not laid out again for nothing.
    mutableClassDefBy(COMPONENT_TREE).methods.forEach { method ->
        val list = method.instructions.toList()
        val heights = list.indices.filter { i ->
            i >= 2 && isViewCall(list[i], "getMeasuredHeight") && isViewCall(list[i - 2], "getMeasuredWidth") &&
                (list[i] as Instruction35c).registerC == (list[i - 2] as Instruction35c).registerC
        }
        for (index in heights) {
            val register = (list[index] as Instruction35c).registerC
            method.replaceInstruction(index, "invoke-static { v$register }, $LAYOUT_SPACING->lithoHeight($VIEW)I")
        }
    }
}

/**
 * Spacing learns a post's last row when Litho mounts its buttons, caption or header. The posts
 * patch gives Litho's host an onViewAdded (it runs first); the hook goes at its start and only
 * reads p0 and p1. Without that method, or without [spacing], there is nothing to learn for and
 * Spacing keeps to the gap rows.
 */
private fun BytecodePatchContext.hookSpacingPostRows(spacing: Boolean) {
    if (!spacing) {
        reportHook(LOOK_PATCH, "spacing post rows", false, "no spacing")
        return
    }
    mutableClassDefBy(COMPONENT_HOST).methods.firstOrNull {
        it.name == "onViewAdded" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/View;")
    }.reportedAsHook(LOOK_PATCH, "spacing post rows")?.addInstructions(
        0,
        "invoke-static { p0, p1 }, $LAYOUT_SPACING->onMount(Landroid/view/View;Landroid/view/View;)V",
    )
}

/**
 * Large stories: the stories row's avatar view gets an onMeasure of its own, which measures its
 * content at Instagram's size and reports it larger. Fails, changing nothing, if it has one already.
 */
private fun BytecodePatchContext.hookLargeStories() {
    mutableClassDefBy(REEL_AVATAR_VIEW).apply {
        if (methods.any { it.name == "onMeasure" }) throw IllegalStateException("$type already has onMeasure")
        val method = ImmutableMethod(
            type,
            "onMeasure",
            listOf(ImmutableMethodParameter("I", null, null), ImmutableMethodParameter("I", null, null)),
            "V",
            AccessFlags.PUBLIC.value,
            null,
            null,
            MutableMethodImplementation(5),
        ).toMutable()
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static { p0, p1 }, $LAYOUT_STORIES->widthSpec(Landroid/view/View;I)I
                move-result p1
                invoke-static { p0, p2 }, $LAYOUT_STORIES->heightSpec(Landroid/view/View;I)I
                move-result p2
                invoke-super { p0, p1, p2 }, Landroid/widget/FrameLayout;->onMeasure(II)V
                invoke-static { p0 }, $LAYOUT_STORIES->measuredWidth(Landroid/view/View;)I
                move-result v0
                if-ltz v0, :keep
                invoke-static { p0 }, $LAYOUT_STORIES->measuredHeight(Landroid/view/View;)I
                move-result v1
                invoke-virtual { p0, v0, v1 }, Landroid/view/View;->setMeasuredDimension(II)V
                :keep
                return-void
            """,
        )
        methods.add(method)
    }
}
