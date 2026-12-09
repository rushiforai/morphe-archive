package app.template.patches.quickiptv

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_QUICK_IPTV

private const val TV_FIX_CLASS = "Lapp/template/extension/QuickIptvTvRemoteFix;"

@Suppress("unused")
val quickIptvTvRemoteFixPatch = patch(
    name = "Fix Android TV Long-Press Channel Menu",
    description = "Fixes holding D-pad Select/OK on a channel row on Android TV so releasing the button keeps the context menu open instead of closing it and playing the channel.",
    default = true
) {
    compatibleWith(COMPATIBILITY_QUICK_IPTV)

    extendWith("extensions/extension.mpe")

    execute {
        // 1. Record when long-press triggers the channel context menu in Lyw;->invoke(Ljava/lang/Object;)Ljava/lang/Object;
        val longClickInvokeIndex = TvLongPressKeyHandlerFingerprint.instructionMatches.last().index
        TvLongPressKeyHandlerFingerprint.method.addInstructions(
            longClickInvokeIndex,
            """
                invoke-static {}, $TV_FIX_CLASS->onLongPressMenuOpened()V
            """
        )

        // 2. Swallow trailing held KeyDown repeats and KeyUp in Compose AbstractClickableNode.onKeyEvent (Lw;->A(Landroid/view/KeyEvent;)Z)
        ComposeClickableOnKeyEventFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static {p1}, $TV_FIX_CLASS->shouldSwallowKeyEvent(Landroid/view/KeyEvent;)Z
                move-result v0
                if-eqz v0, :continue
                const/4 v0, 0x1
                return v0
                :continue
                nop
            """
        )
    }
}
