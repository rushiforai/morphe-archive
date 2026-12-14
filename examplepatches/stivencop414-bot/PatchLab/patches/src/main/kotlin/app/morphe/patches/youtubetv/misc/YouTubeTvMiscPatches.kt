package app.morphe.patches.youtubetv.misc

import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.shared.compat.AppCompatibilities

private const val ORIGINAL_PACKAGE_NAME = AppCompatibilities.YOUTUBE_TV_PACKAGE
private const val DEFAULT_PACKAGE_NAME = "app.patchlab.android.youtube.tv"
private val PACKAGE_NAME_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

@Suppress("unused")
val changeTvPackageNamePatch = patch(
    name = "Change package name",
    description = "[Experimental] Installs patched YouTube for Android TV side-by-side under a distinct package " +
        "name alongside the preinstalled system YouTube TV app, updating permissions, taskAffinity, and dedicated " +
        "process names.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.youtubeTv())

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
        description = "The package name of the patched YouTube for Android TV app. Must differ from $ORIGINAL_PACKAGE_NAME.",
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
                        (name == "android:process" || name == "android:taskAffinity") &&
                            value.startsWith("$ORIGINAL_PACKAGE_NAME.") -> rename(value)
                        else -> renamedPermissions[value] ?: value
                    }
                    if (replaced != value) element.setAttribute(name, replaced)
                }
            }
            manifest.root.setAttribute("package", newPackageName)
        }
    }
}

@Suppress("unused")
val unlockTvNonLeanbackDevicesPatch = patch(
    name = "Allow install on phones and tablets",
    description = "[Experimental] Marks android.software.leanback as optional (required=\"false\") in " +
        "AndroidManifest.xml so YouTube for Android TV can also be installed on Android phones, tablets, DeX setups, " +
        "and non-TV emulators.",
    default = true,
) {
    category("Misc")
    compatibleWith(*AppCompatibilities.youtubeTv())

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("uses-feature").forEach { feat ->
                if (feat.attribute("android:name") == "android.software.leanback") {
                    feat.setAttribute("android:required", "false")
                }
            }
        }
    }
}
