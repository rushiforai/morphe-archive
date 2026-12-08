package app.morphe.patches.music.audio

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patches.music.settings.PATCHLAB_MUSIC_PREFS_DESCRIPTOR
import app.morphe.patches.music.settings.patchLabMusicSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructions
import com.android.tools.smali.dexlib2.AccessFlags

internal object PlaybackAgnosticUserPreferencesCtorFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/libraries/youtube/media/interfaces/PlaybackAgnosticUserPreferences;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Z", "Ljava/lang/String;", "I", "I", "I", "I"),
)

@Suppress("unused")
val disableMusicDrcAudioPatch = patch(
    name = "Disable DRC audio compression",
    description = "Overrides isDrcEnabled in PlaybackAgnosticUserPreferences to disable Dynamic Range " +
        "Compression (DRC) and preserve original audio dynamic range. Toggleable in PatchLab Music settings.",
    default = true,
) {
    category("Audio")
    compatibleWith(*AppCompatibilities.youtubeMusic())
    dependsOn(patchLabMusicSettingsPatch)

    execute {
        PlaybackAgnosticUserPreferencesCtorFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->effectiveDrcEnabled(Z)Z
                move-result p1
            """.trimIndent(),
        )
    }
}
