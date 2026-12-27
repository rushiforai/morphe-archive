package com.turboready.obd

import com.turboready.core.Pids
import com.turboready.data.AppSettings
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Simulovaný ELM327 + BMW DDE: echo do ATE0, CAN multi-ECU, vlastné ID len s hlavičkou 6F1. */
class FakeElm(private val supportsCea: Boolean = true, private val supportsFast: Boolean = true) : ObdTransport {
    override val describe = "fake"
    private val out = StringBuilder()
    private var echo = true
    var header = "7DF"
    var cea = ""
    val sent = mutableListOf<String>()
    override suspend fun connect() {}
    override fun close() {}

    override fun readAvailable(): String = synchronized(out) { out.toString().also { out.setLength(0) } }

    override fun write(data: ByteArray) {
        val cmd = String(data).trim().uppercase()
        sent += cmd
        val resp = respond(cmd)
        synchronized(out) {
            if (echo) out.append(cmd).append('\r')
            out.append(resp).append("\r\r>")
        }
    }

    private fun respond(c: String): String = when {
        c == "" -> "?"
        c == "ATZ" -> { echo = true; "\rELM327 v1.5" }
        c == "ATE0" -> { echo = false; "OK" }
        c == "ATI" -> "ELM327 v1.5"
        c.startsWith("ATSH") -> { header = c.removePrefix("ATSH"); "OK" }
        c.startsWith("ATCEA") -> if (supportsCea) { cea = c.removePrefix("ATCEA"); "OK" } else "?"
        c.startsWith("AT") -> "OK"
        header != "7DF" && c.startsWith("01") -> "NO DATA"
        c == "01001" && !supportsFast -> "?"
        c.startsWith("0100") -> "SEARCHING...\r410018180001"
        c.startsWith("0120") -> "412000000001"
        c.startsWith("0140") -> "414000000000"
        c.startsWith("010C") -> "410C1AF8\r410C1AF8"
        c.startsWith("010D") -> "410D00"
        c.startsWith("0104") -> "410480"
        c.startsWith("0105") -> "41057B"
        c == "22F40C" -> if (header == "6F1" && cea == "12") "62F40C7D" else "NO DATA"
        c == "22DEAD" -> "7F2231"
        else -> "NO DATA"
    }
}

class Elm327Test {
    @Test fun initAndPoll() = runBlocking {
        val t = FakeElm()
        val e = Elm327(t)
        e.initialize("6")
        assertTrue(e.banner.contains("ELM327"))
        assertTrue(t.sent.containsAll(listOf("ATZ", "ATE0", "ATL0", "ATS0", "ATH0", "ATSP6")))
        e.detectFastMode()
        assertTrue(e.fastResponses)
        val sup = e.supportedPids()
        assertTrue(Pids.COOLANT in sup && Pids.RPM in sup)
        assertFalse(Pids.OIL in sup) // 5C nepodporovaný -> fallback na 05
        val rpm = e.queryPid(Pids.RPM) as Elm327.Q.Data
        assertEquals(1726, Pids.rpm(rpm.bytes))
        assertEquals(83.0, Pids.temp((e.queryPid(Pids.COOLANT) as Elm327.Q.Data).bytes), 0.0)
        assertEquals(50, Pids.load((e.queryPid(Pids.LOAD) as Elm327.Q.Data).bytes))
    }

    @Test fun customPidSwitchesHeaderAndRestores() = runBlocking {
        val t = FakeElm()
        val e = Elm327(t)
        e.initialize("6")
        val s = AppSettings(customHeader = "6F1", customCea = "12", customCra = "612", customRequest = "22 F4 0C", customFormula = "A-40")
        val r = e.readCustom(s)
        assertEquals(85.0, r.value!!, 0.0)
        assertEquals("7DF", t.header) // obnovené
        assertEquals("", t.cea)
        assertTrue(e.queryPid(Pids.RPM) is Elm327.Q.Data) // polling po custom funguje
    }

    @Test fun customPidErrors() = runBlocking {
        val e = Elm327(FakeElm(supportsCea = false))
        e.initialize("6")
        val noCea = e.readCustom(AppSettings(customHeader = "6F1", customCea = "12", customRequest = "22F40C"))
        assertNull(noCea.value); assertTrue(noCea.error!!.contains("ATCEA"))
        val neg = e.readCustom(AppSettings(customRequest = "22DEAD"))
        assertTrue(neg.error!!.contains("NRC 0x31"))
        val bad = e.readCustom(AppSettings(customRequest = "22F40C", customFormula = "A+"))
        assertTrue(bad.error!!.startsWith("Formula"))
    }

    @Test fun slowCloneWithoutFastMode() = runBlocking {
        val e = Elm327(FakeElm(supportsFast = false))
        e.initialize("6")
        e.detectFastMode()
        assertFalse(e.fastResponses)
        assertTrue(e.queryPid(Pids.SPEED) is Elm327.Q.Data)
    }
}
