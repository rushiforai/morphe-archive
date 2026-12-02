/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-01.
 */

package app.morphe.patches.music.layout.theme

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.findFreeRegister
import app.morphe.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val PATH_BUILDER = "Ljava/lang/StringBuilder;"

/**
 * Hands the path of the element being styled to the fill color, where the Elements style binders write it.
 *
 * A fill is repainted from this color by the drawable itself, so it cannot be recolored from the view that holds
 * the drawable. Stock paints the rows of some pages (the bell Activity page) with a literal black that no theme
 * role reaches; the path says which rows those are. The binder runs while the element's own path is current.
 */
internal fun BytecodePatchContext.installLightElementsFill(contextType: String, pathField: FieldReference) {
    val receiver = pathField.definingClass
    check(pathField.type == PATH_BUILDER)
    // Older releases type the binders' context as the abstract base of the class that owns the path.
    check(receiver == contextType || classDefBy(receiver).superclass == contextType)
    val narrowToReceiver = receiver != contextType

    // Plan every site before changing one, so a site that cannot be hooked leaves the others stock.
    val hooks = findElementsFillSites(contextType).map { (method, index) ->
        val write = method.getInstruction<TwoRegisterInstruction>(index)
        val color = write.registerA
        val path = method.findFreeRegister(index, color, write.registerB)
        val flag = if (narrowToReceiver) method.findFreeRegister(index, color, write.registerB, path) else path
        check(maxOf(path, flag) < 16)

        val narrow = if (narrowToReceiver) """
            instance-of v$flag, v$path, $receiver
            if-eqz v$flag, :light_fill_done
            check-cast v$path, $receiver
        """ else ""
        val callback = "$MUSIC_LIGHT_THEME_CLASS_DESCRIPTOR->styleElementsFill(${PATH_BUILDER}I)I"
        Triple(method, index, """
            invoke-static {}, $MUSIC_LIGHT_THEME_CLASS_DESCRIPTOR->isEnabled()Z
            move-result v$path
            if-eqz v$path, :light_fill_done

            move-object/from16 v$path, p2
            $narrow
            iget-object v$path, v$path, $pathField
            invoke-static {v$path, v$color}, $callback
            move-result v$color
            :light_fill_done
            nop
        """)
    }
    hooks.forEach { (method, index, instructions) -> method.addInstructionsAtControlFlowLabel(index, instructions) }
}
