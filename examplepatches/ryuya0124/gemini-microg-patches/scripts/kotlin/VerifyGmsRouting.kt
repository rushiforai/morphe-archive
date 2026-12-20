import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.util.zip.ZipFile

private const val STOCK = "com.google.android.gms"
private const val MICRO = "app.revanced.android.gms"

private fun route(value: String, namespace: String): String? = when (value) {
    namespace -> "package"
    "$namespace.phenotype" -> "provider"
    "$namespace.phenotype.service.START" -> "phenotype"
    "$namespace.clearcut.service.START" -> "logger"
    "$namespace.people.service.START" -> "people"
    "$namespace.people" -> "peopleProvider"
    else -> when {
        value.startsWith("content://$namespace.phenotype/") ||
            value == "content://$namespace.phenotype" -> "uri"
        value.startsWith("content://$namespace.people/") ||
            value == "content://$namespace.people" -> "peopleUri"
        else -> null
    }
}

// Count actual const-string instructions, not descriptors, Intent extras or unused pool entries.
fun main(args: Array<String>) {
    val launcher = args.firstOrNull() == "--gemini"
    val files = if (launcher) args.drop(1) else args.toList()
    require(files.isNotEmpty()) { "Provide patched APKs" }
    var failed = false
    for (file in files) ZipFile(file).use { apk ->
        val stock = sortedMapOf<String, Int>()
        val micro = sortedMapOf<String, Int>()
        val stale = mutableSetOf<String>()
        for (entry in apk.entries().asSequence().filter { it.name.matches(Regex("classes[0-9]*[.]dex")) }) {
            val dex = apk.getInputStream(entry).buffered().use {
                DexBackedDexFile.fromInputStream(Opcodes.getDefault(), it)
            }
            for (cls in dex.classes) for (method in cls.methods) {
                val instructions = method.implementation?.instructions ?: continue
                for (ins in instructions) {
                    val literal = ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string ?: continue
                    route(literal, STOCK)?.let {
                        stock[it] = stock.getOrDefault(it, 0) + 1
                        // PeopleService exports this alias. The action does not select the package.
                        if (it != "people") stale += "${cls.type}->${method.name} $literal"
                    }
                    route(literal, MICRO)?.let { micro[it] = micro.getOrDefault(it, 0) + 1 }
                }
            }
        }
        val missing = setOf("package", "provider", "uri", "phenotype", "logger") - micro.keys
        val people = "people" in stock || "people" in micro
        println("${java.io.File(file).name} stock=$stock microG=$micro")
        if (missing.isNotEmpty() || (!launcher && !people) || stale.isNotEmpty()) {
            failed = true
            System.err.println("Review routes: missing=$missing peoplePresent=$people stale=${stale.take(8)}")
        }
    }
    check(!failed) { "APK routing check failed" }
}
