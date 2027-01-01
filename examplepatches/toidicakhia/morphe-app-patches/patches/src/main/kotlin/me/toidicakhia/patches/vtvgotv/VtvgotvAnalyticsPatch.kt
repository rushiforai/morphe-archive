package me.toidicakhia.patches.vtvgotv

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import me.toidicakhia.patches.shared.Constants.VTVGOTV_COMPATIBILITY
import me.toidicakhia.patches.util.addMetaData

private const val ANDROID_MANIFEST = "AndroidManifest.xml"

/**
 * Firebase reads these switches before the app process applies runtime
 * collection flags, so they stay effective even for SDK auto-events.
 *
 * The deactivated switches take precedence over the app's own
 * setAnalyticsCollectionEnabled(true) / setPerformanceCollectionEnabled(true)
 * calls, which otherwise override the *_enabled=false flags at startup.
 * Push messaging stays enabled because VTVgoFirebaseMessagingService still
 * needs Firebase Messaging.
 */
internal val vtvgotvAnalyticsManifestPatch = patch {
    execute {
        document(ANDROID_MANIFEST).use { document ->
            document.addMetaData("firebase_data_collection_default_enabled", "false")
            document.addMetaData("firebase_analytics_collection_enabled", "false")
            document.addMetaData("firebase_analytics_collection_deactivated", "true")
            document.addMetaData("firebase_crashlytics_collection_enabled", "false")
            document.addMetaData("firebase_performance_collection_enabled", "false")
            document.addMetaData("firebase_performance_collection_deactivated", "true")
            document.addMetaData("google_analytics_adid_collection_enabled", "false")
            document.addMetaData("google_analytics_ssaid_collection_enabled", "false")
        }
    }
}

@Suppress("unused")
val vtvgotvDisableAnalyticsPatch = patch(
    name = "Disable analytics / telemetry",
    description = "Disables the app event tracker, Sentry crash/trace reporting and Firebase Analytics collection while keeping Firebase Cloud Messaging push notifications.",
    default = true,
) {
    compatibleWith(VTVGOTV_COMPATIBILITY)
    dependsOn(vtvgotvAnalyticsManifestPatch)

    execute {
        // Every VTV analytics event funnels through Lr88;->a, which adds the
        // device/session identifiers and forwards to Firebase Analytics.
        TrackingEventFingerprint.matchSingle().method.returnEarly()

        // VTVgoApplication's Firebase startup lambda (Lpi8;->c) checks
        // Lpi1;->j() and, when collection looks disabled, runs an inlined
        // setCrashlyticsCollectionEnabled(true) that overrides
        // firebase_crashlytics_collection_enabled=false and turns Firebase
        // Sessions collection on. Report "already enabled" to that check so
        // the inlined override is skipped and the manifest false stays in
        // force for Crashlytics, Sessions and their upload paths.
        val crashlyticsStartup = CrashlyticsStartupEnableFingerprint.matchSingle().method
        val crashlyticsInstructions = crashlyticsStartup.implementation?.instructions
            ?: throw PatchException("VTV Go Crashlytics startup lambda has no implementation.")
        var patchedStartupCheck = false
        for (index in 0 until crashlyticsInstructions.size - 2) {
            val instruction = crashlyticsInstructions[index]
            if (instruction.opcode != Opcode.INVOKE_VIRTUAL) continue
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (reference.definingClass != "Lpi1;" || reference.name != "j" || reference.parameterTypes.isNotEmpty()) {
                continue
            }
            val moveResult = crashlyticsInstructions[index + 1]
            val branch = crashlyticsInstructions[index + 2]
            if (moveResult.opcode != Opcode.MOVE_RESULT || branch.opcode != Opcode.IF_EQ) continue
            val register = (moveResult as OneRegisterInstruction).registerA
            crashlyticsStartup.replaceInstruction(index + 1, "const/4 v$register, 0x1")
            patchedStartupCheck = true
            break
        }
        if (!patchedStartupCheck) {
            throw PatchException("VTV Go Crashlytics startup check not found in ${crashlyticsStartup.definingClass}->${crashlyticsStartup.name}.")
        }

        // The DI provider lambda for FirebaseAnalytics (Lac1;->l) queues
        // setAnalyticsCollectionEnabled(true) right after obtaining the
        // instance, overriding firebase_analytics_collection_enabled=false.
        // Flip its Boolean.TRUE to FALSE so the runtime API also keeps
        // analytics collection off.
        val analyticsProvider = FirebaseAnalyticsEnableFingerprint.matchSingle().method
        val analyticsInstructions = analyticsProvider.implementation?.instructions
            ?: throw PatchException("VTV Go FirebaseAnalytics provider lambda has no implementation.")
        val enableTaskIndex = (0 until analyticsInstructions.size).firstOrNull { index ->
            val reference = (analyticsInstructions[index] as? ReferenceInstruction)?.reference as? MethodReference
            reference?.definingClass == "Lko9;" && reference.name == "<init>" &&
                reference.parameterTypes.map { it.toString() } == listOf("Ldr9;", "Ljava/lang/Boolean;")
        } ?: throw PatchException("VTV Go analytics collection setter task not found.")
        val trueIndex = (enableTaskIndex - 1 downTo maxOf(0, enableTaskIndex - 12)).firstOrNull { index ->
            val instruction = analyticsInstructions[index]
            if (instruction.opcode != Opcode.SGET_OBJECT) return@firstOrNull false
            val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            reference?.definingClass == "Ljava/lang/Boolean;" && reference.name == "TRUE"
        } ?: throw PatchException("VTV Go analytics collection Boolean.TRUE not found.")
        val booleanRegister = (analyticsInstructions[trueIndex] as OneRegisterInstruction).registerA
        analyticsProvider.replaceInstruction(
            trueIndex,
            "sget-object v$booleanRegister, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;",
        )

        // VTVgoApplication calls SentryAndroid.init manually; disabling the SDK
        // in its options callback prevents any envelope transport from starting.
        SentryOptionsFingerprint.matchSingle().method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                invoke-virtual {p1, v0}, Lio/sentry/SentryOptions;->setEnabled(Z)V
                return-void
            """.trimIndent(),
        )
    }
}
