// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("EditAttachments")

package app.bliola.extension.discord.media

import android.widget.Toast
import app.bliola.extension.discord.layout.icon
import app.bliola.extension.discord.phoenix.SameFrame
import app.bliola.extension.discord.settings.Switch
import app.bliola.extension.discord.settings.application
import app.reseam.discord.phoenix.Phoenix
import app.reseam.discord.phoenix.WireValue
import app.reseam.discord.phoenix.host.Clipboard
import app.reseam.discord.phoenix.host.Host
import app.reseam.discord.phoenix.host.MediaPicker
import app.reseam.discord.phoenix.host.event.Picked
import app.reseam.discord.phoenix.host.respond
import app.reseam.discord.phoenix.rest.CreateMessage
import app.reseam.discord.phoenix.rest.EditMessage
import app.reseam.discord.phoenix.rest.ListMessages
import app.reseam.discord.phoenix.rest.Rest
import app.reseam.discord.phoenix.ui.View
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.accessibilityId
import app.reseam.discord.phoenix.ui.hidden
import app.reseam.discord.phoenix.ui.on
import app.reseam.discord.phoenix.ui.view
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import org.json.JSONArray
import org.json.JSONObject

internal val EDIT_MESSAGE_ROW = view { accessibilityId("message.actions.edit") }
private val COPY_LINK_ROW = view { accessibilityId("message.actions.copy_link") }

// Discord confirms a copied link with a banner, also when the copy never reached the clipboard. It draws a banner in
// an overlay that ignores `hidden`, so the patch hides what the banner holds.
private val BANNER_CONTENT = view { has({ node: View -> node.parent?.kind }, "banner") }

// Copy Message Link copies https://discord.com/channels/<server or @me>/<channel>/<message>.
private val MESSAGE_LINK = Regex("""/channels/[^/]+/(\d+)/(\d+)$""")
private val MESSAGE_BOX = view { accessibilityId("chat-input-container") }

// The message box's banner shows this cancel button both while editing and while replying.
internal val BANNER_CANCEL = view { accessibilityId("composer.context.cancel") }
private val SEND = view { accessibilityId("send") }

// While the photo grid is open, Discord draws the message box's Send as this view.
private val GRID_SEND = view { accessibilityId("mk-send-fab") }
private val COMPOSER = view { accessibilityId("composer") }

// The + button opens the panel that holds Files, which Discord draws only while the panel is open.
private val PLUS = view { accessibilityId("composer.attachments") }
private val FILES = view {
    on("press")
    child(icon("ic_mana_attachment"))
}
private val WAITING_FILE = view {
    within(MESSAGE_BOX)
    offers("remove")
}

// Read under the lock `Views.all` holds, since Discord's thread changes the box's text.
private val DRAFT = view {
    matching(COMPOSER)
    has({ node: View -> (node.prop("value") as? WireValue.Bytes)?.text?.isNotEmpty() == true }, true)
}

// Discord hides a file behind a spoiler by this start of its name.
private const val SPOILER = "SPOILER_"
private val FAILED = """{"message":"Could not change the files of the message","code":0}""".toByteArray()

/**
 * Adds the files attached while editing a message to that message when the edit is saved.
 *
 * Discord keeps such files for the next message. Once the edit is saved, this presses Send for them and turns that
 * send into a PATCH of the edited message, so the upload keeps Discord's own progress and cancel.
 *
 * However an edit starts, Discord's own PATCH names its message. Discord sends none when the text stays as it was, so an
 * Edit Message tap also presses Copy Message Link, and the link Discord copies names the message. That link never
 * reaches the clipboard.
 */
fun addAttachmentsWhenEditing(switch: Switch) {
    followEdits()
    switch.gated {
        Views.on(EDIT_MESSAGE_ROW, "press") { edit, _ ->
            EditedMessage.onEditStart(edit)
            true
        }
        Views.edit(COMPOSER) { (prop("forceValue") as? WireValue.Record)?.let(EditedMessage::onTextSet) }
        Rest.on(EditMessage) { save ->
            EditedMessage.onSave(save)
            true
        }
    }
}

private val following = AtomicBoolean()

/**
 * Adds the hooks that carry a change of a message's files through, once for all features that start one. They act only
 * on a change that a feature started.
 */
internal fun followEdits() {
    if (!following.compareAndSet(false, true)) return
    Phoenix.ungated {
        Host.on(Clipboard.SetString) { copy -> EditedMessage.onCopied(copy.payload.decodeToString()) }
        Views.edit(BANNER_CONTENT) { if (EditedMessage.hidesBanner(parent!!.id)) hidden = true }
        Views.on(BANNER_CANCEL, "press") { _, _ ->
            EditedMessage.endEdit()
            true
        }
        listOf(SEND, GRID_SEND).forEach { button ->
            Views.on(button, "press") { _, _ ->
                EditedMessage.onSend()
                true
            }
        }
        Rest.on(CreateMessage) { request -> EditedMessage.passOn(request) }
        Views.edit(FILES) { EditedMessage.onFilesShown(this) }
        Host.edit(MediaPicker.Pick) { EditedMessage.onPick(it) }
        Host.onEvent(Picked) { EditedMessage.onPicked(it) }
    }
}

/** Follows one change of a message's files, from the tap that starts it to the PATCH that makes it. */
internal object EditedMessage {
    // Discord holds at most this many files on one message.
    private const val MAX_FILES = 10
    private const val READY_POLL_MS = 100L
    private const val READY_POLLS = 30

    // Discord mostly closes the panel after a pick, but draws it anew after the first one since it started.
    private const val PANEL_SETTLES_MS = 600L

    // Discord's ids, a send's nonce too, start with their time in milliseconds since 2015.
    private const val DISCORD_EPOCH_MS = 1_420_070_400_000L
    private const val ID_TIME_SHIFT = 22

    // Discord copies the link, shows its banner, opens its picker and makes a send's nonce within milliseconds of the press.
    private const val ANSWER_WITHIN_MS = 1_000L

    // Discord shows the banner for about 3 s, then redraws it once to dismiss it.
    private const val BANNER_SHOWS_MS = 10_000L

    // The message a copied link names.
    private data class Edited(val channelId: String, val messageId: String)

    /** The [edit] that an Edit Message tap started. Discord puts its text in the message box right after [at]. */
    private class Editing(val edit: Edited, val at: Long)

    /** A press of Copy Message Link, for an edit or to replace [file]. */
    private class Copying(val file: PressedFile?, val at: Long)

    /** The pick to replace [file]: [at] is when the patch pressed + or then Files, which the pick with this [id] answers. */
    private class Picking(val edit: Edited, val file: PressedFile, var at: Long) {
        var openedPanel = false
        var filesPressed = false
        var id: Int? = null
    }

    /** Files in the message box that [edit] gets once the patch sends them, in place of [replaced] or after those it has. */
    private class Armed(val edit: Edited, val replaced: PressedFile? = null)

    /** A send the patch pressed [at] this time. Its upload may take minutes, while the user sends and edits other messages. */
    private class Pressed(val files: Armed, val at: Long)

    /** The banner for the link the patch copied, hidden [until] then. Its [node] is null until Discord draws it. */
    private class CopiedBanner(val node: Int?, val until: Long)

    private val timer = Executors.newSingleThreadScheduledExecutor { runnable ->
        Thread(runnable, "bliola-edit-attachments").apply { isDaemon = true }
    }

    // The message of the last Edit Message tap, until its edit ends or another one may have started.
    @Volatile
    private var editing: Editing? = null

    // The last text Discord itself put in the message box, with its number. Discord numbers them anew in each chat.
    private var lastTextSet: WireValue.Record? = null

    @Volatile
    private var copying: Copying? = null

    // Used on the guest's thread alone.
    private var picking: Picking? = null

    @Volatile
    private var copiedBanner: CopiedBanner? = null

    // The timer thread clears it while Discord's thread may arm a newer edit.
    private val armed = AtomicReference<Armed?>()

    private val sending = CopyOnWriteArrayList<Pressed>()

    internal var clock: () -> Long = System::currentTimeMillis

    internal var schedule: (delayMs: Long, task: () -> Unit) -> Unit = ::onTimer

    /** Shows a short text over Discord. */
    internal var tell: (String) -> Unit = ::toast

    /** Presses Copy Message Link along with [edit], the Edit Message row, in the same frame so the sheet is still open. */
    fun onEditStart(edit: View) {
        endEdit()
        val copyLink = Views.all(COPY_LINK_ROW).firstOrNull() ?: return
        SameFrame.alsoSend(edit, copyLink)
        copying = Copying(null, clock())
    }

    /** Starts replacing [file], whose message's action sheet is open. Discord's picker opens once the link is copied. */
    fun onReplace(file: PressedFile) {
        endEdit()
        // The new file goes out with Send, which would take along whatever else the message box holds.
        if (bannerShown() || hasWaitingFiles() || Views.all(DRAFT).isNotEmpty()) return tell("Send or clear your draft first")
        val copyLink = Views.all(COPY_LINK_ROW).firstOrNull()
        if (copyLink == null || Views.all(PLUS).isEmpty()) return tell("Can't replace this attachment here")
        Views.send(copyLink, "press")
        copying = Copying(file, clock())
    }

    /** Presses [files], Discord's Files button, when a replacement waits for it. */
    fun onFilesShown(files: View) {
        val replacing = picking?.takeIf { !it.filesPressed && clock() - it.at <= ANSWER_WITHIN_MS } ?: return
        replacing.filesPressed = true
        replacing.at = clock()
        Views.send(files, "press")
    }

    /** Limits the pick that the patch opened to one file. */
    fun onPick(pick: MediaPicker.Pick) {
        val replacing = picking?.takeIf { it.filesPressed && it.id == null } ?: return
        if (clock() - replacing.at > ANSWER_WITHIN_MS) {
            picking = null
            return
        }
        replacing.id = pick.id
        pick.max = 1
    }

    /** Sends the [picked] file once it is in the message box. */
    fun onPicked(picked: Picked) {
        val replacing = picking?.takeIf { it.id == picked.id } ?: return
        picking = null
        // Discord answers with a list, which phoenix-runtime's own getter fails on. A cancelled pick has none.
        val files = picked.record.fields.values.firstNotNullOfOrNull { it as? WireValue.Array }?.items
        if (!files.isNullOrEmpty()) arm(Armed(replacing.edit, replacing.file))
        if (replacing.openedPanel) schedule(PANEL_SETTLES_MS, ::closePanel)
    }

    /** Takes the edited message from the link Discord copies, and returns false when the link stays off the clipboard. */
    fun onCopied(text: String): Boolean {
        val pressed = copying ?: return true
        copying = null
        val link = MESSAGE_LINK.find(text)
        if (link == null || clock() - pressed.at > ANSWER_WITHIN_MS) return true
        val (channelId, messageId) = link.destructured
        val edited = Edited(channelId, messageId)
        if (pressed.file == null) editing = Editing(edited, clock()) else pickReplacement(edited, pressed.file)
        copiedBanner = CopiedBanner(null, clock() + ANSWER_WITHIN_MS)
        return false
    }

    /** Whether the banner [node] is the one Discord shows for the link the patch copied. */
    fun hidesBanner(node: Int): Boolean {
        val banner = copiedBanner ?: return false
        if (clock() > banner.until) return false
        if (banner.node != null) return banner.node == node
        // Node ids start over when Discord re-creates its guest, so the id is only this banner's while it shows.
        copiedBanner = CopiedBanner(node, clock() + BANNER_SHOWS_MS)
        return true
    }

    /** Drops the edit or replacement in progress, unless the patch has already pressed Send for it. */
    fun endEdit() {
        editing = null
        copying = null
        picking = null
        armed.set(null)
    }

    /**
     * Forgets the Edit Message tap once Discord sets the text of the message box again, since a swipe may have started
     * the edit of another message. Every edit sets a [text] with a new number, and redraws bring the same one again.
     */
    fun onTextSet(text: WireValue.Record) {
        if (text == lastTextSet) return
        lastTextSet = text
        if (clock() - (editing ?: return).at > ANSWER_WITHIN_MS) editing = null
    }

    /** Arms the message that Discord's own [save] of an edit names when files wait in the message box. */
    fun onSave(save: EditMessage) {
        // Discord sends it while the box still shows the edit. Other changes, such as hiding embeds, carry no content.
        if (bannerShown() && hasWaitingFiles() && save.body.json.has("content")) arm(Armed(Edited(save.channelId, save.messageId)))
    }

    /** Arms the message of the Edit Message tap when Send saves it while files wait. [onSave] corrects it if need be. */
    fun onSend() {
        if (!bannerShown()) return endEdit()
        val edit = editing?.edit
        editing = null
        if (edit == null || !hasWaitingFiles()) return
        arm(Armed(edit))
    }

    /** Takes over a send the patch pressed, and returns false when it does so the send never reaches Discord. */
    fun passOn(request: CreateMessage): Boolean {
        if (sending.isEmpty()) return true
        val send = request.request
        val body = runCatching { JSONObject(send.payload.decodeToString()) }.getOrNull() ?: return true
        val nonce = body.optString("nonce").toLongOrNull() ?: return true
        val madeAt = (nonce ushr ID_TIME_SHIFT) + DISCORD_EPOCH_MS
        val pressed = sending.lastOrNull { madeAt - it.at in 0..ANSWER_WITHIN_MS } ?: return true
        val target = pressed.files
        val uploads = body.optJSONArray("attachments")
        // Only a plain send of files belongs to the edit; a reply carries a message reference.
        if (uploads == null || uploads.length() == 0 || body.optString("content").isNotEmpty() ||
            body.has("message_reference")
        ) return true
        val (channelId, messageId) = target.edit
        if (request.channelId != channelId) {
            // Passing it on would post the files in a chat they are not for.
            send.respond(502, FAILED)
            return false
        }

        // Discord serves the single-message route to bots only, so the message is read with `around`.
        Rest.get(ListMessages, channelId, query = mapOf("around" to messageId, "limit" to "1"))
            .thenCompose { read ->
                val message = read.body.first { it.id == messageId }
                val added = (0 until uploads.length()).map(uploads::getJSONObject)
                val replaced = target.replaced?.let {
                    checkNotNull(it.among(message.attachments)) { "cannot tell which attachment to replace" }
                }
                if (replaced == null && message.attachments.size + added.size > MAX_FILES) {
                    // The files go out as a new message, as they would without the patch.
                    Rest.send(CreateMessage, CreateMessage.Body(body), channelId)
                } else {
                    if (replaced?.filename?.startsWith(SPOILER) == true) {
                        added.forEach { it.put("filename", SPOILER + it.getString("filename").removePrefix(SPOILER)) }
                    }
                    val attachments = message.attachments.flatMap { kept ->
                        if (kept.id == replaced?.id) added else listOf(JSONObject().put("id", kept.id))
                    } + if (replaced == null) added else emptyList()
                    val edit = JSONObject().put("attachments", JSONArray(attachments))
                    Rest.send(EditMessage, EditMessage.Body(edit), channelId, messageId)
                }
            }
            .whenComplete { sent, error ->
                if (error != null) {
                    // A retry sends the same nonce, so the press stays.
                    send.respond(502, FAILED)
                } else {
                    sending -= pressed
                    // The send's nonce lets Discord swap its pending bubble for the edited or new message.
                    val message = sent.body.json
                    body.opt("nonce")?.let { message.put("nonce", it) }
                    send.respond(200, message.toString().toByteArray())
                }
            }
        return false
    }

    internal fun resetForTest() {
        endEdit()
        sending.clear()
        copiedBanner = null
        lastTextSet = null
        clock = System::currentTimeMillis
        schedule = ::onTimer
        tell = ::toast
    }

    private fun pickReplacement(edit: Edited, file: PressedFile) {
        val replacing = Picking(edit, file, clock())
        picking = replacing
        val files = Views.all(FILES).firstOrNull()
        if (files != null) return onFilesShown(files)
        replacing.openedPanel = true
        togglePanel()
    }

    private fun togglePanel() {
        Views.all(PLUS).firstOrNull()?.let { Views.send(it, "press") }
    }

    // A press of + would open a panel that Discord has closed itself.
    private fun closePanel() {
        if (Views.all(FILES).isNotEmpty()) togglePanel()
    }

    private fun arm(token: Armed) {
        armed.set(token)
        sendFilesOnceReady(token, READY_POLLS)
    }

    private fun sendFilesOnceReady(token: Armed, pollsLeft: Int) {
        schedule(READY_POLL_MS) {
            // An edit first has to end, and a replacement has to reach the message box.
            val ready = if (token.replaced == null) !bannerShown() else hasWaitingFiles()
            when {
                // A cancel, a new edit, another Save or another replacement ended this one.
                armed.get() !== token -> Unit
                !ready -> if (pollsLeft > 0) sendFilesOnceReady(token, pollsLeft - 1) else disarm(token)
                // Send would take along a draft or reply now in the box, so the files wait for the user instead.
                !hasWaitingFiles() || bannerShown() || Views.all(DRAFT).isNotEmpty() -> disarm(token)
                else -> {
                    disarm(token)
                    Views.all(SEND).firstOrNull()?.let { send ->
                        sending += Pressed(token, clock())
                        Views.send(send, "press", WireValue.Record())
                    }
                }
            }
        }
    }

    private fun disarm(token: Armed) {
        armed.compareAndSet(token, null)
    }

    private fun onTimer(delayMs: Long, task: () -> Unit) {
        timer.schedule(task, delayMs, TimeUnit.MILLISECONDS)
    }

    // The guest's thread, which takes the taps, has the looper a toast needs.
    private fun toast(text: String) = Toast.makeText(application, text, Toast.LENGTH_SHORT).show()

    private fun bannerShown() = Views.all(BANNER_CANCEL).isNotEmpty()

    private fun hasWaitingFiles() = Views.all(WAITING_FILE).isNotEmpty()
}
