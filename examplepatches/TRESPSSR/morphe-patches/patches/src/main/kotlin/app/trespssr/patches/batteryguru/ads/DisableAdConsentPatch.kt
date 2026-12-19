// Adapted under GPLv3 from https://github.com/sjshb57/Morphe-Patches
package app.trespssr.patches.batteryguru.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.trespssr.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val disableAdConsentPatch = patch(
    name = "Disable Ad Consent",
    description = "Disables the UMP advertising consent processing entry points.",
    default = true,
) {
    compatibleWith(AppCompatibilities.BATTERY_GURU)
    category("Ads")
    dependsOn(disableAdsPatch)

    execute {
        Fingerprint(
            returnType = "Z",
            parameters = listOf("Ljava/lang/String;", "Lorg/json/JSONObject;"),
            strings = listOf("UserMessagingPlatform", "written_values"),
        ).matchAll().single().method.returnEarly(false)
        Fingerprint(
            returnType = "V",
            parameters = listOf("Ljava/util/Queue;", "I", "I", "Ljava/lang/String;"),
            strings = listOf("UserMessagingPlatform", "com.google.android.gms.ads.APPLICATION_ID", "UMP_eids"),
        ).matchAll().single().method.returnEarly()
    }
}
