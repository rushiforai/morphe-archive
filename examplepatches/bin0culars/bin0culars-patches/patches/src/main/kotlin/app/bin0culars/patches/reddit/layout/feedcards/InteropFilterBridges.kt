package app.bin0culars.patches.reddit.layout.feedcards

import app.bin0culars.patches.reddit.layout.glassnav.fillBridge
import app.bin0culars.patches.reddit.layout.glassnav.toSmali
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal fun hookInteropFilterBridges() {
    val method = PointerInteropFilterFingerprint.match().originalMethod
    val modType = method.parameterTypes.first().toString()
    val instructions = method.implementation?.instructions?.toList().orEmpty()
    val elemType = findElemType(instructions)
    fillInteropBridges(
        elemType = elemType,
        fieldSmali = findHandlerField(instructions, elemType),
        modType = modType,
        thenRef = findThenRef(instructions, modType),
    )
}

private fun findElemType(instructions: List<Instruction>): String = instructions
    .asSequence()
    .filter { it.opcode == Opcode.NEW_INSTANCE }
    .mapNotNull { ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type }
    .firstOrNull()
    ?: throw PatchException("Could not find PointerInteropFilter element type")

private fun findHandlerField(instructions: List<Instruction>, elemType: String): String {
    val field = instructions
        .asSequence()
        .filter { it.opcode == Opcode.IPUT_OBJECT }
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
        .firstOrNull {
            it.definingClass == elemType && it.type == "Lkotlin/jvm/functions/Function1;"
        }
        ?: throw PatchException("Could not find Function1 field on $elemType")
    return "${field.definingClass}->${field.name}:${field.type}"
}

private fun findThenRef(instructions: List<Instruction>, modType: String): MethodReference = instructions
    .asSequence()
    .filter { it.opcode == Opcode.INVOKE_INTERFACE || it.opcode == Opcode.INVOKE_INTERFACE_RANGE }
    .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
    .lastOrNull {
        it.definingClass == modType &&
            it.parameterTypes.size == 1 &&
            it.parameterTypes[0].toString() == modType &&
            it.returnType == modType
    }
    ?: throw PatchException("Could not find Modifier.then on $modType")

private fun fillInteropBridges(
    elemType: String,
    fieldSmali: String,
    modType: String,
    thenRef: MethodReference,
) {
    fillBridge(
        "newInteropFilter",
        """
            new-instance v0, $elemType
            invoke-direct { v0 }, $elemType-><init>()V
            return-object v0
        """,
        extensionClass = EXTENSION_CLASS,
    )
    fillBridge(
        "setInteropHandler",
        """
            check-cast p0, $elemType
            check-cast p1, Lkotlin/jvm/functions/Function1;
            iput-object p1, p0, $fieldSmali
            return-void
        """,
        extensionClass = EXTENSION_CLASS,
    )
    fillBridge(
        "modifierThen",
        """
            check-cast p0, $modType
            check-cast p1, $modType
            invoke-interface { p0, p1 }, ${thenRef.toSmali()}
            move-result-object p0
            return-object p0
        """,
        extensionClass = EXTENSION_CLASS,
    )
}
