// patches/src/main/kotlin/app/zaxor/patches/soundcloud/ui/HideImportBannerPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Hide recurring third-party library import banner
// Portions derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.patches.soundcloud.ui

import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_INTERFACE
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.RUNTIME_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.exactMethod
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import app.zaxor.patches.soundcloud.shared.wrapEveryReturn
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val hideImportBannerPatch = patch(
    name = "Hide library import banner",
    description = "Hides the recurring third-party 'Transfer your gems' library import prompt banner inside the Library screen.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_INTERFACE)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.HIDE_IMPORT_BANNER)

        val bannerState = "${SC_ROOT}playlistimport/migrator/data/storage/PlaylistImportBannerHelper\$PlaylistImportBannerState;"
        exactMethod(
            "${SC_ROOT}playlistimport/migrator/data/storage/PlaylistImportBannerHelper;",
            name = "generateImportBannerState",
            returnType = bannerState,
        ).wrapEveryReturn(
            Opcode.RETURN_OBJECT,
            "$RUNTIME_CLASS->filterImportBannerState(Ljava/lang/Object;)Ljava/lang/Object;",
            castTo = bannerState,
        )
    }
}
