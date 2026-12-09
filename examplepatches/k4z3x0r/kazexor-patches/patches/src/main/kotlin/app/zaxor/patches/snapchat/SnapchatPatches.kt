// patches/src/main/kotlin/app/zaxor/patches/snapchat/SnapchatPatches.kt
// Kotlin / Morphe Patcher 2.7 / 10 Zero-R8 Non-Root Patches for Snapchat X0R (Argos spoof strictly EXCLUDED)
// Portions derived from josselinonduty/morphe-patches (GPL-3.0).

package app.zaxor.patches.snapchat

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.snapchat.shared.SnapchatConstants.COMPATIBILITY_SNAPCHAT
import app.zaxor.patches.snapchat.shared.SnapchatConstants.EXTENSION_MPE
import app.zaxor.patches.snapchat.shared.SnapchatConstants.HOOKS_CLASS
import app.zaxor.patches.snapchat.shared.SnapchatConstants.PACKAGE_NAME
import app.zaxor.patches.snapchat.shared.SnapchatConstants.RUNTIME_CLASS
import app.zaxor.patches.snapchat.shared.SnapchatConstants.SETTINGS_ACTIVITY_NAME
import app.zaxor.patches.snapchat.shared.SnapchatFeatureId
import app.zaxor.patches.snapchat.shared.hookSnapEarlyReturnVoid
import app.zaxor.patches.snapchat.shared.hookSnapReturnBool
import app.zaxor.patches.snapchat.shared.markSnapchatFeatureApplied
import app.zaxor.patches.snapchat.shared.snapLocalCount
import com.android.tools.smali.dexlib2.AccessFlags
import org.w3c.dom.Element

private val SNAP_VALID_PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

private val snapClonePackageOption = stringOption(
    key = "clonePackageName",
    default = "",
    title = "Clone package name (blank = com.snapchat.android.x0r)",
    description = "Target package ID for side-by-side install alongside stock Snapchat.",
    required = false,
)

private val snapCustomAppNameOption = stringOption(
    key = "customAppName",
    default = "Snapchat X0R",
    title = "Custom app name",
    description = "Launcher display name for the cloned Snapchat X0R installation.",
    required = false,
)

// 1. Settings menu (Aurora X0R v4.0 Hub)
@Suppress("unused")
val snapchatSettingsMenuPatch = patch(
    name = "Settings menu",
    description = "Integrates the Aurora X0R v4.0 Control Hub (96 global languages + 9 RTL, Theme Studio, Support Center & CrashGuard) into Snapchat via zaxor-snapchat://settings and floating X0R pill.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SNAPCHAT)
    category("Settings")
    extendWith(EXTENSION_MPE)

    execute {
        var appClassDescriptor: String? = null
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val pkg = root.getAttribute("package").trim().ifEmpty { PACKAGE_NAME }
            val appEl = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Snapchat: AndroidManifest.xml missing <application>.")
            val rawAppName = appEl.getAttribute("android:name").trim()
            if (rawAppName.isNotEmpty()) {
                val fqcn = if (rawAppName.startsWith(".")) pkg + rawAppName else rawAppName
                appClassDescriptor = "L${fqcn.replace('.', '/')};"
            }

            // Register dedicated Aurora X0R SettingsActivity with explicit deep-link intent-filter
            val activities = appEl.getElementsByTagName("activity")
            var hasSettingsAct = false
            for (i in 0 until activities.length) {
                val act = activities.item(i) as? Element ?: continue
                if (act.getAttribute("android:name") == SETTINGS_ACTIVITY_NAME) hasSettingsAct = true
            }
            if (!hasSettingsAct) {
                val settingsAct = manifest.createElement("activity")
                settingsAct.setAttribute("android:name", SETTINGS_ACTIVITY_NAME)
                settingsAct.setAttribute("android:label", "Snapchat X0R")
                settingsAct.setAttribute("android:exported", "true")
                settingsAct.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
                settingsAct.setAttribute("android:configChanges", "orientation|screenSize|screenLayout|smallestScreenSize|keyboardHidden|uiMode")
                settingsAct.setAttribute("android:windowSoftInputMode", "adjustResize")
                val filter = manifest.createElement("intent-filter")
                val action = manifest.createElement("action")
                action.setAttribute("android:name", "android.intent.action.VIEW")
                val c1 = manifest.createElement("category")
                c1.setAttribute("android:name", "android.intent.category.DEFAULT")
                val c2 = manifest.createElement("category")
                c2.setAttribute("android:name", "android.intent.category.BROWSABLE")
                val data = manifest.createElement("data")
                data.setAttribute("android:scheme", "zaxor-snapchat")
                data.setAttribute("android:host", "settings")
                filter.appendChild(action); filter.appendChild(c1); filter.appendChild(c2); filter.appendChild(data)
                settingsAct.appendChild(filter)
                appEl.appendChild(settingsAct)
            }
        }

        val visited = LinkedHashSet<String>()
        val queue = ArrayDeque<String>()
        listOfNotNull(appClassDescriptor, "Lcom/snap/mushroom/app/MushroomApplication;", "Lcom/snap/core/application/BaseApplication;").distinct().forEach { queue.add(it) }
        var hooked = false
        while (queue.isNotEmpty() && visited.size < 12) {
            val desc = queue.removeFirst()
            if (!visited.add(desc)) continue
            if (desc == "Landroid/app/Application;" || desc == "Landroid/content/ContextWrapper;" || desc == "Ljava/lang/Object;") continue
            val cls = mutableClassDefByOrNull(desc) ?: continue
            val onCreate = cls.methods.firstOrNull {
                it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
            }
            if (onCreate != null) {
                onCreate.addInstruction(0, "invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->onApplicationCreate(Landroid/app/Application;)V")
                hooked = true
                break
            }
            val sup = cls.superclass
            if (!sup.isNullOrEmpty() && sup !in visited) queue.add(sup)
        }
        if (!hooked) throw PatchException("Snapchat: Could not locate Application.onCreate() among $visited.")
    }
}

// 2. Disable Ads & Blizzard Analytics
@Suppress("unused")
val snapchatDisableAdsPatch = patch(
    name = "Disable ads & Blizzard analytics",
    description = "Live-toggleable blocking of Stories/Spotlight/Chat ad gates, chat feed sponsored requests, Blizzard analytics uploads, and Advertising ID permissions (GPL-3.0 credit: josselinonduty/morphe-patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SNAPCHAT)
    category("Privacy")
    dependsOn(snapchatSettingsMenuPatch)

    execute {
        markSnapchatFeatureApplied(SnapchatFeatureId.DISABLE_ADS_BLIZZARD)
        val dropPerms = setOf(
            "com.google.android.gms.permission.AD_ID",
            "android.permission.ACCESS_ADSERVICES_AD_ID",
            "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
            "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
        )
        document("AndroidManifest.xml").use { doc ->
            val nodes = doc.getElementsByTagName("uses-permission")
            for (i in nodes.length - 1 downTo 0) {
                val el = nodes.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") in dropPerms) el.parentNode?.removeChild(el)
            }
        }

        var hooked = 0
        Fingerprint(
            returnType = "Z",
            parameters = listOf("L", "L"),
            strings = listOf("Ads:Gate:isAdEnabled"),
        ).methodOrNull?.let { m ->
            if (hookSnapReturnBool(m, "filterAdEnabledBool")) hooked++
        }

        Fingerprint(
            name = "buildAdRequest",
            returnType = "V",
            parameters = listOf(
                "Lcom/snapchat/client/messaging/BuildAdRequestCallback;",
                "Lcom/snapchat/client/messaging/BuildAdRequestMetadata;",
            ),
            custom = { _, cls -> !AccessFlags.ABSTRACT.isSet(cls.accessFlags) },
        ).methodOrNull?.let { m ->
            if (m.snapLocalCount() >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $HOOKS_CLASS->isDisableAdsActive()Z
                        move-result v0
                        if-eqz v0, :zaxor_snap_adreq
                        sget-object v0, Lcom/snapchat/client/messaging/CallbackStatus;->NOTFOUND:Lcom/snapchat/client/messaging/CallbackStatus;
                        invoke-virtual { p1, v0 }, Lcom/snapchat/client/messaging/BuildAdRequestCallback;->onError(Lcom/snapchat/client/messaging/CallbackStatus;)V
                        return-void
                    """.trimIndent(),
                    ExternalLabel("zaxor_snap_adreq", orig),
                )
                hooked++
            }
        }

        Fingerprint(
            accessFlags = listOf(AccessFlags.PUBLIC),
            returnType = "Lio/reactivex/rxjava3/core/Single;",
            parameters = listOf("L"),
            custom = { _, cls -> AccessFlags.ABSTRACT.isSet(cls.accessFlags) },
            filters = listOf(
                methodCall(definingClass = "Ljava/util/Set;", name = "isEmpty"),
                methodCall(definingClass = "Lio/reactivex/rxjava3/internal/operators/observable/ObservableFlatMapSingle;", name = "<init>"),
            ),
        ).methodOrNull?.let { m ->
            if (m.snapLocalCount() >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $HOOKS_CLASS->isDisableAdsActive()Z
                        move-result v0
                        if-eqz v0, :zaxor_snap_blizz
                        new-instance v0, Lio/reactivex/rxjava3/internal/operators/single/SingleJust;
                        invoke-direct { v0, p1 }, Lio/reactivex/rxjava3/internal/operators/single/SingleJust;-><init>(Ljava/lang/Object;)V
                        return-object v0
                    """.trimIndent(),
                    ExternalLabel("zaxor_snap_blizz", orig),
                )
                hooked++
            }
        }
        if (hooked == 0) throw PatchException("Snapchat: Could not locate ad/Blizzard hooks.")
    }
}

// 3. Disable Location & Loda Background Services
@Suppress("unused")
val snapchatDisableLocationPatch = patch(
    name = "Disable location & Loda services",
    description = "Removes location permissions, disables Loda location services, and live-toggleably reports no usable location provider (GPL-3.0 credit: josselinonduty/morphe-patches).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SNAPCHAT)
    category("Privacy")
    dependsOn(snapchatSettingsMenuPatch)

    execute {
        markSnapchatFeatureApplied(SnapchatFeatureId.DISABLE_LOCATION)
        val dropPerms = setOf(
            "android.permission.ACCESS_FINE_LOCATION",
            "android.permission.ACCESS_COARSE_LOCATION",
            "android.permission.ACCESS_BACKGROUND_LOCATION",
            "android.permission.ACCESS_MEDIA_LOCATION",
            "android.permission.FOREGROUND_SERVICE_LOCATION",
        )
        val disableComps = setOf(
            "com.snap.location.loda.bindings.LodaDaemonService",
            "com.snap.location.loda.bindings.LodaMainAppMailboxService",
            "com.snap.location.loda.bindings.GeofenceBroadcastReceiver",
        )
        document("AndroidManifest.xml").use { doc ->
            val perms = doc.getElementsByTagName("uses-permission")
            for (i in perms.length - 1 downTo 0) {
                val el = perms.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") in dropPerms) el.parentNode?.removeChild(el)
            }
            for (tag in listOf("service", "receiver")) {
                val nodes = doc.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as? Element ?: continue
                    if (el.getAttribute("android:name") in disableComps) el.setAttribute("android:enabled", "false")
                }
            }
        }

        Fingerprint(
            returnType = "Ljava/lang/String;",
            parameters = emptyList(),
            strings = listOf("fused", "gps", "network"),
            filters = listOf(methodCall(definingClass = "Landroid/location/LocationManager;", name = "getAllProviders")),
        ).methodOrNull?.let { m ->
            if (m.snapLocalCount() >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $HOOKS_CLASS->isDisableLocationActive()Z
                        move-result v0
                        if-eqz v0, :zaxor_snap_loc
                        const/4 v0, 0x0
                        return-object v0
                    """.trimIndent(),
                    ExternalLabel("zaxor_snap_loc", orig),
                )
            }
        }
    }
}

// 4. Disable Screenshot & Recording Detection Permissions
@Suppress("unused")
val snapchatDisableScreenshotPatch = patch(
    name = "Disable screenshot & recording flags",
    description = "Removes Android 14/15 DETECT_SCREEN_CAPTURE & DETECT_SCREEN_RECORDING permissions and disables screen-capture callbacks.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SNAPCHAT)
    category("Privacy")
    dependsOn(snapchatSettingsMenuPatch)

    execute {
        markSnapchatFeatureApplied(SnapchatFeatureId.DISABLE_SCREENSHOT_DETECTION)
        val drop = setOf("android.permission.DETECT_SCREEN_CAPTURE", "android.permission.DETECT_SCREEN_RECORDING")
        document("AndroidManifest.xml").use { doc ->
            val nodes = doc.getElementsByTagName("uses-permission")
            for (i in nodes.length - 1 downTo 0) {
                val el = nodes.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") in drop) el.parentNode?.removeChild(el)
            }
        }
        Fingerprint(
            interfaces = listOf("Landroid/app/Activity\$ScreenCaptureCallback;"),
            name = "onScreenCaptured",
            returnType = "V",
            parameters = emptyList(),
        ).matchAllOrNull()?.forEach { match ->
            hookSnapEarlyReturnVoid(match.method, "isDisableScreenshotDetectionActive")
        }
    }
}

// 5. Hide My AI & Team Snapchat
@Suppress("unused")
val snapchatHideMyAiTeamSnapPatch = patch(
    name = "Hide My AI & Team Snapchat rows",
    description = "Live-toggleable chat feed filter hiding My AI and Team Snapchat rows without hardcoded R8 class names (GPL-3.0 credit: josselinonduty/morphe-patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SNAPCHAT)
    category("Interface")
    dependsOn(snapchatSettingsMenuPatch)

    execute { markSnapchatFeatureApplied(SnapchatFeatureId.HIDE_MY_AI_TEAM_SNAP) }
}

// 6. Honest Disclaimer
@Suppress("unused")
val snapchatDisclaimerPatch = patch(
    name = "Show honest compatibility disclaimer",
    description = "Shows a one-time disclaimer noting signature spoofing is strictly excluded and recommending secondary accounts (GPL-3.0 credit: josselinonduty/morphe-patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SNAPCHAT)
    category("System")
    dependsOn(snapchatSettingsMenuPatch)

    execute { markSnapchatFeatureApplied(SnapchatFeatureId.SHOW_DISCLAIMER) }
}

// 7. Privacy Recents Shield
@Suppress("unused")
val snapchatPrivacyRecentsPatch = patch(
    name = "Privacy recents shield",
    description = "Adds an opt-in FLAG_SECURE recents privacy shield concealing Snapchat previews in Android Recents.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SNAPCHAT)
    category("Privacy")
    dependsOn(snapchatSettingsMenuPatch)

    execute { markSnapchatFeatureApplied(SnapchatFeatureId.PRIVACY_RECENTS_SHIELD) }
}

// 8. OLED Comfort Dimmer, Keep Awake & 120Hz+
@Suppress("unused")
val snapchatDisplayComfortPatch = patch(
    name = "OLED dimmer, Keep awake & 120Hz+",
    description = "Adds a warm OLED eye-comfort dimmer (0–65%), Keep Screen Awake toggle, and highest display refresh rate selection.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SNAPCHAT)
    category("System")
    dependsOn(snapchatSettingsMenuPatch)

    execute { markSnapchatFeatureApplied(SnapchatFeatureId.DISPLAY_COMFORT) }
}

// 9. Floating X0R Pill & CrashGuard
@Suppress("unused")
val snapchatFloatingPillPatch = patch(
    name = "Floating X0R pill & CrashGuard",
    description = "Attaches a draggable non-blocking Aurora X0R floating control pill and redacted CrashGuard Safe Mode diagnostics.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SNAPCHAT)
    category("System")
    dependsOn(snapchatSettingsMenuPatch)

    execute { markSnapchatFeatureApplied(SnapchatFeatureId.FLOATING_PILL_AND_DIAG) }
}

// 10. Clone Package & Custom App Name
@Suppress("unused")
val snapchatClonePackagePatch = patch(
    name = "Clone package & custom app name",
    description = "Rewrites package name, custom permissions, ContentProvider authorities, and launcher label so Snapchat X0R installs side-by-side alongside stock Snapchat.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SNAPCHAT)
    category("System")
    dependsOn(snapchatSettingsMenuPatch)
    snapClonePackageOption()
    snapCustomAppNameOption()

    execute {
        markSnapchatFeatureApplied(SnapchatFeatureId.CLONE_PACKAGE_BRANDING)
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val origPkg = root.getAttribute("package").trim()
            if (origPkg.isEmpty()) throw PatchException("Snapchat: AndroidManifest.xml missing package attribute.")
            val requested = snapClonePackageOption.value?.trim().orEmpty()
            val newPkg = if (requested.isNotEmpty()) requested else "$origPkg.x0r"
            if (!SNAP_VALID_PKG_REGEX.matches(newPkg)) throw PatchException("Snapchat: Invalid clone package '$newPkg'.")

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
                    for (pAttr in listOf("android:permission", "android:readPermission", "android:writePermission")) {
                        val pv = prov.getAttribute(pAttr)
                        if (pv.startsWith("$origPkg.")) prov.setAttribute(pAttr, newPkg + pv.removePrefix(origPkg))
                    }
                }
                for (tag in listOf("activity", "activity-alias", "service", "receiver")) {
                    val nodes = manifest.getElementsByTagName(tag)
                    for (i in 0 until nodes.length) {
                        val el = nodes.item(i) as? Element ?: continue
                        val nm = el.getAttribute("android:name")
                        if (nm.startsWith(".")) el.setAttribute("android:name", origPkg + nm)
                        val ta = el.getAttribute("android:targetActivity")
                        if (ta.startsWith(".")) el.setAttribute("android:targetActivity", origPkg + ta)
                        val perm = el.getAttribute("android:permission")
                        if (perm.startsWith("$origPkg.")) el.setAttribute("android:permission", newPkg + perm.removePrefix(origPkg))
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
            val label = snapCustomAppNameOption.value?.trim().orEmpty()
            val app = manifest.getElementsByTagName("application").item(0) as? Element
            if (app != null && label.isNotEmpty()) app.setAttribute("android:label", label)
        }
    }
}
