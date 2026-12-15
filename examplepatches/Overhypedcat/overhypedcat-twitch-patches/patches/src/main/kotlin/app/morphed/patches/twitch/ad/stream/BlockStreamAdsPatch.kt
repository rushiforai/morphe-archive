package app.morphed.patches.twitch.ad.stream

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphed.patches.twitch.settings.patchSettingsPatch
import app.morphed.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import app.morphed.patches.twitch.shared.markIncluded
import app.morphed.patches.twitch.shared.playerHttpHookPatch
import app.morphed.patches.twitch.shared.addInstructionsBeforeReturn
import app.morphed.patches.twitch.shared.checkRegisterNotReused
import app.morphed.patches.twitch.shared.indicesOf
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val REFRESHER_CLASS = "Lapp/morphed/extension/twitch/patches/PlayerRefresher;"
private const val PLAYER = "Lcom/amazonaws/ivs/player/Player;"

@Suppress("unused")
val blockStreamAdsPatch = bytecodePatch(
    name = "Block stream ads",
    description = "Replaces ad-laden live playlists with ad-free ones from other player types, " +
        "and serves the ad empty when no clean playlist exists, so the stream holds its last picture.",
    default = true
) {
    compatibleWith(COMPATIBILITY_TWITCH)

    dependsOn(playerHttpHookPatch, patchSettingsPatch)
    extendWith("extensions/twitch.mpe")

    execute {
        markIncluded("adBlock")

        // Remember each player so it can be nudged back to the live edge after an ad break.
        CorePlayerImplConstructorFingerprint.method.apply {
            // Parameters fill the last registers; long and double ones take two.
            val parameterRegisters = parameters.sumOf { if (it.type == "J" || it.type == "D") 2 else 1 }
            val thisRegister = implementation!!.registerCount - parameterRegisters - 1
            checkRegisterNotReused(thisRegister)
            indicesOf(Opcode.RETURN_VOID).forEach { returnIndex ->
                addInstructionsBeforeReturn(
                    returnIndex,
                    "invoke-static/range { v$thisRegister .. v$thisRegister }, $REFRESHER_CLASS->register($PLAYER)V"
                )
            }
        }

        // Remember which surface each player draws on, so the "Blocking ads" label can find the
        // video of the stream being watched among all video views (previews included).
        CorePlayerImplSetSurfaceFingerprint.method.apply {
            val thisRegister = implementation!!.registerCount - 2
            addInstruction(
                0,
                "invoke-static/range { v$thisRegister .. v${thisRegister + 1} }, " +
                    "$REFRESHER_CLASS->onSurface($PLAYER Landroid/view/Surface;)V"
            )
        }
    }
}
