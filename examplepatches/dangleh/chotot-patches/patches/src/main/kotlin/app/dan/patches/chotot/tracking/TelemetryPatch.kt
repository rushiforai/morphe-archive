package app.dan.patches.chotot.tracking

import app.dan.patches.chotot.settings.SETTINGS_CLASS
import app.dan.patches.chotot.settings.settingsPatch
import app.dan.patches.chotot.shared.Constants.COMPATIBILITY_CHOTOT
import app.dan.patches.chotot.shared.setManifestMetaData
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel

/**
 * Manifest defaults are "off" so nothing is collected before Application.onCreate() runs.
 * Everything is switched back on at runtime when the user allows telemetry:
 * - Firebase Analytics / Crashlytics: the app itself calls set*CollectionEnabled(true) in
 *   ChototApp.onCreate(); the hooks below pass the user's choice instead.
 * - Facebook automatic events: PatchSettings.init() re-enables them via FacebookSdk.
 */
private val telemetryManifestPatch = resourcePatch {
    execute {
        setManifestMetaData(
            "firebase_analytics_collection_enabled" to "false",
            "firebase_crashlytics_collection_enabled" to "false",
            "com.facebook.sdk.AutoLogAppEventsEnabled" to "false",
            "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false",
        )
    }
}

private fun BytecodePatchContext.skipIf(fingerprint: Fingerprint, getter: String) {
    val method = fingerprint.method
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $SETTINGS_CLASS->$getter()Z
            move-result v0
            if-eqz v0, :original
            return-void
        """,
        ExternalLabel("original", method.getInstruction(0)),
    )
}

@Suppress("unused")
val removeTelemetryPatch = bytecodePatch(
    name = "Remove telemetry",
    description = "Stops analytics, marketing attribution and crash-report uploads " +
        "(Chợ Tốt ECS/CTS, Firebase Analytics, Google Tag Manager forwarding, Airbridge, " +
        "Facebook App Events, Google Ads conversion tracking, Crashlytics). " +
        "Login, anti-fraud and Remote Config are not touched. Switchable at runtime in 'Cài đặt patch'.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CHOTOT)
    dependsOn(settingsPatch, telemetryManifestPatch)

    execute {
        // 1. In-house pipeline (ECS + GA engines). Also removes a runBlocking per event.
        skipIf(AnalyticsManagerLogFingerprint, "noTelemetry")

        // 2. Google Tag Manager fan-out to Airbridge, CTS, Facebook and OnFlow.
        TagProviderFingerprints.forEach { skipIf(it, "noTelemetry") }

        // 3. Facebook App Events sent by the app.
        skipIf(FacebookLoggerLogEventFingerprint, "noTelemetry")

        // 4. Firebase Analytics collection switch.
        SetAnalyticsCollectionEnabledFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p1}, $SETTINGS_CLASS->analyticsCollection(Z)Z
                move-result p1
            """,
        )

        // 5. Crashlytics collection switch (both overloads).
        SetCrashlyticsCollectionEnabledFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p1}, $SETTINGS_CLASS->crashCollection(Z)Z
                move-result p1
            """,
        )
        SetCrashlyticsCollectionEnabledBoxedFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p1}, $SETTINGS_CLASS->crashCollection(Ljava/lang/Boolean;)Ljava/lang/Boolean;
                move-result-object p1
            """,
        )

        // 6. Airbridge: keep deep links working, but do not auto-start event tracking.
        AirbridgeOptionBuilderBuildFingerprint.method.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $SETTINGS_CLASS->configureAirbridge(Ljava/lang/Object;)V",
        )
    }
}
