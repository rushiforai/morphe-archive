package me.toidicakhia.patches.shopee

import kotlin.test.*

class ShopeeFacebookLoginPatchTest {
    @Test
    fun `patch metadata targets Shopee and is enabled by default`() {
        assertEquals("Fix Facebook login", shopeeFacebookLoginPatch.name)
        assertTrue(shopeeFacebookLoginPatch.default)
        assertNotNull(shopeeFacebookLoginPatch.description)
        val compat = shopeeFacebookLoginPatch.compatibility
        assertNotNull(compat)
        assertTrue(compat.any { it.packageName == "com.shopee.vn" })
        assertTrue(compat.any { it.packageName == "com.shopee.ph" })
    }

    @Test
    fun `patch has no extra dependencies`() {
        assertTrue(shopeeFacebookLoginPatch.dependencies.isEmpty())
    }
}
