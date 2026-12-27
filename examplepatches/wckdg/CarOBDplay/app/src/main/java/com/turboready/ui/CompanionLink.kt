package com.turboready.ui

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.companion.AssociationInfo
import android.companion.AssociationRequest
import android.companion.BluetoothDeviceFilter
import android.companion.BluetoothLeDeviceFilter
import android.companion.CompanionDeviceManager
import android.content.Context
import android.content.Intent
import android.content.IntentSender
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.turboready.data.AppSettings
import com.turboready.data.ConnType
import com.turboready.data.DiagLog
import com.turboready.data.Prefs

/**
 * "Auto-start" link: registers the OBD adapter with Android's CompanionDeviceManager (system dialog),
 * then asks Android to watch for it. When the adapter powers up with the ignition, Android starts
 * [com.turboready.service.AdapterPresenceService] -> the monitor service. Needs Android 12+.
 */
@Composable
fun CompanionLinkRow(s: AppSettings) {
    val ctx = LocalContext.current
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        Hint("Auto-start by adapter presence needs Android 12+. On this device the service starts on boot / Bluetooth instead.")
        return
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { res ->
        val data = res.data ?: return@rememberLauncherForActivityResult
        onLinked(ctx, data)
    }
    if (s.companionAddress.isBlank()) {
        SwitchRow(
            "Auto-start when the adapter turns on",
            false,
            desc = "Android watches for the adapter itself (no background scanning by this app). Shows a system dialog once.",
        ) { on -> if (on) startLink(ctx, s) { sender -> launcher.launch(IntentSenderRequest.Builder(sender).build()) } }
    } else {
        SwitchRow("Auto-start when the adapter turns on", true, desc = "Linked: ${s.companionAddress}") { on ->
            if (!on) unlink(ctx, s.companionAddress)
        }
    }
}

@RequiresApi(Build.VERSION_CODES.S)
private fun startLink(ctx: Context, s: AppSettings, launch: (IntentSender) -> Unit) {
    val cdm = ctx.getSystemService(CompanionDeviceManager::class.java)
    val known = s.deviceAddress.isNotBlank()
    // BLE adapters (Vgate iCar Pro BLE, OBDLink CX) -> LE filter; a paired Classic adapter -> classic filter.
    val filter = if (s.connType == ConnType.CLASSIC) {
        BluetoothDeviceFilter.Builder().apply { if (known) setAddress(s.deviceAddress) }.build()
    } else {
        BluetoothLeDeviceFilter.Builder().apply {
            if (known) setScanFilter(ScanFilter.Builder().setDeviceAddress(s.deviceAddress).build())
        }.build()
    }
    val req = AssociationRequest.Builder().addDeviceFilter(filter).setSingleDevice(known).build()
    val cb = object : CompanionDeviceManager.Callback() {
        @Deprecated("API 31-32")
        override fun onDeviceFound(sender: IntentSender) = launch(sender)
        override fun onAssociationPending(sender: IntentSender) = launch(sender)
        override fun onFailure(error: CharSequence?) {
            Toast.makeText(ctx, "Adapter not found: ${error ?: "unknown error"}. Turn the ignition on and try again.", Toast.LENGTH_LONG).show()
        }
    }
    try {
        @Suppress("DEPRECATION")
        cdm.associate(req, cb, null)
    } catch (e: Exception) {
        Toast.makeText(ctx, "Could not start pairing: ${e.message}", Toast.LENGTH_LONG).show()
    }
}

@SuppressLint("MissingPermission")
@RequiresApi(Build.VERSION_CODES.S)
private fun onLinked(ctx: Context, data: Intent) {
    var address: String? = null
    var name: String? = null
    if (Build.VERSION.SDK_INT >= 33) {
        val info = data.getParcelableExtra(CompanionDeviceManager.EXTRA_ASSOCIATION, AssociationInfo::class.java)
        address = info?.deviceMacAddress?.toString()?.uppercase()
        name = info?.displayName?.toString()
    }
    if (address == null) {
        @Suppress("DEPRECATION")
        when (val d = data.getParcelableExtra<android.os.Parcelable>(CompanionDeviceManager.EXTRA_DEVICE)) {
            is BluetoothDevice -> { address = d.address; name = runCatching { d.name }.getOrNull() }
            is ScanResult -> { address = d.device.address; name = runCatching { d.device.name }.getOrNull() }
        }
    }
    val addr = address ?: return
    val cdm = ctx.getSystemService(CompanionDeviceManager::class.java)
    try {
        @Suppress("DEPRECATION")
        cdm.startObservingDevicePresence(addr)
    } catch (e: Exception) {
        DiagLog.i("CDM", "observe failed: ${e.message}")
        Toast.makeText(ctx, "Linked, but Android refused presence watching: ${e.message}", Toast.LENGTH_LONG).show()
    }
    Prefs.update {
        it.copy(
            companionAddress = addr,
            deviceAddress = addr,
            deviceName = name ?: it.deviceName.ifBlank { "OBD adapter" },
        )
    }
    DiagLog.i("CDM", "linked $addr")
}

@RequiresApi(Build.VERSION_CODES.S)
private fun unlink(ctx: Context, addr: String) {
    val cdm = ctx.getSystemService(CompanionDeviceManager::class.java)
    runCatching {
        @Suppress("DEPRECATION")
        cdm.stopObservingDevicePresence(addr)
    }
    runCatching {
        if (Build.VERSION.SDK_INT >= 33) {
            cdm.myAssociations.filter { it.deviceMacAddress?.toString().equals(addr, ignoreCase = true) }
                .forEach { cdm.disassociate(it.id) }
        } else {
            @Suppress("DEPRECATION")
            cdm.disassociate(addr)
        }
    }
    Prefs.update { it.copy(companionAddress = "") }
}
