package io.github.bryceaspringfield.morphe.patches.reddit

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import io.github.bryceaspringfield.morphe.patches.reddit.Constants.COMPATIBILITY_REDDIT
import java.util.logging.Logger

private const val QUIC_EXTENSION_CLASS = "Lio/github/bryceaspringfield/morphe/extension/reddit/Network;"
private const val CRONET_ENGINE_BUILDER = "Lorg/chromium/net/CronetEngine\$Builder;"
private val quicLogger = Logger.getLogger("DisableQuicPatch")

private fun app.morphe.patcher.patch.BytecodePatchContext.disableQuicHook() {
    val method = mutableClassDefByOrNull(CRONET_ENGINE_BUILDER)?.methods?.firstOrNull {
        it.name == "enableQuic" && it.parameterTypes.map { p -> p.toString() } == listOf("Z") &&
                it.returnType == CRONET_ENGINE_BUILDER
    }
    if (method == null) {
        quicLogger.warning("Could not find CronetEngine.Builder.enableQuic; the Disable QUIC switch changes nothing")
        return
    }
    method.addInstructions(
        0,
        "invoke-static { p1 }, $QUIC_EXTENSION_CLASS->quicEnabled(Z)Z\nmove-result p1"
    )
    quicLogger.info("Disable QUIC: routed CronetEngine.Builder.enableQuic through the extension")
}

@Suppress("unused")
val disableQuicPatch = bytecodePatch(
    name = "Disable QUIC",
    description = "Adds a switch in Settings > Morphe, off by default, that keeps Reddit's network stack off " +
            "QUIC (HTTP/3), so its requests go over TCP.",
    default = true
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    dependsOn(keywordFilterSettingsPatch)

    finalize {
        enableFeature("network")
        disableQuicHook()
    }
}
