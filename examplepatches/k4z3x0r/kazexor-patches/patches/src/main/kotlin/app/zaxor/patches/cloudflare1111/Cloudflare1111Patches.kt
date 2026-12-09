// patches/src/main/kotlin/app/zaxor/patches/cloudflare1111/Cloudflare1111Patches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 8 Non-Root Policy-Clean Patches for 1.1.1.1 X0R
// GPL-3.0 credits: toidicakhia/morphe-app-patches (f3b88ec), rushiforai/morphe-patches (13b8a3d), MorpheApp
// Policy note: WARP+ subscription spoofing and SSL CertificatePinner bypasses are strictly excluded.

package app.zaxor.patches.cloudflare1111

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
import app.zaxor.patches.cloudflare1111.shared.Cloudflare1111Constants.CATEGORY_PRIVACY
import app.zaxor.patches.cloudflare1111.shared.Cloudflare1111Constants.CATEGORY_SETTINGS
import app.zaxor.patches.cloudflare1111.shared.Cloudflare1111Constants.CATEGORY_SYSTEM
import app.zaxor.patches.cloudflare1111.shared.Cloudflare1111Constants.CATEGORY_UI
import app.zaxor.patches.cloudflare1111.shared.Cloudflare1111Constants.COMPATIBILITY_CLOUDFLARE_1111
import app.zaxor.patches.cloudflare1111.shared.Cloudflare1111Constants.CORE_CLASS
import app.zaxor.patches.cloudflare1111.shared.Cloudflare1111Constants.EXTENSION_FILE
import app.zaxor.patches.cloudflare1111.shared.Cloudflare1111Constants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.cloudflare1111.shared.Cloudflare1111FeatureId
import app.zaxor.patches.shared.attachVerifiedSettingsHubManifest
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Attr
import org.w3c.dom.Element

private val CF_PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

private fun cfLocalRegs(m: Method): Int {
    val impl = m.implementation ?: return 0
    val paramRegs = m.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } +
        if (AccessFlags.STATIC.isSet(m.accessFlags)) 0 else 1
    return (impl.registerCount - paramRegs).coerceAtLeast(0)
}

private fun resolveCfAppOnCreate(): MutableMethod {
    var preferred: String? = null
    var fallback: String? = null
    classDefForEach { cls ->
        val hasOnCreate = cls.methods.any { it.name == "onCreate" && it.parameterTypes.isEmpty() }
        if (!hasOnCreate) return@classDefForEach
        if (preferred == null && cls.type.startsWith("Lcom/cloudflare/") && cls.type.contains("Application")) {
            preferred = cls.type
        } else if (fallback == null && (cls.superclass == "Landroid/app/Application;" || cls.superclass == "Landroidx/multidex/MultiDexApplication;")) {
            fallback = cls.type
        }
    }
    val chosen = preferred ?: fallback ?: throw PatchException("1.1.1.1 X0R: Could not locate Application.onCreate().")
    return mutableClassDefBy(chosen).methods.first { it.name == "onCreate" && it.parameterTypes.isEmpty() }
}

/** Zero-scratch synthetic bootstrap safe for 0-local Application.onCreate(). */
private fun resolveCfBootstrap(): MutableMethod {
    val onCreate = resolveCfAppOnCreate()
    val mut = mutableClassDefBy(onCreate.definingClass)
    mut.methods.firstOrNull { it.name == "zaxor_bootstrap" }?.let { return it }
    val boot = ImmutableMethod(
        mut.type,
        "zaxor_bootstrap",
        listOf(ImmutableMethodParameter("Landroid/app/Application;", null, null)),
        "V",
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(3),
    ).toMutable().apply {
        addInstructions(
            0,
            """
                invoke-static/range { p0 .. p0 }, $CORE_CLASS->onApplicationCreate(Landroid/app/Application;)V
                return-void
            """.trimIndent(),
        )
    }
    mut.methods.add(boot)
    onCreate.addInstruction(
        0,
        "invoke-static/range { p0 .. p0 }, ${mut.type}->zaxor_bootstrap(Landroid/app/Application;)V",
    )
    return mut.methods.first { it.name == "zaxor_bootstrap" }
}

private fun markCfFeatureApplied(featureId: String) {
    val boot = resolveCfBootstrap()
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
val cloudflare1111SettingsMenuPatch = patch(
    name = "1.1.1.1 X0R Settings Hub",
    description = "Embeds the Aurora X0R v4.0 Control Hub (96 global languages, 9 RTL, 5-mode Theme Studio, Support Center, Recents Privacy Curtain & OLED Night Dimmer) with zaxor-1111://settings deep link.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CLOUDFLARE_1111)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_FILE)

    execute {
        resolveCfBootstrap()
        document("AndroidManifest.xml").use { doc ->
            attachVerifiedSettingsHubManifest(doc, "zaxor-1111", SETTINGS_ACTIVITY_CLASS)
        }
    }
}

// 2. Disable Analytics & Telemetry (Two-Layer Zero-R8 AnalyticsService + Firebase Lambda Guard)
@Suppress("unused")
val cloudflare1111DisableAnalyticsPatch = patch(
    name = "Disable analytics & telemetry",
    description = "Two-layer zero-R8 guard stopping AnalyticsService and Firebase measurement callbacks while preserving DNS/WARP functionality and SSL pinning integrity.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CLOUDFLARE_1111)
    category(CATEGORY_PRIVACY)
    dependsOn(cloudflare1111SettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markCfFeatureApplied(Cloudflare1111FeatureId.DISABLE_ANALYTICS)

        // Layer 1: AnalyticsService static helper (AnalyticsService, Bundle) -> void
        val analyticsType = "Lcom/cloudflare/app/domain/analytics/AnalyticsService;"
        if (classDefByOrNull(analyticsType) != null) {
            val mutCls = mutableClassDefBy(analyticsType)
            var idx = 0
            for (m in mutCls.methods) {
                val flags = m.accessFlags
                val params = m.parameterTypes
                if (AccessFlags.PUBLIC.isSet(flags) &&
                    AccessFlags.STATIC.isSet(flags) &&
                    AccessFlags.FINAL.isSet(flags) &&
                    m.returnType == "V" &&
                    params.size == 2 &&
                    params[0] == analyticsType &&
                    params[1] == "Landroid/os/Bundle;" &&
                    cfLocalRegs(m) >= 1
                ) {
                    val orig = m.getInstruction(0)
                    val lbl = "cf_an_l1_${idx++}"
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $CORE_CLASS->isDisableAnalyticsActive()Z
                            move-result v0
                            if-eqz v0, :$lbl
                            return-void
                        """.trimIndent(),
                        ExternalLabel(lbl, orig),
                    )
                }
            }
        }

        // Layer 2: AnalyticsService$* Function1 lambdas calling gms/internal/measurement
        // Strictly require a verified PUBLIC STATIC Lkotlin/Unit; singleton field — skip Layer 2
        // cleanly if R8 obfuscated/inlined kotlin.Unit rather than risking a runtime NoSuchFieldError.
        val unitField = classDefByOrNull("Lkotlin/Unit;")?.fields
            ?.firstOrNull {
                AccessFlags.PUBLIC.isSet(it.accessFlags) &&
                    AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.type == "Lkotlin/Unit;"
            }?.name

        if (unitField != null) {
            val lambdaTargets = mutableListOf<String>()
            classDefForEach { cls ->
                if (cls.type.startsWith("Lcom/cloudflare/app/domain/analytics/AnalyticsService$") &&
                    "Lkotlin/jvm/functions/Function1;" in cls.interfaces
                ) {
                    val hasGmsAndUnit = cls.methods.any { m ->
                        val insns = m.implementation?.instructions
                        m.name == "invoke" &&
                            m.parameterTypes.size == 1 &&
                            m.parameterTypes[0] == "Ljava/lang/Object;" &&
                            m.returnType == "Ljava/lang/Object;" &&
                            insns != null &&
                            insns.any { ins ->
                                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                                ref != null && ref.definingClass.startsWith("Lcom/google/android/gms/internal/measurement/")
                            } &&
                            insns.any { ins ->
                                when (val ref = (ins as? ReferenceInstruction)?.reference) {
                                    is FieldReference -> ref.definingClass == "Lkotlin/Unit;" && ref.type == "Lkotlin/Unit;"
                                    is TypeReference -> ref.type == "Lkotlin/Unit;"
                                    is MethodReference -> ref.returnType == "Lkotlin/Unit;"
                                    else -> false
                                }
                            }
                    }
                    if (hasGmsAndUnit) lambdaTargets += cls.type
                }
            }

            var l2Idx = 0
            for (type in lambdaTargets) {
                val mutCls = mutableClassDefBy(type)
                val m = mutCls.methods.firstOrNull {
                    it.name == "invoke" &&
                        it.parameterTypes.size == 1 &&
                        it.parameterTypes[0] == "Ljava/lang/Object;" &&
                        it.returnType == "Ljava/lang/Object;"
                } ?: continue
                if (cfLocalRegs(m) >= 1) {
                    val orig = m.getInstruction(0)
                    val lbl = "cf_an_l2_${l2Idx++}"
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $CORE_CLASS->isDisableAnalyticsActive()Z
                            move-result v0
                            if-eqz v0, :$lbl
                            sget-object v0, Lkotlin/Unit;->$unitField:Lkotlin/Unit;
                            return-object v0
                        """.trimIndent(),
                        ExternalLabel(lbl, orig),
                    )
                }
            }
        }

        // Manifest hardening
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

            val apps = doc.getElementsByTagName("application")
            if (apps.length > 0) {
                val appEl = apps.item(0) as Element
                val overrides = mapOf(
                    "firebase_analytics_collection_enabled" to "false",
                    "firebase_analytics_collection_deactivated" to "true",
                    "google_analytics_adid_collection_enabled" to "false",
                )
                for ((k, v) in overrides) {
                    var found = false
                    val metas = appEl.getElementsByTagName("meta-data")
                    for (j in 0 until metas.length) {
                        val el = metas.item(j) as Element
                        if (el.getAttribute("android:name") == k) {
                            el.setAttribute("android:value", v)
                            found = true
                        }
                    }
                    if (!found) {
                        appEl.appendChild(doc.createElement("meta-data").apply {
                            setAttribute("android:name", k)
                            setAttribute("android:value", v)
                        })
                    }
                }
            }
        }
    }
}

// 3–6. AMOLED Night Comfort, Recents Privacy Curtain, 120Hz, Keep Awake
@Suppress("unused")
val cloudflare1111AmoledNightComfortPatch = patch(
    name = "AMOLED dark comfort & OLED Night Dimmer",
    description = "Applies pure black navigation bars and an adjustable warm amber eye-protection screen overlay (0–65%).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CLOUDFLARE_1111)
    category(CATEGORY_UI)
    dependsOn(cloudflare1111SettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCfFeatureApplied(Cloudflare1111FeatureId.AMOLED_NIGHT_COMFORT) }
}

@Suppress("unused")
val cloudflare1111PrivacyCurtainPatch = patch(
    name = "Recents privacy curtain (FLAG_SECURE)",
    description = "Hides VPN endpoints, DNS logs, and IP diagnostic details from Android Recents thumbnails. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CLOUDFLARE_1111)
    category(CATEGORY_PRIVACY)
    dependsOn(cloudflare1111SettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCfFeatureApplied(Cloudflare1111FeatureId.PRIVACY_CURTAIN) }
}

@Suppress("unused")
val cloudflare1111HighRefreshRatePatch = patch(
    name = "High refresh rate (120Hz)",
    description = "Requests the highest supported display refresh rate for smooth navigation.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CLOUDFLARE_1111)
    category(CATEGORY_UI)
    dependsOn(cloudflare1111SettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCfFeatureApplied(Cloudflare1111FeatureId.HIGH_REFRESH_RATE) }
}

@Suppress("unused")
val cloudflare1111KeepScreenAwakePatch = patch(
    name = "Keep screen awake",
    description = "Keeps the screen awake while viewing live DNS/WARP connection diagnostics.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CLOUDFLARE_1111)
    category(CATEGORY_UI)
    dependsOn(cloudflare1111SettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCfFeatureApplied(Cloudflare1111FeatureId.KEEP_SCREEN_AWAKE) }
}

// 7. Custom App Name
@Suppress("unused")
val cloudflare1111CustomAppNamePatch = patch(
    name = "Custom app name",
    description = "Changes the launcher display name of 1.1.1.1.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CLOUDFLARE_1111)
    category(CATEGORY_SYSTEM)
    dependsOn(cloudflare1111SettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val customAppName by stringOption(
        key = "customAppName",
        default = "1.1.1.1 X0R",
        title = "Custom app name",
        description = "Launcher display name (default: 1.1.1.1 X0R).",
    )

    execute {
        markCfFeatureApplied(Cloudflare1111FeatureId.CUSTOM_APP_NAME)
        val label = customAppName?.trim().takeUnless { it.isNullOrEmpty() } ?: "1.1.1.1 X0R"
        document("AndroidManifest.xml").use { doc ->
            val apps = doc.getElementsByTagName("application")
            if (apps.length > 0) (apps.item(0) as Element).setAttribute("android:label", label)
        }
    }
}

// 8. Change Package Name (Side-by-Side Clone)
@Suppress("unused")
val cloudflare1111ChangePackageNamePatch = patch(
    name = "Change package name (Side-by-side clone)",
    description = "Installs 1.1.1.1 X0R alongside official 1.1.1.1 by rewriting package name, provider authorities, and custom permissions.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CLOUDFLARE_1111)
    category(CATEGORY_SYSTEM)
    dependsOn(cloudflare1111SettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val clonePackageName by stringOption(
        key = "clonePackageName",
        default = "com.cloudflare.onedotonedotonedotone.x0r",
        title = "Clone package name",
        description = "Unique Android package name for side-by-side install (default: com.cloudflare.onedotonedotonedotone.x0r).",
    )

    execute {
        markCfFeatureApplied(Cloudflare1111FeatureId.CHANGE_PACKAGE_NAME)
        val target = clonePackageName?.trim().takeUnless { it.isNullOrEmpty() } ?: "com.cloudflare.onedotonedotonedotone.x0r"
        if (!CF_PKG_REGEX.matches(target)) throw PatchException("Invalid clonePackageName: '$target'")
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
