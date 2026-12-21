/*
 * Copyright (C) 2026 RyuuseiAkira (https://github.com/RyuuseiAkira/locket-patches)
 * Copyright (C) 2026 toidicakhia
 * Modified by https://github.com/toidicakhia/morphe-app-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Shared Captions bottom-sheet shortcut interception patch.

package me.toidicakhia.patches.locket.captions

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.LocketCaptionPickerSheetFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.locket.locketConfigConstantsPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val BRIDGE =
    "Lme/toidicakhia/extension/locket/captions/LocketCaptionSheetBridge;"

/**
 * Shared internal dependency patch for Custom Captions Studio and the Location/Streak/Time
 * spoofers. Hooks `Lst2.h` at method entry to:
 * 1. Prepend the `"Locket Extra"` shortcuts `Lze2` section onto `p1` (`List<Lze2>`, used ONLY by
 *    the Captions picker sheet and NOT by the Capture Review pager, keeping `"Add a message"` at
 *    index 0 on fresh captures).
 * 2. Wrap `p3` (`Function1 onSelect`) with `LocketCaptionSheetBridge.wrapOnSelect` so tapping an
 *    injected `caption:extra_*` shortcut card dismisses the Compose Captions sheet and opens the
 *    corresponding native configurator dialog instead of attaching a sentinel caption.
 */
internal val locketCaptionSheetShortcutsPatch = bytecodePatch(
    description = "Wires Custom Captions Studio and Spoofer shortcuts into Locket's native " +
        "Captions picker bottom sheet.",
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketCaptionPickerSheetFingerprint.matchSingle().method.apply {
            val locals = (implementation?.registerCount ?: 0) - 11
            if (locals < 2) {
                throw PatchException(
                    "Lst2.h has insufficient local registers ($locals) for caption shortcut bridge.",
                )
            }
            // In 2.5.2 Lst2.h has regs=55 (locals v0..v43, params p0..p10 = v44..v54).
            // Before instruction 0, v0 and v1 are dead (overwritten at [0] and [2]).
            // p1 (v45) is List<Lze2> (Captions picker sheet sections), p3 (v47) is onSelect,
            // and p4 (v48) is onDismiss.
            addInstructions(
                0,
                """
                    move-object/from16 v0, p1
                    invoke-static {v0}, $BRIDGE->prependShortcutsSection(Ljava/util/List;)Ljava/util/List;
                    move-result-object v0
                    move-object/16 p1, v0
                    move-object/from16 v0, p3
                    move-object/from16 v1, p4
                    invoke-static {v0, v1}, $BRIDGE->wrapOnSelect(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v0
                    check-cast v0, Lkotlin/jvm/functions/Function1;
                    move-object/16 p3, v0
                """.trimIndent(),
            )
        }
    }
}
