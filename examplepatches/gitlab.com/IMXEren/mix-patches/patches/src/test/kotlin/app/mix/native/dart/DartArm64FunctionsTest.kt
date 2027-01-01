/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.native.dart

import app.mix.native.arm64.Arm64Decoder
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DartArm64FunctionsTest {
    @Test
    fun indexedFrameLoadChecksIndexAndDestination() {
        val instruction = Arm64Decoder.decode(0xf8716bb0.toInt(), 0)
        assertTrue(isIndexedFrameLoad(instruction, 17, 16))
        assertFalse(isIndexedFrameLoad(instruction, 18, 16))
        assertFalse(isIndexedFrameLoad(instruction, 17, 0))
    }
}
