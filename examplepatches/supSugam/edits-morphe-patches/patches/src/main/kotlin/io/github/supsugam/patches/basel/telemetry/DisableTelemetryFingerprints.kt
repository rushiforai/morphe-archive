package io.github.supsugam.patches.basel.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal object AnalyticsEventBuilderFactoryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf("L", "Ljava/lang/String;"),
    filters = listOf(
        methodCall(name = "Cy0"),
        opcode(Opcode.SGET_OBJECT),
    ),
    custom = { _, classDef ->
        classDef.methods.any { it.name == "A8e" && it.parameterTypes.size == 1 }
    },
)

internal object SimpleAnalyticsUploaderFingerprint : Fingerprint(
    name = "Ey9",
    returnType = "V",
    parameters = listOf("L", "L", "L"),
    definingClass = "Lcom/instagram/analytics/analytics2/IGAnalytics2SimpleUploader;",
)

internal object TaskAnalyticsUploaderFingerprint : Fingerprint(
    name = "Ey9",
    returnType = "V",
    parameters = listOf("L", "L", "L"),
    definingClass = "Lcom/instagram/analytics/analytics2/IgAnalytics2TaskBasedUploader;",
)

internal object UploadPayloadSerializerFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf("L", "I", "I"),
    strings = listOf("Payload size ", "compressed"),
)

internal object FalcoBridgeUploadFingerprint : Fingerprint(
    name = "doUpload",
    returnType = "V",
    parameters = listOf("Ljava/nio/ByteBuffer;", "Z"),
    definingClass = "Lcom/facebook/falco/sampling/FFSamplingBridgeJava;",
)

internal object OneFabricEventHandlerFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
    strings = listOf("OneFabricEventHandler"),
)

internal object FalcoNativeSamplerControllerFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
    strings = listOf("eventQueue", "SoLoader.init() failed"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/facebook/falco/fabric/FFSingletonJNILogger;",
            name = "enablePlatformUpload",
        ),
    ),
)

internal object FalcoPlatformControllerFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
    strings = listOf("SoLoader.init() failed"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/facebook/falco/fabric/FFSingletonJNILogger;",
            name = "enablePlatformUpload",
        ),
    ),
    custom = { _, classDef ->
        classDef.methods.none { it.name == "Emn" && it.implementation?.instructions?.any { ins ->
            ins.toString().contains("collectionControlCheck")
        } == true } && classDef.fields.none { it.type == "Ljava/lang/Object;" }
    },
)

internal object DeviceInfoPeriodicReporterFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
    strings = listOf("device_info", "disk_usage_filesystems_v2", "sim_info"),
)

internal object DetectKitLogSymbolFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lcom/facebook/security/detectkitv2/ElfMetadata;",
        "Lcom/facebook/security/detectkitv2/ElfSymbol;",
    ),
    definingClass = "Lcom/facebook/security/detectkitv2/DetectKitV2;",
)
