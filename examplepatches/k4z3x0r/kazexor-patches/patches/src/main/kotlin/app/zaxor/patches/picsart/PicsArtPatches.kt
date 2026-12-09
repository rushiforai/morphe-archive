// patches/src/main/kotlin/app/zaxor/patches/picsart/PicsArtPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 8 Non-Root Policy-Clean Patches for PicsArt X0R
// GPL-3.0 credits: WaggBR/Wagg13Patch_Morphe (e5dd64e), rushiforai/morphe-patches (13b8a3d), MorpheApp
// Policy note: Premium/Gold unlock, Watermark removal, and SignatureCheckInit anti-tamper bypass are strictly excluded.

package app.zaxor.patches.picsart

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.picsart.shared.PicsArtConstants.CATEGORY_ADS
import app.zaxor.patches.picsart.shared.PicsArtConstants.CATEGORY_SETTINGS
import app.zaxor.patches.picsart.shared.PicsArtConstants.CATEGORY_SYSTEM
import app.zaxor.patches.picsart.shared.PicsArtConstants.CATEGORY_UI
import app.zaxor.patches.picsart.shared.PicsArtConstants.COMPATIBILITY_PICSART
import app.zaxor.patches.picsart.shared.PicsArtConstants.CORE_CLASS
import app.zaxor.patches.picsart.shared.PicsArtConstants.EXTENSION_FILE
import app.zaxor.patches.picsart.shared.PicsArtConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.picsart.shared.PicsArtFeatureId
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

private val PA_PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

private fun paLocalRegs(m: Method): Int {
    val impl = m.implementation ?: return 0
    val paramRegs = m.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } +
        if (AccessFlags.STATIC.isSet(m.accessFlags)) 0 else 1
    return (impl.registerCount - paramRegs).coerceAtLeast(0)
}

private fun resolvePicsArtAppOnCreate(): MutableMethod {
    var preferred: String? = null
    var fallback: String? = null
    classDefForEach { cls ->
        val hasOnCreate = cls.methods.any { it.name == "onCreate" && it.parameterTypes.isEmpty() }
        if (!hasOnCreate) return@classDefForEach
        if (preferred == null && cls.type.contains("PicsArt") && cls.type.contains("Application")) {
            preferred = cls.type
        } else if (fallback == null && (cls.superclass == "Landroid/app/Application;" || cls.superclass == "Landroidx/multidex/MultiDexApplication;")) {
            fallback = cls.type
        }
    }
    val chosen = preferred ?: fallback ?: throw PatchException("PicsArt X0R: Could not locate Application.onCreate().")
    return mutableClassDefBy(chosen).methods.first { it.name == "onCreate" && it.parameterTypes.isEmpty() }
}

/** Zero-scratch synthetic bootstrap safe for 0-local Application.onCreate(). */
private fun resolvePicsArtBootstrap(): MutableMethod {
    val onCreate = resolvePicsArtAppOnCreate()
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

private fun markPicsArtFeatureApplied(featureId: String) {
    val boot = resolvePicsArtBootstrap()
    val escaped = featureId.replace("\\", "\\\\").replace("\"", "\\\"")
    boot.addInstructions(
        0,
        """
            const-string v0, "$escaped"
            invoke-static { v0 }, $CORE_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

internal object PicsArtAdsDisabledFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("ad_remover_enabled", "ads_force_disabled"),
)

// 1. Settings Hub
@Suppress("unused")
val picsArtSettingsMenuPatch = patch(
    name = "PicsArt X0R Settings Hub",
    description = "Embeds the Aurora X0R v4.0 Control Hub (96 global languages, 9 RTL, 5-mode Theme Studio, Support Center, OLED Night Dimmer & hook diagnostics) with zaxor-picsart://settings deep link.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PICSART)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_FILE)

    execute {
        resolvePicsArtBootstrap()
        document("AndroidManifest.xml").use { doc ->
            attachVerifiedSettingsHubManifest(doc, "zaxor-picsart", SETTINGS_ACTIVITY_CLASS)
        }
    }
}

// 2. Remove Ads (Zero-R8 Fingerprint)
@Suppress("unused")
val picsArtRemoveAdsPatch = patch(
    name = "Remove ads",
    description = "Enables PicsArt's internal ad-disabled check cleanly via zero-R8 string matching. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PICSART)
    category(CATEGORY_ADS)
    dependsOn(picsArtSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPicsArtFeatureApplied(PicsArtFeatureId.REMOVE_ADS)
        PicsArtAdsDisabledFingerprint.methodOrNull?.let { m ->
            if (paLocalRegs(m) >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $CORE_CLASS->isRemoveAdsActive()Z
                        move-result v0
                        if-eqz v0, :pa_allow_ads
                        const/4 v0, 0x1
                        return v0
                    """.trimIndent(),
                    ExternalLabel("pa_allow_ads", orig),
                )
            }
        }
    }
}

// 3. Hide Try PRO Button (Zero-R8 Structural Coroutine Match)
@Suppress("unused")
val picsArtHideTryProBadgePatch = patch(
    name = "Hide Try PRO button",
    description = "Hides the promotional Try PRO upsell badge in the editor toolbar cleanly (does not unlock paid tiers or bypass watermarks). Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PICSART)
    category(CATEGORY_UI)
    dependsOn(picsArtSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPicsArtFeatureApplied(PicsArtFeatureId.HIDE_TRY_PRO_BADGE)
        val targets = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.contains("ResolveCorrectSubsBadgeUseCase") && !cls.type.contains("$")) {
                targets += cls.type
            }
        }
        var idx = 0
        for (type in targets) {
            val mutCls = mutableClassDefBy(type)
            for (m in mutCls.methods) {
                val params = m.parameterTypes
                val referencesBoolean = m.implementation?.instructions?.any { ins ->
                    when (val ref = (ins as? ReferenceInstruction)?.reference) {
                        is TypeReference -> ref.type == "Ljava/lang/Boolean;"
                        is FieldReference -> ref.definingClass == "Ljava/lang/Boolean;" || ref.type == "Ljava/lang/Boolean;"
                        is MethodReference -> ref.definingClass == "Ljava/lang/Boolean;" || ref.returnType == "Ljava/lang/Boolean;"
                        else -> false
                    }
                } == true
                if (m.returnType == "Ljava/lang/Object;" &&
                    params.size == 2 &&
                    params[0] == "Ljava/lang/String;" &&
                    params[1].contains("Continuation") &&
                    referencesBoolean &&
                    paLocalRegs(m) >= 1
                ) {
                    val orig = m.getInstruction(0)
                    val lbl = "pa_show_pro_${idx++}"
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $CORE_CLASS->isHideTryProActive()Z
                            move-result v0
                            if-eqz v0, :$lbl
                            sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                            return-object v0
                        """.trimIndent(),
                        ExternalLabel(lbl, orig),
                    )
                }
            }
        }
    }
}

// 4. Disable Tracking & Telemetry
@Suppress("unused")
val picsArtDisableTrackingPatch = patch(
    name = "Disable tracking & telemetry",
    description = "Removes AD_ID and AdServices tracking permissions, disables AppMeasurement receivers/services, and opts out of Firebase analytics.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PICSART)
    category(CATEGORY_ADS)
    dependsOn(picsArtSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPicsArtFeatureApplied(PicsArtFeatureId.DISABLE_TRACKING)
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

// 5–6. OLED Night Dimmer & 120Hz Keep Awake
@Suppress("unused")
val picsArtOledNightDimmerPatch = patch(
    name = "OLED Night Dimmer",
    description = "Adds an adjustable warm amber eye-protection overlay (0–65%) inside the PicsArt X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PICSART)
    category(CATEGORY_UI)
    dependsOn(picsArtSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markPicsArtFeatureApplied(PicsArtFeatureId.OLED_NIGHT_DIMMER) }
}

@Suppress("unused")
val picsArtHighRefreshAwakePatch = patch(
    name = "High refresh rate (120Hz) & Keep awake",
    description = "Requests the highest supported display refresh rate and keeps the screen awake while editing.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PICSART)
    category(CATEGORY_UI)
    dependsOn(picsArtSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markPicsArtFeatureApplied(PicsArtFeatureId.HIGH_REFRESH_AWAKE) }
}

// 7. Custom App Name
@Suppress("unused")
val picsArtCustomAppNamePatch = patch(
    name = "Custom app name",
    description = "Changes the launcher display name of PicsArt.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PICSART)
    category(CATEGORY_SYSTEM)
    dependsOn(picsArtSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val customAppName by stringOption(
        key = "customAppName",
        default = "PicsArt X0R",
        title = "Custom app name",
        description = "Launcher display name (default: PicsArt X0R).",
    )

    execute {
        markPicsArtFeatureApplied(PicsArtFeatureId.CUSTOM_APP_NAME)
        val label = customAppName?.trim().takeUnless { it.isNullOrEmpty() } ?: "PicsArt X0R"
        document("AndroidManifest.xml").use { doc ->
            val apps = doc.getElementsByTagName("application")
            if (apps.length > 0) (apps.item(0) as Element).setAttribute("android:label", label)
        }
    }
}

// 8. Change Package Name (Side-by-Side Clone)
@Suppress("unused")
val picsArtChangePackageNamePatch = patch(
    name = "Change package name (Side-by-side clone)",
    description = "Installs PicsArt X0R alongside official PicsArt by rewriting package name, provider authorities, and custom permissions.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PICSART)
    category(CATEGORY_SYSTEM)
    dependsOn(picsArtSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val clonePackageName by stringOption(
        key = "clonePackageName",
        default = "com.picsart.studio.x0r",
        title = "Clone package name",
        description = "Unique Android package name for side-by-side install (default: com.picsart.studio.x0r).",
    )

    execute {
        markPicsArtFeatureApplied(PicsArtFeatureId.CHANGE_PACKAGE_NAME)
        val target = clonePackageName?.trim().takeUnless { it.isNullOrEmpty() } ?: "com.picsart.studio.x0r"
        if (!PA_PKG_REGEX.matches(target)) throw PatchException("Invalid clonePackageName: '$target'")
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
