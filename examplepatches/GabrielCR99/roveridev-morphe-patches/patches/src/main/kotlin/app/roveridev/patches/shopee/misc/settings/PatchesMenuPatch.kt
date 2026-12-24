/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.roveridev.patches.shopee.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.roveridev.patches.shopee.ShopeeAttachBaseContextFingerprint

/** Extension class that keeps the switches of the patches that can be turned off. */
internal const val PATCH_SETTINGS_CLASS = "Lapp/roveridev/extension/shopee/settings/PatchSettings;"

/**
 * Adds a "Roveridev patches" row to Shopee's account settings, with a switch for each applied patch
 * that can be turned off. Every such patch depends on this one.
 */
internal val patchesMenuPatch = bytecodePatch {
    extendWith("extensions/shopee.mpe")

    execute {
        ShopeeAttachBaseContextFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, Lapp/roveridev/extension/shopee/settings/PatchesMenu;->install(Landroid/app/Application;)V",
        )
    }
}

/** Registers a patch with the menu when the app starts: [extensionClass] gets register(Context). */
internal fun registerWithPatchesMenu(extensionClass: String) {
    ShopeeAttachBaseContextFingerprint.method.addInstruction(
        0,
        "invoke-static { p1 }, $extensionClass->register(Landroid/content/Context;)V",
    )
}
