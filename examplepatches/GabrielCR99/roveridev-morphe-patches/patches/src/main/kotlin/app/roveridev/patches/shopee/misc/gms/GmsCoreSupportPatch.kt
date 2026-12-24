/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.roveridev.patches.shopee.misc.gms

import app.roveridev.patches.shared.Constants.SHOPEE_BR
import app.roveridev.patches.shared.gms.gmsCoreSupportPatch
import app.roveridev.patches.shopee.misc.signature.spoofSignaturePatch

@Suppress("unused")
val gmsCoreSupportPatch = gmsCoreSupportPatch(SHOPEE_BR, spoofSignaturePatch)
