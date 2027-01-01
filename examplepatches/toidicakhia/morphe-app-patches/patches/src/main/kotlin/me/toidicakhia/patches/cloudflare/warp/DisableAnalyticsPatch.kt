package me.toidicakhia.patches.cloudflare.warp

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.findMutableMethodOf
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import me.toidicakhia.patches.shared.Constants.WARP_COMPATIBILITY
import me.toidicakhia.patches.util.addMetaData

private const val ANALYTICS_SERVICE_PREFIX = "Lcom/cloudflare/app/domain/analytics/AnalyticsService\$"
private const val FUNCTION1 = "Lkotlin/jvm/functions/Function1;"
private const val GMS_MEASUREMENT_PREFIX = "Lcom/google/android/gms/internal/measurement/"

@Suppress("unused")
val disableAnalyticsPatch = patch(name = "Disable analytics / telemetry",
    description = "Disables Cloudflare analytics and Firebase event logging.", default = true) {
    compatibleWith(WARP_COMPATIBILITY)
    dependsOn(warpAboutPatch)
    dependsOn(warpExtraPatch)

    execute {
        document("AndroidManifest.xml").use { manifest ->
            manifest.addMetaData("firebase_data_collection_default_enabled", "false")
            manifest.addMetaData("firebase_analytics_collection_enabled", "false")
            manifest.addMetaData("firebase_performance_collection_enabled", "false")
            manifest.addMetaData("google_analytics_adid_collection_enabled", "false")
            manifest.addMetaData("google_analytics_automatic_screen_reporting_enabled", "false")
            manifest.addMetaData("firebase_sessions_enabled", "false")
        }

        // Direct FirebaseAnalytics calls in screens go through FirebaseAnalytics.a (zzdq).
        val measurementClass = mutableClassDefBy("Lcom/google/android/gms/internal/measurement/zzdq;")
        var patchedMeasurement = 0
        for (method in measurementClass.methods) {
            val isCandidate = method.returnType == "V" && (
                (method.name == "n" && method.parameterTypes.size == 4) ||
                    (method.name == "m" && method.parameterTypes.size == 3) ||
                    (method.name == "f" && method.parameterTypes.size == 3)
                )
            if (isCandidate) {
                method.addInstructions(0, "return-void")
                patchedMeasurement++
            }
        }
        if (patchedMeasurement == 0) {
            throw PatchException("Disable analytics / telemetry: zzdq entry points not found")
        }

        // Do not start the GMS measurement SDK from zzdq.<init>; it writes
        // measurement/appid preferences, schedules background events and registers
        // lifecycle callbacks. The rest of the SDK still expects the final fields
        // (tag, clock, listener list and the AppMeasurementSdk facade) to be set:
        // Firebase initializes AnalyticsConnectorImpl with zzdq.d and throws an NPE
        // if it is null. Stub-assign those fields and return before the bootstrap.
        val measurementCtor = measurementClass.methods.firstOrNull {
            it.name == "<init>" && it.parameterTypes.size == 2 && it.returnType == "V"
        } ?: throw PatchException("Disable analytics / telemetry: zzdq.<init> not found")
        val ctorInstructions = measurementCtor.implementation!!.instructions
        val superCallIndex = ctorInstructions.indexOfFirst { instruction ->
            instruction is ReferenceInstruction &&
                instruction.reference.toString().contains("Ljava/lang/Object;-><init>()V")
        }
        if (superCallIndex < 0) {
            throw PatchException("Disable analytics / telemetry: zzdq.<init> super call not found")
        }
        measurementCtor.addInstructions(
            superCallIndex + 1,
            """
                const-string v0, "FA"
                iput-object v0, p0, Lcom/google/android/gms/internal/measurement/zzdq;->a:Ljava/lang/String;
                sget-object v0, Lcom/google/android/gms/common/util/DefaultClock;->a:Lcom/google/android/gms/common/util/DefaultClock;
                iput-object v0, p0, Lcom/google/android/gms/internal/measurement/zzdq;->b:Lcom/google/android/gms/common/util/DefaultClock;
                new-instance v0, Ljava/util/ArrayList;
                invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V
                iput-object v0, p0, Lcom/google/android/gms/internal/measurement/zzdq;->e:Ljava/util/ArrayList;
                new-instance v0, Lcom/google/android/gms/measurement/api/AppMeasurementSdk;
                invoke-direct {v0, p0}, Lcom/google/android/gms/measurement/api/AppMeasurementSdk;-><init>(Lcom/google/android/gms/internal/measurement/zzdq;)V
                iput-object v0, p0, Lcom/google/android/gms/internal/measurement/zzdq;->d:Lcom/google/android/gms/measurement/api/AppMeasurementSdk;
                return-void
            """.trimIndent(),
        )

        // zzdq.i(zzdq$zza) dispatches work onto the (never created) executor service.
        // The queued tasks dereference fields the stub constructor leaves unset, so
        // make the dispatcher a no-op as well.
        val measurementDispatch = measurementClass.methods.firstOrNull {
            it.name == "i" &&
                it.parameterTypes.size == 1 &&
                it.parameterTypes[0] == "Lcom/google/android/gms/internal/measurement/zzdq\$zza;" &&
                it.returnType == "V"
        } ?: throw PatchException("Disable analytics / telemetry: zzdq.i(zzdq\$zza) not found")
        measurementDispatch.addInstructions(0, "return-void")

        // Firebase data transport is used by Messaging/analytics reporting. Return
        // an OK response without touching the network so nothing is uploaded.
        val cctBackend = mutableClassDefBy("Lcom/google/android/datatransport/cct/CctTransportBackend;")
        val sendMethod = cctBackend.methods.firstOrNull {
            it.name == "a" &&
                it.parameterTypes.size == 1 &&
                it.parameterTypes[0] == "Lcom/google/android/datatransport/runtime/backends/BackendRequest;" &&
                it.returnType == "Lcom/google/android/datatransport/runtime/backends/BackendResponse;"
        } ?: throw PatchException("Disable analytics / telemetry: CctTransportBackend.a not found")
        sendMethod.addInstructions(
            0,
            """
                const-wide/16 v0, 0x0
                invoke-static {v0, v1}, Lcom/google/android/datatransport/runtime/backends/BackendResponse;->e(J)Lcom/google/android/datatransport/runtime/backends/BackendResponse;
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )

        // Do not queue Firebase Messaging analytics events either.
        val messagingAnalytics = mutableClassDefBy("Lcom/google/firebase/messaging/MessagingAnalytics;")
        for (method in messagingAnalytics.methods) {
            val isLogEvent = method.returnType == "V" && (
                (method.name == "b" && method.parameterTypes.size == 1) ||
                    (method.name == "c" && method.parameterTypes.size == 2)
                )
            if (isLogEvent) {
                method.addInstructions(0, "return-void")
            }
        }

        // No-op the static bundle builder that enriches every telemetry event.
        AnalyticsServiceDispatchFingerprint.method.addInstructions(0, "return-void")

        // The Firebase dispatchers live in compiler-numbered lambdas of
        // AnalyticsService. Find them by interface and the GMS measurement call
        // instead of relying on class names like AnalyticsService$3 or $7.
        val targets = mutableListOf<Pair<String, Method>>()
        classDefForEach { classDef ->
            if (!classDef.type.startsWith(ANALYTICS_SERVICE_PREFIX)) {
                return@classDefForEach
            }

            if (classDef.interfaces.none { it == FUNCTION1 }) {
                return@classDefForEach
            }

            for (method in classDef.methods) {
                val matches = method.name == "invoke" &&
                    method.returnType == "Ljava/lang/Object;" &&
                    method.parameterTypes.size == 1 &&
                    method.implementation?.instructions?.any { instruction ->
                        instruction is ReferenceInstruction &&
                            (instruction.reference as? MethodReference)?.let { reference ->
                                reference.definingClass.startsWith(GMS_MEASUREMENT_PREFIX) && reference.name == "n"
                            } == true
                    } == true
                if (matches) {
                    targets.add(classDef.type to method)
                }
            }
        }

        if (targets.isEmpty()) {
            throw PatchException("Disable analytics / telemetry: no AnalyticsService Firebase dispatcher lambdas matched")
        }

        for ((classType, target) in targets) {
            mutableClassDefBy(classType).findMutableMethodOf(target).addInstructions(
                0,
                """
                    sget-object p1, Lkotlin/Unit;->a:Lkotlin/Unit;
                    return-object p1
                """.trimIndent(),
            )
        }
    }
}
