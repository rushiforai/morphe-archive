/*
 * Copyright (C) 2026 Nityanantan (https://github.com/nityanantan23/nity-mods)
 * Copyright (C) 2026 toidicakhia
 * Modified 2026-12-20 by toidicakhia (https://github.com/toidicakhia/morphe-app-patches): adapted for Shopee VN (com.shopee.vn), in-app Farm & daily check-in scope, Vietnam time (Asia/Ho_Chi_Minh), and Morphe Patcher 2.0.1.
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.patches.shopee

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import me.toidicakhia.patches.shared.Constants

@Suppress("unused")
val shopeeFarmAssistantPatch = patch(
    name = "Shopee Farm assistant",
    description = "In-app Shopee VN/PH Farm assistant (harvest, highest free Xu seed planting, up to three watering actions) with dashboard and floating FARM/STOP control. No Accessibility or screenshots. Based on Nity Mods (AGPL-3.0-or-later).",
    default = true,
) {
    compatibleWith(Constants.SHOPEE_COMPATIBILITY, Constants.SHOPEE_PH_COMPATIBILITY)
    dependsOn(shopeeFarmResourcesPatch)
    extendWith("extensions/extension.mpe")

    execute {
        ShopeeApplicationOnCreateFingerprint.method.addInstructions(
            1,
            "invoke-static {p0}, Lme/toidicakhia/extension/shopee/ShopeeFarmActivity;->install(Landroid/content/Context;)V",
        )
    }
}
