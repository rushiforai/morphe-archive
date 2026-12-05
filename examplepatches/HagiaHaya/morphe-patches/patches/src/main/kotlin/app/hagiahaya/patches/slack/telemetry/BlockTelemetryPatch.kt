package app.hagiahaya.patches.slack.telemetry

import app.hagiahaya.patches.shared.Constants.COMPATIBILITY_SLACK
import app.hagiahaya.patches.shared.requireExtensionMethods
import app.hagiahaya.patches.slack.settings.addPatchedFeature
import app.hagiahaya.patches.slack.settings.settingsPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.p0Register

private const val EXTENSION_CLASS = "Lapp/hagiahaya/extension/slack/BlockTelemetryPatch;"

@Suppress("unused")
val blockTelemetryPatch = patch(
    name = "Block telemetry",
    description = "Adds an option to block the usage tracking, performance traces and crash reports " +
        "Slack sends to its servers and to Sentry.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SLACK)

    dependsOn(settingsPatch)

    execute {
        requireExtensionMethods(EXTENSION_CLASS, "checkRequest", "skipEvent", "skipSentry")
        addPatchedFeature("blockTelemetry")

        // Drop the events before they are stored for upload.
        TrackTelemetryEventFingerprint.method.apply {
            val register = findFreeRegister(0)
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $EXTENSION_CLASS->skipEvent()Z
                    move-result v$register
                    if-eqz v$register, :track
                    return-void
                    :track
                    nop
                """
            )
        }

        // Fail requests to the telemetry endpoints like requests without network access,
        // so Slack drops the events queued before blocking was turned on.
        InterceptorChainProceedFingerprint.method.apply {
            // p1 is the request, which the added code reads.
            val provider = getFreeRegisterProvider(0, 2, p0Register + 1)
            val url = provider.getFreeRegister4Bit()
            val host = provider.getFreeRegister4Bit()
            addInstructions(
                0,
                """
                    move-object/from16 v$url, p1
                    iget-object v$url, v$url, Lokhttp3/Request;->url:Lokhttp3/HttpUrl;
                    iget-object v$host, v$url, Lokhttp3/HttpUrl;->host:Ljava/lang/String;
                    invoke-virtual { v$url }, Lokhttp3/HttpUrl;->encodedPath()Ljava/lang/String;
                    move-result-object v$url
                    invoke-static { v$host, v$url }, $EXTENSION_CLASS->checkRequest(Ljava/lang/String;Ljava/lang/String;)V
                """
            )
        }

        ConditionallyInitializeSentryFingerprint.method.apply {
            val register = findFreeRegister(0)
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $EXTENSION_CLASS->skipSentry()Z
                    move-result v$register
                    if-eqz v$register, :initialize
                    return-void
                    :initialize
                    nop
                """
            )
        }
    }
}
