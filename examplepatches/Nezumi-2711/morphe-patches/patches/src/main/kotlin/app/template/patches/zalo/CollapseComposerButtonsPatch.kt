package app.template.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

// Collapse composer buttons (issue 150).

private const val INPUT_BAR = "Lcom/zing/zalo/ui/chat/widget/inputbar/ChatInputBar;"
private const val RED_DOT_BUTTON = "Lcom/zing/zalo/uicomponents/reddot/RedDotImageButton;"
private const val FRAME_LAYOUT = "Landroid/widget/FrameLayout;"
private const val VIEW = "Landroid/view/View;"

@Suppress("unused")
val collapseComposerButtonsPatch = patch(
    name = "Collapse composer buttons",
    description = "Adds a setting that folds the buttons right of the message box behind an arrow.",
    default = true,
) {
    category("Chat")

    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.COLLAPSE_COMPOSER_BUTTONS)

        val bar = mutableClassDefBy(INPUT_BAR)
        check(bar.superclass == FRAME_LAYOUT) { "ChatInputBar extends ${bar.superclass}" }
        // Obfuscated names pinned to 26.12.01: Q is the input mode, h0 the chat type enum.
        check(bar.fields.any { it.name == "Q" && it.type == "I" }) { "ChatInputBar.Q not found" }
        val chatType = bar.fields.single { it.name == "h0" }.type
        val chatTypeClass = classDefBy(chatType)
        check(chatTypeClass.superclass == "Ljava/lang/Enum;" && chatTypeClass.fields.any { it.name == "SINGLE_PAGE" }) {
            "ChatInputBar.h0 is not the chat type enum: $chatType"
        }

        // Index 0: before the floating composer's call, which is right before super.
        val onMeasure = inputBarOnMeasure()
        onMeasure.addInstructions(0, """
            iget v0, p0, $INPUT_BAR->Q:I
            iget-object v1, p0, $INPUT_BAR->h0:$chatType
            invoke-static {p0, v0, v1}, $COMPOSER_COLLAPSE->beforeMeasure(${FRAME_LAYOUT}ILjava/lang/Object;)V
        """.trimIndent())

        // A tap or long press on a button folds the group again; the call only reads the two parameters.
        val methods = bar.methods.toList()
        val click = methods.one("onClick", listOf(VIEW), "V")
        val longClick = methods.one("onLongClick", listOf(VIEW), "Z")
        listOf(click, longClick).forEach {
            it.addInstructions(0, "invoke-static/range {p0 .. p1}, $COMPOSER_COLLAPSE->onButton($FRAME_LAYOUT$VIEW)V")
        }

        // The red dot of a folded button shows on the arrow. Zalo keeps its state in an obfuscated helper, so it is
        // noted where it is set.
        val redDot = mutableClassDefBy(RED_DOT_BUTTON).methods.toList().one("setEnableNoti", listOf("Z"), "V")
        redDot.addInstructions(0, "invoke-static {p0, p1}, $COMPOSER_COLLAPSE->onRedDot(${VIEW}Z)V")

        registerHooks(PatchId.COLLAPSE_COMPOSER_BUTTONS, onMeasure, click, longClick)
        // Called app-wide: for crash attribution only, no breadcrumb.
        registerTouched(PatchId.COLLAPSE_COMPOSER_BUTTONS, redDot)
        attachNezumiSettings("attachCollapseComposerButtons")
    }
}
