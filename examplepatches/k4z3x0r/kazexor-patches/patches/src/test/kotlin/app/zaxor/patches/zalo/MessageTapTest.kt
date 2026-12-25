/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import kotlin.test.Test
import kotlin.test.assertFailsWith

class MessageTapTest {
    @Test fun acceptsRenumberedRegisters() {
        checkMessageTapRegisters(1, 3, 5, 6, 0, 0)
        checkMessageTapRegisters(0, 1, 2, 3, 15, 15)
    }

    @Test fun rejectsLiveOrWideScratchAndDivergentExits() {
        for (scratch in listOf(1, 3, 5, 6, 16)) {
            assertFailsWith<IllegalStateException> { checkMessageTapRegisters(1, 3, 5, 6, scratch, scratch) }
        }
        assertFailsWith<IllegalStateException> { checkMessageTapRegisters(1, 3, 5, 6, 0, 2) }
    }
}
