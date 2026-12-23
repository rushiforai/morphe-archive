package app.x70ny0.patches.opto

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.*
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

// a/a and m2/r are the app's own config and ad helpers (obfuscated, pinned to 4.6.3).
@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Turns off the IMA preroll and the ad tag, the Android TV inactivity ads, and " +
        "stops the Google Mobile Ads SDK from starting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_OPTO)

    execute {
        // Android TV inactivity ads: The "tvAdsEnabled" config flag always reads false.
        returnFalse("La/a;", "p", "Ljava/util/HashMap;")

        // "Has an ad tag" gate always answers no, so the IMA plugin is never configured.
        returnFalse("Lm2/r;", "g", "Ljava/lang/String;")

        // IMA config: setAlwaysStartWithPreroll(false). The same register feeds the later
        // setAdAttribution call, which is turned off the same way.
        method(
            "Lm2/r;",
            "c",
            "Lcom/kaltura/playkit/plugins/ima/IMAConfig;",
            "Ljava/lang/String;",
        ).apply {
            val constIndex = indexOfOnly("setAlwaysStartWithPreroll") {
                it.callsMethod("setAlwaysStartWithPreroll")
            } - 1
            expect(constIndex, "const/4") { it.opcode == Opcode.CONST_4 }
            val register = getInstruction<OneRegisterInstruction>(constIndex).registerA
            replaceInstruction(constIndex, "const/4 v$register, 0x0")
        }

        // Google Mobile Ads never initialises.
        noOp(
            "Lcom/google/android/gms/ads/MobileAdsInitProvider;",
            "attachInfo",
            "Landroid/content/Context;",
            "Landroid/content/pm/ProviderInfo;",
        )
        noOp("Lcom/google/android/gms/ads/MobileAds;", "initialize", "Landroid/content/Context;")
        noOp(
            "Lcom/google/android/gms/ads/MobileAds;",
            "initialize",
            "Landroid/content/Context;",
            "Lcom/google/android/gms/ads/initialization/OnInitializationCompleteListener;",
        )
    }
}
