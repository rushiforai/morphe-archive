/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.fyfix.patches.wattpad.misc.gms

import app.fyfix.patches.shared.compat.AppCompatibilities
import app.fyfix.patches.shared.misc.gms.gmsCoreSupportPatchFor

@Suppress("unused")
val gmsCoreSupportPatch = gmsCoreSupportPatchFor(AppCompatibilities.WATTPAD, default = true)
