package dev.jason.gboardpatches.patches.gboard.shared

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableField
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardVersionBindings
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import java.util.WeakHashMap

internal fun interface GboardPointerOwnerTransformation {
    fun apply(
        ownerClass: MutableClass,
        selectedFeatures: Collection<GboardPointerOwnerFeatureSpec>,
        targets: GboardPointerTargets,
    )
}

internal enum class GboardPointerOwnerFeature {
    ENGLISH_QWERTY,
    LONG_PRESS_QUICK_ACTIONS,
    TOP_ROW_SWIPE,
    ZHUYIN_SLIDE,
    SWIPE_LEFT_DELETE,
}

internal data class GboardPointerOwnerFeatureSpec(
    val feature: GboardPointerOwnerFeature,
    val transformation: GboardPointerOwnerTransformationAdapter,
)

internal val GBOARD_POINTER_OWNER_COMPOSITION_ORDER = listOf(
    GboardPointerOwnerFeature.ENGLISH_QWERTY,
    GboardPointerOwnerFeature.LONG_PRESS_QUICK_ACTIONS,
    GboardPointerOwnerFeature.TOP_ROW_SWIPE,
    GboardPointerOwnerFeature.ZHUYIN_SLIDE,
    GboardPointerOwnerFeature.SWIPE_LEFT_DELETE,
)

internal fun interface GboardPointerOwnerTransformationAdapter {
    fun apply(context: GboardPointerOwnerTransformationContext)
}

internal val gboardPointerOwnerTransformation =
    GboardPointerOwnerTransformation { ownerClass, specs, targets ->
        if (specs.isEmpty()) return@GboardPointerOwnerTransformation
        val selected = specs.validatePointerOwnerSpecs()
        val plan = GboardPointerOwnerTransformationPlan.preflight(ownerClass, selected, targets)
        plan.commit()
    }

private data class GboardPointerOwnerTransformationPlan(
    val ownerClass: MutableClass,
    val committedFields: List<MutableField>?,
    val committedMethods: List<MutableMethod>?,
) {
    fun commit() {
        val fields = committedFields ?: return
        val methods = checkNotNull(committedMethods)
        val mutableFields = ownerClass.getMutableFields()
        mutableFields.clear()
        mutableFields.addAll(fields)
        // MutableClass caches static and instance field sets separately on first read.
        // Sync both caches, or a preflight copy can drop an added field from the written dex.
        ownerClass.getStaticFields().let { staticFields ->
            staticFields.clear()
            staticFields.addAll(fields.filter { field ->
                AccessFlags.STATIC.isSet(field.accessFlags)
            })
        }
        ownerClass.getInstanceFields().let { instanceFields ->
            instanceFields.clear()
            instanceFields.addAll(fields.filter { field ->
                !AccessFlags.STATIC.isSet(field.accessFlags)
            })
        }
        ownerClass.getMutableMethods().clear()
        ownerClass.getMutableMethods().addAll(methods)
    }

    companion object {
        fun preflight(
            ownerClass: MutableClass,
            selected: Map<GboardPointerOwnerFeature, GboardPointerOwnerFeatureSpec>,
            targets: GboardPointerTargets,
        ): GboardPointerOwnerTransformationPlan {
            ownerClass.validatePointerOwnerBindings(selected.keys, targets)
            selected.keys.verifyPointerOwnerRuntimeAbis()
            val live = GboardPointerOwnerTransformationContext.from(ownerClass, targets)
            if (live.hasAnyTransformationState()) {
                live.verifyCompleteTransformation(selected.keys)
                live.verifyExactNormalizedLifecycleState(selected.keys)
                return GboardPointerOwnerTransformationPlan(ownerClass, null, null)
            }
            live.pointerOwnerMethod.requireSupportedPointerOwnerStock(targets)
            live.requireExactSelectedLifecycleStock(selected.keys)

            val candidate = MutableClass(ownerClass)
            val candidateContext = GboardPointerOwnerTransformationContext.from(candidate, targets)
            GBOARD_POINTER_OWNER_COMPOSITION_ORDER.forEach { feature ->
                selected[feature]?.transformation?.apply(candidateContext)
            }
            candidateContext.verifyCompleteTransformation(selected.keys)
            candidateContext.verifyExactNormalizedLifecycleState(selected.keys)

            return GboardPointerOwnerTransformationPlan(
                ownerClass = ownerClass,
                committedFields = candidate.getMutableFields().toList(),
                committedMethods = candidate.getMutableMethods().toList(),
            )
        }
    }
}

private fun Collection<GboardPointerOwnerFeatureSpec>.validatePointerOwnerSpecs():
    Map<GboardPointerOwnerFeature, GboardPointerOwnerFeatureSpec> {
    check(
        GBOARD_POINTER_OWNER_COMPOSITION_ORDER.size ==
            GBOARD_POINTER_OWNER_COMPOSITION_ORDER.distinct().size &&
            GBOARD_POINTER_OWNER_COMPOSITION_ORDER.toSet() ==
            GboardPointerOwnerFeature.entries.toSet()
    ) { "Invalid canonical pointer-owner composition order" }
    val grouped = groupBy(GboardPointerOwnerFeatureSpec::feature)
    grouped.forEach { (feature, matching) ->
        check(matching.map(GboardPointerOwnerFeatureSpec::transformation).distinct().size == 1) {
            "Conflicting pointer-owner feature spec for $feature"
        }
        check(matching.size == 1) { "Duplicate pointer-owner feature intent for $feature" }
    }
    return GBOARD_POINTER_OWNER_COMPOSITION_ORDER.mapNotNull { feature ->
        grouped[feature]?.singleOrNull()?.let { spec -> feature to spec }
    }.toMap(LinkedHashMap())
}

// The stock contract is decided by the exact structural checks below, not by a version list:
// 18.0.3, 18.5.4 and 18.6.3 all keep the same finish/preReset anchor pair. A version allowlist
// here rejected the retargeted 18.6.3 build whose bindings are generated from this APK.
private fun MutableMethod.requireSupportedPointerOwnerStock(targets: GboardPointerTargets) {
    requireExactPointerOwnerStockShape(targets)
}

private fun MutableMethod.requireExactPointerOwnerStockShape(targets: GboardPointerTargets) {
    val methodImplementation = implementation
        ?: error("No instructions in the pointer-owner target")
    val instructions = methodImplementation.instructions
    val finishIndex = indexOfFirstMethodCall(
        targets.pointerFinish.ownerDescriptor,
        targets.pointerFinish.name,
        targets.pointerFinish.returnType,
        targets.pointerFinish.parameterTypes,
    )
    val preResetIndex = indexOfFirstMethodCall(
        targets.pointerPreReset.ownerDescriptor,
        targets.pointerPreReset.name,
        targets.pointerPreReset.returnType,
        targets.pointerPreReset.parameterTypes,
    )
    check(
        accessFlags == AccessFlags.FINAL.value &&
            methodImplementation.registerCount == GboardPointerOwnerRegisterContract.stockRegisterCount &&
            finishIndex >= 0 && preResetIndex == finishIndex + 1 &&
            returnInstructionIndices().isNotEmpty() &&
            instructions.count { instruction ->
                instruction.methodReference()?.let(targets.pointerFinish::matches) == true
            } == 1 &&
            instructions.count { instruction ->
                instruction.methodReference()?.let(targets.pointerPreReset::matches) == true
            } == 1
    ) {
        "Pointer-owner semantic shape drift in $definingClass->$name: " +
            "finish=$finishIndex preReset=$preResetIndex registers=${methodImplementation.registerCount}"
    }
}

private fun GboardPointerOwnerTransformationContext.requireExactSelectedLifecycleStock(
    selected: Set<GboardPointerOwnerFeature>,
) {
    if (
        GboardPointerOwnerFeature.TOP_ROW_SWIPE in selected ||
        GboardPointerOwnerFeature.LONG_PRESS_QUICK_ACTIONS in selected
    ) {
        pointerFinishMethod.requireSupportedPointerLifecycleStock(PointerLifecycleRole.FINISH, targets)
    }
    if (selected.hasPointerCleanupFeature()) {
        pointerCancelMethod.requireSupportedPointerLifecycleStock(PointerLifecycleRole.CANCEL, targets)
        pointerResetMethod.requireSupportedPointerLifecycleStock(PointerLifecycleRole.RESET, targets)
    }
}

private enum class PointerLifecycleRole(val label: String) {
    FINISH("pointer finish"),
    CANCEL("pointer cancel"),
    RESET("pointer reset"),
}

private fun MutableMethod.requireSupportedPointerLifecycleStock(
    role: PointerLifecycleRole,
    targets: GboardPointerTargets,
) {
    requireExactPointerLifecycleShape(role, targets)
}

private fun MutableMethod.requireExactPointerLifecycleShape(
    role: PointerLifecycleRole,
    targets: GboardPointerTargets,
) {
    val instructions = implementation?.instructions
        ?: error("No instructions in the ${role.label} target")
    check(accessFlags == (AccessFlags.PUBLIC.value or AccessFlags.FINAL.value)) {
        "${role.label} access drift in $definingClass->$name"
    }
    when (role) {
        PointerLifecycleRole.FINISH -> {
            val dispatches = instructions.mapNotNull { it.methodReference() }.count { reference ->
                reference.definingClass == targets.finishDispatchOwner && reference.name == "f" &&
                    reference.parameterTypes == targets.finishDispatchParameters &&
                    reference.returnType == targets.finishDispatchReturnType
            }
            check(parameterTypes == listOf("J", "I") && dispatches == 1) {
                "Pointer finish dispatch shape drift in $definingClass->$name"
            }
        }
        PointerLifecycleRole.CANCEL -> {
            check(parameterTypes == listOf("J") && returnInstructionIndices().isNotEmpty()) {
                "Pointer cancel shape drift in $definingClass->$name"
            }
            if (GboardVersionBindings.targetVersion == "18.5.4") {
                val first = instructions.firstOrNull() as? TwoRegisterInstruction
                check(implementation!!.registerCount == 4 && instructions.size == 8 &&
                    instructions[0].opcode == Opcode.IGET_OBJECT &&
                    first?.registerA == 0 && first.registerB == 1 &&
                    instructions[0].isFieldReference("Lqin;->q:Lqsl;") &&
                    instructions[1].opcode == Opcode.IF_EQZ &&
                    instructions[2].isMethodReference("Lqsl;->a(J)V") &&
                    instructions[3].isFieldReference("Lqin;->r:Lqio;") &&
                    instructions[4].isMethodReference("Lqio;->k()V") &&
                    instructions[5].isLiteralWrite(2, 0) &&
                    instructions[6].isFieldReference("Lqin;->O:Z") &&
                    instructions[7].opcode == Opcode.RETURN_VOID) {
                    "18.5.4 cancel timestamp/delegate/reset sequence drift"
                }
            }
        }
        PointerLifecycleRole.RESET -> {
            val cancelIndex = instructions.indexOfFirst { instruction ->
                instruction.methodReference()?.let(targets.pointerCancel::matches) == true
            }
            val preResetIndex = instructions.indexOfFirst { instruction ->
                instruction.methodReference()?.let(targets.pointerPreReset::matches) == true
            }
            check(
                parameterTypes.isEmpty() && cancelIndex >= 0 &&
                    preResetIndex == cancelIndex + 1 &&
                    instructions.lastOrNull()?.opcode == Opcode.RETURN_VOID
            ) { "Pointer reset shape drift in $definingClass->$name" }
        }
    }
}

private fun Set<GboardPointerOwnerFeature>.hasPointerCleanupFeature(): Boolean =
    any { feature ->
        feature == GboardPointerOwnerFeature.ENGLISH_QWERTY ||
            feature == GboardPointerOwnerFeature.LONG_PRESS_QUICK_ACTIONS ||
            feature == GboardPointerOwnerFeature.TOP_ROW_SWIPE ||
            feature == GboardPointerOwnerFeature.ZHUYIN_SLIDE
    }

private fun MutableClass.validatePointerOwnerBindings(
    selected: Set<GboardPointerOwnerFeature>,
    targets: GboardPointerTargets,
) {
    val owner = resolveExactPointerMethod(
        targets.pointerOwner,
        expectedAccessFlags = AccessFlags.FINAL.value,
    )
    check(owner.implementation?.registerCount in setOf(
        GboardPointerOwnerRegisterContract.stockRegisterCount,
        GboardPointerOwnerRegisterContract.expandedRegisterCount,
    )) { "Unexpected pointer-owner register contract" }
    check(
        targets.pointerOwner.parameterTypes.firstOrNull() ==
            GboardVersionBindings.softKeyViewType.descriptor
    ) { "Pointer owner SoftKeyView binding relation drift" }

    val needsLifecycle = selected.isNotEmpty()
    if (!needsLifecycle) return
    resolveExactPointerMethod(
        targets.pointerFinish,
        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
    )
    resolveExactPointerMethod(
        targets.pointerPreReset,
        AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
    )
    resolveExactPointerMethod(
        targets.pointerCancel,
        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
    )
    resolveExactPointerMethod(
        targets.pointerReset,
        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
    )
}

private fun MutableClass.resolveExactPointerMethod(
    binding: GboardMethodTarget,
    expectedAccessFlags: Int,
): MutableMethod {
    val exact = methods.filter(binding::matches)
    check(exact.size <= 1) { "Ambiguous pointer binding ${binding.reference}" }
    val target = exact.singleOrNull()
    if (target == null) {
        val nearMisses = methods.filter { method ->
            method.definingClass == binding.ownerDescriptor && method.name == binding.name
        }
        check(nearMisses.isEmpty()) {
            "Pointer binding prototype drift: expected ${binding.reference}"
        }
        error("Could not find ${binding.reference}")
    }
    check(target.accessFlags == expectedAccessFlags && target.implementation != null) {
        "Pointer binding access/implementation drift: ${binding.reference}"
    }
    return target
}

private fun Set<GboardPointerOwnerFeature>.verifyPointerOwnerRuntimeAbis() {
    val calls = flatMapTo(linkedSetOf()) { feature ->
        POINTER_RUNTIME_CALLS_BY_FEATURE.getValue(feature)
    }
    calls.forEach { expected ->
        val actual = RuntimeAbiCatalog.abi(expected.call)
        check(actual.parameters == expected.parameters && actual.returnType == expected.returnType) {
            "Pointer Runtime ABI drift for ${expected.call}: ${actual.reference}"
        }
    }
}

private data class PointerRuntimeAbiExpectation(
    val call: RuntimeCallId,
    val parameters: List<String>,
    val returnType: String,
)

private fun pointerRuntimeAbi(
    call: RuntimeCallId,
    parameters: List<String>,
    returnType: String,
) = PointerRuntimeAbiExpectation(call, parameters, returnType)

private val POINTER_RUNTIME_CALLS_BY_FEATURE = mapOf(
    GboardPointerOwnerFeature.ENGLISH_QWERTY to listOf(
        pointerRuntimeAbi(
            RuntimeCallId.ENGLISH_UPPERCASE_TOGGLE_RUNTIME_IS_ENABLED,
            emptyList(),
            "Z",
        ),
        pointerRuntimeAbi(
            RuntimeCallId.ENGLISH_UPPERCASE_TOGGLE_RUNTIME_IS_PATCHED_METADATA,
            listOf("Ljava/lang/Object;"),
            "Z",
        ),
    ),
    GboardPointerOwnerFeature.LONG_PRESS_QUICK_ACTIONS to listOf(
        pointerRuntimeAbi(
            RuntimeCallId.LONG_PRESS_QUICK_ACTIONS_RUNTIME_MAYBE_ENSURE_LONG_PRESS_SCHEDULED,
            listOf("Ljava/lang/Object;", "Landroid/view/View;"),
            "V",
        ),
        pointerRuntimeAbi(
            RuntimeCallId.LONG_PRESS_QUICK_ACTIONS_RUNTIME_ON_GLOBE_POINTER_FINISH,
            listOf("Ljava/lang/Object;"),
            "V",
        ),
        pointerRuntimeAbi(
            RuntimeCallId.LONG_PRESS_QUICK_ACTIONS_RUNTIME_ON_GLOBE_POINTER_CANCEL,
            listOf("Ljava/lang/Object;"),
            "V",
        ),
    ),
    GboardPointerOwnerFeature.TOP_ROW_SWIPE to listOf(
        pointerRuntimeAbi(
            RuntimeCallId.TOP_ROW_SWIPE_RUNTIME_MAYBE_ARM_AND_RESOLVE_TOP_ROW_OWNER,
            listOf(
                "Ljava/lang/Object;",
                "Ljava/lang/Object;",
                "Ljava/lang/Object;",
                "F",
                "F",
            ),
            "Ljava/lang/Object;",
        ),
        pointerRuntimeAbi(
            RuntimeCallId.TOP_ROW_SWIPE_RUNTIME_FINISH_SWIPE_SESSION,
            listOf("Ljava/lang/Object;"),
            "V",
        ),
        pointerRuntimeAbi(
            RuntimeCallId.TOP_ROW_SWIPE_RUNTIME_CLEAR_SWIPE_SESSION,
            listOf("Ljava/lang/Object;"),
            "V",
        ),
    ),
    GboardPointerOwnerFeature.ZHUYIN_SLIDE to listOf(
        pointerRuntimeAbi(
            RuntimeCallId.ZHUYIN_SLIDE_RUNTIME_MAYBE_CAPTURE_AND_SHOULD_SUPPRESS_RETARGET,
            listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "F", "F"),
            "Z",
        ),
        pointerRuntimeAbi(
            RuntimeCallId.ZHUYIN_SLIDE_RUNTIME_CLEAR_POINTER_STATE,
            listOf("Ljava/lang/Object;"),
            "V",
        ),
    ),
    GboardPointerOwnerFeature.SWIPE_LEFT_DELETE to listOf(
        pointerRuntimeAbi(
            RuntimeCallId.SWIPE_LEFT_DELETE_RUNTIME_CAPTURE_KEY,
            listOf("Ljava/lang/Object;"),
            "V",
        ),
        pointerRuntimeAbi(
            RuntimeCallId.SWIPE_LEFT_DELETE_RUNTIME_HANDLE_TOUCH,
            listOf("Ljava/lang/Object;", "Landroid/view/MotionEvent;", "I"),
            "Z",
        ),
        pointerRuntimeAbi(
            RuntimeCallId.SWIPE_LEFT_DELETE_RUNTIME_RESET,
            emptyList(),
            "V",
        ),
        pointerRuntimeAbi(
            RuntimeCallId.SWIPE_LEFT_DELETE_RUNTIME_ON_POINTER_FINISH,
            emptyList(),
            "V",
        ),
    ),
)

internal val gboardPointerOwnerComposerPatch = bytecodePatch(
    name = "Gboard Pointer Owner Composer",
    description = "Compose the admitted Gboard pointer-owner transformations in a verified order.",
    default = true,
) {
    // The 18.8.3 release renames the owner `Lagyw;` to `Lqmf;` and the dispatcher `Lagyx;` to
    // `Lqmg;`. English QWERTY Flick Case and Zhuyin Slide Input now support 18.8.3 release
    // with audited helper fingerprints for Lqmf.
    compatibleWith(gboardCompatibility18_8And18_8_3())
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute { }

    finalize {
        val selected = GboardPointerOwnerFeatureSelections.take(this)
        if (selected.isEmpty()) return@finalize
        val targets = gboardPointerTargets(this)
        try {
            gboardPointerOwnerTransformation.apply(
                targets.pointerOwner.ownerClass(this),
                selected,
                targets,
            )
        } catch (t: Throwable) {
            // The patcher drops finalize-time messages, so surface the reason before rethrowing.
            println("[Pointer Owner] composition failed: ${t.message}")
            throw t
        }
    }
}

internal fun gboardPointerOwnerFeaturePatch(
    name: String,
    description: String,
    spec: GboardPointerOwnerFeatureSpec,
) = bytecodePatch(name = name, description = description, default = true) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPointerOwnerComposerPatch)

    execute {
        GboardPointerOwnerFeatureSelections.add(this, spec)
    }
}

internal class GboardPointerOwnerFeatureSelectionStore<K : Any> {
    private val selectedByContext = WeakHashMap<
        K,
        MutableMap<GboardPointerOwnerFeature, GboardPointerOwnerFeatureSpec>
    >()

    @Synchronized
    fun add(context: K, spec: GboardPointerOwnerFeatureSpec) {
        val selected = selectedByContext.getOrPut(context) { linkedMapOf() }
        val existing = selected.putIfAbsent(spec.feature, spec)
        check(existing == null || existing == spec) {
            "Conflicting pointer-owner feature spec for ${spec.feature}"
        }
    }

    @Synchronized
    fun take(context: K): Collection<GboardPointerOwnerFeatureSpec> =
        selectedByContext.remove(context)?.values.orEmpty()
}

private object GboardPointerOwnerFeatureSelections {
    private val store = GboardPointerOwnerFeatureSelectionStore<BytecodePatchContext>()

    fun add(context: BytecodePatchContext, spec: GboardPointerOwnerFeatureSpec) =
        store.add(context, spec)

    fun take(context: BytecodePatchContext): Collection<GboardPointerOwnerFeatureSpec> =
        store.take(context)
}

internal class GboardPointerOwnerTransformationContext private constructor(
    val ownerClass: MutableClass,
    val targets: GboardPointerTargets,
    pointerOwnerMethod: MutableMethod,
) {
    var pointerOwnerMethod: MutableMethod = pointerOwnerMethod
        private set

    val pointerFinishMethod: MutableMethod by lazy {
        targets.pointerFinish.resolve(ownerClass)
    }
    val pointerCancelMethod: MutableMethod by lazy {
        targets.pointerCancel.resolve(ownerClass)
    }
    val pointerResetMethod: MutableMethod by lazy {
        targets.pointerReset.resolve(ownerClass)
    }
    val pointerPreResetMethod: MutableMethod by lazy {
        targets.pointerPreReset.resolve(ownerClass)
    }

    fun replacePointerOwnerMethod(replacement: MutableMethod) {
        if (replacement === pointerOwnerMethod) return
        check(ownerClass.methods.remove(pointerOwnerMethod) && ownerClass.methods.add(replacement)) {
            "Could not replace expanded pointer owner method"
        }
        pointerOwnerMethod = replacement
    }

    companion object {
        fun from(
            ownerClass: MutableClass,
            targets: GboardPointerTargets,
        ): GboardPointerOwnerTransformationContext =
            GboardPointerOwnerTransformationContext(
                ownerClass = ownerClass,
                targets = targets,
                pointerOwnerMethod = targets.pointerOwner.resolve(ownerClass),
            )
    }
}

private fun GboardPointerOwnerTransformationContext.hasAnyTransformationState(): Boolean =
    ownerClass.getMutableFields().any { field -> field.name == ENGLISH_ANCHOR_FIELD_NAME } ||
        ownerClass.getMutableMethods().any { method -> method.name in englishHelperNames(targets.pointerOwner.ownerDescriptor) } ||
        ownerClass.getMutableMethods().any { method ->
            allTransformationCalls(targets).any { descriptor -> method.countCalls(descriptor) > 0 }
        }

private fun GboardPointerOwnerTransformationContext.verifyCompleteTransformation(
    selected: Set<GboardPointerOwnerFeature>,
) {
    val hasLongPress = GboardPointerOwnerFeature.LONG_PRESS_QUICK_ACTIONS in selected
    val expectedRegisterCount = if (hasLongPress) {
        GboardPointerOwnerRegisterContract.expandedRegisterCount
    } else {
        GboardPointerOwnerRegisterContract.stockRegisterCount
    }
    check(pointerOwnerMethod.getMutableImplementation()?.registerCount == expectedRegisterCount) {
        "Incomplete Gboard pointer-owner transformation: unexpected register count"
    }
    val hasEnglish = GboardPointerOwnerFeature.ENGLISH_QWERTY in selected
    val expectedEnglishMemberCount = if (hasEnglish) 1 else 0
    check(ownerClass.getMutableFields().count { field -> field.name == ENGLISH_ANCHOR_FIELD_NAME } ==
        expectedEnglishMemberCount &&
        ownerClass.getMutableFields().count { field ->
            field.name == ENGLISH_ANCHOR_FIELD_NAME &&
                field.type == SOFT_KEY_VIEW_TYPE &&
                AccessFlags.PRIVATE.isSet(field.accessFlags)
        } == expectedEnglishMemberCount) {
        "Incomplete Gboard pointer-owner transformation: English anchor field"
    }
    val helperMismatches = mutableListOf<String>()
    englishHelperMethods(targets.pointerOwner.ownerDescriptor).forEach { helper ->
        val matching = ownerClass.methods.filter { method ->
            method.name == helper.name &&
                method.parameterTypes == helper.parameterTypes &&
                method.returnType == helper.returnType
        }
        check(ownerClass.methods.count { method -> method.name == helper.name } ==
            expectedEnglishMemberCount && matching.size == expectedEnglishMemberCount) {
            "Incomplete Gboard pointer-owner transformation: English helper ${helper.name}"
        }
        if (hasEnglish) {
            val method = matching.single()
            check(method.accessFlags == helper.accessFlags) {
                "Malformed Gboard English helper access flags: ${helper.name}"
            }
            val actual = method.gboardStructuralFingerprint()
            if (actual != helper.fingerprint) {
                helperMismatches += "${helper.name}=$actual"
            }
            // Dump fingerprints for Lqmf (18.8.3 release)
            if (targets.pointerOwner.ownerDescriptor == "Lqmf;" && helper.fingerprint == "DUMP_FINGERPRINT") {
                System.err.println("ENGLISH_HELPER_FINGERPRINT: ${helper.name}=$actual")
            }
        }
    }
    check(helperMismatches.isEmpty()) {
        "Malformed Gboard English helper implementation: " + helperMismatches.joinToString()
    }
    verifyPointerOwnerCalls(selected, targets)
    if (hasLongPress) verifyLongPressEntryCopies()
    verifyCleanupCalls(selected, targets)
    // Exact descriptors, semantic stock checks, selected call order, and register invariants
    // are all verified above, so no separate version allowlist applies to the patched result.
}

private fun GboardPointerOwnerTransformationContext.verifyLongPressEntryCopies() {
    val instructions = pointerOwnerMethod.implementation!!.instructions
    val expected = listOf(
        Triple(Opcode.MOVE_OBJECT_FROM16, 14, 21),
        Triple(Opcode.MOVE_OBJECT_FROM16, 15, 22),
        Triple(Opcode.MOVE_FROM16, 16, 23),
        Triple(Opcode.MOVE_FROM16, 17, 24),
        Triple(Opcode.MOVE_WIDE_FROM16, 18, 25),
        Triple(Opcode.MOVE_FROM16, 20, 27),
    )
    check(expected.withIndex().all { (index, copy) ->
        val instruction = instructions.getOrNull(index) as? TwoRegisterInstruction
            ?: return@all false
        instruction.opcode == copy.first &&
            instruction.registerA == copy.second &&
            instruction.registerB == copy.third
    }) { "Malformed Gboard Long-press pointer-owner entry copies" }
}

private fun GboardPointerOwnerTransformationContext.verifyPointerOwnerCalls(
    selected: Set<GboardPointerOwnerFeature>,
    targets: GboardPointerTargets,
) {
    val ownerCalls = pointerOwnerMethod.transformationCallIndices(targets)
    val expectedCallCounts = mapOf(
        englishOwnerCall(targets) to if (GboardPointerOwnerFeature.ENGLISH_QWERTY in selected) 1 else 0,
        LONG_PRESS_OWNER_CALL to if (GboardPointerOwnerFeature.LONG_PRESS_QUICK_ACTIONS in selected) {
            1 + if (GboardPointerOwnerFeature.ENGLISH_QWERTY in selected) 1 else 0
        } else 0,
        TOP_ROW_OWNER_CALL to if (GboardPointerOwnerFeature.TOP_ROW_SWIPE in selected) 1 else 0,
        ZHUYIN_OWNER_CALL to if (GboardPointerOwnerFeature.ZHUYIN_SLIDE in selected) 1 else 0,
    )
    expectedCallCounts.forEach { (descriptor, count) ->
        check(ownerCalls.count { (_, actual) -> actual == descriptor } == count) {
            "Malformed Gboard pointer-owner call count for ${descriptor.render()}: " +
                "calls=${ownerCalls.map { (index, call) -> "$index:" + call.render() }}"
        }
    }
    val rIndex = targets.pointerFinish.let { binding ->
        pointerOwnerMethod.indexOfFirstMethodCall(
            binding.ownerDescriptor,
            binding.name,
            binding.returnType,
            binding.parameterTypes,
        )
    }
    val acIndex = targets.pointerPreReset.let { binding ->
        pointerOwnerMethod.indexOfFirstMethodCall(
            binding.ownerDescriptor,
            binding.name,
            binding.returnType,
            binding.parameterTypes,
        )
    }
    check(rIndex >= 0 && acIndex > rIndex) { "Malformed Gboard pointer-owner anchors" }
    val englishIndex = ownerCalls.singleIndexOrNull(englishOwnerCall(targets))
    val zhuyinIndex = ownerCalls.singleIndexOrNull(ZHUYIN_OWNER_CALL)
    check(englishIndex == null || englishIndex < rIndex) {
        "Malformed Gboard English pointer-owner placement: english=$englishIndex finish=$rIndex"
    }
    check(zhuyinIndex == null || zhuyinIndex < rIndex) {
        "Malformed Gboard Zhuyin pointer-owner placement: zhuyin=$zhuyinIndex finish=$rIndex"
    }
    check(englishIndex == null || zhuyinIndex == null || englishIndex < zhuyinIndex) {
        "Malformed Gboard pointer-owner call order: english=$englishIndex zhuyin=$zhuyinIndex"
    }
    val topRowIndex = ownerCalls.singleIndexOrNull(TOP_ROW_OWNER_CALL)
    check(topRowIndex == null || topRowIndex == acIndex + 1) {
        "Malformed Gboard top-row pointer-owner placement: topRow=$topRowIndex preReset=$acIndex"
    }
    ownerCalls.filter { (_, descriptor) -> descriptor == LONG_PRESS_OWNER_CALL }
        .forEach { (index, _) ->
            check(pointerOwnerMethod.implementation!!.instructions[index] is RegisterRangeInstruction) {
                "Malformed Gboard long-press pointer-owner call at $index: not a range invoke"
            }
            val invoke = pointerOwnerMethod.implementation!!.instructions[index] as RegisterRangeInstruction
            check(pointerOwnerMethod.implementation!!.instructions[index].opcode ==
                Opcode.INVOKE_STATIC_RANGE) {
                "Malformed Gboard long-press pointer-owner call at $index: " +
                    "${pointerOwnerMethod.implementation!!.instructions[index].opcode}"
            }
            check(invoke.startRegister == GboardPointerOwnerRegisterContract.expandedP0Register) {
                "Malformed Gboard long-press pointer-owner start register: ${invoke.startRegister}"
            }
            check(invoke.registerCount == 2) {
                "Malformed Gboard long-press pointer-owner register count: ${invoke.registerCount}"
            }
            check(pointerOwnerMethod.implementation!!.instructions[index + 1].opcode == Opcode.RETURN_VOID) {
                "Malformed Gboard long-press pointer-owner return after the call at $index"
            }
        }
    listOfNotNull(englishIndex, zhuyinIndex, topRowIndex).forEach { index ->
        val invoke = pointerOwnerMethod.implementation!!.instructions[index] as FiveRegisterInstruction
        val expected = when (index) {
            topRowIndex -> listOf(14, 15, 3, 0, 1)
            else -> listOf(14, 15, 0, 1)
        }
        val expectedOpcode = if (index == englishIndex) {
            Opcode.INVOKE_DIRECT
        } else {
            Opcode.INVOKE_STATIC
        }
        check(
            pointerOwnerMethod.implementation!!.instructions[index].opcode == expectedOpcode &&
                invoke.registers() == expected
        ) { "Malformed pointer-owner opcode or register wiring" }
    }
}

private fun GboardPointerOwnerTransformationContext.verifyCleanupCalls(
    selected: Set<GboardPointerOwnerFeature>,
    targets: GboardPointerTargets,
) {
    val hasEnglish = GboardPointerOwnerFeature.ENGLISH_QWERTY in selected
    val hasLongPress = GboardPointerOwnerFeature.LONG_PRESS_QUICK_ACTIONS in selected
    val hasTopRow = GboardPointerOwnerFeature.TOP_ROW_SWIPE in selected
    val hasZhuyin = GboardPointerOwnerFeature.ZHUYIN_SLIDE in selected
    val allMethods = ownerClass.methods
    check(allMethods.sumOf { method -> method.countCalls(TOP_ROW_FINISH_CALL) } ==
        if (hasTopRow) pointerFinishMethod.returnInstructionIndices().size else 0)
    if (hasTopRow) {
        pointerFinishMethod.verifyCallImmediatelyBeforeReturns(TOP_ROW_FINISH_CALL)
    }
    check(allMethods.sumOf { method -> method.countCalls(LONG_PRESS_FINISH_CALL) } ==
        if (hasLongPress) pointerFinishMethod.returnInstructionIndices().size else 0)
    check(allMethods.sumOf { method -> method.countCalls(LONG_PRESS_CANCEL_CALL) } ==
        if (hasLongPress) 2 else 0)
    mapOf(
        englishClearCall(targets) to hasEnglish,
        ZHUYIN_CLEAR_CALL to hasZhuyin,
    ).forEach { (descriptor, enabled) ->
        check(allMethods.sumOf { method -> method.countCalls(descriptor) } == if (enabled) 2 else 0) {
            "Malformed Gboard pointer-owner cleanup count for ${descriptor.render()}"
        }
    }
    check(allMethods.sumOf { method -> method.countCalls(TOP_ROW_CLEAR_CALL) } == if (hasTopRow) {
        pointerCancelMethod.returnInstructionIndices().size + 1
    } else 0)
    if (!hasEnglish && !hasLongPress && !hasTopRow && !hasZhuyin) return

    if (hasTopRow) {
        pointerCancelMethod.verifyCallImmediatelyBeforeReturns(TOP_ROW_CLEAR_CALL)
    }
    val expectedCancelEntry = selected.expectedPointerCancelEntryCalls(targets)
    val expectedCancelOrder = expectedCancelEntry +
        listOfNotNull(TOP_ROW_CLEAR_CALL.takeIf { hasTopRow })
    val expectedResetOrder = selected.expectedPointerResetEntryCalls(targets)
    val expectedFinishOrder = listOfNotNull(
        LONG_PRESS_FINISH_CALL.takeIf { hasLongPress },
        TOP_ROW_FINISH_CALL.takeIf { hasTopRow },
    )
    pointerFinishMethod.verifyCallsImmediatelyBeforeReturns(expectedFinishOrder)
    pointerCancelMethod.verifyEntryCalls(expectedCancelEntry)
    pointerResetMethod.verifyEntryCalls(expectedResetOrder)
    check(pointerCancelMethod.transformationCallIndices(targets).map { it.second } == expectedCancelOrder) {
        "Malformed Gboard pointer-cancel cleanup order in ${pointerCancelMethod.definingClass}"
    }
    check(pointerResetMethod.transformationCallIndices(targets).map { it.second } == expectedResetOrder) {
        "Malformed Gboard pointer-reset cleanup order in ${pointerResetMethod.definingClass}"
    }
}

private fun Set<GboardPointerOwnerFeature>.expectedPointerCancelEntryCalls(
    targets: GboardPointerTargets,
): List<MethodCall> =
    buildList {
        if (GboardPointerOwnerFeature.ZHUYIN_SLIDE in this@expectedPointerCancelEntryCalls) {
            add(ZHUYIN_CLEAR_CALL)
        }
        if (GboardPointerOwnerFeature.LONG_PRESS_QUICK_ACTIONS in
            this@expectedPointerCancelEntryCalls
        ) {
            add(LONG_PRESS_CANCEL_CALL)
        }
        if (GboardPointerOwnerFeature.ENGLISH_QWERTY in this@expectedPointerCancelEntryCalls) {
            add(englishClearCall(targets))
        }
    }

private fun Set<GboardPointerOwnerFeature>.expectedPointerResetEntryCalls(
    targets: GboardPointerTargets,
): List<MethodCall> =
    buildList {
        if (GboardPointerOwnerFeature.ZHUYIN_SLIDE in this@expectedPointerResetEntryCalls) {
            add(ZHUYIN_CLEAR_CALL)
        }
        if (GboardPointerOwnerFeature.TOP_ROW_SWIPE in this@expectedPointerResetEntryCalls) {
            add(TOP_ROW_CLEAR_CALL)
        }
        if (GboardPointerOwnerFeature.LONG_PRESS_QUICK_ACTIONS in
            this@expectedPointerResetEntryCalls
        ) {
            add(LONG_PRESS_CANCEL_CALL)
        }
        if (GboardPointerOwnerFeature.ENGLISH_QWERTY in this@expectedPointerResetEntryCalls) {
            add(englishClearCall(targets))
        }
    }

private fun GboardPointerOwnerTransformationContext.verifyExactNormalizedLifecycleState(
    selected: Set<GboardPointerOwnerFeature>,
) {
    if (!selected.hasPointerCleanupFeature()) return

    val normalizedOwner = MutableClass(ownerClass)
    val normalized = GboardPointerOwnerTransformationContext.from(normalizedOwner, targets)
    if (GboardPointerOwnerFeature.TOP_ROW_SWIPE in selected) {
        normalized.pointerFinishMethod.removeCallsImmediatelyBeforeReturns(TOP_ROW_FINISH_CALL)
        normalized.pointerCancelMethod.removeCallsImmediatelyBeforeReturns(TOP_ROW_CLEAR_CALL)
    }
    if (GboardPointerOwnerFeature.LONG_PRESS_QUICK_ACTIONS in selected) {
        normalized.pointerFinishMethod.removeCallsImmediatelyBeforeReturns(
            LONG_PRESS_FINISH_CALL,
        )
    }
    normalized.pointerCancelMethod.removeEntryCalls(
        selected.expectedPointerCancelEntryCalls(targets),
    )
    normalized.pointerResetMethod.removeEntryCalls(
        selected.expectedPointerResetEntryCalls(targets),
    )
    val normalizedLifecycle = buildList {
        if (
            GboardPointerOwnerFeature.TOP_ROW_SWIPE in selected ||
            GboardPointerOwnerFeature.LONG_PRESS_QUICK_ACTIONS in selected
        ) {
            add(normalized.pointerFinishMethod)
        }
        add(normalized.pointerCancelMethod)
        add(normalized.pointerResetMethod)
    }
    check(normalizedLifecycle.all { method -> method.transformationCallIndices(targets).isEmpty() }) {
        "Extraneous Pointer-family call after lifecycle normalization"
    }
    normalized.requireExactSelectedLifecycleStock(selected)
}

private fun MutableMethod.verifyCallImmediatelyBeforeReturns(descriptor: MethodCall) {
    val instructions = implementation!!.instructions
    val receiver = receiverRegister()
    check(returnInstructionIndices().all { returnIndex ->
        instructions.getOrNull(returnIndex - 1)
            .isExactPointerManagedInvoke(descriptor, receiver)
    }) {
        "Cleanup ${descriptor.render()} must immediately precede every return in $definingClass->$name"
    }
}

private fun MutableMethod.verifyCallsImmediatelyBeforeReturns(expected: List<MethodCall>) {
    if (expected.isEmpty()) return
    val instructions = implementation!!.instructions
    val receiver = receiverRegister()
    check(returnInstructionIndices().all { returnIndex ->
        expected.withIndex().all { (offset, descriptor) ->
            instructions.getOrNull(returnIndex - expected.size + offset)
                .isExactPointerManagedInvoke(descriptor, receiver)
        }
    }) { "Malformed ordered pointer-finish cleanup chain in $definingClass->$name" }
}

private fun MutableMethod.verifyEntryCalls(expected: List<MethodCall>) {
    val instructions = implementation!!.instructions
    val receiver = receiverRegister()
    check(expected.withIndex().all { (index, descriptor) ->
        instructions.getOrNull(index).isExactPointerManagedInvoke(descriptor, receiver)
    }) { "Malformed entry cleanup placement in $definingClass->$name" }
}

private fun MutableMethod.removeCallsImmediatelyBeforeReturns(descriptor: MethodCall) {
    val receiver = receiverRegister()
    returnInstructionIndices().asReversed().forEach { returnIndex ->
        check(
            implementation!!.instructions.getOrNull(returnIndex - 1)
                .isExactPointerManagedInvoke(descriptor, receiver),
        ) { "Malformed cleanup ${descriptor.render()} before normalization" }
        implementation!!.removeInstruction(returnIndex - 1)
    }
}

private fun MutableMethod.removeEntryCalls(expected: List<MethodCall>) {
    val receiver = receiverRegister()
    expected.forEach { descriptor ->
        check(
            implementation!!.instructions.firstOrNull()
                .isExactPointerManagedInvoke(descriptor, receiver),
        ) { "Malformed entry cleanup ${descriptor.render()} before normalization" }
        implementation!!.removeInstruction(0)
    }
}

private fun MutableMethod.receiverRegister(): Int {
    val parameterWords = parameterTypes.sumOf { type -> if (type == "J" || type == "D") 2 else 1 }
    return implementation!!.registerCount - parameterWords - 1
}

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction?
    .isExactPointerManagedInvoke(descriptor: MethodCall, receiverRegister: Int): Boolean {
    val invoke = this as? FiveRegisterInstruction ?: return false
    val expectedOpcode = if (descriptor.name == ENGLISH_CLEAR_METHOD_NAME) {
        Opcode.INVOKE_DIRECT
    } else {
        Opcode.INVOKE_STATIC
    }
    return opcode == expectedOpcode &&
        invoke.registerCount == 1 &&
        invoke.registerC == receiverRegister &&
        methodReference()?.matches(descriptor) == true
}

private fun MutableMethod.countCalls(descriptor: MethodCall): Int =
    implementation?.instructions.orEmpty().count { instruction ->
        instruction.methodReference()?.matches(descriptor) == true
    }

/** Number of family cleanup invokes the sibling features place at the method entry. */
internal fun MutableMethod.pointerOwnerEntryCleanupCount(targets: GboardPointerTargets): Int {
    val instructions = implementation?.instructions ?: return 0
    var offset = 0
    while (offset < instructions.size) {
        val reference = instructions[offset].methodReference() ?: break
        if (allTransformationCalls(targets).none(reference::matches)) break
        offset++
    }
    return offset
}

private fun MutableMethod.transformationCallIndices(
    targets: GboardPointerTargets,
): List<Pair<Int, MethodCall>> =
    implementation?.instructions.orEmpty().mapIndexedNotNull { index, instruction ->
        val reference = instruction.methodReference() ?: return@mapIndexedNotNull null
        val descriptor = allTransformationCalls(targets).firstOrNull(reference::matches)
            ?: return@mapIndexedNotNull null
        index to descriptor
    }

private fun List<Pair<Int, MethodCall>>.singleIndexOrNull(descriptor: MethodCall): Int? =
    singleOrNull { (_, actual) -> actual == descriptor }?.first

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction?.methodReference(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

private fun FiveRegisterInstruction.registers(): List<Int> =
    listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)

private const val ENGLISH_ANCHOR_FIELD_NAME = "jasondevEnglishAnchorKey"
private const val ENGLISH_OWNER_METHOD_NAME = "jasondevShouldSuppressEnglishRetarget"
private const val ENGLISH_CLEAR_METHOD_NAME = "jasondevClearEnglishAnchor"
private val SOFT_KEY_VIEW_TYPE: String
    get() = GboardVersionBindings.softKeyViewType.descriptor
private data class HelperDescriptor(
    val name: String,
    val parameterTypes: List<String>,
    val returnType: String,
    val accessFlags: Int,
    val fingerprint: String,
)
private val ENGLISH_HELPER_FINGERPRINTS = mapOf(
    "Lqck;" to mapOf(
        ENGLISH_OWNER_METHOD_NAME to "66fdd876a7c46dfb57df7ee55f464ce82d660c3ea56586b71fa5ef24d7343797",
        ENGLISH_CLEAR_METHOD_NAME to "62d824d0d7a0775e24a99657cd2ab9194d5939b857ce186e6c1e87b06c320895",
    ),
    // 18.8.0 and 18.8.1 emit through `Lagyw;`/`Lagkl;` and the j/i resolver pair.
    "Lagyw;" to mapOf(
        ENGLISH_OWNER_METHOD_NAME to "2077ec480ba17eb818ce6824096edad085122538bb7170856bb8b24c2ea3cbf8",
        ENGLISH_CLEAR_METHOD_NAME to "5ed6a3b4daa5ed56d2d5c7d210f5813d11a7799f0c198eadf8d1a31a379f5f12",
    ),
    // 18.8.3 release: owner `Lqmf;`, event enum `Lqdz;`, helper fingerprints audited on
    // 18.8.3.1022711984-release-arm64-v8a.
    "Lqmf;" to mapOf(
        ENGLISH_OWNER_METHOD_NAME to "9b45b9592c9605a7981e069bcbcce2dad17e64397f140a6649c0f05108a3aac5",
        ENGLISH_CLEAR_METHOD_NAME to "9b3493d9c26d5d59d10a1e19e2cf3c4eab998c2bae77720dfd09255a9f5f3621",
    ),
)

/**
 * The two helpers this file emits, per pointer-owner class: the body bakes the release's tracker
 * class, event enum and resolver names, so the expected hash moves with the contract.
 */
private fun englishHelperMethods(ownerDescriptor: String): Set<HelperDescriptor> {
    val fingerprints = ENGLISH_HELPER_FINGERPRINTS[ownerDescriptor]
    if (fingerprints == null) {
        error(
            "No audited English helper fingerprints for pointer owner $ownerDescriptor; dump " +
                "the emitted helpers and add them to ENGLISH_HELPER_FINGERPRINTS.",
        )
    }
    return setOf(
        HelperDescriptor(
            ENGLISH_OWNER_METHOD_NAME,
            listOf(SOFT_KEY_VIEW_TYPE, "F", "F"),
            "Z",
            AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
            checkNotNull(fingerprints[ENGLISH_OWNER_METHOD_NAME]),
        ),
        HelperDescriptor(
            ENGLISH_CLEAR_METHOD_NAME,
            emptyList(),
            "V",
            AccessFlags.PRIVATE.value or AccessFlags.FINAL.value,
            checkNotNull(fingerprints[ENGLISH_CLEAR_METHOD_NAME]),
        ),
    )
}

/**
 * Dump helper fingerprints for a new owner descriptor (e.g., Lqmf; for 18.8.3 release).
 * Run the patch with this enabled, capture the output, then add to ENGLISH_HELPER_FINGERPRINTS.
 */
private fun dumpEnglishHelperFingerprints(ownerDescriptor: String, ownerClass: MutableClass): Set<HelperDescriptor> {
    val ownerMethod = englishHelperNames(ownerDescriptor).mapNotNull { name ->
        ownerClass.methods.find { it.name == name }
    }.firstOrNull() ?: error("No helper methods found on $ownerDescriptor")
    
    // Actually we need to find both methods after they're emitted
    return setOf()
}

private fun englishHelperNames(ownerDescriptor: String): Set<String> =
    englishHelperMethods(ownerDescriptor).mapTo(mutableSetOf()) { it.name }

private data class MethodCall(
    val definingClass: String,
    val name: String,
    val parameterTypes: List<String>,
    val returnType: String,
) {
    fun render(): String = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
}

private fun RuntimeCallId.methodCall(): MethodCall = RuntimeAbiCatalog.abi(this).let { abi ->
    MethodCall(abi.owner, abi.name, abi.parameters, abi.returnType)
}

private fun MethodReference.matches(call: MethodCall): Boolean =
    definingClass == call.definingClass &&
        name == call.name &&
        parameterTypes == call.parameterTypes &&
        returnType == call.returnType

private fun englishOwnerCall(targets: GboardPointerTargets) = MethodCall(
    targets.pointerOwner.ownerDescriptor,
    ENGLISH_OWNER_METHOD_NAME,
    listOf(SOFT_KEY_VIEW_TYPE, "F", "F"),
    "Z",
)
private val LONG_PRESS_OWNER_CALL =
    RuntimeCallId.LONG_PRESS_QUICK_ACTIONS_RUNTIME_MAYBE_ENSURE_LONG_PRESS_SCHEDULED.methodCall()
private val TOP_ROW_OWNER_CALL =
    RuntimeCallId.TOP_ROW_SWIPE_RUNTIME_MAYBE_ARM_AND_RESOLVE_TOP_ROW_OWNER.methodCall()
private val ZHUYIN_OWNER_CALL =
    RuntimeCallId.ZHUYIN_SLIDE_RUNTIME_MAYBE_CAPTURE_AND_SHOULD_SUPPRESS_RETARGET.methodCall()
private fun englishClearCall(targets: GboardPointerTargets) = MethodCall(
    targets.pointerOwner.ownerDescriptor,
    ENGLISH_CLEAR_METHOD_NAME,
    emptyList(),
    "V",
)
private val TOP_ROW_CLEAR_CALL = RuntimeCallId.TOP_ROW_SWIPE_RUNTIME_CLEAR_SWIPE_SESSION.methodCall()
private val TOP_ROW_FINISH_CALL = RuntimeCallId.TOP_ROW_SWIPE_RUNTIME_FINISH_SWIPE_SESSION.methodCall()
private val LONG_PRESS_CANCEL_CALL =
    RuntimeCallId.LONG_PRESS_QUICK_ACTIONS_RUNTIME_ON_GLOBE_POINTER_CANCEL.methodCall()
private val LONG_PRESS_FINISH_CALL =
    RuntimeCallId.LONG_PRESS_QUICK_ACTIONS_RUNTIME_ON_GLOBE_POINTER_FINISH.methodCall()
private val ZHUYIN_CLEAR_CALL = RuntimeCallId.ZHUYIN_SLIDE_RUNTIME_CLEAR_POINTER_STATE.methodCall()
private fun allTransformationCalls(targets: GboardPointerTargets) = listOf(
    englishOwnerCall(targets),
    LONG_PRESS_OWNER_CALL,
    TOP_ROW_OWNER_CALL,
    ZHUYIN_OWNER_CALL,
    englishClearCall(targets),
    TOP_ROW_CLEAR_CALL,
    TOP_ROW_FINISH_CALL,
    LONG_PRESS_CANCEL_CALL,
    LONG_PRESS_FINISH_CALL,
    ZHUYIN_CLEAR_CALL,
)