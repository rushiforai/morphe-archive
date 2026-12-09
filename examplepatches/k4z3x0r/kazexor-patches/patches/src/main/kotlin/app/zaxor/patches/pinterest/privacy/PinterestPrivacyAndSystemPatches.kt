// patches/src/main/kotlin/app/zaxor/patches/pinterest/privacy/PinterestPrivacyAndSystemPatches.kt
// Kotlin / Morphe Patcher 2.7 / 12 Privacy, Telemetry, Clean Links, Comfort & Clone patches for Pinterest X0R
// Portions derived from SouBryan/pinterest-morphed, SysAdminDoc/HushPinterest, browzomje, binarymend & Proteus (GPL-3.0).

package app.zaxor.patches.pinterest.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.pinterest.settings.pinterestSettingsMenuPatch
import app.zaxor.patches.pinterest.shared.PinterestConstants.CATEGORY_PRIVACY
import app.zaxor.patches.pinterest.shared.PinterestConstants.CATEGORY_SYSTEM
import app.zaxor.patches.pinterest.shared.PinterestConstants.COMPATIBILITY_PINTEREST
import app.zaxor.patches.pinterest.shared.PinterestConstants.HOOKS_CLASS
import app.zaxor.patches.pinterest.shared.PinterestFeatureId
import app.zaxor.patches.pinterest.shared.hookPinEarlyReturnVoid
import app.zaxor.patches.pinterest.shared.hookPinReturnBool
import app.zaxor.patches.pinterest.shared.markPinterestFeatureApplied
import app.zaxor.patches.pinterest.shared.pinLocalRegisterCount
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import org.w3c.dom.Element

private val PIN_VALID_PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

private val pinClonePackageOption = stringOption(
    key = "clonePackageName",
    default = "",
    title = "Clone package name (blank = com.pinterest.x0r)",
    description = "Target package ID for side-by-side install alongside stock Pinterest.",
    required = false,
)

private val pinCustomAppNameOption = stringOption(
    key = "customAppName",
    default = "Pinterest X0R",
    title = "Custom app name",
    description = "Launcher display name for the cloned Pinterest X0R installation.",
    required = false,
)

// 1. Disable Google Ads SDK, Privacy Sandbox & AD_ID Permissions
@Suppress("unused")
val pinterestDisableGmaAndSandboxPatch = patch(
    name = "Disable Google Ads & Privacy Sandbox",
    description = "Removes AdMob initialization metadata, AD_SERVICES_CONFIG Privacy Sandbox property, and Advertising ID / Attribution permissions (GPL-3.0 credit: SouBryan/pinterest-morphed, Mubelotix/my-morphe-patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PINTEREST)
    category(CATEGORY_PRIVACY)
    dependsOn(pinterestSettingsMenuPatch)

    execute {
        markPinterestFeatureApplied(PinterestFeatureId.DISABLE_GMA_AND_SANDBOX)
        val dropMeta = setOf(
            "com.google.android.gms.ads.flag.NATIVE_AD_DEBUGGER_ENABLED",
            "com.google.android.gms.ads.flag.DISABLE_CRASH_REPORTING",
        )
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
            val metas = app.getElementsByTagName("meta-data")
            for (i in metas.length - 1 downTo 0) {
                val m = metas.item(i) as? Element ?: continue
                if (m.getAttribute("android:name") in dropMeta) m.parentNode?.removeChild(m)
            }
            val props = app.getElementsByTagName("property")
            for (i in props.length - 1 downTo 0) {
                val pr = props.item(i) as? Element ?: continue
                if (pr.getAttribute("android:name") == "android.adservices.AD_SERVICES_CONFIG") pr.parentNode?.removeChild(pr)
            }
        }
    }
}

// 2. Disable AppsFlyer Tracking
@Suppress("unused")
val pinterestDisableAppsFlyerPatch = patch(
    name = "Disable AppsFlyer tracking",
    description = "Live-toggleable neutralization of AppsFlyerLib init() and isStopped() so attribution data is never transmitted (GPL-3.0 credit: SouBryan/pinterest-morphed).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PINTEREST)
    category(CATEGORY_PRIVACY)
    dependsOn(pinterestSettingsMenuPatch)

    execute {
        markPinterestFeatureApplied(PinterestFeatureId.DISABLE_APPSFLYER)
        val afClass = "Lcom/appsflyer/AppsFlyerLib;"
        var hooked = 0
        Fingerprint(
            name = "isStopped",
            returnType = "Z",
            parameters = emptyList(),
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            custom = { _, cls -> cls.superclass == afClass },
        ).methodOrNull?.let { m ->
            if (hookPinReturnBool(m, "filterAppsFlyerStopped")) hooked++
        }
        Fingerprint(
            name = "init",
            returnType = afClass,
            parameters = listOf("Ljava/lang/String;", "Lcom/appsflyer/AppsFlyerConversionListener;", "Landroid/content/Context;"),
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            custom = { _, cls -> cls.superclass == afClass },
        ).methodOrNull?.let { m ->
            if (m.pinLocalRegisterCount() >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $HOOKS_CLASS->isDisableAppsFlyerActive()Z
                        move-result v0
                        if-eqz v0, :zaxor_af_cont
                        return-object p0
                    """.trimIndent(),
                    ExternalLabel("zaxor_af_cont", orig),
                )
                hooked++
            }
        }
        if (hooked == 0) throw PatchException("Pinterest: AppsFlyerLib concrete overrides not found.")
    }
}

// 3. Disable Bugsnag Crash Tracking
@Suppress("unused")
val pinterestDisableBugsnagPatch = patch(
    name = "Disable Bugsnag crash tracking",
    description = "Removes Bugsnag API_KEY metadata so crash telemetry never initializes or uploads (GPL-3.0 credit: SouBryan/pinterest-morphed, binarymend/morphe-patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PINTEREST)
    category(CATEGORY_PRIVACY)
    dependsOn(pinterestSettingsMenuPatch)

    execute {
        markPinterestFeatureApplied(PinterestFeatureId.DISABLE_BUGSNAG)
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            val metas = app.getElementsByTagName("meta-data")
            for (i in metas.length - 1 downTo 0) {
                val m = metas.item(i) as? Element ?: continue
                if (m.getAttribute("android:name") == "com.bugsnag.android.API_KEY") m.parentNode?.removeChild(m)
            }
        }
    }
}

// 4. Disable Firebase & Opt Out of Google Analytics
@Suppress("unused")
val pinterestDisableFirebaseAnalyticsPatch = patch(
    name = "Disable Firebase & Google Analytics",
    description = "Deactivates Firebase Analytics/Crashlytics/Performance SDKs and sets all four Google Analytics consent defaults to false (GPL-3.0 credit: SouBryan/pinterest-morphed, ineednotitle/Proteus-Patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PINTEREST)
    category(CATEGORY_PRIVACY)
    dependsOn(pinterestSettingsMenuPatch)

    execute {
        markPinterestFeatureApplied(PinterestFeatureId.DISABLE_FIREBASE_ANALYTICS)
        val flags = mapOf(
            "firebase_analytics_collection_deactivated" to "true",
            "firebase_crashlytics_collection_enabled" to "false",
            "firebase_performance_collection_deactivated" to "true",
            "google_analytics_adid_collection_enabled" to "false",
            "google_analytics_default_allow_analytics_storage" to "false",
            "google_analytics_default_allow_ad_storage" to "false",
            "google_analytics_default_allow_ad_user_data" to "false",
            "google_analytics_default_allow_ad_personalization_signals" to "false",
        )
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            val seen = mutableSetOf<String>()
            val metas = app.getElementsByTagName("meta-data")
            for (i in 0 until metas.length) {
                val m = metas.item(i) as? Element ?: continue
                val nm = m.getAttribute("android:name")
                val nv = flags[nm] ?: continue
                m.setAttribute("android:value", nv)
                seen += nm
            }
            for ((k, v) in flags) {
                if (k in seen) continue
                val m = doc.createElement("meta-data")
                m.setAttribute("android:name", k)
                m.setAttribute("android:value", v)
                app.appendChild(m)
            }
        }
    }
}

// 5. Disable Google Engage Integration & Worker
@Suppress("unused")
val pinterestDisableGoogleEngagePatch = patch(
    name = "Disable Google Engage integration",
    description = "Removes GoogleEngageBroadcastReceiver and live-toggleably neutralizes GoogleEngageWorker.createWork() (GPL-3.0 credit: SouBryan/pinterest-morphed).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PINTEREST)
    category(CATEGORY_PRIVACY)
    dependsOn(pinterestSettingsMenuPatch)

    execute {
        markPinterestFeatureApplied(PinterestFeatureId.DISABLE_GOOGLE_ENGAGE)
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            val receivers = app.getElementsByTagName("receiver")
            for (i in receivers.length - 1 downTo 0) {
                val r = receivers.item(i) as? Element ?: continue
                if (r.getAttribute("android:name") == "com.pinterest.engage.GoogleEngageBroadcastReceiver") {
                    r.parentNode?.removeChild(r)
                }
            }
            val metas = app.getElementsByTagName("meta-data")
            for (i in metas.length - 1 downTo 0) {
                val m = metas.item(i) as? Element ?: continue
                if (m.getAttribute("android:name") == "com.google.android.engage.service.ENV") {
                    m.parentNode?.removeChild(m)
                }
            }
        }

        Fingerprint(
            definingClass = "Lcom/pinterest/engage/GoogleEngageWorker;",
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            parameters = emptyList(),
            custom = { m, _ -> m.returnType.startsWith("L") && m.returnType.endsWith(";") },
        ).methodOrNull?.let { m ->
            if (m.pinLocalRegisterCount() >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $HOOKS_CLASS->isDisableGoogleEngageActive()Z
                        move-result v0
                        if-eqz v0, :zaxor_eng_cont
                        const/4 v0, 0x0
                        return-object v0
                    """.trimIndent(),
                    ExternalLabel("zaxor_eng_cont", orig),
                )
            }
        }
    }
}

// 6. Sanitize Copied Links (ClipboardManager.setPrimaryClip)
@Suppress("unused")
val pinterestSanitizeCopyLinksPatch = patch(
    name = "Sanitize copied links",
    description = "Live-toggleably resolves pin.it / url_shortener links and strips tracking parameters before placing URLs on the clipboard (GPL-3.0 credit: SouBryan/pinterest-morphed, browzomje/browzomje-patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PINTEREST)
    category(CATEGORY_PRIVACY)
    dependsOn(pinterestSettingsMenuPatch)

    execute {
        markPinterestFeatureApplied(PinterestFeatureId.SANITIZE_COPY_LINKS)
        var hooked = 0
        Fingerprint(
            filters = listOf(
                methodCall(
                    definingClass = "Landroid/content/ClipboardManager;",
                    name = "setPrimaryClip",
                    parameters = listOf("Landroid/content/ClipData;"),
                    returnType = "V",
                ),
            ),
        ).matchAllOrNull()?.forEach { match ->
            val method = match.method
            if (method.definingClass.startsWith("Lapp/zaxor/")) return@forEach
            val insns = method.implementation?.instructions?.toList() ?: return@forEach
            val sites = insns.withIndex().filter { (_, insn) ->
                (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    (insn as? ReferenceInstruction)?.reference?.toString()
                        ?.contains("Landroid/content/ClipboardManager;->setPrimaryClip(Landroid/content/ClipData;)V") == true
            }.map { it.index }.asReversed()
            for (idx in sites) {
                val insn = method.getInstruction(idx)
                val clipReg = when (insn) {
                    is FiveRegisterInstruction -> insn.registerD
                    is RegisterRangeInstruction -> insn.startRegister + 1
                    else -> continue
                }
                if (clipReg >= 256) continue
                method.addInstructions(
                    idx,
                    """
                        invoke-static/range { v$clipReg .. v$clipReg }, $HOOKS_CLASS->sanitizeClipData(Landroid/content/ClipData;)Landroid/content/ClipData;
                        move-result-object v$clipReg
                    """.trimIndent(),
                )
                hooked++
            }
        }
        if (hooked == 0) throw PatchException("Pinterest: Could not locate ClipboardManager.setPrimaryClip call sites.")
    }
}

// 7. Sanitize Sharing Links (Share-sheet Intent builder)
@Suppress("unused")
val pinterestSanitizeSharingLinksPatch = patch(
    name = "Sanitize sharing links",
    description = "Live-toggleably strips UTM, sfo, epik, and sender tracking parameters from the Android share sheet Intent (GPL-3.0 credit: SouBryan/pinterest-morphed).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PINTEREST)
    category(CATEGORY_PRIVACY)
    dependsOn(pinterestSettingsMenuPatch)

    execute {
        markPinterestFeatureApplied(PinterestFeatureId.SANITIZE_SHARING_LINKS)
        val m = Fingerprint(
            returnType = "Landroid/content/Intent;",
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
            strings = listOf("android.intent.action.SEND", "text/plain", "android.intent.extra.TEXT", "message", "title"),
        ).methodOrNull ?: throw PatchException("Pinterest: Share Intent builder not found.")
        val insns = m.implementation?.instructions?.toList() ?: throw PatchException("Pinterest: Share Intent builder empty.")
        val retIdx = insns.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
        if (retIdx < 0) throw PatchException("Pinterest: Share Intent builder lacks return-object.")
        val reg = (insns[retIdx] as OneRegisterInstruction).registerA
        if (reg >= 256) throw PatchException("Pinterest: Share Intent return register out of range.")
        m.addInstructions(
            retIdx,
            """
                invoke-static/range { v$reg .. v$reg }, $HOOKS_CLASS->sanitizeShareIntent(Landroid/content/Intent;)Landroid/content/Intent;
                move-result-object v$reg
            """.trimIndent(),
        )
    }
}

// 8. Disable Screenshot Detection
@Suppress("unused")
val pinterestDisableScreenshotPatch = patch(
    name = "Disable screenshot detection",
    description = "Removes Android 14+ DETECT_SCREEN_CAPTURE permission and live-toggleably disables screen capture callbacks.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PINTEREST)
    category(CATEGORY_PRIVACY)
    dependsOn(pinterestSettingsMenuPatch)

    execute {
        markPinterestFeatureApplied(PinterestFeatureId.DISABLE_SCREENSHOT_DETECTION)
        document("AndroidManifest.xml").use { doc ->
            val nodes = doc.getElementsByTagName("uses-permission")
            for (i in nodes.length - 1 downTo 0) {
                val el = nodes.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == "android.permission.DETECT_SCREEN_CAPTURE") {
                    el.parentNode?.removeChild(el)
                }
            }
        }
        Fingerprint(
            interfaces = listOf("Landroid/app/Activity\$ScreenCaptureCallback;"),
            name = "onScreenCaptured",
            returnType = "V",
            parameters = emptyList(),
        ).matchAllOrNull()?.forEach { match ->
            hookPinEarlyReturnVoid(match.method, "isDisableScreenshotDetectionActive")
        }
    }
}

// 9. Privacy Recents Shield
@Suppress("unused")
val pinterestPrivacyRecentsPatch = patch(
    name = "Privacy recents shield",
    description = "Adds an opt-in FLAG_SECURE recents privacy shield concealing Pinterest screens in Android Recents.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PINTEREST)
    category(CATEGORY_PRIVACY)
    dependsOn(pinterestSettingsMenuPatch)

    execute { markPinterestFeatureApplied(PinterestFeatureId.PRIVACY_RECENTS_SHIELD) }
}

// 10. OLED Comfort Dimmer, Keep Awake & 120Hz+
@Suppress("unused")
val pinterestDisplayComfortPatch = patch(
    name = "OLED dimmer, Keep awake & 120Hz+",
    description = "Adds a warm OLED eye-comfort dimmer (0–65%), Keep Screen Awake toggle, and automatic highest display refresh rate selection.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PINTEREST)
    category(CATEGORY_SYSTEM)
    dependsOn(pinterestSettingsMenuPatch)

    execute { markPinterestFeatureApplied(PinterestFeatureId.DISPLAY_COMFORT) }
}

// 11. Floating X0R Pill & CrashGuard
@Suppress("unused")
val pinterestFloatingPillPatch = patch(
    name = "Floating X0R pill & CrashGuard",
    description = "Attaches a draggable non-blocking Aurora X0R floating control pill and redacted CrashGuard Safe Mode diagnostics.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PINTEREST)
    category(CATEGORY_SYSTEM)
    dependsOn(pinterestSettingsMenuPatch)

    execute { markPinterestFeatureApplied(PinterestFeatureId.FLOATING_PILL_AND_DIAG) }
}

// 12. Clone Package & Custom App Name
@Suppress("unused")
val pinterestClonePackagePatch = patch(
    name = "Clone package & custom app name",
    description = "Rewrites package name, custom permissions, ContentProvider authorities, and launcher label so Pinterest X0R installs side-by-side alongside stock Pinterest (GPL-3.0 credit: SysAdminDoc/HushPinterest).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PINTEREST)
    category(CATEGORY_SYSTEM)
    dependsOn(pinterestSettingsMenuPatch)
    pinClonePackageOption()
    pinCustomAppNameOption()

    execute {
        markPinterestFeatureApplied(PinterestFeatureId.CLONE_PACKAGE_BRANDING)
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val origPkg = root.getAttribute("package").trim()
            if (origPkg.isEmpty()) throw PatchException("Pinterest: AndroidManifest.xml missing package attribute.")

            val requested = pinClonePackageOption.value?.trim().orEmpty()
            val newPkg = if (requested.isNotEmpty()) requested else "$origPkg.x0r"
            if (!PIN_VALID_PKG_REGEX.matches(newPkg)) {
                throw PatchException("Pinterest: Invalid clone package name '$newPkg'.")
            }

            if (newPkg != origPkg) {
                root.setAttribute("package", newPkg)
                for (attr in listOf("android:isolatedSplits", "android:requiredSplitTypes", "android:splitTypes", "android:isSplitRequired")) {
                    root.removeAttribute(attr)
                }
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

            val label = pinCustomAppNameOption.value?.trim().orEmpty()
            val app = manifest.getElementsByTagName("application").item(0) as? Element
            if (app != null && label.isNotEmpty()) {
                app.setAttribute("android:label", label)
            }
        }
    }
}
