package com.leverageinventions.gboardtweaks

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

private const val GBOARD_PACKAGE = "com.google.android.inputmethod.latin"

private const val SOFT_KEY_VIEW_DESC =
    "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;"
private const val SOFT_KEY_DEF_DESC =
    "Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;"
private const val ACTION_DEF_DESC =
    "Lcom/google/android/libraries/inputmethod/metadata/ActionDef;"
private const val IMS_BASE_DESC =
    "Landroid/inputmethodservice/InputMethodService;"

private const val RUNTIME_CLASS_DESC =
    "Lcom/leverageinventions/gboardtweaks/extension/KeyShortcutRuntime;"
private const val CUSTOM_SETTINGS_HELPER_DESC =
    "Lcom/leverageinventions/gboardtweaks/extension/CustomSettingsHelper;"

/**
 * Version-specific Gboard resource IDs (1 popup layout attribute + 6 core editing drawable icons).
 * When upgrading to a newer Gboard release whose resource IDs shift, add a new entry here.
 */
private data class ResourceIdProfile(
    val versionLabel: String,
    val popupLayoutAttrId: Int,
    val iconSelectAll: Int,
    val iconCopy: Int,
    val iconCut: Int,
    val iconPaste: Int,
    val iconUndo: Int,
    val iconRedo: Int,
)

private val RESOURCE_PROFILES_BY_SOFT_KEY_CTOR_ARITY: Map<Int, ResourceIdProfile> = mapOf(
    10 to ResourceIdProfile(
        versionLabel = "18.5.4",
        popupLayoutAttrId = 0x7f040271,
        iconSelectAll = 0x7f0804c1,
        iconCopy = 0x7f08042b,
        iconCut = 0x7f08042c,
        iconPaste = 0x7f08042e,
        iconUndo = 0x7f0804fd,
        iconRedo = 0x7f0804bd,
    ),
    20 to ResourceIdProfile(
        versionLabel = "18.8.3",
        popupLayoutAttrId = 0x7f04026f,
        iconSelectAll = 0x7f0804c6,
        iconCopy = 0x7f080435,
        iconCut = 0x7f080436,
        iconPaste = 0x7f080438,
        iconUndo = 0x7f0804fe,
        iconRedo = 0x7f0804c2,
    ),
)

private data class ResolvedBindings(
    val softKeyBindMethodName: String,
    val softKeyMetadataFieldName: String,
    val softKeyCtorParamTypes: List<String>,
    val softKeyCtorParamFields: List<String>,
    val softKeyActionsParamIndex: Int,
    val immutableListDesc: String,
    val immutableListCopyOfMethodName: String,
    val actionTypeDesc: String,
    val exactActionLookupMethodName: String,
    val actionTypeFieldName: String,
    val actionEntriesFieldName: String,
    val popupLabelsFieldName: String,
    val popupIconsFieldName: String,
    val actionEntryDesc: String,
    val intentionDesc: String,
    val entryKeycodeFieldName: String,
    val entryPayloadFieldName: String,
    val actionBuilderDesc: String,
    val actionBuilderTypeFieldName: String,
    val setActionEntriesMethodName: String,
    val setPopupLabelsMethodName: String,
    val actionBuilderIconsFieldName: String,
    val actionBuilderPopupLayoutFieldName: String,
    val copyActionMethodName: String,
    val buildActionMethodName: String,
    val eventDesc: String,
    val eventActionTypeFieldName: String,
    val eventEntriesFieldName: String,
    val inputMethodServiceDesc: String,
    val inputEventMethodName: String,
    val pointerTrackerDesc: String,
    val pointerOwnerMethodName: String,
    val scheduleLongPressMethodName: String,
    val longPressFutureFieldName: String,
    val resources: ResourceIdProfile,
) {
    fun toConfigString(): String = listOf(
        "actionTypeClass" to actionTypeDesc.toJavaClassName(),
        "actionEntryClass" to actionEntryDesc.toJavaClassName(),
        "intentionClass" to intentionDesc.toJavaClassName(),
        "actionBuilderClass" to actionBuilderDesc.toJavaClassName(),
        "eventClass" to eventDesc.toJavaClassName(),
        "pointerTrackerClass" to pointerTrackerDesc.toJavaClassName(),
        "immutableListClass" to immutableListDesc.toJavaClassName(),
        "immutableListCopyOfMethod" to immutableListCopyOfMethodName,
        "softKeyMetadataField" to softKeyMetadataFieldName,
        "softKeyCtorParamTypes" to softKeyCtorParamTypes.joinToString(",") { it.toJavaTypeName() },
        "softKeyCtorParamFields" to softKeyCtorParamFields.joinToString(","),
        "softKeyActionsParamIndex" to softKeyActionsParamIndex.toString(),
        "exactActionLookupMethod" to exactActionLookupMethodName,
        "actionTypeField" to actionTypeFieldName,
        "actionEntriesField" to actionEntriesFieldName,
        "popupLabelsField" to popupLabelsFieldName,
        "popupIconsField" to popupIconsFieldName,
        "entryKeycodeField" to entryKeycodeFieldName,
        "entryPayloadField" to entryPayloadFieldName,
        "actionBuilderTypeField" to actionBuilderTypeFieldName,
        "setActionEntriesMethod" to setActionEntriesMethodName,
        "setPopupLabelsMethod" to setPopupLabelsMethodName,
        "actionBuilderIconsField" to actionBuilderIconsFieldName,
        "actionBuilderPopupLayoutField" to actionBuilderPopupLayoutFieldName,
        "copyActionMethod" to copyActionMethodName,
        "buildActionMethod" to buildActionMethodName,
        "eventActionTypeField" to eventActionTypeFieldName,
        "eventEntriesField" to eventEntriesFieldName,
        "scheduleLongPressMethod" to scheduleLongPressMethodName,
        "longPressFutureField" to longPressFutureFieldName,
        "popupLayoutAttrId" to resources.popupLayoutAttrId.toString(),
        "iconSelectAll" to resources.iconSelectAll.toString(),
        "iconCopy" to resources.iconCopy.toString(),
        "iconCut" to resources.iconCut.toString(),
        "iconPaste" to resources.iconPaste.toString(),
        "iconUndo" to resources.iconUndo.toString(),
        "iconRedo" to resources.iconRedo.toString(),
    ).joinToString("|") { (key, value) -> "$key=$value" }
}

private fun String.toJavaClassName(): String =
    removePrefix("L").removeSuffix(";").replace('/', '.')

private fun String.toJavaTypeName(): String = when (this) {
    "Z" -> "boolean"
    "B" -> "byte"
    "C" -> "char"
    "S" -> "short"
    "I" -> "int"
    "J" -> "long"
    "F" -> "float"
    "D" -> "double"
    else -> if (startsWith("[")) {
        replace('/', '.')
    } else {
        toJavaClassName()
    }
}

private fun String.escapeSmali(): String = buildString(length) {
    for (ch in this@escapeSmali) {
        when (ch) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\t' -> append("\\t")
            '\n' -> append("\\n")
            else -> append(ch)
        }
    }
}

private fun Method.isStatic(): Boolean = AccessFlags.STATIC.isSet(accessFlags)
private fun Method.isPublic(): Boolean = AccessFlags.PUBLIC.isSet(accessFlags)
private fun Method.isFinal(): Boolean = AccessFlags.FINAL.isSet(accessFlags)
private fun Method.isConstructor(): Boolean = name == "<init>" || name == "<clinit>"
private fun Method.isSyntheticOrBridge(): Boolean =
    AccessFlags.SYNTHETIC.isSet(accessFlags) || AccessFlags.BRIDGE.isSet(accessFlags)

private fun Method.paramTypeStrings(): List<String> = parameterTypes.map { it.toString() }
private fun Method.instructionList(): List<Instruction> =
    implementation?.instructions?.toList().orEmpty()

private fun Method.containsStringLiteral(expected: String): Boolean =
    instructionList().any { instruction ->
        val ref = (instruction as? ReferenceInstruction)?.reference as? StringReference
        ref?.string == expected
    }

private fun Method.invokedMethods(): List<MethodReference> =
    instructionList().mapNotNull { instruction ->
        (instruction as? ReferenceInstruction)?.reference as? MethodReference
    }

private fun Method.referencedFields(opcode: Opcode? = null): List<FieldReference> =
    instructionList().mapNotNull { instruction ->
        if (opcode != null && instruction.opcode != opcode) return@mapNotNull null
        (instruction as? ReferenceInstruction)?.reference as? FieldReference
    }

private fun ClassDef.instanceFields() =
    fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }

private fun extendsClass(
    classDef: ClassDef,
    targetSuperDesc: String,
    allClasses: Map<String, ClassDef>,
): Boolean {
    var current: String? = classDef.superclass
    repeat(10) {
        if (current == null) return false
        if (current == targetSuperDesc) return true
        current = allClasses[current]?.superclass
    }
    return false
}

private fun isFutureType(
    typeDesc: String,
    allClasses: Map<String, ClassDef>,
    visited: MutableSet<String> = mutableSetOf(),
): Boolean {
    if (typeDesc == "Ljava/util/concurrent/Future;" ||
        typeDesc == "Ljava/util/concurrent/ScheduledFuture;" ||
        typeDesc.endsWith("Future;")
    ) {
        return true
    }
    if (!visited.add(typeDesc)) return false
    val cls = allClasses[typeDesc] ?: return false
    if (cls.interfaces.any { isFutureType(it.toString(), allClasses, visited) }) {
        return true
    }
    val superDesc = cls.superclass ?: return false
    return isFutureType(superDesc, allClasses, visited)
}

/**
 * Returns true when [this] instance method `(Event) -> boolean` begins with a null-guard on
 * parameter `p1` that returns `false` (`0`), matching Gboard's `InputMethodService` event
 * dispatcher across releases (e.g. `phr.aw(ohe)Z` in 18.5.4 and `pki.ay(ojj)Z` in 18.8.3).
 */
private fun Method.hasNullParamReturnFalseEntry(): Boolean {
    val impl = implementation ?: return false
    val instructions = impl.instructions.toList()
    if (instructions.size < 4) return false

    val eventReg = impl.registerCount - 1
    val trackedEventRegs = mutableSetOf(eventReg)
    val zeroRegs = mutableSetOf<Int>()
    var sawNullCheck = false

    for (instruction in instructions.take(6)) {
        when (instruction.opcode) {
            Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16 -> {
                val two = instruction as? TwoRegisterInstruction ?: continue
                if (two.registerB in trackedEventRegs) {
                    trackedEventRegs.add(two.registerA)
                } else {
                    trackedEventRegs.remove(two.registerA)
                }
            }
            Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST -> {
                val one = instruction as? OneRegisterInstruction ?: continue
                val lit = instruction as? NarrowLiteralInstruction ?: continue
                if (lit.narrowLiteral == 0) {
                    zeroRegs.add(one.registerA)
                } else {
                    zeroRegs.remove(one.registerA)
                }
            }
            Opcode.IF_NEZ, Opcode.IF_EQZ -> {
                val one = instruction as? OneRegisterInstruction ?: continue
                if (one.registerA in trackedEventRegs) {
                    sawNullCheck = true
                }
            }
            Opcode.RETURN -> {
                val one = instruction as? OneRegisterInstruction ?: continue
                if (sawNullCheck && one.registerA in zeroRegs) {
                    return true
                }
            }
            else -> Unit
        }
    }
    return false
}

/**
 * Traces which instance field on [Method.definingClass] receives parameter [paramSlotIndex]
 * (0-based excluding `this`), matching the parameter's exact DEX type.
 */
private fun Method.traceParameterToInstanceField(paramSlotIndex: Int): String? {
    val impl = implementation ?: return null
    val types = paramTypeStrings()
    val expectedType = types.getOrNull(paramSlotIndex) ?: return null
    val paramWords = 1 + types.sumOf { if (it == "J" || it == "D") 2 else 1 }
    val p0 = impl.registerCount - paramWords
    val priorWords = types.take(paramSlotIndex).sumOf { if (it == "J" || it == "D") 2 else 1 }
    val targetReg = p0 + 1 + priorWords
    val trackedRegs = mutableSetOf(targetReg)

    for (instruction in impl.instructions) {
        when (instruction.opcode) {
            Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16,
            Opcode.MOVE_WIDE, Opcode.MOVE_WIDE_FROM16, Opcode.MOVE_WIDE_16,
            Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16,
            -> {
                val two = instruction as? TwoRegisterInstruction ?: continue
                if (two.registerB in trackedRegs) {
                    trackedRegs.add(two.registerA)
                } else {
                    trackedRegs.remove(two.registerA)
                }
            }
            Opcode.IPUT, Opcode.IPUT_WIDE, Opcode.IPUT_OBJECT, Opcode.IPUT_BOOLEAN,
            Opcode.IPUT_BYTE, Opcode.IPUT_CHAR, Opcode.IPUT_SHORT,
            -> {
                val two = instruction as? TwoRegisterInstruction ?: continue
                val fieldRef = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                    ?: continue
                if (fieldRef.definingClass == definingClass &&
                    fieldRef.type == expectedType &&
                    two.registerA in trackedRegs
                ) {
                    return fieldRef.name
                }
            }
            else -> Unit
        }
    }
    return null
}

private fun resolveAllBindings(allClasses: Map<String, ClassDef>): ResolvedBindings {
    val softKeyViewClass = allClasses[SOFT_KEY_VIEW_DESC]
        ?: error("KeyShortcut: missing SoftKeyView class ($SOFT_KEY_VIEW_DESC)")
    val softKeyDefClass = allClasses[SOFT_KEY_DEF_DESC]
        ?: error("KeyShortcut: missing SoftKeyDef class ($SOFT_KEY_DEF_DESC)")
    val actionDefClass = allClasses[ACTION_DEF_DESC]
        ?: error("KeyShortcut: missing ActionDef class ($ACTION_DEF_DESC)")

    // 1. SoftKeyView.setSoftKeyDef(SoftKeyDef, long) -> boolean and metadata field.
    val softKeyBindCandidates = softKeyViewClass.methods.filter { method ->
        !method.isStatic() &&
            method.isPublic() &&
            method.paramTypeStrings() == listOf(SOFT_KEY_DEF_DESC, "J") &&
            method.returnType == "Z"
    }
    val softKeyBindMethod = softKeyBindCandidates.firstOrNull {
        it.containsStringLiteral("SoftKeyView.setSoftKeyDef")
    } ?: softKeyBindCandidates.singleOrNull()
        ?: error("KeyShortcut: could not uniquely resolve SoftKeyView bind method")

    val softKeyMetadataFields = softKeyViewClass.instanceFields().filter { it.type == SOFT_KEY_DEF_DESC }
    val bindReadFields = softKeyBindMethod.referencedFields(Opcode.IGET_OBJECT)
        .filter { it.definingClass == SOFT_KEY_VIEW_DESC && it.type == SOFT_KEY_DEF_DESC }
        .map { it.name }
        .toSet()
    val softKeyMetadataField = softKeyMetadataFields.firstOrNull { it.name in bindReadFields }
        ?: softKeyMetadataFields.singleOrNull()
        ?: error("KeyShortcut: could not uniquely resolve SoftKeyView metadata field")

    // 2. ActionType enum (PRESS, LONG_PRESS) and SoftKeyDef.exactActionLookup(ActionType).
    val lookupCandidates = softKeyDefClass.methods.filter { method ->
        !method.isStatic() &&
            !method.isConstructor() &&
            method.parameterTypes.size == 1 &&
            method.returnType == ACTION_DEF_DESC
    }
    val actionTypeCandidates = lookupCandidates.map { it.parameterTypes[0].toString() }.distinct().filter { desc ->
        val enumCls = allClasses[desc] ?: return@filter false
        enumCls.superclass == "Ljava/lang/Enum;" &&
            enumCls.methods.any { m ->
                m.name == "<clinit>" &&
                    m.containsStringLiteral("PRESS") &&
                    m.containsStringLiteral("LONG_PRESS")
            }
    }
    val actionTypeDesc = actionTypeCandidates.singleOrNull()
        ?: error("KeyShortcut: could not uniquely resolve ActionType enum (found: $actionTypeCandidates)")

    val exactActionLookupMethod = lookupCandidates
        .filter { it.parameterTypes[0].toString() == actionTypeDesc }
        .minByOrNull { it.instructionList().size }
        ?: error("KeyShortcut: could not resolve SoftKeyDef exact action lookup method")

    // 3. ActionEntry (KeyData) and Intention classes.
    fun isActionEntryClass(cls: ClassDef): Method? {
        if (cls.type.startsWith("Ljava/") || cls.type.startsWith("Landroid/")) return null
        return cls.methods.firstOrNull { ctor ->
            ctor.name == "<init>" &&
                ctor.parameterTypes.size == 4 &&
                ctor.parameterTypes[0].toString() == "I" &&
                ctor.parameterTypes[1].toString().startsWith("L") &&
                ctor.parameterTypes[2].toString() == "Ljava/lang/Object;" &&
                ctor.parameterTypes[3].toString() == "I"
        }
    }

    val entryFromActionDef = actionDefClass.methods
        .asSequence()
        .filter { !it.isStatic() && !it.isConstructor() && it.parameterTypes.isEmpty() }
        .mapNotNull { m ->
            val cls = allClasses[m.returnType] ?: return@mapNotNull null
            val ctor = isActionEntryClass(cls) ?: return@mapNotNull null
            cls to ctor
        }
        .firstOrNull()
        ?: error("KeyShortcut: could not resolve ActionEntry class from ActionDef")

    val (actionEntryClass, actionEntryCtor) = entryFromActionDef
    val actionEntryDesc = actionEntryClass.type
    val intentionDesc = actionEntryCtor.parameterTypes[1].toString()
    val entryKeycodeFieldName = actionEntryCtor.traceParameterToInstanceField(0)
        ?: actionEntryClass.instanceFields().firstOrNull { it.type == "I" }?.name
        ?: error("KeyShortcut: could not resolve ActionEntry keycode field")
    val entryPayloadFieldName = actionEntryCtor.traceParameterToInstanceField(2)
        ?: actionEntryClass.instanceFields().singleOrNull { it.type == "Ljava/lang/Object;" }?.name
        ?: error("KeyShortcut: could not resolve ActionEntry payload field")

    // 4. ActionDef primary constructor (exact 14-arg shape with flexible fallback) and fields.
    val actionDefExactCtor = actionDefClass.methods.firstOrNull { ctor ->
        ctor.name == "<init>" &&
            !ctor.isSyntheticOrBridge() &&
            ctor.parameterTypes.size == 14 &&
            ctor.parameterTypes[0].toString() == actionTypeDesc &&
            ctor.parameterTypes[2].toString() == "Z" &&
            ctor.parameterTypes[3].toString() == "Z" &&
            ctor.parameterTypes[4].toString() == "I" &&
            ctor.parameterTypes[5].toString() == "Z" &&
            ctor.parameterTypes[6].toString() == "Z" &&
            ctor.parameterTypes[7].toString() == "Z" &&
            ctor.parameterTypes[8].toString() == "I" &&
            ctor.parameterTypes[9].toString() == "I" &&
            ctor.parameterTypes[10].toString() == "Ljava/lang/String;" &&
            ctor.parameterTypes[11].toString() == ctor.parameterTypes[1].toString() &&
            ctor.parameterTypes[12].toString() == "[I" &&
            ctor.parameterTypes[13].toString() == "Z"
    }
    val actionDefPrimaryCtor = actionDefExactCtor
        ?: actionDefClass.methods
            .filter { ctor ->
                ctor.name == "<init>" &&
                    !ctor.isSyntheticOrBridge() &&
                    ctor.parameterTypes.size >= 8 &&
                    ctor.parameterTypes[0].toString() == actionTypeDesc &&
                    ctor.paramTypeStrings().contains("[I")
            }
            .maxByOrNull { it.parameterTypes.size }
        ?: error("KeyShortcut: could not resolve ActionDef primary constructor")

    val actionDefParamTypes = actionDefPrimaryCtor.paramTypeStrings()
    val immutableListDesc = actionDefParamTypes.getOrNull(1)?.takeIf {
        it.startsWith("L") && it != "Ljava/lang/String;" && actionDefParamTypes.count { t -> t == it } >= 2
    } ?: actionDefParamTypes
        .filter { it.startsWith("L") && it != actionTypeDesc && it != "Ljava/lang/String;" }
        .groupingBy { it }
        .eachCount()
        .entries
        .firstOrNull { it.value >= 2 }
        ?.key
        ?: error("KeyShortcut: could not resolve ImmutableList type from ActionDef")

    val listParamIndices = actionDefParamTypes.withIndex()
        .filter { it.value == immutableListDesc }
        .map { it.index }
    val intArrayParamIndex = actionDefParamTypes.indexOfFirst { it == "[I" }

    val actionTypeFieldName = actionDefPrimaryCtor.traceParameterToInstanceField(0)
        ?: actionDefClass.instanceFields().singleOrNull { it.type == actionTypeDesc }?.name
        ?: error("KeyShortcut: could not resolve ActionDef actionType field")

    val popupIconsFieldName = intArrayParamIndex.takeIf { it >= 0 }
        ?.let { actionDefPrimaryCtor.traceParameterToInstanceField(it) }
        ?: actionDefClass.instanceFields().singleOrNull { it.type == "[I" }?.name
        ?: error("KeyShortcut: could not resolve ActionDef popupIcons field")

    val actionEntriesFieldName = listParamIndices.firstOrNull()
        ?.let { actionDefPrimaryCtor.traceParameterToInstanceField(it) }
        ?: actionDefClass.methods
            .firstOrNull { !it.isStatic() && it.parameterTypes.isEmpty() && it.returnType == actionEntryDesc }
            ?.referencedFields(Opcode.IGET_OBJECT)
            ?.firstOrNull { it.definingClass == ACTION_DEF_DESC }
            ?.name
        ?: error("KeyShortcut: could not resolve ActionDef actionEntries field")

    val popupLabelsFieldName = listParamIndices.drop(1).firstOrNull()
        ?.let { actionDefPrimaryCtor.traceParameterToInstanceField(it) }
        ?: error("KeyShortcut: could not resolve ActionDef popupLabels field")

    val popupLayoutParamIndex = if (actionDefExactCtor != null) {
        4
    } else {
        actionDefParamTypes.indexOfFirst { it == "I" }
    }
    val actionPopupLayoutFieldName = popupLayoutParamIndex.takeIf { it >= 0 }
        ?.let { actionDefPrimaryCtor.traceParameterToInstanceField(it) }
        ?: error("KeyShortcut: could not resolve ActionDef popupLayout field")

    // 5. ImmutableList.copyOf(Collection) and SoftKeyDef primary constructor (arity-agnostic: 10, 20, or N).
    val immutableListClass = allClasses[immutableListDesc]
        ?: error("KeyShortcut: missing ImmutableList class ($immutableListDesc)")
    val immutableListCopyOfMethod = immutableListClass.methods.singleOrNull { method ->
        method.isStatic() &&
            method.isPublic() &&
            !method.isSyntheticOrBridge() &&
            method.paramTypeStrings() == listOf("Ljava/util/Collection;") &&
            method.returnType == immutableListDesc
    } ?: error("KeyShortcut: could not uniquely resolve ImmutableList.copyOf(Collection) in $immutableListDesc")

    val softKeyPrimaryCtor = softKeyDefClass.methods
        .filter { ctor ->
            if (ctor.name != "<init>" || ctor.isSyntheticOrBridge()) return@filter false
            val params = ctor.paramTypeStrings()
            params.count { it == immutableListDesc } >= 3 &&
                params.count { it == "[I" } >= 2
        }
        .maxByOrNull { it.parameterTypes.size }
        ?: error("KeyShortcut: could not resolve SoftKeyDef primary constructor")

    val softKeyCtorParamTypes = softKeyPrimaryCtor.paramTypeStrings()
    val softKeyCtorParamFields = softKeyCtorParamTypes.indices.map { index ->
        softKeyPrimaryCtor.traceParameterToInstanceField(index)
            ?: error(
                "KeyShortcut: could not trace SoftKeyDef constructor parameter $index " +
                    "(${softKeyCtorParamTypes[index]}) to an instance field",
            )
    }
    check(softKeyCtorParamFields.distinct().size == softKeyCtorParamFields.size) {
        "KeyShortcut: SoftKeyDef constructor parameter-to-field mapping produced duplicate fields: $softKeyCtorParamFields"
    }

    val lookupListFields = exactActionLookupMethod.referencedFields(Opcode.IGET_OBJECT)
        .filter { it.definingClass == SOFT_KEY_DEF_DESC && it.type == immutableListDesc }
        .map { it.name }
        .toSet()
    val softKeyActionsParamIndex = softKeyCtorParamTypes.indices.firstOrNull { index ->
        softKeyCtorParamTypes[index] == immutableListDesc &&
            softKeyCtorParamFields[index] in lookupListFields
    } ?: softKeyCtorParamTypes.indexOfFirst { it == immutableListDesc }.takeIf { it >= 0 }
        ?: error("KeyShortcut: could not identify SoftKeyDef actionDefs constructor parameter")

    val resources = RESOURCE_PROFILES_BY_SOFT_KEY_CTOR_ARITY[softKeyCtorParamTypes.size]
        ?: error(
            "KeyShortcut: no resource ID profile configured for SoftKeyDef constructor arity " +
                "${softKeyCtorParamTypes.size}. Add the 7 Gboard resource IDs to " +
                "RESOURCE_PROFILES_BY_SOFT_KEY_CTOR_ARITY in KeyShortcutPatch.kt.",
        )

    // 6. ActionBuilder class and members.
    val actionEntryArrayDesc = "[$actionEntryDesc"
    val actionBuilderClass = allClasses.values.firstOrNull { cls ->
        cls.methods.any { it.name == "<init>" && it.parameterTypes.isEmpty() } &&
            cls.methods.any { !it.isStatic() && !it.isConstructor() && it.parameterTypes.isEmpty() && it.returnType == ACTION_DEF_DESC } &&
            cls.methods.any { !it.isStatic() && !it.isConstructor() && it.paramTypeStrings() == listOf(ACTION_DEF_DESC) } &&
            cls.methods.any { !it.isStatic() && !it.isConstructor() && it.paramTypeStrings() == listOf(actionEntryArrayDesc) } &&
            cls.methods.any { !it.isStatic() && !it.isConstructor() && it.paramTypeStrings() == listOf("[Ljava/lang/String;") } &&
            cls.instanceFields().any { it.type == actionTypeDesc } &&
            cls.instanceFields().any { it.type == "[I" }
    } ?: error("KeyShortcut: could not resolve ActionBuilder class")

    val actionBuilderTypeField = actionBuilderClass.instanceFields().singleOrNull { it.type == actionTypeDesc }
        ?: error("KeyShortcut: could not uniquely resolve ActionBuilder actionType field")
    val actionBuilderIconsField = actionBuilderClass.instanceFields().singleOrNull { it.type == "[I" }
        ?: error("KeyShortcut: could not uniquely resolve ActionBuilder icons field")
    val buildActionCandidates = actionBuilderClass.methods.filter {
        !it.isStatic() && !it.isConstructor() && !it.isSyntheticOrBridge() &&
            it.parameterTypes.isEmpty() && it.returnType == ACTION_DEF_DESC
    }
    val buildActionMethod = buildActionCandidates.singleOrNull()
        ?: buildActionCandidates.maxByOrNull { it.instructionList().size }
        ?: error("KeyShortcut: could not resolve ActionBuilder build method")

    val copyActionCandidates = actionBuilderClass.methods.filter {
        !it.isStatic() && !it.isConstructor() && !it.isSyntheticOrBridge() &&
            it.paramTypeStrings() == listOf(ACTION_DEF_DESC)
    }
    val copyActionMethod = copyActionCandidates.singleOrNull()
        ?: copyActionCandidates
            .filter { candidate ->
                candidate.referencedFields(Opcode.IGET).any {
                    it.definingClass == ACTION_DEF_DESC && it.name == actionPopupLayoutFieldName
                } && candidate.referencedFields(Opcode.IPUT_OBJECT).any {
                    it.definingClass == actionBuilderClass.type && it.name == actionBuilderTypeField.name
                }
            }
            .maxByOrNull { candidate ->
                candidate.referencedFields().count { it.definingClass == ACTION_DEF_DESC }
            }
        ?: copyActionCandidates.maxByOrNull { candidate ->
            candidate.referencedFields().count { it.definingClass == ACTION_DEF_DESC }
        }
        ?: error("KeyShortcut: could not resolve ActionBuilder copy method")

    val setActionEntriesCandidates = actionBuilderClass.methods.filter {
        !it.isStatic() && !it.isConstructor() && !it.isSyntheticOrBridge() &&
            it.paramTypeStrings() == listOf(actionEntryArrayDesc)
    }
    val setActionEntriesMethod = setActionEntriesCandidates.singleOrNull()
        ?: setActionEntriesCandidates
            .filter { it.returnType == "V" }
            .minByOrNull { it.instructionList().size }
        ?: setActionEntriesCandidates.minByOrNull { it.instructionList().size }
        ?: error("KeyShortcut: could not resolve ActionBuilder setActionEntries method")

    val setPopupLabelsCandidates = actionBuilderClass.methods.filter {
        !it.isStatic() && !it.isConstructor() && !it.isSyntheticOrBridge() &&
            it.paramTypeStrings() == listOf("[Ljava/lang/String;")
    }
    val setPopupLabelsMethod = setPopupLabelsCandidates.singleOrNull()
        ?: setPopupLabelsCandidates
            .filter { it.returnType == "V" }
            .minByOrNull { it.instructionList().size }
        ?: setPopupLabelsCandidates.minByOrNull { it.instructionList().size }
        ?: error("KeyShortcut: could not resolve ActionBuilder setPopupLabels method")

    // Trace ActionDef.popupLayoutId -> ActionBuilder.popupLayout inside copyActionMethod.
    val actionBuilderPopupLayoutFieldName = run {
        val instructions = copyActionMethod.instructionList()
        var found: String? = null
        for (idx in instructions.indices) {
            val insn = instructions[idx]
            if (insn.opcode != Opcode.IGET) continue
            val fieldRef = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: continue
            if (fieldRef.definingClass != ACTION_DEF_DESC || fieldRef.name != actionPopupLayoutFieldName) {
                continue
            }
            val readReg = (insn as? TwoRegisterInstruction)?.registerA ?: continue
            for (lookAhead in (idx + 1) until minOf(idx + 16, instructions.size)) {
                val next = instructions[lookAhead]
                if (next.opcode != Opcode.IPUT) continue
                val writeRef = (next as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                val writeTwo = next as? TwoRegisterInstruction ?: continue
                if (writeRef.definingClass == actionBuilderClass.type &&
                    writeRef.type == "I" &&
                    writeTwo.registerA == readReg
                ) {
                    found = writeRef.name
                    break
                }
            }
            if (found != null) break
        }
        found
    } ?: error("KeyShortcut: could not resolve ActionBuilder popupLayout field")

    // 7. Event class and InputMethodService event dispatcher method.
    val eventClass = allClasses.values.singleOrNull { cls ->
        !AccessFlags.INTERFACE.isSet(cls.accessFlags) &&
            cls.instanceFields().any { it.type == actionTypeDesc } &&
            cls.instanceFields().any { it.type == actionEntryArrayDesc } &&
            cls.instanceFields().any { it.type == SOFT_KEY_DEF_DESC }
    } ?: error("KeyShortcut: could not uniquely resolve Event class")

    val eventActionTypeField = eventClass.instanceFields().singleOrNull { it.type == actionTypeDesc }
        ?: error("KeyShortcut: could not uniquely resolve Event actionType field")
    val eventEntriesField = eventClass.instanceFields().singleOrNull { it.type == actionEntryArrayDesc }
        ?: error("KeyShortcut: could not uniquely resolve Event entries field")

    val imsMatches = allClasses.values.mapNotNull { cls ->
        if (!extendsClass(cls, IMS_BASE_DESC, allClasses)) return@mapNotNull null
        val candidates = cls.methods.filter { method ->
            !method.isStatic() &&
                !method.isSyntheticOrBridge() &&
                method.isPublic() &&
                method.isFinal() &&
                method.paramTypeStrings() == listOf(eventClass.type) &&
                method.returnType == "Z"
        }
        if (candidates.isEmpty()) return@mapNotNull null

        val nullGuardCandidates = candidates.filter { it.hasNullParamReturnFalseEntry() }
        val invokedByVoidEventHandler = cls.methods
            .filter {
                !it.isStatic() &&
                    it.paramTypeStrings() == listOf(eventClass.type) &&
                    it.returnType == "V"
            }
            .flatMap { it.invokedMethods() }
            .filter { it.definingClass == cls.type && it.returnType == "Z" }
            .map { it.name }
            .toSet()

        val best = nullGuardCandidates.singleOrNull()
            ?: nullGuardCandidates.filter { it.name in invokedByVoidEventHandler }.singleOrNull()
            ?: nullGuardCandidates.maxByOrNull { it.instructionList().size }
            ?: candidates.filter { it.name in invokedByVoidEventHandler }.singleOrNull()
            ?: candidates.maxByOrNull { it.instructionList().size }
            ?: return@mapNotNull null
        cls to best
    }
    val (imsClass, inputEventMethod) = imsMatches.singleOrNull()
        ?: error("KeyShortcut: could not uniquely resolve InputMethodService event dispatcher (found: ${imsMatches.size})")

    // 8. PointerTracker class, pointerOwner method, scheduleLongPress method, and future field.
    val pointerOwnerSignature = listOf(SOFT_KEY_VIEW_DESC, "F", "F", "J", "I")
    val pointerMatches = allClasses.values.mapNotNull { cls ->
        val method = cls.methods.firstOrNull { m ->
            !m.isStatic() &&
                !m.isConstructor() &&
                m.paramTypeStrings() == pointerOwnerSignature &&
                m.returnType == "V"
        } ?: return@mapNotNull null
        cls to method
    }
    val (pointerTrackerClass, pointerOwnerMethod) = pointerMatches.singleOrNull()
        ?: error("KeyShortcut: could not uniquely resolve PointerTracker owner method (found: ${pointerMatches.size})")

    val directFromPointerOwner = pointerOwnerMethod.invokedMethods()
        .filter { it.definingClass == pointerTrackerClass.type }
        .map { it.name }
        .toSet()

    val methodsByName = pointerTrackerClass.methods.groupBy { it.name }
    val reachableFromPointerOwner = mutableSetOf<String>()
    val frontier = ArrayDeque<Method>().apply { add(pointerOwnerMethod) }
    repeat(3) {
        repeat(frontier.size) {
            val current = frontier.removeFirst()
            for (invoked in current.invokedMethods()) {
                if (invoked.definingClass == pointerTrackerClass.type &&
                    reachableFromPointerOwner.add(invoked.name)
                ) {
                    methodsByName[invoked.name]?.forEach { frontier.addLast(it) }
                }
            }
        }
    }

    val scheduleCandidates = pointerTrackerClass.methods.filter { m ->
        !m.isStatic() &&
            !m.isConstructor() &&
            !m.isSyntheticOrBridge() &&
            m.parameterTypes.isEmpty() &&
            m.returnType == "V" &&
            m.referencedFields(Opcode.IPUT_OBJECT).any { ref ->
                ref.definingClass == pointerTrackerClass.type && isFutureType(ref.type, allClasses)
            } &&
            m.invokedMethods().any { invoked ->
                invoked.parameterTypes.any { it.toString() == "Ljava/util/concurrent/TimeUnit;" } ||
                    isFutureType(invoked.returnType, allClasses)
            }
    }
    val directCandidates = scheduleCandidates.filter { it.name in directFromPointerOwner }
    val reachableCandidates = scheduleCandidates.filter { it.name in reachableFromPointerOwner }
    val actionAwareCandidates = scheduleCandidates.filter { m ->
        m.referencedFields().any { it.type == actionTypeDesc || it.definingClass == actionTypeDesc } ||
            m.invokedMethods().any {
                it.definingClass == SOFT_KEY_DEF_DESC && it.name == exactActionLookupMethod.name
            }
    }
    val scheduleLongPressMethod = scheduleCandidates.singleOrNull()
        ?: directCandidates.singleOrNull()
        ?: reachableCandidates.singleOrNull()
        ?: actionAwareCandidates.singleOrNull()
        ?: directCandidates.minByOrNull { it.name }
        ?: reachableCandidates.minByOrNull { it.name }
        ?: scheduleCandidates.minByOrNull { it.name }
        ?: error("KeyShortcut: could not resolve PointerTracker scheduleLongPress method")

    val longPressFutureFieldName = scheduleLongPressMethod.referencedFields(Opcode.IPUT_OBJECT)
        .firstOrNull { ref ->
            ref.definingClass == pointerTrackerClass.type && isFutureType(ref.type, allClasses)
        }?.name
        ?: error("KeyShortcut: could not resolve PointerTracker longPressFuture field")

    return ResolvedBindings(
        softKeyBindMethodName = softKeyBindMethod.name,
        softKeyMetadataFieldName = softKeyMetadataField.name,
        softKeyCtorParamTypes = softKeyCtorParamTypes,
        softKeyCtorParamFields = softKeyCtorParamFields,
        softKeyActionsParamIndex = softKeyActionsParamIndex,
        immutableListDesc = immutableListDesc,
        immutableListCopyOfMethodName = immutableListCopyOfMethod.name,
        actionTypeDesc = actionTypeDesc,
        exactActionLookupMethodName = exactActionLookupMethod.name,
        actionTypeFieldName = actionTypeFieldName,
        actionEntriesFieldName = actionEntriesFieldName,
        popupLabelsFieldName = popupLabelsFieldName,
        popupIconsFieldName = popupIconsFieldName,
        actionEntryDesc = actionEntryDesc,
        intentionDesc = intentionDesc,
        entryKeycodeFieldName = entryKeycodeFieldName,
        entryPayloadFieldName = entryPayloadFieldName,
        actionBuilderDesc = actionBuilderClass.type,
        actionBuilderTypeFieldName = actionBuilderTypeField.name,
        setActionEntriesMethodName = setActionEntriesMethod.name,
        setPopupLabelsMethodName = setPopupLabelsMethod.name,
        actionBuilderIconsFieldName = actionBuilderIconsField.name,
        actionBuilderPopupLayoutFieldName = actionBuilderPopupLayoutFieldName,
        copyActionMethodName = copyActionMethod.name,
        buildActionMethodName = buildActionMethod.name,
        eventDesc = eventClass.type,
        eventActionTypeFieldName = eventActionTypeField.name,
        eventEntriesFieldName = eventEntriesField.name,
        inputMethodServiceDesc = imsClass.type,
        inputEventMethodName = inputEventMethod.name,
        pointerTrackerDesc = pointerTrackerClass.type,
        pointerOwnerMethodName = pointerOwnerMethod.name,
        scheduleLongPressMethodName = scheduleLongPressMethod.name,
        longPressFutureFieldName = longPressFutureFieldName,
        resources = resources,
    )
}

/**
 * Expands [this] pointer-owner method `(SoftKeyView, float, float, long, int) -> void` by 7
 * register words so `p0` (`PointerTracker`) and `p1` (`SoftKeyView`) remain untouched across the
 * entire original method body, then invokes [KeyShortcutRuntime.maybeEnsureLongPressScheduled]
 * before every `return-void`.
 */
private fun MutableMethod.hookPointerOwnerSafely(): MutableMethod {
    val stock = implementation
        ?: error("KeyShortcut: PointerTracker owner method has no implementation")
    val paramWords = 7 // this(1) + SoftKeyView(1) + float(1) + float(1) + long(2) + int(1)
    val stockRegs = stock.registerCount
    check(stockRegs >= paramWords) {
        "KeyShortcut: unexpected PointerTracker register count ($stockRegs)"
    }

    val expanded = ImmutableMethod(
        definingClass,
        name,
        parameters,
        returnType,
        accessFlags,
        annotations,
        hiddenApiRestrictions,
        ImmutableMethodImplementation(
            stockRegs + paramWords,
            stock.instructions,
            stock.tryBlocks,
            stock.debugItems,
        ),
    ).toMutable()

    val oldP0 = stockRegs - 7
    val oldP1 = stockRegs - 6
    val oldP2 = stockRegs - 5
    val oldP3 = stockRegs - 4
    val oldP4 = stockRegs - 3
    val oldP6 = stockRegs - 1

    expanded.addInstructions(
        0,
        """
        move-object/from16 v$oldP0, p0
        move-object/from16 v$oldP1, p1
        move/from16 v$oldP2, p2
        move/from16 v$oldP3, p3
        move-wide/from16 v$oldP4, p4
        move/from16 v$oldP6, p6
        """.trimIndent(),
    )

    val returnIndices = expanded.implementation!!.instructions.withIndex()
        .filter { (_, instruction) -> instruction.opcode == Opcode.RETURN_VOID }
        .map { (index, _) -> index }
    check(returnIndices.isNotEmpty()) {
        "KeyShortcut: PointerTracker owner method has no return-void instruction"
    }

    returnIndices.asReversed().forEach { returnIndex ->
        expanded.replaceInstruction(returnIndex, "nop")
        expanded.addInstructions(
            returnIndex + 1,
            """
            invoke-static/range { p0 .. p1 }, $RUNTIME_CLASS_DESC->maybeEnsureLongPressScheduled(Ljava/lang/Object;Landroid/view/View;)V
            return-void
            """.trimIndent(),
        )
    }
    return expanded
}

@Suppress("unused")
val keyShortcutPatch = patch(
    name = "KeyShortcut",
    description = "Standalone A-Z long-press editing suite plus dynamic 0-9 number key snippets (★₀-★₉) configured via Tweaks.",
    default = true,
) {
    compatibleWith(
        Compatibility(
            name = "Gboard",
            packageName = GBOARD_PACKAGE,
        ),
    )
    dependsOn(customSettingsPatch)
    extendWith("extensions/gboard-tweaks.mpe")

    finalize {
        val allClasses = LinkedHashMap<String, ClassDef>(32768)
        classDefForEach { cls -> allClasses[cls.type] = cls }

        val bindings = resolveAllBindings(allClasses)

        // 1. Inject all structurally resolved bindings and resource IDs into KeyShortcutRuntime.getBindingConfig().
        val runtimeClass = mutableClassDefBy(RUNTIME_CLASS_DESC)
        val configMethod = runtimeClass.methods.firstOrNull { method ->
            method.name == "getBindingConfig" &&
                method.parameterTypes.isEmpty() &&
                method.returnType == "Ljava/lang/String;"
        } ?: error("KeyShortcut: missing KeyShortcutRuntime.getBindingConfig()")

        configMethod.addInstructions(
            0,
            """
            const-string v0, "${bindings.toConfigString().escapeSmali()}"
            return-object v0
            """.trimIndent(),
        )

        // 2. Hook SoftKeyView.setSoftKeyDef(SoftKeyDef, long) to prepend long-press shortcuts.
        val softKeyViewClass = mutableClassDefBy(SOFT_KEY_VIEW_DESC)
        val softKeyBindMethod = softKeyViewClass.methods.firstOrNull { method ->
            method.name == bindings.softKeyBindMethodName &&
                method.paramTypeStrings() == listOf(SOFT_KEY_DEF_DESC, "J") &&
                method.returnType == "Z"
        } ?: error("KeyShortcut: missing SoftKeyView bind method")

        softKeyBindMethod.addInstructions(
            0,
            """
            invoke-static/range { p0 .. p1 }, $RUNTIME_CLASS_DESC->maybePatchMetadata(Landroid/view/View;Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object p1
            check-cast p1, $SOFT_KEY_DEF_DESC
            """.trimIndent(),
        )

        // 3. Hook InputMethodService event dispatcher to execute recognized LONG_PRESS shortcuts.
        val imsClass = mutableClassDefBy(bindings.inputMethodServiceDesc)
        val inputEventMethod = imsClass.methods.firstOrNull { method ->
            method.name == bindings.inputEventMethodName &&
                method.paramTypeStrings() == listOf(bindings.eventDesc) &&
                method.returnType == "Z"
        } ?: error("KeyShortcut: missing InputMethodService event dispatcher")

        inputEventMethod.addInstructions(0, "nop")
        val continuation = inputEventMethod.implementation!!.instructions[0]
        inputEventMethod.addInstructionsWithLabels(
            0,
            """
            if-eqz v0, :key_shortcut_continue
            return v0
            """.trimIndent(),
            ExternalLabel("key_shortcut_continue", continuation),
        )
        inputEventMethod.addInstructions(
            0,
            """
            invoke-static/range { p0 .. p1 }, $RUNTIME_CLASS_DESC->maybeHandleInputEvent(${IMS_BASE_DESC}Ljava/lang/Object;)Z
            move-result v0
            """.trimIndent(),
        )

        // 4. Hook PointerTracker pointer-owner method so long-press timers fire on all shortcut keys.
        val pointerTrackerClass = mutableClassDefBy(bindings.pointerTrackerDesc)
        val pointerOwnerMethod = pointerTrackerClass.methods.firstOrNull { method ->
            method.name == bindings.pointerOwnerMethodName &&
                method.paramTypeStrings() == listOf(SOFT_KEY_VIEW_DESC, "F", "F", "J", "I") &&
                method.returnType == "V"
        } ?: error("KeyShortcut: missing PointerTracker owner method")

        val hookedPointerOwner = pointerOwnerMethod.hookPointerOwnerSafely()
        pointerTrackerClass.methods.remove(pointerOwnerMethod)
        pointerTrackerClass.methods.add(hookedPointerOwner)

        // 5. Mark KeyShortcutPatch as installed so Tweaks displays Quick Snippets (0-9).
        runCatching { mutableClassDefBy(CUSTOM_SETTINGS_HELPER_DESC) }
            .getOrNull()
            ?.methods
            ?.firstOrNull { method ->
                method.name == "isKeyShortcutInstalled" &&
                    method.parameterTypes.isEmpty() &&
                    method.returnType == "Z"
            }?.addInstructions(
                0,
                """
                const/4 v0, 0x1
                return v0
                """.trimIndent(),
            )
    }
}
