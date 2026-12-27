package app.template.patches.shared.chromium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.io.File
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val BOOTSTRAP_CLASS = "Lapp/fontism/extension/chromium/FontBootstrap;"
private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"
private const val CUSTOM_FONT_ACTIVITY = "app.fontism.extension.chromium.FontSettingsActivity"
internal const val RESTART_ACTIVITY = "app.fontism.extension.chromium.RestartActivity"

/**
 * One Chromium browser that uses the shared webpage-font code.
 *
 * @param key selects the browser's names and storage paths in the extension's FontPort class.
 * @param library the browser's build of the engine, as a bundled resource path.
 */
internal class ChromiumFontPort(
    val key: String,
    val browser: String,
    val packageName: String,
    val library: String,
    val compatibility: Compatibility,
) {
    /** Key of the settings entry that opens the font picker. */
    val preferenceKey = "${key}_custom_font"
}

private object FontPortKeyFingerprint : Fingerprint(
    definingClass = "Lapp/fontism/extension/chromium/FontPort;",
    name = "key",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

private fun copyResource(resource: String, target: File) {
    val input = ChromiumFontPort::class.java.classLoader.getResourceAsStream(resource)
        ?: throw PatchException("Missing bundled file: $resource")
    input.use { stream -> target.outputStream().use(stream::copyTo) }
}

/** Adds the native font engine and [assets] (APK path to bundled resource). */
internal fun chromiumFontEnginePatch(
    port: ChromiumFontPort,
    assets: Map<String, String> = emptyMap(),
) = resourcePatch(
    name = "${port.browser} custom font engine",
    description = "Native font engine for custom webpage fonts (ARM64).",
    default = false,
) {
    compatibleWith(port.compatibility)

    execute {
        // Native libraries stay in the archive instead of being staged to the working directory.
        if (listApkEntries("lib/arm64-v8a/libchrome.so").isEmpty()) {
            throw PatchException("${port.browser} custom fonts require an ARM64 APK with libchrome.so")
        }
        val nativeDirectory = get("lib").resolve("arm64-v8a").also(File::mkdirs)
        val nativeLibraries = mapOf(
            "libshadowhook.so" to "helium/native/arm64-v8a/libshadowhook.so",
            port.library.substringAfterLast('/') to port.library,
        )
        nativeLibraries.forEach { (name, resource) -> copyResource(resource, nativeDirectory.resolve(name)) }
        assets.forEach { (path, resource) ->
            val target = get("assets").resolve(path)
            target.parentFile.mkdirs()
            copyResource(resource, target)
        }

        // These browsers declare extractNativeLibs=false, so the loader can only use
        // native libraries stored uncompressed and page-aligned in the APK.
        // Arsclib keeps this metadata beside (not inside) its raw-resource
        // root. Resolve it through that root without depending on internals.
        val uncompressedMetadata = get("../uncompressed-files.json")
        if (!uncompressedMetadata.isFile) {
            throw PatchException("uncompressed-files.json not found in target APK.")
        }
        val metadata = uncompressedMetadata.readText()
        val missingPaths = nativeLibraries.keys
            .map { "lib/arm64-v8a/$it" }
            .filterNot { metadata.contains("\"$it\"") }
        if (missingPaths.isNotEmpty()) {
            val pathsEnd = metadata.lastIndexOf("\n  ]")
            if (pathsEnd < 0) throw PatchException("Invalid uncompressed-files.json")
            uncompressedMetadata.writeText(
                metadata.substring(0, pathsEnd) +
                    missingPaths.joinToString(separator = "", prefix = "") { ",\n    \"$it\"" } +
                    metadata.substring(pathsEnd),
            )
        }
    }
}

/** Loads the engine and hands the selected font to every renderer process. */
internal fun chromiumWebpageFontsPatch(port: ChromiumFontPort, engine: Patch) = bytecodePatch(
    name = "${port.browser} custom webpage fonts",
    description = "Renders webpages in your chosen font. Icons and emoji keep theirs. Restart the browser after changing.",
    default = true,
) {
    compatibleWith(port.compatibility)
    dependsOn(engine)
    extendWith("extensions/extension.mpe")

    execute {
        // The runtime reads its names and storage paths from this key.
        FontPortKeyFingerprint.match().method.addInstructions(
            0,
            """
                const-string v0, "${port.key}"
                return-object v0
            """,
        )

        // Android 17's Java-less service never executes the Java FD/config and
        // startup hooks below. Route both feature branches to Chromium's existing
        // Java service before the allocator is created (including spare renderers).
        // Do not change sandbox flags, native font logic, or user flag preferences.
        val nativeSelectors = mutableListOf<com.android.tools.smali.dexlib2.iface.Method>()
        classDefForEach { classDef ->
            classDef.methods.filterTo(nativeSelectors) {
                NATIVE_RENDERER_SERVICE in rendererStrings(it)
            }
        }
        if (nativeSelectors.isNotEmpty()) {
            val selectors = nativeSelectors.filter(::isRendererServiceSelector)
            if (selectors.size != 1) {
                throw PatchException("Native renderer service selector must be unique: ${selectors.size}")
            }
            val selector = RendererServiceFingerprint.match(selectors.single()).method
            val sites = selector.implementation!!.instructions.mapIndexedNotNull { index, instruction ->
                val value = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
                if (value == NATIVE_RENDERER_SERVICE) index to instruction else null
            }
            if (sites.size != 1) throw PatchException("Native renderer service selection must be unique")
            val (index, instruction) = sites.single()
            val register = (instruction as? OneRegisterInstruction)?.registerA
                ?: throw PatchException("Unsupported renderer service instruction")
            selector.replaceInstruction(index, """const-string v$register, "$JAVA_RENDERER_SERVICE"""")
        }

        // Keep libchrome's RELRO private so the native hook can patch imports.
        // Costs a few MB per child process; behavior is otherwise unchanged.
        SharedRelroConsumerFingerprint.match().method.addInstructions(0, "return-void")

        // The App Zygote produces the shared RELRO and remaps its own copy
        // read-only before forking renderers. Load without spawning it.
        val producer = SharedRelroProducerFingerprint.match().method
        val producerInstructions = producer.implementation!!.instructions.toList()
        // Only the PRODUCE call passes a literal true; the CONSUME call passes false.
        fun literalBefore(index: Int, register: Int): Int? {
            for (i in index - 1 downTo 0) {
                val previous = producerInstructions[i]
                if (previous is OneRegisterInstruction && previous.registerA == register) {
                    return if (previous.opcode == Opcode.CONST_4)
                        (previous as NarrowLiteralInstruction).narrowLiteral else null
                }
            }
            return null
        }
        val spawnCalls = producerInstructions.mapIndexedNotNull { index, instruction ->
            val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            if (instruction.opcode == Opcode.INVOKE_STATIC &&
                call?.definingClass == LINKER_JNI_CLASS && call.name == "nativeLoadLibrary" &&
                call.parameterTypes.lastOrNull()?.toString() == "Z" &&
                literalBefore(index, (instruction as FiveRegisterInstruction).registerE) == 1
            ) index to instruction else null
        }
        if (spawnCalls.size != 1) {
            throw PatchException("Chromium RELRO producer load must be unique: ${spawnCalls.size}")
        }
        val (spawnIndex, spawnCall) = spawnCalls.single()
        val spawnRegister = (spawnCall as FiveRegisterInstruction).registerE
        if (spawnRegister > 15 || producerInstructions[spawnIndex + 1]
                .opcode != Opcode.MOVE_RESULT) {
            throw PatchException("Unsupported Chromium RELRO producer call shape")
        }
        // spawnRelroRegion is the literal true in the producer branch; restore it after the call.
        producer.addInstructions(spawnIndex + 2, "const/4 v$spawnRegister, 0x1")
        producer.addInstructions(spawnIndex, "const/4 v$spawnRegister, 0x0")

        val childLaunch = ChildProcessLaunchFingerprint.match().method
        childLaunch.addInstructions(
            0,
            """
                move-object/from16 v0, p3
                invoke-static {v0}, $BOOTSTRAP_CLASS->augmentChildDescriptors(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                check-cast v0, [Lorg/chromium/base/process_launcher/IFileDescriptorInfo;
                move-object/16 p3, v0
                move-object/from16 v0, p2
                invoke-static {v0}, $BOOTSTRAP_CLASS->augmentChildArgs([Ljava/lang/String;)[Ljava/lang/String;
                move-result-object v0
                move-object/16 p2, v0
            """,
        )

        val loaders = mutableListOf<com.android.tools.smali.dexlib2.iface.Method>()
        classDefForEach { classDef ->
            classDef.methods.filterTo(loaders, ::isChromiumLibraryLoader)
        }
        if (loaders.size != 1) {
            throw PatchException("Chromium library loader must be unique: ${loaders.size} candidates")
        }
        val match = LibraryLoaderFingerprint.match(loaders.single())
        val method = match.method
        val loadLibraryCalls = method.implementation!!.instructions
            .mapIndexedNotNull { index, instruction ->
                val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                if (call?.definingClass == "Ljava/lang/System;" && call.name == "loadLibrary" &&
                    call.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;"))
                    index else null
            }
        if (loadLibraryCalls.size != 1) {
            throw PatchException("Ambiguous Chromium library load boundary: ${loadLibraryCalls.size} calls")
        }
        val loadLibraryIndex = loadLibraryCalls.single()

        // Activate immediately after Chromium's load. Prepare at method entry,
        // while p1 still contains ApplicationInfo. Chromium 159 adds a trailing
        // boolean in p2. Chromium later reuses p1 for the native library name.
        method.addInstructions(
            loadLibraryIndex + 1,
            """
                invoke-static {}, $BOOTSTRAP_CLASS->afterChromiumLoad()V
            """,
        )
        method.addInstructions(
            0,
            """
                invoke-static {p1}, $BOOTSTRAP_CLASS->beforeChromiumLoad(Landroid/content/pm/ApplicationInfo;)V
            """,
        )

        // Sandboxed renderers usually inherit libchrome from Chromium's app
        // zygote, so the System.loadLibrary call above is skipped in exactly
        // the processes that paint web pages.  This delegate is the stable
        // child-process boundary: command-line arguments and inherited FDs are
        // already present, while native renderer startup has not happened yet.
        val childStartup = ChildNativeStartupFingerprint.match().method
        childStartup.addInstructions(
            0,
            """
                invoke-static {p1}, $BOOTSTRAP_CLASS->beforeChildNativeStartup(Landroid/content/Context;)V
            """,
        )
        childStartup.implementation!!.instructions
            .mapIndexedNotNull { index, instruction ->
                if (instruction.opcode == Opcode.RETURN_VOID) index else null
            }
            .asReversed()
            .forEach { returnIndex ->
                childStartup.addInstructions(
                    returnIndex,
                    """
                        invoke-static {}, $BOOTSTRAP_CLASS->afterChromiumLoad()V
                    """,
                )
            }

        // Both files must be present in Chromium's official payload or its
        // child cleanup closes them. Their numeric FDs may change during native
        // registration, so the second hook rebinds and rewrites both paths.
        ChildArgumentsFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static {p1}, $BOOTSTRAP_CLASS->attachChildConfigDescriptor(Ljava/lang/Object;)V
            """,
        )

        val descriptorRegistration = ChildDescriptorRegistrationFingerprint.match()
        val nativeRegistrationCalls = descriptorRegistration.method
            .implementation!!.instructions.mapIndexedNotNull { index, instruction ->
                val reference = (instruction as? ReferenceInstruction)
                    ?.reference as? MethodReference ?: return@mapIndexedNotNull null
                if (reference.definingClass == "LJ/N;" &&
                    reference.returnType == "V" &&
                    reference.parameterTypes.map(CharSequence::toString) ==
                    listOf(
                        "I",
                        "Ljava/lang/Object;", "Ljava/lang/Object;",
                        "Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;",
                    )) index else null
            }
        if (nativeRegistrationCalls.size != 1) {
            val nativeCalls = descriptorRegistration.method.implementation!!.instructions
                .mapNotNull { ((it as? ReferenceInstruction)?.reference as? MethodReference) }
                .filter { it.definingClass == "LJ/N;" }
                .joinToString(" | ") { reference ->
                    "${reference.name}(${reference.parameterTypes.joinToString()})${reference.returnType}"
                }
            throw PatchException(
                "Chromium child descriptor registration must be unique " +
                    "(found ${nativeRegistrationCalls.size}): $nativeCalls",
            )
        }
        descriptorRegistration.method.addInstructions(
            nativeRegistrationCalls.single() + 1,
            """
                invoke-static {}, $BOOTSTRAP_CLASS->afterChildDescriptorsRegistered()V
            """,
        )
    }
}

/**
 * Adds the font picker to the settings screen that holds every preference in [neighbours].
 * [attributes] are the entry's `android:` attributes besides its key.
 */
internal fun ResourcePatchContext.addFontPicker(
    port: ChromiumFontPort,
    screen: String,
    neighbours: List<String>,
    attributes: Map<String, String>,
) {
    // Patcher 2 decodes resources on request; a directory only lists decoded files.
    decode("res/xml")
    val candidates = get("res/xml").listFiles { file ->
        if (!file.isFile || file.extension != "xml") return@listFiles false
        val content = file.readText()
        neighbours.all { content.contains("android:key=\"$it\"") }
    }.orEmpty()
    val settings = candidates.singleOrNull() ?: throw PatchException(
        "${port.browser} $screen settings resource fingerprint mismatch: " +
            "candidates=${candidates.map(File::getName)}",
    )

    document("res/xml/${settings.name}").use { preferences ->
        if (preferences.hasElement("Preference", "key", port.preferenceKey)) return@use
        fun element(name: String, values: Map<String, String>) = preferences.createElement(name).apply {
            values.forEach { (attribute, value) ->
                setAttributeNS(ANDROID_NAMESPACE, "android:$attribute", value)
            }
        }
        val preference = element("Preference", mapOf("key" to port.preferenceKey) + attributes)
        preference.appendChild(
            element(
                "intent",
                mapOf(
                    "action" to "android.intent.action.VIEW",
                    "targetPackage" to port.packageName,
                    "targetClass" to CUSTOM_FONT_ACTIVITY,
                ),
            ),
        )
        preferences.documentElement.appendChild(preference)
    }

    document("AndroidManifest.xml").use { manifest ->
        val permission = "android.permission.QUERY_ALL_PACKAGES"
        if (!manifest.hasElement("uses-permission", "name", permission)) {
            val root = manifest.documentElement
            root.insertBefore(
                manifest.createElement("uses-permission").apply {
                    setAttributeNS(ANDROID_NAMESPACE, "android:name", permission)
                },
                root.firstChild,
            )
        }
        val application = manifest.getElementsByTagName("application").item(0)
            ?: throw PatchException("${port.browser} application element not found")
        fun ensureActivity(className: String, theme: String, process: String? = null) {
            if (manifest.hasElement("activity", "name", className)) return
            application.appendChild(
                manifest.createElement("activity").apply {
                    setAttributeNS(ANDROID_NAMESPACE, "android:name", className)
                    setAttributeNS(ANDROID_NAMESPACE, "android:exported", "false")
                    setAttributeNS(ANDROID_NAMESPACE, "android:theme", theme)
                    setAttributeNS(ANDROID_NAMESPACE, "android:excludeFromRecents", "true")
                    process?.let { setAttributeNS(ANDROID_NAMESPACE, "android:process", it) }
                },
            )
        }
        ensureActivity(CUSTOM_FONT_ACTIVITY, "@android:style/Theme.Material.Light.NoActionBar")
        ensureActivity(RESTART_ACTIVITY, "@android:style/Theme.Translucent.NoTitleBar", ":font_restart")
    }
}

private fun Document.hasElement(tag: String, attribute: String, value: String): Boolean {
    val nodes = getElementsByTagName(tag)
    return (0 until nodes.length).any { index ->
        val element = nodes.item(index) as Element
        element.getAttributeNS(ANDROID_NAMESPACE, attribute) == value ||
            element.getAttribute("android:$attribute") == value
    }
}
