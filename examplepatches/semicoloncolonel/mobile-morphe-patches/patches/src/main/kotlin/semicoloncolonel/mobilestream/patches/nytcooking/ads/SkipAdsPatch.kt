package semicoloncolonel.mobilestream.patches.nytcooking.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import semicoloncolonel.mobilestream.patches.nytcooking.shared.Constants

// NYT Cooking 2.144.0 uses the same NYT ad library as the news app. Every ad
// slot asks the ad repository for its ad, and the fetch method first reads
// the app's "Google Ad Manager enabled" flag. When it is off, the repository
// stores its EmptyAd state, which a slot shows as nothing, and requests no ad.
// The patch sets the flag off right after it is read. The method is found by
// the consent preferences it sets before an ad request.
internal object AdRepositoryFetchFingerprint : Fingerprint(
    strings = listOf("gad_has_consent_for_cookies", "gad_rdp"),
    custom = { method, _ ->
        method.parameterTypes.size == 2 &&
            method.parameterTypes.first().toString() == "Ljava/lang/String;"
    },
)

@Suppress("unused")
val skipAdsPatch = bytecodePatch(
    name = "Skip ads",
    description = "Removes the ads from recipes and the app's feeds.",
) {
    category("Ads")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        AdRepositoryFetchFingerprint.method.apply {
            val instructions = implementation!!.instructions.toList()
            val flagRead = instructions.indexOfFirst { it.opcode == Opcode.IGET_BOOLEAN }
            if (flagRead < 0) throw PatchException("Ad Manager flag read not found")
            val register = (instructions[flagRead] as OneRegisterInstruction).registerA
            addInstruction(flagRead + 1, "const/16 v$register, 0x0")
        }
    }
}
