import app.morphe.patches.google.apps.redirectedCalls
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import java.io.File
import java.util.zip.ZipFile

/** Every app lookup of the original must arrive at its replacement, with none added or left out. */
fun main(args: Array<String>) {
    val virtual = setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE)
    val static = setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)
    val originals = redirectedCalls.associateBy { "${it.owner}->${it.name}(${it.parameters.joinToString("")})${it.result}" }
    val replacements = redirectedCalls.map { it.replacement }.toSet()
    val before = mutableMapOf<String, Int>()
    val after = mutableMapOf<String, Int>()
    var left = 0
    var enabled = false

    fun scan(file: File, patched: Boolean) = ZipFile(file).use { zip ->
        for (entry in zip.entries().asSequence().filter { it.name.matches(Regex("classes[0-9]*\\.dex")) }) {
            val dex = zip.getInputStream(entry).buffered().use { DexBackedDexFile.fromInputStream(Opcodes.getDefault(), it) }
            for (owner in dex.classes) {
                if (owner.type.startsWith("Lapp/geminipatch/extension/")) {
                    if (owner.type == "Lapp/geminipatch/extension/PatchedApps;") {
                        val first = owner.methods.single { it.name == "included" }.implementation!!.instructions.first()
                        enabled = (first as NarrowLiteralInstruction).narrowLiteral == 1
                        val names = owner.methods.single { it.name == "originalOf" }.implementation!!.instructions
                            .mapNotNull { (it as? ReferenceInstruction)?.reference?.toString() }
                        check("com.google.android.googlequicksearch" in names && names.none { it.endsWith("box.morphe") }) {
                            "The Google clone would count as a patched app"
                        }
                    }
                    continue
                }
                for (method in owner.methods) for (instruction in method.implementation?.instructions ?: continue) {
                    val reference = (instruction as? ReferenceInstruction)?.reference?.toString() ?: continue
                    val call = if (instruction.opcode in virtual) originals[reference] else null
                    if (call != null && patched) left++
                    if (call != null && !patched) before.merge(call.replacement, 1, Int::plus)
                    if (patched && instruction.opcode in static && reference in replacements) after.merge(reference, 1, Int::plus)
                }
            }
        }
    }
    scan(File(args[0]), false)
    scan(File(args[1]), true)
    check(enabled) { "The patched app choice is not enabled" }
    check(left == 0) { "$left app lookups still bypass the choice" }
    check(before == after) { "App lookups changed: ${before - after.keys} ${after - before.keys} $before $after" }
    println("Patched app lookups verified: ${after.values.sum()} calls")
}
