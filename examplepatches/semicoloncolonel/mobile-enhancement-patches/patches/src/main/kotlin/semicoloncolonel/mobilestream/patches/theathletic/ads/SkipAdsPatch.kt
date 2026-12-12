package semicoloncolonel.mobilestream.patches.theathletic.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import semicoloncolonel.mobilestream.patches.theathletic.shared.Constants

// The Athletic 13.160.0 has two kinds of ads.
//
// Banner and native ads in feeds and articles load through one static method
// that first reads whether the ad request has the privacy data it needs. When
// it does not, the app stores the slot as collapsed and requests no ad. The
// patch sets that flag off right after it is read. The method is found by the
// consent preferences it sets before an ad request.
internal object LoadAdFingerprint : Fingerprint(
    strings = listOf("gad_has_consent_for_cookies", "gad_rdp"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    custom = { method, _ ->
        method.parameterTypes.any { it.toString() == "Lcom/google/android/gms/ads/admanager/AdManagerAdView;" }
    },
)

// Video ads play before videos through Google IMA. The video player's play
// method takes the video's ad configuration and plays the video without an ad
// tag when it is null. The patch clears its copy of that argument. The method
// is found by the app's default ad unit.
internal object PlayVideoFingerprint : Fingerprint(
    strings = listOf("/29390238/nyt/theathletic"),
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.firstOrNull()?.toString() == "Landroid/view/ViewGroup;" },
)

@Suppress("unused")
val skipAdsPatch = bytecodePatch(
    name = "Skip ads",
    description = "Removes the ads from feeds and articles, and the video ads before videos.",
) {
    category("Ads")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        LoadAdFingerprint.method.apply {
            val instructions = implementation!!.instructions.toList()
            val flagRead = instructions.indexOfFirst { it.opcode == Opcode.IGET_BOOLEAN }
            if (flagRead < 0) throw PatchException("Ad privacy flag read not found")
            val register = (instructions[flagRead] as OneRegisterInstruction).registerA
            addInstruction(flagRead + 1, "const/16 v$register, 0x0")
        }

        PlayVideoFingerprint.method.apply {
            val implementation = implementation!!
            // p0 is `this`; the ad configuration is the second parameter (p2).
            val parameterRegisters = parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
            val adConfigRegister = implementation.registerCount - parameterRegisters + 1
            val instructions = implementation.instructions.toList()
            val copy = instructions.indexOfFirst {
                it.opcode in setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16) &&
                    (it as TwoRegisterInstruction).registerB == adConfigRegister
            }
            if (copy < 0) throw PatchException("Video ad configuration copy not found")
            val register = (instructions[copy] as TwoRegisterInstruction).registerA
            addInstruction(copy + 1, "const/16 v$register, 0x0")
        }
    }
}
