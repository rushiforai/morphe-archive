/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package me.toidicakhia.patches.shopee

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ShopeeSpoofSignaturePatchTest {
    @Test
    fun `patch metadata targets Shopee VN and PH and is enabled by default`() {
        assertEquals("Spoof signature", shopeeSpoofSignaturePatch.name)
        assertTrue(shopeeSpoofSignaturePatch.default)
        assertNotNull(shopeeSpoofSignaturePatch.description)
        val packages = shopeeSpoofSignaturePatch.compatibility.orEmpty().map { it.packageName }.toSet()
        assertEquals(setOf("com.shopee.vn", "com.shopee.ph"), packages)
    }
}
