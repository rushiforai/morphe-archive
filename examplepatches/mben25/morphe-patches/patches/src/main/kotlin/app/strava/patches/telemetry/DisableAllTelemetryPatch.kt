package app.strava.patches.telemetry

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.strava.patches.shared.BrazeInitFingerprint
import app.strava.patches.shared.Constants.COMPATIBILITY_STRAVA
import app.strava.patches.shared.FirstPartyAnalyticsFingerprint
import app.strava.patches.shared.SnowplowEmitterAddFingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import org.w3c.dom.Element

private val telemetryManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            val application = doc.getElementsByTagName("application").item(0) as Element

            // Auto-init providers and token receivers; Sentry is designed to no-op without init.
            val components = setOf(
                "io.sentry.android.core.SentryInitProvider",
                "io.sentry.android.core.SentryPerformanceProvider",
                "com.facebook.internal.FacebookInitProvider",
                "com.facebook.CurrentAccessTokenExpirationBroadcastReceiver",
                "com.facebook.AuthenticationTokenManager\$CurrentAuthenticationTokenChangedBroadcastReceiver",
            )
            val permissions = setOf(
                "android.permission.ACCESS_ADSERVICES_AD_ID",
                "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
                "com.google.android.gms.permission.AD_ID",
            )

            fun Element.children() = (0 until childNodes.length).map { childNodes.item(it) }.filterIsInstance<Element>()

            val removed = application.children().filter { it.getAttribute("android:name") in components }
            removed.forEach(application::removeChild)
            if (removed.size != components.size) {
                throw PatchException("Removed ${removed.size}/${components.size} tracker components; re-audit the manifest.")
            }
            manifest.children()
                .filter { it.tagName == "uses-permission" && it.getAttribute("android:name") in permissions }
                .forEach(manifest::removeChild)

            // Official switches; FCM push keeps working. 491.10 already ships the first one off.
            mapOf(
                "firebase_analytics_collection_enabled" to "false",
                "google_analytics_adid_collection_enabled" to "false",
                "com.facebook.sdk.AutoLogAppEventsEnabled" to "false",
                "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false",
            ).forEach { (name, value) ->
                val meta = application.children().firstOrNull { it.tagName == "meta-data" && it.getAttribute("android:name") == name }
                    ?: doc.createElement("meta-data").also {
                        it.setAttribute("android:name", name)
                        application.appendChild(it)
                    }
                meta.setAttribute("android:value", value)
            }
        }
    }
}

@Suppress("unused")
val disableAllTelemetryPatch = bytecodePatch(
    name = "Disable All Telemetry",
    description = "Blocks Strava's own analytics (Snowplow to c.strava.com) and every third-party " +
        "tracker: Braze, Embrace, Sentry, Facebook app events, Google Analytics, Iterable push " +
        "tracking and Mapbox telemetry. Also empties the advertising ID. Push notifications, " +
        "recording, maps and share links keep working.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_STRAVA)
    dependsOn(telemetryManifestPatch)

    execute {
        // First-party: Analytics.track(event) / track(id, event). Both feed the local debug cache
        // and the Snowplow tracker, so blocking them stops every Strava event at the source.
        val analytics = FirstPartyAnalyticsFingerprint.classDef
        val eventType = FirstPartyAnalyticsFingerprint.method.parameterTypes.last().toString()
        val tracks = analytics.methods.filter {
            it.returnType == "V" && it.parameterTypes.lastOrNull()?.toString() == eventType
        }
        if (tracks.size != 2) throw PatchException("Expected track(event) and track(id, event), found ${tracks.size}.")
        tracks.forEach { it.addInstructions(0, "return-void") }

        // Snowplow emitter intake: anything that still reaches the tracker is never queued or sent.
        SnowplowEmitterAddFingerprint.method.addInstructions(0, "return-void")

        // Braze: never configured, and the event forwarder / user binding become no-ops.
        BrazeInitFingerprint.classDef.methods
            .filter { it.returnType == "V" && it.name != "<init>" && !AccessFlags.STATIC.isSet(it.accessFlags) }
            .forEach { it.addInstructions(0, "return-void") }

        mutableClassDefBy("Lio/embrace/android/embracesdk/Embrace;").methods
            .first { it.name == "start" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;") }
            .addInstructions(0, "return-void")

        mutableClassDefBy("Lcom/facebook/appevents/AppEventsLogger;").methods
            .filter { it.name.startsWith("log") && it.returnType == "V" }
            .forEach { it.addInstructions(0, "return-void") }

        mutableClassDefBy("Lcom/google/android/gms/measurement/AppMeasurement;").methods
            .first { it.name == "logEventInternal" }
            .addInstructions(0, "return-void")

        // One choke point for Branch and Firebase: callers get an empty, limit-tracking id.
        val info = "Lcom/google/android/gms/ads/identifier/AdvertisingIdClient\$Info;"
        mutableClassDefBy("Lcom/google/android/gms/ads/identifier/AdvertisingIdClient;").methods
            .first { it.name == "getAdvertisingIdInfo" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;") }
            .addInstructions(
                0,
                """
                    new-instance v0, $info
                    const-string v1, ""
                    const/4 v2, 0x1
                    invoke-direct {v0, v1, v2}, $info-><init>(Ljava/lang/String;Z)V
                    return-object v0
                """.trimIndent(),
            )

        // Iterable push-open tracking: the service only reports the click, it opens nothing.
        mutableClassDefBy("Lcom/strava/iterable/IterableNotificationTrackingService;").methods
            .first { it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Intent;") && it.returnType == "V" }
            .addInstructions(0, "return-void")

        // Mapbox telemetry: deny events.mapbox.com so it is queued forever; tiles are untouched.
        mutableClassDefBy("Lcom/mapbox/common/module/okhttp/MapboxOkHttpService;").methods
            .first { it.name == "allowAlways" }
            .apply {
                addInstructionsWithLabels(
                    0,
                    """
                        const-string v0, "events.mapbox.com"
                        invoke-virtual {p1, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
                        move-result v0
                        if-eqz v0, :allow
                        const/4 v0, 0x0
                        return v0
                    """.trimIndent(),
                    ExternalLabel("allow", getInstruction(0)),
                )
            }
    }
}
