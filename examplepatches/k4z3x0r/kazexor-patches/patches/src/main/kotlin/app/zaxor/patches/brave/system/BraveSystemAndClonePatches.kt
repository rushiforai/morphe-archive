// patches/src/main/kotlin/app/zaxor/patches/brave/system/BraveSystemAndClonePatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Brave Display Comfort, Floating Pill, CrashGuard & Side-by-Side Clone

package app.zaxor.patches.brave.system

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.brave.settings.braveSettingsMenuPatch
import app.zaxor.patches.brave.shared.BraveConstants.CATEGORY_SYSTEM
import app.zaxor.patches.brave.shared.BraveConstants.COMPATIBILITY_BRAVE_ALL
import app.zaxor.patches.brave.shared.BraveFeatureId
import app.zaxor.patches.brave.shared.markBraveFeatureApplied
import org.w3c.dom.Element

private val VALID_PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

private val braveClonePackageOption = stringOption(
    key = "clonePackageName",
    default = "",
    title = "Clone package name (blank = auto <pkg>.x0r)",
    description = "Target package ID for side-by-side install alongside stock Brave (leave blank to auto-append .x0r).",
    required = false,
)

private val braveCustomAppNameOption = stringOption(
    key = "customAppName",
    default = "Brave X0R",
    title = "Custom app name",
    description = "Launcher display name for the cloned Brave X0R installation.",
    required = false,
)

// 1. OLED Comfort Dimmer & Keep Screen Awake
@Suppress("unused")
val braveDisplayComfortPatch = patch(
    name = "OLED comfort dimmer & Keep awake",
    description = "Live-toggleable adjustable warm OLED eye-comfort tint dimmer (0–65%) and optional Keep Screen Awake while reading articles.",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_BRAVE_ALL)
    category(CATEGORY_SYSTEM)
    dependsOn(braveSettingsMenuPatch)

    execute {
        markBraveFeatureApplied(BraveFeatureId.DISPLAY_COMFORT)
    }
}

// 2. Floating X0R Pill & CrashGuard Diagnostics
@Suppress("unused")
val braveFloatingPillAndDiagPatch = patch(
    name = "Floating X0R pill & CrashGuard",
    description = "Adds a draggable non-blocking floating X0R Hub pill on Brave activities and redacted CrashGuard Safe Mode crash diagnostics.",
    default = true,
) {
    compatibleWith(*COMPATIBILITY_BRAVE_ALL)
    category(CATEGORY_SYSTEM)
    dependsOn(braveSettingsMenuPatch)

    execute {
        markBraveFeatureApplied(BraveFeatureId.FLOATING_PILL_AND_DIAG)
    }
}

// 3. Clone Package & Custom App Name (Side-by-Side Install with Full Manifest Isolation)
@Suppress("unused")
val braveClonePackagePatch = patch(
    name = "Clone package & custom app name",
    description = "Rewrites package name, custom permissions, FileProvider/ContentProvider authorities, and launcher label so Brave X0R installs side-by-side alongside stock Brave without conflicts.",
    default = false,
) {
    compatibleWith(*COMPATIBILITY_BRAVE_ALL)
    category(CATEGORY_SYSTEM)
    dependsOn(braveSettingsMenuPatch)
    braveClonePackageOption()
    braveCustomAppNameOption()

    execute {
        markBraveFeatureApplied(BraveFeatureId.CLONE_PACKAGE_BRANDING)

        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val origPkg = root.getAttribute("package").trim()
            if (origPkg.isEmpty()) throw PatchException("Brave: AndroidManifest.xml missing package attribute.")

            val requested = braveClonePackageOption.value?.trim().orEmpty()
            val newPkg = if (requested.isNotEmpty()) requested else "$origPkg.x0r"
            if (!VALID_PKG_REGEX.matches(newPkg)) {
                throw PatchException("Brave: Invalid clone package name '$newPkg'.")
            }

            if (newPkg != origPkg) {
                root.setAttribute("package", newPkg)

                // Remove split APK tags so standalone clone installs cleanly
                for (attr in listOf("android:isolatedSplits", "android:requiredSplitTypes", "android:splitTypes", "android:isSplitRequired")) {
                    root.removeAttribute(attr)
                }

                // Rewrite custom permissions & uses-permission referencing origPkg
                for (tag in listOf("permission", "uses-permission", "uses-permission-sdk-23")) {
                    val nodes = manifest.getElementsByTagName(tag)
                    for (i in 0 until nodes.length) {
                        val el = nodes.item(i) as? Element ?: continue
                        val nm = el.getAttribute("android:name")
                        if (nm.startsWith("$origPkg.")) {
                            el.setAttribute("android:name", newPkg + nm.removePrefix(origPkg))
                        }
                    }
                }

                // Rewrite all provider authorities & permission attributes referencing origPkg
                val providers = manifest.getElementsByTagName("provider")
                for (i in 0 until providers.length) {
                    val prov = providers.item(i) as? Element ?: continue
                    val auth = prov.getAttribute("android:authorities")
                    if (auth.contains(origPkg)) {
                        prov.setAttribute("android:authorities", auth.replace(origPkg, newPkg))
                    }
                    for (pAttr in listOf("android:permission", "android:readPermission", "android:writePermission")) {
                        val pv = prov.getAttribute(pAttr)
                        if (pv.startsWith("$origPkg.")) {
                            prov.setAttribute(pAttr, newPkg + pv.removePrefix(origPkg))
                        }
                    }
                }

                // Rewrite relative component names & custom permissions on activity/service/receiver
                for (tag in listOf("activity", "activity-alias", "service", "receiver")) {
                    val nodes = manifest.getElementsByTagName(tag)
                    for (i in 0 until nodes.length) {
                        val el = nodes.item(i) as? Element ?: continue
                        val nm = el.getAttribute("android:name")
                        if (nm.startsWith(".")) {
                            el.setAttribute("android:name", origPkg + nm)
                        }
                        val ta = el.getAttribute("android:targetActivity")
                        if (ta.startsWith(".")) {
                            el.setAttribute("android:targetActivity", origPkg + ta)
                        }
                        val perm = el.getAttribute("android:permission")
                        if (perm.startsWith("$origPkg.")) {
                            el.setAttribute("android:permission", newPkg + perm.removePrefix(origPkg))
                        }
                    }
                }

                // Rewrite custom category/action names inside intent-filters referencing origPkg
                for (tag in listOf("category", "action")) {
                    val nodes = manifest.getElementsByTagName(tag)
                    for (i in 0 until nodes.length) {
                        val el = nodes.item(i) as? Element ?: continue
                        val nm = el.getAttribute("android:name")
                        if (nm == origPkg) {
                            el.setAttribute("android:name", newPkg)
                        } else if (nm.startsWith("$origPkg.")) {
                            el.setAttribute("android:name", newPkg + nm.removePrefix(origPkg))
                        }
                    }
                }
            }

            val label = braveCustomAppNameOption.value?.trim().orEmpty()
            val app = manifest.getElementsByTagName("application").item(0) as? Element
            if (app != null && label.isNotEmpty()) {
                app.setAttribute("android:label", label)
            }
        }
    }
}
