/*
 * Forked from:
 * https://gitlab.com/ReVanced/revanced-patches/-/blob/main/patches/src/main/kotlin/app/revanced/patches/googlephotos/misc/gms/GmsCoreSupportPatch.kt
 */
package app.morphe.patches.googlephotos.misc.gms

import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.googlephotos.misc.extension.sharedExtensionPatch
import app.morphe.patches.googlephotos.misc.gms.Constants.MORPHE_PHOTOS_PACKAGE_NAME
import app.morphe.patches.googlephotos.misc.gms.Constants.PHOTOS_PACKAGE_NAME
import app.morphe.patches.googlephotos.misc.gms.Constants.PHOTOS_PACKAGE_SIGNATURE
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.gms.PackageNameConfig
import app.morphe.patches.shared.misc.gms.gmsCoreSupportPatch
import app.morphe.patches.shared.misc.settings.preference.BasePreferenceScreen
import app.morphe.patches.shared.misc.settings.preference.PreferenceScreenPreference
import app.morphe.util.asSequence
import app.morphe.util.getNode
import app.morphe.util.setExtensionIsPatchIncluded
import org.w3c.dom.Element

private var resolvedPackageNameGetter: () -> String? = { MORPHE_PHOTOS_PACKAGE_NAME }

@Suppress("unused")
val gmsCoreSupportPatch = gmsCoreSupportPatch(
    fromPackageName = PHOTOS_PACKAGE_NAME,
    toPackageName = MORPHE_PHOTOS_PACKAGE_NAME,
    spoofedPackageSignature = PHOTOS_PACKAGE_SIGNATURE,
    mainActivityOnCreateFingerprint = HomeActivityOnCreateFingerprint,
    extensionPatch = sharedExtensionPatch,
    gmsCoreSupportResourcePatchFactory = ::gmsCoreSupportResourcePatch,
    executeBlock = {
        val resolvedPackageName = resolvedPackageNameGetter()
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: MORPHE_PHOTOS_PACKAGE_NAME

        require(Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$").matches(resolvedPackageName)) {
            "Invalid package name: \"$resolvedPackageName\". " +
                "It must contain at least two dot-separated segments, each starting with a letter."
        }

        if (resolvedPackageName == PHOTOS_PACKAGE_NAME) {
            PackageNameConfig.useOfficialPackageName = true
            PackageNameConfig.customPackageName = ""
        } else {
            PackageNameConfig.useOfficialPackageName = false
            PackageNameConfig.customPackageName =
                if (resolvedPackageName == MORPHE_PHOTOS_PACKAGE_NAME) "" else resolvedPackageName
        }

        // Modular internal subsystems
        applyGmsCoreAvatar()
        applyGmsCoreMaps()
        applyGmsCoreBackup()
        applyGmsCoreMars()
        applyGmsCoreDynamicLinks()
        applyGmsCoreSystemCompat()
        setExtensionIsPatchIncluded("Lapp/morphe/extension/shared/patches/GmsCoreSupportPatch;")
    },
    finalizeBlock = {
        applyGmsCoreMarsFinalize()
        applyGmsCorePlayStoreBlockerFinalize()
    },
) {
    availability { installer, _ ->
        when (installer) {
            InstallerType.MOUNT -> PatchAvailability.UNAVAILABLE
            InstallerType.STANDARD, InstallerType.SHIZUKU -> PatchAvailability.REQUIRED
        }
    }

    dependsOn(
        deviceComplianceCheckPatch,
    )

    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)

    val packageNameOption = stringOption(
        key = "package-name",
        default = MORPHE_PHOTOS_PACKAGE_NAME,
        values = mapOf(
            "Morphe default" to MORPHE_PHOTOS_PACKAGE_NAME,
            "Official package" to PHOTOS_PACKAGE_NAME,
            "Clone variant" to "$MORPHE_PHOTOS_PACKAGE_NAME.clone",
        ),
        title = "Package name",
        description = "Select a preset or tap the field to type a custom package name. " +
            "Presets: Morphe default ($MORPHE_PHOTOS_PACKAGE_NAME), " +
            "Official ($PHOTOS_PACKAGE_NAME), Clone ($MORPHE_PHOTOS_PACKAGE_NAME.clone).",
        required = false,
    )
    resolvedPackageNameGetter = { packageNameOption.value }
}

/**
 * Minimal preference screen used only to satisfy the shared GmsCore support
 * resource patch API. Google Photos does not currently expose a dedicated
 * Morphe settings UI, so the committed screen is intentionally a no-op.
 */
private object DummyPreferenceScreen : BasePreferenceScreen() {
    val SCREEN = Screen(
        key = "morphe_settings_googlephotos_screen_1_misc",
        summaryKey = null,
    )

    override fun commit(screen: PreferenceScreenPreference) {
        // No-op: Google Photos does not have a dedicated Morphe settings screen yet.
    }
}

private fun gmsCoreSupportResourcePatch() =
    app.morphe.patches.shared.misc.gms.gmsCoreSupportResourcePatch(
        fromPackageName = PHOTOS_PACKAGE_NAME,
        toPackageName = MORPHE_PHOTOS_PACKAGE_NAME,
        spoofedPackageSignature = PHOTOS_PACKAGE_SIGNATURE,
        screen = DummyPreferenceScreen.SCREEN,
        executeBlock = {
            document("AndroidManifest.xml").use { document ->
                val manifest = document.getNode("manifest") as Element
                val vc = manifest.getAttribute("android:versionCode")
                if (!vc.isNullOrEmpty()) {
                    vc.toIntOrNull()?.let { PackageNameConfig.originalVersionCode = it }
                }
            }
        },
    ) {
        finalize {
            if (PackageNameConfig.isPackageNameChangeEnabled) {
                val targetPackageName = PackageNameConfig.effectivePackageName.ifEmpty { MORPHE_PHOTOS_PACKAGE_NAME }

                document("AndroidManifest.xml").use { document ->
                    val manifest = document.getNode("manifest") as Element
                    val originalPackageName = manifest.getAttribute("package")

                    manifest.setAttribute("package", targetPackageName)

                    val permissions = manifest.getElementsByTagName("permission").asSequence()
                    val usesPermissions = manifest.getElementsByTagName("uses-permission").asSequence()

                    (permissions + usesPermissions)
                        .map { it as Element }
                        .forEach { elem ->
                            val name = elem.getAttribute("android:name")
                            if (name.startsWith("$originalPackageName.")) {
                                elem.setAttribute("android:name", name.replace(originalPackageName, targetPackageName))
                            }
                        }

                    val components = (
                        manifest.getElementsByTagName("activity").asSequence() +
                        manifest.getElementsByTagName("service").asSequence() +
                        manifest.getElementsByTagName("provider").asSequence() +
                        manifest.getElementsByTagName("receiver").asSequence()
                    ).map { it as Element }

                    for (comp in components) {
                        val perm = comp.getAttribute("android:permission")
                        if (perm.startsWith("$originalPackageName.")) {
                            comp.setAttribute("android:permission", perm.replace(originalPackageName, targetPackageName))
                        }
                    }

                    val isCloneVariant = targetPackageName != MORPHE_PHOTOS_PACKAGE_NAME
                    val providers = manifest.getElementsByTagName("provider").asSequence()
                    for (node in providers) {
                        val provider = node as Element
                        val authorities = provider.getAttribute("android:authorities")
                        if (authorities.contains("api.mars")) {
                            provider.setAttribute("android:authorities", "$targetPackageName.api.mars")
                        } else if (authorities.startsWith("$originalPackageName.")) {
                            provider.setAttribute("android:authorities", authorities.replace(originalPackageName, targetPackageName))
                        } else if (isCloneVariant && authorities.isNotEmpty()) {
                            // Fixed, non package-prefixed authorities (e.g. Samsung's
                            // SyncStatusContentProvider) would collide between side-by-side
                            // variants and fail with INSTALL_FAILED_CONFLICTING_PROVIDER.
                            provider.setAttribute(
                                "android:authorities",
                                authorities.split(';').joinToString(";") { authority ->
                                    if (authority.startsWith("$targetPackageName.")) authority
                                    else "$targetPackageName.$authority"
                                },
                            )
                        }
                    }
                }
            }

            document("AndroidManifest.xml").use { document ->
                val manifest = document.getNode("manifest") as Element
                val targetPackageName = if (PackageNameConfig.isPackageNameChangeEnabled) {
                    PackageNameConfig.effectivePackageName.ifEmpty { MORPHE_PHOTOS_PACKAGE_NAME }
                } else {
                    PHOTOS_PACKAGE_NAME
                }

                // Fix for Issue #80: On Android < 13, AndroidX dynamic receivers require this permission in manifest.
                val dynamicReceiverPerm = "$targetPackageName.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"
                val existingPerms = manifest.getElementsByTagName("permission").asSequence()
                    .map { (it as Element).getAttribute("android:name") }
                    .toSet()
                if (dynamicReceiverPerm !in existingPerms) {
                    val permNode = document.createElement("permission").apply {
                        setAttribute("android:name", dynamicReceiverPerm)
                        setAttribute("android:protectionLevel", "signature")
                    }
                    manifest.appendChild(permNode)
                }

                val existingUsesPerms = manifest.getElementsByTagName("uses-permission").asSequence()
                    .map { (it as Element).getAttribute("android:name") }
                    .toSet()
                if (dynamicReceiverPerm !in existingUsesPerms) {
                    val usesPermNode = document.createElement("uses-permission").apply {
                        setAttribute("android:name", dynamicReceiverPerm)
                    }
                    manifest.appendChild(usesPermNode)
                }

                if ("android.permission.MANAGE_EXTERNAL_STORAGE" !in existingUsesPerms) {
                    val permNode = document.createElement("uses-permission").apply {
                        setAttribute("android:name", "android.permission.MANAGE_EXTERNAL_STORAGE")
                    }
                    manifest.appendChild(permNode)
                }

                if (PackageNameConfig.useOfficialPackageName) {
                    manifest.setAttribute("android:versionCode", Int.MAX_VALUE.toString())
                }
            }

            // Bundle official phenotype baseline assets into APK assets
            val phenotypeAssets = listOf(
                "com.google.android.apps.photos.phenotype.xml",
                "phenotype_account_file.xml",
            )
            for (name in phenotypeAssets) {
                val stream = object {}.javaClass.classLoader.getResourceAsStream("app/morphe/patches/googlephotos/phenotype/$name")
                if (stream != null) {
                    val target = this["assets/phenotype/$name", false]
                    target.parentFile?.mkdirs()
                    stream.use { input ->
                        target.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }
                }
            }

            // Bundle authentic Google Sans font assets into APK assets
            val fontAssets = listOf(
                "Google_Sans_Text-Bold.ttf",
                "Google_Sans_Text-Medium.ttf",
                "Google_Sans_Text-Regular.ttf",
            )
            for (name in fontAssets) {
                val stream = object {}.javaClass.classLoader.getResourceAsStream("app/morphe/patches/googlephotos/fonts/$name")
                if (stream != null) {
                    val target = this["assets/fonts/$name", false]
                    target.parentFile?.mkdirs()
                    stream.use { input ->
                        target.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }
                }
            }
        }
    }
