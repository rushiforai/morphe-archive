// patches/src/main/kotlin/app/zaxor/patches/tiktoklite/privacy/TikTokLitePrivacyAndSystemPatches.kt
// Kotlin / Morphe Patcher 2.7 / Clean Share Links, Screenshot, Ad/Tracking Permissions, Display Comfort & Clone for TikTok Lite X0R
// Portions inspired by KyVexo/tiktok-lite-patches (GPL-3.0).

package app.zaxor.patches.tiktoklite.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.tiktoklite.settings.tikTokLiteSettingsMenuPatch
import app.zaxor.patches.tiktoklite.shared.TikTokLiteConstants.CATEGORY_PRIVACY
import app.zaxor.patches.tiktoklite.shared.TikTokLiteConstants.CATEGORY_SYSTEM
import app.zaxor.patches.tiktoklite.shared.TikTokLiteConstants.COMPATIBILITY_TIKTOK_LITE
import app.zaxor.patches.tiktoklite.shared.TikTokLiteConstants.HOOKS_CLASS
import app.zaxor.patches.tiktoklite.shared.TikTokLiteFeatureId
import app.zaxor.patches.tiktoklite.shared.hookTtlEarlyReturnVoid
import app.zaxor.patches.tiktoklite.shared.hookTtlReturnFilter
import app.zaxor.patches.tiktoklite.shared.markTikTokLiteFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import org.w3c.dom.Element

private val TTL_VALID_PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

private val ttlClonePackageOption = stringOption(
    key = "clonePackageName",
    default = "",
    title = "Clone package name (blank = com.zhiliaoapp.musically.go.x0r)",
    description = "Target package ID for side-by-side install alongside stock TikTok Lite.",
    required = false,
)

private val ttlCustomAppNameOption = stringOption(
    key = "customAppName",
    default = "TikTok Lite X0R",
    title = "Custom app name",
    description = "Launcher display name for the cloned TikTok Lite X0R installation.",
    required = false,
)

// 1. Clean Share Links (Aweme.getShareUrl + zero-R8 ClipboardManager.setPrimaryClip hook)
@Suppress("unused")
val tikTokLiteCleanShareLinksPatch = patch(
    name = "Clean share links",
    description = "Live-toggleable removal of tracking query parameters and promotional text from shared and copied TikTok Lite links (GPL-3.0 credit: KyVexo/tiktok-lite-patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK_LITE)
    category(CATEGORY_PRIVACY)
    dependsOn(tikTokLiteSettingsMenuPatch)

    execute {
        markTikTokLiteFeatureApplied(TikTokLiteFeatureId.CLEAN_SHARE_LINKS)
        var hooked = 0

        for (model in listOf("minilite/feed/model", "feed/model")) {
            val m = Fingerprint(
                definingClass = "Lcom/ss/android/ugc/aweme/$model/Aweme;",
                name = "getShareUrl",
                parameters = emptyList(),
                returnType = "Ljava/lang/String;",
            ).methodOrNull ?: continue
            if (hookTtlReturnFilter(m, "cleanShareUrl", "Ljava/lang/String;")) hooked++
        }

        // Zero-R8 clipboard sanitizer across every ClipboardManager.setPrimaryClip call site
        val clipFp = Fingerprint(
            filters = listOf(
                methodCall(
                    definingClass = "Landroid/content/ClipboardManager;",
                    name = "setPrimaryClip",
                    parameters = listOf("Landroid/content/ClipData;"),
                    returnType = "V",
                ),
            ),
        )
        clipFp.matchAllOrNull()?.forEach { match ->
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
                        invoke-static/range { v$clipReg .. v$clipReg }, $HOOKS_CLASS->cleanCopiedLink(Landroid/content/ClipData;)Landroid/content/ClipData;
                        move-result-object v$clipReg
                    """.trimIndent(),
                )
                hooked++
            }
        }

        if (hooked == 0) {
            throw PatchException("TikTok Lite: Could not locate share-link or clipboard targets.")
        }
    }
}

// 2. Disable Screenshot Detection
@Suppress("unused")
val tikTokLiteDisableScreenshotPatch = patch(
    name = "Disable screenshot detection",
    description = "Removes Android 14+ DETECT_SCREEN_CAPTURE permission and live-toggleably disables screen capture callbacks.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK_LITE)
    category(CATEGORY_PRIVACY)
    dependsOn(tikTokLiteSettingsMenuPatch)

    execute {
        markTikTokLiteFeatureApplied(TikTokLiteFeatureId.DISABLE_SCREENSHOT_DETECTION)
        document("AndroidManifest.xml").use { manifest ->
            val nodes = manifest.getElementsByTagName("uses-permission")
            val drop = mutableListOf<Element>()
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == "android.permission.DETECT_SCREEN_CAPTURE") {
                    drop += el
                }
            }
            drop.forEach { it.parentNode?.removeChild(it) }
        }
        Fingerprint(
            interfaces = listOf("Landroid/app/Activity\$ScreenCaptureCallback;"),
            name = "onScreenCaptured",
            returnType = "V",
            parameters = emptyList(),
        ).matchAllOrNull()?.forEach { match ->
            hookTtlEarlyReturnVoid(match.method, "isDisableScreenshotDetectionActive")
        }
    }
}

// 3. Strip Ad ID & Tracking Permissions
@Suppress("unused")
val tikTokLiteStripAdTelemetryPatch = patch(
    name = "Strip ad ID & tracking permissions",
    description = "Removes Google AD_ID, Privacy Sandbox attribution, and Play Install Referrer permissions plus deactivates Firebase Analytics/Performance collection.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK_LITE)
    category(CATEGORY_PRIVACY)
    dependsOn(tikTokLiteSettingsMenuPatch)

    execute {
        markTikTokLiteFeatureApplied(TikTokLiteFeatureId.BLOCK_AD_TELEMETRY)
        val stripPerms = setOf(
            "com.google.android.gms.permission.AD_ID",
            "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
            "android.permission.ACCESS_ADSERVICES_AD_ID",
            "android.permission.ACCESS_ADSERVICES_TOPICS",
            "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
            "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
        )
        document("AndroidManifest.xml").use { manifest ->
            val nodes = manifest.getElementsByTagName("uses-permission")
            val drop = mutableListOf<Element>()
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") in stripPerms) drop += el
            }
            drop.forEach { it.parentNode?.removeChild(it) }

            val appEl = manifest.getElementsByTagName("application").item(0) as? Element ?: return@use
            val flags = listOf(
                "firebase_analytics_collection_deactivated" to "true",
                "firebase_performance_collection_deactivated" to "true",
                "google_analytics_adid_collection_enabled" to "false",
            )
            for ((k, v) in flags) {
                val metas = appEl.getElementsByTagName("meta-data")
                var updated = false
                for (i in 0 until metas.length) {
                    val m = metas.item(i) as? Element ?: continue
                    if (m.getAttribute("android:name") == k) {
                        m.setAttribute("android:value", v)
                        updated = true
                    }
                }
                if (!updated) {
                    val m = manifest.createElement("meta-data")
                    m.setAttribute("android:name", k)
                    m.setAttribute("android:value", v)
                    appEl.appendChild(m)
                }
            }
        }
    }
}

// 4. Privacy Recents Shield
@Suppress("unused")
val tikTokLitePrivacyRecentsPatch = patch(
    name = "Privacy recents shield",
    description = "Adds an opt-in FLAG_SECURE recents privacy shield preventing Android Recents thumbnails from leaking TikTok Lite playback frames.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TIKTOK_LITE)
    category(CATEGORY_PRIVACY)
    dependsOn(tikTokLiteSettingsMenuPatch)

    execute {
        markTikTokLiteFeatureApplied(TikTokLiteFeatureId.PRIVACY_RECENTS_SHIELD)
    }
}

// 5. OLED Comfort Dimmer, Keep Awake & 120Hz+
@Suppress("unused")
val tikTokLiteDisplayComfortPatch = patch(
    name = "OLED dimmer, Keep awake & 120Hz+",
    description = "Adds a live-adjustable warm OLED comfort dimmer (0–65%), Keep Screen Awake toggle, and highest display refresh rate selection.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK_LITE)
    category(CATEGORY_SYSTEM)
    dependsOn(tikTokLiteSettingsMenuPatch)

    execute {
        markTikTokLiteFeatureApplied(TikTokLiteFeatureId.DISPLAY_COMFORT)
    }
}

// 6. Floating X0R Pill & CrashGuard
@Suppress("unused")
val tikTokLiteFloatingPillPatch = patch(
    name = "Floating X0R pill & CrashGuard",
    description = "Attaches a draggable non-blocking Aurora X0R floating control pill and redacted CrashGuard Safe Mode diagnostics.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK_LITE)
    category(CATEGORY_SYSTEM)
    dependsOn(tikTokLiteSettingsMenuPatch)

    execute {
        markTikTokLiteFeatureApplied(TikTokLiteFeatureId.FLOATING_PILL_AND_DIAG)
    }
}

// 7. Clone Package & Custom App Name
@Suppress("unused")
val tikTokLiteClonePackagePatch = patch(
    name = "Clone package & custom app name",
    description = "Rewrites package name, custom permissions, ContentProvider authorities, and launcher label so TikTok Lite X0R installs side-by-side alongside stock TikTok Lite.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TIKTOK_LITE)
    category(CATEGORY_SYSTEM)
    dependsOn(tikTokLiteSettingsMenuPatch)
    ttlClonePackageOption()
    ttlCustomAppNameOption()

    execute {
        markTikTokLiteFeatureApplied(TikTokLiteFeatureId.CLONE_PACKAGE_BRANDING)
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val origPkg = root.getAttribute("package").trim()
            if (origPkg.isEmpty()) throw PatchException("TikTok Lite: AndroidManifest.xml missing package attribute.")

            val requested = ttlClonePackageOption.value?.trim().orEmpty()
            val newPkg = if (requested.isNotEmpty()) requested else "$origPkg.x0r"
            if (!TTL_VALID_PKG_REGEX.matches(newPkg)) {
                throw PatchException("TikTok Lite: Invalid clone package name '$newPkg'.")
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

            val label = ttlCustomAppNameOption.value?.trim().orEmpty()
            val app = manifest.getElementsByTagName("application").item(0) as? Element
            if (app != null && label.isNotEmpty()) {
                app.setAttribute("android:label", label)
            }
        }
    }
}
