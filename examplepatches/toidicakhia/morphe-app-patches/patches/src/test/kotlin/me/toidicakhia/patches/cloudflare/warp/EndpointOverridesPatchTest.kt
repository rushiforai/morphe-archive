/*
 * Copyright © 2026 toidicakhia
 * SPDX-License-Identifier: GPL-3.0-only
 */
package me.toidicakhia.patches.cloudflare.warp

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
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

    @Test
    fun `endpoints are reduced to the form the app reads`() {
        assertTrue(validateApiUrl("https://example.com:8443/"))
        assertFalse(validateApiUrl("https://example.com/proxy"))
        assertEquals("example.com:2408", warpHostPort("https://example.com:2408/"))
        assertEquals("162.159.192.1:500", warpHostPort("162.159.192.1:500"))
        assertNull(warpHostPort("https://example.com"))
        assertNull(warpHostPort("example.com:70000"))
        assertEquals("example.com", dohHost("https://example.com/dns-query"))
        assertEquals("example.com:8443", dohHost("https://example.com:8443/"))
        assertNull(dohHost("https://example.com/custom"))
        assertNull(dohHost("https://example.com/dns-query?tenant=x"))
        assertNull(dohHost("https://user@example.com/dns-query"))
        assertNull(dohHost("https://example.com:70000"))
        assertFalse(validateApiUrl("https://example.com:"))
        assertFalse(validateApiUrl("https://user@example.com"))
    }
}
