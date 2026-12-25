import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.zip.ZipFile

private const val STOCK = "com.google.android.gms"

// microG only offers this one under its own name; the runtime chooses it when microG may use the location.
private const val LOCATION = "com.google.android.location.internal.GoogleLocationManagerService.START"
private const val LOCATION_ROUTE =
    "Lapp/geminipatch/extension/GeminiLocationFallback;->serviceAction(Ljava/lang/String;)Ljava/lang/String;"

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
    val flags = args.takeWhile { it.startsWith("--") }
    require(flags.all { it in listOf("--morphe8", "--gemini", "--auto") })
    val launcher = "--gemini" in flags
    val vendor = if ("--morphe8" in flags) "app.morphe" else "app.revanced"
    val other = if ("--morphe8" in flags) "app.revanced" else "app.morphe"
    val files = args.drop(flags.size)
    require(files.isNotEmpty()) { "Provide patched APKs" }
    var failed = false
    for (file in files) ZipFile(file).use { apk ->
        val stock = sortedMapOf<String, Int>()
        val micro = sortedMapOf<String, Int>()
        val stale = mutableSetOf<String>()
        val assistantCalls = mutableMapOf(
            "Lapp/geminipatch/extension/DeviceVoiceSearch;->direct()Z" to 0,
            "Lapp/geminipatch/extension/DeviceVoiceSearch;->resumed(Landroid/app/Activity;)V" to 0,
            "Lapp/geminipatch/extension/DeviceVoiceSearch;->failed(Ljava/lang/Throwable;)V" to 0,
            "Lapp/geminipatch/extension/GeminiLocationFallback;->newer(Landroid/location/Location;)Landroid/location/Location;" to 0
        )
        for (entry in apk.entries().asSequence().filter { it.name.matches(Regex("classes[0-9]*[.]dex")) }) {
            val dex = apk.getInputStream(entry).buffered().use {
                DexBackedDexFile.fromInputStream(Opcodes.getDefault(), it)
            }
            for (cls in dex.classes) for (method in cls.methods) {
                val instructions = method.implementation?.instructions?.toList() ?: continue
                for ((index, ins) in instructions.withIndex()) {
                    val reference = (ins as? ReferenceInstruction)?.reference ?: continue
                    if (!launcher && reference is MethodReference &&
                        reference.definingClass.startsWith("Lapp/geminipatch/extension/") &&
                        !cls.type.startsWith("Lapp/geminipatch/extension/")) {
                        val call = reference.toString()
                        assistantCalls[call]?.let { assistantCalls[call] = it + 1 }
                    }
                    val literal = (reference as? StringReference)?.string ?: continue
                    if (literal == LOCATION && !launcher &&
                        (instructions[index + 1] as? ReferenceInstruction)?.reference?.toString() != LOCATION_ROUTE
                    ) stale += "${cls.type}->${method.name} $literal"
                    route(literal, STOCK)?.let {
                        stock[it] = stock.getOrDefault(it, 0) + 1
                        // PeopleService exports this alias. The action does not select the package.
                        if (it != "people") stale += "${cls.type}->${method.name} $literal"
                    }
                    if (!("--auto" in flags && cls.type == "Lapp/geminipatch/extension/MicrogConfig;") &&
                        (literal == other || literal.startsWith("$other.") || literal.startsWith("content://$other."))) {
                        stale += "${cls.type}->${method.name} $literal"
                    }
                    route(literal, "$vendor.android.gms")?.let { micro[it] = micro.getOrDefault(it, 0) + 1 }
                }
            }
        }
        if (!launcher) assistantCalls.filterValues { it != 1 }.forEach { (call, count) ->
            stale += "Expected one call to $call, found $count"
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
