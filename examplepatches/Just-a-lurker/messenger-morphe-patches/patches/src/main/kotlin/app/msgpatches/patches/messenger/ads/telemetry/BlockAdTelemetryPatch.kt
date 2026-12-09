/*
 * Adapted from facebook-morphe-patches / Hushfacebook (GPL-3.0) for messenger-morphe-patches, 2026.
 */
package app.msgpatches.patches.messenger.ads.telemetry

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.msgpatches.patches.messenger.shared.EXTENSION_CLASSES
import app.msgpatches.patches.messenger.shared.holdsString
import app.msgpatches.patches.messenger.shared.mutableMethodOf
import app.msgpatches.patches.messenger.shared.neuterVoidMethods
import app.msgpatches.patches.messenger.shared.returnEarlyVoid
import app.msgpatches.patches.shared.Constants.COMPATIBILITY_MESSENGER
import com.android.tools.smali.dexlib2.iface.Method

private const val PATCH = "Block ad telemetry"
private const val LAT_STATUS_JOB = "Lcom/facebook/attribution/LatStatusJob;"
private const val AD_IMPRESSION_LIFECYCLE = "Lcom/meta/fb/fbsignalprocessing/adimpression/FBAdImpressionHostLifecycle;"
private const val REPORT_ADVERTISER_ID = "ReportAdvertiserIDMutation"
private const val PRIVACY_SANDBOX_URL = "https://www.facebook.com/privacy_sandbox/mobile/register/source?tracking_data="

@Suppress("unused")
val blockAdTelemetryPatch = bytecodePatch(
    name = PATCH,
    description = "Stops Messenger's Limit Ad Tracking reports, advertiser-ID GraphQL uploads, " +
        "Privacy Sandbox attribution pings, and ad impression lifecycle tracking.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)

    execute {
        if (neuterVoidMethods(LAT_STATUS_JOB) == 0) {
            throw PatchException("$PATCH: expected void methods in $LAT_STATUS_JOB, found 0")
        }
        if (neuterVoidMethods(AD_IMPRESSION_LIFECYCLE) == 0) {
            throw PatchException("$PATCH: expected void methods in $AD_IMPRESSION_LIFECYCLE, found 0")
        }

        val adIdSenders = mutableListOf<Method>()
        val privacySandboxSenders = mutableListOf<Method>()
        classDefForEach { classDef ->
            if (classDef.type.startsWith(EXTENSION_CLASSES)) return@classDefForEach
            for (method in classDef.methods) {
                if (method.returnType != "V" || method.implementation == null) continue
                if (holdsString(method, REPORT_ADVERTISER_ID)) adIdSenders += method
                if (holdsString(method, PRIVACY_SANDBOX_URL)) privacySandboxSenders += method
            }
        }
        if (adIdSenders.isEmpty()) {
            throw PatchException("$PATCH: expected at least one void method referencing $REPORT_ADVERTISER_ID, found 0")
        }
        if (privacySandboxSenders.isEmpty()) {
            throw PatchException("$PATCH: expected at least one void method referencing Privacy Sandbox URL, found 0")
        }
        adIdSenders.forEach { mutableMethodOf(it).returnEarlyVoid() }
        privacySandboxSenders.forEach { mutableMethodOf(it).returnEarlyVoid() }
    }
}
