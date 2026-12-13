/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/photos/shared/PhotosPatchKernel.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room KazeXor DEX guard DSL, manifest privacy engine, dynamic AMOLED color classifier & MicroG router

package app.zaxor.patches.photos.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_PREFIX
import app.zaxor.patches.photos.shared.PhotosConstants.HOOKS_CLASS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.util.Locale

internal enum class GuardOutcome {
    RETURN_FALSE,
    RETURN_TRUE,
    RETURN_VOID,
    RETURN_NULL,
}

/**
 * Clean-room KazeXor declarative DEX & resource transformation kernel for Google Photos X0R.
 */
internal object PhotosPatchKernel {

    /**
     * Prepends a zero-allocation runtime feature predicate check at instruction 0 of [method].
     * When `$HOOKS_CLASS->$predicateMethod()Z` evaluates to true, short-circuits with [outcome].
     */
    fun prependFeatureGuard(
        method: MutableMethod,
        predicateMethod: String,
        outcome: GuardOutcome,
        labelTag: String,
    ): Boolean {
        if (method.photosLocalRegisterCount() < 1) return false
        val origEntry = method.getInstruction(0)
        val shortCircuit = when (outcome) {
            GuardOutcome.RETURN_FALSE -> "const/4 v0, 0x0\nreturn v0"
            GuardOutcome.RETURN_TRUE -> "const/4 v0, 0x1\nreturn v0"
            GuardOutcome.RETURN_VOID -> "return-void"
            GuardOutcome.RETURN_NULL -> "const/4 v0, 0x0\nreturn-object v0"
        }
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $HOOKS_CLASS->$predicateMethod()Z
                move-result v0
                if-eqz v0, :$labelTag
                $shortCircuit
            """.trimIndent(),
            ExternalLabel(labelTag, origEntry),
        )
        return true
    }

    /**
     * Prepends a runtime guard that short-circuits by returning a static field object when enabled.
     */
    fun prependStaticFieldGuard(
        method: MutableMethod,
        predicateMethod: String,
        fieldOwner: String,
        fieldName: String,
        fieldType: String,
        labelTag: String,
    ): Boolean {
        if (method.photosLocalRegisterCount() < 1) return false
        val origEntry = method.getInstruction(0)
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $HOOKS_CLASS->$predicateMethod()Z
                move-result v0
                if-eqz v0, :$labelTag
                sget-object v0, $fieldOwner->$fieldName:$fieldType
                return-object v0
            """.trimIndent(),
            ExternalLabel(labelTag, origEntry),
        )
        return true
    }

    /**
     * Rewrites matching `const-string` / `const-string/jumbo` instructions across all non-extension
     * DEX classes using [mapper], returning the total number of rewritten instructions.
     */
    fun rewriteDexStringLiterals(
        skipMethod: (com.android.tools.smali.dexlib2.iface.Method) -> Boolean = { false },
        mapper: (String) -> String?,
    ): Int {
        val candidateTypes = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hasMatch = cls.methods.any { m ->
                !skipMethod(m) &&
                    m.implementation?.instructions?.any { insn ->
                        (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                            insn.photosStringRef()?.let(mapper) != null
                    } == true
            }
            if (hasMatch) candidateTypes += cls.type
        }
        var count = 0
        for (clsType in candidateTypes) {
            val mutCls = mutableClassDefBy(clsType)
            for (mutMethod in mutCls.methods) {
                if (skipMethod(mutMethod)) continue
                val insns = mutMethod.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices) {
                    val insn = insns[i]
                    if (insn.opcode != Opcode.CONST_STRING && insn.opcode != Opcode.CONST_STRING_JUMBO) continue
                    val orig = insn.photosStringRef() ?: continue
                    val mapped = mapper(orig) ?: continue
                    val reg = (insn as OneRegisterInstruction).registerA
                    val op = if (insn.opcode == Opcode.CONST_STRING) "const-string" else "const-string/jumbo"
                    mutMethod.replaceInstruction(i, "$op v$reg, \"${escapeSmaliLiteral(mapped)}\"")
                    count++
                }
            }
        }
        return count
    }

    fun escapeSmaliLiteral(raw: String): String = buildString(raw.length + 8) {
        for (ch in raw) {
            when (ch) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                else -> append(ch)
            }
        }
    }

    // ---- Zero-Scratch Call-Site & Static-Field DEX Instrumentation ----

    /** Internal KazeXor namespaces excluded from host-app identity/capability rewriting so diagnostics report real hardware. */
    val KAZEXOR_INTERNAL_PREFIXES: List<String> = listOf(
        "Lapp/zaxor/extension/",
        "Lapp/zaxor/aurora/",
    )

    /**
     * Media codec, video playback, CameraX, and WorkManager namespaces excluded from `android.os.Build`
     * spoofing so 4K/60fps HDR hardware decoders/encoders and background upload scheduling always see
     * the real device SoC instead of 2016 Pixel XL (marlin) legacy codec quirk workarounds.
     */
    val MEDIA_AND_RUNTIME_SAFE_PREFIXES: List<String> = listOf(
        "Landroidx/media3/",
        "Lcom/google/android/exoplayer2/",
        "Landroidx/camera/",
        "Landroidx/work/",
    )

    fun isInternalKazeXorClass(typeDesc: String): Boolean =
        KAZEXOR_INTERNAL_PREFIXES.any { typeDesc.startsWith(it) }

    fun isBuildSpoofExcludedClass(typeDesc: String): Boolean =
        isInternalKazeXorClass(typeDesc) || MEDIA_AND_RUNTIME_SAFE_PREFIXES.any { typeDesc.startsWith(it) }

    data class VirtualCallRedirect(
        val superClass: String,
        val methodName: String,
        val parameterTypes: List<String>,
        val returnType: String,
        val staticBridge: String,
    )

    private fun formatInvokeRegisters(insn: Instruction): String? = when (insn) {
        is FiveRegisterInstruction -> {
            val regs = listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG)
                .take(insn.registerCount)
            "{ ${regs.joinToString(", ") { "v$it" }} }"
        }
        is RegisterRangeInstruction -> {
            val start = insn.startRegister
            "{ v$start .. v${start + insn.registerCount - 1} }"
        }
        else -> null
    }

    /**
     * Rewrites matching `invoke-virtual` / `invoke-virtual/range` call sites in-place to static
     * bridge invocations across all non-KazeXor classes in a single DEX pass (0 extra instructions,
     * 0 scratch registers, preserving `invoke-super` to avoid wrapper recursion).
     */
    fun redirectVirtualCallsToStatic(rules: List<VirtualCallRedirect>): Int {
        if (rules.isEmpty()) return 0
        val rulesByName = rules.groupBy { it.methodName }
        val candidateTypes = mutableListOf<String>()

        classDefForEach { cls ->
            if (isInternalKazeXorClass(cls.type)) return@classDefForEach
            val hasHit = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@any false
                    val ref = insn.photosMethodRef() ?: return@any false
                    val candidates = rulesByName[ref.name] ?: return@any false
                    candidates.any { rule ->
                        ref.returnType == rule.returnType &&
                            ref.parameterTypes.map(CharSequence::toString) == rule.parameterTypes &&
                            isPhotosSubtypeOf(ref.definingClass, rule.superClass)
                    }
                } == true
            }
            if (hasHit) candidateTypes += cls.type
        }

        var rewritten = 0
        for (clsType in candidateTypes) {
            val mutCls = mutableClassDefBy(clsType)
            for (mutMethod in mutCls.methods) {
                val insns = mutMethod.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices.reversed()) {
                    val insn = insns[i]
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                    val ref = insn.photosMethodRef() ?: continue
                    val rule = rulesByName[ref.name]?.firstOrNull { r ->
                        ref.returnType == r.returnType &&
                            ref.parameterTypes.map(CharSequence::toString) == r.parameterTypes &&
                            isPhotosSubtypeOf(ref.definingClass, r.superClass)
                    } ?: continue
                    val regs = formatInvokeRegisters(insn) ?: continue
                    val op = if (insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) "invoke-static/range" else "invoke-static"
                    mutMethod.replaceInstruction(i, "$op $regs, ${rule.staticBridge}")
                    rewritten++
                }
            }
        }
        return rewritten
    }

    /**
     * Instruments static `Ljava/lang/String;` field reads (`sget-object vR, definingClass->field`)
     * across non-excluded DEX classes using zero-scratch `invoke-static/range { vR .. vR }` +
     * `move-result-object vR`, supporting all 8-bit registers `v0..v255` without register clobbering.
     */
    fun wrapStaticStringFieldReads(
        definingClass: String,
        fieldToStaticBridge: Map<String, String>,
        excludePredicate: (String) -> Boolean = ::isInternalKazeXorClass,
    ): Int {
        if (fieldToStaticBridge.isEmpty()) return 0
        val candidateTypes = mutableListOf<String>()

        classDefForEach { cls ->
            if (excludePredicate(cls.type)) return@classDefForEach
            val hasHit = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    if (insn.opcode != Opcode.SGET_OBJECT) return@any false
                    val field = insn.photosFieldRef() ?: return@any false
                    field.definingClass == definingClass &&
                        field.type == "Ljava/lang/String;" &&
                        field.name in fieldToStaticBridge
                } == true
            }
            if (hasHit) candidateTypes += cls.type
        }

        var wrapped = 0
        for (clsType in candidateTypes) {
            val mutCls = mutableClassDefBy(clsType)
            for (mutMethod in mutCls.methods) {
                val insns = mutMethod.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices.reversed()) {
                    val insn = insns[i]
                    if (insn.opcode != Opcode.SGET_OBJECT) continue
                    val field = insn.photosFieldRef() ?: continue
                    if (field.definingClass != definingClass || field.type != "Ljava/lang/String;") continue
                    val bridge = fieldToStaticBridge[field.name] ?: continue
                    val reg = (insn as? OneRegisterInstruction)?.registerA ?: continue
                    mutMethod.addInstructions(
                        i + 1,
                        """
                            invoke-static/range { v$reg .. v$reg }, $bridge
                            move-result-object v$reg
                        """.trimIndent(),
                    )
                    wrapped++
                }
            }
        }
        return wrapped
    }

    // ---- Declarative Manifest Privacy Rule Engine ----

    data class ManifestPrivacyRule(
        val stripPermissions: Set<String>,
        val stripReceivers: Set<String>,
        val stripPhenotypePackages: Set<String>,
        val setMetaDataValues: Map<String, String>,
        val upsertAppMetaData: Map<String, String>,
    )

    data class ManifestPrivacyReport(
        val removedMeta: Int,
        val removedReceivers: Int,
        val removedPermissions: Int,
    )

    private val PHENOTYPE_META_PREFIX = "com.google.android.gms.phenotype."

    fun applyManifestPrivacy(manifest: Document, rule: ManifestPrivacyRule): ManifestPrivacyReport {
        fun tags(name: String): List<Element> {
            val nl = manifest.getElementsByTagName(name)
            return (0 until nl.length).mapNotNull { nl.item(it) as? Element }
        }

        var removedMeta = 0
        var removedReceivers = 0
        var removedPerms = 0

        for (el in tags("meta-data")) {
            val key = el.getAttribute("android:name")
            if (key.startsWith(PHENOTYPE_META_PREFIX) && key.contains(':')) {
                val suffixPkg = key.substringAfter(':')
                if (suffixPkg in rule.stripPhenotypePackages) {
                    el.parentNode?.removeChild(el)
                    removedMeta++
                    continue
                }
            }
            rule.setMetaDataValues[key]?.let { forced ->
                el.setAttribute("android:value", forced)
            }
        }

        for (el in tags("receiver")) {
            if (el.getAttribute("android:name") in rule.stripReceivers) {
                el.parentNode?.removeChild(el)
                removedReceivers++
            }
        }

        for (el in tags("uses-permission")) {
            if (el.getAttribute("android:name") in rule.stripPermissions) {
                el.parentNode?.removeChild(el)
                removedPerms++
            }
        }

        val appEl = tags("application").single()
        val existingMeta = tags("meta-data").associateBy { it.getAttribute("android:name") }
        for ((k, v) in rule.upsertAppMetaData) {
            val node = existingMeta[k]
            if (node != null) {
                node.setAttribute("android:value", v)
            } else {
                appEl.appendChild(manifest.photosEl("meta-data", "android:name" to k, "android:value" to v))
            }
        }
        return ManifestPrivacyReport(removedMeta, removedReceivers, removedPerms)
    }

    // ---- Dynamic Semantic + Luminance AMOLED Surface Classifier ----

    const val PURE_OLED_BLACK = "#ff000000"

    private val DARK_SURFACE_ROLE_TOKENS = listOf(
        "background",
        "surface",
        "surface_dim",
        "surface_bright",
        "surface_container",
        "surface_variant",
        "surface_elevation",
    )
    private val DARK_NAMESPACE_TOKENS = listOf(
        "m3_sys_color_dark_",
        "gm3_sys_color_dark_",
        "gm3_legacy_sys_color_dark_",
        "gm_sys_color_dark_",
        "google_dark_default_color_",
        "design_dark_default_color_",
        "material_dark",
        "cardview_dark_background",
        "color_surface_elevation_plus_",
    )
    private val NON_SURFACE_GUARD_TOKENS = listOf(
        "on_surface",
        "on_background",
        "inverse_",
        "primary",
        "secondary",
        "tertiary",
        "error",
        "outline",
        "scrim",
        "ripple",
        "text",
        "icon",
        "accent",
        "tint",
        "highlight",
        "button",
        "chip",
        "badge",
    )

    /**
     * Classifies whether a `<color name="...">` entry in Google Photos resources represents a
     * dark-theme canvas/surface token eligible for pure `#ff000000` AMOLED replacement, using
     * semantic token rules + optional parsed sRGB luminance gating rather than a copied static map.
     */
    fun isAmoledEligibleSurfaceColor(colorName: String, hexValue: String, isNightQualifier: Boolean): Boolean {
        val name = colorName.trim().lowercase(Locale.ROOT)
        if (name.isEmpty()) return false
        if (NON_SURFACE_GUARD_TOKENS.any { name.contains(it) }) return false

        val isExplicitDarkNamespace = DARK_NAMESPACE_TOKENS.any { name.contains(it) } &&
            DARK_SURFACE_ROLE_TOKENS.any { name.contains(it) }
        val isNightPhotosCanvas = isNightQualifier &&
            name.startsWith("photos_") &&
            (name.contains("daynight_white") || name.contains("editing_background") || name.contains("pager_background"))

        if (!isExplicitDarkNamespace && !isNightPhotosCanvas) return false

        // When literal hex color is present (not an @color alias), ensure it is genuinely a low-luminance neutral dark tone
        // so light-theme or saturated accent hues are never blackened.
        val parsed = parseOpaqueOrTranslucentHex(hexValue) ?: return true
        val luma = relativeLuma(parsed)
        val chroma = channelSpread(parsed)
        return luma <= 0.24 && chroma <= 0.14
    }

    private fun parseOpaqueOrTranslucentHex(raw: String): Int? {
        val s = raw.trim()
        if (!s.startsWith("#")) return null
        val digits = s.substring(1)
        val parsed = digits.toLongOrNull(16) ?: return null
        return when (digits.length) {
            6 -> (0xFF000000L or parsed).toInt()
            8 -> parsed.toInt()
            else -> null
        }
    }

    private fun relativeLuma(argb: Int): Double {
        val r = ((argb ushr 16) and 0xFF) / 255.0
        val g = ((argb ushr 8) and 0xFF) / 255.0
        val b = (argb and 0xFF) / 255.0
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }

    private fun channelSpread(argb: Int): Double {
        val r = ((argb ushr 16) and 0xFF) / 255.0
        val g = ((argb ushr 8) and 0xFF) / 255.0
        val b = (argb and 0xFF) / 255.0
        return maxOf(r, maxOf(g, b)) - minOf(r, minOf(g, b))
    }

    fun applyAmoledColorTransform(doc: Document, isNightQualifier: Boolean): Int {
        var transformed = 0
        val nodes = doc.getElementsByTagName("color")
        for (i in 0 until nodes.length) {
            val el = nodes.item(i) as? Element ?: continue
            val name = el.getAttribute("name")
            val currentVal = el.textContent?.trim().orEmpty()
            if (currentVal.equals(PURE_OLED_BLACK, ignoreCase = true)) continue
            if (isAmoledEligibleSurfaceColor(name, currentVal, isNightQualifier)) {
                el.textContent = PURE_OLED_BLACK
                transformed++
            }
        }
        return transformed
    }

    // ---- Clean-Room MicroG Service Routing Table ----

    class MicroGRouteTable(
        val vendorNamespace: String = VENDOR_NAMESPACE,
    ) {
        val gmsPackage: String = "$vendorNamespace.android.gms"
        val c2dmNamespace: String = "$vendorNamespace.android.c2dm"

        val permissionMap: Map<String, String> = mapOf(
            "com.google.android.c2dm.permission.RECEIVE" to "$c2dmNamespace.permission.RECEIVE",
            "com.google.android.c2dm.permission.SEND" to "$c2dmNamespace.permission.SEND",
            "com.google.android.providers.gsf.permission.READ_GSERVICES" to
                "$vendorNamespace.android.providers.gsf.permission.READ_GSERVICES",
            "com.google.android.gtalkservice.permission.GTALK_SERVICE" to
                "$vendorNamespace.android.gtalkservice.permission.GTALK_SERVICE",
            "com.google.android.googleapps.permission.GOOGLE_AUTH" to
                "$vendorNamespace.android.googleapps.permission.GOOGLE_AUTH",
            "com.google.android.googleapps.permission.GOOGLE_AUTH.cp" to
                "$vendorNamespace.android.googleapps.permission.GOOGLE_AUTH.cp",
            "com.google.android.googleapps.permission.GOOGLE_AUTH.local" to
                "$vendorNamespace.android.googleapps.permission.GOOGLE_AUTH.local",
            "com.google.android.googleapps.permission.GOOGLE_AUTH.mail" to
                "$vendorNamespace.android.googleapps.permission.GOOGLE_AUTH.mail",
            "com.google.android.googleapps.permission.GOOGLE_AUTH.writely" to
                "$vendorNamespace.android.googleapps.permission.GOOGLE_AUTH.writely",
            "com.google.android.gms.auth.permission.GOOGLE_ACCOUNT_CHANGE" to
                "$gmsPackage.auth.permission.GOOGLE_ACCOUNT_CHANGE",
        )

        val actionMap: Map<String, String> = mapOf(
            "com.google.android.c2dm.intent.REGISTER" to "$c2dmNamespace.intent.REGISTER",
            "com.google.android.c2dm.intent.REGISTRATION" to "$c2dmNamespace.intent.REGISTRATION",
            "com.google.android.c2dm.intent.RECEIVE" to "$c2dmNamespace.intent.RECEIVE",
            "com.google.android.c2dm.intent.UNREGISTER" to "$c2dmNamespace.intent.UNREGISTER",
            "com.google.iid.TOKEN_REQUEST" to "$vendorNamespace.iid.TOKEN_REQUEST",
        )

        /**
         * Verified GMS / MDD / Auth / Account / Cast / Phenotype service-binding and activity
         * intent actions declared under MicroG-RE (`app.revanced.*`) or Morphe GmsCore
         * (`app.morphe.*`). Deliberately preserves `com.google.android.gms.auth.GetToken`,
         * `com.google.android.gms.phenotype.UPDATE`, and all AIDL interface descriptors.
         */
        val serviceAndIntentMap: Map<String, String> = mapOf(
            // Account & Auth (required for Google account discovery & sign-in in Photos)
            "com.google.android.gms.accounts.ACCOUNT_SERVICE" to "$gmsPackage.accounts.ACCOUNT_SERVICE",
            "com.google.android.gms.auth.service.START" to "$gmsPackage.auth.service.START",
            "com.google.android.gms.auth.account.authapi.START" to "$gmsPackage.auth.account.authapi.START",
            "com.google.android.gms.auth.account.data.service.START" to "$gmsPackage.auth.account.data.service.START",
            "com.google.android.gms.auth.api.signin.service.START" to "$gmsPackage.auth.api.signin.service.START",
            "com.google.android.gms.auth.api.credentials.service.START" to "$gmsPackage.auth.api.credentials.service.START",
            "com.google.android.gms.auth.api.identity.service.signin.START" to
                "$gmsPackage.auth.api.identity.service.signin.START",
            "com.google.android.gms.auth.api.identity.service.authorization.START" to
                "$gmsPackage.auth.api.identity.service.authorization.START",
            "com.google.android.gms.auth.api.identity.service.credentialsaving.START" to
                "$gmsPackage.auth.api.identity.service.credentialsaving.START",
            "com.google.android.gms.auth.config.service.START" to "$gmsPackage.auth.config.service.START",
            "com.google.android.gms.auth.be.appcert.AppCertService" to "$gmsPackage.auth.be.appcert.AppCertService",
            "com.google.android.gms.auth.login.LOGIN" to "$gmsPackage.auth.login.LOGIN",
            "com.google.android.gms.auth.GOOGLE_SIGN_IN" to "$gmsPackage.auth.GOOGLE_SIGN_IN",
            "com.google.android.gms.signin.service.START" to "$gmsPackage.signin.service.START",
            "com.google.android.gms.common.account.CHOOSE_ACCOUNT" to "$gmsPackage.common.account.CHOOSE_ACCOUNT",
            "com.google.android.gms.common.account.CHOOSE_ACCOUNT_USERTILE" to
                "$gmsPackage.common.account.CHOOSE_ACCOUNT_USERTILE",
            "com.google.android.gms.accountsettings.action.VIEW_SETTINGS" to
                "$gmsPackage.accountsettings.action.VIEW_SETTINGS",
            "com.google.android.gms.accountsettings.action.BROWSE_SETTINGS" to
                "$gmsPackage.accountsettings.action.BROWSE_SETTINGS",
            "com.google.android.gms.accountsettings.MY_ACCOUNT" to "$gmsPackage.accountsettings.MY_ACCOUNT",
            "com.google.android.gms.accountsettings.PRIVACY_SETTINGS" to "$gmsPackage.accountsettings.PRIVACY_SETTINGS",
            "com.google.android.gms.accountsettings.SECURITY_SETTINGS" to "$gmsPackage.accountsettings.SECURITY_SETTINGS",
            // Phenotype, MDD, Sync, Cast, People, DroidGuard & Wearable
            "com.google.android.gms.phenotype.service.START" to "$gmsPackage.phenotype.service.START",
            "com.google.android.mdd.service.START" to "$vendorNamespace.android.mdd.service.START",
            "com.google.android.mobstore.service.START" to "$vendorNamespace.android.mobstore.service.START",
            "com.google.android.gms.mdisync.service.START" to "$gmsPackage.mdisync.service.START",
            "com.google.android.gms.cloudmessaging.service.START" to "$gmsPackage.cloudmessaging.service.START",
            "com.google.android.gms.clearcut.service.START" to "$gmsPackage.clearcut.service.START",
            "com.google.android.gms.common.telemetry.service.START" to "$gmsPackage.common.telemetry.service.START",
            "com.google.android.gms.usagereporting.service.START" to "$gmsPackage.usagereporting.service.START",
            "com.google.android.gms.audit.service.START" to "$gmsPackage.audit.service.START",
            "com.google.android.gms.chimera.container.moduleinstall.ModuleInstallService.START" to
                "$gmsPackage.chimera.container.moduleinstall.ModuleInstallService.START",
            "com.google.android.gms.droidguard.service.START" to "$gmsPackage.droidguard.service.START",
            "com.google.android.gms.gmscompliance.service.START" to "$gmsPackage.gmscompliance.service.START",
            "com.google.android.gms.pseudonymous.service.START" to "$gmsPackage.pseudonymous.service.START",
            "com.google.android.gms.people.service.START" to "$gmsPackage.people.service.START",
            "com.google.android.gms.cast.service.BIND_CAST_DEVICE_CONTROLLER_SERVICE" to
                "$gmsPackage.cast.service.BIND_CAST_DEVICE_CONTROLLER_SERVICE",
            "com.google.android.gms.cast.remote_display.service.START" to "$gmsPackage.cast.remote_display.service.START",
            "com.google.android.gms.inappreach.service.START" to "$gmsPackage.inappreach.service.START",
            "com.google.android.gms.location.reporting.service.START" to "$gmsPackage.location.reporting.service.START",
            "com.google.android.gms.semanticlocationhistory.service.START" to
                "$gmsPackage.semanticlocationhistory.service.START",
            "com.google.android.gms.nearby.connection.service.START" to "$gmsPackage.nearby.connection.service.START",
            "com.google.android.gms.nearby.messages.service.NearbyMessagesService.START" to
                "$gmsPackage.nearby.messages.service.NearbyMessagesService.START",
            "com.google.android.gms.nearby.sharing.START_SERVICE" to "$gmsPackage.nearby.sharing.START_SERVICE",
            "com.google.android.gms.googlehelp.service.GoogleHelpService.START" to
                "$gmsPackage.googlehelp.service.GoogleHelpService.START",
            "com.google.android.gms.googlehelp.HELP" to "$gmsPackage.googlehelp.HELP",
            "com.google.android.gms.location.settings.GOOGLE_LOCATION_SETTINGS" to
                "$gmsPackage.location.settings.GOOGLE_LOCATION_SETTINGS",
            "com.google.android.gms.wearable.BIND" to "$gmsPackage.wearable.BIND",
            "com.google.android.gms.wearable.BIND_LISTENER" to "$gmsPackage.wearable.BIND_LISTENER",
            "com.google.android.gms.wearable.DATA_CHANGED" to "$gmsPackage.wearable.DATA_CHANGED",
            "com.google.android.gms.wearable.MESSAGE_RECEIVED" to "$gmsPackage.wearable.MESSAGE_RECEIVED",
        )

        private val exactLiterals: Map<String, String> = permissionMap + actionMap + serviceAndIntentMap + mapOf(
            "com.google" to vendorNamespace,
            "subscribedfeeds" to "$vendorNamespace.subscribedfeeds",
            "com.google.android.gms" to gmsPackage,
            "com.google.android.gsf" to "$vendorNamespace.android.gsf",
            "com.google.android.gsf.login" to "$vendorNamespace.android.gsf.login",
            "com.google.android.gms.auth.accounts" to "$gmsPackage.auth.accounts",
            "com.google.android.gms.chimera" to "$gmsPackage.chimera",
            "com.google.android.gms.fonts" to "$gmsPackage.fonts",
            "com.google.android.gms.phenotype" to "$gmsPackage.phenotype",
        )

        private val contentUriPrefixes: List<Pair<String, String>> = listOf(
            "content://com.google.android.gms.phenotype" to "content://$gmsPackage.phenotype",
            "content://com.google.android.gms." to "content://$gmsPackage.",
            "content://com.google.android.gsf.gservices" to "content://$vendorNamespace.android.gsf.gservices",
            "content://com.google.settings" to "content://$vendorNamespace.settings",
            "content://subscribedfeeds" to "content://$vendorNamespace.subscribedfeeds",
        )

        fun mapDexString(raw: String): String? {
            exactLiterals[raw]?.let { return it }
            for ((srcPrefix, dstPrefix) in contentUriPrefixes) {
                if (raw.startsWith(srcPrefix)) {
                    return dstPrefix + raw.substring(srcPrefix.length)
                }
            }
            return null
        }

        companion object {
            const val VENDOR_NAMESPACE = "app.revanced"
            const val MORPHE_VENDOR_NAMESPACE = "app.morphe"
            const val GMS_PACKAGE = "$VENDOR_NAMESPACE.android.gms"
            const val MORPHE_GMS_PACKAGE = "$MORPHE_VENDOR_NAMESPACE.android.gms"
            const val C2DM_NAMESPACE = "$VENDOR_NAMESPACE.android.c2dm"

            private val DEFAULT_TABLE = MicroGRouteTable(VENDOR_NAMESPACE)
            val PERMISSION_MAP: Map<String, String> get() = DEFAULT_TABLE.permissionMap
            val ACTION_MAP: Map<String, String> get() = DEFAULT_TABLE.actionMap
            val SERVICE_AND_INTENT_MAP: Map<String, String> get() = DEFAULT_TABLE.serviceAndIntentMap

            fun mapDexString(raw: String): String? = DEFAULT_TABLE.mapDexString(raw)
        }
    }

    /**
     * Clean-room guard against `IllegalStateException: Missing DynamiteApplicationContext.` thrown
     * by system GMS `GoogleCertificatesImpl.<init>()` inside `DynamiteModule.instantiate(String)`
     * on Android 16–17 non-root MicroG-RE installs.
     */
    fun ensurePhotosGoogleCertificatesDynamiteGuarded(): Int {
        val state = currentPhotosState()
        if (state.googleCertsGuarded) return 0
        state.googleCertsGuarded = true

        var dynamiteClassType: String? = null
        var dynamiteMethodName: String? = null
        classDefForEach { cls ->
            if (dynamiteClassType != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.returnType != "Landroid/os/IBinder;") continue
                if (m.parameterTypes.size != 1 || m.parameterTypes[0].toString() != "Ljava/lang/String;") continue
                val insns = m.implementation?.instructions ?: continue
                var hasErrMsg = false
                var callsNewInstance = false
                for (insn in insns) {
                    if (insn.photosStringRef() == "Failed to instantiate module class: ") hasErrMsg = true
                    val ref = insn.photosMethodRef()
                    if (ref != null && ref.definingClass == "Ljava/lang/Class;" &&
                        ref.name == "newInstance" && ref.parameterTypes.isEmpty()
                    ) {
                        callsNewInstance = true
                    }
                }
                if (hasErrMsg && callsNewInstance) {
                    dynamiteClassType = cls.type
                    dynamiteMethodName = m.name
                    break
                }
            }
        }

        val resolvedCls = dynamiteClassType ?: return 0
        val resolvedName = dynamiteMethodName ?: return 0
        val mutCls = mutableClassDefBy(resolvedCls)
        val mutMethod = mutCls.methods.firstOrNull { m ->
            m.name == resolvedName && m.returnType == "Landroid/os/IBinder;" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
        }
        val impl = mutMethod?.implementation as? MutableMethodImplementation ?: return 0
        var guarded = 0
        val groupedBySpan = impl.tryBlocks.toList().groupBy { it.start to it.end }
        for ((span, blocks) in groupedBySpan) {
            val caught = blocks.mapNotNull { it.exceptionHandler.exceptionType }.toSet()
            if ("Ljava/lang/ClassNotFoundException;" !in caught || "Ljava/lang/RuntimeException;" in caught) continue
            val cnf = blocks.firstOrNull { it.exceptionHandler.exceptionType == "Ljava/lang/ClassNotFoundException;" }
                ?: continue
            impl.addCatch("Ljava/lang/RuntimeException;", span.first, span.second, cnf.exceptionHandler.handler)
            guarded++
            break
        }
        return guarded
    }

    /**
     * Scans all non-extension DEX methods for static calls matching `targetClass->targetMethodName(firstParamType, ...)`
     * and inserts a high-register-safe observer on the first argument immediately before each call site.
     */
    fun bindStaticCallFirstArgObserver(
        targetClass: String,
        targetMethodName: String,
        firstParamType: String,
        observerClass: String,
        observerMethod: String,
    ): Int {
        val matchingClasses = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hit = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) return@any false
                    val r = insn.photosMethodRef() ?: return@any false
                    r.definingClass == targetClass &&
                        r.name == targetMethodName &&
                        r.parameterTypes.firstOrNull()?.toString() == firstParamType
                } == true
            }
            if (hit) matchingClasses += cls.type
        }
        var sites = 0
        for (clsType in matchingClasses) {
            val mutCls = mutableClassDefBy(clsType)
            for (m in mutCls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices.reversed()) {
                    val insn = insns[i]
                    if (insn.opcode != Opcode.INVOKE_STATIC && insn.opcode != Opcode.INVOKE_STATIC_RANGE) continue
                    val r = insn.photosMethodRef() ?: continue
                    if (r.definingClass != targetClass || r.name != targetMethodName) continue
                    if (r.parameterTypes.firstOrNull()?.toString() != firstParamType) continue
                    val argReg = when (insn) {
                        is FiveRegisterInstruction -> insn.registerC
                        is RegisterRangeInstruction -> insn.startRegister
                        else -> continue
                    }
                    m.addInstruction(
                        i,
                        "invoke-static/range { v$argReg .. v$argReg }, $observerClass->$observerMethod($firstParamType)V",
                    )
                    sites++
                }
            }
        }
        return sites
    }

    /**
     * Walks the Activity hierarchy starting at [startActivityDesc] to locate the first concrete
     * `onBackPressed()V` override and binds a live Activity-aware early-return guard.
     */
    fun bindActivityBackPressGuard(
        startActivityDesc: String,
        guardClass: String,
        guardMethod: String,
        labelName: String,
    ): Boolean {
        var cursor: String? = startActivityDesc
        while (cursor != null && cursor != "Landroid/app/Activity;" && cursor != "Ljava/lang/Object;") {
            val def = classDefByOrNull(cursor) ?: break
            val hasBack = def.methods.any {
                it.name == "onBackPressed" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
            }
            if (hasBack) {
                val mut = mutableClassDefBy(def.type).methods.single {
                    it.name == "onBackPressed" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
                }
                if (mut.photosLocalRegisterCount() >= 1) {
                    val orig = mut.getInstruction(0)
                    mut.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static/range { p0 .. p0 }, $guardClass->$guardMethod(Landroid/app/Activity;)Z
                            move-result v0
                            if-eqz v0, :$labelName
                            return-void
                        """.trimIndent(),
                        ExternalLabel(labelName, orig),
                    )
                    return true
                }
                return false
            }
            cursor = def.superclass
        }
        return false
    }

    /**
     * Structurally locates Google Photos's cloud backup Uploader constructor (matched strictly by
     * its 3 diagnostic strings, zero hardcoded obfuscation) and inserts a 2-instruction upload-URI
     * hook immediately before storing the upload payload {@code Uri} field.
     *
     * <p>Because original-file deduplication continues reading the original {@code Uri} while the
     * upload stream, byte length ({@code X-Upload-Content-Length}), SHA-1, and CRC-32C are computed
     * from the returned upload {@code Uri}, newly captured photos/videos/PNGs/WebPs missing GPS can
     * receive authentic live GPS coordinates automatically before hitting Google Photos Cloud with
     * zero checksum mismatches and zero Scoped Storage prompts.
     */
    fun bindUploadGeoUriInterceptor(
        hookClass: String,
        hookMethod: String,
    ): Int {
        val candidateTypes = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hasUploaderCtor = cls.methods.any { m ->
                if (m.name != "<init>" || m.parameterTypes.size != 1 || m.returnType != "V") return@any false
                val insns = m.implementation?.instructions ?: return@any false
                var hasStreamNull = false
                var hasFingerprintErr = false
                var hasMismatchErr = false
                for (insn in insns) {
                    val s = insn.photosStringRef() ?: continue
                    if (s == "Stream is null") hasStreamNull = true
                    else if (s == "Unable to calculate media fingerprint, uri=%s") hasFingerprintErr = true
                    else if (s == "The requested fingerprint doesn't match the contents of the file") hasMismatchErr = true
                }
                hasStreamNull && hasFingerprintErr && hasMismatchErr
            }
            if (hasUploaderCtor) candidateTypes += cls.type
        }

        var bound = 0
        for (clsType in candidateTypes) {
            val mutCls = mutableClassDefBy(clsType)
            for (m in mutCls.methods) {
                if (m.name != "<init>" || m.parameterTypes.size != 1 || m.returnType != "V") continue
                val insns = m.implementation?.instructions?.toList() ?: continue
                val scanLim = minOf(insns.size, 24)
                var ctxReg = -1
                var uriReg = -1
                var insertIdx = -1
                for (i in 0 until scanLim) {
                    val insn = insns[i]
                    if (insn.opcode == Opcode.IGET_OBJECT && insn is TwoRegisterInstruction && insn is ReferenceInstruction) {
                        val fr = insn.reference as? FieldReference ?: continue
                        if (ctxReg < 0 && fr.type == "Landroid/content/Context;" && insn.registerA < 16) {
                            ctxReg = insn.registerA
                        } else if (fr.type == "Landroid/net/Uri;" && insn.registerA < 16 && i + 1 < scanLim) {
                            val next = insns[i + 1]
                            if (next.opcode == Opcode.IPUT_OBJECT && next is TwoRegisterInstruction && next is ReferenceInstruction) {
                                val nfr = next.reference as? FieldReference
                                if (nfr != null && nfr.definingClass == clsType && nfr.type == "Landroid/net/Uri;" && next.registerA == insn.registerA) {
                                    uriReg = insn.registerA
                                    insertIdx = i + 1
                                    break
                                }
                            }
                        }
                    }
                }
                if (ctxReg in 0..15 && uriReg in 0..15 && insertIdx > 0) {
                    m.addInstructions(
                        insertIdx,
                        """
                            invoke-static { v$ctxReg, v$uriReg }, $hookClass->$hookMethod(Landroid/content/Context;Landroid/net/Uri;)Landroid/net/Uri;
                            move-result-object v$uriReg
                        """.trimIndent(),
                    )
                    bound++
                }
            }
        }
        return bound
    }
}
