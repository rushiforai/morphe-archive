/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package me.toidicakhia.patches.shopee

import app.morphe.patcher.patch.*
import app.morphe.patcher.patch.PatchException
import me.toidicakhia.patches.shared.Constants.SHOPEE_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.SHOPEE_PH_COMPATIBILITY
import me.toidicakhia.patches.shared.signature.installSignatureSpoof

/** Shopee's Application class. The manifest names its generated subclass, ShopeeApplication_. */
internal const val SHOPEE_APPLICATION_CLASS = "Lcom/shopee/app/application/ShopeeApplication;"

@Suppress("unused")
val shopeeSpoofSignaturePatch = patch(
    name = "Spoof signature",
    description = "Reports Shopee's original signing certificate to the app and its libraries, " +
        "so their integrity checks see a stock install.",
    default = true,
) {
    compatibleWith(SHOPEE_COMPATIBILITY, SHOPEE_PH_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        val compatibility = when (packageMetadata.packageName) {
            SHOPEE_COMPATIBILITY.packageName -> SHOPEE_COMPATIBILITY
            SHOPEE_PH_COMPATIBILITY.packageName -> SHOPEE_PH_COMPATIBILITY
            else -> throw PatchException("Unsupported package: ${packageMetadata.packageName}")
        }
        installSignatureSpoof(compatibility, SHOPEE_APPLICATION_CLASS)
    }
}
