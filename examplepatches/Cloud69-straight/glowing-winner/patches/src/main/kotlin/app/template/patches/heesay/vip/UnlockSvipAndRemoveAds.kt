package app.template.patches.heesay.vip

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val unlockSvipPatch = bytecodePatch(
    name = "Unlock SVIP & Remove Ads",
    description = "Forces SVIP status (v.a() = 1) to hide SVIP banners, clear local ads, and bypass client-side SVIP paywalls.",
) {
    compatibleWith(
        Compatibility(
            packageName = "com.blued.international",
            name = "HeeSay",
        )
    )

    execute {
        // 1. Force com.heesay.live_sdk.live_core.utils.v.a() to always return 1 (SVIP)
        mutableClassDefByOrNull("Lcom/heesay/live_sdk/live_core/utils/v;")?.let { clazz ->
            clazz.methods.firstOrNull { method ->
                method.name == "a" &&
                    method.parameters.isEmpty() &&
                    method.returnType == "I"
            }?.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """
            )
        }

        // 2. Also force VipConfigManager$a.d(), f(), and h() to return true as a fallback
        mutableClassDefByOrNull("Lcom/blued/international/ui/vip/util/VipConfigManager\$a;")?.let { clazz ->
            listOf("d", "f", "h").forEach { targetName ->
                clazz.methods.firstOrNull { method ->
                    method.name == targetName &&
                        method.parameters.isEmpty() &&
                        method.returnType == "Z"
                }?.addInstructions(
                    0,
                    """
                        const/4 v0, 0x1
                        return v0
                    """
                )
            }
        }
    }
}
