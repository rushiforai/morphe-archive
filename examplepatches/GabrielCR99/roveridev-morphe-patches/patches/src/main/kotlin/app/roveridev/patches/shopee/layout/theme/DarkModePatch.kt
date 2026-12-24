/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.roveridev.patches.shopee.layout.theme

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import app.roveridev.patches.shared.Constants.SHOPEE_BR
import app.roveridev.patches.shopee.ShopeeAttachBaseContextFingerprint
import app.roveridev.patches.shopee.misc.settings.patchesMenuPatch
import app.roveridev.patches.shared.elements

private const val FORCE_DARK_ALLOWED = "android:forceDarkAllowed"

/** The image view of Shopee's DRE screens (Me, My purchases and others), setting its image. */
private object DreImageFingerprint : Fingerprint(
    definingClass = "Lcom/shopee/leego/renderv3/vaf/virtualview/view/image/DRENativeImageImp;",
    name = "setImageDrawable",
    returnType = "V",
    parameters = listOf("Landroid/graphics/drawable/Drawable;"),
)

/** The DRE image view drawing itself. */
private object DreImageDrawFingerprint : Fingerprint(
    definingClass = "Lcom/shopee/leego/renderv3/vaf/virtualview/view/image/DRENativeImageImp;",
    name = "onDraw",
    returnType = "V",
    parameters = listOf("Landroid/graphics/Canvas;"),
)

/**
 * Shopee has no dark theme. Android 10+ can darken a light app itself ("force dark") when the phone
 * is in dark mode, if the app's theme allows it. This allows it in every Shopee theme.
 */
private val forceDarkPatch = resourcePatch {
    execute {
        document("res/values/styles.xml").use { styles ->
            styles.elements("style")
                .filter { "Theme" in it.getAttribute("name") }
                .forEach { style ->
                    val item = styles.elements("item").firstOrNull {
                        it.parentNode == style && it.getAttribute("name") == FORCE_DARK_ALLOWED
                    } ?: styles.createElement("item").also {
                        it.setAttribute("name", FORCE_DARK_ALLOWED)
                        style.appendChild(it)
                    }
                    item.textContent = "true"
                }
        }
    }
}

/** Force dark leaves images alone, so dark icons drawn as images are inverted by the extension. */
private val darkIconsPatch = bytecodePatch {
    dependsOn(patchesMenuPatch)

    execute {
        // DarkMode takes the Application to opt screens out, and the base context for its switch.
        // The parameters are in register order (p0, p1) so the call can use invoke-static/range:
        // attachBaseContext has more than 16 registers.
        ShopeeAttachBaseContextFingerprint.method.addInstruction(
            0,
            "invoke-static { p0, p1 }, Lapp/roveridev/extension/shopee/theme/DarkMode;->" +
                "register(Landroid/app/Application;Landroid/content/Context;)V",
        )

        DreImageFingerprint.method.addInstruction(
            0,
            "invoke-static { p0, p1 }, Lapp/roveridev/extension/shopee/theme/DarkIcons;->" +
                "onImage(Landroid/widget/ImageView;Landroid/graphics/drawable/Drawable;)V",
        )
        DreImageDrawFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, Lapp/roveridev/extension/shopee/theme/DarkIcons;->onDraw(Landroid/widget/ImageView;)V",
        )
    }
}

@Suppress("unused")
val darkModePatch = patch(
    name = "Dark mode",
    description = "Follows the phone's dark mode by letting Android darken Shopee's screens, " +
        "and lightens dark icons so they stay visible. Requires Android 10 or later. " +
        "Product photos keep their colours.",
) {
    compatibleWith(SHOPEE_BR)

    dependsOn(forceDarkPatch, darkIconsPatch)
}
