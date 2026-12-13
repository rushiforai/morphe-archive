/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-25
 * Modified by lavin33, 2026-12-04
 */
package app.morphe.patches.music.layout.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.music.utils.extension.Constants.UTILS_PATH
import app.morphe.patches.music.utils.resourceid.actionBarLogoRingo2
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val TOOLBAR = "Landroid/support/v7/widget/Toolbar;"
private const val DRAWABLE = "Landroid/graphics/drawable/Drawable;"
private const val IMAGE_VIEW = "Landroid/widget/ImageView;"

internal fun BytecodePatchContext.installLightMusicWordmarkHook() {
    val toolbar = mutableClassDefByOrNull(TOOLBAR) ?: throw PatchException("Music toolbar not found")
    val setter = findLogoSetterByResource(toolbar) ?: findLogoSetterByLogoView(toolbar)
        ?: throw PatchException("Music wordmark Drawable setter not found")

    setter.addInstructions(
        0,
        """
            invoke-static/range { p0 .. p1 }, $UTILS_PATH/MusicLightWordmark;->apply(Landroid/view/View;$DRAWABLE)$DRAWABLE
            move-result-object p1
        """,
    )
}

/**
 * Before YouTube Music 9.50 the stock no-argument logo setter loads the wordmark resource and forwards its
 * Drawable. Patching the Drawable setter also covers logos selected by the Custom branding patch.
 */
private fun findLogoSetterByResource(toolbar: MutableClass): MutableMethod? {
    val setter = toolbar.methods.asSequence()
        .filter { it.parameterTypes.isEmpty() && it.returnType == "V" }
        .mapNotNull { it.implementation?.instructions }
        .filter { instructions ->
            instructions.any { (it as? NarrowLiteralInstruction)?.narrowLiteral?.toLong() == actionBarLogoRingo2 }
        }.flatMap { instructions -> instructions.asSequence().mapNotNull { it.getReference<MethodReference>() } }
        .singleOrNull { it.definingClass == TOOLBAR && it.parameterTypes == listOf(DRAWABLE) && it.returnType == "V" }
        ?: return null

    return toolbar.methods.single { it.name == setter.name && it.parameterTypes == setter.parameterTypes }
}

/**
 * YouTube Music 9.50 sets the wordmark through the action bar with a resource id chosen at runtime, and the toolbar
 * has no setter that loads it. The logo setter is the only public Drawable setter that writes the `ImageView`
 * field of the toolbar, because the navigation and collapse icons are `ImageButton`s.
 */
private fun findLogoSetterByLogoView(toolbar: MutableClass): MutableMethod? = toolbar.methods.singleOrNull { method ->
    AccessFlags.PUBLIC.isSet(method.accessFlags) &&
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.returnType == "V" &&
            method.parameterTypes.map(CharSequence::toString) == listOf(DRAWABLE) &&
            method.implementation?.instructions?.any {
                it.opcode == Opcode.IGET_OBJECT && it.getReference<FieldReference>()?.type == IMAGE_VIEW
            } == true
}
