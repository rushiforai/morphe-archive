/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.newx.misc.videoscrolling

import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.settings.SettingReadRegisterConstraint
import app.crimera.patches.settings.ToggleSettingDefinition
import app.crimera.patches.settings.injectRead
import app.crimera.patches.newx.settings.newXToggle
import app.crimera.patches.settings.settingStrings
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.bytecode.Target
import app.crimera.bytecode.insertHook
import app.crimera.patches.common.requireExactlyOne
import app.crimera.patches.common.scopedMatchAllOrNull
import app.crimera.patches.common.valueReachesRegister
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.Match
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.string
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.numberOfParameterRegisters
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.registersUsed
import app.morphe.util.cloneMutable
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction23x
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val MODIFIER_DESCRIPTOR = "Landroidx/compose/ui/Modifier;"
private const val FUNCTION1_DESCRIPTOR = "Lkotlin/jvm/functions/Function1;"
private const val FUNCTION4_DESCRIPTOR = "Lkotlin/jvm/functions/Function4;"
private const val COMPOSER_DESCRIPTOR = "Landroidx/compose/runtime/Composer;"

private const val PAGER_PARAMETER_PREFIX = "Landroidx/compose/foundation/pager/"
private const val LAYOUT_PARAMETER_PREFIX = "Landroidx/compose/foundation/layout/"
private const val UI_PARAMETER_PREFIX = "Landroidx/compose/ui/"
private const val SNAPPING_PARAMETER_PREFIX = "Landroidx/compose/foundation/gestures/snapping/"
private const val NESTED_SCROLL_PARAMETER_PREFIX = "Landroidx/compose/ui/input/nestedscroll/"
private const val FOUNDATION_PARAMETER_PREFIX = "Landroidx/compose/foundation/"

// R8 merges Compose's PagerKt into a repackaged library holder whose generated package and method
// name move between releases (12.28: Lcom/google/android/play/core/appupdate/b;, 12.29:
// Lcom/bumptech/glide/e;). Match the stable Compose ABI parameter roles and the non-obfuscated
// orientation enum instead of the holder's identity. Prefix declarations use Morphe's
// STARTS_WITH parameter semantics; primitives stay exact.
private val VERTICAL_PAGER_PARAMETERS_17 =
    listOf(
        PAGER_PARAMETER_PREFIX,
        MODIFIER_DESCRIPTOR,
        LAYOUT_PARAMETER_PREFIX,
        PAGER_PARAMETER_PREFIX,
        "I",
        UI_PARAMETER_PREFIX,
        SNAPPING_PARAMETER_PREFIX,
        "Z",
        FUNCTION1_DESCRIPTOR,
        "L",
        SNAPPING_PARAMETER_PREFIX,
        FOUNDATION_PARAMETER_PREFIX,
        FUNCTION4_DESCRIPTOR,
        COMPOSER_DESCRIPTOR,
        "I",
        "I",
        "I",
    )

private const val GESTURES_CLASS_PREFIX = "Landroidx/compose/foundation/gestures/"
private const val STRING_DESCRIPTOR = "Ljava/lang/String;"
private const val BOOLEAN_DESCRIPTOR = "Z"
private const val SIDE_PANEL_AUTO_ADVANCE_FLAG =
    "xlite_immersive_replies_side_panel_auto_advance_enabled"
private const val PERSISTENT_AUTO_ADVANCE_KEY =
    "persistent_video_settings_auto_advance_enabled"
private const val PERSISTENT_SETTINGS_PREFIX =
    "PersistentVideoSettings(hasLockedPlaybackSpeed="
private const val PERSISTENT_AUTO_ADVANCE_LABEL = ", isAutoAdvanceEnabled="

private val INVOKE_OPCODES =
    setOf(
        Opcode.INVOKE_VIRTUAL,
        Opcode.INVOKE_VIRTUAL_RANGE,
        Opcode.INVOKE_STATIC,
        Opcode.INVOKE_STATIC_RANGE,
        Opcode.INVOKE_DIRECT,
        Opcode.INVOKE_DIRECT_RANGE,
        Opcode.INVOKE_INTERFACE,
        Opcode.INVOKE_INTERFACE_RANGE,
    )

private val MOVE_OPCODES =
    setOf(
        Opcode.MOVE,
        Opcode.MOVE_FROM16,
        Opcode.MOVE_16,
        Opcode.MOVE_OBJECT,
        Opcode.MOVE_OBJECT_FROM16,
        Opcode.MOVE_OBJECT_16,
    )

private object SidePanelAutoAdvanceFlagFingerprint : Fingerprint(
    filters = listOf(string(SIDE_PANEL_AUTO_ADVANCE_FLAG)),
)

private object PersistentVideoSettingsToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = STRING_DESCRIPTOR,
    parameters = emptyList(),
    filters = listOf(
        string(PERSISTENT_SETTINGS_PREFIX),
    ),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            instruction.opcode in setOf(Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO) &&
                instruction.getReference<StringReference>()?.string == PERSISTENT_AUTO_ADVANCE_LABEL
        } == true
    },
)

private fun persistentAutoAdvanceStoreFingerprint(settingsDescriptor: String) =
    Fingerprint(
        filters = listOf(string(PERSISTENT_AUTO_ADVANCE_KEY)),
        custom = { method, _ ->
            val instructions = method.implementation?.instructions?.toList().orEmpty()
            val readsBoolean = instructions.any { instruction ->
                instruction.opcode in INVOKE_OPCODES &&
                    instruction.getReference<MethodReference>()?.let { ref ->
                        ref.name == "getBoolean" &&
                            ref.returnType == BOOLEAN_DESCRIPTOR &&
                            ref.parameterTypes.map(CharSequence::toString) ==
                                listOf(STRING_DESCRIPTOR, BOOLEAN_DESCRIPTOR)
                    } == true
            }
            val constructsSettings = instructions.any { instruction ->
                instruction.opcode in setOf(Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE) &&
                    instruction.getReference<MethodReference>()?.let { ref ->
                        ref.definingClass == settingsDescriptor && ref.name == "<init>"
                    } == true
            }
            readsBoolean && constructsSettings
        },
    )

private val verticalPagerFingerprints = listOf(VERTICAL_PAGER_PARAMETERS_17,
    VERTICAL_PAGER_PARAMETERS_17.toMutableList().apply { add(12, PAGER_PARAMETER_PREFIX) },
).map { parameters -> Fingerprint(
    returnType = "V",
    parameters = parameters,
    filters = listOf(
        // Orientation.Vertical
        fieldAccess(
            opcode = Opcode.SGET_OBJECT,
            definingClass = GESTURES_CLASS_PREFIX,
            name = "Vertical"
        )
    ),
    custom = { method, _ ->
        method.parameterTypes[9].startsWith(NESTED_SCROLL_PARAMETER_PREFIX) ||
            method.parameterTypes[9].startsWith(PAGER_PARAMETER_PREFIX)
    },
) }

private fun patchVerticalPager(
    match: Match,
    setting: ToggleSettingDefinition,
) {
    val method = match.method
    if (method.instructions.isEmpty()) {
        throw PatchException("NewX VerticalPager target has no instructions: ${match.originalMethod}")
    }
    val p0Register = method.p0Register
    val booleanParamIndex = requireExactlyOne(
        "NewX VerticalPager userScrollEnabled parameter",
        method.parameterTypes.indices.filter { method.parameterTypes[it].toString() == "Z" },
    )
    val userScrollEnabledRegister = p0Register + booleanParamIndex
    val defaultMaskRegister = p0Register + method.parameterTypes.lastIndex
    if (userScrollEnabledRegister > 255 || defaultMaskRegister > 255) {
        throw PatchException(
            "NewX VerticalPager parameter registers exceed bytecode encoding limits: " +
                "userScrollEnabled=v$userScrollEnabledRegister, defaultMask=v$defaultMaskRegister",
        )
    }

    val read =
        setting.injectRead(
            method = method,
            index = 0,
            registerConstraint = SettingReadRegisterConstraint.FOUR_BIT,
        )
    if (read.register == userScrollEnabledRegister || read.register == defaultMaskRegister) {
        throw PatchException(
            "NewX VerticalPager setting register aliases a parameter: v${read.register}",
        )
    }

    // The old external label was anchored on the method's original first instruction, which is
    // exactly the instruction the injected read left behind its own block, so
    // `Target.Original` addresses it. The plain insertion kept incoming labels on that
    // instruction, so the branch policy stays `false`.
    method.insertHook(
        index = read.nextIndex,
        relocateBranchTargets = false,
    ) {
        ifEqz(read.register, Target.Original)
        // Clears `userScrollEnabled` and drops the `UserScrollEnabled` bit (0x100) from the
        // Compose default-parameter mask of the trailing parameters.
        constInt(userScrollEnabledRegister, 0)
        if (method.parameterTypes.size == VERTICAL_PAGER_PARAMETERS_17.size) {
            constInt(read.register, -0x101)
            add(
                BuilderInstruction23x(
                    Opcode.AND_INT,
                    defaultMaskRegister,
                    defaultMaskRegister,
                    read.register,
                ),
            )
        }
    }
}

@Suppress("unused")
val newXDisableVideoScrollingPatch =
    patch(
        name = "NewX: Disable video player scrolling",
        description =
            "Disables vertical swipes and optional auto-advance in the NewX video player while keeping playback controls and other gestures available.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")

        val disableVideoScrolling =
            newXToggle(
                id = "newx.post_actions_media.disable_video_scrolling",
                category = Categories.POST_ACTIONS_MEDIA,
                strings = settingStrings("piko_newx_disable_video_scrolling"),
                order = 180,
                defaultValue = false,
            )

        val disableVideoAutoAdvance =
            newXToggle(
                id = "newx.post_actions_media.disable_video_auto_advance",
                category = Categories.POST_ACTIONS_MEDIA,
                strings = settingStrings("piko_newx_disable_video_auto_advance"),
                order = 182,
                defaultValue = false,
            )

        execute {
            val matches = verticalPagerFingerprints.flatMap { it.scopedMatchAllOrNull().orEmpty() }
            if (matches.size != 1) {
                throw PatchException(
                    "Expected one NewX VerticalPager implementation, found ${matches.size}: " +
                        matches.joinToString { it.originalMethod.toString() },
                )
            }
            patchVerticalPager(matches.single(), disableVideoScrolling)
            patchSidePanelAutoAdvanceFlag(disableVideoAutoAdvance)
            patchPersistentVideoAutoAdvance(disableVideoAutoAdvance)
        }
    }

/**
 * Forces `xlite_immersive_replies_side_panel_auto_advance_enabled` to false when
 * "Disable video auto-advance" is enabled.
 */
private fun patchSidePanelAutoAdvanceFlag(setting: ToggleSettingDefinition) {
    val match = requireExactlyOne(
        "NewX immersive side-panel auto-advance feature flag reader",
        SidePanelAutoAdvanceFlagFingerprint.scopedMatchAllOrNull().orEmpty(),
    )
    val method = match.method
    val instructions = method.instructions.toList()
    val stringIndex = requireExactlyOne(
        "NewX side-panel auto-advance string constant in $method",
        instructions.indices.filter { index ->
            instructions[index].opcode in setOf(Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO) &&
                instructions[index].getReference<StringReference>()?.string == SIDE_PANEL_AUTO_ADVANCE_FLAG
        },
    )
    val stringRegister = (instructions[stringIndex] as OneRegisterInstruction).registerA
    val getBooleanIndex = requireExactlyOne(
        "NewX side-panel auto-advance getBoolean call in $method",
        instructions.indices.filter { index ->
            if (index <= stringIndex) return@filter false
            val instruction = instructions[index]
            if (instruction.opcode !in INVOKE_OPCODES) return@filter false
            val callee = instruction.getReference<MethodReference>() ?: return@filter false
            if (callee.name != "getBoolean" ||
                callee.returnType != BOOLEAN_DESCRIPTOR ||
                callee.parameterTypes.map(CharSequence::toString) !=
                    listOf(STRING_DESCRIPTOR, BOOLEAN_DESCRIPTOR)
            ) {
                return@filter false
            }
            val argOffset =
                if (instruction.opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)) 0 else 1
            val regs = instruction.registersUsed
            if (argOffset >= regs.size) return@filter false
            instructions.valueReachesRegister(stringIndex, stringRegister, index, regs[argOffset])
        },
    )
    val moveResultIndex = getBooleanIndex + 1
    val moveResult = instructions.getOrNull(moveResultIndex)
    if (moveResult == null || moveResult.opcode != Opcode.MOVE_RESULT) {
        throw PatchException("NewX side-panel auto-advance getBoolean has no move-result in $method")
    }
    val resultRegister = (moveResult as OneRegisterInstruction).registerA
    if (resultRegister > 15) {
        throw PatchException(
            "NewX side-panel auto-advance result register exceeds 4-bit encoding: v$resultRegister",
        )
    }

    val read = setting.injectRead(
        method = method,
        index = moveResultIndex + 1,
        excludedRegisters = listOf(resultRegister),
        registerConstraint = SettingReadRegisterConstraint.FOUR_BIT,
    )
    if (read.register == resultRegister) {
        throw PatchException(
            "NewX side-panel auto-advance setting register aliases result: v${read.register}",
        )
    }
    method.insertHook(
        index = read.nextIndex,
        relocateBranchTargets = false,
    ) {
        ifEqz(read.register, Target.Original)
        constInt(resultRegister, 0)
    }
}

/**
 * Forces `PersistentVideoSettings.isAutoAdvanceEnabled` to false in its primary constructor
 * whenever "Disable video auto-advance" is enabled, so immersive videos loop instead of advancing.
 */
private fun patchPersistentVideoAutoAdvance(setting: ToggleSettingDefinition) {
    val settingsMatch = requireExactlyOne(
        "NewX PersistentVideoSettings toString",
        PersistentVideoSettingsToStringFingerprint.scopedMatchAllOrNull().orEmpty(),
    )
    val settingsDescriptor = settingsMatch.originalClassDef.type
    val settingsClass = mutableClassDefBy(settingsDescriptor)

    val storeInitMatch = requireExactlyOne(
        "NewX PersistentVideoSettings auto-advance store initializer",
        persistentAutoAdvanceStoreFingerprint(settingsDescriptor).scopedMatchAllOrNull().orEmpty(),
    )
    val storeInstructions = storeInitMatch.originalMethod.implementation?.instructions?.toList()
        ?: throw PatchException(
            "NewX PersistentVideoSettings store initializer has no implementation: " +
                storeInitMatch.originalMethod,
        )
    val keyIndex = requireExactlyOne(
        "NewX persistent auto-advance preference key in ${storeInitMatch.originalMethod}",
        storeInstructions.indices.filter { index ->
            storeInstructions[index].opcode in setOf(Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO) &&
                storeInstructions[index].getReference<StringReference>()?.string == PERSISTENT_AUTO_ADVANCE_KEY
        },
    )
    val keyRegister = (storeInstructions[keyIndex] as OneRegisterInstruction).registerA
    val getBooleanIndex = requireExactlyOne(
        "NewX persistent auto-advance getBoolean call in ${storeInitMatch.originalMethod}",
        storeInstructions.indices.filter { index ->
            if (index <= keyIndex) return@filter false
            val instruction = storeInstructions[index]
            if (instruction.opcode !in INVOKE_OPCODES) return@filter false
            val callee = instruction.getReference<MethodReference>() ?: return@filter false
            if (callee.name != "getBoolean" ||
                callee.returnType != BOOLEAN_DESCRIPTOR ||
                callee.parameterTypes.map(CharSequence::toString) !=
                    listOf(STRING_DESCRIPTOR, BOOLEAN_DESCRIPTOR)
            ) {
                return@filter false
            }
            val argOffset =
                if (instruction.opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)) 0 else 1
            val regs = instruction.registersUsed
            if (argOffset >= regs.size) return@filter false
            storeInstructions.valueReachesRegister(keyIndex, keyRegister, index, regs[argOffset])
        },
    )
    val moveResultIndex = getBooleanIndex + 1
    val moveResult = storeInstructions.getOrNull(moveResultIndex)
    if (moveResult == null || moveResult.opcode != Opcode.MOVE_RESULT) {
        throw PatchException(
            "NewX persistent auto-advance getBoolean has no move-result in ${storeInitMatch.originalMethod}",
        )
    }
    val autoAdvanceReg = (moveResult as OneRegisterInstruction).registerA

    val reachableFromStore = computeMayReachSets(storeInstructions, moveResultIndex, autoAdvanceReg)
    val storeCtorBindings =
        storeInstructions.withIndex().flatMap { (index, instruction) ->
            if (index <= moveResultIndex) return@flatMap emptyList()
            if (instruction.opcode !in setOf(Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE)) {
                return@flatMap emptyList()
            }
            val callee = instruction.getReference<MethodReference>() ?: return@flatMap emptyList()
            if (callee.definingClass != settingsDescriptor || callee.name != "<init>") {
                return@flatMap emptyList()
            }
            val regs = instruction.registersUsed
            val live = reachableFromStore[index]
            booleanParameterIndicesMatching(callee, regs, live).map { paramIdx ->
                callee to paramIdx
            }
        }
    val (calledCtorRef, calledParamIndex) = requireExactlyOne(
        "NewX PersistentVideoSettings constructor binding for auto-advance in ${storeInitMatch.originalMethod}",
        storeCtorBindings,
    ) { "${it.first}#param${it.second}" }

    val (primaryCtor, primaryParamIndex) =
        resolvePrimaryAutoAdvanceConstructor(settingsClass, calledCtorRef, calledParamIndex)
    patchPersistentSettingsConstructor(settingsClass, primaryCtor, primaryParamIndex, setting)
}

/**
 * Walks from the constructor invoked by the store (possibly a Kotlin synthetic default-args
 * wrapper) to the primary constructor that stores the auto-advance boolean into a field.
 */
private fun resolvePrimaryAutoAdvanceConstructor(
    settingsClass: MutableClass,
    initialCtorRef: MethodReference,
    initialParamIndex: Int,
): Pair<MutableMethod, Int> {
    var currentRef = initialCtorRef
    var currentParamIndex = initialParamIndex
    repeat(3) {
        val currentMethod = requireExactlyOne(
            "NewX PersistentVideoSettings constructor $currentRef",
            settingsClass.methods.filter { method ->
                method.name == "<init>" &&
                    method.parameterTypes.map(CharSequence::toString) ==
                        currentRef.parameterTypes.map(CharSequence::toString)
            },
        )
        val instructions = currentMethod.implementation?.instructions?.toList()
            ?: throw PatchException("NewX PersistentVideoSettings constructor has no body: $currentMethod")
        val paramReg = instanceParameterRegister(currentMethod, currentParamIndex)
        val reachable = computeMayReachSets(instructions, -1, paramReg)

        val delegatingBindings =
            instructions.withIndex().flatMap { (index, instruction) ->
                if (instruction.opcode !in setOf(Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE)) {
                    return@flatMap emptyList()
                }
                val callee = instruction.getReference<MethodReference>() ?: return@flatMap emptyList()
                if (callee.definingClass != settingsClass.type || callee.name != "<init>") {
                    return@flatMap emptyList()
                }
                val regs = instruction.registersUsed
                booleanParameterIndicesMatching(callee, regs, reachable[index]).map { nextIdx ->
                    callee to nextIdx
                }
            }
        if (delegatingBindings.isNotEmpty()) {
            val (nextRef, nextParamIndex) = requireExactlyOne(
                "NewX PersistentVideoSettings delegating constructor call in $currentMethod",
                delegatingBindings,
            ) { "${it.first}#param${it.second}" }
            currentRef = nextRef
            currentParamIndex = nextParamIndex
            return@repeat
        }

        // Primary constructor: verify it actually writes a boolean field on `this` from paramReg.
        val receiverReg = currentMethod.p0Register
        val receiverReachable = computeMayReachSets(instructions, -1, receiverReg)
        val writtenFields =
            instructions.withIndex().mapNotNull { (index, instruction) ->
                if (instruction.opcode != Opcode.IPUT_BOOLEAN) return@mapNotNull null
                val field = instruction.getReference<FieldReference>() ?: return@mapNotNull null
                if (field.definingClass != settingsClass.type) return@mapNotNull null
                val twoReg = instruction as? TwoRegisterInstruction ?: return@mapNotNull null
                if (twoReg.registerB !in receiverReachable[index]) return@mapNotNull null
                if (twoReg.registerA !in reachable[index]) return@mapNotNull null
                field
            }.distinctBy { it.toString() }
        requireExactlyOne(
            "NewX PersistentVideoSettings isAutoAdvanceEnabled field write in $currentMethod",
            writtenFields,
        )
        return currentMethod to currentParamIndex
    }
    throw PatchException(
        "NewX PersistentVideoSettings constructor delegation exceeded depth limit in ${settingsClass.type}",
    )
}

private fun patchPersistentSettingsConstructor(
    settingsClass: MutableClass,
    constructor: MutableMethod,
    autoAdvanceParamIndex: Int,
    setting: ToggleSettingDefinition,
) {
    val implementation = constructor.implementation
        ?: throw PatchException("NewX PersistentVideoSettings constructor has no body: $constructor")
    if (constructor.parameterTypes[autoAdvanceParamIndex].toString() != BOOLEAN_DESCRIPTOR) {
        throw PatchException(
            "NewX PersistentVideoSettings auto-advance parameter $autoAdvanceParamIndex is not boolean: $constructor",
        )
    }
    val locals = implementation.registerCount - constructor.numberOfParameterRegisters
    val target =
        if (locals < 1) {
            constructor.cloneMutable(additionalRegisters = 1).also { widened ->
                settingsClass.methods.remove(constructor)
                settingsClass.methods.add(widened)
            }
        } else {
            constructor
        }

    val receiverRegister = target.p0Register
    val parameterRegisters =
        (receiverRegister until receiverRegister + target.numberOfParameterRegisters).toList()
    val inputRegister = instanceParameterRegister(target, autoAdvanceParamIndex)
    if (inputRegister > 15) {
        throw PatchException(
            "NewX PersistentVideoSettings auto-advance input register exceeds 4-bit encoding: v$inputRegister",
        )
    }

    val read = setting.injectRead(
        method = target,
        index = 0,
        excludedRegisters = parameterRegisters,
        registerConstraint = SettingReadRegisterConstraint.FOUR_BIT,
    )
    if (read.register in parameterRegisters) {
        throw PatchException(
            "NewX PersistentVideoSettings setting register aliases a constructor parameter: v${read.register}",
        )
    }

    target.insertHook(
        index = read.nextIndex,
        relocateBranchTargets = false,
    ) {
        ifEqz(read.register, Target.Original)
        constInt(inputRegister, 0)
    }
}

private fun instanceParameterRegister(method: MutableMethod, paramIndex: Int): Int {
    val precedingSlots =
        method.parameterTypes.take(paramIndex).sumOf { type ->
            if (type.toString() == "J" || type.toString() == "D") 2 else 1
        }
    return method.p0Register + 1 + precedingSlots
}

private fun booleanParameterIndicesMatching(
    callee: MethodReference,
    invokeRegisters: List<Int>,
    trackedRegisters: Set<Int>,
): List<Int> {
    var cursor = 1 // skip `this` receiver for invoke-direct
    val matched = mutableListOf<Int>()
    for ((paramIdx, paramType) in callee.parameterTypes.withIndex()) {
        val type = paramType.toString()
        if (cursor >= invokeRegisters.size) return emptyList()
        if (type == BOOLEAN_DESCRIPTOR && invokeRegisters[cursor] in trackedRegisters) {
            matched += paramIdx
        }
        cursor += if (type == "J" || type == "D") 2 else 1
    }
    return matched
}

/**
 * Forward may-reach analysis across conditional branches and moves so values preserved along
 * non-overwriting branches (such as Kotlin default-arg constructors) are tracked accurately.
 */
private fun computeMayReachSets(
    instructions: List<Instruction>,
    originIndex: Int,
    originRegister: Int,
): Array<MutableSet<Int>> {
    val size = instructions.size
    val inSets = Array(size) { mutableSetOf<Int>() }
    if (size == 0) return inSets
    val startIdx = if (originIndex < 0) 0 else originIndex + 1
    if (startIdx >= size) return inSets

    val offsets = IntArray(size)
    val offsetToIndex = HashMap<Int, Int>(size * 2)
    var running = 0
    for (i in 0 until size) {
        offsets[i] = running
        offsetToIndex[running] = i
        running += instructions[i].codeUnits
    }

    inSets[startIdx].add(originRegister)
    val worklist = ArrayDeque<Int>()
    worklist.addLast(startIdx)
    val queued = BooleanArray(size)
    queued[startIdx] = true

    fun propagate(targetIdx: Int, values: Set<Int>) {
        if (targetIdx !in 0 until size) return
        if (inSets[targetIdx].addAll(values) && !queued[targetIdx]) {
            worklist.addLast(targetIdx)
            queued[targetIdx] = true
        }
    }

    while (worklist.isNotEmpty()) {
        val idx = worklist.removeFirst()
        queued[idx] = false
        val insn = instructions[idx]
        val out = inSets[idx].toMutableSet()

        if (insn.opcode in MOVE_OPCODES) {
            val move = insn as TwoRegisterInstruction
            val carries = move.registerB in out
            out.remove(move.registerA)
            if (carries) out.add(move.registerA)
        } else if (insn.opcode.setsRegister() && insn.opcode != Opcode.CHECK_CAST) {
            val dst = (insn as? OneRegisterInstruction)?.registerA
            if (dst != null) {
                out.remove(dst)
                if (insn.opcode.setsWideRegister()) out.remove(dst + 1)
            }
        }

        if (out.isEmpty()) continue
        if (insn.opcode.canContinue() && idx + 1 < size) {
            propagate(idx + 1, out)
        }
        if (insn is OffsetInstruction && insn.opcode != Opcode.FILL_ARRAY_DATA) {
            val targetOffset = offsets[idx] + insn.codeOffset
            if (insn.opcode == Opcode.PACKED_SWITCH || insn.opcode == Opcode.SPARSE_SWITCH) {
                val payloadIdx = offsetToIndex[targetOffset]
                val payload = payloadIdx?.let { instructions[it] as? SwitchPayload }
                payload?.switchElements?.forEach { elem ->
                    offsetToIndex[offsets[idx] + elem.offset]?.let { caseIdx ->
                        propagate(caseIdx, out)
                    }
                }
            } else {
                offsetToIndex[targetOffset]?.let { branchIdx ->
                    propagate(branchIdx, out)
                }
            }
        }
    }
    return inSets
}
