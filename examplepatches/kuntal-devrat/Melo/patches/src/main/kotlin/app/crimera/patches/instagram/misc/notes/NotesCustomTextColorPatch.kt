/*
 * Copyright (C) 2026 Melo
 *
 * Based on Notes custom color work by ViictorNunes (crimera/piko#2088),
 * rewritten without obfuscated hardcodes or preset-theme requirements.
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.instagram.misc.notes

import app.crimera.patches.instagram.misc.settings.settingsPatch
import app.crimera.patches.instagram.utils.Constants.COMPATIBILITY_INSTAGRAM
import app.crimera.patches.instagram.utils.Constants.PATCHES_DESCRIPTOR
import app.crimera.patches.instagram.utils.enableSettings
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.util.findInstructionIndicesReversed
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21t
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val NOTES_EXTENSION_DESCRIPTOR = "$PATCHES_DESCRIPTOR/notes/NotesCustomColorPatch;"
private const val EMPTY_NOTE_CONFIG_HELPER = "\$meloCreateEmptyNoteConfig"
private const val SYNC_PLAYBACK_COLOR_HELPER = "\$meloSyncPlaybackColor"
private const val COMPOSE_MUTABLE_STATE_CLASS = "Landroidx/compose/runtime/MutableState;"
private const val NOTE_BUBBLE_VIEW_CLASS = "Lcom/instagram/direct/inbox/notes/ui/NoteBubbleView;"
private const val NOTES_CREATION_BUBBLE_VIEW_CLASS =
    "Linstagram/features/direct/inbox/notes/creation/presentation/view/NotesCreationBubbleView;"

internal data class PlaybackColorBindings(
    val primaryColorMethod: MethodReference,
    val playbackColorStateField: FieldReference,
    val composeColorCtor: MethodReference,
    val setStateMethod: MethodReference,
)

internal data class NoteCustomThemeSlots(
    val bgSlot: Int,
    val primarySlot: Int,
    val secondarySlot: Int?,
)

private data class NoteThemeBindings(
    val themeClassDescriptor: String,
    val primaryHexFieldName: String,
    val bgHexFieldName: String,
    val bubblePrimaryIntField: FieldReference,
)

@Suppress("unused")
val notesCustomTextColorPatch = patch(
    name = "Custom color for Notes text & bubble",
    description = "Adds custom text and background bubble color pickers when creating Notes.",
) {
    dependsOn(settingsPatch)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        // 1. Discover NoteBubbleView.setColorCustomTheme and extract dynamic field/class mappings.
        val setColorCustomTheme = Fingerprint(
            definingClass = NOTE_BUBBLE_VIEW_CLASS,
            name = "setColorCustomTheme",
        ).method

        val themeBindings = inspectNoteBubbleColorBindings(setColorCustomTheme)
        val themeSlots = resolveNoteCustomThemeSlots(themeBindings)

        // 2. Locate IgNotesCreationFragment via unique themes_edit_button_view ID literal.
        val themeButtonMatch = Fingerprint(
            filters = listOf(resourceLiteral(ResourceType.ID, "themes_edit_button_view")),
        )
        val creationFragmentClass = themeButtonMatch.originalClassDef.type

        // 3. Hook NoteCustomTheme construction & allow custom colors even without a preset theme.
        val themeCtorBuilder = Fingerprint(
            definingClass = creationFragmentClass,
            filters = listOf(
                methodCall(
                    definingClass = themeBindings.themeClassDescriptor,
                    name = "<init>",
                ),
            ),
        ).method
        patchCreationThemeConstruction(themeCtorBuilder, themeBindings.themeClassDescriptor, themeSlots)

        // 4. Hook ComposeView attachment & Bubble Editor color pager tiles (slots 0 & 1).
        val bubblePickerMatch = Fingerprint(
            definingClass = creationFragmentClass,
            filters = listOf(resourceLiteral(ResourceType.ID, "composable_color_picker_container")),
        )
        attachViewHook(
            bubblePickerMatch.method,
            bubblePickerMatch.instructionMatches.first().index,
            "attachBubbleEditorColorPicker",
        )
        patchBubbleEditorComposePager(creationFragmentClass)
        patchBubbleEditorApplyButton()

        // 5. Hook NotesCreationBubbleView live preview (both themed 4-arg & default reset 1-arg).
        patchCreationBubblePreview()

        // 6. Hook creation primary-color helper (equalizer, Compose music play button, poll, location icons)
        //    and expose a live sync helper so changing custom text color updates the Compose play button.
        patchCreationAccessoryColors(creationFragmentClass, bubblePickerMatch.method)

        // 7. Hook NoteBubbleView render & text setters so custom text color sticks across all note types.
        patchNoteBubbleRendering(setColorCustomTheme, themeBindings.bubblePrimaryIntField)

        enableSettings("notesCustomTextColor")
    }
}

private fun inspectNoteBubbleColorBindings(setColorCustomTheme: MutableMethod): NoteThemeBindings {
    val themeClass = setColorCustomTheme.parameterTypes.firstOrNull()?.toString()
        ?: throw PatchException("NoteBubbleView.setColorCustomTheme has no theme parameter")
    val insns = setColorCustomTheme.implementation?.instructions
        ?: throw PatchException("NoteBubbleView.setColorCustomTheme has no implementation")

    val parseIndices = insns.indices.filter { idx ->
        val ref = (insns[idx] as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == "Landroid/graphics/Color;" && ref.name == "parseColor"
    }
    if (parseIndices.size < 2) {
        throw PatchException("Expected >= 2 Color.parseColor calls in setColorCustomTheme, found ${parseIndices.size}")
    }

    val primaryHexField = findPrecedingThemeStringField(insns, parseIndices[0], themeClass)
        ?: throw PatchException("Failed to locate primary text color field on $themeClass")
    val bgHexField = findPrecedingThemeStringField(insns, parseIndices[1], themeClass)
        ?: throw PatchException("Failed to locate background color field on $themeClass")
    val bubblePrimaryIntField = findFollowingBubbleIntField(insns, parseIndices[0])
        ?: throw PatchException("Failed to locate NoteBubbleView primary Integer field after parseColor")

    return NoteThemeBindings(
        themeClassDescriptor = themeClass,
        primaryHexFieldName = primaryHexField,
        bgHexFieldName = bgHexField,
        bubblePrimaryIntField = bubblePrimaryIntField,
    )
}

private fun findPrecedingThemeStringField(
    insns: List<Instruction>,
    fromIdx: Int,
    themeClass: String,
): String? {
    val start = maxOf(0, fromIdx - 14)
    for (i in fromIdx - 1 downTo start) {
        val inst = insns[i]
        if (inst.opcode != Opcode.IGET_OBJECT) continue
        val ref = (inst as? ReferenceInstruction)?.reference as? FieldReference ?: continue
        if (ref.definingClass == themeClass && ref.type == "Ljava/lang/String;") {
            return ref.name
        }
    }
    return null
}

private fun findFollowingBubbleIntField(insns: List<Instruction>, fromIdx: Int): FieldReference? {
    val end = minOf(insns.lastIndex, fromIdx + 12)
    for (i in fromIdx + 1..end) {
        val inst = insns[i]
        if (inst.opcode != Opcode.IPUT_OBJECT) continue
        val ref = (inst as? ReferenceInstruction)?.reference as? FieldReference ?: continue
        if (ref.definingClass == NOTE_BUBBLE_VIEW_CLASS && ref.type == "Ljava/lang/Integer;") {
            return ref
        }
    }
    return null
}

private fun resolveNoteCustomThemeSlots(bindings: NoteThemeBindings): NoteCustomThemeSlots {
    val ctor = Fingerprint(
        definingClass = bindings.themeClassDescriptor,
        name = "<init>",
        custom = { method, _ -> method.parameterTypes.size >= 8 },
    ).method

    val impl = ctor.implementation
        ?: throw PatchException("${bindings.themeClassDescriptor}.<init> has no implementation")
    val totalParamRegs = 1 + ctor.parameterTypes.sumOf { p ->
        val t = p.toString()
        if (t == "J" || t == "D") 2 else 1
    }
    val p0Reg = impl.registerCount - totalParamRegs

    val fieldToSlot = mutableMapOf<String, Int>()
    for (inst in impl.instructions) {
        if (inst.opcode != Opcode.IPUT_OBJECT || inst !is TwoRegisterInstruction) continue
        val ref = (inst as? ReferenceInstruction)?.reference as? FieldReference ?: continue
        if (ref.definingClass == bindings.themeClassDescriptor && ref.type == "Ljava/lang/String;") {
            val slot = inst.registerA - p0Reg
            if (slot > 0) {
                fieldToSlot[ref.name] = slot
            }
        }
    }

    val stringParamIndices = ctor.parameterTypes.mapIndexedNotNull { index, type ->
        if (type.toString() == "Ljava/lang/String;") index + 1 else null
    }.toSet()

    return resolveSlotsFromMap(
        fieldToSlot = fieldToSlot,
        bgFieldName = bindings.bgHexFieldName,
        primaryFieldName = bindings.primaryHexFieldName,
        stringSlots = stringParamIndices,
        themeClass = bindings.themeClassDescriptor,
    )
}

internal fun resolveSlotsFromMap(
    fieldToSlot: Map<String, Int>,
    bgFieldName: String,
    primaryFieldName: String,
    stringSlots: Set<Int>,
    themeClass: String,
): NoteCustomThemeSlots {
    val bgSlot = fieldToSlot[bgFieldName]
        ?: throw PatchException("Background field '$bgFieldName' not assigned in $themeClass.<init>")
    val primarySlot = fieldToSlot[primaryFieldName]
        ?: throw PatchException("Primary text field '$primaryFieldName' not assigned in $themeClass.<init>")
    val candidateSecondary = bgSlot + 3
    val secondarySlot = if (primarySlot - bgSlot == 5 && candidateSecondary in stringSlots) {
        candidateSecondary
    } else {
        null
    }
    return NoteCustomThemeSlots(
        bgSlot = bgSlot,
        primarySlot = primarySlot,
        secondarySlot = secondarySlot,
    )
}

private fun patchCreationThemeConstruction(
    method: MutableMethod,
    themeClass: String,
    slots: NoteCustomThemeSlots,
) {
    val ctorCallIdx = method.indexOfFirstInstructionOrThrow {
        val ref = getReference<MethodReference>()
        ref?.definingClass == themeClass && ref.name == "<init>"
    }

    val ctorCall = method.getInstruction(ctorCallIdx)
    val bgReg = ctorRegisterForSlot(ctorCall, slots.bgSlot)
    val primaryReg = ctorRegisterForSlot(ctorCall, slots.primarySlot)
    val secondaryReg = slots.secondarySlot?.let { ctorRegisterForSlot(ctorCall, it) }

    val nullThemeSkipJumpIdx = findNullThemeSkipJumpIndex(method, ctorCallIdx)
    val configNullGuard = nullThemeSkipJumpIdx?.let { findConfigNullGuard(method, it) }

    // Inject in strictly descending instruction order (ctorCallIdx > nullThemeSkipJumpIdx >
    // configNullGuard.ifEqzIdx) so earlier instruction indices stay valid.
    val hexOverrideSmali = buildString {
        appendLine("invoke-static/range {v$bgReg .. v$bgReg}, $NOTES_EXTENSION_DESCRIPTOR->overrideBubbleColorHex(Ljava/lang/String;)Ljava/lang/String;")
        appendLine("move-result-object v$bgReg")
        appendLine("invoke-static/range {v$primaryReg .. v$primaryReg}, $NOTES_EXTENSION_DESCRIPTOR->overrideTextColorHex(Ljava/lang/String;)Ljava/lang/String;")
        appendLine("move-result-object v$primaryReg")
        if (secondaryReg != null && secondaryReg != primaryReg && secondaryReg != bgReg) {
            appendLine("invoke-static/range {v$secondaryReg .. v$secondaryReg}, $NOTES_EXTENSION_DESCRIPTOR->overrideTextColorHex(Ljava/lang/String;)Ljava/lang/String;")
            appendLine("move-result-object v$secondaryReg")
        }
    }.trim()

    method.addInstructions(ctorCallIdx, hexOverrideSmali)

    if (nullThemeSkipJumpIdx != null) {
        val condInst = method.getInstruction<Instruction21t>(nullThemeSkipJumpIdx - 1)
        val scratchReg = condInst.registerA
        val continueTarget = method.getInstruction(nullThemeSkipJumpIdx + 1)
        method.addInstructions(
            nullThemeSkipJumpIdx,
            """
                invoke-static {}, $NOTES_EXTENSION_DESCRIPTOR->hasActiveCustomColor()Z
                move-result v$scratchReg
                if-nez v$scratchReg, :bypass_null_theme_skip
            """.trimIndent(),
            ExternalLabel("bypass_null_theme_skip", continueTarget),
        )
    }

    if (configNullGuard != null) {
        addEmptyNoteConfigHelper(method.definingClass, configNullGuard.configClass)
        val guardInst = method.getInstruction(configNullGuard.ifEqzIdx)
        val cfgReg = configNullGuard.configReg
        method.addInstructions(
            configNullGuard.ifEqzIdx,
            """
                if-nez v$cfgReg, :melo_has_config
                invoke-static {}, $NOTES_EXTENSION_DESCRIPTOR->hasActiveCustomColor()Z
                move-result v$cfgReg
                if-eqz v$cfgReg, :melo_no_custom_config
                invoke-static {}, ${method.definingClass}->$EMPTY_NOTE_CONFIG_HELPER()${configNullGuard.configClass}
                move-result-object v$cfgReg
                goto :melo_has_config
                :melo_no_custom_config
                const/4 v$cfgReg, 0x0
            """.trimIndent(),
            ExternalLabel("melo_has_config", guardInst),
        )
    }
}

private data class ConfigNullGuard(
    val ifEqzIdx: Int,
    val configReg: Int,
    val configClass: String,
)

private fun findConfigNullGuard(method: MutableMethod, nullThemeSkipJumpIdx: Int): ConfigNullGuard? {
    val insns = method.implementation?.instructions ?: return null
    val configClass = (nullThemeSkipJumpIdx - 1 downTo maxOf(0, nullThemeSkipJumpIdx - 12))
        .firstNotNullOfOrNull { idx ->
            val inst = insns[idx]
            if (inst.opcode == Opcode.IGET_OBJECT && inst is TwoRegisterInstruction) {
                (inst as? ReferenceInstruction)?.reference?.let { it as? FieldReference }?.definingClass
            } else {
                null
            }
        } ?: return null

    for (i in nullThemeSkipJumpIdx - 1 downTo 0) {
        val inst = insns[i]
        if (inst.opcode != Opcode.IGET_OBJECT || inst !is TwoRegisterInstruction) continue
        val ref = (inst as? ReferenceInstruction)?.reference as? FieldReference ?: continue
        if (ref.type != configClass) continue
        val next = insns.getOrNull(i + 1) as? Instruction21t ?: continue
        if (next.opcode == Opcode.IF_EQZ && next.registerA == inst.registerA) {
            return ConfigNullGuard(
                ifEqzIdx = i + 1,
                configReg = inst.registerA,
                configClass = configClass,
            )
        }
    }
    return null
}

private fun addEmptyNoteConfigHelper(ownerClass: String, configClass: String) {
    val owner = mutableClassDefBy(ownerClass)
    if (owner.methods.any { it.name == EMPTY_NOTE_CONFIG_HELPER }) {
        return
    }
    val configDef = classDefBy(configClass)
    val ctor = configDef.directMethods
        .filter { it.name == "<init>" }
        .maxByOrNull { it.parameterTypes.size }
        ?: throw PatchException("No constructor found on $configClass")

    val paramTypes = ctor.parameterTypes.map { it.toString() }
    val argRegs = paramTypes.sumOf { if (it == "J" || it == "D") 2 else 1 }
    val totalRegs = 1 + argRegs
    if (totalRegs > 16) {
        throw PatchException("$configClass.<init> requires $totalRegs registers, exceeds 4-bit helper limit")
    }

    val body = buildString {
        appendLine("new-instance v0, $configClass")
        var reg = 1
        for (p in paramTypes) {
            if (p == "J" || p == "D") {
                appendLine("const-wide/16 v$reg, 0x0")
                reg += 2
            } else {
                appendLine("const/4 v$reg, 0x0")
                reg += 1
            }
        }
        val paramDesc = paramTypes.joinToString("")
        if (argRegs == 0) {
            appendLine("invoke-direct {v0}, $configClass-><init>()V")
        } else {
            appendLine("invoke-direct/range {v0 .. v$argRegs}, $configClass-><init>($paramDesc)V")
        }
        appendLine("return-object v0")
    }.trim()

    val helper = ImmutableMethod(
        ownerClass,
        EMPTY_NOTE_CONFIG_HELPER,
        emptyList(),
        configClass,
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value or AccessFlags.SYNTHETIC.value,
        emptySet(),
        emptySet(),
        MutableMethodImplementation(totalRegs),
    ).toMutable().apply {
        addInstructions(0, body)
    }
    owner.methods.add(helper)
}

private fun findNullThemeSkipJumpIndex(method: MutableMethod, ctorCallIdx: Int): Int? {
    val insns = method.implementation?.instructions ?: return null
    val lowerBound = maxOf(8, ctorCallIdx - 280)
    for (i in ctorCallIdx - 1 downTo lowerBound) {
        val op = insns[i].opcode
        if (op != Opcode.GOTO && op != Opcode.GOTO_16 && op != Opcode.GOTO_32) continue
        if (insns[i - 1].opcode != Opcode.IF_NEZ) continue
        val precedingIfNezCount = ((i - 8) until i).count { idx -> insns[idx].opcode == Opcode.IF_NEZ }
        if (precedingIfNezCount >= 3) {
            return i
        }
    }
    return null
}

private fun ctorRegisterForSlot(inst: Instruction, slot: Int): Int {
    return when (inst) {
        is RegisterRangeInstruction -> inst.startRegister + slot
        is FiveRegisterInstruction -> when (slot) {
            0 -> inst.registerC
            1 -> inst.registerD
            2 -> inst.registerE
            3 -> inst.registerF
            4 -> inst.registerG
            else -> throw PatchException("Unsupported slot $slot for 5-register invoke-direct")
        }
        else -> throw PatchException("Unexpected instruction type for NoteCustomTheme.<init>: ${inst.opcode}")
    }
}

private fun attachViewHook(method: MutableMethod, resLiteralIdx: Int, extensionMethod: String) {
    val insns = method.implementation?.instructions
        ?: throw PatchException("View hook method ${method.name} has no instructions")
    val upperBound = minOf(insns.lastIndex, resLiteralIdx + 16)
    for (i in resLiteralIdx + 1..upperBound) {
        val inst = insns[i]
        if (inst.opcode == Opcode.IPUT_OBJECT && inst is TwoRegisterInstruction) {
            val viewReg = inst.registerA
            method.addInstructions(
                i,
                "invoke-static/range {v$viewReg .. v$viewReg}, $NOTES_EXTENSION_DESCRIPTOR->$extensionMethod(Landroid/view/View;)V",
            )
            return
        }
        if (inst.opcode == Opcode.RETURN_OBJECT && inst is OneRegisterInstruction) {
            val viewReg = inst.registerA
            method.addInstructions(
                i,
                "invoke-static/range {v$viewReg .. v$viewReg}, $NOTES_EXTENSION_DESCRIPTOR->$extensionMethod(Landroid/view/View;)V",
            )
            return
        }
    }
    throw PatchException("Failed to locate view assignment/return in ${method.name} for $extensionMethod")
}

private fun patchBubbleEditorComposePager(creationFragmentClass: String) {
    // 4a. Locate ThemeColorPicker pager builder (0x4018000000000000 = 6.0 per page + Math.ceil + 7/8/9f padding).
    val pagerMethod = Fingerprint(
        returnType = "V",
        filters = listOf(
            literal(6.0),
            methodCall(definingClass = "Ljava/lang/Math;", name = "ceil"),
            literal(8.0f),
            literal(7.0f),
            literal(9.0f),
        ),
    ).method

    // The public entry point in the same class flattens List<List<Integer>> before calling pagerMethod.
    val colorListMethod = mutableClassDefBy(pagerMethod.definingClass).methods.firstOrNull { m ->
        m != pagerMethod && m.returnType == "V" &&
            m.parameterTypes.any { it.toString().startsWith("L") } &&
            m.implementation?.instructions?.any {
                (it.opcode == Opcode.INVOKE_STATIC || it.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                    it.getReference<MethodReference>()?.let { ref ->
                        ref.definingClass == pagerMethod.definingClass && ref.name == pagerMethod.name
                    } == true
            } == true
    } ?: throw PatchException("Failed to locate ThemeColorPicker list builder in ${pagerMethod.definingClass}")

    val flattenInsns = colorListMethod.implementation?.instructions
        ?: throw PatchException("ThemeColorPicker list builder has no instructions")
    val flattenMoveIdx = (0 until flattenInsns.size - 1).firstOrNull { i ->
        val call = flattenInsns[i]
        val move = flattenInsns[i + 1]
        (call.opcode == Opcode.INVOKE_STATIC || call.opcode == Opcode.INVOKE_STATIC_RANGE) &&
            call.getReference<MethodReference>()?.let { ref ->
                ref.parameterTypes.size == 1 &&
                    ref.parameterTypes[0].toString() == "Ljava/lang/Iterable;" &&
                    (ref.returnType == "Ljava/util/ArrayList;" || ref.returnType == "Ljava/util/List;")
            } == true &&
            move.opcode == Opcode.MOVE_RESULT_OBJECT &&
            move is OneRegisterInstruction
    }?.plus(1) ?: throw PatchException("Failed to locate flatten call in ${colorListMethod.name}")
    val listReg = (flattenInsns[flattenMoveIdx] as OneRegisterInstruction).registerA
    colorListMethod.addInstructions(
        flattenMoveIdx + 1,
        """
        invoke-static/range {v$listReg .. v$listReg}, $NOTES_EXTENSION_DESCRIPTOR->prependBubbleEditorSentinels(Ljava/util/List;)Ljava/util/ArrayList;
        move-result-object v$listReg
        """.trimIndent(),
    )

    // 4b. Locate page renderer lambda (constructed in pagerMethod) & replace empty BoxKt.A02 with Image(DrawablePainter) for sentinels.
    val pagerInsns = pagerMethod.implementation?.instructions
        ?: throw PatchException("ThemeColorPicker pager method has no instructions")
    val pageLambdaType = pagerInsns.firstNotNullOfOrNull { inst ->
        if (inst.opcode == Opcode.NEW_INSTANCE) {
            val type = inst.getReference<TypeReference>()?.type
            if (type != null && mutableClassDefBy(type).methods.any { m ->
                    m.name == "invoke" && m.parameterTypes.size == 4 &&
                        m.implementation?.instructions?.any {
                            it.getReference<MethodReference>()?.definingClass == "Landroidx/compose/foundation/layout/BoxKt;" &&
                                it.getReference<MethodReference>()?.parameterTypes?.size == 3
                        } == true
                }) type else null
        } else null
    } ?: throw PatchException("Failed to locate ThemeColorPicker page lambda class")

    val pageInvokeMethod = mutableClassDefBy(pageLambdaType).methods.first {
        it.name == "invoke" && it.parameterTypes.size == 4 &&
            it.implementation?.instructions?.any { inst ->
                inst.getReference<MethodReference>()?.definingClass == "Landroidx/compose/foundation/layout/BoxKt;" &&
                    inst.getReference<MethodReference>()?.parameterTypes?.size == 3
            } == true
    }

    val drawableToPainterMethod = Fingerprint(
        parameters = listOf("Landroid/graphics/drawable/Drawable;"),
        filters = listOf(
            methodCall(
                definingClass = "Lcom/google/accompanist/drawablepainter/DrawablePainter;",
                name = "<init>",
            ),
        ),
    ).method
    val painterDescriptor = drawableToPainterMethod.returnType
    val drawableToPainterRef = "${drawableToPainterMethod.definingClass}->${drawableToPainterMethod.name}(Landroid/graphics/drawable/Drawable;)$painterDescriptor"

    val pageInsns = pageInvokeMethod.implementation?.instructions
        ?: throw PatchException("Page lambda invoke has no instructions")
    val boxIdx = pageInsns.indexOfFirst {
        it.getReference<MethodReference>()?.let { ref ->
            ref.definingClass == "Landroidx/compose/foundation/layout/BoxKt;" && ref.parameterTypes.size == 3
        } == true
    }
    if (boxIdx < 1) throw PatchException("Failed to locate BoxKt tile render call in $pageLambdaType")

    val boxInst = pageInvokeMethod.getInstruction(boxIdx) as FiveRegisterInstruction
    val afterBoxInst = pageInvokeMethod.getInstruction(boxIdx + 1)
    val boxRef = boxInst.getReference<MethodReference>()!!
    val composerReg = boxInst.registerC
    val modifierReg = boxInst.registerD
    val composerType = boxRef.parameterTypes[0].toString()
    val modifierType = boxRef.parameterTypes[1].toString()

    // Locate untinted Compose Image(Composer, Modifier, Painter) — NEVER Icon(...) which applies a solid tint.
    val composeImageCandidates = Fingerprint(
        parameters = listOf(composerType, modifierType, painterDescriptor),
        returnType = "V",
        filters = listOf(
            literal(0x38),
            literal(0x78),
            opcode(Opcode.INVOKE_STATIC_RANGE),
        ),
    ).matchAllOrNull().orEmpty()
    val composeImageMethod = composeImageCandidates.singleOrNull { match ->
        match.originalMethod.implementation?.instructions?.any { inst ->
            val ref = inst.getReference<MethodReference>() ?: return@any false
            ref.definingClass == match.originalMethod.definingClass &&
                ref.parameterTypes.size == 10 &&
                ref.parameterTypes.getOrNull(1)?.toString() == "Landroidx/compose/ui/Alignment;"
        } == true
    }?.originalMethod ?: throw PatchException("Failed to locate untinted Compose Image(Composer, Modifier, Painter)")
    val composeImageRef = "${composeImageMethod.definingClass}->${composeImageMethod.name}($composerType$modifierType$painterDescriptor)V"

    // Find the packed 64-bit Color long register loaded from the color wrapper right before BoxKt.A02.
    val colorLongReg = findColorLongRegister(pageInsns, boxIdx, modifierType)

    // Use the 2 dead 4-bit registers consumed right before BoxKt (clickable(MutableInteractionSource, Modifier, Function0)).
    val prevClickable = (boxIdx - 1 downTo maxOf(0, boxIdx - 6)).firstNotNullOfOrNull { idx ->
        val inst = pageInsns[idx]
        if (inst is FiveRegisterInstruction && inst.registerCount == 3) inst else null
    } ?: throw PatchException("Failed to find dead scratch registers before BoxKt in $pageLambdaType")
    val scratch0 = prevClickable.registerC
    val scratch1 = prevClickable.registerD
    if (scratch0 >= 15 || scratch1 != scratch0 + 1) {
        throw PatchException("Expected consecutive 4-bit scratch pair before BoxKt, got v$scratch0, v$scratch1")
    }

    pageInvokeMethod.addInstructionsWithLabels(
        boxIdx,
        """
        move-wide/from16 v$scratch0, v$colorLongReg
        invoke-static {v$scratch0, v$scratch1}, $NOTES_EXTENSION_DESCRIPTOR->getSentinelTileDrawableOrNull(J)Landroid/graphics/drawable/Drawable;
        move-result-object v$scratch0
        if-eqz v$scratch0, :melo_box_original
        invoke-static {v$scratch0}, $drawableToPainterRef
        move-result-object v$scratch0
        invoke-static {v$composerReg, v$modifierReg, v$scratch0}, $composeImageRef
        goto :melo_tile_done
        """.trimIndent(),
        ExternalLabel("melo_box_original", boxInst),
        ExternalLabel("melo_tile_done", afterBoxInst),
    )

    // 4c. Intercept clicks inside the exact switch arm containing -0x527704 (scan backward locally).
    val clickLambdaMatch = Fingerprint(
        parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
        returnType = "Ljava/lang/Object;",
        filters = listOf(literal(-0x527704)),
    )
    val clickMethod = clickLambdaMatch.method
    val clickInsns = clickMethod.implementation?.instructions
        ?: throw PatchException("Bubble Editor click lambda has no instructions")
    val unboxLitIdx = clickLambdaMatch.instructionMatches.first().index
    val castIdx = (unboxLitIdx - 1 downTo maxOf(0, unboxLitIdx - 28)).firstOrNull { i ->
        val inst = clickInsns[i]
        inst.opcode == Opcode.CHECK_CAST && inst is OneRegisterInstruction &&
            inst.getReference<TypeReference>()?.type == creationFragmentClass
    } ?: throw PatchException("Failed to locate creation fragment cast in ${clickMethod.definingClass}.${clickMethod.name}")
    val resolvedFragReg = (clickInsns[castIdx] as OneRegisterInstruction).registerA

    val localMoves = (castIdx - 1 downTo maxOf(0, castIdx - 15)).mapNotNull { i ->
        val inst = clickInsns[i]
        if (inst.opcode == Opcode.MOVE_RESULT && inst is OneRegisterInstruction) inst.registerA else null
    }
    if (localMoves.isEmpty()) {
        throw PatchException("Failed to locate colorInt register in ${clickMethod.definingClass}.${clickMethod.name}")
    }
    // Backward order sees index first and colorInt second when both p1 and p2 are unboxed.
    val resolvedColorReg = if (localMoves.size >= 2) localMoves[1] else localMoves[0]
    val resumeClickInst = clickMethod.getInstruction(castIdx + 1)

    clickMethod.addInstructionsWithLabels(
        castIdx + 1,
        """
        invoke-virtual/range {v$resolvedFragReg .. v$resolvedFragReg}, Landroidx/fragment/app/Fragment;->getContext()Landroid/content/Context;
        move-result-object v0
        invoke-static {v0, v$resolvedColorReg}, $NOTES_EXTENSION_DESCRIPTOR->onBubbleEditorSwatchClick(Landroid/content/Context;I)Z
        move-result v0
        if-eqz v0, :melo_continue_swatch
        sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
        return-object v0
        """.trimIndent(),
        ExternalLabel("melo_continue_swatch", resumeClickInst),
    )
}

private fun findColorLongRegister(insns: List<Instruction>, beforeIdx: Int, modifierType: String): Int {
    // Look backward for .background(Modifier, Shape, long) and trace the MOVE_WIDE_16/IGET_WIDE into its long pair.
    for (i in beforeIdx - 1 downTo maxOf(0, beforeIdx - 45)) {
        val inst = insns[i]
        if (inst.opcode == Opcode.INVOKE_STATIC && inst is FiveRegisterInstruction) {
            val ref = inst.getReference<MethodReference>() ?: continue
            if (ref.parameterTypes.size == 3 &&
                ref.parameterTypes[0].toString() == modifierType &&
                ref.parameterTypes[2].toString() == "J"
            ) {
                val argLo = inst.registerE
                for (j in i - 1 downTo maxOf(0, i - 6)) {
                    val prev = insns[j]
                    if ((prev.opcode == Opcode.MOVE_WIDE || prev.opcode == Opcode.MOVE_WIDE_FROM16 || prev.opcode == Opcode.MOVE_WIDE_16) &&
                        prev is TwoRegisterInstruction && prev.registerA == argLo
                    ) {
                        return prev.registerB
                    }
                }
            }
        }
    }
    throw PatchException("Failed to locate Bubble Editor color long register")
}

private fun patchCreationBubblePreview() {
    val applyColorsMethod = Fingerprint(
        definingClass = NOTES_CREATION_BUBBLE_VIEW_CLASS,
        parameters = listOf("L", "Ljava/lang/Integer;", "Ljava/lang/Integer;", "Ljava/lang/Integer;"),
        returnType = "V",
    ).method

    val impl = applyColorsMethod.implementation
        ?: throw PatchException("NotesCreationBubbleView applyColors method has no implementation")
    val paramStart = impl.registerCount - 5 // p0(this), p1(themePack), p2(bg), p3(primary), p4(secondary)
    val bubbleReg = paramStart + 2
    val primaryReg = paramStart + 3
    val secondaryReg = paramStart + 4

    applyColorsMethod.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p4}, $NOTES_EXTENSION_DESCRIPTOR->onBeforeCreationBubbleApplyColors(Landroid/view/View;Ljava/lang/Object;Ljava/lang/Integer;Ljava/lang/Integer;Ljava/lang/Integer;)V
            invoke-static/range {v$bubbleReg .. v$bubbleReg}, $NOTES_EXTENSION_DESCRIPTOR->overrideBubbleColorArgb(Ljava/lang/Integer;)Ljava/lang/Integer;
            move-result-object v$bubbleReg
            invoke-static/range {v$primaryReg .. v$primaryReg}, $NOTES_EXTENSION_DESCRIPTOR->overrideTextColorArgb(Ljava/lang/Integer;)Ljava/lang/Integer;
            move-result-object v$primaryReg
            invoke-static/range {v$secondaryReg .. v$secondaryReg}, $NOTES_EXTENSION_DESCRIPTOR->overrideTextColorArgb(Ljava/lang/Integer;)Ljava/lang/Integer;
            move-result-object v$secondaryReg
        """.trimIndent(),
    )

    val defaultResetMethod = Fingerprint(
        definingClass = NOTES_CREATION_BUBBLE_VIEW_CLASS,
        parameters = listOf("I"),
        returnType = "V",
        filters = listOf(string("noteContentText"), string("songTitleText")),
    ).method

    defaultResetMethod.findInstructionIndicesReversed { opcode == Opcode.RETURN_VOID }.forEach { retIdx ->
        defaultResetMethod.addInstructions(
            retIdx,
            "invoke-static/range {p0 .. p0}, $NOTES_EXTENSION_DESCRIPTOR->onAfterDefaultCreationBubbleBind(Landroid/view/View;)V",
        )
    }

}

// 4d. Keep bubble_editor_apply_button & bubble_editor_clear_button enabled when custom Note
// colors are chosen without an Instagram built-in preset (both StateFlow emit branches
// converge right before setEmojiCtaClickListener).
private fun patchBubbleEditorApplyButton() {
    val emitMethod = Fingerprint(
        returnType = "Ljava/lang/Object;",
        filters = listOf(
            literal(0.6f),
            methodCall(
                definingClass = NOTES_CREATION_BUBBLE_VIEW_CLASS,
                name = "setEmojiCtaClickListener",
            ),
        ),
    ).method

    val insns = emitMethod.implementation?.instructions
        ?: throw PatchException("Bubble Editor emit method has no instructions")
    val ctaIdx = insns.indexOfFirst { inst ->
        val ref = (inst as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == NOTES_CREATION_BUBBLE_VIEW_CLASS && ref.name == "setEmojiCtaClickListener"
    }
    if (ctaIdx < 0) {
        throw PatchException("Failed to locate setEmojiCtaClickListener in ${emitMethod.definingClass}.${emitMethod.name}")
    }
    emitMethod.addInstructions(
        ctaIdx,
        "invoke-static {}, $NOTES_EXTENSION_DESCRIPTOR->syncBubbleEditorButtonsFromEmit()V",
    )
}

private fun patchNoteBubbleRendering(
    setColorCustomTheme: MutableMethod,
    bubblePrimaryIntField: FieldReference,
) {
    val themeImpl = setColorCustomTheme.implementation
        ?: throw PatchException("NoteBubbleView.setColorCustomTheme has no implementation")
    val paramRegs = setColorCustomTheme.parameterTypes.size + 1
    val p0Reg = themeImpl.registerCount - paramRegs
    if (p0Reg >= 16) {
        throw PatchException("NoteBubbleView.setColorCustomTheme p0 reg ($p0Reg) exceeds 4-bit iget limit")
    }

    val fieldDescriptor =
        "${bubblePrimaryIntField.definingClass}->${bubblePrimaryIntField.name}:${bubblePrimaryIntField.type}"
    setColorCustomTheme.findInstructionIndicesReversed { opcode == Opcode.RETURN_VOID }.forEach { retIdx ->
        setColorCustomTheme.addInstructions(
            retIdx,
            """
                iget-object v0, p0, $fieldDescriptor
                invoke-static {p0, v0}, $NOTES_EXTENSION_DESCRIPTOR->onNoteBubbleThemeApplied(Landroid/view/View;Ljava/lang/Integer;)V
            """.trimIndent(),
        )
    }

    val bubbleSetterMethods = buildList {
        add(
            Fingerprint(
                definingClass = NOTE_BUBBLE_VIEW_CLASS,
                name = "setGameContent",
            ).method,
        )
        addAll(
            Fingerprint(
                definingClass = NOTE_BUBBLE_VIEW_CLASS,
                name = "setMusicContent",
            ).matchAll().map { it.method },
        )
        add(
            Fingerprint(
                definingClass = NOTE_BUBBLE_VIEW_CLASS,
                parameters = listOf("Ljava/lang/CharSequence;", "Ljava/lang/String;", "Ljava/lang/String;", "Z", "Z", "Z"),
                returnType = "V",
            ).method,
        )
        Fingerprint(
            definingClass = NOTE_BUBBLE_VIEW_CLASS,
            parameters = listOf(
                "Ljava/lang/CharSequence;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "I",
                "J",
                "Z",
            ),
            returnType = "V",
        ).matchOrNull()?.method?.let(::add)
    }

    for (setter in bubbleSetterMethods) {
        setter.findInstructionIndicesReversed { opcode == Opcode.RETURN_VOID }.forEach { retIdx ->
            setter.addInstructions(
                retIdx,
                "invoke-static/range {p0 .. p0}, $NOTES_EXTENSION_DESCRIPTOR->reapplyNoteBubbleColors(Landroid/view/View;)V",
            )
        }
    }
}

private fun patchCreationAccessoryColors(
    creationFragmentClass: String,
    bubblePickerMethod: MutableMethod,
) {
    if (!AccessFlags.STATIC.isSet(bubblePickerMethod.accessFlags) &&
        bubblePickerMethod.definingClass == creationFragmentClass
    ) {
        bubblePickerMethod.addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $NOTES_EXTENSION_DESCRIPTOR->recordActiveCreationFragment(Ljava/lang/Object;)V",
        )
    }

    val playbackMatch = Fingerprint(
        filters = listOf(resourceLiteral(ResourceType.ID, "music_note_playback_button_compose_view")),
    )
    val emitInsns = playbackMatch.method.implementation?.instructions
        ?: throw PatchException("Music playback Compose setup method has no instructions")
    val resIdx = playbackMatch.instructionMatches.first().index
    val bindings = resolvePlaybackColorBindings(emitInsns, resIdx, creationFragmentClass)

    val creationClassDef = mutableClassDefBy(creationFragmentClass)
    val primaryMethod = creationClassDef.methods.firstOrNull { method ->
        method.name == bindings.primaryColorMethod.name &&
            method.returnType == "I" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == creationFragmentClass
    } ?: throw PatchException(
        "Failed to resolve mutable primary color method ${bindings.primaryColorMethod.name} on $creationFragmentClass",
    )

    primaryMethod.findInstructionIndicesReversed { opcode == Opcode.RETURN }.forEach { retIdx ->
        val retReg = (primaryMethod.getInstruction(retIdx) as? OneRegisterInstruction)?.registerA
            ?: throw PatchException("Unexpected RETURN instruction in ${primaryMethod.name}")
        primaryMethod.addInstructions(
            retIdx,
            """
                invoke-static/range {p0 .. p0}, $NOTES_EXTENSION_DESCRIPTOR->recordActiveCreationFragment(Ljava/lang/Object;)V
                invoke-static/range {v$retReg .. v$retReg}, $NOTES_EXTENSION_DESCRIPTOR->overridePrimaryTextColor(I)I
                move-result v$retReg
            """.trimIndent(),
        )
    }

    addSyncPlaybackColorHelper(creationFragmentClass, bindings)
}

internal fun resolvePlaybackColorBindings(
    insns: List<Instruction>,
    resIdx: Int,
    creationFragmentClass: String,
): PlaybackColorBindings {
    val searchEnd = minOf(insns.lastIndex, resIdx + 60)

    val primaryCallIdx = (resIdx + 1..searchEnd).firstOrNull { idx ->
        val inst = insns[idx]
        if (inst.opcode != Opcode.INVOKE_STATIC && inst.opcode != Opcode.INVOKE_STATIC_RANGE) return@firstOrNull false
        val ref = (inst as? ReferenceInstruction)?.reference as? MethodReference ?: return@firstOrNull false
        ref.definingClass == creationFragmentClass &&
            ref.returnType == "I" &&
            ref.parameterTypes.size == 1 &&
            ref.parameterTypes[0].toString() == creationFragmentClass
    } ?: throw PatchException("Failed to locate Notes creation primary color call after playback ComposeView")

    val primaryColorMethod = (insns[primaryCallIdx] as ReferenceInstruction).reference as MethodReference

    val stateField = (primaryCallIdx - 1 downTo maxOf(resIdx, primaryCallIdx - 14)).firstNotNullOfOrNull { idx ->
        val inst = insns[idx]
        if (inst.opcode != Opcode.IGET_OBJECT) return@firstNotNullOfOrNull null
        val ref = (inst as? ReferenceInstruction)?.reference as? FieldReference ?: return@firstNotNullOfOrNull null
        if (ref.definingClass == creationFragmentClass && ref.type == COMPOSE_MUTABLE_STATE_CLASS) ref else null
    } ?: throw PatchException("Failed to locate playback button MutableState field on $creationFragmentClass")

    val ctorSearchEnd = minOf(insns.lastIndex, primaryCallIdx + 16)
    val ctorIdx = (primaryCallIdx + 1..ctorSearchEnd).firstOrNull { idx ->
        val inst = insns[idx]
        val ref = (inst as? ReferenceInstruction)?.reference as? MethodReference ?: return@firstOrNull false
        val isCtor = (inst.opcode == Opcode.INVOKE_DIRECT || inst.opcode == Opcode.INVOKE_DIRECT_RANGE) &&
            ref.name == "<init>" &&
            !ref.definingClass.startsWith("Ljava/") &&
            ref.parameterTypes.size == 1 &&
            ref.parameterTypes[0].toString() == "J"
        val isColorFactory = (inst.opcode == Opcode.INVOKE_STATIC || inst.opcode == Opcode.INVOKE_STATIC_RANGE) &&
            !ref.returnType.startsWith("Ljava/") &&
            ref.returnType.startsWith("L") &&
            ref.parameterTypes.size == 1 &&
            ref.parameterTypes[0].toString() == "I"
        isCtor || isColorFactory
    } ?: throw PatchException("Failed to locate Compose Color wrapper constructor after ${primaryColorMethod.name}")

    val composeColorCtor = (insns[ctorIdx] as ReferenceInstruction).reference as MethodReference

    val setSearchEnd = minOf(insns.lastIndex, ctorIdx + 8)
    val setStateMethod = (ctorIdx + 1..setSearchEnd).firstNotNullOfOrNull { idx ->
        val inst = insns[idx]
        if (inst.opcode != Opcode.INVOKE_INTERFACE && inst.opcode != Opcode.INVOKE_INTERFACE_RANGE) {
            return@firstNotNullOfOrNull null
        }
        val ref = (inst as? ReferenceInstruction)?.reference as? MethodReference ?: return@firstNotNullOfOrNull null
        if (ref.definingClass == COMPOSE_MUTABLE_STATE_CLASS &&
            ref.returnType == "V" &&
            ref.parameterTypes.size == 1 &&
            ref.parameterTypes[0].toString() == "Ljava/lang/Object;"
        ) {
            ref
        } else {
            null
        }
    } ?: throw PatchException("Failed to locate MutableState value setter after ${composeColorCtor.definingClass}.<init>")

    return PlaybackColorBindings(
        primaryColorMethod = primaryColorMethod,
        playbackColorStateField = stateField,
        composeColorCtor = composeColorCtor,
        setStateMethod = setStateMethod,
    )
}

private fun addSyncPlaybackColorHelper(
    creationFragmentClass: String,
    bindings: PlaybackColorBindings,
) {
    val owner = mutableClassDefBy(creationFragmentClass)
    if (owner.methods.any { it.name == SYNC_PLAYBACK_COLOR_HELPER }) {
        return
    }
    val stateFieldDesc =
        "${bindings.playbackColorStateField.definingClass}->${bindings.playbackColorStateField.name}:${bindings.playbackColorStateField.type}"
    val primaryMethodDesc =
        "${bindings.primaryColorMethod.definingClass}->${bindings.primaryColorMethod.name}($creationFragmentClass)I"
    val colorMethod = bindings.composeColorCtor
    val setStateDesc =
        "${bindings.setStateMethod.definingClass}->${bindings.setStateMethod.name}(Ljava/lang/Object;)V"
    val buildAndSetColorSmali = if (colorMethod.name == "<init>") {
        val colorClass = colorMethod.definingClass
        """
            int-to-long v1, v1
            const/16 v3, 0x20
            shl-long/2addr v1, v3
            new-instance v3, $colorClass
            invoke-direct {v3, v1, v2}, $colorClass-><init>(J)V
            invoke-interface {v0, v3}, $setStateDesc
        """.trimIndent()
    } else {
        val factoryDesc = "${colorMethod.definingClass}->${colorMethod.name}(I)${colorMethod.returnType}"
        """
            invoke-static {v1}, $factoryDesc
            move-result-object v3
            invoke-interface {v0, v3}, $setStateDesc
        """.trimIndent()
    }

    val helper = ImmutableMethod(
        creationFragmentClass,
        SYNC_PLAYBACK_COLOR_HELPER,
        listOf(ImmutableMethodParameter("Ljava/lang/Object;", emptySet(), null)),
        "V",
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value or AccessFlags.SYNTHETIC.value,
        emptySet(),
        emptySet(),
        MutableMethodImplementation(5),
    ).toMutable().apply {
        addInstructions(0, "return-void")
        val doneLabel = getInstruction(0)
        addInstructionsWithLabels(
            0,
            """
                instance-of v0, p0, $creationFragmentClass
                if-eqz v0, :melo_done
                check-cast p0, $creationFragmentClass
                iget-object v0, p0, $stateFieldDesc
                if-eqz v0, :melo_done
                invoke-static {p0}, $primaryMethodDesc
                move-result v1
                $buildAndSetColorSmali
            """.trimIndent(),
            ExternalLabel("melo_done", doneLabel),
        )
    }
    owner.methods.add(helper)
}
