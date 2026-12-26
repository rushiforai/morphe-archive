/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/ZaloRemoteConfigPatch.kt
// Kotlin / Morphe Patcher 2.x / structural central Remote Config & Legacy Prefs engine

package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.util.WeakHashMap

/** Capability bits matching `ZaloRemoteConfig.CAP_*` constants in the Zalo Java extension. */
internal object RemoteConfigCap {
    const val ADS = 1 shl 0
    const val ZSTYLE = 1 shl 1
    const val ZCLOUD = 1 shl 2
    const val TOOLTIPS = 1 shl 3
    const val TRACKERS = 1 shl 4
    const val HIDDEN_LAB = 1 shl 5
}

private val remoteConfigCapsByRun = WeakHashMap<PackageMetadata, Int>()

internal fun registerRemoteConfigCapability(capBit: Int) {
    synchronized(remoteConfigCapsByRun) {
        val current = remoteConfigCapsByRun[packageMetadata] ?: 0
        remoteConfigCapsByRun[packageMetadata] = current or capBit
    }
}

private fun currentRemoteConfigCapabilities(): Int =
    synchronized(remoteConfigCapsByRun) { remoteConfigCapsByRun[packageMetadata] ?: 0 }

/** Structural anchor for Zalo's static Remote Config facade (`init with uid=` is unique across all DEX files). */
private object RemoteConfigFacadeInitFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    filters = listOf(string("init with uid=")),
)

/** Structural anchor for direct `boolean` Remote Config lookups (CameraX pair). */
private object CameraXConfigReaderFingerprint : Fingerprint(
    filters = listOf(
        string("platform@camera@enable_camera_x"),
        string("platform@camera@use_legacy_approach"),
    ),
    custom = { _, classDef -> !classDef.type.startsWith("Lapp/zaxor/") },
)

/** Structural anchor for legacy XML/DB boolean preference reader (`ENABLE_SUPPORT_HEIC_FORMAT`). */
private object LegacyHeicPrefReaderFingerprint : Fingerprint(
    filters = listOf(string("ENABLE_SUPPORT_HEIC_FORMAT")),
    custom = { _, classDef -> !classDef.type.startsWith("Lapp/zaxor/") },
)

/** Structural anchor for legacy XML/DB int preference reader (`CONFIG_AUTO_DOWNLOAD_HD`). */
private object LegacyAutoHdPrefReaderFingerprint : Fingerprint(
    filters = listOf(string("CONFIG_AUTO_DOWNLOAD_HD")),
    custom = { _, classDef -> !classDef.type.startsWith("Lapp/zaxor/") },
)

private enum class FilterTarget {
    INT,
    MQL_INT,
    BOOL,
    LONG,
    JSON,
    LEGACY_BOOL,
    LEGACY_INT,
}

/**
 * Wraps a static or final instance returning method [orig] on [cls] inside a verifier-safe
 * trampoline delegating to a `private` clone (`${orig.name}$zaxorOrig`) and filtering the returned
 * value through [ZALO_REMOTE_CONFIG]. Preserves all parameter registers cleanly without touching
 * R8-clobbered return sites inside the original body.
 */
private fun wrapReturningMethodWithFilter(
    cls: MutableClass,
    orig: MutableMethod,
    keyParamSlot: Int,
    filterTarget: FilterTarget,
): MutableMethod {
    val copyName = "${orig.name}\$zaxorOrig"
    cls.methods.firstOrNull { it.name == copyName && it.parameterTypes == orig.parameterTypes && it.returnType == orig.returnType }
        ?.let { return orig }

    val origImpl = checkNotNull(orig.implementation) {
        "Cannot wrap abstract method ${orig.definingClass}->${orig.name}"
    }
    val isStatic = AccessFlags.STATIC.isSet(orig.accessFlags)
    val copyFlags = if (isStatic) {
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value
    } else {
        AccessFlags.PRIVATE.value or AccessFlags.FINAL.value
    }
    val clonedParams = orig.parameters.map { ImmutableMethodParameter(it.type, it.annotations, it.name) }
    val origCopy = ImmutableMethod(
        orig.definingClass,
        copyName,
        clonedParams,
        orig.returnType,
        copyFlags,
        orig.annotations,
        orig.hiddenApiRestrictions,
        MutableMethodImplementation(origImpl),
    ).toMutable()

    val paramWords = (if (isStatic) 0 else 1) +
        orig.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
    val resWords = if (orig.returnType == "J" || orig.returnType == "D") 2 else 1
    val totalRegs = resWords + paramWords
    check(totalRegs <= 16) {
        "Remote Config wrapper register overflow ($totalRegs) on ${orig.definingClass}->${orig.name}"
    }
    check(keyParamSlot in 0 until paramWords) {
        "Invalid keyParamSlot $keyParamSlot for paramWords=$paramWords on ${orig.definingClass}->${orig.name}"
    }

    val paramDesc = orig.parameterTypes.joinToString("")
    val invokeOrig = if (isStatic) {
        "invoke-static/range {p0 .. p${paramWords - 1}}, ${orig.definingClass}->$copyName($paramDesc)${orig.returnType}"
    } else {
        "invoke-direct/range {p0 .. p${paramWords - 1}}, ${orig.definingClass}->$copyName($paramDesc)${orig.returnType}"
    }

    val filterAndReturnSmali = when (filterTarget) {
        FilterTarget.INT -> """
            move-result v0
            invoke-static {p$keyParamSlot, v0}, $ZALO_REMOTE_CONFIG->filterInt(Ljava/lang/String;I)I
            move-result v0
            return v0
        """.trimIndent()
        FilterTarget.MQL_INT -> """
            move-result v0
            invoke-static {p$keyParamSlot, v0}, $ZALO_REMOTE_CONFIG->filterMqlInt(Ljava/lang/String;I)I
            move-result v0
            return v0
        """.trimIndent()
        FilterTarget.BOOL -> """
            move-result v0
            invoke-static {p$keyParamSlot, v0}, $ZALO_REMOTE_CONFIG->filterBool(Ljava/lang/String;Z)Z
            move-result v0
            return v0
        """.trimIndent()
        FilterTarget.LONG -> """
            move-result-wide v0
            invoke-static {p$keyParamSlot, v0, v1}, $ZALO_REMOTE_CONFIG->filterLong(Ljava/lang/String;J)J
            move-result-wide v0
            return-wide v0
        """.trimIndent()
        FilterTarget.JSON -> """
            move-result-object v0
            invoke-static {p$keyParamSlot, v0}, $ZALO_REMOTE_CONFIG->filterJson(Ljava/lang/String;Lorg/json/JSONObject;)Lorg/json/JSONObject;
            move-result-object v0
            return-object v0
        """.trimIndent()
        FilterTarget.LEGACY_BOOL -> """
            move-result v0
            invoke-static {p$keyParamSlot, v0}, $ZALO_REMOTE_CONFIG->filterLegacyBool(Ljava/lang/String;Z)Z
            move-result v0
            return v0
        """.trimIndent()
        FilterTarget.LEGACY_INT -> """
            move-result v0
            invoke-static {p$keyParamSlot, v0}, $ZALO_REMOTE_CONFIG->filterLegacyInt(Ljava/lang/String;I)I
            move-result v0
            return v0
        """.trimIndent()
    }

    val wrapper = ImmutableMethod(
        orig.definingClass,
        orig.name,
        clonedParams,
        orig.returnType,
        orig.accessFlags,
        orig.annotations,
        orig.hiddenApiRestrictions,
        MutableMethodImplementation(totalRegs),
    ).toMutable()
    wrapper.addInstructions(
        0,
        """
            $invokeOrig
            $filterAndReturnSmali
        """.trimIndent(),
    )

    cls.methods.remove(orig)
    cls.methods.add(origCopy)
    cls.methods.add(wrapper)
    return wrapper
}

private fun bakeIntStub(classType: String, name: String, value: Int) {
    val stub = mutableClassDefBy(classType).methods.single {
        it.name == name && it.parameterTypes.isEmpty() && it.returnType == "I"
    }
    val implementation = stub.implementation!!
    check(implementation.registerCount >= 1) { "$classType->$name has no register for baked int" }
    repeat(implementation.instructions.size) { implementation.removeInstruction(0) }
    stub.addInstructions(0, "const v0, 0x${Integer.toHexString(value)}\nreturn v0")
}

/**
 * Shared structural central Remote Config &amp; Legacy Preference hook patch.
 * Depended on by Package 1 (Hidden Zalo Features Lab) and Package 2 (Ads/zStyle/zCloud/Trackers).
 */
internal val zaloRemoteConfigPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        check(RemoteConfigFacadeInitFingerprint.matchAll(1..1).size == 1)
        val facadeType = RemoteConfigFacadeInitFingerprint.originalClassDef.type
        val facadeCls = mutableClassDefBy(facadeType)

        // 1. Static Remote Config facade getters (int, long, JSONObject)
        val facadeInt = facadeCls.methods.single {
            AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.returnType == "I" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "I")
        }
        val facadeLong = facadeCls.methods.single {
            AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.returnType == "J" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "J")
        }
        val facadeJson = facadeCls.methods.single {
            AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.returnType == "Lorg/json/JSONObject;" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Lorg/json/JSONObject;", "Ljava/lang/String;")
        }

        // Resolve core Remote Config store & its exact virtual methods directly from facade callees.
        val storeIntRef = facadeInt.implementation!!.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .single {
                it.returnType == "I" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "I")
            }
        val storeLongRef = facadeLong.implementation!!.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .single {
                it.definingClass == storeIntRef.definingClass &&
                    it.returnType == "J" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "J")
            }
        val storeJsonRef = facadeJson.implementation!!.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .single {
                it.definingClass == storeIntRef.definingClass &&
                    it.returnType == "Lorg/json/JSONObject;" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Lorg/json/JSONObject;", "Ljava/lang/String;")
            }

        val storeCls = mutableClassDefBy(storeIntRef.definingClass)
        val storeInt = storeCls.methods.single {
            it.name == storeIntRef.name &&
                it.returnType == "I" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "I")
        }
        val storeLong = storeCls.methods.single {
            it.name == storeLongRef.name &&
                it.returnType == "J" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "J")
        }
        val storeJson = storeCls.methods.single {
            it.name == storeJsonRef.name &&
                it.returnType == "Lorg/json/JSONObject;" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Lorg/json/JSONObject;", "Ljava/lang/String;")
        }

        // Resolve store's (String, Z)Z getter structurally via its log anchor or CameraX reader callee.
        val storeBool = storeCls.methods.singleOrNull { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "Z" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Z") &&
                m.implementation?.instructions?.any { ins ->
                    ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string == "getBool: value for "
                } == true
        } ?: run {
            val storeBoolRef = CameraXConfigReaderFingerprint.matchAll(1..8).firstNotNullOf { match ->
                match.originalMethod.implementation?.instructions
                    ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                    ?.firstOrNull {
                        it.definingClass == storeIntRef.definingClass &&
                            it.returnType == "Z" &&
                            it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Z")
                    }
            }
            storeCls.methods.single {
                it.name == storeBoolRef.name &&
                    it.returnType == "Z" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Z")
            }
        }

        // Resolve LevelDB direct int reader structurally from storeInt's virtual callee.
        val mqlIntRef = storeInt.implementation!!.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .single {
                it.definingClass != storeIntRef.definingClass &&
                    it.returnType == "I" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "I")
            }
        val mqlCls = mutableClassDefBy(mqlIntRef.definingClass)
        val mqlInt = mqlCls.methods.single {
            it.name == mqlIntRef.name &&
                it.returnType == "I" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "I")
        }

        val touched = mutableListOf<MutableMethod>()
        // Wrap facade methods (also catches early-startup calls while store field is still null).
        touched += wrapReturningMethodWithFilter(facadeCls, facadeInt, keyParamSlot = 0, FilterTarget.INT)
        touched += wrapReturningMethodWithFilter(facadeCls, facadeLong, keyParamSlot = 0, FilterTarget.LONG)
        touched += wrapReturningMethodWithFilter(facadeCls, facadeJson, keyParamSlot = 1, FilterTarget.JSON)
        // Wrap core store methods (catches direct store.p / store.j / store.s / store.q callers).
        touched += wrapReturningMethodWithFilter(storeCls, storeInt, keyParamSlot = 1, FilterTarget.INT)
        touched += wrapReturningMethodWithFilter(storeCls, storeBool, keyParamSlot = 1, FilterTarget.BOOL)
        touched += wrapReturningMethodWithFilter(storeCls, storeLong, keyParamSlot = 1, FilterTarget.LONG)
        touched += wrapReturningMethodWithFilter(storeCls, storeJson, keyParamSlot = 2, FilterTarget.JSON)
        // Wrap direct LevelDB int reader (narrowly filters platform@remote_config_log@enable).
        touched += wrapReturningMethodWithFilter(mqlCls, mqlInt, keyParamSlot = 1, FilterTarget.MQL_INT)

        // 2. Legacy XML/DB preference readers (HEIC, Feed Translate, Clone Group, Auto-Download HD).
        val legacyBoolRef = LegacyHeicPrefReaderFingerprint.matchAll(1..4).firstNotNullOfOrNull { match ->
            val insns = match.originalMethod.implementation?.instructions?.toList().orEmpty()
            val keyIdx = insns.indexOfFirst {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "ENABLE_SUPPORT_HEIC_FORMAT"
            }
            if (keyIdx < 0) null
            else (keyIdx + 1 until minOf(keyIdx + 8, insns.size)).firstNotNullOfOrNull { idx ->
                val ref = (insns[idx] as? ReferenceInstruction)?.reference as? MethodReference
                if (insns[idx].opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) &&
                    ref != null &&
                    ref.returnType == "Z" &&
                    ref.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Z", "Z", "Z")
                ) ref else null
            }
        }
        checkNotNull(legacyBoolRef) { "Could not structurally resolve legacy boolean preference reader via ENABLE_SUPPORT_HEIC_FORMAT" }
        val legacyPrefCls = mutableClassDefBy(legacyBoolRef.definingClass)
        val legacyBool = legacyPrefCls.methods.single {
            it.name == legacyBoolRef.name &&
                AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.returnType == "Z" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Z", "Z", "Z")
        }
        touched += wrapReturningMethodWithFilter(legacyPrefCls, legacyBool, keyParamSlot = 0, FilterTarget.LEGACY_BOOL)

        val legacyIntRef = LegacyAutoHdPrefReaderFingerprint.matchAll(1..4).firstNotNullOfOrNull { match ->
            val insns = match.originalMethod.implementation?.instructions?.toList().orEmpty()
            val keyIdx = insns.indexOfFirst {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "CONFIG_AUTO_DOWNLOAD_HD"
            }
            if (keyIdx < 0) null
            else (keyIdx + 1 until minOf(keyIdx + 8, insns.size)).firstNotNullOfOrNull { idx ->
                val ref = (insns[idx] as? ReferenceInstruction)?.reference as? MethodReference
                if (insns[idx].opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) &&
                    ref != null &&
                    ref.definingClass == legacyBoolRef.definingClass &&
                    ref.returnType == "I" &&
                    ref.parameterTypes.map(CharSequence::toString) == listOf("I", "Ljava/lang/String;", "Z")
                ) ref else null
            }
        }
        checkNotNull(legacyIntRef) { "Could not structurally resolve legacy int preference reader via CONFIG_AUTO_DOWNLOAD_HD" }
        val legacyInt = legacyPrefCls.methods.single {
            it.name == legacyIntRef.name &&
                AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.returnType == "I" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("I", "Ljava/lang/String;", "Z")
        }
        touched += wrapReturningMethodWithFilter(legacyPrefCls, legacyInt, keyParamSlot = 1, FilterTarget.LEGACY_INT)

        touched.forEach { m -> registerTouched(PatchId.CORE, m) }
    }

    finalize {
        val caps = currentRemoteConfigCapabilities()
        if (classDefBy(ZALO_REMOTE_CONFIG).methods.any { it.name == "bakedCapabilities" }) {
            bakeIntStub(ZALO_REMOTE_CONFIG, "bakedCapabilities", caps)
        }
    }
}

private object AboutVersionClick : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/view/View;"),
    filters = listOf(string("CONFIG_DEBUG_ENABLE_DEV_TOOLS")),
    custom = { method, cls -> method.name == "onClick" && cls.type.endsWith("/AboutView;") },
)

/** Match the final counter comparison, leaving unrelated developer controls untouched. */
private fun patchBuildInfoTap() {
    val method = AboutVersionClick.matchAll(1..1).single().method
    val code = checkNotNull(method.implementation).instructions.toList()
    val target = code.indices.single { i ->
        code[i].opcode == Opcode.CONST_CLASS &&
            ((code[i] as? ReferenceInstruction)?.reference as? TypeReference)?.type?.endsWith("/BuildInfoView;") == true
    }
    val compare = (maxOf(1, target - 12) until target).single { i ->
        code[i].opcode == Opcode.IF_NE && code[i - 1].opcode == Opcode.IGET
    }
    val branch = code[compare] as TwoRegisterInstruction
    val count = branch.registerA
    val limit = branch.registerB
    val read = code[compare - 1] as ReferenceInstruction
    val field = read.reference as FieldReference
    check(field.type == "I" && (read as TwoRegisterInstruction).registerA == count && count != limit)
    check((maxOf(1, compare - 40) until compare - 1).count { i ->
        code[i].opcode == Opcode.CONST_16 && (code[i] as NarrowLiteralInstruction).narrowLiteral == 10 &&
            (code[i] as OneRegisterInstruction).registerA == limit && code[i + 1].opcode == Opcode.IF_LT &&
            (code[i + 1] as TwoRegisterInstruction).registerB == limit &&
            (code[i - 1] as? ReferenceInstruction)?.reference == field
    } == 1) { "Unsupported About version counter" }
    method.addInstructions(compare, """
        invoke-static {v$count, v$limit}, $ZALO_REMOTE_CONFIG->buildInfoCount(II)I
        move-result v$count
    """.trimIndent())
    registerTouched(PatchId.HIDDEN_ZALO_FEATURES, method)
}

private const val ACCOUNT_LIMIT_KEY = "MAX_SWITCH_ACCOUNT"
private const val ACCOUNT_LIMIT = 10

private object AccountLimitFingerprint : Fingerprint(strings = listOf(ACCOUNT_LIMIT_KEY))

/** The host stores the server's account-switch cap and reads it where it blocks and where it explains. */
private fun raiseAccountLimit() {
    var raised = 0
    AccountLimitFingerprint.matchAll(1..8).forEach { match ->
        val method = match.method
        val code = checkNotNull(method.implementation).instructions.toList()
        val results = code.indices.filter { key ->
            ((code[key] as? ReferenceInstruction)?.reference as? StringReference)?.string == ACCOUNT_LIMIT_KEY
        }.mapNotNull { key ->
            val call = (key + 1 until minOf(key + 4, code.size - 1)).firstOrNull { index ->
                val ref = (code[index] as? ReferenceInstruction)?.reference as? MethodReference
                ref?.returnType == "I" &&
                    ref.parameterTypes.map(CharSequence::toString) == listOf("I", "Ljava/lang/String;", "Z")
            }
            call?.let { it + 1 }?.takeIf { code[it].opcode == Opcode.MOVE_RESULT }
        }
        results.sortedDescending().forEach { index ->
            val register = (code[index] as OneRegisterInstruction).registerA
            method.addInstructions(index + 1, "const/16 v$register, $ACCOUNT_LIMIT")
            registerTouched(PatchId.HIDDEN_ZALO_FEATURES, method)
            raised++
        }
    }
    check(raised == 2) { "Expected 2 account limit reads, found $raised" }
}

internal val hiddenZaloFeaturesPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch, zaloRemoteConfigPatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.HIDDEN_ZALO_FEATURES, selfReportedHook = true)
        patchBuildInfoTap()
        installViewerSpeed()
        raiseAccountLimit()
        registerRemoteConfigCapability(RemoteConfigCap.HIDDEN_LAB)
        attachZaxorSettings("attachHiddenZaloFeatures")
    }
}
