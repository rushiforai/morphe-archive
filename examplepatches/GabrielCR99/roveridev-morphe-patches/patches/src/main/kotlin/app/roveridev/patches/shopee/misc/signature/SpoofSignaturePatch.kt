/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.roveridev.patches.shopee.misc.signature

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.roveridev.patches.shared.Constants.SHOPEE_BR
import app.roveridev.patches.shared.signature.installSignatureSpoof
import app.roveridev.patches.shopee.SHOPEE_APPLICATION_CLASS

@Suppress("unused")
val spoofSignaturePatch: Patch = patch(
    name = "Spoof signature",
    description = "Reports Shopee's original signing certificate to the app and its libraries, " +
        "so their integrity checks see a stock install.",
) {
    compatibleWith(SHOPEE_BR)

    extendWith("extensions/shared.mpe")

    execute {
        installSignatureSpoof(SHOPEE_BR, SHOPEE_APPLICATION_CLASS)
    }
}
