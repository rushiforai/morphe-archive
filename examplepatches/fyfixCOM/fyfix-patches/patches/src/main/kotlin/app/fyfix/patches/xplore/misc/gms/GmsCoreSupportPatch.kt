/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ported from hxreborn/morphe-patches (GPL-3.0-only), file
 * patches/src/main/kotlin/app/morphe/patches/xplore/misc/gms/GmsCoreSupportPatch.kt.
 * The signature-spoofing dependency is omitted because this bundle does not ship
 * the signature extension it needs.
 */
package app.fyfix.patches.xplore.misc.gms

import app.fyfix.patches.shared.compat.AppCompatibilities
import app.fyfix.patches.shared.misc.gms.gmsCoreSupportPatchFor
import app.fyfix.patches.xplore.misc.pairip.restoreVirtualizedMethodsPatch

@Suppress("unused")
val gmsCoreSupportPatch = gmsCoreSupportPatchFor(
    AppCompatibilities.XPLORE,
    restoreVirtualizedMethodsPatch,
)
