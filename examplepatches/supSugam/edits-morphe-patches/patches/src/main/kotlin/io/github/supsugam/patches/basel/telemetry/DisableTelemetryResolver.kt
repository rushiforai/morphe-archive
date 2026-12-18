package io.github.supsugam.patches.basel.telemetry

import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal fun resolveUploadBatchConfig(
    simpleUploadMethod: MutableMethod,
    serializerMethod: MutableMethod,
): String {
    val serializerInstructions = serializerMethod.implementation?.instructions?.toList()
        ?: error("Missing serializer instructions")
    val kvfType = serializerMethod.parameterTypes[0].toString()
    val payloadField = serializerInstructions.asSequence()
        .filter { it.opcode == Opcode.IGET_OBJECT }
        .mapNotNull { (it as ReferenceInstruction).reference as? FieldReference }
        .firstOrNull { it.definingClass == kvfType }
        ?: error("Missing payload field on $kvfType")
    val ezmMethod = serializerInstructions.asSequence()
        .filter { it.opcode == Opcode.INVOKE_INTERFACE }
        .mapNotNull { (it as ReferenceInstruction).reference as? MethodReference }
        .firstOrNull { it.returnType == "V" && it.parameterTypes.singleOrNull()?.toString() == "Ljava/io/Writer;" }
        ?: error("Missing Ezm(Writer) method in upload serializer")

    val uploadInstructions = simpleUploadMethod.implementation?.instructions?.toList()
        ?: error("Missing simple uploader instructions")
    val mmzType = simpleUploadMethod.parameterTypes[1].toString()
    val completeRef = uploadInstructions.asSequence()
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .firstOrNull {
            it.definingClass == mmzType && it.returnType == "V" &&
                it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/io/InputStream;", "I")
        } ?: error("Missing completion callback on $mmzType")
    val failRef = uploadInstructions.asSequence()
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .firstOrNull {
            it.definingClass == mmzType && it.returnType == "V" &&
                it.parameterTypes.singleOrNull()?.toString() == "Ljava/io/IOException;"
        } ?: error("Missing failure callback on $mmzType")

    return listOf(
        kvfType, payloadField.name, ezmMethod.definingClass, ezmMethod.name,
        mmzType, completeRef.name, failRef.name,
    ).joinToString("|") {
        if (it.startsWith("L") && it.endsWith(";")) it.removePrefix("L").removeSuffix(";").replace('/', '.') else it
    }
}
