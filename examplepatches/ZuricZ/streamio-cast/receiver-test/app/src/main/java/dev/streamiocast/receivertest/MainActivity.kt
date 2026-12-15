package dev.streamiocast.receivertest

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.text.InputType
import android.util.Log
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.mediarouter.app.MediaRouteButton
import com.google.android.gms.cast.CastStatusCodes
import com.google.android.gms.cast.MediaInfo
import com.google.android.gms.cast.MediaLoadRequestData
import com.google.android.gms.cast.MediaMetadata
import com.google.android.gms.cast.MediaStatus
import com.google.android.gms.cast.framework.CastButtonFactory
import com.google.android.gms.cast.framework.CastContext
import com.google.android.gms.cast.framework.CastSession
import com.google.android.gms.cast.framework.SessionManagerListener
import com.google.android.gms.cast.framework.media.RemoteMediaClient
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors
import kotlin.system.exitProcess

/**
 * Throwaway sender for step 1 of CLAUDE.md: does Stremio's receiver (C0CAF481) still load
 * a plain MP4? Pick a device with the cast button; the URL below is loaded as soon as the
 * session starts. Every Cast event is written to the log on screen and to logcat (tag CastTest).
 */
class MainActivity : AppCompatActivity() {

    private var castContext: CastContext? = null
    private lateinit var urlField: EditText
    private lateinit var typeField: EditText
    private lateinit var logView: TextView
    private lateinit var logScroll: ScrollView
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.US)

    private val sessionListener = object : SessionManagerListener<CastSession> {
        override fun onSessionStarting(session: CastSession) = log("Session starting…")
        override fun onSessionStarted(session: CastSession, sessionId: String) {
            logReceiver(session, "Session started")
            loadMedia()
        }
        override fun onSessionStartFailed(session: CastSession, error: Int) =
            log("Session START FAILED: ${statusName(error)}. The receiver app may not exist or refused to launch.")
        override fun onSessionEnding(session: CastSession) = log("Session ending")
        override fun onSessionEnded(session: CastSession, error: Int) =
            log("Session ended: ${statusName(error)}")
        override fun onSessionResuming(session: CastSession, sessionId: String) = log("Session resuming…")
        override fun onSessionResumed(session: CastSession, wasSuspended: Boolean) {
            logReceiver(session, "Session resumed")
            attachMediaCallback(session)
        }
        override fun onSessionResumeFailed(session: CastSession, error: Int) =
            log("Session resume failed: ${statusName(error)}")
        override fun onSessionSuspended(session: CastSession, reason: Int) =
            log("Session suspended, reason $reason")
    }

    private val mediaCallback = object : RemoteMediaClient.Callback() {
        override fun onStatusUpdated() {
            val status = currentClient()?.mediaStatus ?: return
            val idle = if (status.playerState == MediaStatus.PLAYER_STATE_IDLE)
                " (idle reason: ${idleReasonName(status.idleReason)})" else ""
            log("Player: ${playerStateName(status.playerState)}$idle, position ${status.streamPosition / 1000}s")
        }
    }
    private var callbackClient: RemoteMediaClient? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()

        val activeId = ReceiverPrefs.get(this)
        log("Receiver app ID in use: $activeId")
        CastContext.getSharedInstance(this, Executors.newSingleThreadExecutor())
            .addOnSuccessListener(this) { ctx ->
                castContext = ctx
                ctx.sessionManager.addSessionManagerListener(sessionListener, CastSession::class.java)
                ctx.sessionManager.currentCastSession?.let { attachMediaCallback(it) }
                log("CastContext ready. Tap the cast icon to pick a device.")
            }
            .addOnFailureListener(this) { e ->
                log("CastContext FAILED (Google Play services missing?): $e")
            }
    }

    override fun onDestroy() {
        castContext?.sessionManager?.removeSessionManagerListener(sessionListener, CastSession::class.java)
        callbackClient?.unregisterCallback(mediaCallback)
        super.onDestroy()
    }

    private fun buildUi() {
        val pad = (16 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
            fitsSystemWindows = true
        }

        val castRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        castRow.addView(TextView(this).apply {
            text = "Cast to device →"
            textSize = 18f
        }, LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f))
        val routeButton = MediaRouteButton(this)
        CastButtonFactory.setUpMediaRouteButton(applicationContext, routeButton)
        castRow.addView(routeButton)
        root.addView(castRow)

        root.addView(label("Receiver app ID (needs restart to change)"))
        val current = ReceiverPrefs.get(this)
        val group = RadioGroup(this)
        listOf(
            ReceiverPrefs.STREMIO to "${ReceiverPrefs.STREMIO}: Stremio receiver",
            ReceiverPrefs.DEFAULT_MEDIA_RECEIVER to "${ReceiverPrefs.DEFAULT_MEDIA_RECEIVER}: Default Media Receiver",
        ).forEach { (id, title) ->
            group.addView(RadioButton(this).apply {
                text = title
                tag = id
                isChecked = id == current
                setOnClickListener {
                    if (id != ReceiverPrefs.get(this@MainActivity)) {
                        ReceiverPrefs.set(this@MainActivity, id)
                        log("Saved $id. Tap \"Restart app\" to apply.")
                    }
                }
            })
        }
        root.addView(group)

        root.addView(label("Media URL"))
        urlField = EditText(this).apply {
            setText(SAMPLE_URL)
            inputType = InputType.TYPE_TEXT_VARIATION_URI
            isSingleLine = true
        }
        root.addView(urlField)
        root.addView(label("Content type"))
        typeField = EditText(this).apply {
            setText("video/mp4")
            isSingleLine = true
        }
        root.addView(typeField)

        val buttons = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        buttons.addView(button("Load") { loadMedia() })
        buttons.addView(button("Play/Pause") { currentClient()?.togglePlayback() ?: log("No session") })
        buttons.addView(button("Restart app") { restartApp() })
        root.addView(buttons)

        logView = TextView(this).apply {
            typeface = Typeface.MONOSPACE
            textSize = 12f
            setTextIsSelectable(true)
        }
        logScroll = ScrollView(this).apply { addView(logView) }
        root.addView(logScroll, LinearLayout.LayoutParams(MATCH_PARENT, 0, 1f))

        setContentView(root)
    }

    private fun label(text: String) = TextView(this).apply {
        this.text = text
        setPadding(0, (12 * resources.displayMetrics.density).toInt(), 0, 0)
    }

    private fun button(text: String, onClick: () -> Unit) = Button(this).apply {
        this.text = text
        setOnClickListener { onClick() }
    }

    private fun currentClient(): RemoteMediaClient? =
        castContext?.sessionManager?.currentCastSession?.remoteMediaClient

    private fun attachMediaCallback(session: CastSession) {
        val client = session.remoteMediaClient ?: return
        if (client === callbackClient) return
        callbackClient?.unregisterCallback(mediaCallback)
        client.registerCallback(mediaCallback)
        callbackClient = client
    }

    private fun loadMedia() {
        val session = castContext?.sessionManager?.currentCastSession
        val client = session?.remoteMediaClient
        if (client == null) {
            log("No connected Cast session. Pick a device first.")
            return
        }
        attachMediaCallback(session)

        val url = urlField.text.toString().trim()
        val metadata = MediaMetadata(MediaMetadata.MEDIA_TYPE_MOVIE).apply {
            putString(MediaMetadata.KEY_TITLE, "Receiver test")
        }
        val info = MediaInfo.Builder(url)
            .setStreamType(MediaInfo.STREAM_TYPE_BUFFERED)
            .setContentType(typeField.text.toString().trim())
            .setMetadata(metadata)
            .build()
        val request = MediaLoadRequestData.Builder()
            .setMediaInfo(info)
            .setAutoplay(true)
            .setCurrentTime(0)
            .build()

        log("Loading $url")
        client.load(request).setResultCallback { result ->
            val status = result.status
            if (status.isSuccess) {
                log("LOAD OK. The receiver accepted the media.")
            } else {
                log("LOAD FAILED: ${statusName(status.statusCode)} ${status.statusMessage ?: ""}")
            }
        }
    }

    private fun logReceiver(session: CastSession, what: String) {
        val app = session.applicationMetadata
        log("$what on ${session.castDevice?.friendlyName}: receiver \"${app?.name}\" (${app?.applicationId})")
    }

    private fun restartApp() {
        val intent = Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        finishAffinity()
        startActivity(intent)
        exitProcess(0)
    }

    private fun log(message: String) {
        Log.i(TAG, message)
        runOnUiThread {
            logView.append("${timeFormat.format(Date())}  $message\n")
            logScroll.post { logScroll.fullScroll(ScrollView.FOCUS_DOWN) }
        }
    }

    private fun statusName(code: Int) = "${CastStatusCodes.getStatusCodeString(code)} ($code)"

    private fun playerStateName(state: Int) = when (state) {
        MediaStatus.PLAYER_STATE_IDLE -> "IDLE"
        MediaStatus.PLAYER_STATE_BUFFERING -> "BUFFERING"
        MediaStatus.PLAYER_STATE_LOADING -> "LOADING"
        MediaStatus.PLAYER_STATE_PAUSED -> "PAUSED"
        MediaStatus.PLAYER_STATE_PLAYING -> "PLAYING"
        else -> "UNKNOWN($state)"
    }

    private fun idleReasonName(reason: Int) = when (reason) {
        MediaStatus.IDLE_REASON_NONE -> "none"
        MediaStatus.IDLE_REASON_FINISHED -> "finished"
        MediaStatus.IDLE_REASON_CANCELED -> "canceled"
        MediaStatus.IDLE_REASON_INTERRUPTED -> "interrupted"
        MediaStatus.IDLE_REASON_ERROR -> "ERROR"
        else -> "unknown($reason)"
    }

    companion object {
        private const val TAG = "CastTest"

        /** Public H.264/AAC MP4 on Google's ExoPlayer test bucket. */
        const val SAMPLE_URL = "https://storage.googleapis.com/exoplayer-test-media-0/BigBuckBunny_320x180.mp4"
    }
}
