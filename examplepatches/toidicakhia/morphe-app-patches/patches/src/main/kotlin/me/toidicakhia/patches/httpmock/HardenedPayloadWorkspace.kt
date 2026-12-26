package me.toidicakhia.patches.httpmock

import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Format
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction12x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction23x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31i
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.*
import com.android.tools.smali.dexlib2.immutable.debug.ImmutableDebugItem
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction23x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction31i
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.nio.file.Files
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import me.toidicakhia.patches.httpmock.HttpMockPayloadWorkspace.lock

private const val HARDENING_DIR = "assets/aiaso_hardening/"
internal const val VIP_CONFIG_CLASS = "Lcom/mock/sample/respository/model/VipConfigModel;"
private const val AD_MOB_MANAGER_CLASS = "Lcom/mock/sample/ads/AdMobManager;"
private const val MORE_PAGE_CLASS = "Lo/qe7;"
private const val EXTRA_PANEL_HELPER_CLASS = "Lcom/mock/sample/extra/ExtraPanelAction;"
private const val EXTRA_SETTINGS_CLASS = "Lme/toidicakhia/extension/httpmock/HttpMockExtraSettings;"
private const val EXTRA_ENTRY_CLASS = "Lme/toidicakhia/extension/httpmock/HttpMockExtraEntry;"
private const val EXTRA_PANEL_ROW_LABEL = "HTTP Sniffer Extra"

private val THEME_FIELD_NAMES = setOf("CLASSIC", "OCEAN", "FOREST", "ROSE", "AMBER", "GRAPHITE", "TEAL",
    "INDIGO", "RUBY", "COCOA", "OLIVE", "SLATE")

private fun fieldNames(method: Method): List<String> = method.implementation?.instructions
    ?.filterIsInstance<ReferenceInstruction>()
    ?.mapNotNull { (it.reference as? FieldReference)?.name }
    .orEmpty()

private fun hasMethodCall(method: Method): Boolean = method.implementation?.instructions
    ?.filterIsInstance<ReferenceInstruction>()
    ?.any { it.reference is MethodReference } == true

private fun methodReferences(method: Method): List<MethodReference> = method.implementation?.instructions
    ?.filterIsInstance<ReferenceInstruction>()
    ?.mapNotNull { it.reference as? MethodReference }
    .orEmpty()

private fun fieldReferences(method: Method): List<FieldReference> = method.implementation?.instructions
    ?.filterIsInstance<ReferenceInstruction>()
    ?.mapNotNull { it.reference as? FieldReference }
    .orEmpty()

private fun stringConstants(method: Method): List<String> = method.implementation?.instructions
    ?.filterIsInstance<ReferenceInstruction>()
    ?.mapNotNull { (it.reference as? StringReference)?.string }
    .orEmpty()

private fun isThemeEnum(classDef: ClassDef): Boolean {
    val enumFieldNames = classDef.fields.filter { it.type == classDef.type }.map { it.name }.toSet()
    return enumFieldNames.containsAll(THEME_FIELD_NAMES)
}

private fun hasFieldReference(method: Method, definingClass: String, name: String): Boolean =
    fieldReferences(method).any { it.definingClass == definingClass && it.name == name }

private fun sha256Hex(bytes: ByteArray): String =
    MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

private fun booleanMethod(method: Method, value: Int): ImmutableMethod {
    val registerCount = method.implementation?.registerCount?.coerceAtLeast(1) ?: 1
    val instructions: List<ImmutableInstruction> = listOf(ImmutableInstruction11n(Opcode.CONST_4, 0, value),
        ImmutableInstruction11x(Opcode.RETURN, 0))
    return ImmutableMethod(
        method.definingClass,
        method.name,
        method.parameters,
        method.returnType,
        method.accessFlags,
        method.annotations,
        method.hiddenApiRestrictions,
        ImmutableMethodImplementation(
            registerCount,
            instructions,
            emptyList<ImmutableTryBlock>(),
            emptyList<ImmutableDebugItem>(),
        ),
    )
}

private fun vipTypeMethod(method: Method, classDef: ClassDef): ImmutableMethod? {
    val vipType = classDef.fields.firstOrNull { it.name == "vipType" }?.type ?: return null
    if (method.returnType != vipType || "vipType" !in fieldNames(method)) return null

    val registerCount = method.implementation?.registerCount?.coerceAtLeast(1) ?: 1
    val instructions: List<ImmutableInstruction> = listOf(
        ImmutableInstruction21c(
            Opcode.SGET_OBJECT,
            0,
            ImmutableFieldReference(vipType, "PERMANENT", vipType),
        ),
        ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
    )
    return ImmutableMethod(
        method.definingClass,
        method.name,
        method.parameters,
        method.returnType,
        method.accessFlags,
        method.annotations,
        method.hiddenApiRestrictions,
        ImmutableMethodImplementation(
            registerCount,
            instructions,
            emptyList<ImmutableTryBlock>(),
            emptyList<ImmutableDebugItem>(),
        ),
    )
}

private data class AiEntitlementShape(val resultType: String, val tierType: String)

private fun aiEntitlementShape(classesByType: Map<String, ClassDef>,
    method: Method): AiEntitlementShape? {
    val constructorRef = methodReferences(method).firstOrNull { ref ->
        ref.name == "<init>" && ref.parameterTypes.size == 3 && ref.parameterTypes[2] == "Z" &&
            ref.parameterTypes[0].toString().startsWith("L") &&
            ref.parameterTypes[1].toString() == ref.parameterTypes[0].toString()
    } ?: return null
    val resultType = constructorRef.definingClass
    val resultClass = classesByType[resultType] ?: return null
    if (method.returnType != resultType && resultClass.superclass != method.returnType) return null
    val tierType = constructorRef.parameterTypes[0].toString()
    val tierClass = classesByType[tierType] ?: return null
    val tierFieldNames = tierClass.fields.filter { it.type == tierType }.map { it.name }.toSet()
    if (!tierFieldNames.containsAll(setOf("NONE", "AD_FREE", "PROFESSIONAL"))) return null
    if (resultClass.fields.count { it.type == tierType } < 2) return null
    if (resultClass.fields.none { it.type == "Z" }) return null
    return AiEntitlementShape(resultType, tierType)
}

private fun aiProfessionalMethod(method: Method, shape: AiEntitlementShape): ImmutableMethod {
    val instructions: List<ImmutableInstruction> = listOf(
        ImmutableInstruction21c(Opcode.NEW_INSTANCE, 0, ImmutableTypeReference(shape.resultType)),
        ImmutableInstruction21c(
            Opcode.SGET_OBJECT,
            1,
            ImmutableFieldReference(shape.tierType, "PROFESSIONAL", shape.tierType),
        ),
        ImmutableInstruction21c(
            Opcode.SGET_OBJECT,
            2,
            ImmutableFieldReference(shape.tierType, "PROFESSIONAL", shape.tierType),
        ),
        ImmutableInstruction11n(Opcode.CONST_4, 3, 0),
        ImmutableInstruction35c(
            Opcode.INVOKE_DIRECT,
            4,
            0,
            1,
            2,
            3,
            0,
            ImmutableMethodReference(
                shape.resultType,
                "<init>",
                listOf(shape.tierType, shape.tierType, "Z"),
                "V",
            ),
        ),
        ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
    )
    return ImmutableMethod(
        method.definingClass,
        method.name,
        method.parameters,
        method.returnType,
        method.accessFlags,
        method.annotations,
        method.hiddenApiRestrictions,
        ImmutableMethodImplementation(
            if (AccessFlags.STATIC.isSet(method.accessFlags)) 4 else 5,
            instructions,
            emptyList<ImmutableTryBlock>(),
            emptyList<ImmutableDebugItem>(),
        ),
    )
}

private fun extraFlagField(flagName: String): ImmutableFieldReference =
    ImmutableFieldReference(EXTRA_SETTINGS_CLASS, flagName, "Z")

private fun prependInstructions(mutable: MutableMethodImplementation,
    instructions: List<BuilderInstruction>) {
    instructions.forEachIndexed { index, instruction -> mutable.addInstruction(index, instruction) }
}

private fun remapInstruction(instruction: Instruction, remap: (Int) -> Int): BuilderInstruction =
    when (instruction.opcode.format) {
        Format.Format10x -> BuilderInstruction10x(instruction.opcode)
        Format.Format11n -> {
            val literal = (instruction as NarrowLiteralInstruction).narrowLiteral
            val register = (instruction as OneRegisterInstruction).registerA
            BuilderInstruction11n(instruction.opcode, remap(register), literal)
        }
        Format.Format11x -> {
            val register = (instruction as OneRegisterInstruction).registerA
            BuilderInstruction11x(instruction.opcode, remap(register))
        }
        Format.Format12x -> {
            val pair = instruction as TwoRegisterInstruction
            BuilderInstruction12x(instruction.opcode, remap(pair.registerA), remap(pair.registerB))
        }
        Format.Format21c -> {
            val register = (instruction as OneRegisterInstruction).registerA
            val reference = (instruction as ReferenceInstruction).reference
            BuilderInstruction21c(instruction.opcode, remap(register), reference)
        }
        Format.Format22c -> {
            val pair = instruction as TwoRegisterInstruction
            val reference = (instruction as ReferenceInstruction).reference
            BuilderInstruction22c(instruction.opcode, remap(pair.registerA), remap(pair.registerB), reference)
        }
        Format.Format23x -> {
            val triple = instruction as ThreeRegisterInstruction
            BuilderInstruction23x(instruction.opcode, remap(triple.registerA), remap(triple.registerB),
                remap(triple.registerC))
        }
        Format.Format31i -> {
            val register = (instruction as OneRegisterInstruction).registerA
            val literal = (instruction as WideLiteralInstruction).wideLiteral.toInt()
            BuilderInstruction31i(instruction.opcode, remap(register), literal)
        }
        Format.Format35c -> {
            val five = instruction as FiveRegisterInstruction
            val reference = (instruction as ReferenceInstruction).reference
            BuilderInstruction35c(instruction.opcode, five.registerCount,
                remap(five.registerC), remap(five.registerD), remap(five.registerE),
                remap(five.registerF), remap(five.registerG), reference)
        }
        Format.Format3rc -> {
            val range = instruction as RegisterRangeInstruction
            val reference = (instruction as ReferenceInstruction).reference
            BuilderInstruction3rc(instruction.opcode, range.registerCount,
                remap(range.startRegister), reference)
        }
        else -> throw PatchException(
            "Extra panel: unsupported instruction format ${instruction.opcode.format} in " +
                "${instruction.opcode.name} while expanding registers",
        )
    }

private fun extraPanelBooleanMethod(method: Method, flagName: String,
    forcedValue: Int): ImmutableMethod {
    val implementation = method.implementation
        ?: throw PatchException("Extra panel: ${method.definingClass}->${method.name} has no implementation")
    if (method.parameterTypes.isNotEmpty() || method.returnType != "Z") {
        throw PatchException("Extra panel: unexpected boolean method shape ${method.definingClass}->${method.name}")
    }
    val isStatic = AccessFlags.STATIC.isSet(method.accessFlags)
    val parameterWidth = if (isStatic) 0 else 1
    val localCount = implementation.registerCount - parameterWidth
    val injected = { label: com.android.tools.smali.dexlib2.builder.Label -> listOf<BuilderInstruction>(
        BuilderInstruction21c(Opcode.SGET_BOOLEAN, 0, extraFlagField(flagName)),
        BuilderInstruction21t(Opcode.IF_EQZ, 0, label),
        BuilderInstruction11n(Opcode.CONST_4, 0, forcedValue),
        BuilderInstruction11x(Opcode.RETURN, 0),
    ) }
    val mutable: MutableMethodImplementation
    if (localCount >= 1) {
        mutable = MutableMethodImplementation(implementation)
        val originalLabel = mutable.newLabelForIndex(0)
        prependInstructions(mutable, injected(originalLabel))
    } else {
        if (isStatic || implementation.tryBlocks.isNotEmpty()) {
            throw PatchException(
                "Extra panel: cannot expand register file for ${method.definingClass}->${method.name}",
            )
        }
        val expanded = MutableMethodImplementation(implementation.registerCount + 1)
        val parameterStart = implementation.registerCount - 1
        for (instruction in implementation.instructions) {
            expanded.addInstruction(remapInstruction(instruction) { register ->
                if (register >= parameterStart) register + 1 else register
            })
        }
        val originalLabel = expanded.newLabelForIndex(0)
        prependInstructions(expanded, injected(originalLabel))
        mutable = expanded
    }
    return copyWithImplementation(method, ImmutableMethodImplementation.of(mutable)!!)
}

private fun extraPanelAiMethod(method: Method, shape: AiEntitlementShape): ImmutableMethod {
    val implementation = method.implementation
        ?: throw PatchException("Extra panel: ${method.definingClass}->${method.name} has no implementation")
    if (method.parameterTypes.isNotEmpty()) {
        throw PatchException("Extra panel: unexpected AI entitlement method shape ${method.definingClass}->${method.name}")
    }
    val isStatic = AccessFlags.STATIC.isSet(method.accessFlags)
    val localCount = implementation.registerCount - if (isStatic) 0 else 1
    if (localCount < 4) {
        throw PatchException(
            "Extra panel: AI entitlement method needs at least 4 local registers: ${method.definingClass}->${method.name}",
        )
    }
    val mutable = MutableMethodImplementation(implementation)
    val originalLabel = mutable.newLabelForIndex(0)
    val injected = listOf<BuilderInstruction>(
        BuilderInstruction21c(Opcode.SGET_BOOLEAN, 0, extraFlagField("FLAG_AI_PROFESSIONAL")),
        BuilderInstruction21t(Opcode.IF_EQZ, 0, originalLabel),
        BuilderInstruction21c(Opcode.NEW_INSTANCE, 0, ImmutableTypeReference(shape.resultType)),
        BuilderInstruction21c(Opcode.SGET_OBJECT, 1,
            ImmutableFieldReference(shape.tierType, "PROFESSIONAL", shape.tierType)),
        BuilderInstruction21c(Opcode.SGET_OBJECT, 2,
            ImmutableFieldReference(shape.tierType, "PROFESSIONAL", shape.tierType)),
        BuilderInstruction11n(Opcode.CONST_4, 3, 0),
        BuilderInstruction35c(
            Opcode.INVOKE_DIRECT,
            4,
            0,
            1,
            2,
            3,
            0,
            ImmutableMethodReference(
                shape.resultType,
                "<init>",
                listOf(shape.tierType, shape.tierType, "Z"),
                "V",
            ),
        ),
        BuilderInstruction11x(Opcode.RETURN_OBJECT, 0),
    )
    prependInstructions(mutable, injected)
    return copyWithImplementation(method, ImmutableMethodImplementation.of(mutable)!!)
}

private data class MethodRewrite(val methods: List<ImmutableMethod>, val kind: PayloadReplacement)

internal enum class PayloadReplacement {
    VIP_IS_USER,
    VIP_IS_PERMANENT_VALID,
    VIP_IS_VALID,
    VIP_GET_TYPE,
    SECURITY_CHECK,
    AD_FREE_CHECK,
    PRO_CHECK,
    ADMOB_IN_NO_AD,
    ADMOB_CAN_REQUEST_ADS,
    AI_PROFESSIONAL,
    THEME_IS_LOCKED,
    EXTRA_MORE_ROW,
}

internal data class PayloadOptions(
    val enableVip: Boolean = false,
    val enableSecurityCheck: Boolean = false,
    val enableDisableAds: Boolean = false,
    val enableProFeatures: Boolean = false,
    val enableAiProfessional: Boolean = false,
    val enableThemes: Boolean = false,
    val enableExtraPanel: Boolean = false,
) {
    val anyEnabled: Boolean
        get() = enableVip || enableSecurityCheck || enableDisableAds || enableProFeatures ||
            enableAiProfessional || enableThemes || enableExtraPanel
}

private val REQUIRED_VIP_REPLACEMENTS = setOf(PayloadReplacement.VIP_IS_USER, PayloadReplacement.VIP_IS_PERMANENT_VALID,
    PayloadReplacement.VIP_IS_VALID, PayloadReplacement.VIP_GET_TYPE)

internal fun validatePayloadMatches(matched: Set<PayloadReplacement>, options: PayloadOptions) {
    if (options.enableVip) {
        val missingVip = REQUIRED_VIP_REPLACEMENTS - matched
        if (missingVip.isNotEmpty()) {
            throw PatchException(
                "Unlock VIP: missing VIP method(s) in the hardened DEX payload: ${missingVip.joinToString()}",
            )
        }
    }
    if (options.enableSecurityCheck && PayloadReplacement.SECURITY_CHECK !in matched) {
        throw PatchException(
            "Bypass PairIP: no security-check method matched in the hardened DEX payload",
        )
    }
    if (options.enableDisableAds) {
        val requiredAds = setOf(
            PayloadReplacement.AD_FREE_CHECK,
            PayloadReplacement.ADMOB_IN_NO_AD,
            PayloadReplacement.ADMOB_CAN_REQUEST_ADS,
        )
        val missingAds = requiredAds - matched
        if (missingAds.isNotEmpty()) {
            throw PatchException(
                "Disable ads: missing ad method(s) in the hardened DEX payload: ${missingAds.joinToString()}",
            )
        }
    }
    if (options.enableProFeatures || options.enableThemes) {
        if (PayloadReplacement.PRO_CHECK !in matched) {
            throw PatchException(
                "Remove feature restrictions: no professional-permission check matched in the hardened DEX payload",
            )
        }
    }
    if (options.enableThemes && PayloadReplacement.THEME_IS_LOCKED !in matched) {
        throw PatchException(
            "Unlock themes: no theme-lock method matched in the hardened DEX payload",
        )
    }
    if (options.enableAiProfessional && PayloadReplacement.AI_PROFESSIONAL !in matched) {
        throw PatchException(
            "Unlock AI Professional: no AI entitlement method matched in the hardened DEX payload",
        )
    }
    if (options.enableExtraPanel) {
        val required = setOf(
            PayloadReplacement.AD_FREE_CHECK,
            PayloadReplacement.PRO_CHECK,
            PayloadReplacement.ADMOB_IN_NO_AD,
            PayloadReplacement.ADMOB_CAN_REQUEST_ADS,
            PayloadReplacement.AI_PROFESSIONAL,
            PayloadReplacement.THEME_IS_LOCKED,
            PayloadReplacement.EXTRA_MORE_ROW,
        )
        val missing = required - matched
        if (missing.isNotEmpty()) {
            throw PatchException(
                "Extra panel: missing runtime toggle target(s) in the hardened DEX payload: ${missing.joinToString()}",
            )
        }
    }
}

private val DEX_METADATA_ENTRY_REGEX =
    Regex(""""name":"([^"]+)","sha256":"[0-9a-fA-F]+","bytes":\d+""")

internal fun rewriteMetadataJson(metadataText: String, patchedByName: Map<String, ByteArray>): String {
    val matchedNames = mutableSetOf<String>()
    val updated = DEX_METADATA_ENTRY_REGEX.replace(metadataText) { match ->
        val name = match.groupValues[1]
        val patched = patchedByName[name] ?: return@replace match.value
        if (!matchedNames.add(name)) {
            throw PatchException("HTTP Sniffer: duplicate metadata.json entry for $name")
        }
        "\"name\":\"$name\",\"sha256\":\"${sha256Hex(patched)}\",\"bytes\":${patched.size}"
    }
    if (matchedNames != patchedByName.keys) {
        val missing = patchedByName.keys - matchedNames
        throw PatchException(
            "HTTP Sniffer: metadata.json does not list every hardened DEX entry (missing: ${missing.joinToString()})",
        )
    }
    return updated
}

/**
 * Matches the VIP and security-check methods against a plain dexlib2 [Method],
 * for entries that only exist inside the encrypted hardening payload and are
 * therefore invisible to the bytecode patcher.
 * Only the replacements enabled by the selected patches are applied.
 */
private fun booleanRewrite(method: Method, kind: PayloadReplacement, options: PayloadOptions,
    flagName: String, forcedValue: Int): MethodRewrite {
    if (options.enableExtraPanel) {
        return MethodRewrite(listOf(extraPanelBooleanMethod(method, flagName, forcedValue)), kind)
    }
    return MethodRewrite(listOf(booleanMethod(method, forcedValue)), kind)
}

private fun replacementMethod(classDef: ClassDef, method: Method,
    classesByType: Map<String, ClassDef>, options: PayloadOptions): MethodRewrite? {
    val implementation = method.implementation ?: return null
    val adsActive = options.enableDisableAds || options.enableExtraPanel
    val proActive = options.enableProFeatures || options.enableThemes || options.enableExtraPanel
    val themesActive = options.enableThemes || options.enableExtraPanel
    val aiActive = options.enableAiProfessional || options.enableExtraPanel

    if (options.enableVip && classDef.type == VIP_CONFIG_CLASS && method.parameterTypes.isEmpty()) {
        val isPublicFinal = AccessFlags.PUBLIC.isSet(method.accessFlags) && AccessFlags.FINAL.isSet(method.accessFlags)
        if (isPublicFinal && method.returnType == "Z") {
            val fields = fieldNames(method)
            val noMethodCall = !hasMethodCall(method)
            val vipKind = when {
                fields == listOf("isVipUser") && noMethodCall -> PayloadReplacement.VIP_IS_USER
                noMethodCall &&
                    "isVipUser" in fields &&
                    "vipType" in fields &&
                    "PERMANENT" in fields &&
                    "vipExpireTime" !in fields -> PayloadReplacement.VIP_IS_PERMANENT_VALID

                "isVipUser" in fields && "vipType" in fields && "vipExpireTime" in fields -> PayloadReplacement.VIP_IS_VALID
                else -> null
            }
            if (vipKind != null) {
                return MethodRewrite(listOf(booleanMethod(method, 1)), vipKind)
            }
        }
        if (isPublicFinal) {
            vipTypeMethod(method, classDef)?.let { return MethodRewrite(listOf(it), PayloadReplacement.VIP_GET_TYPE) }
        }
    }

    val isSecurityCheck = options.enableSecurityCheck &&
        method.returnType == "Z" &&
        AccessFlags.PUBLIC.isSet(method.accessFlags) &&
        AccessFlags.STATIC.isSet(method.accessFlags) &&
        method.parameterTypes.firstOrNull() == "Landroid/app/Activity;" &&
        implementation.instructions.any { instruction ->
            instruction is ReferenceInstruction &&
                (instruction.reference as? StringReference)?.string
                    ?.contains("SecurityCheckManager not initialized") == true
        }
    if (isSecurityCheck) {
        return MethodRewrite(listOf(booleanMethod(method, 0)), PayloadReplacement.SECURITY_CHECK)
    }

    // jw1's tier helpers are the single source for ad-free/professional checks.
    if (method.parameterTypes.isEmpty() && method.returnType == "Z" &&
        AccessFlags.PUBLIC.isSet(method.accessFlags) && AccessFlags.STATIC.isSet(method.accessFlags)) {
        val strings = stringConstants(method)
        if (adsActive && strings.any { "hasRealAdFreePermission" in it }) {
            return booleanRewrite(method, PayloadReplacement.AD_FREE_CHECK, options, "FLAG_BLOCK_ADS", 1)
        }
        if (proActive && strings.any { "hasProfessionalPermission" in it }) {
            return booleanRewrite(method, PayloadReplacement.PRO_CHECK, options,
                "FLAG_UNLOCK_FEATURES", 1)
        }
    }

    if (adsActive && classDef.type == AD_MOB_MANAGER_CLASS &&
        method.parameterTypes.isEmpty() && method.returnType == "Z" &&
        AccessFlags.PUBLIC.isSet(method.accessFlags)) {
        when (method.name) {
            "inNoAd" -> return booleanRewrite(method, PayloadReplacement.ADMOB_IN_NO_AD, options,
                "FLAG_BLOCK_ADS", 1)
            "canRequestAds" -> return booleanRewrite(method, PayloadReplacement.ADMOB_CAN_REQUEST_ADS, options,
                "FLAG_BLOCK_ADS", 0)
        }
    }

    if (themesActive && method.parameterTypes.isEmpty() && method.returnType == "Z" &&
        !AccessFlags.STATIC.isSet(method.accessFlags) && isThemeEnum(classDef) &&
        hasFieldReference(method, classDef.type, "CLASSIC")) {
        return booleanRewrite(method, PayloadReplacement.THEME_IS_LOCKED, options, "FLAG_UNLOCK_THEMES", 0)
    }

    if (aiActive && method.parameterTypes.isEmpty() &&
        !AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType.startsWith("L")) {
        val shape = aiEntitlementShape(classesByType, method)
        if (shape != null) {
            val methodRefs = methodReferences(method)
            val readsVipConfig = methodRefs.any { it.definingClass == VIP_CONFIG_CLASS }
            if (readsVipConfig) {
                if (options.enableExtraPanel) {
                    return MethodRewrite(listOf(extraPanelAiMethod(method, shape)),
                        PayloadReplacement.AI_PROFESSIONAL)
                }
                return MethodRewrite(listOf(aiProfessionalMethod(method, shape)),
                    PayloadReplacement.AI_PROFESSIONAL)
            }
        }
    }

    return null
}

private fun copyWithImplementation(method: Method,
    implementation: ImmutableMethodImplementation): ImmutableMethod =
    ImmutableMethod(
        method.definingClass,
        method.name,
        method.parameters,
        method.returnType,
        method.accessFlags,
        method.annotations,
        method.hiddenApiRestrictions,
        implementation,
    )

private fun extraPanelHookMethod(classDef: ClassDef, method: Method,
    options: PayloadOptions): Pair<ImmutableMethod, PayloadReplacement>? {
    if (!options.enableExtraPanel) return null
    val implementation = method.implementation ?: return null

    if (classDef.type == MORE_PAGE_CLASS && method.name == "D0" &&
        method.parameterTypes == listOf("Lo/ms7;") && method.returnType == "V") {
        val mutable = MutableMethodImplementation(implementation)
        val instructions = mutable.getInstructions()
        var targetIndex = -1
        var listRegister = -1
        for (index in instructions.indices) {
            val instruction = instructions[index]
            if (instruction.opcode != Opcode.IPUT_OBJECT) continue
            val fieldRef = (instruction as? ReferenceInstruction)?.reference as? FieldReference ?: continue
            if (fieldRef.definingClass == MORE_PAGE_CLASS && fieldRef.name == "d0") {
                targetIndex = index
                listRegister = (instruction as TwoRegisterInstruction).registerA
                break
            }
        }
        if (targetIndex < 0) {
            throw PatchException("Extra panel: could not find More-page row list assignment")
        }
        val call = BuilderInstruction35c(
            Opcode.INVOKE_STATIC,
            1,
            listRegister,
            0,
            0,
            0,
            0,
            ImmutableMethodReference(
                EXTRA_PANEL_HELPER_CLASS,
                "append",
                listOf("Ljava/util/ArrayList;"),
                "V",
            ),
        )
        mutable.addInstruction(targetIndex + 1, call)
        return copyWithImplementation(method, ImmutableMethodImplementation.of(mutable)!!) to
            PayloadReplacement.EXTRA_MORE_ROW
    }

    return null
}

private fun extraPanelActionClass(): ImmutableClassDef {
    val objectInit = ImmutableMethodReference("Ljava/lang/Object;", "<init>", emptyList(), "V")
    val selfInit = ImmutableMethodReference(EXTRA_PANEL_HELPER_CLASS, "<init>", emptyList(), "V")
    val constructorImpl = ImmutableMethodImplementation(
        1,
        listOf(
            ImmutableInstruction35c(Opcode.INVOKE_DIRECT, 1, 0, 0, 0, 0, 0, objectInit),
            ImmutableInstruction10x(Opcode.RETURN_VOID),
        ),
        emptyList<ImmutableTryBlock>(),
        emptyList<ImmutableDebugItem>(),
    )
    val constructor = ImmutableMethod(
        EXTRA_PANEL_HELPER_CLASS,
        "<init>",
        emptyList<ImmutableMethodParameter>(),
        "V",
        AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
        emptySet(),
        emptySet(),
        constructorImpl,
    )

    val rowFactory = ImmutableMethodReference(
        "Lo/n85;",
        "a",
        listOf("Ljava/lang/String;", "Lo/k63;", "Lo/bg4;", "I"),
        "Lo/p85;",
    )
    val integerValueOf = ImmutableMethodReference(
        "Ljava/lang/Integer;",
        "valueOf",
        listOf("I"),
        "Ljava/lang/Integer;",
    )
    val rowIconField = ImmutableFieldReference("Lo/p85;", "e", "Ljava/lang/Integer;")
    val listAdd = ImmutableMethodReference(
        "Ljava/util/ArrayList;",
        "add",
        listOf("Ljava/lang/Object;"),
        "Z",
    )
    val appendImpl = ImmutableMethodImplementation(
        5,
        listOf(
            ImmutableInstruction21c(
                Opcode.NEW_INSTANCE,
                1,
                ImmutableTypeReference(EXTRA_PANEL_HELPER_CLASS),
            ),
            ImmutableInstruction35c(Opcode.INVOKE_DIRECT, 1, 1, 0, 0, 0, 0, selfInit),
            ImmutableInstruction21c(
                Opcode.CONST_STRING,
                0,
                ImmutableStringReference(EXTRA_PANEL_ROW_LABEL),
            ),
            ImmutableInstruction11n(Opcode.CONST_4, 2, 0),
            ImmutableInstruction11n(Opcode.CONST_4, 3, 4),
            ImmutableInstruction35c(Opcode.INVOKE_STATIC, 4, 0, 1, 2, 3, 0, rowFactory),
            ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
            ImmutableInstruction31i(Opcode.CONST, 1, 0x7f08018f),
            ImmutableInstruction35c(Opcode.INVOKE_STATIC, 1, 1, 0, 0, 0, 0, integerValueOf),
            ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 1),
            ImmutableInstruction22c(Opcode.IPUT_OBJECT, 1, 0, rowIconField),
            ImmutableInstruction35c(Opcode.INVOKE_VIRTUAL, 2, 4, 0, 0, 0, 0, listAdd),
            ImmutableInstruction11x(Opcode.MOVE_RESULT, 1),
            ImmutableInstruction10x(Opcode.RETURN_VOID),
        ),
        emptyList<ImmutableTryBlock>(),
        emptyList<ImmutableDebugItem>(),
    )
    val append = ImmutableMethod(
        EXTRA_PANEL_HELPER_CLASS,
        "append",
        listOf(ImmutableMethodParameter("Ljava/util/ArrayList;", null, null)),
        "V",
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        emptySet(),
        emptySet(),
        appendImpl,
    )

    val showCurrent = ImmutableMethodReference(EXTRA_ENTRY_CLASS, "showCurrent", emptyList(), "V")
    val unitField = ImmutableFieldReference("Lo/im7;", "a", "Lo/im7;")
    val invokeImpl = ImmutableMethodImplementation(
        2,
        listOf(
            ImmutableInstruction35c(Opcode.INVOKE_STATIC, 0, 0, 0, 0, 0, 0, showCurrent),
            ImmutableInstruction21c(Opcode.SGET_OBJECT, 0, unitField),
            ImmutableInstruction11x(Opcode.RETURN_OBJECT, 0),
        ),
        emptyList<ImmutableTryBlock>(),
        emptyList<ImmutableDebugItem>(),
    )
    val invoke = ImmutableMethod(
        EXTRA_PANEL_HELPER_CLASS,
        "invoke",
        emptyList<ImmutableMethodParameter>(),
        "Ljava/lang/Object;",
        AccessFlags.PUBLIC.value,
        emptySet(),
        emptySet(),
        invokeImpl,
    )

    return ImmutableClassDef(
        EXTRA_PANEL_HELPER_CLASS,
        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
        "Ljava/lang/Object;",
        listOf("Lo/k63;"),
        "ExtraPanelAction.java",
        emptySet(),
        emptyList<ImmutableField>(),
        listOf(constructor, append, invoke),
    )
}

internal data class DexPatchResult(val bytes: ByteArray, val matched: Set<PayloadReplacement>)

internal fun patchDexBytes(bytes: ByteArray, options: PayloadOptions = PayloadOptions()): DexPatchResult {
    val inFile = Files.createTempFile("httpmock-in-", ".dex").toFile()
    var outFile: java.io.File? = null
    try {
        inFile.writeBytes(bytes)
        val dexFile = DexFileFactory.loadDexFile(inFile, null)
        val classesByType = dexFile.classes.associateBy { it.type }
        var changed = false
        val matched = mutableSetOf<PayloadReplacement>()
        val newClasses = mutableListOf<ImmutableClassDef>()
        var extraPanelHelperAdded = false

        for (classDef in dexFile.classes) {
            var classChanged = false
            val newMethods = classDef.methods.flatMap { method ->
                val rewrite = replacementMethod(classDef, method, classesByType, options)
                    ?.let { Pair(it.methods, it.kind) }
                    ?: extraPanelHookMethod(classDef, method, options)
                        ?.let { Pair(listOf(it.first), it.second) }
                if (rewrite != null) {
                    classChanged = true
                    matched.add(rewrite.second)
                    rewrite.first
                } else {
                    listOf(ImmutableMethod.of(method))
                }
            }
            val mappedClass = if (!classChanged) {
                ImmutableClassDef.of(classDef)
            } else {
                ImmutableClassDef(classDef.type, classDef.accessFlags, classDef.superclass, classDef.interfaces,
                    classDef.sourceFile, classDef.annotations, classDef.fields, newMethods)
            }
            if (classChanged) changed = true
            newClasses.add(mappedClass)

            if (options.enableExtraPanel && classDef.type == MORE_PAGE_CLASS && !extraPanelHelperAdded) {
                if (EXTRA_PANEL_HELPER_CLASS !in classesByType) {
                    newClasses.add(extraPanelActionClass())
                    changed = true
                }
                extraPanelHelperAdded = true
            }
        }
        if (!changed) return DexPatchResult(bytes, matched)

        outFile = Files.createTempFile("httpmock-out-", ".dex").toFile()
        DexFileFactory.writeDexFile(outFile.absolutePath, ImmutableDexFile(dexFile.opcodes, newClasses))
        return DexPatchResult(outFile.readBytes(), matched)
    } finally {
        inFile.delete()
        outFile?.delete()
    }
}

/**
 * Process-wide synchronized registry for the hardened-payload replacements the
 * selected patches asked for. The workspace patch resets it in `execute`,
 * dependent patches register in their own `execute`, and the workspace `finalize`
 * (which Morphe runs last, in reverse execution order) applies everything in a
 * single decrypt/re-encrypt pass. Morphe runs each patch job in its own JVM
 * process while coroutine resumption can hop dispatcher threads between
 * `execute` and `finalize`, so the session must remain shared across threads
 * under [lock] rather than `ThreadLocal`.
 */
internal object HttpMockPayloadWorkspace {
    private class Session {
        var vipEnabled = false
        var securityCheckEnabled = false
        var disableAdsEnabled = false
        var proFeaturesEnabled = false
        var aiProfessionalEnabled = false
        var themesEnabled = false
        var extraPanelEnabled = false
    }

    private val lock = Any()

    @Volatile
    private var session: Session? = null

    private fun currentLocked(): Session = session ?: throw PatchException(
        "HttpMockPayloadWorkspace accessed outside an active patch run " +
            "(httpMockPayloadWorkspacePatch did not execute).",
    )

    fun reset() = synchronized(lock) {
        session = Session()
    }

    fun clear() = synchronized(lock) {
        session = null
    }

    fun enableVip() = synchronized(lock) {
        currentLocked().vipEnabled = true
    }

    fun enableSecurityCheckBypass() = synchronized(lock) {
        currentLocked().securityCheckEnabled = true
    }

    fun enableDisableAds() = synchronized(lock) {
        currentLocked().disableAdsEnabled = true
    }

    fun enableProFeatures() = synchronized(lock) {
        currentLocked().proFeaturesEnabled = true
    }

    fun enableAiProfessional() = synchronized(lock) {
        currentLocked().aiProfessionalEnabled = true
    }

    fun enableThemes() = synchronized(lock) {
        currentLocked().themesEnabled = true
    }

    fun enableExtraPanel() = synchronized(lock) {
        currentLocked().extraPanelEnabled = true
    }

    fun snapshotEnabledReplacements(): PayloadOptions = synchronized(lock) {
        val active = currentLocked()
        PayloadOptions(
            enableVip = active.vipEnabled,
            enableSecurityCheck = active.securityCheckEnabled,
            enableDisableAds = active.disableAdsEnabled,
            enableProFeatures = active.proFeaturesEnabled,
            enableAiProfessional = active.aiProfessionalEnabled,
            enableThemes = active.themesEnabled,
            enableExtraPanel = active.extraPanelEnabled,
        )
    }
}

/**
 * Internal workspace patch for HTTP Sniffer 3.1.2's aiaso hardening: the real
 * dex files are AES-GCM encrypted in `assets/aiaso_hardening/payload.bin`
 * (a zip of classes.dex, classes2.dex and classes3.dex; see
 * `com.aiaso.hardening.RuntimeLoader` in the stub dex and the per-dex
 * SHA-256 hashes in `metadata.json`). The bytecode patcher only sees the
 * small stub dex, so this patch decrypts the payload, applies the
 * replacements the selected patches registered (VIP methods and/or the
 * security-check method), re-encrypts with a fresh IV and refreshes the
 * metadata hashes the loader verifies at startup — all in one pass.
 */
internal val httpMockPayloadWorkspacePatch = patch {
    execute {
        HttpMockPayloadWorkspace.reset()
    }

    finalize {
        try {
            val options = HttpMockPayloadWorkspace.snapshotEnabledReplacements()
            if (!options.anyEnabled) return@finalize

            val key = resourceFile(HARDENING_DIR + "key.bin").readBytes()
            val payloadFile = resourceFile(HARDENING_DIR + "payload.bin")
            val metadataFile = resourceFile(HARDENING_DIR + "metadata.json")
            val payload = payloadFile.readBytes()
            if (key.size != 32 || payload.size < 28) {
                throw PatchException("HTTP Sniffer: invalid hardening payload")
            }

            val decryptCipher = Cipher.getInstance("AES/GCM/NoPadding")
            decryptCipher.init(Cipher.DECRYPT_MODE,
                SecretKeySpec(key, "AES"), GCMParameterSpec(128, payload.copyOfRange(0, 12)))
            val zipBytes = decryptCipher.doFinal(payload, 12, payload.size - 12)

            val dexEntries = mutableListOf<Pair<String, ByteArray>>()
            ZipInputStream(ByteArrayInputStream(zipBytes)).use { input ->
                var entry = input.nextEntry
                while (entry != null) {
                    dexEntries.add(entry.name to input.readBytes())
                    entry = input.nextEntry
                }
            }
            if (dexEntries.isEmpty() || dexEntries.any { !it.first.matches(Regex("classes\\d*\\.dex")) }) {
                throw PatchException("HTTP Sniffer: unexpected hardening payload contents")
            }

            val matched = mutableSetOf<PayloadReplacement>()
            val patchedEntries = dexEntries.map { (name, bytes) ->
                val result = patchDexBytes(bytes, options)
                matched.addAll(result.matched)
                name to result.bytes
            }
            validatePayloadMatches(matched, options)

            val zipOut = ByteArrayOutputStream()
            ZipOutputStream(zipOut).use { output ->
                patchedEntries.forEach { (name, bytes) ->
                    output.putNextEntry(ZipEntry(name))
                    output.write(bytes)
                    output.closeEntry()
                }
            }

            // Validate and build the updated metadata before mutating payload.bin so a
            // metadata mismatch never leaves payload.bin out of sync with metadata.json.
            val updatedMetadata = rewriteMetadataJson(metadataFile.readText(), patchedEntries.toMap())

            val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
            val encryptCipher = Cipher.getInstance("AES/GCM/NoPadding")
            encryptCipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(128, iv))
            payloadFile.writeBytes(iv + encryptCipher.doFinal(zipOut.toByteArray()))
            metadataFile.writeText(updatedMetadata)
        } finally {
            HttpMockPayloadWorkspace.clear()
        }
    }
}
