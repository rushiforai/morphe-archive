package com.turboready.core

/** Robustné parsovanie odpovedí ELM327 (echo, SEARCHING..., multi-frame "0:", chybové hlášky). */
object ElmParser {

    enum class Err(val text: String) {
        NO_DATA("NO DATA – ECU silent / PID not supported"),
        UNABLE_TO_CONNECT("UNABLE TO CONNECT – ignition off?"),
        BUS("bus error"),
        CAN("CAN ERROR"),
        UNKNOWN_CMD("adapter does not know the command (?)"),
        STOPPED("STOPPED – interrupted"),
        BUFFER_FULL("BUFFER FULL"),
        EMPTY("empty response"),
        BAD_FORMAT("unreadable response"),
        NEGATIVE("ECU rejected request (7F)"),
        TIMEOUT("timeout"),
    }

    sealed class Parsed {
        data class Ok(val hex: String) : Parsed()
        data class Fail(val err: Err) : Parsed()
    }

    private val ERRORS = listOf(
        "UNABLE TO CONNECT" to Err.UNABLE_TO_CONNECT,
        "NO DATA" to Err.NO_DATA,
        "CAN ERROR" to Err.CAN,
        "BUS ERROR" to Err.BUS,
        "BUS BUSY" to Err.BUS,
        "FB ERROR" to Err.BUS,
        "DATA ERROR" to Err.BUS,
        "BUFFER FULL" to Err.BUFFER_FULL,
        "STOPPED" to Err.STOPPED,
        "LV RESET" to Err.BUS,
        "ACT ALERT" to Err.BUS,
        "ERROR" to Err.BUS,
    )

    private val FRAME_INDEX = Regex("^[0-9A-F]{1,2}:")

    private fun isHex(s: String) = s.isNotEmpty() && s.all { it in '0'..'9' || it in 'A'..'F' }

    fun cleanLines(raw: String, sent: String? = null): List<String> {
        val sentNorm = sent?.replace(" ", "")?.uppercase()
        return raw.replace(">", "")
            .split('\r', '\n')
            .map { it.trim().uppercase() }
            .map { it.removePrefix("SEARCHING...").trim() }
            .filter { it.isNotEmpty() }
            .filterNot { sentNorm != null && sentNorm.isNotEmpty() && it.replace(" ", "") == sentNorm }
    }

    fun parse(raw: String, sent: String? = null): Parsed {
        val lines = cleanLines(raw, sent)
        if (lines.isEmpty()) return Parsed.Fail(Err.EMPTY)
        val hex = StringBuilder()
        var err: Err? = null
        for (line in lines) {
            if (line.startsWith("BUS INIT") && line.endsWith("OK")) continue
            val compact = line.replace(" ", "").replace(FRAME_INDEX, "")
            if (isHex(compact)) {
                // nepárna dĺžka = riadok s dĺžkou ISO-TP správy ("014"), preskoč
                if (compact.length % 2 == 0) hex.append(compact)
            } else if (line == "?") {
                err = err ?: Err.UNKNOWN_CMD
            } else {
                val e = ERRORS.firstOrNull { line.contains(it.first) }?.second
                if (e != null) err = err ?: e
            }
        }
        if (hex.isNotEmpty()) return Parsed.Ok(hex.toString())
        return Parsed.Fail(err ?: Err.BAD_FORMAT)
    }

    /** "22F40C" -> "62F40C", "015C" -> "415C". */
    fun responsePrefix(request: String): String {
        val r = request.replace(" ", "").uppercase()
        require(r.length >= 2 && isHex(r)) { "Invalid request '$request'" }
        val sid = r.substring(0, 2).toInt(16)
        return "%02X".format((sid + 0x40) and 0xFF) + r.substring(2)
    }

    /** Index prvého výskytu [prefix] na párnej pozícii (hranica bajtu), alebo -1. */
    fun findAligned(hex: String, prefix: String): Int {
        var idx = hex.indexOf(prefix)
        while (idx >= 0 && idx % 2 != 0) idx = hex.indexOf(prefix, idx + 1)
        return idx
    }

    /** Dátové bajty za pozitívnou odpoveďou (napr. za "410C"). */
    fun extractAfter(hex: String, prefix: String): IntArray? {
        val p = prefix.replace(" ", "").uppercase()
        if (p.isEmpty()) return null
        val idx = if (p.length % 2 == 0) findAligned(hex, p) else hex.indexOf(p)
        if (idx < 0) return null
        val data = hex.substring(idx + p.length)
        return IntArray(data.length / 2) { data.substring(it * 2, it * 2 + 2).toInt(16) }
    }

    /** Negatívna odpoveď UDS/KWP: 7F <SID> <NRC>. Vráti NRC alebo null. */
    fun negativeResponseCode(hex: String, request: String): Int? {
        val r = request.replace(" ", "").uppercase()
        if (r.length < 2) return null
        val idx = findAligned(hex, "7F" + r.substring(0, 2))
        if (idx < 0 || hex.length < idx + 6) return null
        return hex.substring(idx + 4, idx + 6).toInt(16)
    }

    /** Bitmapa podporovaných PID (odpoveď na 0100 / 0120 / 0140). */
    fun parseSupportedBitmap(base: Int, bytes: IntArray): Set<Int> {
        val out = mutableSetOf<Int>()
        if (bytes.size < 4) return out
        for (i in 0 until 32) {
            if ((bytes[i / 8] shr (7 - i % 8)) and 1 == 1) out += base + i + 1
        }
        return out
    }
}

/** Štandardné PID módu 01 a ich prepočty. */
object Pids {
    const val SUPPORTED_00 = 0x00
    const val LOAD = 0x04
    const val COOLANT = 0x05
    const val RPM = 0x0C
    const val SPEED = 0x0D
    const val OIL = 0x5C
    /** Intake manifold absolute pressure, kPa (1 byte, so at most 255 kPa ≈ 1.5 bar boost at sea level). */
    const val MAP = 0x0B
    /** Barometric (outside air) pressure, kPa. Boost = MAP − baro. */
    const val BARO = 0x33

    fun bytesNeeded(pid: Int) = when (pid) {
        RPM -> 2
        0x00, 0x20, 0x40, 0x60 -> 4
        else -> 1
    }

    fun temp(b: IntArray) = b[0] - 40.0
    fun rpm(b: IntArray) = (b[0] * 256 + b[1]) / 4
    fun speed(b: IntArray) = b[0]
    fun load(b: IntArray) = Math.round(b[0] * 100.0 / 255.0).toInt()
    fun kpa(b: IntArray) = b[0]
}
