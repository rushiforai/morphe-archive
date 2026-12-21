package app.polishapps.patches.onet.telemetry

import app.morphe.patcher.patch.bytecodePatch
import app.polishapps.patches.onet.shared.CONFIG_PACKAGE
import app.polishapps.patches.onet.shared.pinFirstField
import app.polishapps.patches.poczta.shared.methodIn
import app.polishapps.patches.shared.Constants.COMPATIBILITY_ONET
import app.polishapps.patches.shared.prependReturn
import app.polishapps.patches.shared.privacyManifestPatch

private const val SENTRY = "Lpl/rasp/premium/onet/initializers/SentryInitializer;"
private const val BUGSEE = "Lpl/rasp/premium/onet/initializers/BugseeInitializer;"

private val manifestPatch = privacyManifestPatch(COMPATIBILITY_ONET)

@Suppress("unused")
val blockTelemetryPatch = bytecodePatch(
    name = "Block telemetry",
    description = "Blocks Ring Publishing (Onet) tracking, Branch attribution, Sentry crash reporting, Bugsee " +
        "screen recording and Firebase Analytics, and removes the advertising ID permissions. Push " +
        "notifications are left on.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ONET)

    dependsOn(manifestPatch)

    execute {
        // Both take the path the app already has for a configuration that leaves the SDK off.
        pinFirstField("${CONFIG_PACKAGE}RingPublishingTrackingConfig;") { "const/4 v$it, 0x0" }
        // BranchConfig.apiKey
        pinFirstField("${CONFIG_PACKAGE}BranchConfig;") { "const-string v$it, \"\"" }

        methodIn(SENTRY, "start") { method ->
            method.name == "initialize" && method.returnType == "V" && method.parameterTypes.isEmpty()
        }.prependReturn("return-void")

        // Every way of starting Bugsee ends in this method.
        methodIn(BUGSEE, "start") { method ->
            method.name == "doInitialize" && method.returnType == "V" && method.parameterTypes.size == 1
        }.prependReturn("return-void")
    }
}
