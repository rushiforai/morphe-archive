package com.turboready.engine

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import com.turboready.core.ConnStatus
import com.turboready.core.CooldownLogic
import com.turboready.core.CooldownState
import com.turboready.core.DemoSimulator
import com.turboready.core.ElmParser
import com.turboready.core.EngineEvent
import com.turboready.core.LiveState
import com.turboready.core.Pids
import com.turboready.core.Snapshot
import com.turboready.core.TempLevel
import com.turboready.core.TempSource
import com.turboready.core.tempLevel
import com.turboready.data.ConnType
import com.turboready.data.DiagLog
import com.turboready.data.Prefs
import com.turboready.obd.BleTransport
import com.turboready.obd.ClassicTransport
import com.turboready.obd.Elm327
import com.turboready.obd.FallbackTransport
import com.turboready.obd.ObdTransport
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

/** Jadro: pripojenie, polling OBD / demo, logika teplôt a odpočtu. Žije v MonitorService. */
object TurboEngine {
    private const val TAG = "ENGINE"

    private val _state = MutableStateFlow(LiveState())
    val state: StateFlow<LiveState> = _state.asStateFlow()
    private val _events = MutableSharedFlow<EngineEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<EngineEvent> = _events

    private var scope: CoroutineScope? = null
    private lateinit var app: Context
    @Volatile private var elm: Elm327? = null
    private val cooldown = CooldownLogic()
    private val reconnectSignal = MutableStateFlow(0)

    /** Auto mode: which transport type worked last time for which address (in memory only). */
    private val autoBle = HashMap<String, Boolean>()

    @android.annotation.SuppressLint("MissingPermission")
    private fun makeTransport(app: Context, adapter: android.bluetooth.BluetoothAdapter, key: ConnKey): ObdTransport {
        val ble = { BleTransport(app, adapter, key.address) }
        val classic = { ClassicTransport(adapter, key.address) }
        return when (key.type) {
            ConnType.BLE -> ble()
            ConnType.CLASSIC -> classic()
            ConnType.AUTO -> {
                // LE-only device or a BLE adapter seen in a scan -> BLE; paired Classic/dual -> SPP. Unknown -> BLE first.
                val type = runCatching { adapter.getRemoteDevice(key.address).type }.getOrDefault(android.bluetooth.BluetoothDevice.DEVICE_TYPE_UNKNOWN)
                val bleFirst = autoBle[key.address] ?: (type != android.bluetooth.BluetoothDevice.DEVICE_TYPE_CLASSIC &&
                    type != android.bluetooth.BluetoothDevice.DEVICE_TYPE_DUAL)
                if (type == android.bluetooth.BluetoothDevice.DEVICE_TYPE_LE) ble()
                else if (bleFirst) FallbackTransport(ble, classic) { second -> autoBle[key.address] = !second }
                else FallbackTransport(classic, ble) { second -> autoBle[key.address] = second }
            }
        }
    }

    private data class ConnKey(val demo: Boolean, val type: ConnType, val address: String, val protocol: String)

    @Synchronized
    fun start(ctx: Context) {
        if (scope != null) return
        app = ctx.applicationContext
        val sc = CoroutineScope(SupervisorJob() + Dispatchers.Default +
            CoroutineExceptionHandler { _, e -> DiagLog.i("ERR", "Unhandled error: $e") })
        scope = sc
        synchronized(cooldown) { cooldown.reset() }
        sc.launch { mainLoop() }
        sc.launch { while (isActive) { delay(500); tickCooldown() } }
        DiagLog.i(TAG, "Service started")
    }

    @Synchronized
    fun stop() {
        scope?.cancel()
        scope = null
        elm = null
        _state.value = LiveState()
        DiagLog.i(TAG, "Service stopped")
    }

    fun reconnect() {
        reconnectSignal.value = reconnectSignal.value + 1
    }

    private suspend fun mainLoop() {
        combine(
            Prefs.flow.map { ConnKey(it.demoMode, it.connType, it.deviceAddress, it.protocol) }.distinctUntilChanged(),
            reconnectSignal,
        ) { k, _ -> k }.collectLatest { key ->
            clearData()
            if (key.demo) runDemo() else runObd(key)
        }
    }

    // ---------------------------------------------------------------- stav

    private fun setStatus(st: ConnStatus, text: String) {
        val old = _state.value
        if (old.status != st || old.statusText != text) {
            DiagLog.i("STATE", "$st – $text")
            _state.update { it.copy(status = st, statusText = text) }
        }
    }

    private fun clearData() {
        synchronized(cooldown) { cooldown.dataLost() }
        _state.update {
            it.copy(snapshot = Snapshot(), displayTemp = null, source = null, level = TempLevel.UNKNOWN,
                cooldown = CooldownState.Idle, boostPeakBar = null)
        }
    }

    private fun publish(snap: Snapshot) {
        val s = Prefs.current
        val now = SystemClock.elapsedRealtime()
        val cd: CooldownState
        val score: Double
        synchronized(cooldown) {
            cooldown.config = s.cooldownConfig()
            val before = cooldown.state
            cd = cooldown.update(now, snap.rpm, snap.speed, snap.load)
            score = cooldown.score(now)
            if (before is CooldownState.Running && cd is CooldownState.Done) _events.tryEmit(EngineEvent.CooldownFinished)
        }
        val useOil = !s.forceCoolant && snap.oilTemp != null
        val temp = if (useOil) snap.oilTemp else snap.coolantTemp
        val src = when {
            temp == null -> null
            useOil -> TempSource.OIL
            else -> TempSource.COOLANT
        }
        val level = when (src) {
            TempSource.OIL -> tempLevel(temp, s.oilColdBelow, s.oilReadyFrom)
            TempSource.COOLANT -> tempLevel(temp, s.coolColdBelow, s.coolReadyFrom)
            null -> TempLevel.UNKNOWN
        }
        val boost = snap.boostBar
        _state.update {
            val peak = listOfNotNull(it.boostPeakBar, boost).maxOrNull()
            it.copy(snapshot = snap, displayTemp = temp, source = src, level = level, cooldown = cd, loadScore = score, boostPeakBar = peak)
        }
    }

    private fun tickCooldown() {
        val now = SystemClock.elapsedRealtime()
        val cd = synchronized(cooldown) {
            val before = cooldown.state
            val s = cooldown.tick(now)
            if (before is CooldownState.Running && s is CooldownState.Done) _events.tryEmit(EngineEvent.CooldownFinished)
            s
        }
        if (_state.value.cooldown != cd) _state.update { it.copy(cooldown = cd) }
    }

    // ---------------------------------------------------------------- demo

    private suspend fun runDemo() {
        setStatus(ConnStatus.DEMO, "DEMO – simulated data")
        _state.update { it.copy(adapterInfo = "Simulator", oilInfo = "Oil: simulated") }
        val sim = DemoSimulator(SystemClock.elapsedRealtime())
        while (currentCoroutineContext().isActive) {
            publish(sim.sample(SystemClock.elapsedRealtime()))
            delay(250)
        }
    }

    // ---------------------------------------------------------------- OBD

    fun hasBtPermission(ctx: Context): Boolean =
        Build.VERSION.SDK_INT < 31 ||
            ctx.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED

    private fun btAdapter(): BluetoothAdapter? =
        (app.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter

    @SuppressLint("MissingPermission")
    private suspend fun runObd(key: ConnKey) {
        _state.update { it.copy(adapterInfo = "", oilInfo = "") }
        var backoff = 3000L
        while (currentCoroutineContext().isActive) {
            val adapter = btAdapter()
            val problem = when {
                key.address.isBlank() -> ConnStatus.NO_DEVICE to "Select your OBD adapter in settings (or enable DEMO)"
                !hasBtPermission(app) -> ConnStatus.NO_PERMISSION to "Bluetooth permission missing"
                adapter == null -> ConnStatus.BT_OFF to "This device has no Bluetooth"
                !adapter.isEnabled -> ConnStatus.BT_OFF to "Bluetooth is off"
                else -> null
            }
            if (problem != null) {
                setStatus(problem.first, problem.second)
                delay(3000)
                continue
            }
            val transport: ObdTransport = makeTransport(app, adapter!!, key)
            try {
                setStatus(ConnStatus.CONNECTING, "Connecting to ${Prefs.current.deviceName.ifBlank { key.address }}…")
                transport.connect()
                DiagLog.i("BT", "Connected: ${transport.describe}")
                val e = Elm327(transport)
                setStatus(ConnStatus.INIT, "Initialising ELM327…")
                e.initialize(key.protocol)
                elm = e
                _state.update { it.copy(adapterInfo = e.banner) }
                backoff = 3000L
                session(e)
            } catch (c: CancellationException) {
                throw c
            } catch (t: Throwable) {
                DiagLog.i("ERR", "Connection failed/lost: ${t.javaClass.simpleName}: ${t.message}")
                setStatus(ConnStatus.ERROR, "Disconnected: ${t.message ?: t.javaClass.simpleName}. Retrying in ${backoff / 1000} s")
            } finally {
                elm = null
                withContext(NonCancellable) { runCatching { transport.close() } }
                clearData()
            }
            delay(backoff)
            backoff = (backoff * 2).coerceAtMost(30_000L)
        }
    }

    private fun Elm327.Q.temp(): Double? = (this as? Elm327.Q.Data)?.let { Pids.temp(it.bytes) }

    private suspend fun session(e: Elm327) {
        outer@ while (true) {
            // 1) čakanie na ECU (zapaľovanie)
            var first = true
            var timeouts = 0
            while (true) {
                val r = e.transaction { queryPid(Pids.SUPPORTED_00, if (first) 8000 else 4000, verbose = true) }
                first = false
                if (r is Elm327.Q.Data) break
                val fail = r as Elm327.Q.Fail
                if (fail.err == ElmParser.Err.TIMEOUT) {
                    if (++timeouts >= 3) throw IOException("Adapter stopped responding")
                } else timeouts = 0
                setStatus(ConnStatus.WAITING_FOR_CAR, "Adapter OK – waiting for ignition (${fail.err.name})")
                clearData()
                delay(5000)
            }

            // 2) príprava
            e.transaction { detectFastMode() }
            val supported = e.transaction { supportedPids() }
            val has5C = Pids.OIL in supported
            val hasMap = Pids.MAP in supported
            val hasBaro = Pids.BARO in supported
            DiagLog.i(TAG, "Supported PIDs: ${supported.sorted().joinToString(" ") { "%02X".format(it) }} | 5C=${has5C} | boost=${hasMap}/${hasBaro} | fast mode=${e.fastResponses}")
            setStatus(ConnStatus.CONNECTED, "Connected to car")

            // 3) polling
            var cycle = 0
            var failStreak = 0
            var timeoutStreak = 0
            var oil: Double? = null
            var oilFrom: String? = null
            var cool: Double? = null
            var customFails = 0
            var customRetryAt = 0L
            var baro: Int? = null
            while (true) {
                val s = Prefs.current
                val v = s.verboseLog
                val t0 = SystemClock.elapsedRealtime()
                val qs = e.transaction {
                    listOfNotNull(
                        queryPid(Pids.RPM, 1000, v), queryPid(Pids.SPEED, 1000, v), queryPid(Pids.LOAD, 1000, v),
                        if (hasMap) queryPid(Pids.MAP, 1000, v) else null,
                    )
                }
                val map = qs.getOrNull(3)?.let { (it as? Elm327.Q.Data)?.let { d -> Pids.kpa(d.bytes) } }
                // Outside pressure barely changes: read it now and then.
                if (hasBaro && (baro == null || cycle % 120 == 0)) {
                    baro = (e.transaction { queryPid(Pids.BARO, 1000, v) } as? Elm327.Q.Data)?.let { Pids.kpa(it.bytes) } ?: baro
                }
                val rpm = (qs[0] as? Elm327.Q.Data)?.let { Pids.rpm(it.bytes) }
                val speed = (qs[1] as? Elm327.Q.Data)?.let { Pids.speed(it.bytes) }
                val load = (qs[2] as? Elm327.Q.Data)?.let { Pids.load(it.bytes) }
                val allTimeout = qs.take(3).all { it is Elm327.Q.Fail && it.err == ElmParser.Err.TIMEOUT }
                timeoutStreak = if (allTimeout) timeoutStreak + 1 else 0
                if (timeoutStreak >= 4) throw IOException("Adapter not responding (timeouts)")

                if (cycle % 4 == 0) {
                    cool = e.transaction { queryPid(Pids.COOLANT, 1000, v) }.temp() ?: cool
                    var newOil: Double? = null
                    var from: String? = null
                    var info: String
                    val customOn = s.customEnabled && s.customRequest.isNotBlank()
                    if (customOn && t0 >= customRetryAt) {
                        val r = e.transaction { readCustom(s, v) }
                        if (r.value != null) {
                            newOil = r.value; from = "custom PID"; customFails = 0
                        } else {
                            customFails++
                            DiagLog.i("CUSTOM", "Failed (${customFails}×): ${r.error} | raw='${DiagLog.visible(r.raw)}'")
                            if (customFails >= 3) customRetryAt = t0 + 30_000
                        }
                    }
                    if (newOil == null && has5C) {
                        newOil = e.transaction { queryPid(Pids.OIL, 1000, v) }.temp()
                        if (newOil != null) from = "PID 5C"
                    }
                    oil = newOil
                    oilFrom = from
                    info = when {
                        from != null -> "Oil: $from"
                        customOn -> "Oil: custom PID failing${if (has5C) "" else ", 5C unsupported"} → using coolant"
                        else -> "Oil: PID 5C not supported → using coolant (05)"
                    }
                    if (_state.value.oilInfo != info) _state.update { it.copy(oilInfo = info) }
                }

                val anyOk = rpm != null || speed != null || load != null
                failStreak = if (anyOk) 0 else failStreak + 1
                if (failStreak >= 4) {
                    DiagLog.i(TAG, "ECU stopped answering – engine off?")
                    clearData()
                    continue@outer
                }
                if (anyOk) publish(Snapshot(oil, cool, rpm, speed, load, oilFrom, t0, map, baro))
                cycle++
                val el = SystemClock.elapsedRealtime() - t0
                delay((s.pollMs - el).coerceAtLeast(20))
            }
        }
    }

    // ---------------------------------------------------------------- nástroje pre UI

    suspend fun terminal(cmd: String): String {
        val e = elm ?: return "Adapter not connected (${_state.value.statusText})"
        return try {
            val r = e.transaction { send(cmd.trim().uppercase(), 5000, true) }
            DiagLog.visible(r).ifBlank { "(empty)" }
        } catch (t: Throwable) {
            "Error: ${t.message}"
        }
    }

    suspend fun testCustom(): String {
        val e = elm ?: return "Adapter not connected (${_state.value.statusText})"
        return try {
            val r = e.transaction { readCustom(Prefs.current, true) }
            buildString {
                if (r.value != null) append("✓ Oil temperature: %.1f °C".format(r.value)) else append("✗ ${r.error}")
                append("\nRAW: ").append(DiagLog.visible(r.raw).ifBlank { "–" })
            }
        } catch (t: Throwable) {
            "Error: ${t.message}"
        }
    }
}
