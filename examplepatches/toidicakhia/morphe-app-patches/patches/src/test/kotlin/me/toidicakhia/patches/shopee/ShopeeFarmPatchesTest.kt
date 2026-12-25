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

import me.toidicakhia.patches.shared.Constants
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ShopeeFarmPatchesTest {
    @Test
    fun `patch metadata defaults compatibility and dependencies match Shopee VN Farm spec`() {
        assertEquals("Shopee Farm assistant", shopeeFarmAssistantPatch.name)
        assertTrue(shopeeFarmAssistantPatch.default)
        assertTrue(
            shopeeFarmAssistantPatch.compatibility?.contains(Constants.SHOPEE_COMPATIBILITY) == true
                && shopeeFarmAssistantPatch.compatibility?.contains(Constants.SHOPEE_PH_COMPATIBILITY) == true,
            "Expected Shopee Farm assistant to declare Constants.SHOPEE_COMPATIBILITY",
        )

        assertEquals("Daily Farm schedule", shopeeDailyFarmSchedulePatch.name)
        assertTrue(shopeeDailyFarmSchedulePatch.default)
        assertTrue(
            shopeeDailyFarmSchedulePatch.compatibility?.contains(Constants.SHOPEE_COMPATIBILITY) == true
                && shopeeDailyFarmSchedulePatch.compatibility?.contains(Constants.SHOPEE_PH_COMPATIBILITY) == true,
            "Expected Daily Farm schedule to declare Constants.SHOPEE_COMPATIBILITY",
        )
        assertTrue(
            shopeeFarmAssistantPatch in shopeeDailyFarmSchedulePatch.dependencies,
            "Expected Daily Farm schedule to depend on Shopee Farm assistant",
        )

        assertEquals("Daily check-in", shopeeDailyCheckinPatch.name)
        assertTrue(shopeeDailyCheckinPatch.default)
        assertTrue(
            shopeeDailyCheckinPatch.compatibility?.contains(Constants.SHOPEE_COMPATIBILITY) == true
                && shopeeDailyCheckinPatch.compatibility?.contains(Constants.SHOPEE_PH_COMPATIBILITY) == true,
            "Expected Daily check-in to declare Constants.SHOPEE_COMPATIBILITY",
        )
        assertTrue(
            shopeeFarmAssistantPatch in shopeeDailyCheckinPatch.dependencies,
            "Expected Daily check-in to depend on Shopee Farm assistant",
        )

        assertEquals("Farm rainwater", shopeeFarmRainwaterPatch.name)
        assertTrue(shopeeFarmRainwaterPatch.default)
        assertTrue(
            shopeeFarmRainwaterPatch.compatibility?.contains(Constants.SHOPEE_COMPATIBILITY) == true
                && shopeeFarmRainwaterPatch.compatibility?.contains(Constants.SHOPEE_PH_COMPATIBILITY) == true,
            "Expected Farm rainwater to declare Constants.SHOPEE_COMPATIBILITY",
        )
        assertTrue(
            shopeeFarmAssistantPatch in shopeeFarmRainwaterPatch.dependencies,
            "Expected Farm rainwater to depend on Shopee Farm assistant",
        )

        assertEquals("Farm visible friends", shopeeFarmFriendsPatch.name)
        assertFalse(shopeeFarmFriendsPatch.default)
        assertTrue(
            shopeeFarmFriendsPatch.compatibility?.contains(Constants.SHOPEE_COMPATIBILITY) == true
                && shopeeFarmFriendsPatch.compatibility?.contains(Constants.SHOPEE_PH_COMPATIBILITY) == true,
            "Expected Farm visible friends to declare Constants.SHOPEE_COMPATIBILITY",
        )
        assertTrue(
            shopeeFarmAssistantPatch in shopeeFarmFriendsPatch.dependencies,
            "Expected Farm visible friends to depend on Shopee Farm assistant",
        )
    }

    @Test
    fun `bundled shopee-farm-runner js resource targets VN and PH with upstream attribution`() {
        val stream = javaClass.getResourceAsStream("/shopee/shopee-farm-runner.js")
        assertNotNull(stream, "Missing bundled /shopee/shopee-farm-runner.js resource")
        val script = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        assertTrue(script.isNotBlank(), "Bundled shopee-farm-runner.js must not be empty")
        assertTrue(script.contains("https://games.shopee.vn"), "Runner must target https://games.shopee.vn")
        assertTrue(script.contains("https://games.shopee.ph"), "Runner must target https://games.shopee.ph")
        assertTrue(script.contains("HeavyRain"), "Runner must handle HeavyRain rainwater flow")
        assertTrue(script.contains("CollectNowBtn"), "Runner must target CollectNowBtn for rainwater collection")
        assertTrue(script.contains("Ask4Help"), "Runner must target Ask4Help for visible friends watering")
        assertTrue(script.contains("Copyright (C) 2026 Nityanantan"), "Runner must retain upstream copyright")
        assertFalse(script.contains("games.shopee.com.my"), "Runner must not reference games.shopee.com.my")
    }

    @Test
    fun `ShopeeApplicationOnCreateFingerprint targets ShopeeApplication_ onCreate`() {
        val fpClass = app.morphe.patcher.Fingerprint::class.java
        assertEquals(
            "Lcom/shopee/app/application/ShopeeApplication_;",
            fpClass.getMethod("getDefiningClass").invoke(ShopeeApplicationOnCreateFingerprint),
        )
        assertEquals(
            "onCreate",
            fpClass.getMethod("getName").invoke(ShopeeApplicationOnCreateFingerprint),
        )
        assertEquals(
            "V",
            fpClass.getMethod("getReturnType").invoke(ShopeeApplicationOnCreateFingerprint),
        )
        assertEquals(
            emptyList<String>(),
            fpClass.getMethod("getParameters").invoke(ShopeeApplicationOnCreateFingerprint),
        )
    }
}
