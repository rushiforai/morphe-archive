package app.template.patches.foodmandu.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_FOODMANDU

@Suppress("unused")
val spoofAdvertisingIdPatch = patch(
    name = "Spoof Foodmandu advertising ID",
    description = "Returns a spoofed Google Advertising ID with limit-ad-tracking enabled to reduce ad tracking and attribution fingerprinting.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FOODMANDU)

    execute {
        AdvertisingIdClientGetInfoFingerprint.method.addInstructions(
            0,
            """
                new-instance t0, Lcom/google/android/gms/ads/identifier/AdvertisingIdClient${'$'}Info;
                const-string t1, ""
                const/4 t2, 0x1
                invoke-direct { t0, t1, t2 }, Lcom/google/android/gms/ads/identifier/AdvertisingIdClient${'$'}Info;-><init>(Ljava/lang/String;Z)V
                return-object t0
            """.trimIndent(),
        )
    }
}
