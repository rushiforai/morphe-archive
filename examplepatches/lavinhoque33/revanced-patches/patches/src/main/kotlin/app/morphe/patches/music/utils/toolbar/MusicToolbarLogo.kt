/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-04
 */
package app.morphe.patches.music.utils.toolbar

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val TOOLBAR = "Landroid/support/v7/widget/Toolbar;"
internal const val DRAWABLE = "Landroid/graphics/drawable/Drawable;"
private const val IMAGE_VIEW = "Landroid/widget/ImageView;"

/** The logo uses an ImageView; the navigation and collapse icons use ImageButtons. */
internal fun findLogoSetterByLogoView(toolbar: MutableClass): MutableMethod? = toolbar.methods.singleOrNull { method ->
    AccessFlags.PUBLIC.isSet(method.accessFlags) &&
        !AccessFlags.STATIC.isSet(method.accessFlags) &&
        method.returnType == "V" &&
        method.parameterTypes.map(CharSequence::toString) == listOf(DRAWABLE) &&
        method.implementation?.instructions?.any {
            it.opcode == Opcode.IGET_OBJECT && it.getReference<FieldReference>()?.type == IMAGE_VIEW
        } == true
}

/** Finds the two resource-ID entry points: Toolbar.setLogo and its ActionBar wrapper. */
internal fun BytecodePatchContext.findToolbarLogoResourceSetters(): List<MutableMethod>? {
    val toolbar = mutableClassDefByOrNull(TOOLBAR) ?: return null
    val drawableSetter = findLogoSetterByLogoView(toolbar) ?: return null
    val toolbarSetter = toolbar.findResourceSetter { it.definingClass == TOOLBAR && it.name == drawableSetter.name }
        ?: return null

    val wrapperType = toolbar.methods.asSequence()
        .filter { it.parameterTypes.isEmpty() && it.returnType.startsWith('L') }
        .singleOrNull { method ->
            method.implementation?.instructions?.any { instruction ->
                val reference = instruction.getReference<MethodReference>()
                reference?.name == "<init>" && reference.definingClass == method.returnType &&
                    reference.parameterTypes.firstOrNull() == TOOLBAR
            } == true
        }?.returnType ?: return null

    val wrapperSetter = mutableClassDefByOrNull(wrapperType)?.findResourceSetter { it.definingClass == wrapperType }
        ?: return null
    return listOf(toolbarSetter, wrapperSetter)
}

private fun MutableClass.findResourceSetter(matches: (MethodReference) -> Boolean): MutableMethod? =
    methods.singleOrNull { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.parameterTypes.map(CharSequence::toString) == listOf("I") && method.returnType == "V" &&
            method.implementation?.instructions?.any { instruction ->
                val reference = instruction.getReference<MethodReference>()
                reference != null && reference.returnType == "V" &&
                    reference.parameterTypes.map(CharSequence::toString) == listOf(DRAWABLE) && matches(reference)
            } == true
    }
