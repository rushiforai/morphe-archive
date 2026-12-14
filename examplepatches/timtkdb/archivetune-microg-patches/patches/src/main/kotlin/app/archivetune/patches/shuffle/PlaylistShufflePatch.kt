package app.archivetune.patches.shuffle

import app.archivetune.patches.shared.Constants.COMPATIBILITY_ARCHIVETUNE
import app.archivetune.patches.shared.archiveTuneExtensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.registersUsed

private const val EXTENSION_CLASS = "Lapp/archivetune/microg/extension/PlaylistShuffle;"

@Suppress("unused")
val playlistShufflePatch = patch(
    name = "Always show playlist shuffle",
    description = "Long playlists may take a while to start playing when shuffled.\n" +
        "Some YouTube playlists, such as your yearly Recap, open without a Shuffle button even though YouTube " +
        "offers shuffle for them. This adds the missing Shuffle button. Mixes still play in order.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ARCHIVETUNE)
    dependsOn(archiveTuneExtensionPatch)

    execute {
        // Right after the playlist page's PlaylistItem is constructed, hand it to the extension, which fills in a
        // shuffle option only if YouTube's page had none. The constructor's first register is the new object, so
        // a single range call works for any register number and needs no spare register.
        //
        //   invoke-direct/range {vX .. }, PlaylistItem-><init>(...)
        //   invoke-static/range {vX .. vX}, PlaylistShuffle->addMissingShuffle(Object)
        PlaylistPageItemFingerprint.let { fingerprint ->
            val match = fingerprint.instructionMatches[1]
            val register = match.instruction.registersUsed.firstOrNull()
                ?: throw PatchException("Could not read the PlaylistItem register in YouTube.playlist()")

            fingerprint.method.addInstructions(
                match.index + 1,
                "invoke-static/range { v$register .. v$register }, " +
                    "$EXTENSION_CLASS->addMissingShuffle(Ljava/lang/Object;)V",
            )
        }
    }
}
