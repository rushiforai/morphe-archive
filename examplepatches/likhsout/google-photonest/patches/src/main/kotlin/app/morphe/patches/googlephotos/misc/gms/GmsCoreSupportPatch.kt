/*
 * Forked from:
 * https://gitlab.com/ReVanced/revanced-patches/-/blob/main/patches/src/main/kotlin/app/revanced/patches/googlephotos/misc/gms/GmsCoreSupportPatch.kt
 */
package app.morphe.patches.googlephotos.misc.gms

import app.morphe.patcher.patch.*
import app.morphe.patches.googlephotos.misc.extension.sharedExtensionPatch
import app.morphe.patches.googlephotos.misc.gms.Constants.MORPHE_PHOTOS_PACKAGE_NAME
import app.morphe.patches.googlephotos.misc.gms.Constants.PHOTOS_PACKAGE_NAME
import app.morphe.patches.googlephotos.misc.gms.Constants.PHOTOS_PACKAGE_SIGNATURE
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.gms.DEFAULT_GMS_CORE_VENDOR_GROUP_ID
import app.morphe.patches.shared.misc.gms.MORPHE_GMS_CORE_VENDOR_GROUP_ID
import app.morphe.patches.shared.misc.gms.PackageNameConfig
import app.morphe.patches.shared.misc.gms.gmsCoreSupportPatch
import app.morphe.util.*
import org.w3c.dom.Element

private var resolvedPackageNameGetter: () -> String? = { MORPHE_PHOTOS_PACKAGE_NAME }
private var resolvedGmsVendorGetter: () -> String? = { DEFAULT_GMS_CORE_VENDOR_GROUP_ID }

@Suppress("unused")
val gmsCoreSupportPatch = gmsCoreSupportPatch(
    fromPackageName = PHOTOS_PACKAGE_NAME,
    toPackageName = MORPHE_PHOTOS_PACKAGE_NAME,
    spoofedPackageSignature = PHOTOS_PACKAGE_SIGNATURE,
    gmsCoreVendorGroupId = {
        resolvedGmsVendorGetter()?.trim()?.takeIf { it.isNotEmpty() } ?: DEFAULT_GMS_CORE_VENDOR_GROUP_ID
    },
    mainActivityOnCreateFingerprint = HomeActivityOnCreateFingerprint,
    extensionPatch = sharedExtensionPatch,
    gmsCoreSupportResourcePatchFactory = ::gmsCoreSupportResourcePatch,
    executeBlock = {
        val resolvedPackageName = resolvedPackageNameGetter()?.trim()?.takeIf { it.isNotEmpty() } ?: MORPHE_PHOTOS_PACKAGE_NAME
        require(Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$").matches(resolvedPackageName)) {
            "Invalid package name: \"$resolvedPackageName\". It must contain at least two dot-separated segments, each starting with a letter."
        }
        if (resolvedPackageName == PHOTOS_PACKAGE_NAME) {
            PackageNameConfig.useOfficialPackageName = true
            PackageNameConfig.customPackageName = ""
        } else {
            PackageNameConfig.useOfficialPackageName = false
            PackageNameConfig.customPackageName = if (resolvedPackageName == MORPHE_PHOTOS_PACKAGE_NAME) "" else resolvedPackageName
        }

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

    dependsOn(deviceComplianceCheckPatch)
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
        description = "Select a preset. To type your own name, use \"Custom package name\" below. Presets: Morphe default ($MORPHE_PHOTOS_PACKAGE_NAME), Official ($PHOTOS_PACKAGE_NAME), Clone ($MORPHE_PHOTOS_PACKAGE_NAME.clone).",
        required = false,
    )
    // Plain free-text field (no presets) so a custom name can be typed in every patcher UI,
    // including ones that render preset options as a fixed list.
    val customPackageNameOption = stringOption(
        key = "custom-package-name",
        default = "",
        title = "Custom package name",
        description = "Optional. Type your own package name (for example com.example.photos). When filled in, it overrides the \"Package name\" preset above. Leave empty to use the preset. Needs at least two dot-separated parts, each starting with a letter.",
        required = false,
    )
    resolvedPackageNameGetter = {
        customPackageNameOption.value?.trim()?.takeIf { it.isNotEmpty() } ?: packageNameOption.value
    }

    val gmsProviderOption = stringOption(
        key = "gms-provider",
        default = DEFAULT_GMS_CORE_VENDOR_GROUP_ID,
        values = mapOf(
            "Legacy MicroG-RE / ReVanced (app.revanced)" to DEFAULT_GMS_CORE_VENDOR_GROUP_ID,
            "Morphe MicroG 8.0+ (app.morphe)" to MORPHE_GMS_CORE_VENDOR_GROUP_ID,
        ),
        title = "GmsCore / MicroG provider",
        description = "Select which MicroG / GmsCore package to target. Use \"app.revanced\" for MicroG-RE 7.x / ReVanced GmsCore (app.revanced.android.gms), or \"app.morphe\" for Morphe MicroG 8.0+ (app.morphe.android.gms).",
        required = false,
    )
    resolvedGmsVendorGetter = {
        gmsProviderOption.value?.trim()?.takeIf { it.isNotEmpty() } ?: DEFAULT_GMS_CORE_VENDOR_GROUP_ID
    }
}

private fun gmsCoreSupportResourcePatch() =
    app.morphe.patches.shared.misc.gms.gmsCoreSupportResourcePatch(
        fromPackageName = PHOTOS_PACKAGE_NAME,
        toPackageName = MORPHE_PHOTOS_PACKAGE_NAME,
        spoofedPackageSignature = PHOTOS_PACKAGE_SIGNATURE,
        gmsCoreVendorGroupId = {
            resolvedGmsVendorGetter()?.trim()?.takeIf { it.isNotEmpty() } ?: DEFAULT_GMS_CORE_VENDOR_GROUP_ID
        },
        executeBlock = {
            document("AndroidManifest.xml").use { doc ->
                (doc.getNode("manifest") as Element).getAttribute("android:versionCode").toIntOrNull()?.let {
                    PackageNameConfig.originalVersionCode = it
                }
            }
        },
    ) {
        finalize {
            val targetPkg = if (PackageNameConfig.isPackageNameChangeEnabled) {
                PackageNameConfig.effectivePackageName.ifEmpty { MORPHE_PHOTOS_PACKAGE_NAME }
            } else PHOTOS_PACKAGE_NAME

            document("AndroidManifest.xml").use { doc ->
                val manifest = doc.getNode("manifest") as Element
                if (PackageNameConfig.isPackageNameChangeEnabled) {
                    val origPkg = manifest.getAttribute("package")
                    manifest.setAttribute("package", targetPkg)
                    listOf("permission", "uses-permission").forEach { tag ->
                        manifest.getElementsByTagName(tag).asSequence().map { it as Element }.forEach { el ->
                            el.getAttribute("android:name").takeIf { it.startsWith("$origPkg.") }?.let {
                                el.setAttribute("android:name", it.replace(origPkg, targetPkg))
                            }
                        }
                    }
                    listOf("activity", "service", "provider", "receiver").forEach { tag ->
                        manifest.getElementsByTagName(tag).asSequence().map { it as Element }.forEach { el ->
                            el.getAttribute("android:permission").takeIf { it.startsWith("$origPkg.") }?.let {
                                el.setAttribute("android:permission", it.replace(origPkg, targetPkg))
                            }
                        }
                    }
                    val isClone = targetPkg != MORPHE_PHOTOS_PACKAGE_NAME
                    manifest.getElementsByTagName("provider").asSequence().map { it as Element }.forEach { p ->
                        val auth = p.getAttribute("android:authorities")
                        when {
                            "api.mars" in auth -> p.setAttribute("android:authorities", "$targetPkg.api.mars")
                            auth.startsWith("$origPkg.") -> p.setAttribute("android:authorities", auth.replace(origPkg, targetPkg))
                            isClone && auth.isNotEmpty() -> p.setAttribute(
                                "android:authorities",
                                auth.split(';').joinToString(";") { a -> if (a.startsWith("$targetPkg.")) a else "$targetPkg.$a" },
                            )
                        }
                    }
                }

                val dynPerm = "$targetPkg.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"
                val existingPerms = manifest.getElementsByTagName("permission").asSequence().map { (it as Element).getAttribute("android:name") }.toSet()
                if (dynPerm !in existingPerms) {
                    manifest.adoptChild("permission") {
                        setAttribute("android:name", dynPerm)
                        setAttribute("android:protectionLevel", "signature")
                    }
                }
                val existingUses = manifest.getElementsByTagName("uses-permission").asSequence().map { (it as Element).getAttribute("android:name") }.toSet()
                listOf(dynPerm, "android.permission.MANAGE_EXTERNAL_STORAGE").filter { it !in existingUses }.forEach { perm ->
                    manifest.adoptChild("uses-permission") { setAttribute("android:name", perm) }
                }
                if (PackageNameConfig.useOfficialPackageName) manifest.setAttribute("android:versionCode", Int.MAX_VALUE.toString())
            }

            fun bundleAssets(srcSubdir: String, dstDir: String, files: List<String>) {
                files.forEach { name ->
                    inputStreamFromBundledResource("app/morphe/patches/googlephotos/$srcSubdir", name)?.use { input ->
                        val target = this["assets/$dstDir/$name", false]
                        target.parentFile?.mkdirs()
                        target.outputStream().use { input.copyTo(it) }
                    }
                }
            }
            bundleAssets("phenotype", "phenotype", listOf("com.google.android.apps.photos.phenotype.xml", "phenotype_account_file.xml"))
            bundleAssets("fonts", "fonts", listOf("Google_Sans_Text-Bold.ttf", "Google_Sans_Text-Medium.ttf", "Google_Sans_Text-Regular.ttf"))
        }
    }
