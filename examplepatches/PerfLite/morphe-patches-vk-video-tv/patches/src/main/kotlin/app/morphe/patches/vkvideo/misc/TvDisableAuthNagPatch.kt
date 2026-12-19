package app.morphe.patches.vkvideo.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.vkvideo.shared.Constants.COMPATIBILITY_VK_VIDEO

internal object TvMenuAutoAuthNagFingerprint : Fingerprint(
    definingClass = "Lcom/vk/tv/features/menu/presentation/TvMenuFragment;",
    name = "x3",
    returnType = "V",
    parameters = listOf("Z")
)

internal object TvMenuUnauthorizedSectionFingerprint : Fingerprint(
    definingClass = "Lcom/vk/tv/features/menu/presentation/TvMenuFragment;",
    name = "H3",
    returnType = "V",
    parameters = listOf("Lcom/vk/tv/domain/model/section/TvSection;")
)

internal object TvCatalogAuthBannerFingerprint : Fingerprint(
    definingClass = "Lcom/vk/tv/features/catalog/horizontal/presentation/TvHorizontalCatalogFragment;",
    name = "g3",
    returnType = "V",
    parameters = listOf("Lcom/vk/tv/features/catalog/horizontal/presentation/d\$d;")
)

@Suppress("unused")
val tvDisableAuthNagPatch = bytecodePatch(
    name = "Disable TV auth nag-screen",
    description = "Disables automatic login nag-screens on startup and in catalog while keeping manual profile login working."
) {
    compatibleWith(COMPATIBILITY_VK_VIDEO)

    execute {
        // Only suppress x3(true) (automatic startup nag); allow x3(false) (manual login button).
        TvMenuAutoAuthNagFingerprint.method.addInstructionsWithLabels(
            0,
            """
                if-nez p1, :skip_nag
                goto :continue_login
                :skip_nag
                return-void
                :continue_login
                nop
            """
        )

        TvMenuUnauthorizedSectionFingerprint.method.addInstructions(0, "return-void")
        TvCatalogAuthBannerFingerprint.method.addInstructions(0, "return-void")
    }
}
