package dev.jason.gboardpatches.patches.gboard.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardVersionBindings
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbi
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import java.util.WeakHashMap

internal enum class GboardFlagFamilyArgumentShape {
    FLAG_NAME_AND_RESULT,
    RECEIVER_AND_RESULT,
}

internal enum class GboardFlagFamilyFeature(
    val compositionOrder: Int,
    val runtimeCall: RuntimeCallId,
    val argumentShape: GboardFlagFamilyArgumentShape,
) {
    LANGUAGE_MODELS(
        5,
        RuntimeCallId.LANGUAGE_MODELS_RUNTIME_APPLY_FLAG_VALUE,
        GboardFlagFamilyArgumentShape.RECEIVER_AND_RESULT,
    ),
    DEVICE_INTELLIGENCE(
        10,
        RuntimeCallId.DEVICE_INTELLIGENCE_RUNTIME_APPLY_FLAG_VALUE,
        GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT,
    ),
    GRAMMAR_CHECKER(
        20,
        RuntimeCallId.GRAMMAR_CHECKER_RUNTIME_APPLY_FLAG_VALUE,
        GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT,
    ),
    INLINE_SUGGESTIONS(
        30,
        RuntimeCallId.INLINE_SUGGESTIONS_RUNTIME_APPLY_FLAG_VALUE,
        GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT,
    ),
    KEY_SHAPE_SELECTION(
        40,
        RuntimeCallId.KEY_SHAPE_SELECTION_RUNTIME_APPLY_FLAG_VALUE,
        GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT,
    ),
    GBOARD_DATA_BACKUP(
        45,
        RuntimeCallId.DATA_BACKUP_RUNTIME_APPLY_FLAG_VALUE,
        GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT,
    ),
    ADVANCED_VOICE_TYPING(
        200,
        RuntimeCallId.ADVANCED_VOICE_RUNTIME_AFTER_FLAG_VALUE,
        GboardFlagFamilyArgumentShape.RECEIVER_AND_RESULT,
    ),
    AI_WRITING_TOOLS(
        300,
        RuntimeCallId.AI_WRITING_TOOLS_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE,
        GboardFlagFamilyArgumentShape.RECEIVER_AND_RESULT,
    ),
    CLIPBOARD_CUSTOM_CHARACTER_LIMIT(
        500,
        RuntimeCallId.CLIPBOARD_CONTENT_LIMIT_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE,
        GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT,
    ),
    ENABLE_ACCESSIBILITY_LAYOUT(
        600,
        RuntimeCallId.ACCESSIBILITY_LAYOUT_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE,
        GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT,
    ),
        EMOJI_KITCHEN_BROWSE(
            650,
            RuntimeCallId.EMOJI_KITCHEN_BROWSE_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE,
            GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT,
        ),
        ENABLE_CURSOR_TRACKPAD_MODE(
        700,
        RuntimeCallId.CURSOR_TRACKPAD_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE,
        GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT,
    ),
    ENABLE_OCR_SCAN_TEXT(
        800,
        RuntimeCallId.OCR_RUNTIME_APPLY_FLAG_VALUE,
        GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT,
    ),
    USE_BLUETOOTH_MICROPHONE(
        900,
        RuntimeCallId.BLUETOOTH_MICROPHONE_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE,
        GboardFlagFamilyArgumentShape.RECEIVER_AND_RESULT,
    ),
    CLOSE_PROACTIVE_SUGGESTIONS(
        1000,
        RuntimeCallId.CLOSE_PROACTIVE_SUGGESTIONS_RUNTIME_APPLY_FLAG_VALUE,
        GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT,
    ),
    ACCESS_POINT_COUNT(
        1300,
        RuntimeCallId.ACCESS_POINT_COUNT_RUNTIME_APPLY_FLAG_VALUE,
        GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT,
    ),
    KEYPRESS_HAPTICS(
        1400,
        RuntimeCallId.KEYPRESS_HAPTICS_RUNTIME_APPLY_FLAG_VALUE,
        GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT,
    ),
    RAMBLER_CLOUD(
        1500,
        RuntimeCallId.RAMBLER_CLOUD_RUNTIME_APPLY_FLAG_VALUE,
        GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT,
    ),
    RAMBLER_DICTIONARY(
        1510,
        RuntimeCallId.RAMBLER_DICTIONARY_RUNTIME_APPLY_FLAG_VALUE,
        GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT,
    ),
    RAMBLER_CUSTOM_INSTRUCTIONS(
        1520,
        RuntimeCallId.RAMBLER_CUSTOM_INSTRUCTIONS_RUNTIME_APPLY_FLAG_VALUE,
        GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT,
    ),
    RAMBLER_CURSOR_EDITING(
        1530,
        RuntimeCallId.RAMBLER_CURSOR_EDITING_RUNTIME_APPLY_FLAG_VALUE,
        GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT,
    ),
    RAMBLER_APP_CONTEXT(
        1540,
        RuntimeCallId.RAMBLER_APP_CONTEXT_RUNTIME_APPLY_FLAG_VALUE,
        GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT,
    ),
    CUSTOMSETTINGS_UNDO_MAX_CHUNK(
        1600,
        RuntimeCallId.CUSTOMSETTINGS_RUNTIME_UNDO_MAX_CHUNK,
        GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT,
    ),
    CUSTOMSETTINGS_EMOJI_PICKER_COLUMNS(
        1620,
        RuntimeCallId.CUSTOMSETTINGS_RUNTIME_EMOJI_PICKER_COLUMNS,
        GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT,
    ),
    DISABLE_GIFS_STICKERS(
        1700,
        RuntimeCallId.FEATURE_FLAGS_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE,
        GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT,
    ),
    EDGE_TO_EDGE_KEYBOARD(
        1710,
        RuntimeCallId.FEATURE_FLAGS_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE,
        GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT,
    ),
    CLUTTER_FLAGS(
        1720,
        RuntimeCallId.FEATURE_FLAGS_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE,
        GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT,
    ),
    TYPING_LAYOUT_FLAGS(
        1730,
        RuntimeCallId.FEATURE_FLAGS_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE,
        GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT,
    ),
    VOICE_PROMO_FLAGS(
        1740,
        RuntimeCallId.FEATURE_FLAGS_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE,
        GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT,
    ),
    ;

    val spec: GboardFlagFamilyFeatureSpec
        get() = GboardFlagFamilyFeatureSpec(this, runtimeCall, argumentShape)
}

internal data class GboardFlagFamilyFeatureSpec(
    val feature: GboardFlagFamilyFeature,
    val runtimeCall: RuntimeCallId,
    val argumentShape: GboardFlagFamilyArgumentShape,
)

/**
 * The flag-store members the family hook rewrites for one release: the zero-argument getter on the
 * flag definition and that definition's own flag-name field.
 */
internal data class GboardFlagStoreTargets(
    /** Key for [GBOARD_FLAG_STOCK_CONTRACTS]; the audited shape, not necessarily the build's version. */
    val contractVersion: String,
    val flagNameField: GboardFieldTarget,
    val flagBoolGetter: GboardMethodTarget,
)

/**
 * Resolves the flag store by what the APK declares. The generated projection only describes
 * 18.6.3, so an 18.8 build falls through to the audited table instead of looking for `Lodo;`.
 */
internal fun gboardFlagStoreTargets(context: BytecodePatchContext): GboardFlagStoreTargets =
    selectReleaseTargets(
        context = context,
        projection = ::projectedFlagStoreTargets,
        probe = GboardFlagStoreTargets::flagBoolGetter,
        audited = GBOARD_FLAG_STORE_18_8,
    )

private fun projectedFlagStoreTargets() = GboardFlagStoreTargets(
    contractVersion = GboardVersionBindings.targetVersion,
    flagNameField = GboardVersionBindings.flagNameField,
    flagBoolGetter = GboardVersionBindings.flagBoolGetter,
)

/**
 * 18.8.3 flag-store shape: `Lomn;->g()` loads `Lomn;->f:Lomw;` then `Lomw;->a:Ljava/lang/Object;`,
 * and the flag name is `Lomn;->a:Ljava/lang/String;` on the getter's own class, as it was on
 * `Ladfs;` in 18.8.0. `Ladfs;->a:Ladej;` is a different static field (not a String) and cannot be
 * passed to a runtime that expects the flag name.
 */
private val GBOARD_FLAG_STORE_18_8 = GboardFlagStoreTargets(
    contractVersion = "18.8.3",
    flagNameField = GboardFieldTarget(
        classType = "Lomn;",
        name = "a",
        type = "Ljava/lang/String;",
    ),
    flagBoolGetter = GboardMethodTarget(
        classType = "Lomn;",
        name = "g",
        parameterTypes = emptyList(),
        returnType = "Ljava/lang/Object;",
    ),
)

internal fun interface GboardFlagFamilyTransformation {
    fun apply(
        method: MutableMethod,
        selectedFeatures: Collection<GboardFlagFamilyFeatureSpec>,
        store: GboardFlagStoreTargets,
    )
}

internal val gboardFlagFamilyTransformation = GboardFlagFamilyTransformation { method, specs, store ->
    if (specs.isEmpty()) return@GboardFlagFamilyTransformation

    val selected = specs.associateBy { spec -> spec.feature }
    check(selected.size == specs.size) { "Duplicate flag-family feature intent" }
    val ordered = selected.values.sortedBy { spec -> spec.feature.compositionOrder }
    check(ordered.zipWithNext().all { (left, right) ->
        left.feature.compositionOrder < right.feature.compositionOrder
    }) { "Duplicate flag-family composition order" }

    val plan = GboardFlagFamilyTransformationPlan.preflight(method, ordered, store)
    if (plan.state == GboardFlagFamilyTransformationState.PATCHED) {
        return@GboardFlagFamilyTransformation
    }
    plan.apply(method)
    GboardFlagFamilyTransformationPlan.preflight(method, ordered, store).also { verified ->
        check(verified.state == GboardFlagFamilyTransformationState.PATCHED) {
            "Flag-family transformation did not produce the selected exact call chain"
        }
    }
}

internal val gboardFlagFamilyComposerPatch = bytecodePatch(
    name = "Gboard Flag Family Composer",
    description = "Compose selected Gboard flag getter policies in one verified transformation.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute { }

    finalize {
        val selected = GboardFlagFamilyFeatureSelections.take(this)
        if (selected.isEmpty()) return@finalize

        val store = gboardFlagStoreTargets(this)
        mutableFieldOrThrow(store.flagNameField)
        gboardFlagFamilyTransformation.apply(
            findMutableMethodOrThrow(store.flagBoolGetter),
            selected,
            store,
        )
    }
}

internal fun gboardFlagFamilyFeaturePatch(
    description: String,
    feature: GboardFlagFamilyFeature,
) = bytecodePatch(description = description) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardFlagFamilyComposerPatch)

    execute {
        GboardFlagFamilyFeatureSelections.add(this, feature.spec)
    }
}

internal class GboardFlagFamilySelectionStore<K : Any> {
    private val selectedByContext = WeakHashMap<
        K,
        MutableMap<GboardFlagFamilyFeature, GboardFlagFamilyFeatureSpec>,
    >()

    @Synchronized
    fun add(context: K, spec: GboardFlagFamilyFeatureSpec) {
        val selected = selectedByContext.getOrPut(context) { linkedMapOf() }
        val existing = selected.putIfAbsent(spec.feature, spec)
        check(existing == null || existing == spec) {
            "Conflicting flag-family feature spec for ${spec.feature}"
        }
    }

    @Synchronized
    fun take(context: K): Collection<GboardFlagFamilyFeatureSpec> =
        selectedByContext.remove(context)?.values.orEmpty()
}

private object GboardFlagFamilyFeatureSelections {
    private val store = GboardFlagFamilySelectionStore<BytecodePatchContext>()

    fun add(context: BytecodePatchContext, spec: GboardFlagFamilyFeatureSpec) =
        store.add(context, spec)

    fun take(context: BytecodePatchContext): Collection<GboardFlagFamilyFeatureSpec> =
        store.take(context)
}

private enum class GboardFlagFamilyTransformationState {
    STOCK,
    PATCHED,
}

private data class GboardFlagFamilyTransformationPlan(
    val state: GboardFlagFamilyTransformationState,
    val returns: List<GboardFlagFamilyReturnPlan>,
    val receiverPreservationIndex: Int,
    val layout: FlagRegisterLayout,
) {
    fun apply(method: MutableMethod) {
        check(state == GboardFlagFamilyTransformationState.STOCK)
        returns.asReversed().forEach { returnPlan ->
            method.addInstructions(returnPlan.returnIndex, returnPlan.delegate)
        }
        method.addInstructions(
            receiverPreservationIndex,
            "move-object v${layout.receiverScratchRegister}, p0",
        )
        method.protectGuardedFlagCalls()
    }

    companion object {
        fun preflight(
            method: MutableMethod,
            selected: List<GboardFlagFamilyFeatureSpec>,
            store: GboardFlagStoreTargets,
        ): GboardFlagFamilyTransformationPlan {
            check(method.parameterTypes.isEmpty()) {
                "Flag-family composition requires the zero-argument flag getter"
            }
            selected.forEach(GboardFlagFamilyFeatureSpec::verifyRuntimeAbi)

            val instructions = method.implementation?.instructions
                ?: error("No instructions available in the flag getter")
            val layout = flagRegisterLayout(store.contractVersion)
            val registerCount = method.implementation!!.registerCount
            check(registerCount == layout.registerCount) {
                "Unexpected flag getter register layout for ${store.contractVersion}: " +
                    "expected ${layout.registerCount}, got $registerCount"
            }
            val receiverRegister = layout.receiverRegister
            check(receiverRegister < registerCount) {
                "Invalid receiver register $receiverRegister for register count $registerCount"
            }

            val returnIndices = method.returnInstructionIndices().filter { index ->
                instructions[index].opcode.name.normalized() == "RETURN_OBJECT"
            }
            check(returnIndices.size == 1) {
                "Flag getter must expose exactly one RETURN_OBJECT"
            }
            val resultRegistersByReturn = returnIndices.associateWith { returnIndex ->
                val resultRegister = (instructions[returnIndex] as? OneRegisterInstruction)?.registerA
                    ?: error("RETURN_OBJECT at $returnIndex does not expose registerA")
                check(resultRegister <= MAX_MOVE_RESULT_OBJECT_REGISTER) {
                    "RETURN_OBJECT at $returnIndex cannot be encoded by move-result-object"
                }
                resultRegister
            }
            // In 18.8.3, the result is materialized in p0 (receiver register 0), not in the receiver scratch register
            check(resultRegistersByReturn.values.single() == receiverRegister) {
                "Flag getter must materialize its result in the receiver register (v$receiverRegister)"
            }
            val needsFlagName = selected.any {
                it.argumentShape == GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT
            }
            val registers = GboardFlagFamilyRegisterPlan(
                receiver = layout.receiverScratchRegister,
                flagNameScratch = layout.flagNameScratchRegister.takeIf { needsFlagName },
            )

            val contract = gboardFlagStockContract(store.contractVersion)
            contract.snapshotField?.let { snapshotField ->
                val snapshots = instructions.filter { instruction ->
                    val load = instruction as? TwoRegisterInstruction
                    val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                    instruction.opcode.name.normalized() == "IGET_OBJECT" &&
                        load?.registerA == layout.flagNameScratchRegister &&
                        load?.registerB == receiverRegister &&
                        field?.definingClass == method.definingClass &&
                        field.name == snapshotField &&
                        field.type == contract.holderType
                }
                check(snapshots.size == 1) {
                    "Flag getter ${method.definingClass} must load its cached " +
                        "${contract.holderType} exactly once through v${layout.flagNameScratchRegister}; " +
                        "found ${snapshots.size} such loads for targetVersion " +
                        store.contractVersion
                }
            }

            val resultMaterializationIndex = instructions.indices.singleOrNull { index ->
                instructions[index].isFlagValueMaterialization(receiverRegister, layout.flagNameScratchRegister, contract)
            } ?: error(
                "Could not find the stock flag value load ${contract.holderType}->" +
                    "${contract.holderField}:Ljava/lang/Object; into v$receiverRegister for " +
                    "targetVersion ${store.contractVersion}; the getter's shape changed",
            )
            check(resultMaterializationIndex < returnIndices.single()) {
                "18.0.3 flag result materialization must precede RETURN_OBJECT"
            }

            // Materialize every instruction string before the first method mutation. In
            // particular, RuntimeCallEmitter validates invoke-35c/range encodability here for
            // every return x selected contribution instead of during the reverse apply loop.
            val returnPlans = returnIndices.map { returnIndex ->
                val resultRegister = resultRegistersByReturn.getValue(returnIndex)
                GboardFlagFamilyReturnPlan(
                    returnIndex = returnIndex,
                    delegate = buildFlagFamilyDelegate(selected, resultRegister, registers, store),
                )
            }

            val receiverMoves = instructions.indices.filter { index ->
                instructions[index].isReceiverPreservationMove(receiverRegister, layout.receiverScratchRegister)
            }
            val familyCallIndices = instructions.indices.filter { index ->
                instructions[index].isFlagFamilyRuntimeReference()
            }
            val resultRegister = resultRegistersByReturn.values.single()

            val state = when {
                receiverMoves.isEmpty() && familyCallIndices.isEmpty() ->
                    GboardFlagFamilyTransformationState.STOCK.also {
                        instructions.requireFormal1803ScratchLiveness(
                            resultMaterializationIndex = resultMaterializationIndex,
                            preservationIndex = null,
                            receiverScratchRegister = layout.receiverScratchRegister,
                        )
                    }
                // Case 1: Standard pattern - receiver saved to scratch before materialization
                receiverMoves == listOf(resultMaterializationIndex - 1) &&
                    instructions.hasExactSelectedCallChains(
                        returnIndices = returnIndices,
                        resultRegistersByReturn = resultRegistersByReturn,
                        selected = selected,
                        familyCallIndices = familyCallIndices,
                        registers = registers,
                        resultMaterializationIndex = resultMaterializationIndex,
                        flagNameField = store.flagNameField,
                        layout = layout,
                    ) && method.hasGuardedFlagCalls() -> GboardFlagFamilyTransformationState.PATCHED
                // Case 2: 18.8.3 pattern - result materialized directly into receiver register (p0)
                // No receiver preservation move needed because receiver == result register
                receiverMoves.isEmpty() && resultRegister == receiverRegister &&
                    !familyCallIndices.isEmpty() &&
                    instructions.hasExactSelectedCallChains(
                        returnIndices = returnIndices,
                        resultRegistersByReturn = resultRegistersByReturn,
                        selected = selected,
                        familyCallIndices = familyCallIndices,
                        registers = registers,
                        resultMaterializationIndex = resultMaterializationIndex,
                        flagNameField = store.flagNameField,
                        layout = layout,
                    ) && method.hasGuardedFlagCalls() -> GboardFlagFamilyTransformationState.PATCHED
                else -> error(
                    "Malformed or extraneous flag-family transformation before mutation: " +
                        "receiverMoves=$receiverMoves, familyCalls=$familyCallIndices, " +
                        "returns=$returnIndices, resultRegister=$resultRegister, receiverRegister=$receiverRegister",
                )
            }

            return GboardFlagFamilyTransformationPlan(
                state = state,
                returns = returnPlans,
                receiverPreservationIndex = resultMaterializationIndex,
                layout = layout,
            )
        }
    }
}

private data class GboardFlagFamilyReturnPlan(
    val returnIndex: Int,
    val delegate: String,
)

/** Ignore an extension linkage/initialization failure without clobbering the three live registers. */
internal fun MutableMethod.protectGuardedFlagCalls() {
    val code = checkNotNull(getMutableImplementation())
    val calls = code.instructions.indices.filter { index ->
        code.instructions[index].runtimeCallId() in GUARDED_FLAG_FAMILY_CALLS
    }
    calls.forEach { index ->
        check(code.instructions[index + 1].opcode.name.normalized() == "MOVE_RESULT_OBJECT")
        val resume = code.instructions[index + 2].location.addNewLabel()
        code.addCatch(ImmutableTypeReference("Ljava/lang/Throwable;"), code.instructions[index].location.addNewLabel(), resume, resume)
    }
}

private fun MutableMethod.hasGuardedFlagCalls(): Boolean {
    val code = checkNotNull(implementation)
    val instructions = code.instructions
    return instructions.indices.filter { index ->
        instructions[index].runtimeCallId() in GUARDED_FLAG_FAMILY_CALLS
    }.all { index ->
        val start = instructions.take(index).sumOf { it.codeUnits }
        val end = start + instructions.drop(index).take(2).sumOf { it.codeUnits }
        code.tryBlocks.count { block ->
            block.startCodeAddress == start && block.codeUnitCount == end - start &&
                block.exceptionHandlers.singleOrNull()?.let { handler ->
                    handler.exceptionType == "Ljava/lang/Throwable;" && handler.handlerCodeAddress == end
                } == true
        } == 1
    }
}

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction
    .isReceiverPreservationMove(receiverRegister: Int, receiverScratchRegister: Int): Boolean {
    return opcode.name.normalized() in setOf("MOVE_OBJECT", "MOVE_OBJECT_FROM16") &&
        this is TwoRegisterInstruction &&
        registerA == receiverScratchRegister &&
        registerB == receiverRegister
}

private fun GboardFlagFamilyFeatureSpec.verifyRuntimeAbi() {
    val abi = RuntimeAbiCatalog.abi(runtimeCall)
    val expectedParameters = when (argumentShape) {
        GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT ->
            listOf("Ljava/lang/String;", "Ljava/lang/Object;")
        GboardFlagFamilyArgumentShape.RECEIVER_AND_RESULT ->
            listOf("Ljava/lang/Object;", "Ljava/lang/Object;")
    }
    check(abi.parameters == expectedParameters && abi.returnType == "Ljava/lang/Object;") {
        "Flag-family Runtime ABI shape mismatch for $runtimeCall: ${abi.reference}"
    }
}

private fun GboardFlagFamilyFeatureSpec.delegate(
    resultRegister: Int,
    registers: GboardFlagFamilyRegisterPlan,
): String {
    val firstArgument = when (argumentShape) {
        GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT ->
            "v${checkNotNull(registers.flagNameScratch)}"
        GboardFlagFamilyArgumentShape.RECEIVER_AND_RESULT -> "v${registers.receiver}"
    }
    return emitFlagFamilyRuntimeCall(runtimeCall, "$firstArgument, v$resultRegister") +
        "\n\nmove-result-object v$resultRegister"
}

private fun buildFlagFamilyDelegate(
    selected: List<GboardFlagFamilyFeatureSpec>,
    resultRegister: Int,
    registers: GboardFlagFamilyRegisterPlan,
    store: GboardFlagStoreTargets,
): String = buildString {
    registers.flagNameScratch?.let { scratch ->
        if (store.flagNameField.isStatic) {
            append("sget-object v$scratch, ")
            append(store.flagNameField.reference)
        } else {
            append("iget-object v$scratch, v${registers.receiver}, ")
            append(store.flagNameField.reference)
        }
        append("\n\n")
    }
    append(selected.joinToString("\n\n") { spec -> spec.delegate(resultRegister, registers) })
}

private fun List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>
    .hasExactSelectedCallChains(
        returnIndices: List<Int>,
        resultRegistersByReturn: Map<Int, Int>,
        selected: List<GboardFlagFamilyFeatureSpec>,
        familyCallIndices: List<Int>,
        registers: GboardFlagFamilyRegisterPlan,
        resultMaterializationIndex: Int,
        flagNameField: GboardFieldTarget,
        layout: FlagRegisterLayout,
    ): Boolean {
    val callsBySegment = returnIndices.mapIndexed { ordinal, returnIndex ->
        val segmentStart = if (ordinal == 0) 0 else returnIndices[ordinal - 1] + 1
        familyCallIndices.filter { index -> index in segmentStart until returnIndex }
    }
    if (familyCallIndices.any { index -> index > returnIndices.last() }) return false
    if (callsBySegment.flatten() != familyCallIndices) return false

    val flagLoads = indices.filter { index -> get(index).isExactFlagNameLoad(registers, flagNameField) }
    val expectedFlagLoads = if (registers.flagNameScratch == null) {
        emptyList()
    } else {
        listOf(resultMaterializationIndex + 1)
    }
    if (flagLoads != expectedFlagLoads) return false

    requireFormal1803ScratchLiveness(
        resultMaterializationIndex = resultMaterializationIndex,
        preservationIndex = resultMaterializationIndex - 1,
        receiverScratchRegister = layout.receiverScratchRegister,
    )

    return callsBySegment.zip(returnIndices).all { (callIndices, returnIndex) ->
        if (callIndices.size != selected.size) return@all false
        val resultRegister = resultRegistersByReturn.getValue(returnIndex)
        callIndices.zip(selected).all { (invokeIndex, spec) ->
            hasExactSelectedDelegate(invokeIndex, resultRegister, spec, registers)
        }
    }
}

private fun List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>
    .hasExactSelectedDelegate(
        invokeIndex: Int,
        resultRegister: Int,
        spec: GboardFlagFamilyFeatureSpec,
        registers: GboardFlagFamilyRegisterPlan,
    ): Boolean {
    val invokeInstruction = getOrNull(invokeIndex) ?: return false
    val invoke = invokeInstruction as? FiveRegisterInstruction ?: return false
    val expectedFirstArgument = when (spec.argumentShape) {
        GboardFlagFamilyArgumentShape.FLAG_NAME_AND_RESULT ->
            checkNotNull(registers.flagNameScratch)
        GboardFlagFamilyArgumentShape.RECEIVER_AND_RESULT -> registers.receiver
    }
    if (
        invokeInstruction.opcode.name.normalized() != "INVOKE_STATIC" ||
        invoke.registerCount != 2 ||
        invoke.registerC != expectedFirstArgument ||
        invoke.registerD != resultRegister ||
        invokeInstruction.runtimeCallId() != spec.runtimeCall
    ) {
        return false
    }

    val moveResult = getOrNull(invokeIndex + 1) as? OneRegisterInstruction ?: return false
    if (
        moveResult.opcode.name.normalized() != "MOVE_RESULT_OBJECT" ||
        moveResult.registerA != resultRegister
    ) {
        return false
    }

    return true
}

/**
 * The stock body a Gboard flag getter must have before the family hook can rewrite it: exactly one
 * snapshot load that caches the holder instance, then that holder's Object value field copied into
 * the return register. Every release renames these classes, so the contract is stated per version
 * instead of being derived from the bindings: the names are the thing this gate exists to check.
 */
private data class GboardFlagStockContract(
    /** Field on the flag definition caching the holder, e.g. `Lodo;->f:Lody;`. Null when not checked. */
    val snapshotField: String?,
    /** Value field on the holder, e.g. `Lody;->a:Ljava/lang/Object;`. */
    val holderField: String,
    /** Descriptor of the holder class, e.g. `Lody;`. */
    val holderType: String,
)

private val GBOARD_FLAG_STOCK_CONTRACTS = listOf(
    "18.0.3" to GboardFlagStockContract(snapshotField = null, holderField = "c", holderType = "Lnrg;"),
    "18.6.3" to GboardFlagStockContract(snapshotField = "f", holderField = "a", holderType = "Lody;"),
    // 18.8.0 keeps the getter shape but renames it to Ladfs; and its holder to Ladgf;; audited in
    // tools/bindings/audits/frosted-and-flag-store-18.8.0.kt.
    "18.8.0" to GboardFlagStockContract(snapshotField = "f", holderField = "a", holderType = "Ladgf;"),
    // 18.8.3 keeps the same getter shape as 18.8.0 but the holder class is Lomw; and the
    // flag definition class is Lomn;; audited in rea-1883-release/apktool/smali_classes2/.
    "18.8.3" to GboardFlagStockContract(snapshotField = "f", holderField = "a", holderType = "Lomw;"),
)

/** Longest prefix match so a projection can carry a full build id such as 18.8.0.1022711984. */
private fun gboardFlagStockContract(version: String): GboardFlagStockContract =
    GBOARD_FLAG_STOCK_CONTRACTS
        .filter { (known, _) -> version == known || version.startsWith(known + ".") }
        .maxByOrNull { (known, _) -> known.length }
        ?.second
        ?: error(
            "No Gboard flag-store contract for targetVersion '$version'. The family hook rewrites a " +
                "getter only when its stock body loads a cached holder and copies that holder's Object " +
                "value field into the return register; without the release's class names the rewrite " +
                "cannot be verified, so it is refused instead of guessing. Supported: " +
                GBOARD_FLAG_STOCK_CONTRACTS.joinToString { it.first } +
                ". To add this build, dump the getter " +
                "(tools/bindings/MethodDump.java <apk> '<flagClass;>' g) and add the holder class, its " +
                "value field and the flag definition's snapshot field to GBOARD_FLAG_STOCK_CONTRACTS.",
        )

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction
    .isFlagValueMaterialization(
        receiverRegister: Int,
        flagNameScratchRegister: Int,
        contract: GboardFlagStockContract,
    ): Boolean {
    val load = this as? TwoRegisterInstruction ?: return false
    val field = (load as? ReferenceInstruction)?.reference as? FieldReference ?: return false
    return opcode.name.normalized() == "IGET_OBJECT" &&
        load.registerA == receiverRegister &&
        load.registerB == flagNameScratchRegister &&
        field.definingClass == contract.holderType &&
        field.name == contract.holderField &&
        field.type == "Ljava/lang/Object;"
}

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction
    .isExactFlagNameLoad(
        registers: GboardFlagFamilyRegisterPlan,
        flagNameField: GboardFieldTarget,
    ): Boolean {
    val scratch = registers.flagNameScratch ?: return false
    val load = this as? TwoRegisterInstruction ?: return false
    val field = (load as? ReferenceInstruction)?.reference as? FieldReference ?: return false
    return opcode.name.normalized() == "IGET_OBJECT" &&
        load.registerA == scratch && load.registerB == registers.receiver &&
        flagNameField.matches(field)
}

private fun List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>
    .requireFormal1803ScratchLiveness(
        resultMaterializationIndex: Int,
        preservationIndex: Int?,
        receiverScratchRegister: Int,
    ) {
    val receiverWrites = (0 until resultMaterializationIndex).filter { index ->
        (get(index) as? OneRegisterInstruction)?.registerA == receiverScratchRegister
    }
    check(receiverWrites == listOfNotNull(preservationIndex)) {
        "18.0.3 receiver scratch v$receiverScratchRegister liveness drift: $receiverWrites"
    }
}

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction.runtimeCallId():
    RuntimeCallId? {
    val reference = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    return ALL_FLAG_FAMILY_RUNTIME_CALLS.firstOrNull { call ->
        reference.matches(RuntimeAbiCatalog.abi(call))
    }
}

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction
    .isFlagFamilyRuntimeReference(): Boolean {
    val reference = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return ALL_FLAG_FAMILY_RUNTIME_CALLS.any { call ->
        val abi = RuntimeAbiCatalog.abi(call)
        reference.definingClass == abi.owner && reference.name == abi.name
    }
}

private fun MethodReference.matches(abi: RuntimeAbi): Boolean =
    definingClass == abi.owner &&
        name == abi.name &&
        parameterTypes == abi.parameters &&
        returnType == abi.returnType

private fun String.normalized(): String = uppercase().replace('-', '_').replace('/', '_')

private fun emitFlagFamilyRuntimeCall(call: RuntimeCallId, registers: String): String = when (call) {
    RuntimeCallId.KEYPRESS_HAPTICS_RUNTIME_APPLY_FLAG_VALUE -> RuntimeCallEmitter.invoke(
        RuntimeCallId.KEYPRESS_HAPTICS_RUNTIME_APPLY_FLAG_VALUE, registers,
    )
    RuntimeCallId.LANGUAGE_MODELS_RUNTIME_APPLY_FLAG_VALUE -> RuntimeCallEmitter.invoke(
        RuntimeCallId.LANGUAGE_MODELS_RUNTIME_APPLY_FLAG_VALUE,
        registers,
    )
    RuntimeCallId.ACCESS_POINT_COUNT_RUNTIME_APPLY_FLAG_VALUE -> RuntimeCallEmitter.invoke(
        RuntimeCallId.ACCESS_POINT_COUNT_RUNTIME_APPLY_FLAG_VALUE,
        registers,
    )
    RuntimeCallId.ACCESSIBILITY_LAYOUT_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE -> RuntimeCallEmitter.invoke(
        RuntimeCallId.ACCESSIBILITY_LAYOUT_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE,
        registers,
    )
    RuntimeCallId.ADVANCED_VOICE_RUNTIME_AFTER_FLAG_VALUE -> RuntimeCallEmitter.invoke(
        RuntimeCallId.ADVANCED_VOICE_RUNTIME_AFTER_FLAG_VALUE,
        registers,
    )
    RuntimeCallId.AI_WRITING_TOOLS_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE ->
        RuntimeCallEmitter.invoke(
            RuntimeCallId.AI_WRITING_TOOLS_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE,
            registers,
        )
    RuntimeCallId.BLUETOOTH_MICROPHONE_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE ->
        RuntimeCallEmitter.invoke(
            RuntimeCallId.BLUETOOTH_MICROPHONE_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE,
            registers,
        )
    RuntimeCallId.CLIPBOARD_CONTENT_LIMIT_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE ->
        RuntimeCallEmitter.invoke(
            RuntimeCallId.CLIPBOARD_CONTENT_LIMIT_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE,
            registers,
        )
    RuntimeCallId.CLOSE_PROACTIVE_SUGGESTIONS_RUNTIME_APPLY_FLAG_VALUE ->
        RuntimeCallEmitter.invoke(
            RuntimeCallId.CLOSE_PROACTIVE_SUGGESTIONS_RUNTIME_APPLY_FLAG_VALUE,
            registers,
        )
    RuntimeCallId.EMOJI_KITCHEN_BROWSE_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE ->
        RuntimeCallEmitter.invoke(
            RuntimeCallId.EMOJI_KITCHEN_BROWSE_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE,
            registers,
        )
    RuntimeCallId.CURSOR_TRACKPAD_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE ->
        RuntimeCallEmitter.invoke(
            RuntimeCallId.CLOSE_PROACTIVE_SUGGESTIONS_RUNTIME_APPLY_FLAG_VALUE,
            registers,
        )
    RuntimeCallId.CURSOR_TRACKPAD_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE ->
        RuntimeCallEmitter.invoke(
            RuntimeCallId.CURSOR_TRACKPAD_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE,
            registers,
        )
    RuntimeCallId.DATA_BACKUP_RUNTIME_APPLY_FLAG_VALUE -> RuntimeCallEmitter.invoke(
        RuntimeCallId.DATA_BACKUP_RUNTIME_APPLY_FLAG_VALUE,
        registers,
    )
    RuntimeCallId.DEVICE_INTELLIGENCE_RUNTIME_APPLY_FLAG_VALUE -> RuntimeCallEmitter.invoke(
        RuntimeCallId.DEVICE_INTELLIGENCE_RUNTIME_APPLY_FLAG_VALUE,
        registers,
    )
    RuntimeCallId.FEATURE_FLAGS_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE -> RuntimeCallEmitter.invoke(
        RuntimeCallId.FEATURE_FLAGS_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE,
        registers,
    )
    RuntimeCallId.GRAMMAR_CHECKER_RUNTIME_APPLY_FLAG_VALUE -> RuntimeCallEmitter.invoke(
        RuntimeCallId.GRAMMAR_CHECKER_RUNTIME_APPLY_FLAG_VALUE,
        registers,
    )
    RuntimeCallId.INLINE_SUGGESTIONS_RUNTIME_APPLY_FLAG_VALUE -> RuntimeCallEmitter.invoke(
        RuntimeCallId.INLINE_SUGGESTIONS_RUNTIME_APPLY_FLAG_VALUE,
        registers,
    )
    RuntimeCallId.KEY_SHAPE_SELECTION_RUNTIME_APPLY_FLAG_VALUE -> RuntimeCallEmitter.invoke(
        RuntimeCallId.KEY_SHAPE_SELECTION_RUNTIME_APPLY_FLAG_VALUE,
        registers,
    )
    RuntimeCallId.OCR_RUNTIME_APPLY_FLAG_VALUE -> RuntimeCallEmitter.invoke(
        RuntimeCallId.OCR_RUNTIME_APPLY_FLAG_VALUE,
        registers,
    )
    RuntimeCallId.CUSTOMSETTINGS_RUNTIME_UNDO_MAX_CHUNK -> RuntimeCallEmitter.invoke(
        RuntimeCallId.CUSTOMSETTINGS_RUNTIME_UNDO_MAX_CHUNK,
        registers,
    )
    RuntimeCallId.CUSTOMSETTINGS_RUNTIME_EMOJI_PICKER_COLUMNS -> RuntimeCallEmitter.invoke(
        RuntimeCallId.CUSTOMSETTINGS_RUNTIME_EMOJI_PICKER_COLUMNS,
        registers,
    )
    RuntimeCallId.RAMBLER_CLOUD_RUNTIME_APPLY_FLAG_VALUE -> RuntimeCallEmitter.invoke(
        RuntimeCallId.RAMBLER_CLOUD_RUNTIME_APPLY_FLAG_VALUE,
        registers,
    )
    RuntimeCallId.RAMBLER_DICTIONARY_RUNTIME_APPLY_FLAG_VALUE -> RuntimeCallEmitter.invoke(
        RuntimeCallId.RAMBLER_DICTIONARY_RUNTIME_APPLY_FLAG_VALUE,
        registers,
    )
    RuntimeCallId.RAMBLER_CUSTOM_INSTRUCTIONS_RUNTIME_APPLY_FLAG_VALUE -> RuntimeCallEmitter.invoke(
        RuntimeCallId.RAMBLER_CUSTOM_INSTRUCTIONS_RUNTIME_APPLY_FLAG_VALUE,
        registers,
    )
    RuntimeCallId.RAMBLER_CURSOR_EDITING_RUNTIME_APPLY_FLAG_VALUE -> RuntimeCallEmitter.invoke(
        RuntimeCallId.RAMBLER_CURSOR_EDITING_RUNTIME_APPLY_FLAG_VALUE,
        registers,
    )
    RuntimeCallId.RAMBLER_APP_CONTEXT_RUNTIME_APPLY_FLAG_VALUE -> RuntimeCallEmitter.invoke(
        RuntimeCallId.RAMBLER_APP_CONTEXT_RUNTIME_APPLY_FLAG_VALUE,
        registers,
    )
    else -> error("Runtime call $call does not belong to the flag family")
}

private data class GboardFlagFamilyRegisterPlan(
    val receiver: Int,
    val flagNameScratch: Int?,
)

private const val MAX_MOVE_RESULT_OBJECT_REGISTER = 255

/** Register layout for a given flag-store contract version. */
private data class FlagRegisterLayout(
    val registerCount: Int,
    val receiverRegister: Int,
    val flagNameScratchRegister: Int,
    val receiverScratchRegister: Int,
)

/**
 * Returns the register layout for the given contract version.
 * 18.0.3: 3 registers, receiver at v2, flagNameScratch at v0, receiverScratch at v1
 * 18.6.3: 3 registers, receiver at v2, flagNameScratch at v0, receiverScratch at v1
 * 18.8.0: 3 registers, receiver at v2, flagNameScratch at v0, receiverScratch at v1
 * 18.8.3: 4 registers, receiver at p0 (v0), flagNameScratch at v2, receiverScratch at v1
 */
private fun flagRegisterLayout(contractVersion: String): FlagRegisterLayout = when {
    contractVersion == "18.0.3" || contractVersion.startsWith("18.0.3.") -> FlagRegisterLayout(
        registerCount = 3,
        receiverRegister = 2,
        flagNameScratchRegister = 0,
        receiverScratchRegister = 1,
    )
    contractVersion == "18.6.3" || contractVersion.startsWith("18.6.3.") -> FlagRegisterLayout(
        registerCount = 3,
        receiverRegister = 2,
        flagNameScratchRegister = 0,
        receiverScratchRegister = 1,
    )
    contractVersion == "18.8.0" || contractVersion.startsWith("18.8.0.") -> FlagRegisterLayout(
        registerCount = 3,
        receiverRegister = 2,
        flagNameScratchRegister = 0,
        receiverScratchRegister = 1,
    )
    contractVersion == "18.8.3" || contractVersion.startsWith("18.8.3.") -> FlagRegisterLayout(
        registerCount = 3,
        receiverRegister = 0,  // p0 in 18.8.3 (parameter register 0, receiver comes in p0)
        flagNameScratchRegister = 1,  // v0 in 18.8.3 (register 1, first local)
        receiverScratchRegister = 2,  // v1 in 18.8.3 (register 2, second local)
    )
    else -> error("No register layout for contract version '$contractVersion'")
}

private val GUARDED_FLAG_FAMILY_CALLS = setOf(
    RuntimeCallId.LANGUAGE_MODELS_RUNTIME_APPLY_FLAG_VALUE,
    RuntimeCallId.KEYPRESS_HAPTICS_RUNTIME_APPLY_FLAG_VALUE,
    // The Backup & Restore runtime ships with the extension after the patch side does, so an APK
    // built before GboardDataBackupFlagRuntime exists must keep the stock flag result rather than
    // fail extension linkage.
    RuntimeCallId.DATA_BACKUP_RUNTIME_APPLY_FLAG_VALUE,
)

private val ALL_FLAG_FAMILY_RUNTIME_CALLS: Set<RuntimeCallId> = setOf(
    RuntimeCallId.KEYPRESS_HAPTICS_RUNTIME_APPLY_FLAG_VALUE,
    RuntimeCallId.LANGUAGE_MODELS_RUNTIME_APPLY_FLAG_VALUE,
    RuntimeCallId.ACCESS_POINT_COUNT_RUNTIME_APPLY_FLAG_VALUE,
    RuntimeCallId.ACCESSIBILITY_LAYOUT_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE,
    RuntimeCallId.ADVANCED_VOICE_RUNTIME_AFTER_FLAG_VALUE,
    RuntimeCallId.AI_WRITING_TOOLS_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE,
    RuntimeCallId.BLUETOOTH_MICROPHONE_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE,
    RuntimeCallId.CLIPBOARD_CONTENT_LIMIT_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE,
    RuntimeCallId.CLOSE_PROACTIVE_SUGGESTIONS_RUNTIME_APPLY_FLAG_VALUE,
    RuntimeCallId.CURSOR_TRACKPAD_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE,
    RuntimeCallId.DATA_BACKUP_RUNTIME_APPLY_FLAG_VALUE,
    RuntimeCallId.DEVICE_INTELLIGENCE_RUNTIME_APPLY_FLAG_VALUE,
    RuntimeCallId.FEATURE_FLAGS_RUNTIME_APPLY_OVERRIDDEN_FLAG_VALUE,
    RuntimeCallId.GRAMMAR_CHECKER_RUNTIME_APPLY_FLAG_VALUE,
    RuntimeCallId.INLINE_SUGGESTIONS_RUNTIME_APPLY_FLAG_VALUE,
    RuntimeCallId.KEY_SHAPE_SELECTION_RUNTIME_APPLY_FLAG_VALUE,
    RuntimeCallId.OCR_RUNTIME_APPLY_FLAG_VALUE,
    RuntimeCallId.CUSTOMSETTINGS_RUNTIME_UNDO_MAX_CHUNK,
    RuntimeCallId.CUSTOMSETTINGS_RUNTIME_EMOJI_PICKER_COLUMNS,
    RuntimeCallId.RAMBLER_CLOUD_RUNTIME_APPLY_FLAG_VALUE,
    RuntimeCallId.RAMBLER_DICTIONARY_RUNTIME_APPLY_FLAG_VALUE,
    RuntimeCallId.RAMBLER_CUSTOM_INSTRUCTIONS_RUNTIME_APPLY_FLAG_VALUE,
    RuntimeCallId.RAMBLER_CURSOR_EDITING_RUNTIME_APPLY_FLAG_VALUE,
    RuntimeCallId.RAMBLER_APP_CONTEXT_RUNTIME_APPLY_FLAG_VALUE,
)
