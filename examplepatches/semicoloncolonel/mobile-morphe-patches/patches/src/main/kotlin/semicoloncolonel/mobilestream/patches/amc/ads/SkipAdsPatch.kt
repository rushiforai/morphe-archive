package semicoloncolonel.mobilestream.patches.amc.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import semicoloncolonel.mobilestream.patches.amc.shared.Constants

private const val EXTENSION = "Lsemicoloncolonel/mobilestream/extension/amc/ads/AmcSkipAds;"

// AMC+ inserts ads server-side.
//
// 1.8.62.1 (Brightcove): every video is sent down the path AMC+ already uses
// for live and offline playback, which hands the Video to the player without
// an SSAIComponent, so no VMAP is requested and no ad pods are scheduled. The
// player UI already treats a null ssaiComponent as "no ad timeline". The
// true[X] and Brightline interactive ads come from those same ad pods.
//
// 3.10.0 and later (Doris, with Yospace or MediaTailor): the ads are stitched
// into the stream, so each ad is skipped as it starts through the player's own
// skip, which seeks to the end of the ad. See AmcSkipAds in the extension.
@Suppress("unused")
val skipAdsPatch = bytecodePatch(
    name = "Skip ads",
    description = "Removes the ad breaks in AMC+ videos, including the interactive ads.",
) {
    category("Ads")
    compatibleWith(Constants.COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    execute {
        val legacy = SetVideoToPlayerFingerprint.methodOrNull
        if (legacy != null) {
            legacy.addInstructions(
                0,
                """
                    iget-object v0, p0, Lcom/brightcove/player/appcompat/BrightcovePlayerFragment;->baseVideoView:Lcom/brightcove/player/view/BaseVideoView;
                    invoke-virtual {v0, p2}, Lcom/brightcove/player/view/BaseVideoView;->add(Lcom/brightcove/player/model/Video;)V
                    return-void
                """
            )
            return@execute
        }

        val constructor = ExoDorisConstructorFingerprint.methodOrNull
            ?: throw PatchException("Neither the Brightcove nor the Doris player was found in this AMC+ build.")

        // Register the player once it is fully built. The /range form works
        // whatever register p0 lands in.
        constructor.instructions
            .withIndex()
            .filter { it.value.opcode == Opcode.RETURN_VOID }
            .map { it.index }
            .reversed()
            .forEach { constructor.addInstruction(it, "invoke-static/range {p0 .. p0}, $EXTENSION->register(Ljava/lang/Object;)V") }

        HandleAdEventFingerprint.method.addInstruction(
            0,
            "invoke-static/range {p0 .. p1}, $EXTENSION->onAdEvent(Ljava/lang/Object;Ljava/lang/Object;)V",
        )

        AdConfigConstructorFingerprint.methodOrNull?.addInstruction(0, "const/4 p1, 0x0")
    }
}
