package app.morphe.patches.google.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal const val VIDEO_PICKER =
    "Lcom/google/android/apps/search/assistant/surfaces/voice/robin/ui/zerostate/picker/RichContentViewModel;"

private const val CONTEXT = "Landroid/content/Context;"

// Discover message types from the picker and protobuf field table, not obfuscated class names.
internal fun restoreVideoGroups(
    picker: ClassDef,
    methods: Collection<MutableMethod>,
    versionCode: String?,
    lookup: (String) -> ClassDef,
    edit: (ClassDef) -> Collection<MutableMethod>,
) {
    val ctor = methods.single { it.name == "<init>" && it.parameterTypes.firstOrNull() == CONTEXT }
    val catalog = ctor.parameterTypes[1].toString()
    val schema = lookup(catalog)
    val table = schema.methods.single { it.name == "dynamicMethod" }.implementation!!.instructions
        .mapNotNull { (it as? ReferenceInstruction)?.reference }
    fun elementType(field: String): String {
        val index = table.indexOfFirst { (it as? StringReference)?.string == field }
        check(index >= 0) { "Missing picker field $field" }
        return (table[index + 1] as TypeReference).type
    }
    val card = lookup(elementType("c"))
    val group = lookup(elementType("j"))
    val list = schema.fields.single { it.name == "j" }.type
    fun ClassDef.has(name: String, type: String) = fields.any { it.name == name && it.type == type }
    val string = "Ljava/lang/String;"
    check(schema.has("d", "I") && schema.has("c", list) && card.has("k", list) && card.has("c", string) &&
        group.has("a", group.type) && group.has("b", string) && group.has("c", list) && group.has("d", string)
    ) { "Unexpected video category schema" }

    fun adapt(method: MutableMethod, input: String, context: String) {
        val locals = method.implementation!!.registerCount - 1 - method.parameterTypes.size -
            method.parameterTypes.count { it.toString() == "J" || it.toString() == "D" }
        check(locals >= 3)
        method.addInstructions(0, """
            move-object/from16 v0, $input
            const-class v1, ${group.type}
            $context
            invoke-static {v0, v1, v2}, Lapp/geminipatch/extension/VideoGroups;->adapt(Ljava/lang/Object;Ljava/lang/Class;Landroid/content/Context;)Ljava/lang/Object;
            move-result-object v0
            check-cast v0, $catalog
            move-object/16 $input, v0
        """.trimIndent())
    }
    // The initial catalog can be empty until the first async result arrives.
    adapt(ctor, "p2", "move-object/from16 v2, p1")
    val updates = methods.filter { method ->
        method.returnType == "V" && method.parameterTypes.singleOrNull() == catalog &&
            method.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }
                .filter { it.definingClass == catalog }.map { it.name }.containsAll(listOf("d", "e", "f", "g", "c"))
    }
    val context = picker.fields.single { it.type == CONTEXT }
    if (versionCode != "301831138") {
        adapt(updates.single(), "p1", "iget-object v2, p0, $context")
        return
    }

    // 17.72.17 publishes both fetch results directly from the coroutine into the same StateFlow.
    check(updates.isEmpty())
    val worker = "Lcdib;"
    check(ctor.instructions.any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass == worker })
    val coroutine = edit(lookup(worker)).single { it.name == "invokeSuspend" }
    val code = coroutine.instructions.toList()
    check(coroutine.implementation!!.registerCount == 19)
    val writes = code.indices.filter { index ->
        val call = (code[index] as? ReferenceInstruction)?.reference as? MethodReference
        call?.toString() == "Lhjby;->g(Ljava/lang/Object;)V" &&
            (1..2).any { back ->
                (code.getOrNull(index - back) as? ReferenceInstruction)?.reference.toString() == "$VIDEO_PICKER->G:Lhjcu;"
            }
    }
    check(writes.size == 2)
    // v8/v9 are free at both sites.
    for (index in writes.asReversed()) {
        val call = code[index] as FiveRegisterInstruction
        val load = (index - 2..index - 1).single {
            (code[it] as? ReferenceInstruction)?.reference.toString() == "$VIDEO_PICKER->G:Lhjcu;"
        }
        val read = code[load] as TwoRegisterInstruction
        val value = call.registerD
        check(read.registerA == call.registerC && call.registerCount == 2 &&
            (read.registerB to value) in setOf(7 to 6, 5 to 4))
        coroutine.addInstructions(load, """
            const-class v8, ${group.type}
            const/4 v9, 0x0
            invoke-static {v$value, v8, v9}, Lapp/geminipatch/extension/VideoGroups;->adapt(Ljava/lang/Object;Ljava/lang/Class;Landroid/content/Context;)Ljava/lang/Object;
            move-result-object v$value
            check-cast v$value, $catalog
        """.trimIndent())
    }
}
