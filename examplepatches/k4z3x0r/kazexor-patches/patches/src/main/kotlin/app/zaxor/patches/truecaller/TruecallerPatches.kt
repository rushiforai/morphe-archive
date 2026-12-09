// patches/src/main/kotlin/app/zaxor/patches/truecaller/TruecallerPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 14 Non-Root Policy-Clean Patches for Truecaller X0R
// GPL-3.0 credits: heval99/Heval-Morphe-Patches (5b5c0b3), MorpheApp

package app.zaxor.patches.truecaller

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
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
import app.zaxor.patches.truecaller.shared.TruecallerConstants.CATEGORY_ADS
import app.zaxor.patches.truecaller.shared.TruecallerConstants.CATEGORY_SETTINGS
import app.zaxor.patches.truecaller.shared.TruecallerConstants.CATEGORY_SYSTEM
import app.zaxor.patches.truecaller.shared.TruecallerConstants.CATEGORY_UI
import app.zaxor.patches.truecaller.shared.TruecallerConstants.COMPATIBILITY_TRUECALLER
import app.zaxor.patches.truecaller.shared.TruecallerConstants.CORE_CLASS
import app.zaxor.patches.truecaller.shared.TruecallerConstants.EXTENSION_FILE
import app.zaxor.patches.truecaller.shared.TruecallerConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.truecaller.shared.TruecallerFeatureId
import app.zaxor.patches.shared.attachVerifiedSettingsHubManifest
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Attr
import org.w3c.dom.Element

private val TC_PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")
private const val TC_INIT_ACTIVITY = "Lcom/truecaller/ui/TruecallerInit;"
private const val TC_CONTACT_UPLOAD_SQL = "data_type = ? AND data_phonebook_id NOT NULL AND data8 = ?"

private fun tcLocalRegs(m: Method): Int {
    val impl = m.implementation ?: return 0
    val paramRegs = m.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } +
        if (AccessFlags.STATIC.isSet(m.accessFlags)) 0 else 1
    return (impl.registerCount - paramRegs).coerceAtLeast(0)
}

private fun resolveTruecallerHostOnCreate(): MutableMethod {
    if (classDefByOrNull(TC_INIT_ACTIVITY) != null) {
        val mut = mutableClassDefBy(TC_INIT_ACTIVITY)
        mut.methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes.size == 1 && it.parameterTypes[0] == "Landroid/os/Bundle;"
        }?.let { return it }
    }
    var fallback: String? = null
    classDefForEach { cls ->
        if (fallback == null && cls.type.contains("Truecaller") &&
            cls.methods.any { it.name == "onCreate" && it.parameterTypes.size == 1 && it.parameterTypes[0] == "Landroid/os/Bundle;" }
        ) fallback = cls.type
    }
    val chosen = fallback ?: throw PatchException("Truecaller X0R: Could not locate TruecallerInit.onCreate().")
    return mutableClassDefBy(chosen).methods.first {
        it.name == "onCreate" && it.parameterTypes.size == 1 && it.parameterTypes[0] == "Landroid/os/Bundle;"
    }
}

private fun resolveTruecallerBootstrap(): MutableMethod {
    val onCreate = resolveTruecallerHostOnCreate()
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

private fun markTruecallerFeatureApplied(featureId: String) {
    val boot = resolveTruecallerBootstrap()
    val escaped = featureId.replace("\\", "\\\\").replace("\"", "\\\"")
    boot.addInstructions(
        0,
        """
            const-string v0, "$escaped"
            invoke-static { v0 }, $CORE_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

internal object TcMasterAdsGateFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("qaForceAds", "adsDisabledUntil"),
)

internal object TcAdAppOpeningFingerprint : Fingerprint(
    definingClass = "Lcom/truecaller/ads/interstitial/AdAppOpeningActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

// 1. Settings Hub + Unified FeatureToggle Resolver Hook
@Suppress("unused")
val truecallerSettingsMenuPatch = patch(
    name = "Truecaller X0R Settings Hub",
    description = "Embeds the Aurora X0R v4.0 Control Hub (96 global languages, 9 RTL, 5-mode Theme Studio, Support Center, live toggles & hook diagnostics) plus Truecaller's zero-R8 FeatureToggle resolver hook.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TRUECALLER)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_FILE)

    execute {
        resolveTruecallerBootstrap()

        // Hook Truecaller FeatureToggle resolvers: (String, FeatureState) -> Z
        val toggleOwners = mutableListOf<String>()
        classDefForEach { cls ->
            val hasResolver = cls.methods.any { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    !AccessFlags.ABSTRACT.isSet(m.accessFlags) &&
                    m.returnType == "Z" &&
                    m.parameterTypes.size == 2 &&
                    m.parameterTypes[0] == "Ljava/lang/String;" &&
                    m.parameterTypes[1] == "Lcom/truecaller/featuretoggles/FeatureState;" &&
                    tcLocalRegs(m) >= 1
            }
            if (hasResolver) toggleOwners += cls.type
        }
        for (clsType in toggleOwners) {
            val mut = mutableClassDefBy(clsType)
            for (m in mut.methods) {
                if (!AccessFlags.STATIC.isSet(m.accessFlags) &&
                    !AccessFlags.ABSTRACT.isSet(m.accessFlags) &&
                    m.returnType == "Z" &&
                    m.parameterTypes.size == 2 &&
                    m.parameterTypes[0] == "Ljava/lang/String;" &&
                    m.parameterTypes[1] == "Lcom/truecaller/featuretoggles/FeatureState;" &&
                    tcLocalRegs(m) >= 1
                ) {
                    val orig = m.getInstruction(0)
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static/range { p1 .. p1 }, $CORE_CLASS->resolveFeatureToggle(Ljava/lang/String;)I
                            move-result v0
                            if-ltz v0, :tc_stock_toggle
                            if-nez v0, :tc_ret_true
                            const/4 v0, 0x0
                            return v0
                            :tc_ret_true
                            const/4 v0, 0x1
                            return v0
                        """.trimIndent(),
                        ExternalLabel("tc_stock_toggle", orig),
                    )
                }
            }
        }

        document("AndroidManifest.xml").use { doc ->
            attachVerifiedSettingsHubManifest(doc, "zaxor-truecaller", SETTINGS_ACTIVITY_CLASS)
        }
    }
}

// 2. Disable Ads
@Suppress("unused")
val truecallerDisableAdsPatch = patch(
    name = "Disable ads",
    description = "Hides banner, native, interstitial, Ads V2, and app-open ads cleanly via zero-R8 bytecode hooks and feature toggles.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TRUECALLER)
    category(CATEGORY_ADS)
    dependsOn(truecallerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTruecallerFeatureApplied(TruecallerFeatureId.DISABLE_ADS)
        TcMasterAdsGateFingerprint.methodOrNull?.let { m ->
            if (tcLocalRegs(m) >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $CORE_CLASS->isDisableAdsActive()Z
                        move-result v0
                        if-eqz v0, :tc_allow_ads
                        const/4 v0, 0x0
                        return v0
                    """.trimIndent(),
                    ExternalLabel("tc_allow_ads", orig),
                )
            }
        }
        TcAdAppOpeningFingerprint.methodOrNull?.let { m ->
            if (tcLocalRegs(m) >= 1) {
                val superCls = classDefByOrNull(m.definingClass)?.superclass ?: "Landroid/app/Activity;"
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $CORE_CLASS->isDisableAdsActive()Z
                        move-result v0
                        if-eqz v0, :tc_allow_app_open_ad
                        invoke-super/range { p0 .. p1 }, $superCls->onCreate(Landroid/os/Bundle;)V
                        invoke-virtual/range { p0 .. p0 }, Landroid/app/Activity;->finish()V
                        return-void
                    """.trimIndent(),
                    ExternalLabel("tc_allow_app_open_ad", orig),
                )
            }
        }
    }
}

// 3. Disable Telemetry (Pure Bytecode)
@Suppress("unused")
val truecallerDisableTelemetryPatch = patch(
    name = "Disable telemetry & analytics",
    description = "Stops AppStartTracker, CleverTap, AppsFlyer, and heartbeat telemetry purely in bytecode without touching Truecaller's resource table.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TRUECALLER)
    category(CATEGORY_ADS)
    dependsOn(truecallerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTruecallerFeatureApplied(TruecallerFeatureId.DISABLE_TELEMETRY)
        fun guardVoid(clsName: String, names: Set<String>) {
            if (classDefByOrNull(clsName) == null) return
            val mut = mutableClassDefBy(clsName)
            for (m in mut.methods) {
                if (m.name in names && m.returnType == "V" && !AccessFlags.ABSTRACT.isSet(m.accessFlags) && tcLocalRegs(m) >= 1) {
                    val orig = m.getInstruction(0)
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $CORE_CLASS->isDisableTelemetryActive()Z
                            move-result v0
                            if-eqz v0, :tc_allow_trk_${m.name}
                            return-void
                        """.trimIndent(),
                        ExternalLabel("tc_allow_trk_${m.name}", orig),
                    )
                }
            }
        }
        guardVoid("Lcom/truecaller/analytics/technical/AppStartTracker;", setOf("enableTracking"))
        guardVoid("Lcom/appsflyer/AppsFlyerLib;", setOf("start"))
        val ctImpls = mutableListOf<String>()
        classDefForEach { cls ->
            if ("Lcom/truecaller/clevertap/CleverTapManager;" in cls.interfaces) ctImpls += cls.type
        }
        ctImpls.forEach { guardVoid(it, setOf("push")) }
    }
}

// 4. Disable Contact Upload
@Suppress("unused")
val truecallerDisableContactUploadPatch = patch(
    name = "Disable contact upload",
    description = "Blocks automatic phonebook contact discovery queries and disables call-assistant number sync.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TRUECALLER)
    category(CATEGORY_ADS)
    dependsOn(truecallerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTruecallerFeatureApplied(TruecallerFeatureId.DISABLE_CONTACT_UPLOAD)
        val hits = mutableListOf<String>()
        classDefForEach { cls ->
            val has = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                        ((insn as ReferenceInstruction).reference as? StringReference)?.string == TC_CONTACT_UPLOAD_SQL
                } == true
            }
            if (has) hits += cls.type
        }
        for (clsType in hits) {
            val mut = mutableClassDefBy(clsType)
            for (m in mut.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices) {
                    val insn = insns[i]
                    if ((insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                        ((insn as ReferenceInstruction).reference as? StringReference)?.string == TC_CONTACT_UPLOAD_SQL
                    ) {
                        val reg = (insn as OneRegisterInstruction).registerA
                        val opName = if (insn.opcode == Opcode.CONST_STRING_JUMBO) "const-string/jumbo" else "const-string"
                        m.replaceInstruction(i, "$opName v$reg, \"$TC_CONTACT_UPLOAD_SQL AND 0\"")
                    }
                }
            }
        }
    }
}

// 5–14. Nags, Updates, Auto-Launch, Privacy Defaults, Tabs, Promos, ACS, Classic Call Log, SMS OTP, AMOLED
@Suppress("unused")
val truecallerDisableNagsPatch = patch(
    name = "Disable nags & surveys",
    description = "Disables default-dialer banners, battery optimization nags, rating cards, and surveys via feature toggles.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TRUECALLER)
    category(CATEGORY_UI)
    dependsOn(truecallerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTruecallerFeatureApplied(TruecallerFeatureId.DISABLE_NAGS) }
}

@Suppress("unused")
val truecallerDisableAutoLaunchPatch = patch(
    name = "Disable passive auto-launch",
    description = "Disables passive background auto-launch feature toggles to save battery.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TRUECALLER)
    category(CATEGORY_ADS)
    dependsOn(truecallerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTruecallerFeatureApplied(TruecallerFeatureId.DISABLE_AUTO_LAUNCH) }
}

@Suppress("unused")
val truecallerPrivacyDefaultsPatch = patch(
    name = "Privacy defaults & hide Who Viewed Me",
    description = "Disables Who Viewed Me and promotional analytics toggles cleanly.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TRUECALLER)
    category(CATEGORY_ADS)
    dependsOn(truecallerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTruecallerFeatureApplied(TruecallerFeatureId.PRIVACY_DEFAULTS) }
}

@Suppress("unused")
val truecallerHideExtraTabsPatch = patch(
    name = "Hide Assistant, Scam Feed & Family clutter",
    description = "Opt-in toggle disabling Assistant, Scam Feed, and Family Protect tabs.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TRUECALLER)
    category(CATEGORY_UI)
    dependsOn(truecallerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTruecallerFeatureApplied(TruecallerFeatureId.HIDE_EXTRA_TABS) }
}

@Suppress("unused")
val truecallerHidePromotionsPatch = patch(
    name = "Hide promotions & subscription offers",
    description = "Hides referral cards and Premium upgrade promotions without unlocking paid tiers.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TRUECALLER)
    category(CATEGORY_ADS)
    dependsOn(truecallerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTruecallerFeatureApplied(TruecallerFeatureId.HIDE_PROMOTIONS) }
}

@Suppress("unused")
val truecallerHideAfterCallPatch = patch(
    name = "Hide after-call screen for contacts",
    description = "Opt-in toggle disabling full-screen after-call overlays for saved phonebook contacts.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TRUECALLER)
    category(CATEGORY_UI)
    dependsOn(truecallerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTruecallerFeatureApplied(TruecallerFeatureId.HIDE_AFTER_CALL) }
}

@Suppress("unused")
val truecallerClassicCallLogPatch = patch(
    name = "Restore classic call log",
    description = "Opt-in toggle restoring the classic call log presentation.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TRUECALLER)
    category(CATEGORY_UI)
    dependsOn(truecallerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTruecallerFeatureApplied(TruecallerFeatureId.CLASSIC_CALL_LOG) }
}

@Suppress("unused")
val truecallerAmoledNightComfortPatch = patch(
    name = "AMOLED bars & OLED Night Dimmer",
    description = "Applies pure black navigation bars and an adjustable warm amber eye-protection overlay (0–65%).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TRUECALLER)
    category(CATEGORY_UI)
    dependsOn(truecallerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTruecallerFeatureApplied(TruecallerFeatureId.AMOLED_NIGHT_COMFORT) }
}

// 15. Custom App Name
@Suppress("unused")
val truecallerCustomAppNamePatch = patch(
    name = "Custom app name",
    description = "Changes the launcher display name of Truecaller.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TRUECALLER)
    category(CATEGORY_SYSTEM)
    dependsOn(truecallerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val customAppName by stringOption(
        key = "customAppName",
        default = "Truecaller X0R",
        title = "Custom app name",
        description = "Launcher display name (default: Truecaller X0R).",
    )

    execute {
        markTruecallerFeatureApplied(TruecallerFeatureId.CUSTOM_APP_NAME)
        val label = customAppName?.trim().takeUnless { it.isNullOrEmpty() } ?: "Truecaller X0R"
        document("AndroidManifest.xml").use { doc ->
            val apps = doc.getElementsByTagName("application")
            if (apps.length > 0) (apps.item(0) as Element).setAttribute("android:label", label)
        }
    }
}

// 16. Change Package Name (Side-by-Side Clone)
@Suppress("unused")
val truecallerChangePackageNamePatch = patch(
    name = "Change package name (Side-by-side clone)",
    description = "Installs Truecaller X0R alongside official Truecaller by rewriting package name, provider authorities, and custom permissions.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TRUECALLER)
    category(CATEGORY_SYSTEM)
    dependsOn(truecallerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val clonePackageName by stringOption(
        key = "clonePackageName",
        default = "com.truecaller.x0r",
        title = "Clone package name",
        description = "Unique Android package name for side-by-side install (default: com.truecaller.x0r).",
    )

    execute {
        markTruecallerFeatureApplied(TruecallerFeatureId.CHANGE_PACKAGE_NAME)
        val target = clonePackageName?.trim().takeUnless { it.isNullOrEmpty() } ?: "com.truecaller.x0r"
        if (!TC_PKG_REGEX.matches(target)) throw PatchException("Invalid clonePackageName: '$target'")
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
