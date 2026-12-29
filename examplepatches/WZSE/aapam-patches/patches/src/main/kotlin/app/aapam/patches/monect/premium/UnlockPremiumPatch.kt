package app.aapam.patches.monect.premium

import app.aapam.patches.monect.shared.Constants
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks full Premium VIP status across Monect PC Link TV, enabling 4K/2K/1080p remote desktop streaming, up to 10 hosts, unlimited file transfers, custom screen casting ratios, and removing all ads.",
) {
    compatibleWith(Constants.COMPATIBILITY_MONECT_TV)

    execute {
        // 1. Force Config.isPremium() -> true (0x1)
        mutableClassDefByOrNull("Lcom/monect/core/Config;")?.let { configClass ->
            configClass.methods.forEach { method ->
                if (method.name == "isPremium" && method.returnType == "Z") {
                    method.returnEarly(true)
                }
            }
        }

        // 2. Force LoggedInUser.isPremium() -> true (0x1)
        mutableClassDefByOrNull("Lcom/monect/core/data/model/LoggedInUser;")?.let { userClass ->
            userClass.methods.forEach { method ->
                if (method.name == "isPremium" && method.returnType == "Z") {
                    method.returnEarly(true)
                }
            }
        }
    }
}
