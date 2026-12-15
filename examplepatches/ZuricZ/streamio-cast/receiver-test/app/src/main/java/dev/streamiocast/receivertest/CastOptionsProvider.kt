package dev.streamiocast.receivertest

import android.content.Context
import com.google.android.gms.cast.framework.CastOptions
import com.google.android.gms.cast.framework.OptionsProvider
import com.google.android.gms.cast.framework.SessionProvider

/**
 * The Cast SDK reads this once, when CastContext is first created. Changing the receiver
 * ID therefore needs a process restart (MainActivity offers one).
 */
class CastOptionsProvider : OptionsProvider {
    override fun getCastOptions(context: Context): CastOptions =
        CastOptions.Builder()
            .setReceiverApplicationId(ReceiverPrefs.get(context))
            .setResumeSavedSession(true)
            .setEnableReconnectionService(true)
            .build()

    override fun getAdditionalSessionProviders(context: Context): List<SessionProvider>? = null
}

object ReceiverPrefs {
    /** Stremio's own receiver, used by Stremio 1.x. */
    const val STREMIO = "C0CAF481"

    /** Google's Default Media Receiver (fallback). */
    const val DEFAULT_MEDIA_RECEIVER = "CC1AD845"

    private const val FILE = "receiver_test"
    private const val KEY = "receiver_id"

    fun get(context: Context): String =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(KEY, STREMIO) ?: STREMIO

    fun set(context: Context, id: String) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putString(KEY, id).commit()
    }
}
