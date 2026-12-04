/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavinhoque33, 2026-12-02.
 */
package app.morphe.patches.music.navigation.components

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.music.utils.extension.Constants.NAVIGATION_PATH
import app.morphe.patches.shared.mapping.ResourceType
import app.morphe.patches.shared.mapping.hasResourceId
import app.morphe.patches.shared.mapping.resourceLiteral
import app.morphe.util.Utils.printInfo
import app.morphe.util.Utils.printWarn
import app.morphe.util.findFreeRegister
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val TOOLBAR_SAMPLES_BUTTON_HIDE =
    "$NAVIGATION_PATH/ToolbarSamplesButton;->hide(Landroid/view/View;Ljava/lang/Object;)V"
private const val TOP_BAR_BUTTON_IMAGE_VIEW = "top_bar_menu_item_image_view"
private const val OPTIONAL = "Lj\$/util/Optional;"

/**
 * The one method that builds every top bar button of a page, such as the search button of an artist page. It reads the
 * image view of the button, and the button keeps the renderer the server sent for it before an optional notification
 * count key.
 */
private object TopBarMenuItemImageViewFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Landroid/view/View;",
    parameters = listOf(),
    filters = listOf(
        resourceLiteral(ResourceType.ID, TOP_BAR_BUTTON_IMAGE_VIEW),
        opcode(Opcode.MOVE_RESULT_OBJECT),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "this", type = OPTIONAL),
    ),
)

/**
 * Lets the extension hide the Samples button of the toolbar of artist and album pages. The server sends the button
 * without an identifier, so the extension tells it apart by the icon of its renderer.
 *
 * Returns false, and leaves the app alone, when the app has no such toolbar button or its code has another shape.
 */
internal fun BytecodePatchContext.installToolbarSamplesButtonHook(): Boolean {
    // Music 6.20 predates Samples: its toolbar has no button builder of this kind.
    if (!hasResourceId(ResourceType.ID, TOP_BAR_BUTTON_IMAGE_VIEW)) {
        printInfo("Hide toolbar Samples button: skipped, ${packageMetadata.versionName} has no Samples button.")
        return false
    }

    val match = TopBarMenuItemImageViewFingerprint.matchOrNull()
        ?: return skipToolbarSamplesButton("the toolbar button builder was not found.")

    return match.method.run {
        val classDef = match.classDef
        val optionalField = match.instructionMatches.last().fieldReference

        // The renderer is the constructor parameter right before the Optional key, and the class stores it once.
        val constructor = classDef.methods.firstOrNull { it.name == "<init>" }
            ?: return@run skipToolbarSamplesButton("the toolbar button has no constructor.")
        val parameterTypes = constructor.parameterTypes.map { it.toString() }
        val optionalIndex = parameterTypes.indexOf(optionalField.type)
        if (optionalIndex < 1) {
            return@run skipToolbarSamplesButton("the toolbar button has an unexpected constructor.")
        }
        val rendererType = parameterTypes[optionalIndex - 1]
        val rendererField = classDef.fields.singleOrNull { it.type == rendererType }
            ?: return@run skipToolbarSamplesButton("the toolbar button does not store its renderer once.")

        val imageViewIndex = match.instructionMatches[1].index
        val imageViewRegister = getInstruction<OneRegisterInstruction>(imageViewIndex).registerA
        val thisRegister = implementation!!.registerCount - parameters.size - 1

        // Right behind the lookup only the inflated layout and the image view are still in use.
        val insertIndex = imageViewIndex + 1
        val freeRegister = findFreeRegister(insertIndex, imageViewRegister, thisRegister)
        addInstructions(
            insertIndex,
            """
                iget-object v$freeRegister, p0, ${classDef.type}->${rendererField.name}:$rendererType
                invoke-static {v$imageViewRegister, v$freeRegister}, $TOOLBAR_SAMPLES_BUTTON_HIDE
            """
        )
        true
    }
}

private fun BytecodePatchContext.skipToolbarSamplesButton(reason: String): Boolean {
    printWarn("Hide toolbar Samples button: skipped on ${packageMetadata.versionName}, $reason")
    return false
}
