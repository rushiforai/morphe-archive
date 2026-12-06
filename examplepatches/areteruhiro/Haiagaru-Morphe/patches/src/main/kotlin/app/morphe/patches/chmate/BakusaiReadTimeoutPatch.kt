package app.morphe.patches.chmate

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

/** Extend only the native HTTP read timeout for the process-owned Bakusai list and DAT routes. */
internal fun BytecodePatchContext.patchBakusaiReadTimeout(version: String) {
    val (chainType, requestType, fields) = when (version) {
        "0.8.10.191 dev" -> Triple("Lo/putShortArray;", "Lo/r8lambda17vlhACr7B0IDgCdn1Q67LKhir8;", "a:f")
        "0.8.10.226 dev" -> Triple("Lo/MediationNativeListener;", "Lo/zzdA;", "e:b")
        "0.8.10.242 dev" -> Triple("Lo/zzcya;", "Lo/zzcvq;", "c:c")
        else -> return
    }
    val (timeoutName, urlName) = fields.split(":")
    val url = mutableClassDefBy(requestType).fields.single {
        it.name == urlName && it.type.startsWith("L") && AccessFlags.PUBLIC.isSet(it.accessFlags)
    }
    val constructor = mutableClassDefBy(chainType).methods.single {
        it.name == "<init>" && it.parameterTypes.size == 8 && it.parameterTypes[4] == requestType &&
            it.parameterTypes.takeLast(3) == listOf("I", "I", "I")
    }
    val implementation = checkNotNull(constructor.implementation)
    check(implementation.registerCount == 10)
    val index = implementation.instructions.withIndex().single { (_, instruction) ->
        instruction.opcode == Opcode.IPUT &&
            (instruction as ReferenceInstruction).reference.toString() == "$chainType->$timeoutName:I" &&
            (instruction as TwoRegisterInstruction).registerA == 8 && instruction.registerB == 1
    }.index
    constructor.addInstructions(index, """
        iget-object v0, p5, $url
        invoke-static {v0, p7}, Lapp/morphe/extension/chmate/SiteBoardGateway;->bakusaiReadTimeout(Ljava/lang/Object;I)I
        move-result p7
    """.trimIndent())
}
