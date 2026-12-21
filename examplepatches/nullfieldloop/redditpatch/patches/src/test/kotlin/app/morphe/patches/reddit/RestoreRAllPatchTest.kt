/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.patches.reddit

import app.morphe.patcher.patch.PatchException
import app.morphe.patches.reddit.layout.navigation.resolveRestoreRAllTargets
import app.morphe.patches.reddit.layout.navigation.restoreRAllPatch
import app.morphe.patches.reddit.layout.navigation.smaliString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class RestoreRAllPatchTest {
    @Test
    fun `restore r all patch is enabled by default and fails loudly on missing targets`() {
        assertEquals("Add/restore r/all feed", restoreRAllPatch.name)
        assertTrue(restoreRAllPatch.default)
        assertFailsWith<PatchException> { resolveRestoreRAllTargets(emptyList()) }
    }

    @Test
    fun `restore r all patch exposes optional rifpatch-style OAuth options`() {
        val keys = restoreRAllPatch.options.keys
        assertTrue("rall-client-id" in keys && "rall-redirect-uri" in keys && "rall-user-agent" in keys)
        assertTrue(restoreRAllPatch.options.values.none { it.required })
    }

    @Test
    fun `smali string escaping handles quotes and backslashes`() {
        assertEquals("a\\\"b\\\\c", smaliString("a\"b\\c"))
    }
}
