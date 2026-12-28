/*
 * Copyright © 2026 toidicakhia
 * SPDX-License-Identifier: GPL-3.0-only
 */
package me.toidicakhia.patches.cloudflare.warp

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class EndpointOverridesPatchTest {
    @Test
    fun `validateUrl accepts valid https URLs and rejects unsafe characters`() {
        assertTrue(validateUrl("https://api.cloudflareclient.com"))
        assertTrue(validateUrl("  https://example.com:8443/path  "))
        assertFalse(validateUrl(null))
        assertFalse(validateUrl(""))
        assertFalse(validateUrl("https://"))
        assertFalse(validateUrl("http://example.com"))
        assertFalse(validateUrl("https://example.com/a b"))
        assertFalse(validateUrl("https://example.com/\"+injected"))
        assertFalse(validateUrl("https://example.com/\\n"))
    }
}
