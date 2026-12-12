/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/shared/LocketPolicyKernel.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Declarative clean-room DEX + HBC v96 policy kernel for Locket

package app.zaxor.patches.locket.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Clean-room declarative DEX + Hermes HBC v96 policy kernel for Locket Widget.
 *
 * Centralizes feature registration, single-pass HBC mutation queuing, high-register-safe DEX
 * parameter/return guards, and structural package-prefix anchor resolution so individual Locket
 * patches declare pure policy intent with zero hardcoded obfuscated class names.
 */
internal object LocketPolicyKernel {

    /**
     * Registers a DEX/runtime-backed [featureId] in `MainApplication` via KazeXor's unified policy kernel.
     */
    fun bindFeaturePolicy(featureId: String) {
        markFeatureAppliedInMainApplication(featureId)
    }

    /**
     * Registers [featureId] and persists one or more `(optionId to optionValue)` defaults in `MainApplication`.
     */
    fun bindFeatureOptionsPolicy(
        featureId: String,
        vararg defaults: Pair<String, String>,
    ) {
        markFeatureAppliedInMainApplication(featureId)
        for ((optionId, optionValue) in defaults) {
            applyPatchDefaultInMainApplication(optionId, optionValue)
        }
    }

    /**
     * Registers [featureId] in `MainApplication` and queues one or more single-pass HBC v96 mutations.
     */
    fun bindHermesPolicy(
        featureId: String,
        label: String,
        vararg mutations: HermesMutation,
    ) {
        markFeatureAppliedInMainApplication(featureId)
        if (mutations.isNotEmpty()) {
            queueBundleMutations(label, *mutations)
        }
    }

    /**
     * Registers [featureId], persists default [optionId] = [optionValue], and queues HBC v96 mutations.
     */
    fun bindHermesOptionPolicy(
        featureId: String,
        optionId: String,
        optionValue: String,
        label: String,
        vararg mutations: HermesMutation,
    ) {
        markFeatureAppliedInMainApplication(featureId)
        applyPatchDefaultInMainApplication(optionId, optionValue)
        if (mutations.isNotEmpty()) {
            queueBundleMutations(label, *mutations)
        }
    }

    /**
     * Registers [featureId], persists multiple `(optionId to optionValue)` defaults, and queues single-pass HBC v96 mutations.
     */
    fun bindHermesMultiOptionPolicy(
        featureId: String,
        defaults: List<Pair<String, String>>,
        label: String,
        vararg mutations: HermesMutation,
    ) {
        markFeatureAppliedInMainApplication(featureId)
        for ((optionId, optionValue) in defaults) {
            applyPatchDefaultInMainApplication(optionId, optionValue)
        }
        if (mutations.isNotEmpty()) {
            queueBundleMutations(label, *mutations)
        }
    }

    /**
     * Registers [featureId], queues HBC v96 mutations, and guards a DEX void entry point via [fingerprint].
     */
    fun bindHermesWithDexVoidGuard(
        featureId: String,
        label: String,
        fingerprint: Fingerprint,
        vararg mutations: HermesMutation,
    ) {
        bindHermesPolicy(featureId, label, *mutations)
        fingerprint.methodOrNull?.guardVoidEarly(featureId)
    }

    /**
     * Registers [featureId] and ensures camera viewfinder preview-grid and/or main-activity touch
     * dispatchers are hooked once.
     */
    fun bindViewfinderSurfacePolicy(
        featureId: String,
        hookPreviewGrid: Boolean = true,
        hookMainActivityTouch: Boolean = true,
    ) {
        markFeatureAppliedInMainApplication(featureId)
        if (hookPreviewGrid) {
            runCatching { mutableClassDefBy(PREVIEW_VIEW_MANAGER_CLASS) }.getOrNull()
                ?.let { ensurePreviewGridDrawableHooked(it) }
        }
        if (hookMainActivityTouch) {
            ensureMainActivityTouchHooked(resolveMainActivityClass())
        }
    }

    /**
     * Computes the Dalvik parameter register name (`pN`) of the first `Z` parameter in [parameterTypes],
     * accounting for static vs instance `this` slot and 2-word `J`/`D` parameters. Returns `null` if absent.
     */
    fun resolveFirstBooleanParamRegister(
        isStatic: Boolean,
        parameterTypes: List<String>,
    ): String? {
        var wordOffset = 0
        for (desc in parameterTypes) {
            if (desc == "Z") {
                val thisOffset = if (isStatic) 0 else 1
                return "p${thisOffset + wordOffset}"
            }
            wordOffset += if (desc == "J" || desc == "D") 2 else 1
        }
        return null
    }

    /**
     * Prepends a high-register-safe live guard to [method] that zeroes its first `boolean` parameter
     * (`const/16 pN, 0x0`) whenever `LocketPatchesSettings.isActive(featureId)` returns `true`.
     */
    fun bindZeroedBooleanParameterGuard(
        method: MutableMethod,
        featureId: String,
        skipLabel: String,
    ) {
        val boolParamReg = resolveFirstBooleanParamRegister(
            isStatic = AccessFlags.STATIC.isSet(method.accessFlags),
            parameterTypes = method.parameterTypes.map(CharSequence::toString),
        ) ?: throw PatchException(
            "Method ${method.definingClass}->${method.name} lacks boolean parameter for $featureId",
        )
        if (method.localRegisterCount() < 1) {
            throw PatchException(
                "Method ${method.definingClass}->${method.name} needs >= 1 local register for $featureId",
            )
        }
        method.addInstructions(
            0,
            """
                const-string v0, "$featureId"
                invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :$skipLabel
                const/16 $boolParamReg, 0x0
                :$skipLabel
            """.trimIndent(),
        )
    }

    /**
     * Structurally locates a composer method under [packagePrefix] returning [composerReturnType]
     * containing [anchorString], resolves the unique zero-arg object-array getter (`()[L...`) it invokes,
     * and returns that mutable getter method — eliminating hardcoded R8 class names.
     */
    fun resolveSingleArrayGetterByAnchor(
        packagePrefix: String,
        composerReturnType: String,
        anchorString: String,
        description: String,
    ): MutableMethod {
        val candidateRefs = linkedSetOf<MethodReference>()
        var matchedComposers = 0
        classDefForEach { cls ->
            if (!cls.type.startsWith(packagePrefix)) return@classDefForEach
            for (m in cls.methods) {
                if (m.returnType != composerReturnType) continue
                val insns = m.implementation?.instructions?.toList() ?: continue
                val hasAnchor = insns.any { ins ->
                    (ins.opcode == Opcode.CONST_STRING || ins.opcode == Opcode.CONST_STRING_JUMBO) &&
                        ((ins as ReferenceInstruction).reference as? StringReference)?.string == anchorString
                }
                if (!hasAnchor) continue
                matchedComposers++
                for (ins in insns) {
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.name != "<init>" && ref.parameterTypes.isEmpty() && ref.returnType.startsWith("[L")) {
                        candidateRefs += ref
                    }
                }
            }
        }
        if (matchedComposers == 0) {
            throw PatchException("$description: no composer under $packagePrefix matched '$anchorString'")
        }
        val distinct = candidateRefs.distinctBy { "${it.definingClass}->${it.name}${it.returnType}" }
        if (distinct.size != 1) {
            throw PatchException("$description: expected 1 array getter, found ${distinct.size}")
        }
        val targetRef = distinct.single()
        val targetClass = mutableClassDefBy(targetRef.definingClass)
        return targetClass.methods.firstOrNull { method ->
            method.name == targetRef.name &&
                method.parameterTypes.isEmpty() &&
                method.returnType == targetRef.returnType
        } ?: throw PatchException(
            "$description: unable to locate mutable getter ${targetRef.definingClass}->${targetRef.name}()${targetRef.returnType}",
        )
    }
}
