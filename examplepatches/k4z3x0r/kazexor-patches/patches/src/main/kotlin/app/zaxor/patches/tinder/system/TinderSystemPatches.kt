// patches/src/main/kotlin/app/zaxor/patches/tinder/system/TinderSystemPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 13 Interface, Stability & System patches (Zero root, Zero hidden-API bypass)

package app.zaxor.patches.tinder.system

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.tinder.settings.tinderSettingsMenuPatch
import app.zaxor.patches.tinder.shared.TinderConstants.CATEGORY_SYSTEM
import app.zaxor.patches.tinder.shared.TinderConstants.COMPATIBILITY_TINDER
import app.zaxor.patches.tinder.shared.TinderConstants.EXTENSION_FILE
import app.zaxor.patches.tinder.shared.TinderConstants.EXTENSION_PREFIX
import app.zaxor.patches.tinder.shared.TinderConstants.HOOKS_CLASS
import app.zaxor.patches.tinder.shared.TinderConstants.PACKAGE_NAME
import app.zaxor.patches.tinder.shared.TinderConstants.PRIVACY_BRIDGE_CLASS
import app.zaxor.patches.tinder.shared.TinderConstants.SIGNATURE_CLASS
import app.zaxor.patches.tinder.shared.TinderConstants.TINDER_SIGNATURE_SHA1
import app.zaxor.patches.tinder.shared.TinderFeatureId
import app.zaxor.patches.tinder.shared.applyTinderDefault
import app.zaxor.patches.tinder.shared.containsMethodCall
import app.zaxor.patches.tinder.shared.containsString
import app.zaxor.patches.tinder.shared.findTinderClasses
import app.zaxor.patches.tinder.shared.getTinderOriginalVersionCode
import app.zaxor.patches.tinder.shared.isTinderSubtypeOf
import app.zaxor.patches.tinder.shared.markTinderFeatureApplied
import app.zaxor.patches.tinder.shared.resolveKotlinUnitField
import app.zaxor.patches.tinder.shared.resolveTinderApplicationOnCreate
import app.zaxor.patches.tinder.shared.setTinderOriginalVersionCode
import app.zaxor.patches.tinder.shared.tinderEl
import app.zaxor.patches.tinder.shared.tinderFieldRef
import app.zaxor.patches.tinder.shared.tinderLocalRegisterCount
import app.zaxor.patches.tinder.shared.tinderMethodRef
import app.zaxor.patches.tinder.shared.tinderStringRef
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import org.w3c.dom.Attr
import org.w3c.dom.Element

private const val PACKAGE_INFO_DESC = "Landroid/content/pm/PackageInfo;"
private const val PACKAGE_MANAGER_DESC = "Landroid/content/pm/PackageManager;"
private const val SIGNING_INFO_DESC = "Landroid/content/pm/SigningInfo;"
private const val DEFAULT_CLONE_PKG = "com.tinder.x0r"
private const val DEFAULT_APP_LABEL = "Tinder X0R"
private const val GMS_PKG = "com.google.android.gms"
private const val C2DM_PREFIX = "com.google.android.c2dm"
private const val GSF_CONTENT = "content://com.google.android.gsf."
private const val GMS_CONTENT = "content://com.google.android.gms."
private val PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")
private val GMS_COMPONENT_TAGS = setOf("activity", "activity-alias", "service", "receiver", "provider")
private val RESERVED_GMS_VENDOR_PREFIXES = listOf("com.google", "android", "com.android", "com.tinder")
private val GMS_PROVIDER_AND_PERM_PREFIXES = listOf(
    "com.google.android.gms.chimera",
    "com.google.android.gms.phenotype",
    "com.google.android.gms.fonts",
    "com.google.android.gms.auth_account",
    "com.google.android.gms.auth.accounts",
    "com.google.android.gms.clearcut.public",
    "com.google.android.gms.permission.",
    "com.google.android.gms.auth.api.phone.",
)

private fun isValidGmscoreVendor(raw: String?): Boolean {
    val v = raw?.trim().orEmpty()
    if (v.isEmpty() || !PKG_REGEX.matches(v)) return false
    val low = v.lowercase()
    return RESERVED_GMS_VENDOR_PREFIXES.none { low == it || low.startsWith("$it.") }
}

private fun escapeTinderSmaliString(raw: String): String {
    val sb = StringBuilder(raw.length + 8)
    for (ch in raw) {
        when (ch) {
            '\\' -> sb.append("\\\\")
            '"' -> sb.append("\\\"")
            '\n' -> sb.append("\\n")
            '\r' -> sb.append("\\r")
            '\t' -> sb.append("\\t")
            else -> sb.append(ch)
        }
    }
    return sb.toString()
}

private fun rewriteTinderGmsString(s: String, vendor: String): String? = when {
    s == GMS_PKG -> "$vendor.android.gms"
    s.startsWith("$C2DM_PREFIX.") -> "$vendor.android.c2dm." + s.removePrefix("$C2DM_PREFIX.")
    s.startsWith(GSF_CONTENT) -> "content://$vendor.android.gsf." + s.removePrefix(GSF_CONTENT)
    s.startsWith(GMS_CONTENT) -> "content://$vendor.android.gms." + s.removePrefix(GMS_CONTENT)
    s == "com.google.android.providers.gsf.permission.READ_GSERVICES" ->
        "$vendor.android.providers.gsf.permission.READ_GSERVICES"
    s == "com.google.iid.TOKEN_REQUEST" ->
        "$vendor.iid.TOKEN_REQUEST"
    GMS_PROVIDER_AND_PERM_PREFIXES.any { s.startsWith(it) } ->
        "$vendor.android.gms." + s.removePrefix("$GMS_PKG.")
    else -> null
}

private fun sysInvokeArgs(insn: Instruction): String? = when (insn) {
    is FiveRegisterInstruction -> {
        val regs = listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG)
            .take(insn.registerCount)
        "{ ${regs.joinToString(", ") { "v$it" }} }"
    }
    is RegisterRangeInstruction -> {
        val start = insn.startRegister
        val end = start + insn.registerCount - 1
        "{ v$start .. v$end }"
    }
    else -> null
}

// ---------------------------------------------------------------------------
// 1. Fix Google Ads WebView Preconnect Startup Crash (WaggBR parity + dynamic anchor + live toggle)
// ---------------------------------------------------------------------------
@Suppress("unused")
val fixWebViewPreconnectPatch = patch(
    name = "Fix Google Ads WebView preconnect crash",
    description = "Prevents startup IllegalStateException inside Google Mobile Ads SDK WebView Profile.preconnect.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SYSTEM)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.FIX_WEBVIEW_PRECONNECT)

        val targetType = findTinderClasses { cls ->
            cls.methods.any { m ->
                m.name == "invokeSuspend" &&
                    m.containsString("gads:webview_preconnect_domain_list") &&
                    m.containsMethodCall(name = "preconnect")
            }
        }.singleOrNull()
            ?: throw PatchException("Tinder: Could not uniquely locate Google Ads WebView preconnect coroutine.")

        val mutCls = mutableClassDefBy(targetType)
        val invokeSuspend = mutCls.methods.single {
            it.name == "invokeSuspend" && it.containsString("gads:webview_preconnect_domain_list")
        }
        if (invokeSuspend.tinderLocalRegisterCount() < 1) {
            throw PatchException("Tinder: $targetType->invokeSuspend lacks local register.")
        }
        val unitField = resolveKotlinUnitField()
        val orig = invokeSuspend.getInstruction(0)
        invokeSuspend.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $HOOKS_CLASS->shouldFixWebViewPreconnect()Z
                move-result v0
                if-eqz v0, :tinder_x0r_allow_preconnect
                sget-object v0, Lkotlin/Unit;->$unitField:Lkotlin/Unit;
                return-object v0
            """.trimIndent(),
            ExternalLabel("tinder_x0r_allow_preconnect", orig),
        )
    }
}

// ---------------------------------------------------------------------------
// 2. Spoof Signature (Fix Push Notifications / FCM on Non-Root Re-Signed APK — Pure Bytecode!)
// ---------------------------------------------------------------------------
@Suppress("unused")
val spoofSignaturePatch = patch(
    name = "Spoof signature (Fix push notifications)",
    description = "Answers Tinder's verified official signing certificate on in-app own-package PackageInfo & SigningInfo reads so Firebase Cloud Messaging push notifications work on non-root builds without hidden API hacks.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SYSTEM)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.SPOOF_SIGNATURE)

        val supportedGetPkgInfoParams = setOf(
            listOf("Ljava/lang/String;", "I"),
            listOf("Ljava/lang/String;", "Landroid/content/pm/PackageManager\$PackageInfoFlags;"),
            listOf("Landroid/content/pm/VersionedPackage;", "I"),
            listOf("Landroid/content/pm/VersionedPackage;", "Landroid/content/pm/PackageManager\$PackageInfoFlags;"),
        )

        val targetClasses = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hit = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    if (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
                        val r = insn.tinderMethodRef()
                        (r?.definingClass == PACKAGE_MANAGER_DESC && r.name == "getPackageInfo" &&
                            r.returnType == PACKAGE_INFO_DESC &&
                            r.parameterTypes.map(CharSequence::toString) in supportedGetPkgInfoParams) ||
                            (r?.definingClass == SIGNING_INFO_DESC &&
                                (r.name == "getApkContentsSigners" || r.name == "getSigningCertificateHistory") &&
                                r.returnType == "[Landroid/content/pm/Signature;")
                    } else {
                        false
                    }
                } == true
            }
            if (hit) targetClasses += cls.type
        }

        var hookedSites = 0
        for (clsType in targetClasses) {
            val mutCls = mutableClassDefBy(clsType)
            for (m in mutCls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices.reversed()) {
                    val insn = insns[i]
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                    val r = insn.tinderMethodRef() ?: continue

                    if (r.definingClass == PACKAGE_MANAGER_DESC && r.name == "getPackageInfo" &&
                        r.returnType == PACKAGE_INFO_DESC
                    ) {
                        val params = r.parameterTypes.map(CharSequence::toString)
                        if (params !in supportedGetPkgInfoParams) continue
                        val staticSig = "$SIGNATURE_CLASS->getPackageInfo($PACKAGE_MANAGER_DESC${params.joinToString("")})$PACKAGE_INFO_DESC"
                        // Pure in-place call-site replacement (0 added instructions, 0 try/catch register-merge risk!).
                        when (insn) {
                            is FiveRegisterInstruction -> {
                                m.replaceInstruction(
                                    i,
                                    "invoke-static { v${insn.registerC}, v${insn.registerD}, v${insn.registerE} }, $staticSig",
                                )
                                hookedSites++
                            }
                            is RegisterRangeInstruction -> {
                                val start = insn.startRegister
                                val end = start + insn.registerCount - 1
                                m.replaceInstruction(
                                    i,
                                    "invoke-static/range { v$start .. v$end }, $staticSig",
                                )
                                hookedSites++
                            }
                        }
                    } else if (r.definingClass == SIGNING_INFO_DESC &&
                        (r.name == "getApkContentsSigners" || r.name == "getSigningCertificateHistory") &&
                        r.returnType == "[Landroid/content/pm/Signature;"
                    ) {
                        when (insn) {
                            is FiveRegisterInstruction -> {
                                m.replaceInstruction(
                                    i,
                                    "invoke-static { v${insn.registerC} }, $SIGNATURE_CLASS->${r.name}($SIGNING_INFO_DESC)[Landroid/content/pm/Signature;",
                                )
                                hookedSites++
                            }
                            is RegisterRangeInstruction -> {
                                val start = insn.startRegister
                                m.replaceInstruction(
                                    i,
                                    "invoke-static/range { v$start .. v$start }, $SIGNATURE_CLASS->${r.name}($SIGNING_INFO_DESC)[Landroid/content/pm/Signature;",
                                )
                                hookedSites++
                            }
                        }
                    }
                }
            }
        }
        if (hookedSites == 0) {
            throw PatchException("Tinder: Could not locate any PackageInfo / SigningInfo signature query sites.")
        }
    }
}

// ---------------------------------------------------------------------------
// 2b. GmsCore / MicroG-RE Support (Google Sign-In & FCM Push on Non-Root Builds — Issue #21)
// ---------------------------------------------------------------------------
private val tinderGmscoreVendorOption = stringOption(
    key = "gmsCoreVendorGroupId",
    default = "app.revanced",
    values = mapOf(
        "ReVanced GmsCore / MicroG-RE (Default)" to "app.revanced",
        "microG Services" to "com.mgoogle",
    ),
    title = "GmsCore vendor group ID",
    description = "Package prefix of your installed MicroG-RE / ReVanced GmsCore provider (default app.revanced).",
    required = true,
) { isValidGmscoreVendor(it) }

@Suppress("unused")
val tinderGmsCoreSupportPatch = patch(
    name = "GmsCore support (Google Login & Push)",
    description = "Redirects Google Play Services, Google Sign-In, Android 14+ CredentialManager, and C2DM push to MicroG-RE / ReVanced GmsCore so Continue with Google works on non-root re-signed Tinder builds (Issue #21). [Opt-in]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SYSTEM)
    dependsOn(tinderSettingsMenuPatch, spoofSignaturePatch)
    extendWith(EXTENSION_FILE)
    tinderGmscoreVendorOption()

    execute {
        markTinderFeatureApplied(TinderFeatureId.GMSCORE_SUPPORT)
        val vendor = tinderGmscoreVendorOption.value?.trim().orEmpty().ifEmpty { "app.revanced" }
        if (!isValidGmscoreVendor(vendor)) {
            throw PatchException("Tinder: Invalid or reserved GmsCore vendor group ID '$vendor'.")
        }
        val gmsPkg = "$vendor.android.gms"
        val escapedVendor = escapeTinderSmaliString(vendor)

        val onCreate = resolveTinderApplicationOnCreate()
        if (onCreate.tinderLocalRegisterCount() < 1) {
            throw PatchException("Tinder: Application.onCreate lacks local register for GmsCore vendor setup.")
        }
        onCreate.addInstructions(
            0,
            """
                const-string/jumbo v0, "$escapedVendor"
                invoke-static { v0 }, $SIGNATURE_CLASS->setGmscoreVendor(Ljava/lang/String;)V
                const/4 v0, 0x1
                invoke-static { v0 }, $SIGNATURE_CLASS->setGmscoreBundled(Z)V
            """.trimIndent(),
        )

        // 1) Manifest rewrites + <queries> + MicroG spoofed signature metadata
        var manifestRewrites = 0
        document("AndroidManifest.xml").use { doc ->
            val elements = doc.getElementsByTagName("*")
            for (i in 0 until elements.length) {
                val el = elements.item(i) as? Element ?: continue
                val tag = el.tagName
                val attrs = el.attributes
                for (j in 0 until attrs.length) {
                    val attr = attrs.item(j) as? Attr ?: continue
                    if (attr.name == "android:name" && tag in GMS_COMPONENT_TAGS) continue
                    if (tag == "meta-data" && attr.value == "com.google.android.gms.car.application") continue
                    val replaced = rewriteTinderGmsString(attr.value, vendor)
                    if (replaced != null) {
                        attr.value = replaced
                        manifestRewrites++
                    }
                }
            }
            val root = doc.documentElement
                ?: throw PatchException("Tinder: AndroidManifest.xml missing root element.")
            val queries = root.getElementsByTagName("queries").item(0) as? Element
                ?: (root.appendChild(doc.createElement("queries")) as Element)
            val queryPkgs = queries.getElementsByTagName("package")
            val hasGmsQuery = (0 until queryPkgs.length).any {
                (queryPkgs.item(it) as? Element)?.getAttribute("android:name") == gmsPkg
            }
            if (!hasGmsQuery) {
                queries.appendChild(doc.tinderEl("package", "android:name" to gmsPkg))
            }

            val app = root.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Tinder: AndroidManifest.xml missing <application>.")
            val metaPairs = listOf(
                "$gmsPkg.SPOOFED_PACKAGE_NAME" to PACKAGE_NAME,
                "$gmsPkg.SPOOFED_PACKAGE_SIGNATURE" to TINDER_SIGNATURE_SHA1,
            )
            val existingMetas = app.getElementsByTagName("meta-data")
            for ((k, v) in metaPairs) {
                var updated = false
                for (i in 0 until existingMetas.length) {
                    val m = existingMetas.item(i) as? Element ?: continue
                    if (m.getAttribute("android:name") == k) {
                        m.setAttribute("android:value", v)
                        updated = true
                        break
                    }
                }
                if (!updated) {
                    app.appendChild(doc.tinderEl("meta-data", "android:name" to k, "android:value" to v))
                }
            }
        }

        // 2) Structural DEX scan for Play Services availability, Android 14+ CredentialManager, and GMS strings
        var gmsAvailTarget: Pair<String, String>? = null
        val credTargets = LinkedHashSet<Pair<String, String>>()
        val stringClasses = LinkedHashSet<String>()

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX) || cls.type.startsWith("Lapp/zaxor/aurora/")) return@classDefForEach
            val hasCredField = cls.instanceFields.any { it.type == "Landroid/credentials/CredentialManager;" }
            var hasGmsStr = false

            for (m in cls.methods) {
                val impl = m.implementation ?: continue
                val insns = impl.instructions
                var hasMetadataReader = false
                var hasGmsLiteral = false
                for (ins in insns) {
                    val s = ins.tinderStringRef() ?: continue
                    if (s == "MetadataValueReader") hasMetadataReader = true
                    if (s == GMS_PKG) hasGmsLiteral = true
                    if (!hasGmsStr && rewriteTinderGmsString(s, vendor) != null) {
                        hasGmsStr = true
                    }
                }
                val methodKey = "${m.name}(${m.parameterTypes.joinToString("")})${m.returnType}"
                if (gmsAvailTarget == null &&
                    m.returnType == "I" &&
                    m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", "I") &&
                    hasMetadataReader &&
                    hasGmsLiteral
                ) {
                    gmsAvailTarget = cls.type to methodKey
                }
                if (hasCredField && m.name == "isAvailableOnDevice" && m.parameterTypes.isEmpty() && m.returnType == "Z") {
                    credTargets += cls.type to methodKey
                }
            }
            if (hasGmsStr) stringClasses += cls.type
        }

        var hooked = 0
        gmsAvailTarget?.let { (clsType, methodKey) ->
            val m = mutableClassDefBy(clsType).methods.first {
                "${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == methodKey
            }
            val code = m.implementation!!.instructions.toList()
            for (retIdx in code.indices.filter { code[it].opcode == Opcode.RETURN }.sortedDescending()) {
                val resReg = (code[retIdx] as OneRegisterInstruction).registerA
                m.replaceInstruction(
                    retIdx,
                    "invoke-static/range { v$resReg .. v$resReg }, $SIGNATURE_CLASS->gmsAvailability(I)I",
                )
                m.addInstructions(
                    retIdx + 1,
                    """
                        move-result v$resReg
                        return v$resReg
                    """.trimIndent(),
                )
                hooked++
            }
        }

        for ((clsType, methodKey) in credTargets) {
            val m = mutableClassDefBy(clsType).methods.first {
                "${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == methodKey
            }
            val code = m.implementation!!.instructions.toList()
            for (retIdx in code.indices.filter { code[it].opcode == Opcode.RETURN }.sortedDescending()) {
                val r = (code[retIdx] as OneRegisterInstruction).registerA
                m.replaceInstruction(
                    retIdx,
                    "invoke-static/range { v$r .. v$r }, $SIGNATURE_CLASS->shouldBypassPlatformCredentialManager(Z)Z",
                )
                m.addInstructions(
                    retIdx + 1,
                    """
                        move-result v$r
                        return v$r
                    """.trimIndent(),
                )
                hooked++
            }
        }

        var dexRewrites = 0
        for (clsType in stringClasses) {
            val mutCls = mutableClassDefBy(clsType)
            for (m in mutCls.methods) {
                val code = m.implementation?.instructions?.toList() ?: continue
                for (i in code.indices) {
                    val ins = code[i]
                    if (ins.opcode != Opcode.CONST_STRING && ins.opcode != Opcode.CONST_STRING_JUMBO) continue
                    val str = ins.tinderStringRef() ?: continue
                    val replaced = rewriteTinderGmsString(str, vendor) ?: continue
                    val reg = (ins as OneRegisterInstruction).registerA
                    m.replaceInstruction(i, "const-string/jumbo v$reg, \"${escapeTinderSmaliString(replaced)}\"")
                    dexRewrites++
                }
            }
        }

        if (dexRewrites == 0 || (manifestRewrites == 0 && hooked == 0)) {
            throw PatchException("Tinder gmsCoreSupport: Incomplete match (manifest=$manifestRewrites, dex=$dexRewrites, hooks=$hooked)")
        }
    }
}

// ---------------------------------------------------------------------------
// 3–6. Window & Surface Studio Patches (Floating X0R Pill, AMOLED, OLED Night Dimmer, 120Hz)
// ---------------------------------------------------------------------------
@Suppress("unused")
val floatingSettingsPillPatch = patch(
    name = "Floating X0R quick-access pill",
    description = "Shows a draggable Obsidian-Flame 'X0R' quick-access pill inside MainActivity with persisted coordinates (zero overlay permission).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SYSTEM)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.FLOATING_SETTINGS_PILL)
    }
}

@Suppress("unused")
val amoledThemePatch = patch(
    name = "AMOLED pure black theme",
    description = "Applies pure #000000 OLED window, status bar, and navigation bar backgrounds across Tinder when dark mode is enabled.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SYSTEM)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.AMOLED_THEME)
    }
}

@Suppress("unused")
val screenComfortDimmerPatch = patch(
    name = "Screen comfort & OLED night dimmer",
    description = "Adds an adjustable (0-65%) warm-amber or pure dim touch-passthrough screen filter across Tinder activities and dialogs.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SYSTEM)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.SCREEN_COMFORT_DIMMER)
    }
}

@Suppress("unused")
val highRefreshRatePatch = patch(
    name = "120Hz high refresh rate",
    description = "Requests the highest supported display refresh rate mode (90Hz/120Hz/144Hz) on every Tinder Activity window.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SYSTEM)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.HIGH_REFRESH_RATE)
    }
}

// ---------------------------------------------------------------------------
// 7. Disable Haptic Feedback (Zero-scratch call-site wrappers for View & Vibrator)
// ---------------------------------------------------------------------------
@Suppress("unused")
val disableHapticsPatch = patch(
    name = "Disable haptic feedback",
    description = "Suppresses View haptic feedback and Vibrator pulses during Tinder swipes and UI interactions. Toggleable live in Tinder X0R.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SYSTEM)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.DISABLE_HAPTICS)

        val targetClasses = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hit = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@any false
                    val r = insn.tinderMethodRef() ?: return@any false
                    (r.name == "performHapticFeedback" && r.returnType == "Z" && isTinderSubtypeOf(r.definingClass, "Landroid/view/View;")) ||
                        (r.name == "vibrate" && r.returnType == "V" && isTinderSubtypeOf(r.definingClass, "Landroid/os/Vibrator;"))
                } == true
            }
            if (hit) targetClasses += cls.type
        }

        var replaced = 0
        for (clsType in targetClasses) {
            val mutCls = mutableClassDefBy(clsType)
            for (m in mutCls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices.reversed()) {
                    val insn = insns[i]
                    // Strictly exclude INVOKE_SUPER to prevent infinite virtual recursion when View subclasses override performHapticFeedback!
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                    val r = insn.tinderMethodRef() ?: continue
                    val args = sysInvokeArgs(insn) ?: continue
                    val isRange = insn is RegisterRangeInstruction
                    val params = r.parameterTypes.map(CharSequence::toString)
                    val call = when {
                        r.name == "performHapticFeedback" && r.returnType == "Z" && isTinderSubtypeOf(r.definingClass, "Landroid/view/View;") && params == listOf("I") ->
                            if (isRange) {
                                "invoke-static/range $args, $PRIVACY_BRIDGE_CLASS->performHapticFeedback(Landroid/view/View;I)Z"
                            } else {
                                "invoke-static $args, $PRIVACY_BRIDGE_CLASS->performHapticFeedback(Landroid/view/View;I)Z"
                            }
                        r.name == "performHapticFeedback" && r.returnType == "Z" && isTinderSubtypeOf(r.definingClass, "Landroid/view/View;") && params == listOf("I", "I") ->
                            if (isRange) {
                                "invoke-static/range $args, $PRIVACY_BRIDGE_CLASS->performHapticFeedback(Landroid/view/View;II)Z"
                            } else {
                                "invoke-static $args, $PRIVACY_BRIDGE_CLASS->performHapticFeedback(Landroid/view/View;II)Z"
                            }
                        r.name == "vibrate" && r.returnType == "V" && isTinderSubtypeOf(r.definingClass, "Landroid/os/Vibrator;") && params == listOf("J") ->
                            if (isRange) {
                                "invoke-static/range $args, $PRIVACY_BRIDGE_CLASS->vibrate(Landroid/os/Vibrator;J)V"
                            } else {
                                "invoke-static $args, $PRIVACY_BRIDGE_CLASS->vibrate(Landroid/os/Vibrator;J)V"
                            }
                        r.name == "vibrate" && r.returnType == "V" && isTinderSubtypeOf(r.definingClass, "Landroid/os/Vibrator;") && params == listOf("[J", "I") ->
                            if (isRange) {
                                "invoke-static/range $args, $PRIVACY_BRIDGE_CLASS->vibrate(Landroid/os/Vibrator;[JI)V"
                            } else {
                                "invoke-static $args, $PRIVACY_BRIDGE_CLASS->vibrate(Landroid/os/Vibrator;[JI)V"
                            }
                        r.name == "vibrate" && r.returnType == "V" && isTinderSubtypeOf(r.definingClass, "Landroid/os/Vibrator;") && params == listOf("Landroid/os/VibrationEffect;") ->
                            if (isRange) {
                                "invoke-static/range $args, $PRIVACY_BRIDGE_CLASS->vibrate(Landroid/os/Vibrator;Landroid/os/VibrationEffect;)V"
                            } else {
                                "invoke-static $args, $PRIVACY_BRIDGE_CLASS->vibrate(Landroid/os/Vibrator;Landroid/os/VibrationEffect;)V"
                            }
                        r.name == "vibrate" && r.returnType == "V" && isTinderSubtypeOf(r.definingClass, "Landroid/os/Vibrator;") &&
                            params == listOf("Landroid/os/VibrationEffect;", "Landroid/media/AudioAttributes;") ->
                            if (isRange) {
                                "invoke-static/range $args, $PRIVACY_BRIDGE_CLASS->vibrate(Landroid/os/Vibrator;Landroid/os/VibrationEffect;Landroid/media/AudioAttributes;)V"
                            } else {
                                "invoke-static $args, $PRIVACY_BRIDGE_CLASS->vibrate(Landroid/os/Vibrator;Landroid/os/VibrationEffect;Landroid/media/AudioAttributes;)V"
                            }
                        else -> null
                    }
                    if (call != null) {
                        m.replaceInstruction(i, call)
                        replaced++
                    }
                }
            }
        }
        if (replaced == 0) {
            throw PatchException("Tinder: Could not locate View.performHapticFeedback or Vibrator.vibrate call sites.")
        }
    }
}

// ---------------------------------------------------------------------------
// 8 & 9. Keep Screen On + Global Crash Handler & Redacted Logs
// ---------------------------------------------------------------------------
@Suppress("unused")
val keepScreenOnPatch = patch(
    name = "Keep screen on",
    description = "Keeps the screen awake while browsing Tinder profiles and chats using per-window tracked FLAG_KEEP_SCREEN_ON.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SYSTEM)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.KEEP_SCREEN_ON)
    }
}

@Suppress("unused")
val orientationLockPatch = patch(
    name = "Screen orientation lock",
    description = "Locks Tinder windows to Portrait, Sensor Portrait, or Full Sensor with reversible restoration when disabled.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SYSTEM)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.ORIENTATION_LOCK)
    }
}

@Suppress("unused")
val crashHandlerLogsPatch = patch(
    name = "Global crash handler & redacted logs",
    description = "Installs CrashGuard UncaughtExceptionHandler capturing secret-redacted crash traces and enabling Safe Mode after repeated startup crashes.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SYSTEM)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.CRASH_HANDLER_LOGS)
    }
}

// ---------------------------------------------------------------------------
// 9b–9d. Login Compatibility Guide (Issue #21), Headphone Auto-Pause & Thermal Governor
// ---------------------------------------------------------------------------
@Suppress("unused")
val loginCompatibilityHelperPatch = patch(
    name = "Login compatibility helper (Phone / Email OTP)",
    description = "Adds a non-blocking Auth screen Login Guide & live diagnostics modal explaining reliable Phone/Email OTP sign-in on non-root re-signed builds while strictly preserving Google OAuth and Play Integrity.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SYSTEM)
    dependsOn(tinderSettingsMenuPatch, spoofSignaturePatch, fixWebViewPreconnectPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.LOGIN_COMPATIBILITY_HELPER)
    }
}

@Suppress("unused")
val headphoneAutopausePatch = patch(
    name = "Headphone disconnect auto-pause",
    description = "Listens for ACTION_AUDIO_BECOMING_NOISY (API 33+ RECEIVER_NOT_EXPORTED) and pauses profile videos/audio when headphones disconnect.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SYSTEM)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.HEADPHONE_AUTOPAUSE)
    }
}

@Suppress("unused")
val thermalBatteryGovernorPatch = patch(
    name = "Thermal & low-battery refresh governor",
    description = "Automatically steps down 120Hz display negotiation to system default when the device reaches moderate thermal status (API 29+) or battery drops below 15% unplugged.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SYSTEM)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.THERMAL_BATTERY_GOVERNOR)
    }
}

// ---------------------------------------------------------------------------
// 10. Custom Launcher App Name (Opt-In OFF)
// ---------------------------------------------------------------------------
private val tinderCustomAppNameOption = stringOption(
    key = "appName",
    default = DEFAULT_APP_LABEL,
    values = mapOf("Tinder X0R (Default)" to DEFAULT_APP_LABEL),
    title = "Launcher app name",
    description = "Custom display label shown in Android launcher.",
    required = true,
) { !it.isNullOrBlank() && it.length <= 40 }

@Suppress("unused")
val customTinderAppNamePatch = patch(
    name = "Custom launcher app name",
    description = "Renames Tinder's launcher display label (e.g. 'Tinder X0R').",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SYSTEM)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    tinderCustomAppNameOption()

    execute {
        markTinderFeatureApplied(TinderFeatureId.CUSTOM_APP_NAME)
        val label = tinderCustomAppNameOption.value?.trim().orEmpty()
        if (label.isEmpty()) throw PatchException("Tinder: Custom app name must not be blank.")

        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Tinder: AndroidManifest.xml missing <application>.")
            val oldLabel = application.getAttribute("android:label")
            application.setAttribute("android:label", label)
            if (oldLabel.isNotEmpty()) {
                for (tag in listOf("activity", "activity-alias")) {
                    val nodes = application.getElementsByTagName(tag)
                    for (i in 0 until nodes.length) {
                        val el = nodes.item(i) as? Element ?: continue
                        if (el.getAttribute("android:label") == oldLabel) {
                            el.setAttribute("android:label", label)
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 11. Change Package Name — Side-by-Side Install (Opt-In OFF, runs in finalize)
// ---------------------------------------------------------------------------
private val tinderClonePkgOption = stringOption(
    key = "packageName",
    default = DEFAULT_CLONE_PKG,
    values = mapOf("Tinder X0R (Default)" to DEFAULT_CLONE_PKG),
    title = "Package name",
    description = "Target Android package ID so Tinder X0R installs cleanly side-by-side next to stock Tinder.",
    required = true,
) {
    it != null && PKG_REGEX.matches(it) &&
        !it.startsWith("android.") &&
        !it.startsWith("com.android.") &&
        !it.startsWith("com.google.android.")
}

private val tinderCloneAppNameOption = stringOption(
    key = "appName",
    default = DEFAULT_APP_LABEL,
    values = mapOf("Tinder X0R (Default)" to DEFAULT_APP_LABEL),
    title = "App name",
    description = "Launcher display label for the side-by-side Tinder clone.",
    required = true,
) { !it.isNullOrBlank() && it.length <= 40 }

@Suppress("unused")
val tinderChangePackageNamePatch = patch(
    name = "Change package name (Side-by-side install)",
    description = "Renames Tinder's package ID, custom permissions (e.g. MAPS_RECEIVE), and ContentProvider authorities (e.g. FileProvider) so Tinder X0R coexists cleanly alongside stock Tinder.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SYSTEM)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    tinderClonePkgOption()
    tinderCloneAppNameOption()

    execute {
        markTinderFeatureApplied(TinderFeatureId.CHANGE_PACKAGE_NAME)
    }

    finalize {
        val newPkg = tinderClonePkgOption.value?.trim().orEmpty()
        val appName = tinderCloneAppNameOption.value?.trim().orEmpty()
        if (!PKG_REGEX.matches(newPkg)) {
            throw PatchException("Tinder: Invalid package name '$newPkg'.")
        }

        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
                ?: throw PatchException("Tinder: AndroidManifest.xml missing <manifest> root.")
            val oldPkg = root.getAttribute("package")
            if (oldPkg.isBlank() || oldPkg == newPkg) {
                throw PatchException("Tinder: New package name must differ from '$oldPkg'.")
            }

            fun renamed(value: String): String = when {
                value == oldPkg -> newPkg
                value.startsWith("$oldPkg.") -> newPkg + value.removePrefix(oldPkg)
                else -> value
            }

            fun renamedAuthority(raw: String): String {
                val value = raw.trim()
                return when {
                    value.isEmpty() -> value
                    value == oldPkg || value.startsWith("$oldPkg.") -> renamed(value)
                    else -> "$newPkg.$value"
                }
            }

            fun expandRelativeClass(value: String): String = when {
                value.isEmpty() -> value
                value.startsWith(".") -> oldPkg + value
                !value.contains('.') -> "$oldPkg.$value"
                else -> value
            }

            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Tinder: AndroidManifest.xml missing <application>.")

            // 0. Expand relative class names before changing package.
            for (tag in listOf("application", "activity", "activity-alias", "service", "receiver", "provider")) {
                val nodes = manifest.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as? Element ?: continue
                    val clsName = el.getAttribute("android:name")
                    if (clsName.isNotEmpty() && (clsName.startsWith(".") || !clsName.contains('.'))) {
                        el.setAttribute("android:name", expandRelativeClass(clsName))
                    }
                    if (tag == "activity-alias") {
                        val tgt = el.getAttribute("android:targetActivity")
                        if (tgt.isNotEmpty() && (tgt.startsWith(".") || !tgt.contains('.'))) {
                            el.setAttribute("android:targetActivity", expandRelativeClass(tgt))
                        }
                    }
                }
            }

            root.setAttribute("package", newPkg)

            // 1. Collect & rename all app-declared custom permissions, permission-groups, and permission-trees.
            val declaredPerms = mutableSetOf<String>()
            for (tag in listOf("permission", "permission-group", "permission-tree")) {
                val permNodes = manifest.getElementsByTagName(tag)
                for (i in 0 until permNodes.length) {
                    val pName = (permNodes.item(i) as? Element)?.getAttribute("android:name").orEmpty()
                    if (pName.isNotEmpty() && !pName.startsWith("android.permission.")) {
                        declaredPerms += pName
                    }
                }
            }

            // 2. Rename all ContentProvider authorities to prevent INSTALL_FAILED_CONFLICTING_PROVIDER.
            val authorityStrings = mutableSetOf<String>()
            val providers = application.getElementsByTagName("provider")
            for (i in 0 until providers.length) {
                val provider = providers.item(i) as? Element ?: continue
                val authorities = provider.getAttribute("android:authorities")
                when {
                    authorities.isEmpty() -> Unit
                    authorities.startsWith("@string/") -> authorityStrings += authorities.removePrefix("@string/")
                    else -> provider.setAttribute(
                        "android:authorities",
                        authorities.split(';').joinToString(";") { renamedAuthority(it) },
                    )
                }
            }

            if (authorityStrings.isNotEmpty()) {
                document("res/values/strings.xml").use { strings ->
                    val stringNodes = strings.getElementsByTagName("string")
                    for (i in 0 until stringNodes.length) {
                        val el = stringNodes.item(i) as? Element ?: continue
                        if (el.getAttribute("name") in authorityStrings) {
                            el.textContent = el.textContent.split(';').joinToString(";") { renamedAuthority(it) }
                        }
                    }
                }
            }

            val permAttrs = listOf(
                "android:name",
                "android:permission",
                "android:permissionGroup",
                "android:readPermission",
                "android:writePermission",
            )
            val allEls = manifest.getElementsByTagName("*")
            for (i in 0 until allEls.length) {
                val el = allEls.item(i) as? Element ?: continue
                for (attr in permAttrs) {
                    val v = el.getAttribute(attr)
                    if (v in declaredPerms || (el.tagName == "uses-permission" && attr == "android:name" && v.startsWith("$oldPkg."))) {
                        el.setAttribute(attr, renamedAuthority(v))
                    }
                }
                val affinity = el.getAttribute("android:taskAffinity")
                if (affinity == oldPkg || affinity.startsWith("$oldPkg.")) {
                    el.setAttribute("android:taskAffinity", renamed(affinity))
                }
            }

            // 3. Apply clone launcher label if not already customized.
            if (appName.isNotEmpty()) {
                val oldLabel = application.getAttribute("android:label")
                if (oldLabel.isEmpty() || oldLabel.startsWith("@string/") || oldLabel == "Tinder") {
                    application.setAttribute("android:label", appName)
                    if (oldLabel.isNotEmpty()) {
                        for (tag in listOf("activity", "activity-alias")) {
                            val comps = application.getElementsByTagName(tag)
                            for (i in 0 until comps.length) {
                                val comp = comps.item(i) as? Element ?: continue
                                if (comp.getAttribute("android:label") == oldLabel) {
                                    comp.setAttribute("android:label", appName)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 12. Disable Play Store Auto-Updates (Opt-In OFF — Int.MAX_VALUE + real PackageInfo restoration)
// ---------------------------------------------------------------------------
@Suppress("unused")
val tinderDisablePlayAutoUpdatesPatch = patch(
    name = "Disable Play Store auto-updates",
    description = "Sets manifest versionCode to Int.MAX_VALUE so Google Play never overwrites patched Tinder, while restoring the real versionCode on in-app PackageInfo queries.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_SYSTEM)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.DISABLE_PLAY_AUTO_UPDATES)
        val originalVc = document("AndroidManifest.xml").use { manifest ->
            val raw = manifest.documentElement?.getAttribute("android:versionCode").orEmpty()
            raw.toIntOrNull()
                ?: throw PatchException("Tinder: Invalid android:versionCode '$raw' in AndroidManifest.xml.")
        }
        setTinderOriginalVersionCode(originalVc)
        applyTinderDefault("tinder_real_version_code", originalVc.toString())
    }

    finalize {
        val originalVersionCode = getTinderOriginalVersionCode()
        if (originalVersionCode <= 0) {
            throw PatchException("Tinder: Original versionCode was not captured.")
        }

        document("AndroidManifest.xml").use { manifest ->
            manifest.documentElement.setAttribute("android:versionCode", Int.MAX_VALUE.toString())
        }

        val targetTypes = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hasHit = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    when (insn.opcode) {
                        Opcode.IGET -> {
                            val f = insn.tinderFieldRef()
                            f?.definingClass == PACKAGE_INFO_DESC && f.name == "versionCode" && f.type == "I"
                        }
                        Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE -> {
                            val r = insn.tinderMethodRef()
                            r?.definingClass == PACKAGE_INFO_DESC && r.name == "getLongVersionCode" &&
                                r.parameterTypes.isEmpty() && r.returnType == "J"
                        }
                        else -> false
                    }
                } == true
            }
            if (hasHit) targetTypes += cls.type
        }

        for (type in targetTypes) {
            val cls = mutableClassDefBy(type)
            for (m in cls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (idx in insns.indices.reversed()) {
                    val insn = insns[idx]
                    if (insn.opcode == Opcode.IGET) {
                        val f = insn.tinderFieldRef() ?: continue
                        if (f.definingClass == PACKAGE_INFO_DESC && f.name == "versionCode" && f.type == "I") {
                            val two = insn as? TwoRegisterInstruction ?: continue
                            if (two.registerA <= 255) {
                                // dexlib2 MutableMethodImplementation semantics:
                                // addInstruction(idx + 1, ...) inserts an UNLABELED MethodLocation before idx + 1 (keeping any
                                // try_end/branch labels on the shifted original idx + 1 instruction), and replaceInstruction(idx, ...)
                                // preserves any try_start/branch labels directly on idx (avoiding empty startAddr==endAddr try blocks!).
                                m.addInstruction(idx + 1, "move-result v${two.registerA}")
                                m.replaceInstruction(
                                    idx,
                                    "invoke-static/range { v${two.registerB} .. v${two.registerB} }, $SIGNATURE_CLASS->getSpoofedVersionCode($PACKAGE_INFO_DESC)I",
                                )
                            }
                        }
                    } else if (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
                        val r = insn.tinderMethodRef() ?: continue
                        if (r.definingClass == PACKAGE_INFO_DESC && r.name == "getLongVersionCode" &&
                            r.parameterTypes.isEmpty() && r.returnType == "J" &&
                            insns.getOrNull(idx + 1)?.opcode == Opcode.MOVE_RESULT_WIDE
                        ) {
                            val objReg = when (insn) {
                                is FiveRegisterInstruction -> insn.registerC
                                is RegisterRangeInstruction -> insn.startRegister
                                else -> continue
                            }
                            m.replaceInstruction(
                                idx,
                                "invoke-static/range { v$objReg .. v$objReg }, $SIGNATURE_CLASS->getSpoofedLongVersionCode($PACKAGE_INFO_DESC)J",
                            )
                        }
                    }
                }
            }
        }
    }
}
