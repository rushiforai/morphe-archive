// patches/src/main/kotlin/app/zaxor/patches/soundcloud/ui/LegacyEdgeToEdgeFixPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Fix Android 8-10 edge-to-edge bar overlap
// Portions derived from Allvoid/arsound LegacyEdgeToEdgePatch (GPL-3.0).

package app.zaxor.patches.soundcloud.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_INTERFACE
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.LIKES_WIDGET_FIX_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.exactMethodOrNull
import app.zaxor.patches.soundcloud.shared.localRegisterCount
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val legacyEdgeToEdgeFixPatch = patch(
    name = "Fix Android 8–10 edge-to-edge overlap",
    description = "Prevents SoundCloud from forcing legacy edge-to-edge window flags on Android 8–10 (API < 30) where bars otherwise overlap the player. Automatic no-op on Android 11+.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_INTERFACE)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.LEGACY_EDGE_TO_EDGE_FIX)

        exactMethodOrNull(
            "Landroidx/core/view/WindowCompat;",
            returnType = "V",
            parameters = listOf("Landroid/view/Window;", "Z"),
        )?.let { method ->
            if (method.localRegisterCount() >= 1) {
                method.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p0 .. p1 }, $LIKES_WIDGET_FIX_CLASS->shouldSkipLegacyEdgeToEdge(Landroid/view/Window;Z)Z
                        move-result v0
                        if-eqz v0, :zaxor_sc_keep_edge_to_edge
                        return-void
                        :zaxor_sc_keep_edge_to_edge
                        nop
                    """.trimIndent(),
                )
            }
        }
    }
}
