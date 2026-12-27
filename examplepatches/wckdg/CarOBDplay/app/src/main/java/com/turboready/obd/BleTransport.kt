package com.turboready.obd

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.os.Build
import com.turboready.data.DiagLog
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeout
import java.io.IOException
import java.util.UUID

/**
 * BLE ELM327 (Vgate iCar Pro BLE, OBDLink CX, klony s FFE0/FFF0 ...).
 * Automaticky nájde charakteristiku s NOTIFY a s WRITE.
 */
@SuppressLint("MissingPermission")
class BleTransport(
    private val ctx: Context,
    private val adapter: BluetoothAdapter,
    private val address: String,
) : ObdTransport {

    private val cccd = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")
    private val ignoredServices = setOf("00001800", "00001801", "0000180a", "0000180f")
    private val rx = StringBuffer()
    private var gatt: BluetoothGatt? = null
    private var writeChar: BluetoothGattCharacteristic? = null
    @Volatile private var connected = false
    private val ready = CompletableDeferred<Unit>()
    override var describe = "BLE $address"
        private set

    private val cb = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(g: BluetoothGatt, status: Int, newState: Int) {
            if (newState == BluetoothProfile.STATE_CONNECTED && status == BluetoothGatt.GATT_SUCCESS) {
                g.discoverServices()
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED || status != BluetoothGatt.GATT_SUCCESS) {
                connected = false
                if (!ready.isCompleted) ready.completeExceptionally(IOException("BLE disconnected (status $status)"))
            }
        }

        override fun onServicesDiscovered(g: BluetoothGatt, status: Int) {
            if (status != BluetoothGatt.GATT_SUCCESS) {
                ready.completeExceptionally(IOException("BLE services not found ($status)")); return
            }
            val (notifyC, writeC) = pickSerial(g.services)
            if (notifyC == null || writeC == null) {
                ready.completeExceptionally(IOException("BLE: no NOTIFY/WRITE characteristic found")); return
            }
            writeChar = writeC
            describe = "BLE $address svc=${notifyC.service.uuid.toString().take(8)} rx=${notifyC.uuid.toString().take(8)} tx=${writeC.uuid.toString().take(8)}"
            g.setCharacteristicNotification(notifyC, true)
            val d = notifyC.getDescriptor(cccd)
            if (d == null) { connected = true; ready.complete(Unit); return }
            val value = if (notifyC.properties and BluetoothGattCharacteristic.PROPERTY_NOTIFY != 0)
                BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE else BluetoothGattDescriptor.ENABLE_INDICATION_VALUE
            if (Build.VERSION.SDK_INT >= 33) {
                g.writeDescriptor(d, value)
            } else {
                @Suppress("DEPRECATION")
                d.value = value
                @Suppress("DEPRECATION")
                g.writeDescriptor(d)
            }
        }

        override fun onDescriptorWrite(g: BluetoothGatt, d: BluetoothGattDescriptor, status: Int) {
            connected = true
            if (!ready.isCompleted) ready.complete(Unit)
        }

        override fun onCharacteristicChanged(g: BluetoothGatt, c: BluetoothGattCharacteristic, value: ByteArray) {
            rx.append(String(value, Charsets.ISO_8859_1))
        }

        @Deprecated("API < 33")
        override fun onCharacteristicChanged(g: BluetoothGatt, c: BluetoothGattCharacteristic) {
            if (Build.VERSION.SDK_INT < 33) {
                @Suppress("DEPRECATION")
                c.value?.let { rx.append(String(it, Charsets.ISO_8859_1)) }
            }
        }
    }

    /**
     * Finds the "serial port" of the adapter: one NOTIFY/INDICATE characteristic for answers and one WRITE one
     * for commands. Known layouts are preferred (Vgate iCar Pro BLE: FFE0/FFE1, many clones and STN/OBDLink
     * style: FFF0/FFF1+FFF2, 18F0/2AF0+2AF1, Vgate vLinker E7810A71…); otherwise any vendor service that has both.
     * Standard services (GAP, GATT, device info, battery) are skipped.
     */
    private fun pickSerial(services: List<android.bluetooth.BluetoothGattService>): Pair<BluetoothGattCharacteristic?, BluetoothGattCharacteristic?> {
        fun isN(c: BluetoothGattCharacteristic) =
            c.properties and (BluetoothGattCharacteristic.PROPERTY_NOTIFY or BluetoothGattCharacteristic.PROPERTY_INDICATE) != 0
        fun isW(c: BluetoothGattCharacteristic) =
            c.properties and (BluetoothGattCharacteristic.PROPERTY_WRITE or BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE) != 0
        val usable = services.filter { it.uuid.toString().take(8) !in ignoredServices }
        val ranked = usable.sortedBy { svc ->
            val i = preferredServices.indexOf(svc.uuid.toString().take(8).lowercase())
            if (i < 0) preferredServices.size else i
        }
        for (svc in ranked) {
            val both = svc.characteristics.firstOrNull { isN(it) && isW(it) }
            if (both != null) return both to both
            val n = svc.characteristics.firstOrNull(::isN)
            val w = svc.characteristics.firstOrNull(::isW)
            if (n != null && w != null) return n to w
        }
        // last resort: notify and write found in different services
        return usable.flatMap { it.characteristics }.firstOrNull(::isN) to usable.flatMap { it.characteristics }.firstOrNull(::isW)
    }

    private val preferredServices = listOf("0000ffe0", "0000fff0", "000018f0", "e7810a71")

    override suspend fun connect() {
        val device = adapter.getRemoteDevice(address)
        // No cancelDiscovery() here: it is not needed for BLE and must not disturb other Bluetooth users (ZLink).
        gatt = device.connectGatt(ctx, false, cb, BluetoothDevice.TRANSPORT_LE)
        try {
            withTimeout(15_000) { ready.await() }
        } catch (e: Throwable) {
            close()
            throw IOException("BLE connection failed: ${e.message}", e)
        }
        DiagLog.i("BLE", describe)
    }

    override fun write(data: ByteArray) {
        val g = gatt ?: throw IOException("Not connected")
        val c = writeChar ?: throw IOException("Not connected")
        if (!connected) throw IOException("BLE disconnected")
        val type = if (c.properties and BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE != 0)
            BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE else BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
        data.toList().chunked(20).forEach { chunk ->
            val bytes = chunk.toByteArray()
            var ok = false
            repeat(20) {
                ok = if (Build.VERSION.SDK_INT >= 33) {
                    g.writeCharacteristic(c, bytes, type) == BluetoothGatt.GATT_SUCCESS
                } else {
                    @Suppress("DEPRECATION")
                    c.writeType = type
                    @Suppress("DEPRECATION")
                    c.value = bytes
                    @Suppress("DEPRECATION")
                    g.writeCharacteristic(c)
                }
                if (ok) return@forEach
                Thread.sleep(10) // previous write still in progress
            }
            if (!ok) throw IOException("BLE write failed")
        }
    }

    override fun readAvailable(): String {
        if (!connected) throw IOException("BLE disconnected")
        synchronized(rx) {
            if (rx.isEmpty()) return ""
            val s = rx.toString()
            rx.setLength(0)
            return s
        }
    }

    override fun close() {
        connected = false
        runCatching { gatt?.disconnect() }
        runCatching { gatt?.close() }
        gatt = null
    }
}
