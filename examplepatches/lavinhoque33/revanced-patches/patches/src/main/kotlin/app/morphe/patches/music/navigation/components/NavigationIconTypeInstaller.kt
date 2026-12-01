/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-30.
 */
package app.morphe.patches.music.navigation.components

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.music.utils.extension.Constants.NAVIGATION_CLASS_DESCRIPTOR
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val ICON_TYPE_FILTER =
    "$NAVIGATION_CLASS_DESCRIPTOR->replaceNavigationIconType(Ljava/lang/Enum;)Ljava/lang/Enum;"
private const val RECORD_ICON_TYPE = "$NAVIGATION_CLASS_DESCRIPTOR->setLastAppNavigationEnum(Ljava/lang/Enum;)V"
private const val SET_IMAGE_RESOURCE = "Landroid/widget/ImageView;->setImageResource(I)V"
private const val ITERATOR_NEXT = "Ljava/util/Iterator;->next()Ljava/lang/Object;"

/**
 * Lets the extension choose the icon type the tab bar draws for each tab, so replacing the Samples button with Search
 * does not change the Samples icon on any other screen.
 *
 * The app draws a tab in two places: the renderer that binds the tabs, and the code that reselects them when another
 * tab opens. Both turn the icon type number of the pivot item into the icon type enum and look the drawable up from
 * it. The hook sits right behind that conversion, so the extension may return another icon type of the same enum.
 * The renderer also records the type, which is how the extension tells the tab it is drawing.
 *
 * Returns the number of conversions hooked, or 0 when the renderer or the icon type enum cannot be found.
 */
internal fun BytecodePatchContext.installNavigationIconTypeHooks(renderer: MutableMethod): Int {
    val iconType = Fingerprint(strings = listOf("TAB_SAMPLES")).matchOrNull()?.originalClassDef?.type ?: return 0
    val itemType = renderer.pivotItemType() ?: return 0

    val methods = LinkedHashMap<String, MutableMethod>()
    methods[renderer.signature()] = renderer
    Fingerprint(
        returnType = "V",
        custom = { method, _ -> method.drawsPivotIcon(itemType, iconType) },
    ).matchAllOrNull().orEmpty().forEach { match ->
        methods.putIfAbsent(match.originalMethod.signature(), match.method)
    }

    val rendererSignature = renderer.signature()
    return methods.entries.sumOf { (signature, method) ->
        method.hookIconTypeConversions(iconType, recordsIconType = signature == rendererSignature)
    }
}

private fun Method.signature() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

/** The class of the tab items the renderer iterates, or null when it does not iterate any. */
private fun Method.pivotItemType(): String? {
    val instructions = implementation?.instructions?.toList() ?: return null

    return instructions.indices.firstNotNullOfOrNull { index ->
        val cast = instructions.getOrNull(index + 2)?.takeIf { it.opcode == Opcode.CHECK_CAST }

        cast?.getReference<TypeReference>()?.type?.takeIf {
            instructions[index].getReference<MethodReference>()?.toString() == ITERATOR_NEXT &&
                instructions[index + 1].opcode == Opcode.MOVE_RESULT_OBJECT
        }
    }
}

/**
 * A method that reads a pivot item, converts an icon type number to the icon type enum and sets an image from it:
 * the renderer of the tabs and the code that reselects them.
 */
private fun Method.drawsPivotIcon(itemType: String, iconType: String): Boolean {
    val instructions = implementation?.instructions ?: return false

    return instructions.any { it.convertsIconType(iconType) } &&
        instructions.any { it.setsImageResource() } &&
        instructions.any { (it as? ReferenceInstruction)?.reference.refersTo(itemType) }
}

private fun Any?.refersTo(type: String) = when (this) {
    is TypeReference -> this.type == type
    is FieldReference -> definingClass == type
    is MethodReference -> definingClass == type
    else -> false
}

private fun Instruction.convertsIconType(iconType: String): Boolean {
    val parser = getReference<MethodReference>()?.takeIf { opcode == Opcode.INVOKE_STATIC } ?: return false

    return parser.definingClass == iconType && parser.returnType == iconType &&
        parser.parameterTypes.map { it.toString() } == listOf("I")
}

private fun Instruction.setsImageResource() =
    opcode == Opcode.INVOKE_VIRTUAL && getReference<MethodReference>()?.toString() == SET_IMAGE_RESOURCE

private fun MutableMethod.hookIconTypeConversions(iconType: String, recordsIconType: Boolean): Int {
    val instructions = implementation?.instructions?.toList() ?: return 0
    val conversions = instructions.indices.filter { index ->
        instructions[index].convertsIconType(iconType) &&
            instructions.getOrNull(index + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT
    }

    // Insert from the end so the indices of the conversions still to hook stay valid.
    for (index in conversions.asReversed()) {
        val register = getInstruction<OneRegisterInstruction>(index + 1).registerA
        addInstructions(index + 2, iconTypeHook(register, iconType, recordsIconType))
    }

    return conversions.size
}

private fun iconTypeHook(register: Int, iconType: String, recordsIconType: Boolean) = buildString {
    if (recordsIconType) {
        appendLine("invoke-static/range {v$register .. v$register}, $RECORD_ICON_TYPE")
    }
    appendLine("invoke-static/range {v$register .. v$register}, $ICON_TYPE_FILTER")
    appendLine("move-result-object v$register")
    append("check-cast v$register, $iconType")
}
