package app.morphe.patches.music.playback

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.OpcodesFilter
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patches.music.settings.PATCHLAB_MUSIC_PREFS_DESCRIPTOR
import app.morphe.patches.music.settings.patchLabMusicSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructionsWithLabels
import app.morphe.util.requireLocalRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal object MusicBackgroundPlaybackDisableFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("L"),
    filters = OpcodesFilter.opcodesToFilters(
        Opcode.CONST_4,
        Opcode.IF_EQZ,
        Opcode.IGET,
        Opcode.AND_INT_LIT16,
        Opcode.IF_EQZ,
        Opcode.IGET_OBJECT,
        Opcode.IF_NEZ,
        Opcode.SGET_OBJECT,
        Opcode.IGET,
    ),
)

internal object MusicKidsBackgroundPlaybackPolicyControllerFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I", "L", "Z"),
    filters = listOf(
        methodCall(smali = "Lj$/util/Optional;->get()Ljava/lang/Object;"),
        fieldAccess(
            opcode = Opcode.IPUT,
            definingClass = "this",
            type = "I",
        ),
        fieldAccess(
            opcode = Opcode.IPUT_OBJECT,
            definingClass = "this",
            location = MatchAfterWithin(5),
        ),
        fieldAccess(
            opcode = Opcode.IPUT_BOOLEAN,
            definingClass = "this",
            type = "Z",
            location = MatchAfterWithin(5),
        ),
    ),
)

@Suppress("unused")
val musicBackgroundPlaybackPatch = patch(
    name = "Remove background playback restrictions",
    description = "Enables background audio playback when switching apps or turning off the screen, " +
        "including for restricted and kids tracks, toggleable from PatchLab Music Settings.",
    default = true,
) {
    category("Player")
    compatibleWith(*AppCompatibilities.youtubeMusic())
    dependsOn(patchLabMusicSettingsPatch)

    execute {
        MusicBackgroundPlaybackDisableFingerprint.method.apply {
            requireLocalRegisters(1)
            addInstructionsWithLabels(
                0,
                """
                    if-eqz p0, :orig_bg
                    invoke-static {}, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->isBackgroundPlayback()Z
                    move-result v0
                    if-eqz v0, :orig_bg
                    const/4 v0, 0x1
                    return v0
                    :orig_bg
                    nop
                """.trimIndent(),
            )
        }

        MusicKidsBackgroundPlaybackPolicyControllerFingerprint.method.apply {
            requireLocalRegisters(1)
            addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->isBackgroundPlayback()Z
                    move-result v0
                    if-eqz v0, :orig_kids
                    return-void
                    :orig_kids
                    nop
                """.trimIndent(),
            )
        }
    }
}
