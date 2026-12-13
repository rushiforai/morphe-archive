/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.patches.youtube.feed.components

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.getReference
import app.morphe.patches.shared.misc.bridge.addBridge
import app.morphe.patches.youtube.utils.extension.Constants.COMPONENTS_PATH
import app.morphe.patches.youtube.utils.proto.elementProtoParserMessageMethod
import app.morphe.patches.youtube.utils.proto.hookElement
import app.morphe.util.findMutableClassOrThrow
import app.morphe.util.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val LEGACY_GRID_REFLOW_CLASS_DESCRIPTOR = "$COMPONENTS_PATH/LegacyGridReflow;"
private const val ELEMENT_SOURCE_INTERFACE = $$"$$COMPONENTS_PATH/LegacyGridReflow$ElementSource;"

/**
 * Reads all the elements of a list before the app converts them, so that the rows of the grid of the channel
 * Videos tab are known together, as in the app versions that have the decode hook (YouTube 20.22+).
 * <p>
 * The app versions before YouTube 20.22 convert the items of a list in a loop, one element at a time, each element
 * passing through the hooks of the elements. A hook cannot plan a page from one row, so the list is read once
 * before the loop: the objects that convert the items get a method that reads the element of an item, and the
 * method that builds the conversion of a list calls the extension with the items and these objects first.
 *
 * Nothing is changed unless everything that is needed is found.
 *
 * @return If the rows are hooked.
 */
context(context: BytecodePatchContext)
internal fun addLegacyGridPrefetch(): Boolean {
    val list = LegacyElementListFingerprint.matchOrNull() ?: return false
    val converter = LegacyElementConverterFingerprint.matchOrNull() ?: return false
    val readElement = elementProtoParserMessageMethod() ?: return false

    val listMethod = list.method
    val itemsConverted = listMethod.indexOfFirstInstruction(Opcode.CHECK_CAST)
    if (itemsConverted < 0) {
        return false
    }
    // The cast of the objects that convert the items. The items are the parameter of the method.
    val sourcesRegister = listMethod.getInstruction<OneRegisterInstruction>(itemsConverted).registerA

    val itemToMessage = converter.method
        .getInstruction<ReferenceInstruction>(converter.instructionMatches.first().index)
        .getReference<MethodReference>() ?: return false

    // Everything was found, the changes start.
    findMutableClassOrThrow(converter.method.definingClass).apply {
        interfaces.add(ELEMENT_SOURCE_INTERFACE)
        addBridge(
            "patch_prefetchElement", listOf("Ljava/lang/Object;"), "[B", 3,
            """
                invoke-virtual { p0, p1 }, $itemToMessage
                move-result-object v0
                if-eqz v0, :no_element
                invoke-static { v0 }, $readElement
                move-result-object v0
                return-object v0
                :no_element
                const/4 v0, 0x0
                return-object v0
            """
        )
    }

    listMethod.addInstructions(
        itemsConverted + 1,
        "invoke-static { p1, v$sourcesRegister }, " +
                "$LEGACY_GRID_REFLOW_CLASS_DESCRIPTOR->prefetch(Ljava/util/List;Ljava/util/List;)V"
    )

    hookElement("$LEGACY_GRID_REFLOW_CLASS_DESCRIPTOR->onElement([B)[B")
    return true
}
