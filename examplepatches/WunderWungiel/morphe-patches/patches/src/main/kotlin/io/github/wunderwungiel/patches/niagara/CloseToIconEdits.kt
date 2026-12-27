package io.github.wunderwungiel.patches.niagara

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.util.addPatchInterface

internal object CloseToIconEdits {
    private const val ICON_SEARCH_INTERFACE = "$RUNTIME_PACKAGE/IconSearch;"

    fun hookHome() {
        val helper = "$RUNTIME_PACKAGE/CloseToIcon;"
        HomeNewIntentFingerprint.method.addInstruction(
            0, "invoke-static { p0, p1 }, $helper->onHomeIntent(Landroid/app/Activity;Landroid/content/Intent;)V",
        )
        HomeFocusChangedFingerprint.method.addInstruction(
            0, "invoke-static { p0, p1 }, $helper->onHomeFocusChanged(Landroid/app/Activity;Z)V",
        )
    }

    /** Lets the helper run Niagara's icon search, which `onGlobalLayout` does for the app in [SendIconPositionFingerprint]. */
    fun openIconSearch() {
        val (position, closingApp) = SendIconPositionFingerprint.instructionMatches.take(2).map { it.fieldReference }
        val closingAppConstructor = ClosingAppConstructorFingerprint.originalMethod
        val keyConstructor = ClosingAppKeyConstructorFingerprint.originalMethod

        SendIconPositionFingerprint.classDef.apply {
            val home = fields.single { it.type == HOME_ACTIVITY_TYPE }
            val icon = fields.single { it.type == "Landroid/widget/ImageView;" }
            // The search fills more than one rectangle, and leaves them alone if it finds nothing.
            val clearRectangles = fields.filter { it.type == "Landroid/graphics/RectF;" }.joinToString("\n") {
                """
                    iget-object v0, p0, $it
                    invoke-virtual { v0 }, Landroid/graphics/RectF;->setEmpty()V
                """
            }

            addPatchInterface(ICON_SEARCH_INTERFACE, "patch_setHome", home)
            addPatchInterface(ICON_SEARCH_INTERFACE, "patch_getIcon", icon)
            addPatchInterface(ICON_SEARCH_INTERFACE, "patch_setIcon", icon)
            addPatchInterface(ICON_SEARCH_INTERFACE, "patch_getPosition", position)
            addPatchInterface(
                ICON_SEARCH_INTERFACE,
                "patch_setClosingApp",
                """
                    $clearRectangles
                    new-instance v0, ${keyConstructor.definingClass}
                    invoke-direct { v0, p1, p2 }, $keyConstructor
                    new-instance v1, ${closingAppConstructor.definingClass}
                    invoke-direct { v1, v0, p3 }, $closingAppConstructor
                    iput-object v1, p0, $closingApp
                    return-void
                """,
            )
            addPatchInterface(
                ICON_SEARCH_INTERFACE,
                "patch_clearClosingApp",
                """
                    const/4 v0, 0x0
                    iput-object v0, p0, $closingApp
                    return-void
                """,
            )
        }
    }
}
