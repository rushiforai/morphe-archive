package com.turboready.obd

import com.turboready.core.ElmParser
import com.turboready.core.Formula
import com.turboready.core.Pids
import com.turboready.data.AppSettings
import com.turboready.data.DiagLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.IOException

class ElmTimeoutException(cmd: String, partial: String) :
    IOException("Timeout on '$cmd' (received: '${DiagLog.visible(partial)}')")

/** Klient ELM327: posielanie príkazov, čakanie na prompt '>', inicializácia, čítanie PID. */
class Elm327(private val t: ObdTransport) {

    sealed class Q {
        class Data(val bytes: IntArray) : Q()
        data class Fail(val err: ElmParser.Err, val raw: String) : Q()
    }

    data class CustomResult(val value: Double?, val raw: String, val error: String?)

    var banner = ""
        private set
    var fastResponses = false
        private set

    private val io = Mutex()
    private val tx = Mutex()

    /** Skupina príkazov, ktorú nič iné nesmie prerušiť (napr. ATSH ... request ... ATSH7DF). */
    suspend fun <T> transaction(block: suspend Elm327.() -> T): T = tx.withLock { block() }

    suspend fun send(cmd: String, timeoutMs: Long = 1500, log: Boolean = true): String = io.withLock {
        withContext(Dispatchers.IO) {
            val stale = t.readAvailable()
            if (stale.isNotBlank() && log) DiagLog.i("ELM", "discarded stale data: ${DiagLog.visible(stale)}")
            val start = System.nanoTime()
            t.write("$cmd\r".toByteArray(Charsets.US_ASCII))
            val sb = StringBuilder()
            while (true) {
                val chunk = t.readAvailable()
                if (chunk.isNotEmpty()) {
                    sb.append(chunk)
                    if (chunk.indexOf('>') >= 0) break
                } else {
                    val el = (System.nanoTime() - start) / 1_000_000
                    if (el > timeoutMs) {
                        DiagLog.raw(cmd, "$sb ⟂TIMEOUT", el)
                        // prerušenie rozbehnutého príkazu, zahodenie zvyšku
                        runCatching { t.write("\r".toByteArray()) }
                        delay(300)
                        runCatching { t.readAvailable() }
                        throw ElmTimeoutException(cmd, sb.toString())
                    }
                    delay(5)
                }
            }
            val ms = (System.nanoTime() - start) / 1_000_000
            val resp = sb.substring(0, sb.lastIndexOf(">"))
            if (log) DiagLog.raw(cmd, resp, ms)
            resp
        }
    }

    private suspend fun okOnce(cmd: String, timeoutMs: Long = 1500, log: Boolean = true): Boolean =
        runCatching { send(cmd, timeoutMs, log) }.getOrDefault("").uppercase().contains("OK")

    private suspend fun expectOk(cmd: String) {
        repeat(3) { if (okOnce(cmd, 2000)) return }
        throw IOException("ELM did not answer OK to $cmd")
    }

    suspend fun initialize(protocol: String) {
        runCatching { send("", 800) } // wake-up: some clones ignore the first command
        var z = ""
        for (i in 0 until 2) {
            z = runCatching { send("ATZ", 5000) }.getOrDefault("")
            if (z.isNotBlank()) break
        }
        if (z.isBlank()) throw IOException("Adapter does not answer ATZ")
        val lines = ElmParser.cleanLines(z, "ATZ")
        banner = lines.firstOrNull { it.contains("ELM") } ?: lines.lastOrNull().orEmpty()
        delay(200)
        for (c in listOf("ATE0", "ATL0", "ATS0", "ATH0")) expectOk(c)
        okOnce("ATAT1") // adaptive timing – optional
        expectOk("ATSP${protocol.trim().uppercase().ifEmpty { "6" }}")
        val ver = runCatching { send("ATI", 1500) }.getOrDefault("")
        ElmParser.cleanLines(ver, "ATI").firstOrNull()?.let { if (it.contains("ELM")) banner = it }
        DiagLog.i("ELM", "Initialised: $banner, protocol ATSP$protocol")
    }

    /** Ak adaptér podporuje "010C1" (očakávaj 1 odpoveď), odpovede sú výrazne rýchlejšie. */
    suspend fun detectFastMode() {
        fastResponses = false
        val r = runCatching { send("01001", 3000) }.getOrNull() ?: return
        val p = ElmParser.parse(r, "01001")
        fastResponses = p is ElmParser.Parsed.Ok && ElmParser.extractAfter(p.hex, "4100") != null
    }

    suspend fun queryPid(pid: Int, timeoutMs: Long = 1000, verbose: Boolean = false): Q {
        val base = "01%02X".format(pid)
        val cmd = if (fastResponses) base + "1" else base
        val raw = try {
            send(cmd, timeoutMs, verbose)
        } catch (e: ElmTimeoutException) {
            return Q.Fail(ElmParser.Err.TIMEOUT, "")
        }
        return when (val p = ElmParser.parse(raw, cmd)) {
            is ElmParser.Parsed.Ok -> {
                val b = ElmParser.extractAfter(p.hex, "41%02X".format(pid))
                if (b != null && b.size >= Pids.bytesNeeded(pid)) Q.Data(b)
                else Q.Fail(ElmParser.Err.BAD_FORMAT, raw).also {
                    if (!verbose) DiagLog.i("OBD", "$cmd → unreadable '${DiagLog.visible(raw)}'")
                }
            }
            is ElmParser.Parsed.Fail -> Q.Fail(p.err, raw).also {
                if (!verbose) DiagLog.i("OBD", "$cmd → ${p.err.name} '${DiagLog.visible(raw)}'")
            }
        }
    }

    suspend fun supportedPids(): Set<Int> {
        val set = mutableSetOf<Int>()
        var base = 0
        while (base <= 0x40) {
            val r = queryPid(base, 3000, verbose = true)
            if (r !is Q.Data) break
            set += ElmParser.parseSupportedBitmap(base, r.bytes)
            if ((base + 0x20) !in set) break
            base += 0x20
        }
        return set
    }

    private fun cleanHex(s: String) = s.replace(" ", "").uppercase()

    /** Vlastný príkaz pre teplotu oleja (hlavička / CEA / CRA / request / vzorec). */
    suspend fun readCustom(s: AppSettings, verbose: Boolean = true): CustomResult {
        val formula = Formula.tryParse(s.customFormula).getOrElse {
            return CustomResult(null, "", "Formula: ${it.message}")
        }
        val req = cleanHex(s.customRequest)
        if (req.length < 2 || req.length % 2 != 0 || !req.all { it in '0'..'9' || it in 'A'..'F' }) {
            return CustomResult(null, "", "Invalid request '${s.customRequest}' (hex, even length)")
        }
        val hdr = cleanHex(s.customHeader)
        val cea = cleanHex(s.customCea)
        val cra = cleanHex(s.customCra)
        var raw = ""
        try {
            if (hdr.isNotEmpty() && !okOnce("ATSH$hdr", 1500, verbose)) return CustomResult(null, "", "Adapter rejected ATSH$hdr")
            if (cea.isNotEmpty() && !okOnce("ATCEA$cea", 1500, verbose)) return CustomResult(null, "", "Adapter does not support ATCEA (needs genuine ELM327 v1.4b+/v2.x or OBDLink)")
            if (cra.isNotEmpty() && !okOnce("ATCRA$cra", 1500, verbose)) return CustomResult(null, "", "Adapter rejected ATCRA$cra")
            raw = try {
                send(req, 2500, verbose)
            } catch (e: ElmTimeoutException) {
                return CustomResult(null, "", "Timeout")
            }
        } finally {
            withContext(NonCancellable) {
                if (hdr.isNotEmpty()) okOnce("ATSH7DF", 1500, verbose)
                if (cea.isNotEmpty()) okOnce("ATCEA", 1500, verbose)
                if (cra.isNotEmpty()) okOnce("ATCRA", 1500, verbose)
            }
        }
        val prefix = cleanHex(s.customRespPrefix).ifEmpty { ElmParser.responsePrefix(req) }
        return when (val p = ElmParser.parse(raw, req)) {
            is ElmParser.Parsed.Fail -> CustomResult(null, raw, p.err.text)
            is ElmParser.Parsed.Ok -> {
                val bytes = ElmParser.extractAfter(p.hex, prefix)
                if (bytes == null) {
                    val nrc = ElmParser.negativeResponseCode(p.hex, req)
                    val msg = if (nrc != null) "ECU rejected request: 7F NRC 0x%02X".format(nrc)
                    else "Response does not contain expected start $prefix"
                    CustomResult(null, raw, msg)
                } else {
                    runCatching { formula.eval(bytes) }.fold(
                        onSuccess = { v ->
                            if (v < -40 || v > 200) CustomResult(null, raw, "Value %.1f outside −40..200 °C – wrong formula/byte?".format(v))
                            else CustomResult(v, raw, null)
                        },
                        onFailure = { CustomResult(null, raw, "Calculation: ${it.message}") },
                    )
                }
            }
        }
    }
}
