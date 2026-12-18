/*
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Port (Wagg13Patch_Morphe, morphe-patcher 1.14.1): patch{} do 2.x vira
 * devcheck/layout/menu/HideMenuItemsPatch.kt.
 */
package app.morphe.patches.devcheck.layout.menu

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patches.devcheck.DEVCHECK_COMPATIBILITY
import app.morphe.patches.shared.misc.smali.allocateRegisters

private val HIDDEN_MENU_ITEMS = listOf("action_manage_subscriptions", "action_share", "action_about")

@Suppress("unused")
val hideMenuItemsPatch = bytecodePatch(
    name = "Hide menu items",
    description = "Hides Manage subscription, Share and About from the main menu.",
) {
    compatibleWith(DEVCHECK_COMPATIBILITY)

    execute {
        val method = PrepareMainOptionsMenuFingerprint.method
        val temp = method.allocateRegisters(1).single()
        method.addInstructions(
            0,
            HIDDEN_MENU_ITEMS.joinToString("\n") { name ->
                """
                    const $temp, ${resourceId(ResourceType.ID, name)}
                    invoke-interface {p1, $temp}, Landroid/view/Menu;->removeItem(I)V
                """
            },
        )
    }
}
