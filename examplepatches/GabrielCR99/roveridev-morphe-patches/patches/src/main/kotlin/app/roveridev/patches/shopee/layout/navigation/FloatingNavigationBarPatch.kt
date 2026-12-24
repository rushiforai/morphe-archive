/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.roveridev.patches.shopee.layout.navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.roveridev.patches.shared.Constants.SHOPEE_BR
import app.roveridev.patches.shopee.misc.settings.patchesMenuPatch
import app.roveridev.patches.shopee.misc.settings.registerWithPatchesMenu
import app.roveridev.patches.shared.callBeforeReturnVoid

private const val EXTENSION_CLASS = "Lapp/roveridev/extension/shopee/navigation/FloatingNavigationBar;"

/** Shopee has two bottom bars: the native Home's BottomTabLayout, and the older BottomNavView. */
private val BOTTOM_BAR_CLASSES = listOf(
    "Lcom/shopee/app/ui/home/native_home/view/bottomtab/BottomTabLayout;",
    "Lcom/shopee/app/ui/home/bottom/BottomNavView;",
)

/** BottomTabLayout.setActive(int): Shopee selects a tab. */
private object TabSelectedFingerprint : Fingerprint(
    definingClass = "Lcom/shopee/app/ui/home/native_home/view/bottomtab/BottomTabLayout;",
    name = "setActive",
    returnType = "V",
    parameters = listOf("I"),
)

private fun bottomBarConstructorFingerprint(classType: String) = Fingerprint(
    definingClass = classType,
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
)

@Suppress("unused")
val floatingNavigationBarPatch = patch(
    name = "Floating navigation bar",
    description = "Shows the bottom tabs in a floating Material 3 bar of frosted glass, over the page, " +
        "with an indicator behind the selected tab. The blur needs Android 12 or later.",
) {
    compatibleWith(SHOPEE_BR)

    dependsOn(patchesMenuPatch)

    execute {
        registerWithPatchesMenu(EXTENSION_CLASS)

        BOTTOM_BAR_CLASSES.forEach { classType ->
            bottomBarConstructorFingerprint(classType).method.callBeforeReturnVoid(
                "invoke-static { p0 }, $EXTENSION_CLASS->apply(Landroid/view/View;)V",
            )
        }

        TabSelectedFingerprint.method.addInstruction(
            0,
            "invoke-static { p0, p1 }, $EXTENSION_CLASS->onTabSelected(Landroid/view/View;I)V",
        )
    }
}
