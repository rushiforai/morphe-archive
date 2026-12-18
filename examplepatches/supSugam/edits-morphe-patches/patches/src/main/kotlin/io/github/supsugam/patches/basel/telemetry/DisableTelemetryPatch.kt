package io.github.supsugam.patches.basel.telemetry

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.supsugam.patches.shared.Constants

private const val EXTENSION_PATH = "extensions/extension.mpe"
private const val TELEMETRY_HELPER_CLASS = "Lio/github/supsugam/extension/TelemetryHelper;"
private const val FALCO_JNI_CLASS = "Lcom/facebook/falco/fabric/FFSingletonJNILogger;"

@Suppress("unused")
val disableTelemetryPatch = patch(
    name = "Disable telemetry",
    description = "Disables Meta Analytics2/Falco event logging, batch uploads, periodic device info reporting, and DetectKit telemetry.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_BASEL)
    extendWith(EXTENSION_PATH)

    execute {
        disableAnalyticsBuilderFactory(AnalyticsEventBuilderFactoryFingerprint.method)
        val simpleUpload = SimpleAnalyticsUploaderFingerprint.method
        val batchConfig = resolveUploadBatchConfig(simpleUpload, UploadPayloadSerializerFingerprint.method)
        shortCircuitAnalyticsUploader(simpleUpload, batchConfig)
        shortCircuitAnalyticsUploader(TaskAnalyticsUploaderFingerprint.method, batchConfig)
        shortCircuitFalcoBridgeUpload(FalcoBridgeUploadFingerprint.method)
        disableOneFabricHandler(OneFabricEventHandlerFingerprint.classDef)
        listOf(FalcoNativeSamplerControllerFingerprint, FalcoPlatformControllerFingerprint)
            .forEach { disableFalcoController(it.classDef, it.method) }
        DeviceInfoPeriodicReporterFingerprint.method.addInstructions(0, "return-void")
        DetectKitLogSymbolFingerprint.method.addInstructions(0, "return-void")
    }
}

private fun disableAnalyticsBuilderFactory(factoryMethod: MutableMethod) {
    val noOpField = factoryMethod.implementation?.instructions
        ?.firstOrNull { it.opcode == Opcode.SGET_OBJECT }
        ?.let { (it as ReferenceInstruction).reference as? FieldReference }
        ?: error("Missing no-op logger field in analytics builder factory")
    factoryMethod.addInstructions(
        0,
        "sget-object v0, ${noOpField.definingClass}->${noOpField.name}:${noOpField.type}\nreturn-object v0",
    )
}

private fun shortCircuitAnalyticsUploader(uploadMethod: MutableMethod, packedConfig: String) {
    uploadMethod.addInstructions(
        0,
        """
            const-string v0, "$packedConfig"
            invoke-static {p2, p3, v0}, $TELEMETRY_HELPER_CLASS->completeBatch(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)V
            return-void
        """.trimIndent(),
    )
}

private fun shortCircuitFalcoBridgeUpload(doUploadMethod: MutableMethod) {
    val instructions = doUploadMethod.implementation?.instructions?.toList()
        ?: error("Missing FFSamplingBridgeJava.doUpload instructions")
    val callbackField = instructions.asSequence()
        .filter { it.opcode == Opcode.SGET_OBJECT }
        .mapNotNull { (it as ReferenceInstruction).reference as? FieldReference }
        .firstOrNull { it.name.contains("UploadCallback") }
        ?: error("Missing sUploadCallback field in FFSamplingBridgeJava.doUpload")

    val successMethod = instructions.asSequence()
        .filter { it.opcode == Opcode.INVOKE_INTERFACE }
        .mapNotNull { (it as ReferenceInstruction).reference as? MethodReference }
        .firstOrNull { ref ->
            ref.definingClass == callbackField.type &&
                ref.returnType == "V" &&
                ref.parameterTypes.singleOrNull()?.toString() == "Ljava/io/InputStream;"
        } ?: error("Missing success callback invocation on ${callbackField.type}")

    doUploadMethod.addInstructions(
        0,
        """
            sget-object v0, ${callbackField.definingClass}->${callbackField.name}:${callbackField.type}
            if-eqz v0, :done
            const/4 v1, 0x0
            invoke-interface {v0, v1}, ${callbackField.type}->${successMethod.name}(Ljava/io/InputStream;)V
            :done
            return-void
        """.trimIndent(),
    )
}

private fun disableOneFabricHandler(handlerClass: MutableClass) {
    val handleMessage = handlerClass.methods.firstOrNull { it.name == "handleMessage" && it.returnType == "V" }
        ?: error("Missing handleMessage in OneFabricEventHandler")
    handleMessage.addInstructions(0, "return-void")
}

private fun disableFalcoController(controllerClass: MutableClass, initMethod: MutableMethod) {
    val instructions = initMethod.implementation?.instructions?.toList()
        ?: error("Missing instructions for ${controllerClass.type}->${initMethod.name}")

    for ((index, instruction) in instructions.withIndex()) {
        val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: continue
        if (ref.definingClass != FALCO_JNI_CLASS) continue
        if (ref.name == "enablePlatformUpload") {
            initMethod.replaceInstruction(index, "nop")
        } else if ((ref.name == "setSamplingEnabled" || ref.name == "setCCEnabled") && index > 0) {
            val prev = instructions[index - 1]
            if (prev.opcode == Opcode.IGET_BOOLEAN && prev is OneRegisterInstruction) {
                initMethod.replaceInstruction(index - 1, "const/4 v${prev.registerA}, 0x0")
            }
        }
    }

    controllerClass.methods
        .filter { method ->
            method != initMethod &&
                method.name != "<init>" &&
                method.returnType == "V" &&
                method.implementation?.instructions?.none { ins ->
                    ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == FALCO_JNI_CLASS && it.name == "setThreadPriority"
                    } == true
                } == true
        }
        .forEach { it.addInstructions(0, "return-void") }
}
