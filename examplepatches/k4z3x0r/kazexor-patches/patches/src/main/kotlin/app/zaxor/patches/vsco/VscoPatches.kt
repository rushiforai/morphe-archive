// patches/src/main/kotlin/app/zaxor/patches/vsco/VscoPatches.kt
// Kotlin / Morphe Patcher 2.7 / 10 Zero-R8 Non-Root Patches for VSCO X0R (489.1–501.2+)
// Portions derived from Rov3r/morphe-patches (GPL-3.0).

package app.zaxor.patches.vsco

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.AccessFlags
import org.w3c.dom.Element

private const val VSCO_PKG = "com.vsco.cam"
private const val VSCO_EXT = "extensions/vsco.mpe"
private const val VSCO_RUNTIME = "Lapp/zaxor/extension/vsco/VscoRuntime;"
private const val VSCO_SETTINGS = "Lapp/zaxor/extension/vsco/VscoSettings;"
private const val VSCO_HOOKS = "Lapp/zaxor/extension/vsco/VscoHooks;"
private const val VSCO_SETTINGS_ACT = "app.zaxor.extension.vsco.VscoSettingsActivity"
private val VSCO_VALID_PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

private val COMPATIBILITY_VSCO = Compatibility(
    name = "VSCO",
    packageName = VSCO_PKG,
    apkFileType = ApkFileType.APK,
    appIconColor = 0xFFFFFF,
    targets = listOf(
        AppTarget(version = "501.2", minSdk = 26),
        AppTarget(version = "489.1", minSdk = 26),
    ),
)

private val vscoClonePackageOption = stringOption(
    key = "clonePackageName",
    default = "",
    title = "Clone package name (blank = com.vsco.cam.x0r)",
    description = "Target package ID for side-by-side install alongside stock VSCO.",
    required = false,
)

private val vscoCustomAppNameOption = stringOption(
    key = "customAppName",
    default = "VSCO X0R",
    title = "Custom app name",
    description = "Launcher display name for the cloned VSCO X0R installation.",
    required = false,
)

private fun markVscoApplied(id: String) {
    val cls = mutableClassDefByOrNull(VSCO_RUNTIME) ?: return
    val m = cls.methods.firstOrNull { it.name == "onApplicationCreate" && it.parameterTypes.size == 1 && it.implementation != null } ?: return
    val params = if (AccessFlags.STATIC.isSet(m.accessFlags)) 1 else 2
    if ((m.implementation?.registerCount ?: 0) <= params) return
    m.addInstructions(0, "const-string v0, \"$id\"\ninvoke-static { v0 }, $VSCO_SETTINGS->markApplied(Ljava/lang/String;)V")
}

// 1. Settings menu
@Suppress("unused")
val vscoSettingsMenuPatch = patch(
    name = "Settings menu",
    description = "Integrates the Aurora X0R v4.0 Control Hub (96 global languages + 9 RTL, Theme Studio, Support Center & CrashGuard) into VSCO via zaxor-vsco://settings and floating X0R pill.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VSCO)
    category("Settings")
    extendWith(VSCO_EXT)

    execute {
        var appDesc: String? = null
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val pkg = root.getAttribute("package").trim().ifEmpty { VSCO_PKG }
            val appEl = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("VSCO: AndroidManifest.xml missing <application>.")
            val raw = appEl.getAttribute("android:name").trim()
            if (raw.isNotEmpty()) {
                val fqcn = if (raw.startsWith(".")) pkg + raw else raw
                appDesc = "L${fqcn.replace('.', '/')};"
            }
            val activities = appEl.getElementsByTagName("activity")
            var hasAct = false
            for (i in 0 until activities.length) {
                if ((activities.item(i) as? Element)?.getAttribute("android:name") == VSCO_SETTINGS_ACT) hasAct = true
            }
            if (!hasAct) {
                val act = manifest.createElement("activity")
                act.setAttribute("android:name", VSCO_SETTINGS_ACT)
                act.setAttribute("android:label", "VSCO X0R")
                act.setAttribute("android:exported", "true")
                act.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
                act.setAttribute("android:configChanges", "orientation|screenSize|screenLayout|smallestScreenSize|keyboardHidden|uiMode")
                val filter = manifest.createElement("intent-filter")
                val action = manifest.createElement("action"); action.setAttribute("android:name", "android.intent.action.VIEW")
                val c1 = manifest.createElement("category"); c1.setAttribute("android:name", "android.intent.category.DEFAULT")
                val c2 = manifest.createElement("category"); c2.setAttribute("android:name", "android.intent.category.BROWSABLE")
                val data = manifest.createElement("data"); data.setAttribute("android:scheme", "zaxor-vsco"); data.setAttribute("android:host", "settings")
                filter.appendChild(action); filter.appendChild(c1); filter.appendChild(c2); filter.appendChild(data)
                act.appendChild(filter)
                appEl.appendChild(act)
            }
        }

        val targets = listOfNotNull(appDesc, "Lcom/vsco/cam/application/VscoCamApplication;").distinct()
        var hooked = false
        for (d in targets) {
            val m = mutableClassDefByOrNull(d)?.methods?.firstOrNull {
                it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
            }
            if (m != null) {
                m.addInstruction(0, "invoke-static/range { p0 .. p0 }, $VSCO_RUNTIME->onApplicationCreate(Landroid/app/Application;)V")
                hooked = true
                break
            }
        }
        if (!hooked) throw PatchException("VSCO: Could not locate Application.onCreate() among $targets.")
    }
}

// 2. Original-Quality Post Downloads (Zero-R8: matches both 489.1 & 501.2+)
@Suppress("unused")
val vscoDownloadPostsPatch = patch(
    name = "Download original-quality posts",
    description = "Live-toggleable zero-R8 hooks on MediaDetailView capturing original-resolution media URLs for download (GPL-3.0 credit: Rov3r/morphe-patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VSCO)
    category("Media")
    dependsOn(vscoSettingsMenuPatch)

    execute {
        markVscoApplied("download_posts")
        var hooked = 0
        val detailCls = "Lcom/vsco/cam/detail/MediaDetailView;"
        Fingerprint(
            definingClass = detailCls,
            returnType = "V",
            parameters = listOf("Lco/vsco/vsn/response/models/media/image/ImageMediaModel;"),
        ).methodOrNull?.let { m ->
            m.addInstruction(0, "invoke-static/range { p0 .. p1 }, $VSCO_HOOKS->onMediaDetailBound(Ljava/lang/Object;Ljava/lang/Object;)V")
            hooked++
        }
        Fingerprint(
            definingClass = detailCls,
            returnType = "V",
            parameters = listOf("Lcom/vsco/cam/bottommenu/BottomMenuState;"),
        ).methodOrNull?.let { m ->
            m.addInstruction(0, "invoke-static/range { p0 .. p1 }, $VSCO_HOOKS->onBottomMenuShown(Ljava/lang/Object;Ljava/lang/Object;)V")
            hooked++
        }
        if (hooked == 0) throw PatchException("VSCO: Could not locate MediaDetailView image/menu hooks.")
    }
}

// 3. Download Profile Photos (Zero-R8: matches ProfileHeaderDelegate across 489.1 & 501.2+)
@Suppress("unused")
val vscoDownloadProfilePhotosPatch = patch(
    name = "Download profile photos",
    description = "Live-toggleable zero-R8 hooks on ProfileHeaderDelegate capturing full-resolution creator profile photos (GPL-3.0 credit: Rov3r/morphe-patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VSCO)
    category("Media")
    dependsOn(vscoSettingsMenuPatch)

    execute {
        markVscoApplied("download_profile_photos")
        var hooked = 0
        val delegateCls = "Lcom/vsco/cam/profile/profiles/views/ProfileHeaderDelegate;"
        mutableClassDefByOrNull(delegateCls)?.methods?.firstOrNull { m ->
            m.returnType == "V" && m.implementation != null && m.parameterTypes.size >= 2 &&
                m.parameterTypes[0].toString() == "Lcom/vsco/cam/profile/profiles/views/ProfileHeaderDelegate\$ProfileHeaderViewHolder;" &&
                (m.parameterTypes[1].toString() == "Lcom/vsco/cam/account/UserModel;" || m.parameterTypes[1].toString() == "Ljava/lang/String;")
        }?.let { m ->
            m.addInstruction(0, "invoke-static/range { p1 .. p2 }, $VSCO_HOOKS->onProfileHeaderBound(Ljava/lang/Object;Ljava/lang/Object;)V")
            hooked++
        }
        if (hooked == 0) throw PatchException("VSCO: Could not locate ProfileHeaderDelegate avatar hook.")
    }
}

// 4. Hide Upsell Banners & Suggested Carousels
@Suppress("unused")
val vscoHideUpsellsPatch = patch(
    name = "Hide upsell banners & suggestions",
    description = "Live-toggleably collapses VSCO membership upsell banners, trial prompts, and suggested-user carousels (GPL-3.0 credit: Rov3r/morphe-patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VSCO)
    category("Interface")
    dependsOn(vscoSettingsMenuPatch)

    execute { markVscoApplied("hide_upsells_suggestions") }
}

// 5. Disable Google Ads & Tracking
@Suppress("unused")
val vscoDisableAdsTelemetryPatch = patch(
    name = "Disable Google Ads & tracking",
    description = "Removes AD_ID, Privacy Sandbox, Play Install Referrer permissions, AdMob metadata, and deactivates Firebase Analytics/Crashlytics/Performance.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VSCO)
    category("Privacy")
    dependsOn(vscoSettingsMenuPatch)

    execute {
        markVscoApplied("disable_ads_telemetry")
        val dropPerms = setOf(
            "com.google.android.gms.permission.AD_ID",
            "android.permission.ACCESS_ADSERVICES_AD_ID",
            "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
            "android.permission.ACCESS_ADSERVICES_TOPICS",
            "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
            "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
        )
        document("AndroidManifest.xml").use { doc ->
            val perms = doc.getElementsByTagName("uses-permission")
            for (i in perms.length - 1 downTo 0) {
                val p = perms.item(i) as? Element ?: continue
                if (p.getAttribute("android:name") in dropPerms) p.parentNode?.removeChild(p)
            }
            val app = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            val providers = app.getElementsByTagName("provider")
            for (i in 0 until providers.length) {
                val prov = providers.item(i) as? Element ?: continue
                if (prov.getAttribute("android:name") == "com.google.android.gms.ads.MobileAdsInitProvider") {
                    prov.setAttribute("android:enabled", "false")
                }
            }
            val props = app.getElementsByTagName("property")
            for (i in props.length - 1 downTo 0) {
                val pr = props.item(i) as? Element ?: continue
                if (pr.getAttribute("android:name") == "android.adservices.AD_SERVICES_CONFIG") pr.parentNode?.removeChild(pr)
            }
            for ((k, v) in listOf(
                "firebase_analytics_collection_deactivated" to "true",
                "firebase_crashlytics_collection_enabled" to "false",
                "firebase_performance_collection_deactivated" to "true",
                "google_analytics_adid_collection_enabled" to "false",
            )) {
                val m = doc.createElement("meta-data")
                m.setAttribute("android:name", k); m.setAttribute("android:value", v)
                app.appendChild(m)
            }
        }
    }
}

// 6. Disable Location Permissions
@Suppress("unused")
val vscoDisableLocationPatch = patch(
    name = "Remove location permissions",
    description = "Strips coarse and media location permissions from VSCO.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VSCO)
    category("Privacy")
    dependsOn(vscoSettingsMenuPatch)

    execute {
        markVscoApplied("disable_location")
        val drop = setOf("android.permission.ACCESS_COARSE_LOCATION", "android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_MEDIA_LOCATION")
        document("AndroidManifest.xml").use { doc ->
            val perms = doc.getElementsByTagName("uses-permission")
            for (i in perms.length - 1 downTo 0) {
                val p = perms.item(i) as? Element ?: continue
                if (p.getAttribute("android:name") in drop) p.parentNode?.removeChild(p)
            }
        }
    }
}

// 7. Privacy Recents Shield
@Suppress("unused")
val vscoPrivacyRecentsPatch = patch(
    name = "Privacy recents shield",
    description = "Adds an opt-in FLAG_SECURE recents privacy shield.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VSCO)
    category("Privacy")
    dependsOn(vscoSettingsMenuPatch)
    execute { markVscoApplied("privacy_recents_shield") }
}

// 8. OLED Comfort Dimmer, Keep Awake & 120Hz+
@Suppress("unused")
val vscoDisplayComfortPatch = patch(
    name = "OLED dimmer, Keep awake & 120Hz+",
    description = "Adds a warm OLED comfort dimmer (0–65%), Keep Screen Awake toggle, and max display refresh rate.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VSCO)
    category("System")
    dependsOn(vscoSettingsMenuPatch)
    execute { markVscoApplied("display_comfort") }
}

// 9. Floating X0R Pill & CrashGuard
@Suppress("unused")
val vscoFloatingPillPatch = patch(
    name = "Floating X0R pill & CrashGuard",
    description = "Attaches a draggable non-blocking Aurora X0R pill and CrashGuard Safe Mode diagnostics.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VSCO)
    category("System")
    dependsOn(vscoSettingsMenuPatch)
    execute { markVscoApplied("floating_pill_and_diag") }
}

// 10. Clone Package & Custom App Name
@Suppress("unused")
val vscoClonePackagePatch = patch(
    name = "Clone package & custom app name",
    description = "Installs VSCO X0R side-by-side alongside stock VSCO without package or provider conflicts.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VSCO)
    category("System")
    dependsOn(vscoSettingsMenuPatch)
    vscoClonePackageOption()
    vscoCustomAppNameOption()

    execute {
        markVscoApplied("clone_package_branding")
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val origPkg = root.getAttribute("package").trim()
            if (origPkg.isEmpty()) throw PatchException("VSCO: missing package.")
            val requested = vscoClonePackageOption.value?.trim().orEmpty()
            val newPkg = if (requested.isNotEmpty()) requested else "$origPkg.x0r"
            if (!VSCO_VALID_PKG_REGEX.matches(newPkg)) throw PatchException("VSCO: invalid package '$newPkg'.")
            if (newPkg != origPkg) {
                root.setAttribute("package", newPkg)
                for (attr in listOf("android:isolatedSplits", "android:requiredSplitTypes", "android:splitTypes", "android:isSplitRequired")) root.removeAttribute(attr)
                for (tag in listOf("permission", "uses-permission", "uses-permission-sdk-23")) {
                    val nodes = manifest.getElementsByTagName(tag)
                    for (i in 0 until nodes.length) {
                        val el = nodes.item(i) as? Element ?: continue
                        val nm = el.getAttribute("android:name")
                        if (nm.startsWith("$origPkg.")) el.setAttribute("android:name", newPkg + nm.removePrefix(origPkg))
                    }
                }
                val providers = manifest.getElementsByTagName("provider")
                for (i in 0 until providers.length) {
                    val prov = providers.item(i) as? Element ?: continue
                    val auth = prov.getAttribute("android:authorities")
                    if (auth.contains(origPkg)) prov.setAttribute("android:authorities", auth.replace(origPkg, newPkg))
                }
                for (tag in listOf("activity", "activity-alias", "service", "receiver")) {
                    val nodes = manifest.getElementsByTagName(tag)
                    for (i in 0 until nodes.length) {
                        val el = nodes.item(i) as? Element ?: continue
                        val nm = el.getAttribute("android:name")
                        if (nm.startsWith(".")) el.setAttribute("android:name", origPkg + nm)
                        val ta = el.getAttribute("android:targetActivity")
                        if (ta.startsWith(".")) el.setAttribute("android:targetActivity", origPkg + ta)
                    }
                }
                for (tag in listOf("category", "action")) {
                    val nodes = manifest.getElementsByTagName(tag)
                    for (i in 0 until nodes.length) {
                        val el = nodes.item(i) as? Element ?: continue
                        val nm = el.getAttribute("android:name")
                        if (nm == origPkg) el.setAttribute("android:name", newPkg)
                        else if (nm.startsWith("$origPkg.")) el.setAttribute("android:name", newPkg + nm.removePrefix(origPkg))
                    }
                }
            }
            val label = vscoCustomAppNameOption.value?.trim().orEmpty()
            val app = manifest.getElementsByTagName("application").item(0) as? Element
            if (app != null && label.isNotEmpty()) app.setAttribute("android:label", label)
        }
    }
}
