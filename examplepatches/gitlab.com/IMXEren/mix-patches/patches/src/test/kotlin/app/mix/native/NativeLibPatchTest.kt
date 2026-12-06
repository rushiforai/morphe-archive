/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.native

import app.morphe.patcher.patch.patch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class NativeLibPatchTest {
    @Test
    fun buildsANativePatchWithNormalMetadata() {
        val dependency = patch(name = "dependency")
        val patch = patch(name = "native", description = "Native test patch", default = false) {
            dependsOn(dependency)
            executeNative("libtest.so") { }
        }

        assertEquals("native", patch.name)
        assertEquals("Native test patch", patch.description)
        assertEquals(false, patch.default)
        assertTrue(dependency in patch.dependencies)
    }

    @Test
    fun requiresAtLeastOneLibrary() {
        assertFailsWith<IllegalArgumentException> {
            patch(name = "invalid") { executeNative { } }
        }
    }
}
