package com.turboready.obd

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothSocket
import com.turboready.data.DiagLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.withContext
import java.io.Closeable
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID

/** Spoločné rozhranie pre Bluetooth Classic (SPP) a BLE adaptéry. */
interface ObdTransport : Closeable {
    val describe: String
    suspend fun connect()
    fun write(data: ByteArray)
    /** Neblokujúce čítanie: vráti "" ak nič neprišlo. Pri odpojení hodí IOException. */
    fun readAvailable(): String
}

val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

@SuppressLint("MissingPermission")
class ClassicTransport(private val adapter: BluetoothAdapter, private val address: String) : ObdTransport {
    private var socket: BluetoothSocket? = null
    private var input: InputStream? = null
    private var output: OutputStream? = null
    override var describe = "SPP $address"
        private set

    override suspend fun connect() = withContext(Dispatchers.IO) {
        val device = adapter.getRemoteDevice(address)
        runCatching { adapter.cancelDiscovery() }
        val makers: List<Pair<String, () -> BluetoothSocket>> = listOf(
            "secure" to { device.createRfcommSocketToServiceRecord(SPP_UUID) },
            "insecure" to { device.createInsecureRfcommSocketToServiceRecord(SPP_UUID) },
            "channel1" to {
                device.javaClass.getMethod("createRfcommSocket", Int::class.javaPrimitiveType)
                    .invoke(device, 1) as BluetoothSocket
            },
        )
        var last: Throwable? = null
        for ((name, make) in makers) {
            val s = try { make() } catch (e: Throwable) { last = e; continue }
            try {
                connectWithTimeout(s, 12_000)
                socket = s
                input = s.inputStream
                output = s.outputStream
                describe = "SPP $address ($name)"
                return@withContext
            } catch (e: Throwable) {
                last = e
                DiagLog.i("BT", "SPP $name failed: ${e.message}")
                runCatching { s.close() }
                delay(300)
            }
        }
        throw IOException("Bluetooth connection failed: ${last?.message}", last)
    }

    private suspend fun connectWithTimeout(s: BluetoothSocket, ms: Long) = coroutineScope {
        val watchdog = launch { delay(ms); runCatching { s.close() } }
        try {
            runInterruptible(Dispatchers.IO) { s.connect() }
        } finally {
            watchdog.cancel()
        }
    }

    override fun write(data: ByteArray) {
        val o = output ?: throw IOException("Not connected")
        o.write(data)
        o.flush()
    }

    override fun readAvailable(): String {
        val i = input ?: throw IOException("Not connected")
        val n = i.available()
        if (n <= 0) return ""
        val buf = ByteArray(n)
        val r = i.read(buf)
        if (r < 0) throw IOException("Connection closed")
        return String(buf, 0, r, Charsets.ISO_8859_1)
    }

    override fun close() {
        runCatching { input?.close() }
        runCatching { output?.close() }
        runCatching { socket?.close() }
        socket = null; input = null; output = null
    }
}

/**
 * Auto mode: tries [first], and on a failed connect [second]. Remembers which one worked
 * ([preferSecond]) so later reconnects go straight to the right one.
 */
class FallbackTransport(
    private val first: () -> ObdTransport,
    private val second: () -> ObdTransport,
    private val onWorked: (secondWorked: Boolean) -> Unit,
) : ObdTransport {
    private var active: ObdTransport? = null
    override val describe: String get() = active?.describe ?: "auto"

    override suspend fun connect() {
        val a = first()
        try {
            a.connect(); active = a; onWorked(false); return
        } catch (e: IOException) {
            DiagLog.i("BT", "auto: ${a.describe} failed (${e.message}), trying the other type")
            runCatching { a.close() }
        }
        val b = second()
        b.connect()          // throws -> normal reconnect/backoff in the engine
        active = b
        onWorked(true)
    }

    override fun write(data: ByteArray) = (active ?: throw IOException("not connected")).write(data)
    override fun readAvailable(): String = (active ?: throw IOException("not connected")).readAvailable()
    override fun close() { active?.close(); active = null }
}
