package com.turboready.core

import com.turboready.core.ElmParser.Parsed
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ElmParserTest {
    @Test fun rpmNoSpaces() {
        val p = ElmParser.parse("410C1AF8\r\r>", "010C") as Parsed.Ok
        assertArrayEquals(intArrayOf(0x1A, 0xF8), ElmParser.extractAfter(p.hex, "410C"))
    }

    @Test fun withEchoSpacesAndSearching() {
        val p = ElmParser.parse("010C\rSEARCHING...\r41 0C 0F A0 \r\r>", "010C") as Parsed.Ok
        assertEquals(1000, Pids.rpm(ElmParser.extractAfter(p.hex, "410C")!!))
    }

    @Test fun noData() = assertEquals(Parsed.Fail(ElmParser.Err.NO_DATA), ElmParser.parse("NO DATA\r\r>", "015C"))
    @Test fun unable() = assertEquals(Parsed.Fail(ElmParser.Err.UNABLE_TO_CONNECT), ElmParser.parse("SEARCHING...\rUNABLE TO CONNECT\r>"))
    @Test fun unknown() = assertEquals(Parsed.Fail(ElmParser.Err.UNKNOWN_CMD), ElmParser.parse("?\r>", "ATCEA12"))

    @Test fun multiFrame() {
        val raw = "00B\r0:62F40C5A0102\r1:030405060708\r>"
        val p = ElmParser.parse(raw, "22F40C") as Parsed.Ok
        val b = ElmParser.extractAfter(p.hex, ElmParser.responsePrefix("22F40C"))!!
        assertEquals(0x5A, b[0]); assertEquals(0x01, b[1])
    }

    @Test fun alignedSearch() {
        // "41 0C" sa nesmie nájsť na nepárnej pozícii
        val hex = "0410C3410C0102" // "410C" na pozícii 1 (nepárna) sa preskočí, platné je na pozícii 6
        assertArrayEquals(intArrayOf(1, 2), ElmParser.extractAfter(hex, "410C"))
        assertNull(ElmParser.extractAfter("1410", "410C"))
    }

    @Test fun twoEcus() {
        val p = ElmParser.parse("410C0FA0\r410C0FA4\r>", "010C") as Parsed.Ok
        assertEquals(1000, Pids.rpm(ElmParser.extractAfter(p.hex, "410C")!!))
    }

    @Test fun prefix() {
        assertEquals("62F40C", ElmParser.responsePrefix("22 f4 0c"))
        assertEquals("415C", ElmParser.responsePrefix("015C"))
    }

    @Test fun negative() = assertEquals(0x31, ElmParser.negativeResponseCode("7F2231", "22F40C"))

    @Test fun bitmap() {
        // 0x5C je PID 28. bit od 0x41 -> bajt 3, bit 4 (0x10)
        val set = ElmParser.parseSupportedBitmap(0x40, intArrayOf(0, 0, 0, 0x10))
        assertEquals(setOf(0x5C), set)
        val s0 = ElmParser.parseSupportedBitmap(0x00, intArrayOf(0x18, 0x18, 0, 0x01))
        assertEquals(setOf(0x04, 0x05, 0x0C, 0x0D, 0x20), s0)
    }

    @Test fun load() = assertEquals(100, Pids.load(intArrayOf(255)))
}
