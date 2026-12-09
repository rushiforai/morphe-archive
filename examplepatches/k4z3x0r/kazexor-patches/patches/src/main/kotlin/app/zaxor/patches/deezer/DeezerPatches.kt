// patches/src/main/kotlin/app/zaxor/patches/deezer/DeezerPatches.kt
// Kotlin / Morphe Patcher 2.7 / 9 Strictly Non-Entitlement Zero-R8 Patches for Deezer X0R
// Portions derived from johninnld/nl-morphe-patches & LuckyTheCookie/unison-morphe-patches (GPL-3.0).

package app.zaxor.patches.deezer

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.w3c.dom.Element

private const val DEEZER_PKG = "deezer.android.app"
private const val DEEZER_EXT = "extensions/deezer.mpe"
private const val DEEZER_RUNTIME = "Lapp/zaxor/extension/deezer/DeezerRuntime;"
private const val DEEZER_SETTINGS = "Lapp/zaxor/extension/deezer/DeezerSettings;"
private const val DEEZER_HOOKS = "Lapp/zaxor/extension/deezer/DeezerHooks;"
private const val DEEZER_SETTINGS_ACT = "app.zaxor.extension.deezer.DeezerSettingsActivity"
private val DEEZER_VALID_PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

private val COMPATIBILITY_DEEZER = Compatibility(
    name = "Deezer",
    packageName = DEEZER_PKG,
    apkFileType = ApkFileType.APK,
    appIconColor = 0xA238FF,
    targets = listOf(
        AppTarget(version = "9.0.27.3", minSdk = 26),
        AppTarget(version = "9.0.26.3", minSdk = 26),
        AppTarget(version = "1.0.1.1", minSdk = 26),
    ),
)

private val deezerClonePackageOption = stringOption(
    key = "clonePackageName",
    default = "",
    title = "Clone package name (blank = deezer.android.app.x0r)",
    description = "Target package ID for side-by-side install alongside stock Deezer.",
    required = false,
)

private val deezerCustomAppNameOption = stringOption(
    key = "customAppName",
    default = "Deezer X0R",
    title = "Custom app name",
    description = "Launcher display name for the cloned Deezer X0R installation.",
    required = false,
)

private fun markDeezerApplied(id: String) {
    val cls = mutableClassDefByOrNull(DEEZER_RUNTIME) ?: return
    val m = cls.methods.firstOrNull { it.name == "onApplicationCreate" && it.parameterTypes.size == 1 && it.implementation != null } ?: return
    val params = if (AccessFlags.STATIC.isSet(m.accessFlags)) 1 else 2
    if ((m.implementation?.registerCount ?: 0) <= params) return
    m.addInstructions(0, "const-string v0, \"$id\"\ninvoke-static { v0 }, $DEEZER_SETTINGS->markApplied(Ljava/lang/String;)V")
}

// 1. Settings menu
@Suppress("unused")
val deezerSettingsMenuPatch = patch(
    name = "Settings menu",
    description = "Integrates the Aurora X0R v4.0 Control Hub (96 global languages + 9 RTL, Theme Studio, Support Center & CrashGuard) into Deezer via zaxor-deezer://settings and floating X0R pill.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DEEZER)
    category("Settings")
    extendWith(DEEZER_EXT)

    execute {
        var appDesc: String? = null
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val pkg = root.getAttribute("package").trim().ifEmpty { DEEZER_PKG }
            val appEl = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Deezer: AndroidManifest.xml missing <application>.")
            val raw = appEl.getAttribute("android:name").trim()
            if (raw.isNotEmpty()) {
                val fqcn = if (raw.startsWith(".")) pkg + raw else raw
                appDesc = "L${fqcn.replace('.', '/')};"
            }
            val activities = appEl.getElementsByTagName("activity")
            var hasAct = false
            for (i in 0 until activities.length) {
                if ((activities.item(i) as? Element)?.getAttribute("android:name") == DEEZER_SETTINGS_ACT) hasAct = true
            }
            if (!hasAct) {
                val act = manifest.createElement("activity")
                act.setAttribute("android:name", DEEZER_SETTINGS_ACT)
                act.setAttribute("android:label", "Deezer X0R")
                act.setAttribute("android:exported", "true")
                act.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
                act.setAttribute("android:configChanges", "orientation|screenSize|screenLayout|smallestScreenSize|keyboardHidden|uiMode")
                val filter = manifest.createElement("intent-filter")
                val action = manifest.createElement("action"); action.setAttribute("android:name", "android.intent.action.VIEW")
                val c1 = manifest.createElement("category"); c1.setAttribute("android:name", "android.intent.category.DEFAULT")
                val c2 = manifest.createElement("category"); c2.setAttribute("android:name", "android.intent.category.BROWSABLE")
                val data = manifest.createElement("data"); data.setAttribute("android:scheme", "zaxor-deezer"); data.setAttribute("android:host", "settings")
                filter.appendChild(action); filter.appendChild(c1); filter.appendChild(c2); filter.appendChild(data)
                act.appendChild(filter)
                appEl.appendChild(act)
            }
        }
        val targets = listOfNotNull(appDesc, "Ldeezer/android/app/DeezerApplication;").distinct()
        var hooked = false
        for (d in targets) {
            val m = mutableClassDefByOrNull(d)?.methods?.firstOrNull {
                it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
            }
            if (m != null) {
                m.addInstruction(0, "invoke-static/range { p0 .. p0 }, $DEEZER_RUNTIME->onApplicationCreate(Landroid/app/Application;)V")
                hooked = true
                break
            }
        }
        if (!hooked) throw PatchException("Deezer: Could not locate Application.onCreate() among $targets.")
    }
}

// 2. Disable Tracking & Analytics (GPL-3.0 credit: johninnld/nl-morphe-patches)
@Suppress("unused")
val deezerDisableTrackingPatch = patch(
    name = "Disable tracking & analytics",
    description = "Disables Adjust, Braze, Firebase Analytics/Crashlytics/Perf/Sessions, and Facebook AutoLog/AdID telemetry (GPL-3.0 credit: johninnld/nl-morphe-patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DEEZER)
    category("Privacy")
    dependsOn(deezerSettingsMenuPatch)

    execute {
        markDeezerApplied("disable_tracking")
        val flags = mapOf(
            "firebase_analytics_collection_enabled" to "false",
            "firebase_analytics_collection_deactivated" to "true",
            "google_analytics_automatic_screen_reporting_enabled" to "false",
            "google_analytics_adid_collection_enabled" to "false",
            "google_analytics_sgtm_upload_enabled" to "false",
            "google_analytics_default_allow_analytics_storage" to "false",
            "google_analytics_default_allow_ad_storage" to "false",
            "google_analytics_default_allow_ad_user_data" to "false",
            "google_analytics_default_allow_ad_personalization_signals" to "false",
            "firebase_crashlytics_collection_enabled" to "false",
            "firebase_performance_collection_deactivated" to "true",
            "firebase_performance_collection_enabled" to "false",
            "firebase_sessions_enabled" to "false",
            "delivery_metrics_exported_to_big_query_enabled" to "false",
            "com.facebook.sdk.AutoLogAppEventsEnabled" to "false",
            "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false",
        )
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            val seen = mutableSetOf<String>()
            val metas = app.getElementsByTagName("meta-data")
            for (i in 0 until metas.length) {
                val m = metas.item(i) as? Element ?: continue
                val k = m.getAttribute("android:name")
                val v = flags[k] ?: continue
                m.setAttribute("android:value", v)
                seen += k
            }
            for ((k, v) in flags) {
                if (k in seen) continue
                val m = doc.createElement("meta-data")
                m.setAttribute("android:name", k); m.setAttribute("android:value", v)
                app.appendChild(m)
            }
            val providers = app.getElementsByTagName("provider")
            for (i in 0 until providers.length) {
                val pr = providers.item(i) as? Element ?: continue
                if (pr.getAttribute("android:name") == "com.adjust.sdk.SystemLifecycleContentProvider") {
                    pr.setAttribute("android:enabled", "false")
                }
            }
        }

        // Zero-R8 bytecode neutralization of Adjust & Braze sinks when present in target build
        for (sink in listOf(
            methodCall(definingClass = "Lcom/adjust/sdk/Adjust;", name = "initSdk"),
            methodCall(definingClass = "Lcom/adjust/sdk/Adjust;", name = "trackEvent"),
            methodCall(definingClass = "Lcom/braze/Braze\$Companion;", name = "configure"),
        )) {
            Fingerprint(returnType = "V", filters = listOf(sink)).matchAllOrNull()?.forEach { match ->
                val m = match.method
                val impl = m.implementation ?: return@forEach
                val params = (if (AccessFlags.STATIC.isSet(m.accessFlags)) 0 else 1) + m.parameterTypes.sumOf { if (it.toString() in setOf("J", "D")) 2 else 1 }
                if (impl.registerCount > params) {
                    val orig = m.getInstruction(0)
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $DEEZER_HOOKS->isDisableTrackingActive()Z
                            move-result v0
                            if-eqz v0, :zaxor_dz_trk
                            return-void
                        """.trimIndent(),
                        ExternalLabel("zaxor_dz_trk", orig),
                    )
                }
            }
        }
    }
}

// 3. Disable Google Ads & Privacy Sandbox
@Suppress("unused")
val deezerDisableGoogleAdsPatch = patch(
    name = "Disable Google Ads & Privacy Sandbox",
    description = "Removes Advertising ID, Privacy Sandbox, Install Referrer, and Adjust preinstall permissions plus AdMob initialization metadata.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DEEZER)
    category("Privacy")
    dependsOn(deezerSettingsMenuPatch)

    execute {
        markDeezerApplied("disable_google_ads")
        val dropPerms = setOf(
            "com.google.android.gms.permission.AD_ID",
            "android.permission.AD_SERVICES_CONFIG",
            "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
            "android.permission.ACCESS_ADSERVICES_AD_ID",
            "android.permission.ACCESS_ADSERVICES_TOPICS",
            "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
            "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
            "com.adjust.preinstall.READ_PERMISSION",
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
        }
    }
}

// 4. Unison Playlist Bridge (Opt-In, Zero-R8, GPL-3.0 credit: LuckyTheCookie/unison-morphe-patches)
@Suppress("unused")
val deezerUnisonBridgePatch = patch(
    name = "Unison playlist bridge (opt-in)",
    description = "Off-by-default zero-R8 observer on Deezer pipe Authorization headers enabling signed-in Unison playlist additions (GPL-3.0 credit: LuckyTheCookie/unison-morphe-patches).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DEEZER)
    category("Integration")
    dependsOn(deezerSettingsMenuPatch)

    execute {
        markDeezerApplied("unison_bridge")
        val fp = Fingerprint(
            filters = listOf(
                string("Authorization"),
                string("Bearer "),
                methodCall(definingClass = "Ljava/lang/StringBuilder;", name = "toString"),
                opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
            ),
            strings = listOf("jwtToken is null and should not be"),
        )
        fp.matchOrNull()?.let { match ->
            val idx = match.instructionMatches.last().index
            val reg = (match.method.getInstruction(idx) as OneRegisterInstruction).registerA
            if (reg < 256) {
                match.method.addInstruction(
                    idx + 1,
                    "invoke-static/range { v$reg .. v$reg }, $DEEZER_HOOKS->onAuthorizationHeader(Ljava/lang/String;)V",
                )
            }
        }
    }
}

// 5. Disable Screenshot Detection
@Suppress("unused")
val deezerDisableScreenshotPatch = patch(
    name = "Disable screenshot detection",
    description = "Removes DETECT_SCREEN_CAPTURE permission and disables screen-capture callbacks.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DEEZER)
    category("Privacy")
    dependsOn(deezerSettingsMenuPatch)

    execute {
        markDeezerApplied("disable_screenshot_detection")
        document("AndroidManifest.xml").use { doc ->
            val perms = doc.getElementsByTagName("uses-permission")
            for (i in perms.length - 1 downTo 0) {
                val p = perms.item(i) as? Element ?: continue
                if (p.getAttribute("android:name") == "android.permission.DETECT_SCREEN_CAPTURE") p.parentNode?.removeChild(p)
            }
        }
        Fingerprint(
            interfaces = listOf("Landroid/app/Activity\$ScreenCaptureCallback;"),
            name = "onScreenCaptured",
            returnType = "V",
            parameters = emptyList(),
        ).matchAllOrNull()?.forEach { match ->
            val m = match.method
            val impl = m.implementation ?: return@forEach
            val params = if (AccessFlags.STATIC.isSet(m.accessFlags)) 0 else 1
            if (impl.registerCount > params) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    "invoke-static {}, $DEEZER_HOOKS->isDisableScreenshotDetectionActive()Z\nmove-result v0\nif-eqz v0, :zaxor_dz_ss\nreturn-void",
                    ExternalLabel("zaxor_dz_ss", orig),
                )
            }
        }
    }
}

// 6..8. Privacy Recents, Display Comfort, Floating Pill
@Suppress("unused")
val deezerPrivacyRecentsPatch = patch(name = "Privacy recents shield", description = "Opt-in FLAG_SECURE recents shield.", default = false) {
    compatibleWith(COMPATIBILITY_DEEZER); category("Privacy"); dependsOn(deezerSettingsMenuPatch)
    execute { markDeezerApplied("privacy_recents_shield") }
}

@Suppress("unused")
val deezerDisplayComfortPatch = patch(name = "OLED dimmer, Keep awake & 120Hz+", description = "Warm OLED comfort dimmer, Keep Awake for lyrics, and max refresh rate.", default = true) {
    compatibleWith(COMPATIBILITY_DEEZER); category("System"); dependsOn(deezerSettingsMenuPatch)
    execute { markDeezerApplied("display_comfort") }
}

@Suppress("unused")
val deezerFloatingPillPatch = patch(name = "Floating X0R pill & CrashGuard", description = "Draggable Aurora X0R pill and CrashGuard Safe Mode diagnostics.", default = true) {
    compatibleWith(COMPATIBILITY_DEEZER); category("System"); dependsOn(deezerSettingsMenuPatch)
    execute { markDeezerApplied("floating_pill_and_diag") }
}

// 9. Clone Package & Custom App Name
@Suppress("unused")
val deezerClonePackagePatch = patch(
    name = "Clone package & custom app name",
    description = "Installs Deezer X0R side-by-side alongside stock Deezer without package or provider conflicts.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_DEEZER)
    category("System")
    dependsOn(deezerSettingsMenuPatch)
    deezerClonePackageOption()
    deezerCustomAppNameOption()

    execute {
        markDeezerApplied("clone_package_branding")
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val origPkg = root.getAttribute("package").trim()
            if (origPkg.isEmpty()) throw PatchException("Deezer: missing package.")
            val requested = deezerClonePackageOption.value?.trim().orEmpty()
            val newPkg = if (requested.isNotEmpty()) requested else "$origPkg.x0r"
            if (!DEEZER_VALID_PKG_REGEX.matches(newPkg)) throw PatchException("Deezer: invalid package '$newPkg'.")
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
            val label = deezerCustomAppNameOption.value?.trim().orEmpty()
            val app = manifest.getElementsByTagName("application").item(0) as? Element
            if (app != null && label.isNotEmpty()) app.setAttribute("android:label", label)
        }
    }
}
