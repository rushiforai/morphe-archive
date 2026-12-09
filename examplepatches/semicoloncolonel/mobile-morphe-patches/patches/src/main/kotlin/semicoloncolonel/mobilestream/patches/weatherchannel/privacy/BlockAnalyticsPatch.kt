package semicoloncolonel.mobilestream.patches.weatherchannel.privacy

import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import semicoloncolonel.mobilestream.patches.shared.misc.forEachMatchingMethod
import semicoloncolonel.mobilestream.patches.shared.misc.isOptionOn
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly
import semicoloncolonel.mobilestream.patches.shared.privacy.blockTrackers
import semicoloncolonel.mobilestream.patches.shared.privacy.gatedAnalyticsKillSwitchesPatch
import semicoloncolonel.mobilestream.patches.shared.privacy.killAppsFlyer
import semicoloncolonel.mobilestream.patches.weatherchannel.shared.Constants

// ─────────────────────────────────────────────────────────────────────────────
// The Weather Channel 16.31.0. The app keeps its own class names, so each hook
// names the class it changes.
//
// Data sale: every privacy reader in the app (the app state, the privacy
// screen, and the Helios ad stack's privacy config) reads the "sale of data"
// and "sensitive data" consents through plain getters. They now read as
// declined. In the US the app treats sale of data as consented until you opt
// out, and that consent switches on LiveRamp, UID2, Optable, TransUnion and
// IQVIA identity matching, Prebid identity modules, Taboola, and the data
// sent to mParticle and Hightouch. TransUnion and IQVIA act only on an
// explicit true, and TransUnion clears its stored identities on false.
//
// Location: AnalyticsService implementations receive the device location
// (setDeviceLocation) and mParticle starts its own GPS tracking
// (enableLocationTracking). Every implementation of both now does nothing.
// MoEngage's geofence monitoring does not start. The app's own location use
// (forecast, radar, and background location for alerts) is not touched.
//
// Analytics (off by default): the shared kill switches and tracker host
// blocklist, plus AppsFlyer never starting. The app keeps OkHttp's public
// API, so both blocking layers apply.
// ─────────────────────────────────────────────────────────────────────────────

private const val ANALYTICS_SERVICES = "Lcom/weather/corgikit/analytics/analytics/service/"
private const val APP_STATE_LOCATION = "Lcom/weather/corgikit/context/AppState\$Location;"
private const val CONTINUATION = "Lkotlin/coroutines/Continuation;"
private const val MOENGAGE_GEOFENCING = "Lcom/weather/corgikit/analytics/analytics/service/MainMoEngageGeoFencingSdkInternal;"

private const val RETURN_UNIT = "sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;\nreturn-object v0"

// Classes whose getters for these consent fields now return false.
private val consentHolders = listOf(
    "Lcom/weather/corgikit/context/AppState;",
    "Lcom/weather/corgikit/context/PrivacyState;",
    "Lcom/weather/corgikit/context/PrivacyCardState;",
    "Lcom/weather/helios/config/HeliosConfig\$PrivacyConfig;",
)
private val declinedConsents = setOf("saleOfDataConsent", "sensitiveDataConsent")

// A getter: no parameters, and a body of only "iget this.field" and a return.
private fun Method.consentFieldRead(definingClass: String): FieldReference? {
    if (parameterTypes.isNotEmpty()) return null
    val instructions = implementation?.instructions?.toList() ?: return null
    if (instructions.size != 2) return null
    val read = instructions[0]
    if (read.opcode != Opcode.IGET_BOOLEAN && read.opcode != Opcode.IGET_OBJECT) return null
    if (instructions[1].opcode != Opcode.RETURN && instructions[1].opcode != Opcode.RETURN_OBJECT) return null
    val field = (read as ReferenceInstruction).reference as FieldReference
    return field.takeIf { it.definingClass == definingClass && it.name in declinedConsents }
}

private fun BytecodePatchContext.declineDataSale() {
    consentHolders.forEach { holder ->
        val classDef = mutableClassDefBy(holder)
        val getters = classDef.methods.filter { it.consentFieldRead(holder) != null }
        if (getters.isEmpty()) throw PatchException("No consent getters found in $holder")
        getters.forEach { method ->
            when (method.consentFieldRead(holder)!!.type) {
                "Z" -> method.returnEarly("const/4 v0, 0x0\nreturn v0")
                "Ljava/lang/Boolean;" ->
                    method.returnEarly("sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;\nreturn-object v0")
                else -> throw PatchException("Unexpected consent type in $holder->${method.name}")
            }
        }
    }
}

private fun Method.isLocationHandoff(): Boolean {
    if (implementation == null) return false
    val params = parameterTypes.map { it.toString() }
    return (name == "setDeviceLocation" && params == listOf(APP_STATE_LOCATION, CONTINUATION)) ||
        (name == "enableLocationTracking" && params == listOf(CONTINUATION))
}

private fun BytecodePatchContext.stopLocationSharing() {
    val count = forEachMatchingMethod(
        classFilter = { it.type.startsWith(ANALYTICS_SERVICES) },
        methodFilter = { it.isLocationHandoff() },
    ) { it.returnEarly(RETURN_UNIT) }
    // AnalyticsService's defaults, mParticle, Hightouch, and MoEngage.
    if (count < 3) throw PatchException("Found only $count analytics location methods")

    mutableClassDefBy(MOENGAGE_GEOFENCING).methods
        .filter { it.name == "startGeofenceMonitoring" && it.returnType == "V" }
        .ifEmpty { throw PatchException("MoEngage geofence start not found") }
        .forEach { it.returnEarly("return-void") }
}

@Suppress("unused")
val blockAnalyticsPatch: BytecodePatch = bytecodePatch(
    name = "Block analytics & tracking",
    description = "Blocks the tracking you choose in the patch options.",
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(gatedAnalyticsKillSwitchesPatch { isOptionOn(blockAnalyticsPatch, "analytics") })

    extendWith("extensions/extension.mpe")

    booleanOption(
        key = "analytics",
        default = false,
        title = "Analytics and tracking services",
        description = "Stops the app's analytics, ad measurement, and marketing services.",
    )
    booleanOption(
        key = "dataSale",
        default = true,
        title = "Opt out of data sale & sharing",
        description = "Keeps the app opted out of the sale of your data and the use of sensitive data.",
    )
    booleanOption(
        key = "locationTracking",
        default = true,
        title = "Location tracking",
        description = "Stops the app from giving your location to mParticle, Hightouch, and MoEngage.",
    )

    execute {
        if (isOptionOn(blockAnalyticsPatch, "dataSale")) declineDataSale()
        if (isOptionOn(blockAnalyticsPatch, "locationTracking")) stopLocationSharing()
        if (isOptionOn(blockAnalyticsPatch, "analytics")) {
            killAppsFlyer()
            blockTrackers()
        }
    }
}
