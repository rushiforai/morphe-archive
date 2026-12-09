// patches/src/main/kotlin/app/zaxor/patches/facebooklite/FacebookLitePatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 9 Non-Root Policy-Clean Patches for Facebook Lite X0R
// GPL-3.0 credits: sonnytf/patches (7aefa49), MorpheApp

package app.zaxor.patches.facebooklite

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.zaxor.patches.facebooklite.shared.FacebookLiteConstants.CATEGORY_ADS
import app.zaxor.patches.facebooklite.shared.FacebookLiteConstants.CATEGORY_SETTINGS
import app.zaxor.patches.facebooklite.shared.FacebookLiteConstants.CATEGORY_SYSTEM
import app.zaxor.patches.facebooklite.shared.FacebookLiteConstants.CATEGORY_UI
import app.zaxor.patches.facebooklite.shared.FacebookLiteConstants.COMPATIBILITY_FACEBOOK_LITE
import app.zaxor.patches.facebooklite.shared.FacebookLiteConstants.CORE_CLASS
import app.zaxor.patches.facebooklite.shared.FacebookLiteConstants.EXTENSION_FILE
import app.zaxor.patches.facebooklite.shared.FacebookLiteConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.facebooklite.shared.FacebookLiteFeatureId
import app.zaxor.patches.shared.attachVerifiedSettingsHubManifest
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Attr
import org.w3c.dom.Element

private val FBL_PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")
private const val FBL_SHELL_CLASS = "Lcom/facebook/lite/ClientApplicationSplittedShell;"

private fun resolveFbLiteAttachBase(): MutableMethod {
    if (classDefByOrNull(FBL_SHELL_CLASS) != null) {
        val mut = mutableClassDefBy(FBL_SHELL_CLASS)
        mut.methods.firstOrNull {
            it.name == "attachBaseContext" && it.parameterTypes.size == 1 && it.parameterTypes[0] == "Landroid/content/Context;"
        }?.let { return it }
    }
    var fallback: String? = null
    classDefForEach { cls ->
        if (fallback == null && cls.superclass == "Landroid/app/Application;" &&
            cls.methods.any { it.name == "attachBaseContext" && it.parameterTypes.size == 1 && it.parameterTypes[0] == "Landroid/content/Context;" }
        ) fallback = cls.type
    }
    val chosen = fallback ?: throw PatchException("Facebook Lite X0R: Could not locate attachBaseContext(Context).")
    return mutableClassDefBy(chosen).methods.first {
        it.name == "attachBaseContext" && it.parameterTypes.size == 1 && it.parameterTypes[0] == "Landroid/content/Context;"
    }
}

/** Zero-scratch synthetic bootstrap safe for ClientApplicationSplittedShell's 31-local attachBaseContext. */
private fun resolveFbLiteBootstrap(): MutableMethod {
    val attach = resolveFbLiteAttachBase()
    val mut = mutableClassDefBy(attach.definingClass)
    mut.methods.firstOrNull { it.name == "zaxor_bootstrap" }?.let { return it }
    val boot = ImmutableMethod(
        mut.type,
        "zaxor_bootstrap",
        listOf(
            ImmutableMethodParameter("Landroid/app/Application;", null, null),
            ImmutableMethodParameter("Landroid/content/Context;", null, null),
        ),
        "V",
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(4),
    ).toMutable().apply {
        addInstructions(
            0,
            """
                invoke-static/range { p0 .. p1 }, $CORE_CLASS->onAttachBaseContext(Landroid/app/Application;Landroid/content/Context;)V
                return-void
            """.trimIndent(),
        )
    }
    mut.methods.add(boot)
    // Always use /range because ClientApplicationSplittedShell.attachBaseContext has 31 locals!
    attach.addInstruction(
        0,
        "invoke-static/range { p0 .. p1 }, ${mut.type}->zaxor_bootstrap(Landroid/app/Application;Landroid/content/Context;)V",
    )
    return mut.methods.first { it.name == "zaxor_bootstrap" }
}

private fun markFbLiteFeatureApplied(featureId: String) {
    val boot = resolveFbLiteBootstrap()
    val escaped = featureId.replace("\\", "\\\\").replace("\"", "\\\"")
    boot.addInstructions(
        0,
        """
            const-string v0, "$escaped"
            invoke-static { v0 }, $CORE_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

// 1. Settings Hub
@Suppress("unused")
val facebookLiteSettingsMenuPatch = patch(
    name = "Facebook Lite X0R Settings Hub",
    description = "Embeds the Aurora X0R v4.0 Control Hub (96 global languages, 9 RTL, 5-mode Theme Studio, Support Center, live toggles & hook diagnostics) with floating X0R pill and zaxor-fblite://settings deep link.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK_LITE)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_FILE)

    execute {
        resolveFbLiteBootstrap()
        document("AndroidManifest.xml").use { doc ->
            attachVerifiedSettingsHubManifest(doc, "zaxor-fblite", SETTINGS_ACTIVITY_CLASS)
        }
    }
}

// 2. Disable In-App Browser
@Suppress("unused")
val facebookLiteDisableInAppBrowserPatch = patch(
    name = "Disable in-app browser",
    description = "Disables BrowserLiteInMainProcessActivity and BrowserLiteProxyActivity in AndroidManifest so links open externally.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK_LITE)
    category(CATEGORY_UI)
    dependsOn(facebookLiteSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markFbLiteFeatureApplied(FacebookLiteFeatureId.DISABLE_INAPP_BROWSER)
        val targets = setOf(
            "com.facebook.browser.lite.BrowserLiteInMainProcessActivity",
            "com.facebook.lite.inappbrowser.common.BrowserLiteProxyActivity",
        )
        document("AndroidManifest.xml").use { doc ->
            val acts = doc.getElementsByTagName("activity")
            for (i in 0 until acts.length) {
                val el = acts.item(i) as Element
                if (el.getAttribute("android:name") in targets) {
                    el.setAttribute("android:enabled", "false")
                }
            }
        }
    }
}

// 4. Use System Font
@Suppress("unused")
val facebookLiteUseSystemFontPatch = patch(
    name = "Use system font",
    description = "Prevents downloaded Optimistic/InstagramSans font overrides so Android's crisp system font renders everywhere.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK_LITE)
    category(CATEGORY_UI)
    dependsOn(facebookLiteSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FacebookLiteFeatureId.USE_SYSTEM_FONT) }
}

// 5. Install Beside Meta Apps
@Suppress("unused")
val facebookLiteMetaCoexistencePatch = patch(
    name = "Install beside Meta apps",
    description = "Namespaces shared Meta signature permissions so patched Facebook Lite installs smoothly beside Facebook, Messenger, and Instagram.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK_LITE)
    category(CATEGORY_SYSTEM)
    dependsOn(facebookLiteSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markFbLiteFeatureApplied(FacebookLiteFeatureId.META_COEXISTENCE)
        document("AndroidManifest.xml").use { doc ->
            val curPkg = doc.documentElement.getAttribute("package").takeUnless { it.isNullOrEmpty() } ?: "com.facebook.lite"
            val sharedPerms = mapOf(
                "com.facebook.permission.prod.FB_APP_COMMUNICATION" to "app.zaxor.$curPkg.permission.FB_APP_COMMUNICATION",
                "com.facebook.receiver.permission.ACCESS" to "app.zaxor.$curPkg.receiver.permission.ACCESS",
            )
            fun rewrite(el: Element) {
                val attrs = el.attributes
                for (i in 0 until attrs.length) {
                    val attr = attrs.item(i) as Attr
                    sharedPerms[attr.value]?.let { attr.value = it }
                }
                val children = el.childNodes
                for (i in 0 until children.length) {
                    val c = children.item(i)
                    if (c is Element) rewrite(c)
                }
            }
            rewrite(doc.documentElement)
        }
    }
}

// 6. Disable Tracking & Telemetry
@Suppress("unused")
val facebookLiteDisableTrackingPatch = patch(
    name = "Disable tracking & telemetry",
    description = "Removes AD_ID and AdServices tracking permissions and disables AppMeasurement receivers.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK_LITE)
    category(CATEGORY_ADS)
    dependsOn(facebookLiteSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markFbLiteFeatureApplied(FacebookLiteFeatureId.DISABLE_TRACKING)
        val perms = setOf(
            "com.google.android.gms.permission.AD_ID",
            "android.permission.ACCESS_ADSERVICES_AD_ID",
            "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
            "android.permission.ACCESS_ADSERVICES_TOPICS",
            "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
        )
        document("AndroidManifest.xml").use { doc ->
            val nodes = doc.getElementsByTagName("uses-permission")
            val drop = mutableListOf<Element>()
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as Element
                if (el.getAttribute("android:name") in perms) drop += el
            }
            drop.forEach { it.parentNode?.removeChild(it) }
        }
    }
}

// 6–7. AMOLED & 120Hz
@Suppress("unused")
val facebookLiteAmoledNightComfortPatch = patch(
    name = "AMOLED bars & OLED Night Dimmer",
    description = "Applies pure black navigation bars and an adjustable warm amber eye-protection overlay (0–65%).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK_LITE)
    category(CATEGORY_UI)
    dependsOn(facebookLiteSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FacebookLiteFeatureId.AMOLED_NIGHT_COMFORT) }
}

@Suppress("unused")
val facebookLiteHighRefreshRatePatch = patch(
    name = "High refresh rate (120Hz)",
    description = "Requests the highest supported display refresh rate mode for silky scrolling.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK_LITE)
    category(CATEGORY_UI)
    dependsOn(facebookLiteSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markFbLiteFeatureApplied(FacebookLiteFeatureId.HIGH_REFRESH_RATE) }
}

// 11. Custom App Name
@Suppress("unused")
val facebookLiteCustomAppNamePatch = patch(
    name = "Custom app name",
    description = "Changes the launcher display name of Facebook Lite.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK_LITE)
    category(CATEGORY_SYSTEM)
    dependsOn(facebookLiteSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val customAppName by stringOption(
        key = "customAppName",
        default = "FB Lite X0R",
        title = "Custom app name",
        description = "Launcher display name (default: FB Lite X0R).",
    )

    execute {
        markFbLiteFeatureApplied(FacebookLiteFeatureId.CUSTOM_APP_NAME)
        val label = customAppName?.trim().takeUnless { it.isNullOrEmpty() } ?: "FB Lite X0R"
        document("AndroidManifest.xml").use { doc ->
            val apps = doc.getElementsByTagName("application")
            if (apps.length > 0) (apps.item(0) as Element).setAttribute("android:label", label)
        }
    }
}

// 12. Change Package Name (Side-by-Side Clone)
@Suppress("unused")
val facebookLiteChangePackageNamePatch = patch(
    name = "Change package name (Side-by-side clone)",
    description = "Installs Facebook Lite X0R alongside official Facebook Lite by rewriting package name, authorities, and Meta coexistence permissions.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK_LITE)
    category(CATEGORY_SYSTEM)
    dependsOn(facebookLiteSettingsMenuPatch, facebookLiteMetaCoexistencePatch)
    extendWith(EXTENSION_FILE)

    val clonePackageName by stringOption(
        key = "clonePackageName",
        default = "com.facebook.lite.x0r",
        title = "Clone package name",
        description = "Unique Android package name for side-by-side install (default: com.facebook.lite.x0r).",
    )

    execute {
        markFbLiteFeatureApplied(FacebookLiteFeatureId.CHANGE_PACKAGE_NAME)
        val target = clonePackageName?.trim().takeUnless { it.isNullOrEmpty() } ?: "com.facebook.lite.x0r"
        if (!FBL_PKG_REGEX.matches(target)) throw PatchException("Invalid clonePackageName: '$target'")
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            val origPkg = manifest.getAttribute("package")
            if (origPkg.isNullOrEmpty() || origPkg == target) return@use
            manifest.setAttribute("package", target)
            for (tag in listOf("application", "activity", "activity-alias", "service", "receiver", "provider")) {
                val list = doc.getElementsByTagName(tag)
                for (i in 0 until list.length) {
                    val el = list.item(i) as Element
                    val n = el.getAttribute("android:name")
                    if (n.startsWith(".")) el.setAttribute("android:name", origPkg + n)
                    val ta = el.getAttribute("android:targetActivity")
                    if (ta.startsWith(".")) el.setAttribute("android:targetActivity", origPkg + ta)
                }
            }
            val suffix = target.substringAfterLast('.')
            fun rewriteAttrs(el: Element) {
                val attrs = el.attributes
                for (i in 0 until attrs.length) {
                    val attr = attrs.item(i) as Attr
                    val name = attr.name
                    val value = attr.value
                    if (name == "android:authorities") {
                        attr.value = value.split(";").joinToString(";") { part ->
                            when {
                                part.contains(origPkg) -> part.replace(origPkg, target)
                                !part.endsWith(".$suffix") -> "$part.$suffix"
                                else -> part
                            }
                        }
                    } else if ((name == "android:name" || name == "android:permission" || name == "android:readPermission" || name == "android:writePermission") &&
                        (value.startsWith("$origPkg.permission.") || value.startsWith("$origPkg.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION") ||
                            value.startsWith("app.zaxor.$origPkg."))
                    ) {
                        attr.value = value.replaceFirst(origPkg, target)
                    }
                }
                val children = el.childNodes
                for (i in 0 until children.length) {
                    val c = children.item(i)
                    if (c is Element) rewriteAttrs(c)
                }
            }
            rewriteAttrs(manifest)
        }
    }
}
