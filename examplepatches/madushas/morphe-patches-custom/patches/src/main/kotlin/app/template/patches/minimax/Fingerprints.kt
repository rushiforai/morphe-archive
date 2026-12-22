package app.template.patches.minimax

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue

/*
 * MiniMax's app classes are R8-remapped between releases: 4.26.1 moved every
 * obfuscated owner used by 4.25.0 (`LUa/c;` -> `Lcb/c;`, `LQi/d;` -> `Lci/d;`,
 * `LI5/p;` -> `LJ5/p;`, ...). These fingerprints therefore match the stable
 * behaviour/strings/descriptors of each target method instead of one release's
 * class names. They still fail closed because a required anchor throws when no
 * method matches; Matching is per-method and only scans a class after a cheap
 * signature/name check.
 */

internal const val MINIMAX_SENSORS_URL =
    "https://sensorsdata.glowapp.vip:8106/sa?project=MiniMaxAgent"
private const val MINIMAX_MEERKAT_CHANNEL = "QaiwoHzGmobenrPehiEbUK"
private const val MINIMAX_MEERKAT_APP_ID = "1994016611535298"
private const val MINIMAX_EVENT_SENDER = "Event-Sender"
private const val MINIMAX_SENSORS_API = "Lcom/sensorsdata/analytics/android/sdk/SensorsDataAPI;"
private const val MINIMAX_WEB_TRACK_EVENTS = "trackEvents"
private const val MINIMAX_OFFLINE_BUNDLE_METHOD = "getForceUseAssetsBundleList"
internal const val MINIMAX_GOOGLE_SIGNATURE_VERIFIER = "GoogleSignatureVerifier"
internal const val MINIMAX_GOOGLE_PLAY_SERVICES_UTIL = "GooglePlayServicesUtil"
internal const val SERIALIZED_NAME_ANNOTATION = "Lcom/google/gson/annotations/SerializedName;"

internal fun Method.parameterDescriptors(): List<String> = parameterTypes.map { it.toString() }

internal fun Method.stringLiterals(): Set<String> {
    val values = linkedSetOf<String>()
    val instructions = implementation?.instructions ?: return values
    for (instruction in instructions) {
        val reference = (instruction as? ReferenceInstruction)?.reference as? StringReference
            ?: continue
        values += reference.string
    }
    return values
}

internal fun Method.methodReferences(): List<MethodReference> {
    val references = mutableListOf<MethodReference>()
    val instructions = implementation?.instructions ?: return references
    for (instruction in instructions) {
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            ?: continue
        references += reference
    }
    return references
}

internal fun ClassDef.stringLiterals(): Set<String> {
    val values = linkedSetOf<String>()
    fields.forEach { field ->
        (field.initialValue as? StringEncodedValue)?.let { values += it.value }
        field.annotations.forEach { annotation ->
            annotation.elements.forEach { element ->
                (element.value as? StringEncodedValue)?.let { values += it.value }
            }
        }
    }
    annotations.forEach { annotation ->
        annotation.elements.forEach { element ->
            (element.value as? StringEncodedValue)?.let { values += it.value }
        }
    }
    methods.forEach { method -> values += method.stringLiterals() }
    return values
}

internal fun ClassDef.hasLiteral(value: String): Boolean = value in stringLiterals()

internal fun ClassDef.hasFieldAnnotationValue(annotationType: String, value: String): Boolean =
    fields.any { field ->
        field.annotations.any { annotation ->
            annotation.type == annotationType && annotation.elements.any { element ->
                (element.value as? StringEncodedValue)?.value == value
            }
        }
    }

internal fun Method.isBridgeOrSynthetic(): Boolean =
    (accessFlags and (AccessFlags.BRIDGE.value or AccessFlags.SYNTHETIC.value)) != 0

internal fun Method.hasParameters(vararg descriptors: String): Boolean =
    parameterDescriptors() == descriptors.toList()

// Verified against 4.25.0 (`LUa/c;->e()V`) and 4.26.1 (`Lcb/c;->e()V`).
internal fun matchesMiniMaxBootGuard(method: Method, classDef: ClassDef): Boolean {
    if (method.name != "e" || method.returnType != "V" || method.parameterTypes.isNotEmpty()) {
        return false
    }
    val methods = classDef.methods.toList()
    val hasFileProbe = methods.any {
        it.name == "b" && it.returnType == "Ljava/io/File;" && it.parameterTypes.isEmpty()
    }
    val hasFlagProbe = methods.any {
        it.name == "c" && it.returnType == "Z" && it.parameterTypes.isEmpty()
    }
    val hasStringProbe = methods.any {
        it.name == "d" && it.returnType == "Ljava/lang/String;" && it.parameterTypes.isEmpty()
    }
    val hasCallbackSetter = methods.any {
        it.name == "f" && it.returnType == "V" && it.parameterTypes.size == 1
    }
    val hasStaticFlag = classDef.fields.any { field ->
        field.type == "Z" && (field.accessFlags and AccessFlags.STATIC.value) != 0
    }
    return hasFileProbe && hasFlagProbe && hasStringProbe && hasCallbackSetter && hasStaticFlag
}

internal val miniMaxBootGuard = Fingerprint(
    custom = { method, classDef -> matchesMiniMaxBootGuard(method, classDef) },
)

internal fun isMiniMaxSensorsDataSource(classDef: ClassDef): Boolean =
    classDef.hasLiteral(MINIMAX_SENSORS_URL)

// Verified against 4.25.0 (`LUh/j0;`) and 4.26.1 (`Lgi/j0;`).
internal fun matchesMiniMaxSensorsInitialization(method: Method, classDef: ClassDef): Boolean =
    method.name == "C" && method.returnType == "V" &&
        method.hasParameters("Landroid/app/Application;") &&
        isMiniMaxSensorsDataSource(classDef)

internal val sensorsInitialization = Fingerprint(
    custom = { method, classDef -> matchesMiniMaxSensorsInitialization(method, classDef) },
)

/** Residual Sensors calls in the same initializer class, guarded by the telemetry switch. */
internal fun matchesMiniMaxSensorsLoginStatus(method: Method, classDef: ClassDef): Boolean =
    method.name == "I" && method.returnType == "V" && method.hasParameters("I") &&
        isMiniMaxSensorsDataSource(classDef)

internal fun matchesMiniMaxSensorsOaid(method: Method, classDef: ClassDef): Boolean =
    method.name == "G" && method.returnType == "Lkotlin/Unit;" &&
        method.hasParameters("Ljava/lang/String;") &&
        isMiniMaxSensorsDataSource(classDef)

internal fun matchesMiniMaxSensorsNewDevice(method: Method, classDef: ClassDef): Boolean =
    method.returnType == "V" && method.hasParameters("Z") &&
        isMiniMaxSensorsDataSource(classDef)

internal val sensorsLoginStatus = Fingerprint(
    custom = { method, classDef -> matchesMiniMaxSensorsLoginStatus(method, classDef) },
)
internal val sensorsOaid = Fingerprint(
    custom = { method, classDef -> matchesMiniMaxSensorsOaid(method, classDef) },
)
internal val sensorsNewDevice = Fingerprint(
    custom = { method, classDef -> matchesMiniMaxSensorsNewDevice(method, classDef) },
)

// Verified against 4.25.0 (`LQh/d;->f(...)`) and 4.26.1 (`Lci/d;->e(...)`); the
// synthetic bridge with the same descriptor is excluded.
internal fun matchesMiniMaxMeerkatEvent(method: Method, classDef: ClassDef): Boolean {
    if (method.isBridgeOrSynthetic()) return false
    if (method.returnType != "Lkotlin/Unit;") return false
    val params = method.parameterDescriptors()
    if (params.size != 4) return false
    if (params[0] != "Landroid/app/Application;" ||
        params[1] != classDef.type ||
        params[2] != "Ljava/lang/String;" ||
        params[3] != "Z"
    ) return false
    val literals = classDef.stringLiterals()
    return MINIMAX_MEERKAT_CHANNEL in literals && MINIMAX_MEERKAT_APP_ID in literals
}

internal val meerkatEvent = Fingerprint(
    custom = { method, classDef -> matchesMiniMaxMeerkatEvent(method, classDef) },
)

// Verified against 4.25.0 (`Lsg/e;->r()V`) and 4.26.1 (`LDg/e;->r()V`).
// The `Lsg/y;` / `LDg/y;` TrackAppInstallEvent subclass also logs "Event-Sender"
// from its overridden `r()V`; requiring the direct SensorsDataAPI.track call
// selects the base event sender and skips that subclass.
internal fun matchesMiniMaxSensorsEvent(method: Method, classDef: ClassDef): Boolean {
    if (method.returnType != "V" || method.parameterTypes.isNotEmpty()) return false
    if (MINIMAX_EVENT_SENDER !in method.stringLiterals()) return false
    return method.methodReferences().any {
        it.definingClass == MINIMAX_SENSORS_API && it.name == "track"
    }
}

internal val sensorsEvent = Fingerprint(
    custom = { method, classDef -> matchesMiniMaxSensorsEvent(method, classDef) },
)

// Verified against 4.25.0 (`LFf/w;->h(Lya/i;LEf/k;)V`) and
// 4.26.1 (`LQf/w;->h(LGa/i;LPf/k;)V`). Both releases also have a bridge
// `c(<context>, Object)V`, excluded here.
internal fun matchesMiniMaxWebEventLog(method: Method, classDef: ClassDef): Boolean {
    if (method.returnType != "V" || method.isBridgeOrSynthetic()) return false
    if (method.name == "<init>" || method.name == "<clinit>") return false
    val params = method.parameterDescriptors()
    if (params.size != 2 || params.any { !it.startsWith("L") }) return false
    if (params[1] == "Ljava/lang/Object;") return false
    val hasHandlerNameMethod = classDef.methods.any {
        it.name == "d" && it.returnType == "Ljava/lang/String;" && it.parameterTypes.isEmpty()
    }
    return hasHandlerNameMethod && classDef.hasLiteral(MINIMAX_WEB_TRACK_EVENTS)
}

internal val webEventLog = Fingerprint(
    custom = { method, classDef -> matchesMiniMaxWebEventLog(method, classDef) },
)

// Verified against 4.25.0 (`LKh/d;`) and 4.26.1 (`LWh/d;`): name-independent
// pair of request-failure and response logging methods in the same class.
internal fun matchesMiniMaxRequestFailureLog(method: Method, classDef: ClassDef): Boolean {
    if (method.returnType != "V" ||
        !method.hasParameters("Lokhttp3/Request;", "Ljava/lang/Exception;")
    ) return false
    return classDef.methods.any {
        it.returnType == "V" && it.hasParameters("Lokhttp3/Response;")
    }
}

internal fun matchesMiniMaxResponseLog(method: Method, classDef: ClassDef): Boolean {
    if (method.returnType != "V" || !method.hasParameters("Lokhttp3/Response;")) return false
    return classDef.methods.any {
        it.returnType == "V" &&
            it.hasParameters("Lokhttp3/Request;", "Ljava/lang/Exception;")
    }
}

internal val requestFailureLog = Fingerprint(
    custom = { method, classDef -> matchesMiniMaxRequestFailureLog(method, classDef) },
)
internal val responseLog = Fingerprint(
    custom = { method, classDef -> matchesMiniMaxResponseLog(method, classDef) },
)

// Verified against 4.25.0 (`LQb/a;->d(String)Z`) and 4.26.1 (`LYb/a;->d(String)Z`).
// The old owner `LQb/a;` is reused by an unrelated class in 4.26.1, so match the
// offline bundle lookup call instead of the owner.
internal fun matchesMiniMaxOfflineBundleGate(method: Method, classDef: ClassDef): Boolean {
    if (method.returnType != "Z" || !method.hasParameters("Ljava/lang/String;")) return false
    return method.methodReferences().any { it.name == MINIMAX_OFFLINE_BUNDLE_METHOD }
}

internal val offlineBundleGate = Fingerprint(
    custom = { method, classDef -> matchesMiniMaxOfflineBundleGate(method, classDef) },
)

internal val offlineUpdateSetting = Fingerprint(
    definingClass = "Lcom/xproducer/yingshi/business/setting/api/bean/AppSettingUltron;",
    name = "getSupportOfflineUpdate", returnType = "Z", parameters = emptyList(),
)

// Verified against 4.25.0 (`Llg/v;->n()Z`) and 4.26.1 (`Lwg/v;->n()Z`).
internal fun matchesMiniMaxModelPickerGate(method: Method, classDef: ClassDef): Boolean {
    if (method.returnType != "Z" || method.parameterTypes.isNotEmpty()) return false
    if ("upgrade" !in method.stringLiterals()) return false
    val callsIntrinsicsEquals = method.methodReferences().any {
        it.definingClass == "Lkotlin/jvm/internal/Intrinsics;" && it.name == "g"
    }
    if (!callsIntrinsicsEquals) return false
    return classDef.hasFieldAnnotationValue(SERIALIZED_NAME_ANNOTATION, "access_state")
}

internal val modelPickerGate = Fingerprint(
    custom = { method, classDef -> matchesMiniMaxModelPickerGate(method, classDef) },
)

// Verified against 4.25.0 (`Llg/u;->F()Z`) and 4.26.1 (`Lwg/u;->F()Z`).
internal fun matchesMiniMaxMediaPickerGate(method: Method, classDef: ClassDef): Boolean {
    if (method.name != "F" || method.returnType != "Z" || method.parameterTypes.isNotEmpty()) {
        return false
    }
    if ("Landroid/os/Parcelable;" !in classDef.interfaces) return false
    return classDef.hasFieldAnnotationValue(SERIALIZED_NAME_ANNOTATION, "isMember")
}

internal val mediaPickerGate = Fingerprint(
    custom = { method, classDef -> matchesMiniMaxMediaPickerGate(method, classDef) },
)
