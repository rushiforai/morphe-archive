/*
 * The manifest package/provider/permission rename technique is adapted from Morphe's
 * "Clone app" and "GmsCore support" patches (GPLv3):
 * https://github.com/MorpheApp/morphe-patches (patches/all/misc/clone/CloneAppPatch.kt,
 * patches/shared/misc/gms/GmsCoreSupportPatch.kt), themselves hard forked from ReVanced.
 * No GmsCore / microG redirection is done here.
 */

package app.kidsfilter.patches.packagename

import app.kidsfilter.patches.shared.Constants.COMPATIBILITY_YOUTUBE_KIDS
import app.kidsfilter.patches.shared.Constants.YOUTUBE_KIDS_PACKAGE_NAME
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val ORIGINAL_PACKAGE_NAME = YOUTUBE_KIDS_PACKAGE_NAME
private const val DEFAULT_PACKAGE_NAME = "app.titaniumgui.android.apps.youtube.kids"
private const val DEFAULT_APP_NAME = "YT Kids"

/** Path fragment the app searches for in its files directory (see [AssetScannerFingerprint]). */
private const val ORIGINAL_FILES_PATH = "$ORIGINAL_PACKAGE_NAME/files"

/** Element tags whose android:name declares a custom permission owned by the app. */
private val PERMISSION_DECLARATION_TAGS = setOf("permission", "permission-group", "permission-tree")

/**
 * Android package name rules: at least two segments separated by dots, each segment starts with
 * a letter and contains only letters, digits and underscores.
 */
private val VALID_PACKAGE_NAME_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

/** Renames a name owned by the app: "<original>.X" -> "<new>.X", anything else -> "<new>_X". */
private fun renameOwnedName(name: String, newPackageName: String) = when {
    name == ORIGINAL_PACKAGE_NAME -> newPackageName
    name.startsWith("$ORIGINAL_PACKAGE_NAME.") -> newPackageName + name.removePrefix(ORIGINAL_PACKAGE_NAME)
    else -> "${newPackageName}_$name"
}

@Suppress("unused")
val changePackageNamePatch = patch(
    name = "Change package name",
    description = "Installs the patched app under its own package name and launcher name, so it can be " +
        "installed next to the official YouTube Kids app and is never replaced by its updates.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_KIDS)

    val packageNameOption = stringOption(
        key = "packageName",
        default = DEFAULT_PACKAGE_NAME,
        values = mapOf("Default" to DEFAULT_PACKAGE_NAME),
        title = "Package name",
        description = "Package name of the patched app. Must differ from the official app.",
        required = true,
    ) {
        it != null && it.matches(VALID_PACKAGE_NAME_REGEX) && it != ORIGINAL_PACKAGE_NAME
    }

    val appNameOption = stringOption(
        key = "appName",
        default = DEFAULT_APP_NAME,
        values = mapOf("Default" to DEFAULT_APP_NAME),
        title = "App name",
        description = "Name of the patched app in the launcher. Leave empty to keep the original name.",
        required = false,
    )

    // Renamed authorities / permissions, collected in execute and applied to the manifest in
    // finalize (after every other patch has edited the manifest).
    val renamedAuthorities = mutableMapOf<String, String>()
    val renamedPermissions = mutableMapOf<String, String>()

    execute {
        val newPackageName = packageNameOption.value!!

        // region Collect what the app declares and would collide with the official app.

        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("provider").forEach { provider ->
                provider.attribute("android:authorities").orEmpty().split(';')
                    .filter { it.isNotEmpty() }
                    .forEach { authority ->
                        if (authority.startsWith('@')) {
                            throw PatchException("Resource reference provider authorities are not supported: $authority")
                        }
                        renamedAuthorities[authority] = renameOwnedName(authority, newPackageName)
                    }
            }
            manifest.elements().filter { it.tag in PERMISSION_DECLARATION_TAGS }.forEach { declaration ->
                val name = declaration.attribute("android:name").orEmpty()
                if (name.isEmpty() || name.startsWith('.')) return@forEach
                renamedPermissions[name] = renameOwnedName(name, newPackageName)
            }
        }

        // endregion

        // region Dex: hard-coded authorities, content:// URIs and permissions.

        val exactReplacements = renamedAuthorities + renamedPermissions
        replaceStrings(exactReplacements.map { (from, to) -> string(from) to to })

        val uriPrefixes = renamedAuthorities.map { (from, to) -> "content://$from" to "content://$to" }
        replaceStrings(string("content://", StringComparisonType.STARTS_WITH)) { _, _, value ->
            uriPrefixes.firstOrNull { (from, _) -> value == from || value.startsWith("$from/") }
                ?.let { (from, to) -> to + value.removePrefix(from) }
        }

        // endregion

        // region Dex: downloaded asset paths under getFilesDir() (/data/user/0/<package>/files).

        val newFilesPath = "$newPackageName/files"
        if (newFilesPath.length > Byte.MAX_VALUE) {
            throw PatchException("Package name is too long: $newPackageName")
        }
        if (replaceStrings(string(ORIGINAL_FILES_PATH) to newFilesPath) == 0) {
            throw PatchException("\"$ORIGINAL_FILES_PATH\" not found")
        }

        AssetScannerFingerprint.method.apply {
            // add-int/lit8 vA, vB, 0x2a directly after the (discarded) String.length() call.
            val offsetIndices = instructions.indices.filter { i ->
                val instruction = instructions[i]
                i > 0 && instruction.opcode == Opcode.ADD_INT_LIT8 &&
                    (instruction as NarrowLiteralInstruction).narrowLiteral == ORIGINAL_FILES_PATH.length &&
                    ((instructions[i - 1] as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == "Ljava/lang/String;" && it.name == "length"
                    } == true
            }
            if (offsetIndices.size != 2) {
                throw PatchException("Expected 2 asset path offsets, found ${offsetIndices.size}")
            }
            offsetIndices.forEach { index ->
                val add = getInstruction<TwoRegisterInstruction>(index)
                replaceInstruction(
                    index,
                    "add-int/lit8 v${add.registerA}, v${add.registerB}, ${newFilesPath.length}",
                )
            }
        }

        // endregion
    }

    finalize {
        val newPackageName = packageNameOption.value!!
        val searchableResources = mutableSetOf<String>()

        resourceXml("AndroidManifest.xml").use { manifest ->
            // Component names are already fully qualified in this app; keep them so (a relative
            // name would resolve against the new package and point to a missing class).
            manifest.elements().forEach { element ->
                if (element.tag in setOf("application", "activity", "activity-alias", "service", "receiver", "provider")) {
                    val name = element.attribute("android:name")
                    if (name != null && name.startsWith('.')) {
                        element.setAttribute("android:name", ORIGINAL_PACKAGE_NAME + name)
                    }
                    val target = element.attribute("android:targetActivity")
                    if (target != null && target.startsWith('.')) {
                        element.setAttribute("android:targetActivity", ORIGINAL_PACKAGE_NAME + target)
                    }
                }
            }

            manifest.root.setAttribute("package", newPackageName)

            // Custom permissions: declarations and every reference to them.
            manifest.elements().forEach { element ->
                element.attributeNames.toList().forEach { attribute ->
                    val value = element.attribute(attribute) ?: return@forEach
                    renamedPermissions[value]?.let { element.setAttribute(attribute, it) }
                }
            }

            manifest.elements("provider").forEach { provider ->
                val authorities = provider.attribute("android:authorities") ?: return@forEach
                provider.setAttribute(
                    "android:authorities",
                    authorities.split(';').joinToString(";") {
                        renamedAuthorities[it] ?: renameOwnedName(it, newPackageName)
                    },
                )
            }

            manifest.elements("meta-data")
                .filter { it.attribute("android:name") == "android.app.searchable" }
                .mapNotNull { it.attribute("android:resource") }
                .forEach { searchableResources += it }

            appNameOption.value?.takeIf { it.isNotBlank() }?.let { appName ->
                manifest.elements("application").first().setAttribute("android:label", appName)
            }
        }

        // Search suggestion authority used by the system SearchManager.
        searchableResources.forEach { resource ->
            val name = resource.removePrefix("@xml/").takeIf { it != resource }
                ?: throw PatchException("Unexpected searchable resource: $resource")
            resourceXml("res/xml/$name.xml").use { searchable ->
                searchable.root.attribute("android:searchSuggestAuthority")?.let { authority ->
                    renamedAuthorities[authority]?.let {
                        searchable.root.setAttribute("android:searchSuggestAuthority", it)
                    }
                }
            }
        }
    }
}
