package io.yooseemod.patches.yoosee

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import io.yooseemod.patches.shared.Constants.COMPATIBILITY_YOOSEE
import io.yooseemod.patches.shared.Constants.EXTENSION_CLASS

@Suppress("unused")
val cleanUiPatch = patch(
    name = "Clean Yoosee UI",
    description = "Hides expired/inactive Cloud & 4G badges on camera cards, cleans up promotional cards on the My tab (Equity Services, My Orders, SVIP, Coins), and optionally hides the support headset icon. Controlled from in-app Mod Settings.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YOOSEE)

    dependsOn(yooseeModSettingsPatch)

    execute {
        // 1. Hide "Đã hết hạn" / "Chưa kích hoạt" / 4G / corner badges on camera cards.
        DeviceFunctionViewShowBadgeFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $EXTENSION_CLASS->isHideCloudBadges()Z
                move-result v0
                if-eqz v0, :skip_morphe_cloud_badges
                return-void
                :skip_morphe_cloud_badges
                nop
            """
        )

        // 2. Collapse Equity Services, My Orders, SVIP, Coins, and optional support icon in SettingFrag.
        //    Inserted at index 0 where viewDataBinding is already inflated and p0 is untouched.
        SettingFragInitViewCreateFingerprint.method.addInstructions(
            0,
            """
                iget-object v0, p0, Lcom/jwkj/lib_base_architecture/trash/mvvm/MvvmBaseFragment;->viewDataBinding:Landroidx/databinding/ViewDataBinding;
                invoke-static { v0 }, $EXTENSION_CLASS->applySettingFragCleanup(Ljava/lang/Object;)V
            """
        )

        // 3. Stop automatic clipboard scanning on app foreground (prevents spurious error 10901050).
        ClipboardContentProcessorFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $EXTENSION_CLASS->isSuppressError10901050()Z
                move-result v0
                if-eqz v0, :skip_morphe_clipboard_scan
                return-void
                :skip_morphe_clipboard_scan
                nop
            """
        )

        // 4. Suppress any remaining "Operation failed(10901050)" toasts from error helper & GwToast.
        val suppressToastSmali = """
            invoke-static { p0 }, $EXTENSION_CLASS->shouldSuppressToast(Ljava/lang/CharSequence;)Z
            move-result v0
            if-eqz v0, :skip_morphe_suppress_toast
            return-void
            :skip_morphe_suppress_toast
            nop
        """.trimIndent()

        ErrorCodeToastShowFingerprint.method.addInstructions(0, suppressToastSmali)
        GwToastShowDurationFingerprint.method.addInstructions(0, suppressToastSmali)
        GwToastShowShortDFingerprint.method.addInstructions(0, suppressToastSmali)
        GwToastShowShortFFingerprint.method.addInstructions(0, suppressToastSmali)
    }
}

