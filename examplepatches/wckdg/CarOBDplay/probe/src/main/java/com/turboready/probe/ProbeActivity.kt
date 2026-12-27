package com.turboready.probe

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.ContentObserver
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.turboready.core.TurboPayload
import com.turboready.core.TurboStateContract
import com.turboready.core.TurboSubtitle

/**
 * Shows what a consumer of TurboReady sees. Same reading code as the YT Music patch:
 *  1. query content://com.turboready.state/current (also on every change via ContentObserver),
 *  2. listen to the com.turboready.action.STATE broadcast.
 * Logs every update with tag "TurboProbe" (handy with adb logcat).
 */
class ProbeActivity : Activity() {
    private val main = Handler(Looper.getMainLooper())
    private lateinit var subtitle: TextView
    private lateinit var details: TextView
    private var fromProvider: TurboPayload? = null
    private var fromBroadcast: TurboPayload? = null
    private var broadcasts = 0
    private var providerError: String? = null

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(c: Context, i: Intent) {
            val ex = i.extras ?: return
            @Suppress("DEPRECATION")
            fromBroadcast = TurboPayload.read { ex.get(it) }
            broadcasts++
            Log.i(TAG, "broadcast #$broadcasts: $fromBroadcast")
            render()
        }
    }
    private val observer = object : ContentObserver(main) {
        override fun onChange(selfChange: Boolean) = query()
    }
    private val tick = object : Runnable {
        override fun run() { render(); main.postDelayed(this, 1000) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (16 * resources.displayMetrics.density).toInt()
        subtitle = TextView(this).apply { textSize = 22f; setTextColor(Color.WHITE); typeface = Typeface.DEFAULT_BOLD }
        details = TextView(this).apply { textSize = 14f; setTextColor(Color.LTGRAY); typeface = Typeface.MONOSPACE }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
            setPadding(pad, pad * 2, pad, pad)
            addView(TextView(context).apply { text = "Android Auto subtitle preview"; setTextColor(Color.GRAY) })
            addView(subtitle)
            addView(details)
        })
    }

    override fun onStart() {
        super.onStart()
        ContextCompat.registerReceiver(
            this, receiver, IntentFilter(TurboStateContract.ACTION),
            TurboStateContract.PERMISSION, null, ContextCompat.RECEIVER_EXPORTED,
        )
        runCatching { contentResolver.registerContentObserver(Uri.parse(TurboStateContract.URI), false, observer) }
        query()
        main.post(tick)
    }

    override fun onStop() {
        runCatching { unregisterReceiver(receiver) }
        runCatching { contentResolver.unregisterContentObserver(observer) }
        main.removeCallbacks(tick)
        super.onStop()
    }

    private fun query() {
        try {
            contentResolver.query(Uri.parse(TurboStateContract.URI), null, null, null, null).use { c ->
                fromProvider = if (c != null && c.moveToFirst()) TurboPayload.read { k ->
                    val i = c.getColumnIndex(k)
                    if (i < 0 || c.isNull(i)) null else when (c.getType(i)) {
                        android.database.Cursor.FIELD_TYPE_INTEGER -> c.getLong(i)
                        else -> c.getString(i)
                    }
                } else null
                providerError = if (c == null) "TurboReady not installed (no provider)" else null
            }
        } catch (e: SecurityException) {
            providerError = "Permission denied – install TurboReady first, then reinstall this app"
        } catch (e: Exception) {
            providerError = e.toString()
        }
        Log.i(TAG, "provider: ${fromProvider ?: providerError}")
        render()
    }

    private fun render() {
        val now = System.currentTimeMillis()
        val p = listOfNotNull(fromBroadcast, fromProvider).maxByOrNull { it.timeMs }
        subtitle.text = TurboSubtitle.withArtist("Artist", p, now) ?: "Artist"
        subtitle.setTextColor(if (p != null && p.usable(now)) p.color or 0xFF000000.toInt() else Color.WHITE)
        details.text = buildString {
            appendLine()
            appendLine("provider : ${providerError ?: fromProvider?.let { "${it.state} ${it.temp} °C, ${(now - it.timeMs) / 1000} s old" } ?: "empty (service not running?)"}")
            appendLine("broadcast: $broadcasts received${fromBroadcast?.let { ", last ${it.state} ${(now - it.timeMs) / 1000} s ago" } ?: ""}")
            appendLine("usable   : ${p?.usable(now) ?: false}")
            p?.let { appendLine(); it.toMap().forEach { (k, v) -> appendLine("${k.padEnd(8)} $v") } }
        }
    }

    companion object { const val TAG = "TurboProbe" }
}
