package app.morphe.patches.shared.gms

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.util.MethodUtil

const val GET_GMS_CORE_VENDOR_GROUP_ID_METHOD_NAME = "getGmsCoreVendorGroupId"

internal val gmsCoreSupportFingerprint = Fingerprint(
    custom = { _, classDef ->
        classDef.endsWith("GmsCoreSupport;")
    }
)

/** AndroidX RegisteredMediaRouteProviderWatcher.scan(), where providers without a service are skipped. */
internal object MediaRouteProviderScanFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("android.media.MediaRouteProviderService"),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            smali = "Landroid/content/pm/ResolveInfo;->serviceInfo:Landroid/content/pm/ServiceInfo;",
        ),
        opcode(Opcode.IF_EQZ, location = MatchAfterImmediately()),
    ),
)

/** AndroidX MediaRoute2Provider.refreshRoutes(), across direct and R8-outlined getRoutes calls. */
internal object MediaRoute2ProviderRefreshRoutesFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    strings = listOf(
        "androidx.mediarouter.media.KEY_ORIGINAL_ROUTE_ID",
        "Cannot find the original route Id. route=",
    ),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Landroid/media/MediaRouter2;"),
        methodCall(returnType = "Ljava/util/List;", location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
    ),
)

private object CastSdkClientFingerprint : Fingerprint(
    strings = listOf("Error fetching CastContext."),
)

/** The Cast SDK client's fetch result callback, which squares its retry multiplier after every failure. */
internal object CastContextFetchResultFingerprint : Fingerprint(
    classFingerprint = CastSdkClientFingerprint,
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_WIDE, definingClass = "this", type = "J"),
        opcode(Opcode.MUL_LONG_2ADDR, location = MatchAfterImmediately()),
        fieldAccess(
            opcode = Opcode.IPUT_WIDE,
            definingClass = "this",
            type = "J",
            location = MatchAfterImmediately(),
        ),
    ),
)

internal object InitializeCastSdkClientFingerprint : Fingerprint(
    classFingerprint = CastSdkClientFingerprint,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "this", type = "Landroid/content/Context;"),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = "this",
            type = "Ljava/util/concurrent/Executor;",
            location = MatchAfterImmediately(),
        ),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("Landroid/content/Context;", "Ljava/util/concurrent/Executor;"),
            returnType = "L",
            location = MatchAfterImmediately(),
        ),
    ),
)

internal val droidGuardSignatureFingerprint = Fingerprint(
    returnType = "Z",
    strings = listOf(
        "SHA-256",
        "Failed to verify signatures"
    )
)

internal val gmsServiceBrokerFingerprint = Fingerprint(
    returnType = "V",
    strings = listOf("mServiceBroker is null, client disconnected")
)

internal val googlePlayUtilityFingerprint = Fingerprint(
    returnType = "I",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("L", "I"),
    strings = listOf(
        "This should never happen.",
        "MetadataValueReader",
    )
)

internal val serviceCheckFingerprint = Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("L", "I"),
    strings = listOf("Google Play Services not available")
)

internal val sslGuardFingerprint = Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    strings = listOf("Cannot initialize SslGuardSocketFactory will null"),
)

internal val eCatcherFingerprint = Fingerprint(
    returnType = "V",
    filters = listOf(opcode(Opcode.NEW_ARRAY)),
    strings = listOf("ECatcher disabled: level: %s, category: %s, message: %s"),
    custom = { method, _ ->
        method.parameterTypes.contains("Ljava/util/function/Function;")
    },
)

internal val primesApiFingerprint = Fingerprint(
    returnType = "V",
    strings = listOf("PrimesApiImpl.java"),
    custom = { method, _ ->
        MethodUtil.isConstructor(method)
    }
)

internal val primesBackgroundInitializationFingerprint = Fingerprint(
    filters = listOf(opcode(Opcode.NEW_INSTANCE)),
    custom = { method, _ ->
        method.indexOfFirstInstruction {
            opcode == Opcode.CONST_STRING &&
                    getReference<StringReference>()
                        ?.string.toString()
                        .startsWith("Primes init triggered from background in package:")
        } >= 0
    }
)

internal val primesLifecycleEventFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(opcode(Opcode.NEW_INSTANCE)),
    custom = { method, _ ->
        method.indexOfFirstInstruction {
            opcode == Opcode.CONST_STRING &&
                    getReference<StringReference>()
                        ?.string.toString()
                        .startsWith("Primes did not observe lifecycle events in the expected order.")
        } >= 0
    }
)

internal val primeMethodFingerprint = Fingerprint(
    strings = listOf("com.google.android.GoogleCamera", "com.android.vending")
)
