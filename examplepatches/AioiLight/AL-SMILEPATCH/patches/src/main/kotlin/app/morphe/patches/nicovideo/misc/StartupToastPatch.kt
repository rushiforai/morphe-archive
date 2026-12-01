package app.morphe.patches.nicovideo.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.nicovideo.ads.ApplicationOnCreateFingerprint
import app.morphe.patches.nicovideo.shared.Constants.COMPATIBILITY_NICOVIDEO

/**
 * Shows a toast when the app starts, so you can see at a glance that the
 * patched build is running. Injected at the head of
 * NicovideoApplication.onCreate (8 registers, so v0/v1 are free scratch
 * registers there; the original code is untouched and runs right after).
 */
@Suppress("unused")
val startupToastPatch = patch(
    name = "Show toast on startup",
    description = "Shows a toast when the app launches. So you can confirm the patches are active.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NICOVIDEO)

    execute {
        ApplicationOnCreateFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "AL-SMILEPATCH applied"
                const/4 v1, 0x1
                invoke-static {p0, v0, v1}, Landroid/widget/Toast;->makeText(Landroid/content/Context; Ljava/lang/CharSequence; I)Landroid/widget/Toast;
                move-result-object v0
                invoke-virtual {v0}, Landroid/widget/Toast;->show()V
            """,
        )
    }
}
