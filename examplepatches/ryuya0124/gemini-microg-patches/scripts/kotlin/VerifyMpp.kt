import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import java.util.jar.JarFile

fun main(args: Array<String>) {
    require(args.size == 2)
    JarFile(args[0]).use { jar ->
        val manifest = jar.manifest.mainAttributes
        check(manifest.getValue("Name") == "Gemini microG patches")
        check(manifest.getValue("Version") == args[1])
        check(manifest.getValue("Patcher-Version") == "2.5.0")
        for (name in listOf("META-INF/LICENSE", "META-INF/THIRD_PARTY_NOTICES.md")) {
            check((jar.getJarEntry(name)?.size ?: 0L) > 0) { "Missing license document: $name" }
        }
        for (app in listOf("google", "gemini")) {
            for (style in listOf("a", "b", "c", "e")) {
                for (format in listOf("xml", "bin")) {
                    val entry = "extensions/icons/${app}_$style.$format"
                    check((jar.getJarEntry(entry)?.size ?: 0L) > 0) { "Missing $entry" }
                }
            }
        }
        val entries = jar.entries().asSequence().toList()
        val jvmTypes = entries.filter { it.name.endsWith(".class") }
            .map { "L${it.name.removeSuffix(".class")};" }.toSet()
        val dexClasses = entries.filter { it.name.matches(Regex("classes[0-9]*\\.dex")) }
            .flatMap { entry ->
                jar.getInputStream(entry).buffered().use {
                    DexBackedDexFile.fromInputStream(Opcodes.getDefault(), it).classes.toList()
                }
            }
        verifyIndex(jar, dexClasses)
        val dexTypes = dexClasses.map { it.type }.toSet()
        check(jvmTypes.isNotEmpty())
        check(dexTypes.containsAll(jvmTypes)) { "Missing Android classes: ${jvmTypes - dexTypes}" }
        check("Lapp/morphe/patches/google/workprofile/WorkProfileEligibilityPatchKt;" in dexTypes)
        val autoProvider = checkNotNull(jar.getJarEntry("extensions/auto/provider.bin"))
        val autoClasses = jar.getInputStream(autoProvider).buffered().use {
            DexBackedDexFile.fromInputStream(Opcodes.getDefault(), it).classes.map { clazz -> clazz.type }.toSet()
        }
        check("Lapp/geminipatch/extension/MicrogConfig;" in autoClasses)
        for (name in listOf("microg-permissions.bin", "gemini-location.bin", "drive-selection.bin")) {
            val autoEntry = checkNotNull(jar.getJarEntry("extensions/auto/$name"))
            val autoStrings = jar.getInputStream(autoEntry).buffered().use {
                DexBackedDexFile.fromInputStream(Opcodes.getDefault(), it).stringReferences.map { ref -> ref.string }
            }
            check("Lapp/geminipatch/extension/MicrogConfig;" in autoStrings &&
                autoStrings.none { it.startsWith("app.revanced") || it.startsWith("app.morphe") })
            for ((dir, vendor) in mapOf("" to "app.revanced", "morphe8/" to "app.morphe")) {
                val entry = checkNotNull(jar.getJarEntry("extensions/$dir$name"))
                val strings = jar.getInputStream(entry).buffered().use {
                    DexBackedDexFile.fromInputStream(Opcodes.getDefault(), it).stringReferences.map { ref -> ref.string }
                }
                val other = if (dir.isEmpty()) "app.morphe" else "app.revanced"
                check(strings.any { it.startsWith(vendor) } && strings.none { it.startsWith(other) }) { entry.name }
                check("Lapp/geminipatch/extension/MicrogConfig;" !in strings)
                if (name == "microg-permissions.bin") check("$vendor.gms.EXTENDED_ACCESS" in strings)
            }
        }
        val extension = checkNotNull(jar.getJarEntry("extensions/microg-permissions.bin")) { "Missing permission runtime extension" }
        val runtimeTypes = jar.getInputStream(extension).buffered().use {
            DexBackedDexFile.fromInputStream(Opcodes.getDefault(), it).classes.map { clazz -> clazz.type }.toSet()
        }
        check("Lapp/geminipatch/extension/MicrogPermissions;" in runtimeTypes)
        check("Lapp/geminipatch/extension/MicrogPermissions\$PermissionDialog;" in runtimeTypes)
        check("Lapp/geminipatch/extension/MicrogUpdates;" in runtimeTypes)
        check("Lapp/geminipatch/extension/AccountRefresh;" in runtimeTypes)
        check("Lapp/geminipatch/extension/DiscoverSignIn;" in runtimeTypes)
        check("Lapp/geminipatch/extension/MicrogUpdates\$UpdateDialog;" in runtimeTypes)
        val update = checkNotNull(jar.getJarEntry("extensions/conversation-update.bin")) { "Missing conversation update runtime extension" }
        val updateTypes = jar.getInputStream(update).buffered().use {
            DexBackedDexFile.fromInputStream(Opcodes.getDefault(), it).classes.map { clazz -> clazz.type }.toSet()
        }
        check(updateTypes == setOf("Lapp/geminipatch/extension/ConversationUpdateCompatibility;")) { "Unexpected conversation runtime: $updateTypes" }
        val haptics = checkNotNull(jar.getJarEntry("extensions/gemini-haptics.bin")) { "Missing haptic feedback runtime" }
        jar.getInputStream(haptics).buffered().use {
            val runtime = DexBackedDexFile.fromInputStream(Opcodes.getDefault(), it).classes
                .single { cls -> cls.type == "Lapp/geminipatch/extension/GeminiHaptics;" }
            check(runtime.methods.map { method -> method.name }
                .containsAll(listOf("addPreference", "addComposePreference", "addListPreference", "performFeedback")))
        }
        jar.getInputStream(haptics).buffered().use {
            check(DexBackedDexFile.fromInputStream(Opcodes.getDefault(), it).classes
                .any { cls -> cls.type == "Lapp/geminipatch/extension/PatchedApps;" }) { "Missing patched app runtime" }
        }
        for ((entry, type) in listOf(
            "drive-selection.bin" to "DriveSelection",
            "patch-pair.bin" to "PatchPair",
            "gemini-location.bin" to "GeminiLocationFallback",
            "gemini-task-history.bin" to "GeminiTaskHistory",
            "video-groups.bin" to "VideoGroups",
            "gemini-haptics.bin" to "HideDiscover",
            "gemini-haptics.bin" to "BlackPalette",
            "gemini-haptics.bin" to "BlackTheme",
            "voice-languages.bin" to "VoiceLanguages",
            "voice-languages.bin" to "DeviceVoiceSearch",
        )) {
            val extensionEntry = checkNotNull(jar.getJarEntry("extensions/$entry")) { "Missing $entry" }
            check(jar.getInputStream(extensionEntry).buffered().use {
                DexBackedDexFile.fromInputStream(Opcodes.getDefault(), it).classes.any { cls ->
                    cls.type == "Lapp/geminipatch/extension/$type;"
                }
            })
        }
        check(dexTypes.none { it.startsWith("Lapp/geminipatch/diagnostics/") || it.startsWith("Lapp/morphe/patches/google/diagnostics/") }) { "Diagnostics code must not be released" }
        println("MPP verified: manifest and all ${jvmTypes.size} JVM classes present in Android DEX")
    }
}

// Cross-check the JVM-generated index against the Android classes Manager will load.
private fun verifyIndex(jar: JarFile, dex: List<com.android.tools.smali.dexlib2.iface.ClassDef>) {
    val entry = checkNotNull(jar.getJarEntry("META-INF/morphe/patch-classes"))
    check(entry.size in 1L..1_048_576L)
    val lines = jar.getInputStream(entry).bufferedReader().use { it.readLines() }
    val major = jar.entries().asSequence().filter {
        it.name.endsWith(".class") && !it.name.startsWith("META-INF/")
    }.maxOf { file ->
        java.io.DataInputStream(jar.getInputStream(file)).use {
            it.readInt()
            it.readUnsignedShort()
            it.readUnsignedShort()
        }
    }
    check(lines.take(2) == listOf("version=1", "max-class-file-version=$major"))
    val patch = app.morphe.patcher.patch.Patch::class.java
    fun exported(flags: Int, type: String): Boolean {
        if (!java.lang.reflect.Modifier.isStatic(flags) || !java.lang.reflect.Modifier.isPublic(flags) ||
            !type.startsWith("Lapp/morphe/patcher/patch/")) return false
        return patch.isAssignableFrom(Class.forName(type.drop(1).dropLast(1).replace('/', '.'), false, patch.classLoader))
    }
    val owners = dex.filter { owner ->
        owner.staticFields.any { exported(it.accessFlags, it.type) } ||
            owner.methods.any { it.parameterTypes.isEmpty() && exported(it.accessFlags, it.returnType) }
    }.map { it.type.drop(1).dropLast(1).replace('/', '.') }.sorted()
    check(owners.isNotEmpty() && lines.drop(2) == owners) { "Patch class index does not match the Android DEX" }
    println("Verified ${owners.size} patch holders in the Morphe index")
}
