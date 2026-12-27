package com.turboready.share

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import com.turboready.core.LiveState
import com.turboready.core.TurboPayload
import com.turboready.core.from
import com.turboready.core.TurboPublicState
import com.turboready.core.TurboStateContract
import com.turboready.core.TempSource
import com.turboready.data.DiagLog
import com.turboready.data.Prefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Shares the engine state with other apps (the YT Music patch):
 *  - keeps the latest [TurboPayload] for [StateProvider] and notifies its ContentObservers,
 *  - sends a permission-protected broadcast.
 * Sends only on a real change (max ~4 per second) plus a heartbeat every [HEARTBEAT_MS],
 * so consumers can tell "TurboReady stopped" from "nothing changed".
 */
object StatePublisher {
    private const val HEARTBEAT_MS = 3_000L
    private const val MIN_GAP_MS = 250L

    @Volatile var latest: TurboPayload? = null
        private set

    private var job: Job? = null

    fun start(ctx: Context, scope: CoroutineScope, states: StateFlow<LiveState>) {
        job?.cancel()
        val app = ctx.applicationContext
        job = scope.launch {
            var lastSent: TurboPayload? = null
            var lastAt = 0L
            while (isActive) {
                val s = Prefs.current
                val now = System.currentTimeMillis()
                val p = TurboPayload.from(
                    states.value, s.theme.cold.toInt(), s.theme.warm.toInt(), s.theme.ready.toInt(),
                    s.theme.cooldown.toInt(), s.lang, now,
                    readyAt = if (states.value.source == TempSource.COOLANT) s.coolReadyFrom else s.oilReadyFrom,
                )
                val changed = p.content() != lastSent?.content()
                if (s.publishState && (changed || now - lastAt >= HEARTBEAT_MS)) {
                    send(app, p)
                    lastSent = p; lastAt = now
                }
                delay(MIN_GAP_MS)
            }
        }
    }

    /** Last message when the service stops: consumers immediately go back to plain music metadata. */
    fun stop(ctx: Context) {
        job?.cancel(); job = null
        val p = TurboPayload(TurboPublicState.UNKNOWN, 0, null, null, "", null, null, System.currentTimeMillis(), false)
        if (Prefs.current.publishState) send(ctx.applicationContext, p) else latest = p
    }

    private fun send(ctx: Context, p: TurboPayload) {
        latest = p
        try {
            ctx.contentResolver.notifyChange(Uri.parse(TurboStateContract.URI), null)
            val extras = Bundle()
            p.toMap().forEach { (k, v) ->
                when (v) {
                    null -> {}
                    is Int -> extras.putInt(k, v)
                    is Long -> extras.putLong(k, v)
                    else -> extras.putString(k, v.toString())
                }
            }
            // Implicit broadcast: reaches receivers registered at runtime (the patched app while it runs).
            // Manifest receivers would not get it (Android 8+ limits), which is fine: nobody needs to be woken up.
            ctx.sendBroadcast(Intent(TurboStateContract.ACTION).putExtras(extras), TurboStateContract.PERMISSION)
        } catch (e: Exception) {
            DiagLog.i("SHARE", "publish failed: ${e.message}")
        }
    }
}
