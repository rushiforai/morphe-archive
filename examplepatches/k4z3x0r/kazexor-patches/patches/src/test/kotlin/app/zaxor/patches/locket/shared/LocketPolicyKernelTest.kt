/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.locket.shared

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class LocketPolicyKernelTest {

    @Test
    fun resolvesBooleanParameterRegisterAcrossWideAndInstanceSlots() {
        assertEquals(
            "p1",
            LocketPolicyKernel.resolveFirstBooleanParamRegister(
                isStatic = false,
                parameterTypes = listOf("Z"),
            ),
        )
        assertEquals(
            "p0",
            LocketPolicyKernel.resolveFirstBooleanParamRegister(
                isStatic = true,
                parameterTypes = listOf("Z", "I"),
            ),
        )
        // Instance method: p0=this, p1..p2=J, p3..p4=D, p5=String, p6=Z
        assertEquals(
            "p6",
            LocketPolicyKernel.resolveFirstBooleanParamRegister(
                isStatic = false,
                parameterTypes = listOf("J", "D", "Ljava/lang/String;", "Z"),
            ),
        )
        assertNull(
            LocketPolicyKernel.resolveFirstBooleanParamRegister(
                isStatic = false,
                parameterTypes = listOf("I", "Ljava/lang/String;"),
            ),
        )
    }
}
