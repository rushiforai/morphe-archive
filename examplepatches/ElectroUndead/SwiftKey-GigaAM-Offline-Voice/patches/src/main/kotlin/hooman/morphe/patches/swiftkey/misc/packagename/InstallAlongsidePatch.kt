package hooman.morphe.patches.swiftkey.misc.packagename

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.ReferenceType
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility
import org.w3c.dom.Element

// Adapted from gusruben/swiftkey-mods (GPL-3.0); see THIRD_PARTY_NOTICES.md.
private const val ORIGINAL_PACKAGE = "com.touchtype.swiftkey"
private const val KEYBOARD_SERVICE = "com.touchtype.KeyboardService"

private val packageNameOption = stringOption(
    key = "packageName",
    default = "$ORIGINAL_PACKAGE.modded",
    title = "Package name",
    description = "Package name for the patched version. Must differ from the original so both versions can be installed side by side.",
    required = true,
) { value ->
    value != null && value.matches(Regex("^[a-z]\\w*(\\.[a-z]\\w*)+$")) && value != ORIGINAL_PACKAGE
}

private val appNameOption = stringOption(
    key = "appName",
    default = "SwiftKey Reborn (clone)",
    title = "App name",
    description = "Name shown in the launcher and the keyboard picker.",
    required = true,
)

private fun Element.rewriteTargetPackage(newPackage: String) {
    if (getAttribute("android:targetPackage") == ORIGINAL_PACKAGE) {
        setAttribute("android:targetPackage", newPackage)
    }
}

private val installAlongsideManifestPatch = resourcePatch {
    compatibleWith(swiftKeyCompatibility)

    execute {
        val newPackage = packageNameOption.value
            ?: throw PatchException("SwiftKey: the package name option has no value.")
        val appName = appNameOption.value
            ?: throw PatchException("SwiftKey: the app name option has no value.")

        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            manifest.setAttribute("package", newPackage)

            // Authorities and custom permissions must be unique per device, or the install fails.
            for (i in 0 until document.getElementsByTagName("provider").length) {
                val provider = document.getElementsByTagName("provider").item(i) as Element
                val authorities = provider.getAttribute("android:authorities")
                if (authorities.startsWith("$ORIGINAL_PACKAGE.")) {
                    provider.setAttribute(
                        "android:authorities",
                        newPackage + authorities.removePrefix(ORIGINAL_PACKAGE),
                    )
                }
            }
            for (tag in listOf("permission", "uses-permission")) {
                for (i in 0 until document.getElementsByTagName(tag).length) {
                    val element = document.getElementsByTagName(tag).item(i) as Element
                    val name = element.getAttribute("android:name")
                    if (name.startsWith("$ORIGINAL_PACKAGE.")) {
                        element.setAttribute(
                            "android:name",
                            newPackage + name.removePrefix(ORIGINAL_PACKAGE),
                        )
                    }
                }
            }

            // The switch keyboard menu uses the IME service's label, falling back to the app's.
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("SwiftKey: expected an application element.")
            application.setAttribute("android:label", appName)
            val keyboardServiceIndices = (0 until document.getElementsByTagName("service").length)
                .filter {
                    (document.getElementsByTagName("service").item(it) as Element)
                        .getAttribute("android:name") == KEYBOARD_SERVICE
                }
            // The IME service can also be declared with a relative name before decoding; the
            // decoded manifest carries the fully qualified one, which is what we match here.
            val keyboardService = keyboardServiceIndices.singleOrNull()?.let {
                document.getElementsByTagName("service").item(it) as Element
            } ?: throw PatchException("SwiftKey: expected exactly one $KEYBOARD_SERVICE service.")
            keyboardService.setAttribute("android:label", appName)
            keyboardService.rewriteTargetPackage(newPackage)

            // Preference screens inserted by other patches in this bundle read the package
            // attribute at patch time, so depending on execution order their targetPackage may
            // still hold the original name. Rewrite those now; screens inserted afterwards read
            // the already-renamed package and need no fix.
            val all = document.getElementsByTagName("*")
            for (i in 0 until all.length) {
                (all.item(i) as? Element)?.rewriteTargetPackage(newPackage)
            }
        }

        val resXml = get("res/xml")
        resXml.listFiles()?.filter { it.extension == "xml" }?.forEach { file ->
            document("res/xml/${file.name}").use { doc ->
                val all = doc.getElementsByTagName("*")
                for (i in 0 until all.length) {
                    (all.item(i) as? Element)?.rewriteTargetPackage(newPackage)
                }
            }
        }
    }
}

@Suppress("unused")
val installAlongsidePatch = bytecodePatch(
    name = "Install alongside the original",
    description = "Changes the package name and app name so the patched version installs alongside the Play Store version.",
    default = false,
) {
    compatibleWith(swiftKeyCompatibility)

    packageNameOption()
    appNameOption()

    dependsOn(installAlongsideManifestPatch)

    execute {
        val newPackage = packageNameOption.value
            ?: throw PatchException("SwiftKey: the package name option has no value.")

        // The app compares its own package name as literals: the main-process check in
        // SwiftKeyApplication, its own IME id ("pkg/.KeyboardService"), its own text fields,
        // FileProvider authorities. Exact matches only: longer strings (intent actions,
        // "com.touchtype.swiftkey.cesar") are separate identifiers and must stay.
        // This includes Resources.getIdentifier lookups: the patcher renames the resource
        // table's package too.
        val replacements = mapOf(
            ORIGINAL_PACKAGE to newPackage,
            "$ORIGINAL_PACKAGE/." to "$newPackage/.",
        )

        val classTypes = mutableListOf<String>()
        classDefForEach { classTypes += it.type }

        for (type in classTypes) {
            val mutableClass = mutableClassDefBy(type)
            for (method in mutableClass.methods) {
                method.implementation ?: continue
                method.instructions.toList().forEachIndexed { index, instruction ->
                    if (instruction.opcode.referenceType != ReferenceType.STRING) return@forEachIndexed
                    val reference = (instruction as? ReferenceInstruction)?.reference as? StringReference
                        ?: return@forEachIndexed
                    val replacement = replacements[reference.string] ?: return@forEachIndexed
                    val oneRegister = instruction as? OneRegisterInstruction ?: return@forEachIndexed
                    method.replaceInstruction(
                        index,
                        "${instruction.opcode.name} v${oneRegister.registerA}, \"$replacement\"",
                    )
                }
            }
        }
    }
}
