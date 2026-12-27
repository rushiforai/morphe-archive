package com.turboready.ui

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.turboready.BuildConfigInfo
import com.turboready.core.ConnStatus
import com.turboready.core.CooldownState
import com.turboready.core.Formula
import com.turboready.core.LiveState
import com.turboready.core.TurboSubtitle
import com.turboready.core.TurboPayload
import com.turboready.core.from
import com.turboready.core.Lang
import com.turboready.core.Labels
import com.turboready.core.TempLevel
import com.turboready.core.TempSource
import com.turboready.data.AppSettings
import com.turboready.data.BubbleShape
import com.turboready.data.BadgeTheme
import com.turboready.data.LabelMode
import com.turboready.data.MAX_PILL_ITEMS
import com.turboready.data.PillItem
import com.turboready.data.ThemePreset
import com.turboready.R
import com.turboready.core.tempLevel
import com.turboready.overlay.BadgeModels
import com.turboready.overlay.BubbleView
import com.turboready.overlay.OverlayController
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.viewinterop.AndroidView
import com.turboready.data.ConnType
import com.turboready.data.DiagLog
import com.turboready.data.Prefs
import com.turboready.engine.TurboEngine
import com.turboready.service.Alerts
import com.turboready.service.MonitorService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private fun toast(ctx: Context, s: String) = Toast.makeText(ctx, s, Toast.LENGTH_SHORT).show()

private fun Context.safeStart(i: Intent, fallback: Intent? = null) {
    try {
        startActivity(i)
    } catch (e: ActivityNotFoundException) {
        if (fallback != null) runCatching { startActivity(fallback) } else toast(this, "This setting is not available on this device")
    } catch (e: SecurityException) {
        if (fallback != null) runCatching { startActivity(fallback) }
    }
}

private fun appDetails(ctx: Context) =
    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${ctx.packageName}"))

fun btPermissions(): Array<String> =
    if (Build.VERSION.SDK_INT >= 31) arrayOf(Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN)
    else arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)

private fun granted(ctx: Context, p: String) = ctx.checkSelfPermission(p) == PackageManager.PERMISSION_GRANTED

@Composable
fun SettingsScreen(resumeTick: Int, onBack: () -> Unit) {
    val s by Prefs.flow.collectAsStateWithLifecycle()
    val live by TurboEngine.state.collectAsStateWithLifecycle()
    val running by MonitorService.running.collectAsStateWithLifecycle()

    Column(
        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Header(onBack)
        PermissionsCard(resumeTick)
        ControlCard(s, running, live)
        AndroidAutoCard(s, live)
        AdapterCard(s, resumeTick)
        TempCard(s)
        TurboCard(s)
        AppearanceCard(s, live)
        BadgeCard(s, running)
        DashboardCard(s)
        CustomPidCard(s, live)
        TerminalCard(live)
        LogCard(s)
        AutostartCard(s)
        Text(
            "TURBOREADY ${BuildConfigInfo.VERSION}",
            style = MaterialTheme.typography.titleMedium, color = TR.Text3,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(vertical = 16.dp),
        )
    }
}

@Composable
private fun Header(onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)) {
        IconButton(onClick = onBack) {
            Icon(painterResource(R.drawable.ic_m_back), contentDescription = "Back", tint = TR.White)
        }
        Text("SETTINGS", style = MaterialTheme.typography.headlineSmall, fontSize = 18.sp, color = TR.White)
        Spacer(Modifier.weight(1f))
        Text("330xd · N57", style = MaterialTheme.typography.titleMedium, color = TR.Text3)
    }
}

// ------------------------------------------------------------------ permissions

@Composable
private fun PermissionsCard(tick: Int) {
    val ctx = LocalContext.current
    var refresh by remember { mutableIntStateOf(0) }
    val overlayOk = remember(tick, refresh) { Settings.canDrawOverlays(ctx) }
    val btOk = remember(tick, refresh) { btPermissions().all { granted(ctx, it) } }
    val notifOk = remember(tick, refresh) {
        Build.VERSION.SDK_INT < 33 || granted(ctx, Manifest.permission.POST_NOTIFICATIONS)
    }
    val batteryOk = remember(tick, refresh) {
        (ctx.getSystemService(Context.POWER_SERVICE) as PowerManager).isIgnoringBatteryOptimizations(ctx.packageName)
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { refresh++ }

    if (overlayOk && btOk && notifOk && batteryOk) return
    SectionCard("Permissions") {
        PermRow("Display over other apps", overlayOk, "Only for the optional floating badge") {
            ctx.safeStart(
                Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${ctx.packageName}")),
                appDetails(ctx),
            )
        }
        PermRow(
            if (Build.VERSION.SDK_INT >= 31) "Nearby devices (Bluetooth)" else "Location (BLE scan only)",
            btOk, null,
        ) { launcher.launch(btPermissions()) }
        if (Build.VERSION.SDK_INT >= 33) {
            PermRow("Notifications", notifOk, "Persistent service notification") {
                launcher.launch(arrayOf(Manifest.permission.POST_NOTIFICATIONS))
            }
        }
        PermRow("Unrestricted battery", batteryOk, "Keeps the service alive") { requestBattery(ctx) }
    }
}

@SuppressLint("BatteryLife")
private fun requestBattery(ctx: Context) {
    ctx.safeStart(
        Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:${ctx.packageName}")),
        Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS),
    )
}

@Composable
private fun PermRow(label: String, ok: Boolean, desc: String?, onFix: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(8.dp).background(if (ok) TR.White else TR.Red, CircleShape),
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            if (desc != null) Hint(desc)
        }
        if (!ok) PrimaryButton("Allow", onClick = onFix)
    }
}

// ------------------------------------------------------------------ control

@Composable
private fun ControlCard(s: AppSettings, running: Boolean, live: LiveState) {
    val ctx = LocalContext.current
    SectionCard("Service") {
        Hint(if (running) live.statusText + (if (live.adapterInfo.isNotBlank()) " · ${live.adapterInfo}" else "") else "Service stopped")
        SwitchRow("Running", running, "Reads the car in the background and shares the data") { on ->
            if (on) {
                if (s.overlayEnabled && !Settings.canDrawOverlays(ctx)) {
                    toast(ctx, "Allow 'Display over other apps' first")
                    return@SwitchRow
                }
                Prefs.update { it.copy(serviceEnabled = true) }
                MonitorService.start(ctx)
            } else {
                Prefs.update { it.copy(serviceEnabled = false) }
                MonitorService.stop(ctx)
            }
        }
        SwitchRow("Demo mode", s.demoMode, "Simulated drive: warm-up, hard run, stop, cooldown (4.5 min loop)") { on ->
            Prefs.update { it.copy(demoMode = on) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GhostButton("Reconnect", enabled = running) { TurboEngine.reconnect() }
            GhostButton("Test alert") { Alerts.play(ctx, Prefs.current) }
        }
    }
}

// ------------------------------------------------------------------ android auto

@Composable
private fun AndroidAutoCard(s: AppSettings, live: LiveState) {
    SectionCard("Android Auto · YT Music") {
        Hint("The patched YT Music reads the engine state from TurboReady and adds it to the song subtitle on the Android Auto media card. TurboReady itself never touches Android Auto.")
        SwitchRow("Share engine state", s.publishState, "Broadcast + content provider, protected by a TurboReady permission. Offline, nothing leaves the phone.") { v ->
            Prefs.update { it.copy(publishState = v) }
        }
        SubHeader("Status words")
        RadioRow("English · EASY / ALMOST / PUSH", s.lang == Lang.EN) { Prefs.update { it.copy(lang = Lang.EN, langChosen = true) } }
        RadioRow("Slovak · JEMNE / SKORO / ŠLIAP", s.lang == Lang.SK) { Prefs.update { it.copy(lang = Lang.SK, langChosen = true) } }
        SubHeader("Preview")
        val now = System.currentTimeMillis()
        val sample = if (live.displayTemp != null) live else live.copy(
            status = ConnStatus.DEMO, displayTemp = 85.0, source = TempSource.OIL,
            level = tempLevel(85.0, s.oilColdBelow, s.oilReadyFrom),
        )
        val p = TurboPayload.from(sample, s.theme.cold.toInt(), s.theme.warm.toInt(), s.theme.ready.toInt(), s.theme.cooldown.toInt(), s.lang, now)
        Column(
            Modifier.fillMaxWidth().background(Color(0xFF1B1C20), RoundedCornerShape(12.dp)).padding(14.dp),
        ) {
            Text("Song title", fontWeight = FontWeight.Medium)
            Text(TurboSubtitle.withArtist("Artist", p, now).toString(), color = TR.Text2)
        }
        Hint("Install TurboReady before the patched YT Music, so Android grants YT Music the permission. If you reinstall TurboReady, reinstall YT Music too.")
    }
}

// ------------------------------------------------------------------ adapter

@Composable
private fun AdapterCard(s: AppSettings, tick: Int) {
    var picker by remember { mutableStateOf(false) }
    SectionCard("OBD adapter · ELM327") {
        RadioRow("Auto (recommended) · BLE or Classic", s.connType == ConnType.AUTO) { Prefs.update { it.copy(connType = ConnType.AUTO) } }
        RadioRow("Bluetooth LE only (Vgate iCar Pro BLE, OBDLink CX)", s.connType == ConnType.BLE) { Prefs.update { it.copy(connType = ConnType.BLE) } }
        RadioRow("Bluetooth Classic only (SPP)", s.connType == ConnType.CLASSIC) { Prefs.update { it.copy(connType = ConnType.CLASSIC) } }
        Row(
            Modifier.fillMaxWidth().border(1.dp, TR.Line, RoundedCornerShape(12.dp)).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(if (s.deviceAddress.isBlank()) "No adapter selected" else s.deviceName.ifBlank { "(unnamed)" },
                    style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                if (s.deviceAddress.isNotBlank()) Hint(s.deviceAddress)
            }
            PrimaryButton("Select") { picker = true }
        }
        PrefTextField("Protocol (ATSP)", s.protocol, "6",
            supporting = "6 = ISO 15765-4 CAN 11-bit 500 kbit (BMW E9x D-CAN) · 0 = auto") { v ->
            Prefs.update { it.copy(protocol = v.trim().uppercase().take(2)) }
        }
        IntSlider("Poll interval", s.pollMs, 100..1000, 50, " ms") { v -> Prefs.update { it.copy(pollMs = v) } }
        CompanionLinkRow(s)
        Hint("BLE adapters need no pairing: Select scans for them. A Classic adapter must be paired in Android Bluetooth settings first (PIN 1234 or 0000). The service reconnects automatically after any change.")
    }
    if (picker) {
        if (s.connType == ConnType.CLASSIC) BondedDialog(tick) { picker = false } else BleScanDialog(withBonded = s.connType == ConnType.AUTO) { picker = false }
    }
}

private fun looksObd(n: String) = listOf("OBD", "ELM", "VGATE", "V-LINK", "VLINK", "ICAR", "KONNWEI", "VEEPEAK", "OBDLINK", "CAN")
    .any { n.uppercase().contains(it) }

@Composable
private fun DeviceRow(name: String, addr: String, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 10.dp)) {
        Text(name, fontWeight = if (looksObd(name)) FontWeight.Bold else FontWeight.Normal,
            color = if (looksObd(name)) TR.White else TR.Text2)
        Hint(addr)
    }
    HorizontalDivider(color = TR.Line)
}

@SuppressLint("MissingPermission")
@Composable
private fun BondedDialog(tick: Int, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val devices = remember(tick) {
        runCatching {
            val a = (ctx.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager).adapter
            a?.bondedDevices.orEmpty().map { (it.name ?: "(unnamed)") to it.address }
                .sortedByDescending { looksObd(it.first) }
        }.getOrElse { emptyList() }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TR.Card,
        title = { Text("Paired devices") },
        text = {
            Column(Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState())) {
                if (devices.isEmpty()) {
                    Text("No paired devices (or Bluetooth permission missing). Pair the adapter in Bluetooth settings.", color = TR.Text2)
                }
                devices.forEach { (name, addr) ->
                    DeviceRow(name, addr) {
                        Prefs.update { it.copy(deviceName = name, deviceAddress = addr, connType = if (it.connType == ConnType.AUTO) ConnType.AUTO else ConnType.CLASSIC) }
                        onDismiss()
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { ctx.safeStart(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) }) { Text("BLUETOOTH SETTINGS", color = TR.Red) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("CLOSE", color = TR.Text2) } },
    )
}

@SuppressLint("MissingPermission")
@Composable
private fun BleScanDialog(withBonded: Boolean = false, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val found = remember { mutableStateMapOf<String, String>() }
    if (withBonded) LaunchedEffect(Unit) {
        // Auto mode: show already paired (Classic) adapters together with BLE scan results
        runCatching {
            (ctx.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager).adapter?.bondedDevices.orEmpty()
                .filter { looksObd(it.name ?: "") }.forEach { found[it.address] = "${it.name} (paired)" }
        }
    }
    var error by remember { mutableStateOf<String?>(null) }
    DisposableEffect(Unit) {
        val scanner = runCatching {
            (ctx.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager).adapter?.bluetoothLeScanner
        }.getOrNull()
        val cb = object : ScanCallback() {
            override fun onScanResult(callbackType: Int, r: ScanResult) {
                val name = runCatching { r.device.name }.getOrNull() ?: r.scanRecord?.deviceName
                if (name != null || r.device.address !in found) found[r.device.address] = name ?: "(unnamed)"
            }

            override fun onScanFailed(errorCode: Int) {
                error = "Scan failed ($errorCode)"
            }
        }
        if (scanner == null) error = "Bluetooth is off or unavailable"
        else runCatching { scanner.startScan(cb) }.onFailure { error = "Permission missing: ${it.message}" }
        onDispose { runCatching { scanner?.stopScan(cb) } }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TR.Card,
        title = { Text(if (withBonded) "OBD adapters" else "Scanning for BLE adapters…") },
        text = {
            Column(Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState())) {
                error?.let { Text(it, color = TR.Red) }
                if (Build.VERSION.SDK_INT < 31) Hint("On Android 9–11, location (GPS) must be on and allowed for this app.")
                found.entries.sortedByDescending { looksObd(it.value) }.forEach { (addr, name) ->
                    DeviceRow(name, addr) {
                        Prefs.update { it.copy(deviceName = name.removeSuffix(" (paired)"), deviceAddress = addr, connType = if (it.connType == ConnType.AUTO) ConnType.AUTO else ConnType.BLE) }
                        onDismiss()
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("CLOSE", color = TR.Text2) } },
    )
}

// ------------------------------------------------------------------ temperatures

@Composable
private fun TempCard(s: AppSettings) {
    SectionCard("Warm-up thresholds") {
        SubHeader("Oil")
        IntSlider("${Labels.level(TempLevel.COLD, s.lang)} below", s.oilColdBelow, 30..100, 1, " °C") { v ->
            Prefs.update { it.copy(oilColdBelow = v, oilReadyFrom = maxOf(it.oilReadyFrom, v + 1)) }
        }
        IntSlider("${Labels.level(TempLevel.READY, s.lang)} from", s.oilReadyFrom, 40..120, 1, " °C") { v ->
            Prefs.update { it.copy(oilReadyFrom = v, oilColdBelow = minOf(it.oilColdBelow, v - 1)) }
        }
        SubHeader("Coolant · used when oil is unavailable")
        IntSlider("${Labels.level(TempLevel.COLD, s.lang)} below", s.coolColdBelow, 30..100, 1, " °C") { v ->
            Prefs.update { it.copy(coolColdBelow = v, coolReadyFrom = maxOf(it.coolReadyFrom, v + 1)) }
        }
        IntSlider("${Labels.level(TempLevel.READY, s.lang)} from", s.coolReadyFrom, 40..120, 1, " °C") { v ->
            Prefs.update { it.copy(coolReadyFrom = v, coolColdBelow = minOf(it.coolColdBelow, v - 1)) }
        }
        Hint("Coolant warms up much faster than oil, so it has its own, stricter thresholds. Between the two values the state is ${Labels.level(TempLevel.WARM, s.lang)}.")
        SwitchRow("Always show coolant", s.forceCoolant) { v -> Prefs.update { it.copy(forceCoolant = v) } }
    }
}

// ------------------------------------------------------------------ turbo

@Composable
private fun TurboCard(s: AppSettings) {
    SectionCard("Turbo cooldown") {
        Hint("Hard driving = load OR rpm OR speed above threshold. Seconds above threshold (weighted 1–2× by how far above) within the last N minutes form a score. When you stop at idle, a countdown of min + (max − min) × score runs. Calm drives never trigger it.")
        IntSlider("Load above", s.loadThreshold, 40..100, 1, " %") { v -> Prefs.update { it.copy(loadThreshold = v) } }
        IntSlider("RPM above", s.rpmThreshold, 2000..5000, 100, "") { v -> Prefs.update { it.copy(rpmThreshold = v) } }
        IntSlider("Speed above", s.speedThreshold, 80..250, 5, " km/h") { v -> Prefs.update { it.copy(speedThreshold = v) } }
        IntSlider("Look-back window", s.windowMin, 1..15, 1, " min") { v -> Prefs.update { it.copy(windowMin = v) } }
        IntSlider("Countdown – light load", s.cooldownMinSec, 10..120, 5, " s") { v ->
            Prefs.update { it.copy(cooldownMinSec = v, cooldownMaxSec = maxOf(it.cooldownMaxSec, v)) }
        }
        IntSlider("Countdown – heavy load", s.cooldownMaxSec, 30..240, 5, " s") { v ->
            Prefs.update { it.copy(cooldownMaxSec = v, cooldownMinSec = minOf(it.cooldownMinSec, v)) }
        }
        IntSlider("Min. hard driving to trigger", s.minHardSec, 3..60, 1, " s") { v -> Prefs.update { it.copy(minHardSec = v) } }
        IntSlider("Hard driving for 100 % score", s.fullHardSec, 30..300, 10, " s") { v -> Prefs.update { it.copy(fullHardSec = v) } }
        IntSlider("Idle = RPM up to", s.idleRpmMax, 800..1600, 50, "") { v -> Prefs.update { it.copy(idleRpmMax = v) } }
    }
}

// ------------------------------------------------------------------ appearance

private val SWATCHES = listOf(
    0xFF000000, 0xFF0B0B0E, 0xFF1C1C21, 0xFF3A3A42, 0xFF8E8E96, 0xFFD6D6DA, 0xFFF4F4F6, 0xFFFFFFFF,
    0xFF7A0E08, 0xFF9E1B14, 0xFFC4231B, 0xFFE1251B, 0xFFFF5A4E, 0xFFFF8A80, 0xFFE0663A, 0xFFF0A030,
    0xFFB08D57, 0xFFE8D3A8, 0xFF2E9D3A, 0xFF7CE38B, 0xFF1E3A8A, 0xFF2B5FC9, 0xFF1E88E5, 0xFF6EC3F4, 0xFF8FD8FF,
)

@Composable
private fun BadgePreview(s: AppSettings, live: LiveState) {
    val ctx = LocalContext.current
    // Show sample data when nothing is connected, so the preview is meaningful.
    val st = if (live.displayTemp != null) live else live.copy(
        displayTemp = 72.0, source = TempSource.OIL, level = tempLevel(72.0, s.oilColdBelow, s.oilReadyFrom), loadScore = 0.42,
        snapshot = live.snapshot.copy(oilTemp = 72.0, coolantTemp = 86.0, rpm = 2140, load = 38, speed = 64),
    )
    BoxWithConstraints(
        Modifier.fillMaxWidth().background(
            Brush.linearGradient(listOf(Color(0xFF2B2F36), Color(0xFF4A5260), Color(0xFF2B2F36))), RoundedCornerShape(12.dp),
        ).padding(vertical = 18.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        val maxW = constraints.maxWidth
        AndroidView(
            factory = { BubbleView(ctx) },
            update = { v ->
                v.maxWidthPx = maxW
                v.configure(s.bubbleSizeDp.toFloat(), s.shape, s.opacity)
                v.setModel(BadgeModels.build(st, s))
            },
        )
    }
    Hint("Preview on a map-like background. Pinch the real badge with two fingers to resize it.")
}

@Composable
private fun AppearanceCard(s: AppSettings, live: LiveState) {
    var editing by remember { mutableStateOf<String?>(null) }
    SectionCard("Appearance") {
        BadgePreview(s, live)
        SubHeader("Theme")
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ThemePreset.entries.forEach { p ->
                ThemeChip(p.title, p.desc, p.theme, selected = s.themeName == p.name) {
                    Prefs.update { it.copy(themeName = p.name, theme = p.theme) }
                }
            }
            ThemeChip("Custom", "Your colours", s.theme, selected = s.themeName == "CUSTOM") {
                Prefs.update { it.copy(themeName = "CUSTOM") }
            }
        }
        SubHeader("Colours")
        val th = s.theme
        listOf(
            Triple("body", "Badge body", th.body), Triple("text", "Text & numbers", th.text),
            Triple("cold", "Cold · EASY", th.cold), Triple("warm", "Warming · ALMOST", th.warm),
            Triple("ready", "Warm · PUSH", th.ready), Triple("cooldown", "Turbo cooldown", th.cooldown),
        ).forEach { (key, label, value) ->
            Row(
                Modifier.fillMaxWidth().clickable { editing = key }.padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = TR.Text2)
                Text("#%06X".format(value and 0xFFFFFF), fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = TR.Text3)
                Spacer(Modifier.width(10.dp))
                Box(Modifier.size(26.dp).background(Color(value), CircleShape).border(1.dp, TR.Line, CircleShape))
            }
        }
        SwitchRow("Solid fill", th.solid, "Fill the whole badge with the state colour (traffic-light look)") { v ->
            Prefs.update { it.copy(themeName = "CUSTOM", theme = it.theme.copy(solid = v)) }
        }
        IntSlider("Opacity", s.opacity, 30..100, 5, " %") { v -> Prefs.update { it.copy(opacity = v) } }
    }
    editing?.let { key ->
        ColorDialog(key, s.theme, onDismiss = { editing = null }) { c ->
            Prefs.update {
                val t = it.theme
                val nt = when (key) {
                    "body" -> t.copy(body = c); "text" -> t.copy(text = c); "cold" -> t.copy(cold = c)
                    "warm" -> t.copy(warm = c); "ready" -> t.copy(ready = c); else -> t.copy(cooldown = c)
                }
                it.copy(themeName = "CUSTOM", theme = nt)
            }
        }
    }
}

@Composable
private fun ThemeChip(title: String, desc: String, th: BadgeTheme, selected: Boolean, onClick: () -> Unit) {
    Column(
        Modifier.width(132.dp).background(TR.Black, RoundedCornerShape(12.dp))
            .border(if (selected) 1.5.dp else 1.dp, if (selected) TR.Red else TR.Line, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick).padding(10.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(th.body, th.cold, th.warm, th.ready, th.cooldown).forEach {
                Box(Modifier.size(16.dp).background(Color(it), CircleShape).border(0.5.dp, TR.Line, CircleShape))
            }
        }
        Spacer(Modifier.size(8.dp))
        Text(title, fontWeight = FontWeight.Medium, fontSize = 14.sp, color = TR.White, maxLines = 1)
        Text(desc, fontSize = 11.sp, color = TR.Text3, maxLines = 2)
    }
}

@Composable
private fun ColorDialog(key: String, th: BadgeTheme, onDismiss: () -> Unit, onPick: (Long) -> Unit) {
    val current = when (key) {
        "body" -> th.body; "text" -> th.text; "cold" -> th.cold; "warm" -> th.warm; "ready" -> th.ready; else -> th.cooldown
    }
    var hex by remember { mutableStateOf("%06X".format(current and 0xFFFFFF)) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TR.Card,
        title = { Text("Pick a colour", fontSize = 20.sp, letterSpacing = 0.5.sp, fontWeight = FontWeight.Medium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SWATCHES.chunked(5).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { c ->
                            Box(
                                Modifier.size(38.dp).background(Color(c), CircleShape)
                                    .border(if (c == current) 2.dp else 1.dp, if (c == current) TR.Red else TR.Line, CircleShape)
                                    .clickable { onPick(c); onDismiss() },
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = hex, onValueChange = { hex = it.removePrefix("#").take(6).uppercase() },
                    label = { Text("Hex  RRGGBB") }, singleLine = true, colors = fieldColors(),
                    textStyle = TextStyle(fontFamily = FontFamily.Monospace),
                    shape = RoundedCornerShape(10.dp),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                hex.toLongOrNull(16)?.takeIf { hex.length == 6 }?.let { onPick(0xFF000000 or it) }
                onDismiss()
            }) { Text("APPLY HEX", color = TR.Red) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("CLOSE", color = TR.Text2) } },
    )
}

// ------------------------------------------------------------------ badge

@Composable
private fun BadgeCard(s: AppSettings, running: Boolean) {
    val ctx = LocalContext.current
    SectionCard("Floating badge") {
        SwitchRow("Show badge", s.overlayEnabled) { v -> Prefs.update { it.copy(overlayEnabled = v) } }
        SubHeader("Shape")
        RadioRow("Pill · several values side by side", s.shape == BubbleShape.PILL) { Prefs.update { it.copy(shape = BubbleShape.PILL) } }
        RadioRow("Round · main temperature only", s.shape == BubbleShape.CIRCLE) { Prefs.update { it.copy(shape = BubbleShape.CIRCLE) } }
        SubHeader("Labels")
        RadioRow("Icons", s.labelMode == LabelMode.ICONS) { Prefs.update { it.copy(labelMode = LabelMode.ICONS) } }
        RadioRow("Text (OIL, RPM, TRB…)", s.labelMode == LabelMode.TEXT) { Prefs.update { it.copy(labelMode = LabelMode.TEXT) } }
        RadioRow("Values only", s.labelMode == LabelMode.NONE) { Prefs.update { it.copy(labelMode = LabelMode.NONE) } }
        if (s.shape == BubbleShape.PILL) PillItemsEditor(s)
        IntSlider("Size", s.bubbleSizeDp, OverlayController.MIN_SIZE_DP.toInt()..OverlayController.MAX_SIZE_DP.toInt(), 2, " dp") { v ->
            Prefs.update { it.copy(bubbleSizeDp = v) }
        }
        SwitchRow("Snap to screen edge", s.snapToEdge) { v -> Prefs.update { it.copy(snapToEdge = v) } }
        SwitchRow("Vibrate when cooldown ends", s.vibrate) { v -> Prefs.update { it.copy(vibrate = v) } }
        SwitchRow("Chime when cooldown ends", s.sound) { v -> Prefs.update { it.copy(sound = v) } }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GhostButton("Reset position") { Prefs.update { it.copy(posX = -1, posY = -1) } }
            GhostButton("Unhide", enabled = running) { MonitorService.send(ctx, MonitorService.ACTION_SHOW) }
        }
        Hint("Tap = details for 5 s · short hold or move = drag · two-finger pinch = resize · long hold (1.2 s) = hide for 10 min.")
    }
}

@Composable
private fun PillItemsEditor(s: AppSettings) {
    SubHeader("Pill contents · up to $MAX_PILL_ITEMS, in this order")
    val chosen = s.pillItems
    chosen.forEachIndexed { i, item ->
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("${i + 1}", fontSize = 12.sp, color = TR.Red, modifier = Modifier.width(18.dp))
            BadgeModels.iconFor(item)?.let {
                Icon(painterResource(it), null, tint = TR.White, modifier = Modifier.size(18.dp))
            } ?: Spacer(Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
            Text(item.title, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            TextButton(onClick = { Prefs.update { it.copy(pillItems = it.pillItems.move(i, -1)) } }, enabled = i > 0) { Text("▲", color = if (i > 0) TR.Text2 else TR.Line) }
            TextButton(onClick = { Prefs.update { it.copy(pillItems = it.pillItems.move(i, 1)) } }, enabled = i < chosen.lastIndex) { Text("▼", color = if (i < chosen.lastIndex) TR.Text2 else TR.Line) }
            TextButton(onClick = { Prefs.update { it.copy(pillItems = it.pillItems - item) } }, enabled = chosen.size > 1) { Text("✕", color = if (chosen.size > 1) TR.Red else TR.Line) }
        }
    }
    val available = PillItem.entries.filter { it !in chosen }
    if (chosen.size < MAX_PILL_ITEMS && available.isNotEmpty()) {
        Hint("Add:")
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            available.forEach { item ->
                GhostButton("+ ${item.label.ifEmpty { "STATUS" }}") { Prefs.update { it.copy(pillItems = (it.pillItems + item).take(MAX_PILL_ITEMS)) } }
            }
        }
    }
    Hint("During a turbo cooldown the turbo value turns into the countdown (it is added in front if it's not in the list).")
}

private fun <T> List<T>.move(i: Int, delta: Int): List<T> {
    val j = i + delta
    if (j !in indices) return this
    val m = toMutableList()
    val x = m.removeAt(i)
    m.add(j, x)
    return m
}

// ------------------------------------------------------------------ dashboard

@Composable
private fun DashboardCard(s: AppSettings) {
    SectionCard("Dashboard / split screen") {
        Hint("TurboReady also works as a normal app. On the head unit, swipe it into the split-screen pane (e.g. where the music player is) to see every value. Swipe back and only the small badge is shown.")
        SwitchRow("Hide badge while the dashboard is visible", s.hideBadgeOnDashboard) { v ->
            Prefs.update { it.copy(hideBadgeOnDashboard = v) }
        }
        SwitchRow("Keep screen on while the dashboard is visible", s.keepScreenOn) { v ->
            Prefs.update { it.copy(keepScreenOn = v) }
        }
    }
}

// ------------------------------------------------------------------ custom PID

@Composable
private fun CustomPidCard(s: AppSettings, live: LiveState) {
    val scope = rememberCoroutineScope()
    var result by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val formulaErr = remember(s.customFormula) { Formula.tryParse(s.customFormula).exceptionOrNull()?.message }
    SectionCard("Custom oil temperature command") {
        Hint("Like a custom PID in Car Scanner. BMW keeps oil temperature in the DDE behind a manufacturer ID (UDS 22xxxx). Copy the values from Car Scanner and press Test. Empty fields are not sent.")
        SwitchRow("Use custom command", s.customEnabled, "Falls back to PID 5C / coolant automatically if it fails") { v ->
            Prefs.update { it.copy(customEnabled = v) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PrefTextField("Header (ATSH)", s.customHeader, "6F1", modifier = Modifier.weight(1f)) { v ->
                Prefs.update { it.copy(customHeader = v) }
            }
            PrefTextField("Ext. addr (ATCEA)", s.customCea, "12", modifier = Modifier.weight(1f)) { v ->
                Prefs.update { it.copy(customCea = v) }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PrefTextField("Rx filter (ATCRA)", s.customCra, "612", modifier = Modifier.weight(1f)) { v ->
                Prefs.update { it.copy(customCra = v) }
            }
            PrefTextField("Request", s.customRequest, "22XXXX", modifier = Modifier.weight(1f)) { v ->
                Prefs.update { it.copy(customRequest = v) }
            }
        }
        PrefTextField("Response starts with (optional)", s.customRespPrefix, "auto: request + 0x40, e.g. 62XXXX") { v ->
            Prefs.update { it.copy(customRespPrefix = v) }
        }
        PrefTextField(
            "Formula (A, B, C… = bytes after the response start)", s.customFormula, "A-40",
            supporting = formulaErr ?: "e.g. A-40 · (A*256+B)/10-273.1 · B*0.75-48",
            isError = formulaErr != null,
        ) { v -> Prefs.update { it.copy(customFormula = v) } }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PrimaryButton(if (busy) "Testing…" else "Test", enabled = !busy && live.status == ConnStatus.CONNECTED) {
                busy = true
                scope.launch { result = TurboEngine.testCustom(); busy = false }
            }
            if (live.status != ConnStatus.CONNECTED) Hint("Available when the adapter is connected and ignition is on.")
        }
        if (result.isNotBlank()) SelectionContainer {
            Text(result, fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = TR.White)
        }
        Hint("Extended addressing (ATCEA) needs a genuine ELM327 v1.4b+/v2.x or an OBDLink – cheap v1.5 clones often reject it.")
    }
}

// ------------------------------------------------------------------ terminal

@Composable
private fun TerminalCard(live: LiveState) {
    val scope = rememberCoroutineScope()
    val out = remember { mutableStateListOf<String>() }
    var cmd by remember { mutableStateOf("") }
    val canSend = live.status == ConnStatus.CONNECTED || live.status == ConnStatus.WAITING_FOR_CAR
    fun run(c: String) {
        if (c.isBlank()) return
        scope.launch {
            val r = TurboEngine.terminal(c)
            out.add(0, "> ${c.trim().uppercase()}\n$r")
            while (out.size > 30) out.removeAt(out.size - 1)
        }
    }
    SectionCard("Adapter terminal") {
        Hint("Send raw commands to find the right ID. ATSH / ATCEA / ATCRA stay active – restore with ATSH7DF, ATCEA, ATCRA or tap Reconnect.")
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = cmd, onValueChange = { cmd = it }, singleLine = true,
                label = { Text("Command") }, modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp), colors = fieldColors(),
                textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 15.sp),
            )
            PrimaryButton("Send", enabled = canSend) { run(cmd) }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("ATI", "ATDP", "ATRV", "0100", "0140", "015C", "0105", "ATSH7DF").forEach { q ->
                GhostButton(q, enabled = canSend, mono = true) { run(q) }
            }
        }
        if (out.isNotEmpty()) {
            SelectionContainer {
                Column(
                    Modifier.fillMaxWidth().heightIn(max = 260.dp).background(TR.Black, RoundedCornerShape(10.dp))
                        .border(1.dp, TR.Line, RoundedCornerShape(10.dp)).padding(10.dp).verticalScroll(rememberScrollState()),
                ) {
                    out.forEach { Text(it, fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = TR.Ok) }
                }
            }
        }
    }
}

// ------------------------------------------------------------------ log

private fun exportHeader(): String {
    val s = Prefs.current
    return buildString {
        append("TurboReady ${BuildConfigInfo.VERSION} – diagnostic log\n")
        append("Device: ${Build.MANUFACTURER} ${Build.MODEL}, Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\n")
        append("Adapter: ${s.connType} ${s.deviceName} ${s.deviceAddress}, ATSP${s.protocol}\n")
        append("Custom PID: enabled=${s.customEnabled} ATSH=${s.customHeader} ATCEA=${s.customCea} ATCRA=${s.customCra} ")
        append("req=${s.customRequest} prefix=${s.customRespPrefix} formula=${s.customFormula}\n")
    }
}

@Composable
private fun LogCard(s: AppSettings) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var show by remember { mutableStateOf(false) }
    var lines by remember { mutableStateOf(emptyList<String>()) }
    val stamp = { SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date()) }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        if (uri != null) scope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching { ctx.contentResolver.openOutputStream(uri)?.use { DiagLog.exportTo(it, exportHeader()) } }.isSuccess
            }
            toast(ctx, if (ok) "Log saved" else "Saving failed")
        }
    }
    LaunchedEffect(show) {
        while (show) {
            lines = DiagLog.lines().takeLast(250).reversed()
            delay(1000)
        }
    }
    SectionCard("Diagnostic log") {
        SwitchRow("Verbose (every adapter response)", s.verboseLog,
            "Otherwise only init, errors and the custom command are logged") { v -> Prefs.update { it.copy(verboseLog = v) } }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GhostButton(if (show) "Hide" else "View") { show = !show }
            GhostButton("Export") { exportLauncher.launch("turboready-log-${stamp()}.txt") }
            GhostButton("Share") {
                scope.launch {
                    val f = withContext(Dispatchers.IO) {
                        File(ctx.cacheDir, "turboready-log-${stamp()}.txt").also { f ->
                            f.outputStream().use { DiagLog.exportTo(it, exportHeader()) }
                        }
                    }
                    val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.files", f)
                    val i = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_STREAM, uri)
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    ctx.safeStart(Intent.createChooser(i, "Share log"))
                }
            }
            GhostButton("Clear") { DiagLog.clear(); lines = emptyList() }
        }
        if (show) {
            SelectionContainer {
                Column(
                    Modifier.fillMaxWidth().heightIn(max = 320.dp).background(TR.Black, RoundedCornerShape(10.dp))
                        .border(1.dp, TR.Line, RoundedCornerShape(10.dp)).padding(10.dp).verticalScroll(rememberScrollState()),
                ) {
                    if (lines.isEmpty()) Text("(empty)", fontSize = 11.sp, color = TR.Text3)
                    lines.forEach { Text(it, fontFamily = FontFamily.Monospace, fontSize = 10.5.sp, color = TR.Ok) }
                }
            }
        }
    }
}

// ------------------------------------------------------------------ autostart

@Composable
private fun AutostartCard(s: AppSettings) {
    val ctx = LocalContext.current
    SectionCard("Autostart") {
        SwitchRow("When the device boots", s.autoStartBoot, "Head unit powers up with the car") { v ->
            Prefs.update { it.copy(autoStartBoot = v) }
        }
        SwitchRow("When charging starts", s.autoStartPower, "Phone on the car charger") { v ->
            Prefs.update { it.copy(autoStartPower = v) }
        }
        SwitchRow("When a Bluetooth device connects", s.autoStartBt, "Phone connects to the car's hands-free") { v ->
            Prefs.update { it.copy(autoStartBt = v) }
        }
        GhostButton("Battery optimisation") { requestBattery(ctx) }
        Hint("Many Android head units (FYT, TS10, PX5/PX6…) only sleep instead of shutting down – the service keeps running and reconnects when you start the car. If your unit has an 'Autostart' / 'Start on boot' list, add TurboReady to it.")
    }
}

