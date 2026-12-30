package app.gwp.patches.privacy

import app.gwp.patches.shared.Constants.COMPATIBILITY_GEMINI
import app.gwp.patches.shared.Constants.COMPATIBILITY_GOOGLE
import app.gwp.patches.shared.Constants.GOOGLE_PACKAGE
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction20t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21s
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.w3c.dom.Element
import java.util.logging.Logger

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val CLEARCUT_ANCHOR = "Error building the LogEventParcelable."
private const val CLIENT_TELEMETRY_INTERFACE = "com.google.android.gms.common.internal.service.IClientTelemetryService"
private const val STATUS = "Lcom/google/android/gms/common/api/Status;"
private const val PENDING_RESULT = "Lcom/google/android/gms/common/api/internal/BasePendingResult;"
private const val MEASUREMENT = "com.google.android.gms.measurement."
private const val RENDER_CRASH_REPORTER =
    "Lcom/google/android/libraries/multiplatform/elements/runtime/RenderNextCrashReporter;"

private val telemetryComponents = setOf(
    "com.google.android.libraries.performance.primes.transmitter.LifeboatReceiver",
    "com.google.android.libraries.gemini.installreferrer.service.InstallReferrerEndpointService",
    "com.google.android.libraries.search.lens.federatedanalytics.ExampleStoreService",
    "${MEASUREMENT}AppMeasurementReceiver",
    "${MEASUREMENT}AppMeasurementService",
    "${MEASUREMENT}AppMeasurementJobService",
)

private val advertisingPermissions = setOf(
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
    "android.permission.ACCESS_ADSERVICES_AD_SELECTION",
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.gms.permission.AD_ID_NOTIFICATION",
    "app.morphe.android.gms.permission.AD_ID",
    "app.revanced.android.gms.permission.AD_ID",
    "app.morphe.android.gms.permission.AD_ID_NOTIFICATION",
    "app.revanced.android.gms.permission.AD_ID_NOTIFICATION",
)

private fun Instruction.stringValue(): String? =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun Instruction.methodReference(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

private fun isSuccessfulDrop(instructions: List<Instruction>, index: Int): Boolean {
    val branch = instructions[index]
    val status = instructions[index + 1]
    val complete = instructions[index + 2]
    val field = (status as? ReferenceInstruction)?.reference as? FieldReference
    val callback = (complete as? ReferenceInstruction)?.reference as? MethodReference
    return branch.opcode == Opcode.IF_NEZ && (branch as OffsetInstruction).codeOffset == 8 &&
        status.opcode == Opcode.SGET_OBJECT && field?.definingClass == STATUS &&
        field.type == STATUS && field.name == "a" &&
        complete.opcode == Opcode.INVOKE_VIRTUAL && callback?.definingClass == PENDING_RESULT &&
        callback.returnType == "V" && instructions[index + 3].opcode == Opcode.RETURN_VOID
}

@Suppress("unused")
val disableClientTelemetryPatch = patch(
    name = "Disable client telemetry",
    description = "Drops Clearcut and Google Play services client telemetry events, disables Primes crash uploads, " +
        "Cronet telemetry, RenderNext crash metadata, measurement and install attribution. " +
        "Removes advertising ID and attribution permissions, disables Lens federated analytics, and opts out of Firebase reporting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GEMINI, COMPATIBILITY_GOOGLE)

    execute {
        val target = classDefByStrings(CLEARCUT_ANCHOR, StringComparisonType.EQUALS)
            .flatMap { classDef ->
                classDef.methods.filter { method ->
                    method.returnType == "V" &&
                        method.implementation?.instructions?.any { it.stringValue() == CLEARCUT_ANCHOR } == true
                }
            }.singleOrNull() ?: throw PatchException("Expected one Clearcut log-event method")
        val body = target.implementation!!.instructions.toList()
        // Use Clearcut's existing successful drop path so callers still receive their completion.
        val firstBranch = body.indexOfFirst { it.opcode == Opcode.IF_NEZ }
        if (firstBranch !in 1 until body.size - 3 ||
            body[firstBranch - 1].opcode != Opcode.MOVE_RESULT_OBJECT || !isSuccessfulDrop(body, firstBranch)
        ) {
            throw PatchException("Could not verify the Clearcut successful drop path")
        }
        val method = mutableClassDefBy(target.definingClass).methods.single {
            it.name == target.name && it.parameterTypes == target.parameterTypes && it.returnType == target.returnType
        }
        val register = (body[firstBranch] as OneRegisterInstruction).registerA
        // Preserve instruction width and leave the original callback and return instructions intact.
        method.replaceInstruction(firstBranch, BuilderInstruction21s(Opcode.CONST_16, register, 0))

        val proxy = classDefByStrings(CLIENT_TELEMETRY_INTERFACE, StringComparisonType.EQUALS)
            .singleOrNull { classDef ->
                classDef.methods.any { constructor ->
                    constructor.name == "<init>" && constructor.parameterTypes == listOf("Landroid/os/IBinder;") &&
                        constructor.implementation?.instructions?.any {
                            it.stringValue() == CLIENT_TELEMETRY_INTERFACE
                        } == true
                }
            } ?: throw PatchException("Expected one client telemetry Binder proxy")

        // Match the isolated telemetry branch even when R8 merges it with other Binder operations.
        val routes = mutableListOf<Triple<Method, Int, Int>>()
        classDefForEach { classDef ->
            for (candidate in classDef.methods) {
                if (candidate.returnType != "V" || candidate.parameterTypes.size != 2 ||
                    candidate.parameterTypes.first() != "Ljava/lang/Object;"
                ) continue
                val instructions = candidate.implementation?.instructions?.toList() ?: continue
                for (index in 3 until instructions.size - 8) {
                    if (instructions[index].opcode != Opcode.CHECK_CAST ||
                        ((instructions[index] as ReferenceInstruction).reference as TypeReference).type != proxy.type
                    ) continue
                    val writer = instructions[index + 4].methodReference()
                    val transaction = (index + 5..index + 6).firstOrNull { position ->
                        instructions[position].methodReference()?.parameterTypes == listOf("I", "Landroid/os/Parcel;")
                    } ?: continue
                    val completion = instructions.drop(transaction + 1).take(4).firstOrNull {
                        it.methodReference()?.parameterTypes == listOf("Ljava/lang/Object;")
                    }?.methodReference()
                    // The Google app reads a static field after the client cast. The launcher goes straight to getService.
                    val clientCast = if (index > 3 && instructions[index - 3].opcode == Opcode.SGET) index - 4 else index - 3
                    if (instructions[clientCast].opcode == Opcode.CHECK_CAST &&
                        instructions[index - 2].methodReference()?.returnType == "Landroid/os/IInterface;" &&
                        instructions[index - 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
                        instructions[index + 1].methodReference()?.returnType == "Landroid/os/Parcel;" &&
                        writer?.parameterTypes == listOf("Landroid/os/Parcel;", "Landroid/os/Parcelable;") &&
                        completion?.returnType == "V"
                    ) {
                        routes += Triple(candidate, clientCast, transaction + 1)
                    }
                }
            }
        }
        val (sender, start, done) = routes.singleOrNull()
            ?: throw PatchException("Expected one client telemetry send path, found ${routes.size}")
        val senderMethod = mutableClassDefBy(sender.definingClass).methods.single {
            it.name == sender.name && it.parameterTypes == sender.parameterTypes && it.returnType == "V"
        }
        val completed = senderMethod.implementation!!.newLabelForIndex(done)
        senderMethod.replaceInstruction(start, BuilderInstruction20t(Opcode.GOTO_16, completed))

        val isGoogleApp = packageMetadata.packageName == GOOGLE_PACKAGE
        if (isGoogleApp) {
            val crashReporter = mutableClassDefBy(RENDER_CRASH_REPORTER).methods.singleOrNull {
                it.name == "interceptFatalCrash" && it.parameterTypes == listOf("Ljava/lang/Throwable;") &&
                    it.returnType == "V" && it.implementation?.instructions?.any { instruction ->
                        instruction.methodReference()?.name == "jniGetCrashMetadata"
                    } == true
            } ?: throw PatchException("Could not verify the RenderNext crash metadata callback")
            // Skip diagnostic collection here. The caller still owns uncaught exception handling.
            crashReporter.addInstruction(0, "return-void")
        }

        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as Element
            for (tag in listOf("receiver", "service")) {
                val components = application.getElementsByTagName(tag)
                for (index in 0 until components.length) {
                    val component = components.item(index) as Element
                    if (component.getAttributeNS(ANDROID_NS, "name") in telemetryComponents) {
                        component.setAttributeNS(ANDROID_NS, "android:enabled", "false")
                    }
                }
            }
            manifest.removePermissions(advertisingPermissions)
            val values = application.getElementsByTagName("meta-data")
            val metadata = (0 until values.length).map { values.item(it) as Element }
            val cronet = metadata.singleOrNull {
                it.getAttributeNS(ANDROID_NS, "name") == "android.net.http.EnableTelemetry" &&
                    (it.parentNode as? Element)?.getAttributeNS(ANDROID_NS, "name") == "android.net.http.MetaDataHolder"
            } ?: throw PatchException("Expected one Cronet telemetry setting")
            cronet.setAttributeNS(ANDROID_NS, "android:value", "false")

            val privacyFlags = mapOf(
                "firebase_analytics_collection_deactivated" to "true",
                "firebase_crashlytics_collection_enabled" to "false",
                "firebase_performance_collection_deactivated" to "true",
                "google_analytics_adid_collection_enabled" to "false",
                "google_analytics_automatic_screen_reporting_enabled" to "false",
                "google_analytics_default_allow_analytics_storage" to "false",
                "google_analytics_default_allow_ad_storage" to "false",
                "google_analytics_default_allow_ad_user_data" to "false",
                "google_analytics_default_allow_ad_personalization_signals" to "false",
                "delivery_metrics_exported_to_big_query_enabled" to "false",
            )
            for ((flag, value) in privacyFlags) {
                val entry = metadata.firstOrNull {
                    it.parentNode == application && it.getAttributeNS(ANDROID_NS, "name") == flag
                } ?: manifest.createElement("meta-data").also { application.appendChild(it) }
                entry.setAttributeNS(ANDROID_NS, "android:name", flag)
                entry.removeAttributeNS(ANDROID_NS, "resource")
                entry.setAttributeNS(ANDROID_NS, "android:value", value)
            }
        }
        Logger.getLogger("DisableClientTelemetryPatch").info(
            "Activated Clearcut's drop path, skipped the client telemetry transaction, and disabled Cronet and manifest telemetry"
        )
    }
}
