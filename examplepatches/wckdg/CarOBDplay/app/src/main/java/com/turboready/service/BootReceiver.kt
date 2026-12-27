package com.turboready.service

import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Settings
import com.turboready.data.DiagLog
import com.turboready.data.Prefs

/** Autoštart: po zapnutí modulu (BOOT), po pripojení napájania alebo BT zariadenia. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        Prefs.init(ctx)
        DiagLog.init(ctx)
        val s = Prefs.current
        val action = intent.action ?: return
        val start = when (action) {
            Intent.ACTION_BOOT_COMPLETED, "android.intent.action.QUICKBOOT_POWERON",
            "com.htc.intent.action.QUICKBOOT_POWERON" -> s.autoStartBoot
            Intent.ACTION_MY_PACKAGE_REPLACED -> s.serviceEnabled
            Intent.ACTION_POWER_CONNECTED -> s.autoStartPower
            BluetoothDevice.ACTION_ACL_CONNECTED -> s.autoStartBt
            else -> false
        }
        if (!start || MonitorService.running.value) return
        if (s.overlayEnabled && !Settings.canDrawOverlays(ctx)) {
            DiagLog.i("BOOT", "$action: overlay permission missing, starting without the badge")
        }
        DiagLog.i("BOOT", "Autostart ($action)")
        runCatching {
            Prefs.update { it.copy(serviceEnabled = true) }
            MonitorService.start(ctx)
        }.onFailure { DiagLog.i("BOOT", "Start failed: ${it.message}") }
    }
}
