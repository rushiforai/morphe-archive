package app.morphe.patches.youtube.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.resourceXmlOrNull
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.indexOfFirstStringInstructionOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

private const val ORIGINAL_PACKAGE_NAME = AppCompatibilities.YOUTUBE_PACKAGE
private const val DEFAULT_PACKAGE_NAME = "app.patchlab.android.youtube"

/** At least two segments; each starts with a letter and has only letters, digits and underscores. */
private val PACKAGE_NAME_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

/**
 * Content provider authorities that the code names as string constants, instead of building them
 * from `Context.getPackageName()`. Observed in 21.46.524: `"<package>.fileprovider"` (`Lagdd;`,
 * `Lagyg;`, `Lavye;`) and `"<package>.SuggestionProvider"` (`Lito;`).
 */
private val HARDCODED_AUTHORITY_SUFFIXES = listOf(".fileprovider", ".SuggestionProvider")

/**
 * Primes (Google's performance library) throws `IllegalStateException("Primes did not observe
 * lifecycle events in the expected order. <package> is not initializing in Application#onCreate")`
 * from `onActivityDestroyed` unless the package is in an allowlist of app package names
 * (`Laagw;->a()Z` in 21.46.524). The allowlist names the original package, so a renamed app
 * crashes when its first activity is destroyed. The entry is changed to the new package name.
 */
internal object PrimesPackageAllowlistFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("com.android.vending", "com.google.android.GoogleCamera", ORIGINAL_PACKAGE_NAME),
)

/** Static launcher shortcuts that open the app by its package name. */
private val SHORTCUT_FILES = listOf(
    "res/xml/main_shortcuts.xml",
    "res/xml/icon1_main_shortcuts.xml",
    "res/xml/icon2_main_shortcuts.xml",
    "res/xml/icon3_main_shortcuts.xml",
)

@Suppress("unused")
val changePackageNamePatch = patch(
    name = "Change package name",
    description = "Installs the patched YouTube under a different package name, next to the original app " +
        "(the original cannot be replaced by an app with another signature). Renames the app's own permissions, " +
        "content providers and launcher shortcuts so both apps can be installed together. " +
        "Signing in with a Google account needs the \"GmsCore support\" patch and microG RE.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.youtube())

    // A mount install replaces the original app in place, so it needs the original package name.
    availability { installer, _ ->
        when (installer) {
            InstallerType.MOUNT -> PatchAvailability.UNAVAILABLE
            InstallerType.STANDARD, InstallerType.SHIZUKU -> PatchAvailability.ENABLED
        }
    }

    val packageNameOption = stringOption(
        key = "packageName",
        default = DEFAULT_PACKAGE_NAME,
        values = mapOf("PatchLab" to DEFAULT_PACKAGE_NAME),
        title = "Package name",
        description = "The package name of the patched app. It must differ from $ORIGINAL_PACKAGE_NAME.",
        required = true,
    ) { packageName ->
        packageName != null && packageName != ORIGINAL_PACKAGE_NAME && packageName.matches(PACKAGE_NAME_REGEX)
    }

    execute {
        val newPackageName = packageNameOption.value!!
        fun rename(value: String) = newPackageName + value.removePrefix(ORIGINAL_PACKAGE_NAME)

        resourceXml("AndroidManifest.xml").use { manifest ->
            // Permissions the app declares in its own namespace, such as C2D_MESSAGE and the AndroidX
            // DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION. AndroidX builds the latter from getPackageName()
            // at runtime, so it must follow the new package name or registering receivers fails.
            val renamedPermissions = manifest.elements("permission")
                .mapNotNull { it.attribute("android:name") }
                .filter { it.startsWith("$ORIGINAL_PACKAGE_NAME.") }
                .associateWith { rename(it) }

            manifest.elements().forEach { element ->
                element.attributeNames.toList().forEach { name ->
                    val value = element.attribute(name) ?: return@forEach
                    val replaced = when {
                        // Two apps cannot declare the same authority.
                        name == "android:authorities" -> value.split(';').joinToString(";") { authority ->
                            if (authority.startsWith("$ORIGINAL_PACKAGE_NAME.")) rename(authority) else authority
                        }
                        // <permission>, <uses-permission> and android:permission attributes.
                        else -> renamedPermissions[value] ?: value
                    }
                    if (replaced != value) element.setAttribute(name, replaced)
                }
            }

            // Set last, so the loop above does not see the new name. Resource references to the
            // package are renamed by the patcher when it encodes the resources.
            manifest.root.setAttribute("package", newPackageName)
        }

        SHORTCUT_FILES.forEach { path ->
            resourceXmlOrNull(path)?.use { shortcuts ->
                shortcuts.elements("intent").forEach { intent ->
                    if (intent.attribute("android:targetPackage") == ORIGINAL_PACKAGE_NAME) {
                        intent.setAttribute("android:targetPackage", newPackageName)
                    }
                }
            }
        }

        resourceXmlOrNull("res/xml/searchable.xml")?.use { searchable ->
            searchable.elements("searchable").forEach { elem ->
                val authority = elem.attribute("android:searchSuggestAuthority") ?: return@forEach
                if (authority.startsWith("$ORIGINAL_PACKAGE_NAME.")) {
                    elem.setAttribute("android:searchSuggestAuthority", rename(authority))
                }
            }
        }

        PrimesPackageAllowlistFingerprint.method.apply {
            val index = indexOfFirstStringInstructionOrThrow(ORIGINAL_PACKAGE_NAME)
            val register = getInstruction<OneRegisterInstruction>(index).registerA
            replaceInstruction(index, "const-string v$register, \"$newPackageName\"")
        }

        HARDCODED_AUTHORITY_SUFFIXES.forEach { suffix ->
            val original = ORIGINAL_PACKAGE_NAME + suffix
            val replacement = ImmutableStringReference(newPackageName + suffix)

            classDefByStrings(original).forEach { classDef ->
                mutableClassDefBy(classDef).methods.forEach { method ->
                    val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                    instructions.forEachIndexed { index, instruction ->
                        if (instruction.opcode != Opcode.CONST_STRING && instruction.opcode != Opcode.CONST_STRING_JUMBO) {
                            return@forEachIndexed
                        }
                        val string = ((instruction as ReferenceInstruction).reference as StringReference).string
                        if (string != original) return@forEachIndexed

                        method.replaceInstruction(
                            index,
                            BuilderInstruction21c(
                                Opcode.CONST_STRING,
                                (instruction as OneRegisterInstruction).registerA,
                                replacement,
                            ),
                        )
                    }
                }
            }
        }
    }
}
