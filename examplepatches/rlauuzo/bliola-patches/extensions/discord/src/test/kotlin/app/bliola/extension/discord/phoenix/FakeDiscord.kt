// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.phoenix

import app.reseam.discord.phoenix.Phoenix
import app.reseam.discord.phoenix.host.Host
import app.reseam.discord.phoenix.host.HostCall
import app.reseam.discord.phoenix.host.HostMethod
import app.reseam.discord.phoenix.host.Networking
import app.reseam.discord.phoenix.host.event.Http
import app.reseam.discord.phoenix.host.event.Ws
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.TimeUnit
import kotlin.test.assertNotNull
import org.json.JSONObject

/** Result of sending a Phoenix [Networking.Request] through the bridge. */
internal data class RequestResult(val forwarded: Boolean, val reply: Http?)

/** Discord's side of the bridge. A process has one Phoenix, so the test classes share it and its features. */
internal object FakeDiscord {
    /**
     * The view props of this fake Discord, which Phoenix keys by their index here. One Phoenix renders for every
     * test class, so this holds every prop their view features read.
     */
    val VIEW_PROPS = listOf(
        "accessibilityId", "role", "hidden", "on", "uri", "press", "backgroundGradientAxis",
        "accessibilityChecked", "enabled", "opacity", "accessibilityDisabled", "pointerEvents",
        "value", "accessibilityActions", "name", "label", "count", "epoch", "range", "scrolling",
        "accessibilitySelected", "text", "changeText", "longPress", "accessibilityLabel", "absolute", "gravity", "height",
        "margin", "direction", "justify", "radius", "radiusTopLeft", "radiusTopRight", "radiusBottomLeft",
        "radiusBottomRight", "borderWidth", "borderSides", "borderColor", "accessibilityAction", "dismiss", "spans", "color", "forceValue", "seq",
        "background", "padding", "fontWeight", "paragraphs", "kind", "start", "end", "width", "gap",
        "src", "index", "rowDoubleTap", "rowPress", "rowLongPress", "first", "scale", "pasteText", "selectionChange", "accessibilityExpanded"
    )

    /** The requests features sent on their own. A test class that reads them clears them before each test. */
    val requests = CopyOnWriteArrayList<Networking.Request>()

    private var lastHttp: Http? = null

    /** Call this before a test class adds its features. */
    fun install() {
        if (Phoenix.installed) return
        // The runtime lists the calls and events it uses, but not their modules.
        val names = Phoenix::class.java.getResource("/META-INF/phoenix/host-names.txt")!!.readText().lines() +
                listOf("Networking", "AppIcon", "MediaTranscoder", "MediaPicker", "Clipboard", "WebSocket", "Timing", "Voice")
        Phoenix.install(names.toTypedArray(), VIEW_PROPS.toTypedArray())
        handleGatewayFrames()
        Host.onEvent(Http) { lastHttp = it }
    }

    /** The gateway event as Discord queues it for Phoenix. */
    fun gatewayFrame(payload: String, rawLength: Long? = 40): ByteArray {
        lateinit var frame: ByteArray
        connect { frame = it }
        Host.send(Ws(id = 1, event = "binary", rawLength = rawLength, payload = payload.toByteArray()))
        return frame
    }

    /**
     * Makes the call [args] of [method] as Phoenix does and returns its frame. [enqueue] gets every frame queued for
     * Phoenix from then on. Features see only Phoenix's calls, which carry a nonzero call id in bytes 8 to 11 of the
     * frame, and [Host.call] sends Kotlin's own calls with 0.
     */
    fun <T : HostCall> phoenixCall(method: HostMethod<T>, args: T, enqueue: (ByteArray) -> Unit = { }): ByteArray {
        var own: ByteArray? = null
        Phoenix.connect(enqueue = enqueue, call = { own = it })
        Host.call(method, args)
        connect(enqueue)
        return assertNotNull(own).copyOf().also { it[8] = 1 }
    }

    /** What Phoenix gets of [frame], or null when a feature drops it. */
    fun deliver(frame: ByteArray): ByteArray? = Host.deliver(frame).also { Host.delivered() }

    /** The data of the gateway event Phoenix gets when the server sends [data] as event [type]. */
    fun received(type: String, data: String): JSONObject =
        json(deliver(gatewayFrame("""{"t":"$type","s":1,"op":0,"d":$data}"""))).getJSONObject("d")

    /** Sends a Phoenix HTTP request through the bridge and returns whether it reached Discord plus any synthetic reply. */
    fun request(method: String, url: String, payload: String = ""): RequestResult {
        var replyFrame: ByteArray? = null
        val request = Networking.Request(7, method, url, emptyList(), payload = payload.toByteArray())
        val forwarded = Host.invoke(phoenixCall(Networking.Request, request) { replyFrame = it }) != null
        val reply = replyFrame?.let { frame ->
            lastHttp = null
            deliver(frame)
            lastHttp
        }
        return RequestResult(forwarded, reply)
    }

    /** The body Phoenix gets when the server answers its request of [url] with [body]. */
    fun response(url: String, body: String): JSONObject {
        lateinit var response: ByteArray
        val request = Networking.Request(7, "GET", url, emptyList(), payload = byteArrayOf())
        Host.invoke(phoenixCall(Networking.Request, request) { response = it })
        Host.send(Http(id = 7, status = 200, payload = body.toByteArray()))
        return json(deliver(response))
    }

    private fun connect(enqueue: (ByteArray) -> Unit) =
        Phoenix.connect(enqueue = enqueue, call = { requests += OwnCalls.request(it) })

    private fun json(delivered: ByteArray?): JSONObject {
        val text = assertNotNull(delivered).decodeToString()
        return JSONObject(text.substring(text.indexOf('{')))
    }
}

/** Runs [run] on the thread of the share page's guest, which that page starts while Android creates it. */
internal fun <T> onShareThread(run: () -> T): T {
    val done = CompletableFuture<T>()
    onSharePage.set(true)
    val thread = Thread { runCatching(run).fold(done::complete, done::completeExceptionally) }
    onSharePage.set(false)
    thread.start()
    return done.get(10, TimeUnit.SECONDS)
}
