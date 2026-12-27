package com.turboready.service

import android.companion.AssociationInfo
import android.companion.CompanionDeviceService
import android.os.Build
import androidx.annotation.RequiresApi
import com.turboready.data.DiagLog
import com.turboready.data.Prefs

/**
 * Android (12+) calls this when the OBD adapter registered via CompanionDeviceManager comes into range,
 * i.e. when the ignition is switched on. The system does the low-power scanning, so TurboReady itself
 * never scans in the background and doesn't disturb other Bluetooth/Wi-Fi links (ZLink / Android Auto).
 * Companion apps may start a foreground service from the background, which is what we do here.
 */
@RequiresApi(Build.VERSION_CODES.S)
class AdapterPresenceService : CompanionDeviceService() {

    @Deprecated("API 31-32 callback")
    override fun onDeviceAppeared(address: String) = appeared(address)

    @Deprecated("API 31-32 callback")
    override fun onDeviceDisappeared(address: String) = DiagLog.i("CDM", "adapter out of range: $address")

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onDeviceAppeared(info: AssociationInfo) = appeared(info.deviceMacAddress?.toString()?.uppercase() ?: "")

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onDeviceDisappeared(info: AssociationInfo) =
        DiagLog.i("CDM", "adapter out of range: ${info.deviceMacAddress}")

    private fun appeared(address: String) {
        Prefs.init(this)
        DiagLog.init(this)
        DiagLog.i("CDM", "adapter in range: $address")
        val s = Prefs.current
        if (s.companionAddress.isBlank()) return
        // The user picked this adapter in the system dialog: make it the active one and start reading.
        Prefs.update {
            it.copy(
                serviceEnabled = true,
                demoMode = false,
                deviceAddress = if (address.isNotBlank()) address else it.deviceAddress,
            )
        }
        if (MonitorService.running.value) com.turboready.engine.TurboEngine.reconnect() else MonitorService.start(this)
    }

}
