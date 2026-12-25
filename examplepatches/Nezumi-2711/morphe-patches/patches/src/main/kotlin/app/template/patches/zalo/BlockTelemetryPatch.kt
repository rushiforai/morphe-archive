package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

// Block telemetry (issue 117): Zalo's usage tracking ("ZaloAnalytics": sessions, screens, clicks and events kept in
// analytics.db, then uploaded) and Firebase Crashlytics. Zalo's qos and log hosts are left alone, calls and uploads
// depend on them.
private const val TELEMETRY = "Lapp/template/extension/zalo/privacy/Telemetry;"
private const val CRASHLYTICS = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;"
private val AD_ID_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
)

/** `zcv.c(time, config)`: turns the tracking on with the server's config. Skipped, it stays off as Zalo starts it. */
private object StartAnalyticsFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "Lorg/json/JSONObject;"),
    filters = listOf(string("sessions_tracking"), string("screens_tracking"), string("events_tracking")),
)

/** `cep`: calls the event tracker, which also stores events while the tracking is off. */
private object StoryViewEventFingerprint : Fingerprint(
    filters = listOf(string("story_view_tracking"), methodCall(
        parameters = listOf("L", "Ljava/lang/String;", "Ljava/lang/String;", "L", "L", "I"),
        returnType = "V",
    )),
)

/** `xg6.d(Context)`: turns Crashlytics on. */
private object StartCrashlyticsFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(methodCall(definingClass = CRASHLYTICS, name = "setCrashlyticsCollectionEnabled")),
)

private fun MutableMethod.returnWhenBlocked() = addInstructionsWithLabels(0, """
    invoke-static {}, $TELEMETRY->isBlocked()Z
    move-result v0
    if-eqz v0, :track
    return-void
""".trimIndent(), ExternalLabel("track", getInstruction(0)))

@Suppress("unused")
val blockTelemetryPatch = patch(
    name = "Block telemetry",
    description = "Adds a setting to stop Zalo's usage tracking and Crashlytics crash reports. On by default. " +
        "Always removes the two advertising ID permissions.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.BLOCK_TELEMETRY)

        document("AndroidManifest.xml").use { document ->
            val permissions = document.getElementsByTagName("uses-permission")
            val adId = (0 until permissions.length).map { permissions.item(it) as Element }
                .filter { it.getAttribute("android:name") in AD_ID_PERMISSIONS }
            check(adId.isNotEmpty()) { "Block telemetry: no advertising ID permission in the manifest" }
            adId.forEach { it.parentNode.removeChild(it) }
        }

        check(StartAnalyticsFingerprint.matchAll(1..1).size == 1)
        val startAnalytics = StartAnalyticsFingerprint.method

        // The tracker's two instance methods: the public one, and the one for events seen before the config arrives.
        val tracker = StoryViewEventFingerprint.matchAll(1..1).single().let { match ->
            val call = match.method.getInstruction<ReferenceInstruction>(match.instructionMatches.last().index)
            call.reference as MethodReference
        }
        val eventTypes = tracker.parameterTypes.map(CharSequence::toString).drop(1).take(4)
        val trackers = mutableClassDefBy(tracker.definingClass).methods.filter {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == eventTypes
        }
        check(trackers.size == 2) { "Block telemetry: expected 2 event trackers, found ${trackers.size}" }

        check(StartCrashlyticsFingerprint.matchAll(1..1).size == 1)
        val startCrashlytics = StartCrashlyticsFingerprint.method
        val enable = StartCrashlyticsFingerprint.instructionMatches.single().index
        val enabled = startCrashlytics.getInstruction<FiveRegisterInstruction>(enable).registerD
        // Zalo reuses the register for its own "started" flag, which must stay true or its queue of crashes keeps growing.
        startCrashlytics.addInstructions(enable, """
            invoke-static {v$enabled}, $TELEMETRY->sendCrashReports(Z)Z
            move-result v$enabled
        """.trimIndent())
        startCrashlytics.addInstructions(enable + 3, "const/4 v$enabled, 0x1")

        startAnalytics.returnWhenBlocked()
        trackers.forEach { it.returnWhenBlocked() }

        registerHooks(PatchId.BLOCK_TELEMETRY, startAnalytics, startCrashlytics, *trackers.toTypedArray())
        attachNezumiSettings("attachBlockTelemetry")
    }
}
