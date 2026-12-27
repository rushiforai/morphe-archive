package com.turboready.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FormulaTest {
    private fun ev(f: String, vararg b: Int) = Formula.parse(f).eval(b)

    @Test fun simple() = assertEquals(52.0, ev("A-40", 92), 1e-9)
    @Test fun precedence() = assertEquals(1726.0, ev("(A*256+B)/4", 0x1A, 0xF8), 1e-9)
    @Test fun lowercaseAndComma() = assertEquals(21.0, ev("b*0,75-48", 0, 92), 1e-9)
    @Test fun unaryMinus() = assertEquals(-5.0, ev("-A+5", 10), 1e-9)
    @Test fun requiredBytes() = assertEquals(3, Formula.parse("A+C").requiredBytes)
    @Test fun badFormula() {
        assertTrue(Formula.tryParse("A+").isFailure)
        assertTrue(Formula.tryParse("AB").isFailure)
        assertTrue(Formula.tryParse("(A").isFailure)
        assertTrue(Formula.tryParse("X-40").isFailure)
        assertTrue(Formula.tryParse("").isFailure)
    }
    @Test(expected = IllegalArgumentException::class) fun missingBytes() { ev("A+B", 1) }
}
