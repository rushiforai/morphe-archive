package hooman.morphe.patches.swiftkey.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val GENERIC_RECORD = "Lorg/apache/avro/generic/GenericRecord;"

// Analytics records pass through a final (GenericRecord)V dispatch method that
// fans each Avro record out to the configured telemetry sinks (ei0.j.b in
// 9.13.19.3, ii0/a.onEvent -> hi0/k.b in 9.13.21.4). Both the sink interface and
// the dispatch class are R8-renamed per release, and the abstract-class shape
// used before no longer holds, so pin the method structurally: a PUBLIC FINAL
// (GenericRecord)V method that calls some other class's (GenericRecord)V sink
// method. That shape is unique across the dex set in both releases.
internal object TelemetryRecordDispatchFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(GENERIC_RECORD),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference != null &&
                reference.returnType == "V" &&
                reference.parameterTypes.map { it.toString() } == listOf(GENERIC_RECORD) &&
                reference.definingClass != method.definingClass
        } == true
    },
)

private val LOG_SENDER_CLASS = Fingerprint(
    strings = listOf("LogSender", "Secondary telemetry upload failed"),
)

// Primary PaperBoy upload loop. It drains queued records and calls the
// secondary uploader when configured. The LogSender strings pin its
// multi-purpose owner; inside that class the one-parameter (= one Continuation)
// PUBLIC Object-returning coroutine shape is unique. The Continuation type is
// R8-renamed per release (Lam0/c; in 9.13.19.3, Lem0/c; in 9.13.21.4), so pin
// by parameter count instead of the literal type.
internal object PrimaryTelemetryUploadFingerprint : Fingerprint(
    classFingerprint = LOG_SENDER_CLASS,
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/lang/Object;",
    custom = { method, _ -> method.parameterTypes.size == 1 },
)

// Secondary PaperBoy uploader in the same class (two-parameter coroutine:
// Job + Continuation). Patch it independently so no direct caller can use
// the fallback endpoint after the primary loop has been disabled.
internal object SecondaryTelemetryUploadFingerprint : Fingerprint(
    classFingerprint = LOG_SENDER_CLASS,
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/lang/Object;",
    custom = { method, _ -> method.parameterTypes.size == 2 },
)

// FullApplicationDelegate initializes Adjust from the app-specific token. Pinning the token and the
// SDK call selects the exact startup method without relying on its R8 class or method names.
internal object AdjustInitializationFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf("f30sdsr9mha8"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/adjust/sdk/Adjust;",
            name = "initSdk",
        ),
    ),
)
