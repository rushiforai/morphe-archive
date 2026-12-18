package me.toidicakhia.patches.gnav.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import me.toidicakhia.patches.gnav.integrity.gnavBypassIntegrityPatch
import me.toidicakhia.patches.gnav.referencesDescriptorSubstring
import me.toidicakhia.patches.gnav.requireMinMatches
import me.toidicakhia.patches.gnav.stubReturnBoolean
import me.toidicakhia.patches.gnav.stubVoid
import me.toidicakhia.patches.shared.Constants.GNAV_COMPATIBILITY

internal object TrafficTraceEnabledFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("traffic-samples", "on"),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

internal object TrafficTraceCollectorFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("traffic-samples", "on"),
    custom = { method, _ ->
        method.referencesDescriptorSubstring("Ljava/util/concurrent/atomic/AtomicLong;->get()J") &&
            method.referencesDescriptorSubstring(
                "Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;",
            )
    },
)

internal object TrafficTraceUploadFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("/v1/traffic/trace"),
)

@Suppress("unused")
val gnavDisableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry & traffic traces",
    description = "Disables passive traffic sample collection and trace uploads without affecting Firebase Messaging or local crash logs.",
    default = false,
) {
    compatibleWith(GNAV_COMPATIBILITY)

    dependsOn(gnavBypassIntegrityPatch)

    execute {
        var collectionMatched = 0
        if (stubReturnBoolean(TrafficTraceEnabledFingerprint, false)) collectionMatched++
        if (stubVoid(TrafficTraceCollectorFingerprint)) collectionMatched++
        requireMinMatches("Traffic trace collection", collectionMatched, minRequired = 1)
        TrafficTraceUploadFingerprint.method.stubReturnBoolean(false)
    }
}
