package app.morphe.patches.music.audio

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patches.music.settings.PATCHLAB_MUSIC_PREFS_DESCRIPTOR
import app.morphe.patches.music.settings.patchLabMusicSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructions
import com.android.tools.smali.dexlib2.AccessFlags

private const val AUDIO_ATTRIBUTES_COMPAT = "Landroidx/media/AudioAttributesCompat;"

internal object Media3AudioFocusRequestCtorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    custom = { method, _ ->
        method.parameterTypes.size == 4 &&
            method.parameterTypes[0].toString() == "Landroid/media/AudioManager\$OnAudioFocusChangeListener;" &&
            method.parameterTypes[1].toString() == "Landroid/os/Handler;" &&
            method.parameterTypes[2].toString() != AUDIO_ATTRIBUTES_COMPAT &&
            method.parameterTypes[3].toString() == "Z"
    },
    filters = listOf(
        methodCall(
            definingClass = "Landroid/media/AudioFocusRequest\$Builder;",
            name = "<init>",
        ),
    ),
)

internal object CompatAudioFocusRequestCtorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf(
        "Landroid/media/AudioManager\$OnAudioFocusChangeListener;",
        "Landroid/os/Handler;",
        AUDIO_ATTRIBUTES_COMPAT,
        "Z",
    ),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/media/AudioFocusRequest\$Builder;",
            name = "<init>",
        ),
    ),
)

@Suppress("unused")
val disableMusicAudioDuckingPatch = patch(
    name = "Disable audio ducking pause",
    description = "Prevents transient notification audio focus events from pausing YouTube Music playback " +
        "by overriding the willPauseWhenDucked flag on both Media3 and AudioAttributesCompat AudioFocusRequest builders.",
    default = false,
) {
    category("Audio")
    compatibleWith(*AppCompatibilities.youtubeMusic())
    dependsOn(patchLabMusicSettingsPatch)

    execute {
        val hook = """
            invoke-static/range { p4 .. p4 }, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->effectiveWillPauseWhenDucked(Z)Z
            move-result p4
        """.trimIndent()
        Media3AudioFocusRequestCtorFingerprint.method.addInstructions(0, hook)
        CompatAudioFocusRequestCtorFingerprint.methodOrNull?.addInstructions(0, hook)
    }
}
