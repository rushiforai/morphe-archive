package patches.unity

import app.morphe.patcher.patch.bytecodePatch
import java.util.logging.Logger
import patches.universal.misc.noOpVoidInvoke

@Suppress("unused")
val blockApplovinMediationDebuggerPatch = bytecodePatch(
    name = "Block AppLovin Mediation Debugger",
    default = false,
) {
    category("Unity")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        val patched = noOpVoidInvoke(
            "Lcom/applovin/sdk/AppLovinSdk;",
            setOf("showMediationDebugger", "showCreativeDebugger"),
        )
        if (patched > 0) logger.info("Block AppLovin Mediation Debugger: neutralized $patched call(s)")
        else logger.warning("Block AppLovin Mediation Debugger: no matching calls found. No changes applied.")
    }
}
