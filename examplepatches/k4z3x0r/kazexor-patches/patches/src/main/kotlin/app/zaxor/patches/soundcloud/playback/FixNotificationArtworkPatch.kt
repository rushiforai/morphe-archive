// patches/src/main/kotlin/app/zaxor/patches/soundcloud/playback/FixNotificationArtworkPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Fix Android 13+ media notification & lock-screen cover artwork
// Portions derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.patches.soundcloud.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.RUNTIME_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.exactMethod
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val fixNotificationArtworkPatch = patch(
    name = "Fix notification cover artwork",
    description = "Fixes Android 13+ notification and lock-screen artwork placeholders by resolving the installed package's imageProvider authority dynamically.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_PLAYBACK)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.FIX_NOTIFICATION_ARTWORK)

        val mapper = exactMethod(
            "${SC_ROOT}image/url/uri/UriToUrlMapperKt;",
            name = "c",
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
        )
        mapper.addInstructions(
            0,
            """
                invoke-static { p1 }, $RUNTIME_CLASS->imageProviderPackage(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p1
            """.trimIndent(),
        )
    }
}
