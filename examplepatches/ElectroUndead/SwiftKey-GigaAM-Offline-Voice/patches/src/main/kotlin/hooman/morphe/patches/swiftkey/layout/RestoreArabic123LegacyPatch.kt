package hooman.morphe.patches.swiftkey.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility

// The layout enum is R8-renamed per release (Lxj0/a; in 9.13.19.3, Lak0/m; in
// 9.13.21.4); its <clinit> string constants are the stable anchor.
private val layoutEnum = Fingerprint(
    name = "<clinit>",
    strings = listOf("ARABIC_3_WESTERN", "arabic_3_western", "ARABIC_3_WESTERN_V2", "arabic_3_western_v2"),
)

/** Two native variants share a label. The requested key arrangement is ARABIC_3_WESTERN. */
@Suppress("unused")
val restoreArabic123LegacyPatch = bytecodePatch(
    name = "Legacy Arabic 123 layout",
    description = "Restores the legacy Arabic 123 layout: the letter و is third in the bottom row, and there is no separate ؤ key. Current layouts and the default selection are preserved. Select the restored layout in SwiftKey languages.",
) {
    compatibleWith(swiftKeyCompatibility)
    execute {
        // Fail closed if the enum constants have changed.
        val enumType = layoutEnum.method.definingClass

        // The chooser (Luj0/f; in 9.13.19.3, Lxj0/j; in 9.13.21.4) is found by shape:
        // a PUBLIC FINAL ()List method named "a" that copies its ArrayList field,
        // sorts it, appends one enum-typed field value, and wraps it unmodifiable.
        data class Chooser(val type: String, val signature: String, val unmodifiableIndex: Int)
        val choosers = mutableListOf<Chooser>()
        classDefForEach { cls ->
            cls.methods.filter {
                it.name == "a" &&
                    AccessFlags.PUBLIC.isSet(it.accessFlags) &&
                    AccessFlags.FINAL.isSet(it.accessFlags) &&
                    it.returnType == "Ljava/util/List;" &&
                    it.parameterTypes.isEmpty() &&
                    it.implementation != null
            }.forEach { candidate ->
                val insns = candidate.implementation!!.instructions.toList()
                fun refAt(i: Int) = (insns.getOrNull(i) as? ReferenceInstruction)?.reference
                val unmodifiableIndex = insns.indexOfFirst {
                    (it as? ReferenceInstruction)?.reference?.toString() ==
                        "Ljava/util/Collections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;"
                }
                val hasSort = insns.any {
                    (it as? ReferenceInstruction)?.reference?.toString() ==
                        "Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V"
                }
                val hasEnumField = insns.any {
                    ((it as? ReferenceInstruction)?.reference as? FieldReference)?.type == enumType
                }
                if (unmodifiableIndex > 0 && hasSort && hasEnumField) {
                    choosers += Chooser(cls.type, candidate.toString(), unmodifiableIndex)
                }
            }
        }
        val chooser = choosers.singleOrNull()
            ?: throw PatchException("SwiftKey layout chooser was not unique (${choosers.size} found)")
        val method = mutableClassDefBy(chooser.type).methods.single { it.toString() == chooser.signature }
        val insns = method.instructions.toList()

        // Validate the shape dynamically instead of pinning obfuscated owner names.
        val unmodifiableIndex = chooser.unmodifiableIndex
        fun methodRefAt(i: Int) = (insns.getOrNull(i) as? ReferenceInstruction)?.reference as? MethodReference
        fun fieldRefAt(i: Int) = (insns.getOrNull(i) as? ReferenceInstruction)?.reference as? FieldReference
        val hasCustomLayoutsHook = methodRefAt(unmodifiableIndex - 1)?.toString()
            ?.contains("CustomLayoutsRuntime;->appendCustomLayouts") == true
        val preIdx = if (hasCustomLayoutsHook) unmodifiableIndex - 1 else unmodifiableIndex
        val shapeOk = method.implementation!!.registerCount == 4 &&
            method.implementation!!.tryBlocks.isEmpty() &&
            insns.size == unmodifiableIndex + 3 &&
            insns[0].opcode == Opcode.NEW_INSTANCE &&
            insns[1].opcode == Opcode.IGET_OBJECT &&
            methodRefAt(2)?.toString() ==
                "Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V" &&
            insns[preIdx - 2].opcode == Opcode.IGET_OBJECT &&
            fieldRefAt(preIdx - 2)?.type == enumType &&
            methodRefAt(preIdx - 1)?.toString() ==
                "Ljava/util/ArrayList;->add(ILjava/lang/Object;)V" &&
            insns[unmodifiableIndex + 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
            insns[unmodifiableIndex + 2].opcode == Opcode.RETURN_OBJECT
        if (!shapeOk) throw PatchException("SwiftKey layout chooser differs from the verified shape; refusing to patch.")

        // v0 is a fresh mutable copy, with the default already at index zero.
        // v1 and v2 are dead locals here; p0/v3 must remain the receiver.
        // All inspected Arabic packs offer ARABIC_3_WESTERN_V2. Checking
        // the actual list also covers future pack refreshes using this layout.
        // Enum names are stable; avoid depending on obfuscated field names.
        method.addInstructionsWithLabels(unmodifiableIndex, """
            const-string v1, "ARABIC_3_WESTERN_V2"
            invoke-static {v1}, $enumType->valueOf(Ljava/lang/String;)$enumType
            move-result-object v1
            invoke-virtual {v0, v1}, Ljava/util/ArrayList;->contains(Ljava/lang/Object;)Z
            move-result v2
            if-eqz v2, :finished
            const-string v1, "ARABIC_3_WESTERN"
            invoke-static {v1}, $enumType->valueOf(Ljava/lang/String;)$enumType
            move-result-object v1
            invoke-virtual {v0, v1}, Ljava/util/ArrayList;->contains(Ljava/lang/Object;)Z
            move-result v2
            if-nez v2, :finished
            invoke-virtual {v0, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
        """.trimIndent(), ExternalLabel("finished", method.getInstruction(unmodifiableIndex)))
    }
}
