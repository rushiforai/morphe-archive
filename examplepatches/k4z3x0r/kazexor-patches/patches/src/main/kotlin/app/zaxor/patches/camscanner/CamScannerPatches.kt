// patches/src/main/kotlin/app/zaxor/patches/camscanner/CamScannerPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 10 Non-Root Policy-Clean Patches for CamScanner X0R
// GPL-3.0 credits: heval99/Heval-Morphe-Patches (5b5c0b3), rushiforai/morphe-patches (13b8a3d), MorpheApp

package app.zaxor.patches.camscanner

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.camscanner.shared.CamScannerConstants.CATEGORY_ADS
import app.zaxor.patches.camscanner.shared.CamScannerConstants.CATEGORY_SETTINGS
import app.zaxor.patches.camscanner.shared.CamScannerConstants.CATEGORY_SYSTEM
import app.zaxor.patches.camscanner.shared.CamScannerConstants.CATEGORY_UI
import app.zaxor.patches.camscanner.shared.CamScannerConstants.COMPATIBILITY_CAMSCANNER
import app.zaxor.patches.camscanner.shared.CamScannerConstants.CORE_CLASS
import app.zaxor.patches.camscanner.shared.CamScannerConstants.EXTENSION_FILE
import app.zaxor.patches.camscanner.shared.CamScannerConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.camscanner.shared.CamScannerFeatureId
import app.zaxor.patches.shared.attachVerifiedSettingsHubManifest
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Attr
import org.w3c.dom.Element

private val CS_PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")
private const val CS_MAIN_ACTIVITY = "Lcom/intsig/camscanner/mainmenu/mainactivity/MainActivity;"

private fun csLocalRegs(m: Method): Int {
    val impl = m.implementation ?: return 0
    val paramRegs = m.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } +
        if (AccessFlags.STATIC.isSet(m.accessFlags)) 0 else 1
    return (impl.registerCount - paramRegs).coerceAtLeast(0)
}

private fun resolveCsActivityOnCreate(): MutableMethod {
    if (classDefByOrNull(CS_MAIN_ACTIVITY) != null) {
        val mut = mutableClassDefBy(CS_MAIN_ACTIVITY)
        mut.methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes.size == 1 && it.parameterTypes[0] == "Landroid/os/Bundle;"
        }?.let { return it }
    }
    var fallback: String? = null
    classDefForEach { cls ->
        if (fallback == null &&
            cls.type.startsWith("Lcom/intsig/camscanner/") &&
            cls.type.endsWith("MainActivity;") &&
            cls.methods.any { it.name == "onCreate" && it.parameterTypes.size == 1 && it.parameterTypes[0] == "Landroid/os/Bundle;" }
        ) {
            fallback = cls.type
        }
    }
    val chosen = fallback ?: throw PatchException("CamScanner X0R: Could not locate MainActivity.onCreate(Bundle).")
    return mutableClassDefBy(chosen).methods.first {
        it.name == "onCreate" && it.parameterTypes.size == 1 && it.parameterTypes[0] == "Landroid/os/Bundle;"
    }
}

/** Zero-scratch synthetic bootstrap safe for any local register count on MainActivity.onCreate. */
private fun resolveCsBootstrap(): MutableMethod {
    val onCreate = resolveCsActivityOnCreate()
    val mut = mutableClassDefBy(onCreate.definingClass)
    mut.methods.firstOrNull { it.name == "zaxor_bootstrap" }?.let { return it }
    val boot = ImmutableMethod(
        mut.type,
        "zaxor_bootstrap",
        listOf(ImmutableMethodParameter("Landroid/app/Activity;", null, null)),
        "V",
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(3),
    ).toMutable().apply {
        addInstructions(
            0,
            """
                invoke-static/range { p0 .. p0 }, $CORE_CLASS->onHostActivityCreate(Landroid/app/Activity;)V
                return-void
            """.trimIndent(),
        )
    }
    mut.methods.add(boot)
    onCreate.addInstruction(
        0,
        "invoke-static/range { p0 .. p0 }, ${mut.type}->zaxor_bootstrap(Landroid/app/Activity;)V",
    )
    return mut.methods.first { it.name == "zaxor_bootstrap" }
}

private fun markCsFeatureApplied(featureId: String) {
    val boot = resolveCsBootstrap()
    val escaped = featureId.replace("\\", "\\\\").replace("\"", "\\\"")
    boot.addInstructions(
        0,
        """
            const-string v0, "$escaped"
            invoke-static { v0 }, $CORE_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

// 1. CamScanner X0R Settings Hub
@Suppress("unused")
val camScannerSettingsMenuPatch = patch(
    name = "CamScanner X0R Settings Hub",
    description = "Embeds the Aurora X0R v4.0 Control Hub (96 global languages, 9 RTL, 5-mode Theme Studio, Support Center, Recents Privacy Curtain & OLED Night Dimmer) with floating X0R pill and zaxor-camscanner://settings deep link.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAMSCANNER)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_FILE)

    execute {
        resolveCsBootstrap()
        document("AndroidManifest.xml").use { doc ->
            attachVerifiedSettingsHubManifest(doc, "zaxor-camscanner", SETTINGS_ACTIVITY_CLASS)
        }
    }
}

// 2. Disable Ads (4 Unobfuscated IntSig Ad Interceptors)
@Suppress("unused")
val camScannerDisableAdsPatch = patch(
    name = "Disable ads",
    description = "Short-circuits AppInterceptor, PositionInterceptor, ItemHolderInterceptor, and SourceInterceptor cleanly without hardcoded R8 method names. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAMSCANNER)
    category(CATEGORY_ADS)
    dependsOn(camScannerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markCsFeatureApplied(CamScannerFeatureId.DISABLE_ADS)
        val interceptors = listOf(
            "Lcom/intsig/advertisement/interfaces/interceptor/AppInterceptor;",
            "Lcom/intsig/advertisement/interfaces/interceptor/PositionInterceptor;",
            "Lcom/intsig/advertisement/interfaces/interceptor/ItemHolderInterceptor;",
            "Lcom/intsig/advertisement/interfaces/interceptor/SourceInterceptor;",
        )
        var counter = 0
        for (clsType in interceptors) {
            if (classDefByOrNull(clsType) == null) continue
            val mutCls = mutableClassDefBy(clsType)
            for (m in mutCls.methods) {
                val params = m.parameterTypes
                if (m.returnType == "Z" &&
                    params.size == 3 &&
                    params[0] == "Landroid/content/Context;" &&
                    params[1] == "Ljava/lang/Object;" &&
                    params[2] == "Ljava/lang/Object;" &&
                    csLocalRegs(m) >= 1
                ) {
                    val orig = m.getInstruction(0)
                    val lbl = "cs_allow_ad_${counter++}"
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $CORE_CLASS->isDisableAdsActive()Z
                            move-result v0
                            if-eqz v0, :$lbl
                            const/4 v0, 0x1
                            return v0
                        """.trimIndent(),
                        ExternalLabel(lbl, orig),
                    )
                }
            }
        }
    }
}

// 3. Disable Telemetry & LogAgent (Crash-Safe #204)
@Suppress("unused")
val camScannerDisableTelemetryPatch = patch(
    name = "Disable telemetry & LogAgent",
    description = "Guards both LogAgent.Init() and LogAgent.record() to block analytics safely without triggering uninitialized-LogAgent main-looper crashes on v7.29+, plus strips AD_ID/AdServices permissions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAMSCANNER)
    category(CATEGORY_ADS)
    dependsOn(camScannerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markCsFeatureApplied(CamScannerFeatureId.DISABLE_TELEMETRY)
        val logAgentType = "Lcom/intsig/logagent/LogAgent;"
        if (classDefByOrNull(logAgentType) != null) {
            val mutCls = mutableClassDefBy(logAgentType)
            var idx = 0
            for (m in mutCls.methods) {
                if (!AccessFlags.STATIC.isSet(m.accessFlags) || csLocalRegs(m) < 1) continue
                if (m.name == "Init" && m.returnType == "I") {
                    val orig = m.getInstruction(0)
                    val lbl = "cs_log_init_${idx++}"
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $CORE_CLASS->isDisableTelemetryActive()Z
                            move-result v0
                            if-eqz v0, :$lbl
                            const/4 v0, 0x0
                            return v0
                        """.trimIndent(),
                        ExternalLabel(lbl, orig),
                    )
                } else if (m.name == "record" && m.returnType == "V") {
                    val orig = m.getInstruction(0)
                    val lbl = "cs_log_rec_${idx++}"
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $CORE_CLASS->isDisableTelemetryActive()Z
                            move-result v0
                            if-eqz v0, :$lbl
                            return-void
                        """.trimIndent(),
                        ExternalLabel(lbl, orig),
                    )
                }
            }
        }

        val dropPerms = setOf(
            "com.google.android.gms.permission.AD_ID",
            "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
            "android.permission.ACCESS_ADSERVICES_AD_ID",
            "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
            "android.permission.ACCESS_ADSERVICES_TOPICS",
            "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
        )
        document("AndroidManifest.xml").use { doc ->
            val perms = doc.getElementsByTagName("uses-permission")
            val drop = mutableListOf<Element>()
            for (i in 0 until perms.length) {
                val el = perms.item(i) as Element
                if (el.getAttribute("android:name") in dropPerms) drop += el
            }
            drop.forEach { it.parentNode?.removeChild(it) }

            for (tag in listOf("receiver", "service")) {
                val nodes = doc.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as Element
                    if (el.getAttribute("android:name").contains("AppMeasurement")) {
                        el.setAttribute("android:enabled", "false")
                    }
                }
            }
        }
    }
}

// 4. Disable Notification Prompts
@Suppress("unused")
val camScannerDisableNotificationsPatch = patch(
    name = "Disable notification prompts",
    description = "Opt-in patch removing POST_NOTIFICATIONS permission to silence promotional reminders.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAMSCANNER)
    category(CATEGORY_ADS)
    dependsOn(camScannerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markCsFeatureApplied(CamScannerFeatureId.DISABLE_NOTIFICATIONS)
        document("AndroidManifest.xml").use { doc ->
            val perms = doc.getElementsByTagName("uses-permission")
            val drop = mutableListOf<Element>()
            for (i in 0 until perms.length) {
                val el = perms.item(i) as Element
                if (el.getAttribute("android:name") == "android.permission.POST_NOTIFICATIONS") drop += el
            }
            drop.forEach { it.parentNode?.removeChild(it) }
        }
    }
}

// 5–8. Recents Privacy Curtain, OLED Night Dimmer, 120Hz, Keep Awake
@Suppress("unused")
val camScannerPrivacyCurtainPatch = patch(
    name = "Recents privacy curtain (FLAG_SECURE)",
    description = "Protects scanned IDs, contracts, and private documents from Android Recents preview thumbnails. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAMSCANNER)
    category(CATEGORY_UI)
    dependsOn(camScannerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCsFeatureApplied(CamScannerFeatureId.PRIVACY_CURTAIN) }
}

@Suppress("unused")
val camScannerOledNightDimmerPatch = patch(
    name = "OLED Night Dimmer",
    description = "Adds an adjustable warm amber eye-protection screen overlay (0–65%) inside the CamScanner X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAMSCANNER)
    category(CATEGORY_UI)
    dependsOn(camScannerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCsFeatureApplied(CamScannerFeatureId.OLED_NIGHT_DIMMER) }
}

@Suppress("unused")
val camScannerHighRefreshRatePatch = patch(
    name = "High refresh rate (120Hz)",
    description = "Requests the highest supported display refresh rate for smooth document browsing.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAMSCANNER)
    category(CATEGORY_UI)
    dependsOn(camScannerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCsFeatureApplied(CamScannerFeatureId.HIGH_REFRESH_RATE) }
}

@Suppress("unused")
val camScannerKeepScreenAwakePatch = patch(
    name = "Keep screen awake while scanning",
    description = "Keeps the screen awake during multi-page scanning sessions. Toggleable live in the X0R Hub.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAMSCANNER)
    category(CATEGORY_UI)
    dependsOn(camScannerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCsFeatureApplied(CamScannerFeatureId.KEEP_SCREEN_AWAKE) }
}

// 9. Custom App Name
@Suppress("unused")
val camScannerCustomAppNamePatch = patch(
    name = "Custom app name",
    description = "Changes the launcher display name of CamScanner.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAMSCANNER)
    category(CATEGORY_SYSTEM)
    dependsOn(camScannerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val customAppName by stringOption(
        key = "customAppName",
        default = "CamScanner X0R",
        title = "Custom app name",
        description = "Launcher display name (default: CamScanner X0R).",
    )

    execute {
        markCsFeatureApplied(CamScannerFeatureId.CUSTOM_APP_NAME)
        val label = customAppName?.trim().takeUnless { it.isNullOrEmpty() } ?: "CamScanner X0R"
        document("AndroidManifest.xml").use { doc ->
            val apps = doc.getElementsByTagName("application")
            if (apps.length > 0) (apps.item(0) as Element).setAttribute("android:label", label)
        }
    }
}

// 10. Change Package Name (Side-by-Side Clone)
@Suppress("unused")
val camScannerChangePackageNamePatch = patch(
    name = "Change package name (Side-by-side clone)",
    description = "Installs CamScanner X0R alongside official CamScanner by rewriting package name, provider authorities, and custom permissions.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAMSCANNER)
    category(CATEGORY_SYSTEM)
    dependsOn(camScannerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val clonePackageName by stringOption(
        key = "clonePackageName",
        default = "com.intsig.camscanner.x0r",
        title = "Clone package name",
        description = "Unique Android package name for side-by-side install (default: com.intsig.camscanner.x0r).",
    )

    execute {
        markCsFeatureApplied(CamScannerFeatureId.CHANGE_PACKAGE_NAME)
        val target = clonePackageName?.trim().takeUnless { it.isNullOrEmpty() } ?: "com.intsig.camscanner.x0r"
        if (!CS_PKG_REGEX.matches(target)) throw PatchException("Invalid clonePackageName: '$target'")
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
                        (value.startsWith("$origPkg.permission.") || value.startsWith("$origPkg.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"))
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
