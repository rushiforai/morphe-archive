package io.gitlab.resurfacegroup.patches.tvpsport

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/*
 * The app always passes an ad tag to ExoPlayer, even an empty one, so removing the ad URL would only
 * make the IMA SDK fail. ExoPlayer's DefaultMediaSourceFactory plays media without ads when it has no
 * ads loader provider or no ad view provider. It reads both fields right before the app's code that
 * creates the ads loader, which R8 inlined there. The patch makes the later of the two null.
 */

private const val PREPARING_ADS_LOADER = "Preparing ads loader"

private object CreateMediaSourceFingerprint : Fingerprint(
    strings = listOf(
        PREPARING_ADS_LOADER,
        "Playing media without ads. Configure ad support by calling setAdsLoaderProvider and setAdViewProvider.",
    ),
)

@Suppress("unused")
val tvpSportTvDisableVideoAdsPatch = patch(
    name = "Disable video ads",
    description = "Removes the ads the app plays before and during videos and live streams. " +
        "Ads that are part of the broadcast picture stay.",
) {
    compatibleWith(TVP_SPORT_TV)

    execute {
        CreateMediaSourceFingerprint.method.apply {
            val adsLoaderIndex = CreateMediaSourceFingerprint.stringMatches
                .first { it.string == PREPARING_ADS_LOADER }.index
            val providerIndex = instructions.take(adsLoaderIndex).indexOfLast {
                it.opcode == Opcode.IGET_OBJECT &&
                    ((it as ReferenceInstruction).reference as FieldReference).definingClass == definingClass
            }
            if (providerIndex < 0) throw PatchException("No ads provider field read in $definingClass->$name")

            val register = (instructions[providerIndex] as TwoRegisterInstruction).registerA
            addInstruction(providerIndex + 1, "const/4 v$register, 0x0")
        }
    }
}
