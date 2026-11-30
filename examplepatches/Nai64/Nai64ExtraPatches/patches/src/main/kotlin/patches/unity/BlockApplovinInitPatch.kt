package patches.unity

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger
import patches.universal.misc.noOpVoidInvoke

@Suppress("unused")
val blockApplovinInitPatch = bytecodePatch(
    name = "Block AppLovin Init",
    description = "Neutralizes this SDK's entry points so its calls do nothing.",
    default = false,
) {
    category("Unity")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Lcom/applovin/sdk/AppLovinSdk;",
            setOf("initialize", "reinitialize"),
        )
        if (patched > 0) logger.info("Block AppLovin Init: neutralized $patched call(s)")
        else logger.warning("Block AppLovin Init: no matching calls found. No changes applied.")
    }
}
