import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import java.util.jar.JarFile

fun main(args: Array<String>) {
    require(args.size == 2)
    JarFile(args[0]).use { jar ->
        val manifest = jar.manifest.mainAttributes
        check(manifest.getValue("Name") == "Gemini microG patches")
        check(manifest.getValue("Version") == args[1])
        check(manifest.getValue("Patcher-Version") == "1.12.0")
        val entries = jar.entries().asSequence().toList()
        val jvmTypes = entries.filter { it.name.endsWith(".class") }
            .map { "L${it.name.removeSuffix(".class")};" }.toSet()
        val dexTypes = entries.filter { it.name.matches(Regex("classes[0-9]*\\.dex")) }
            .flatMap { entry ->
                jar.getInputStream(entry).buffered().use {
                    DexBackedDexFile.fromInputStream(Opcodes.getDefault(), it).classes.map { clazz -> clazz.type }
                }
            }.toSet()
        check(jvmTypes.isNotEmpty())
        check(dexTypes.containsAll(jvmTypes)) { "Missing Android classes: ${jvmTypes - dexTypes}" }
        check("Lapp/morphe/patches/google/workprofile/WorkProfileEligibilityPatchKt;" in dexTypes)
        val extension = checkNotNull(jar.getJarEntry("extensions/microg-permissions.bin")) { "Missing permission runtime extension" }
        val runtimeTypes = jar.getInputStream(extension).buffered().use {
            DexBackedDexFile.fromInputStream(Opcodes.getDefault(), it).classes.map { clazz -> clazz.type }.toSet()
        }
        check("Lapp/geminipatch/extension/MicrogPermissions;" in runtimeTypes)
        check("Lapp/geminipatch/extension/MicrogPermissions\$PermissionDialog;" in runtimeTypes)
        val flagsExtension = checkNotNull(jar.getJarEntry("extensions/mendel-flag-overrides.bin")) { "Missing Mendel flag overrides runtime extension" }
        val flagsTypes = jar.getInputStream(flagsExtension).buffered().use {
            DexBackedDexFile.fromInputStream(Opcodes.getDefault(), it).classes.map { clazz -> clazz.type }.toSet()
        }
        check("Lapp/geminipatch/extension/MendelFlagOverrides;" in flagsTypes)
        check("Lapp/geminipatch/extension/AgentTasksMerger;" in flagsTypes)
        val locationExtension = checkNotNull(jar.getJarEntry("extensions/location-fallback.bin")) { "Missing LocationFallback runtime extension" }
        val locationTypes = jar.getInputStream(locationExtension).buffered().use {
            DexBackedDexFile.fromInputStream(Opcodes.getDefault(), it).classes.map { clazz -> clazz.type }.toSet()
        }
        check("Lapp/geminipatch/extension/LocationFallback;" in locationTypes)
        check("Lapp/geminipatch/extension/DrivePickerStrings;" in locationTypes)
        check("Lapp/geminipatch/extension/DriveFilePickerActivity;" in locationTypes)
        println("MPP verified: manifest, all three runtime extensions, and all ${jvmTypes.size} JVM classes present in Android DEX")
    }
}
