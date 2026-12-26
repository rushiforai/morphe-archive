package app.morphe.patches.music.misc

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

private const val ORIGINAL_PACKAGE_NAME = AppCompatibilities.YOUTUBE_MUSIC_PACKAGE
private const val DEFAULT_PACKAGE_NAME = "app.patchlab.android.apps.youtube.music"
private const val YOUTUBE_FALLBACK_FILEPROVIDER = "com.google.android.youtube.fileprovider"
private val PACKAGE_NAME_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")
private val HARDCODED_AUTHORITY_SUFFIXES = listOf(".fileprovider")

internal object MusicPrimesPackageAllowlistFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("com.android.vending", "com.google.android.GoogleCamera", ORIGINAL_PACKAGE_NAME),
)

@Suppress("unused")
val changeMusicPackageNamePatch = patch(
    name = "Change package name",
    description = "Installs patched YouTube Music side-by-side under a distinct package name, updating " +
        "manifest permissions, content provider authorities, hardcoded FileProvider authorities/fallbacks, " +
        "and the Primes lifecycle allowlist. Signing in requires the \"GmsCore support\" patch and Morphe MicroG.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.youtubeMusic())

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
        description = "The package name of the patched YouTube Music app. Must differ from $ORIGINAL_PACKAGE_NAME.",
        required = true,
    ) { packageName ->
        packageName != null && packageName != ORIGINAL_PACKAGE_NAME && packageName.matches(PACKAGE_NAME_REGEX)
    }

    execute {
        val newPackageName = packageNameOption.value!!
        fun rename(value: String) = newPackageName + value.removePrefix(ORIGINAL_PACKAGE_NAME)

        resourceXml("AndroidManifest.xml").use { manifest ->
            val renamedPermissions = manifest.elements("permission")
                .mapNotNull { it.attribute("android:name") }
                .filter { it.startsWith("$ORIGINAL_PACKAGE_NAME.") }
                .associateWith { rename(it) }

            manifest.elements().forEach { element ->
                element.attributeNames.toList().forEach { name ->
                    val value = element.attribute(name) ?: return@forEach
                    val replaced = when {
                        name == "android:authorities" -> value.split(';').joinToString(";") { authority ->
                            if (authority.startsWith("$ORIGINAL_PACKAGE_NAME.")) rename(authority) else authority
                        }
                        else -> renamedPermissions[value] ?: value
                    }
                    if (replaced != value) element.setAttribute(name, replaced)
                }
            }
            manifest.root.setAttribute("package", newPackageName)
        }

        resourceXmlOrNull("res/xml/searchable.xml")?.use { searchable ->
            searchable.elements("searchable").forEach { elem ->
                val authority = elem.attribute("android:searchSuggestAuthority") ?: return@forEach
                if (authority.startsWith("$ORIGINAL_PACKAGE_NAME.")) {
                    elem.setAttribute("android:searchSuggestAuthority", rename(authority))
                }
            }
        }

        MusicPrimesPackageAllowlistFingerprint.method.apply {
            val index = indexOfFirstStringInstructionOrThrow(ORIGINAL_PACKAGE_NAME)
            val register = getInstruction<OneRegisterInstruction>(index).registerA
            replaceInstruction(index, "const-string v$register, \"$newPackageName\"")
        }

        // Update hardcoded `<pkg>.fileprovider` strings AND the fallback `com.google.android.youtube.fileprovider`
        // inside package-switch FileProvider resolvers (e.g. Laeja;.u / Lnnl;.g) where getPackageName() hash-switch
        // falls through when renamed.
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
                        if (string != original && string != YOUTUBE_FALLBACK_FILEPROVIDER) return@forEachIndexed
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
