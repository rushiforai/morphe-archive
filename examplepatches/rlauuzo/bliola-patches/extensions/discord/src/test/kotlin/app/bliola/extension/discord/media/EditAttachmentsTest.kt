// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.media

import app.bliola.extension.discord.phoenix.FakeDiscord
import app.bliola.extension.discord.phoenix.OwnCalls
import app.bliola.extension.discord.phoenix.RowOrder
import app.bliola.extension.discord.phoenix.SameFrame
import app.bliola.extension.discord.phoenix.ViewBatch
import app.bliola.extension.discord.settings.Applies
import app.bliola.extension.discord.settings.Switch
import app.bliola.extension.discord.settings.SwitchBoard
import app.reseam.discord.phoenix.Phoenix
import app.reseam.discord.phoenix.WireValue
import app.reseam.discord.phoenix.host.Clipboard
import app.reseam.discord.phoenix.host.Host
import app.reseam.discord.phoenix.host.MediaPicker
import app.reseam.discord.phoenix.host.Networking
import app.reseam.discord.phoenix.host.event.Http
import app.reseam.discord.phoenix.host.event.Picked
import app.reseam.discord.phoenix.ui.View
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.on
import app.reseam.discord.phoenix.ui.record
import app.reseam.discord.phoenix.ui.view
import app.reseam.discord.phoenix.wire
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.json.JSONArray
import org.json.JSONObject
import org.junit.BeforeClass

private const val EDIT_NODE = 1
private const val COPY_LINK_NODE = 2
private const val SEND_NODE = 5
private const val FILES_NODE = 6
private const val PLUS_NODE = 9
private const val REPLACE_LABEL = "Replace Attachment"
private const val SEND_ID = 7
private const val PICK_ID = 70
private const val MESSAGES = "https://discord.com/api/v9/channels/500/messages"

class EditAttachmentsTest {
    private val tasks = ArrayDeque<() -> Unit>()

    /** The requests the patch made on its own, in order. */
    private val requests = mutableListOf<Networking.Request>()
    private val answers = mutableListOf<Http>()

    private val clipboard = mutableListOf<String>()
    private var messageOnServer = """{"id":"2001","content":"hi","attachments":[{"id":"81","filename":"old.jpg"}]}"""
    private var patchStatus = 200
    private val told = mutableListOf<String>()
    private var now = 1_797_000_000_000L
    private var closePanel: (() -> Unit)? = null

    /** The rows of the group with Edit Message, as drawn. */
    private var drawnRows = emptyList<Int?>()

    @BeforeTest
    fun setUp() {
        current = this
        board.set(attachSwitch, true)
        EditedMessage.resetForTest()
        Views.reset()
        EditedMessage.schedule = { delay, task -> if (delay == 600L) closePanel = task else tasks += task }
        EditedMessage.tell = { told += it }
        EditedMessage.clock = { now }
    }

    @AfterTest
    fun tearDown() {
        current = null
        EditedMessage.resetForTest()
    }

    @Test
    fun `sends the files waiting after an edit and adds them to the edited message`() {
        save()

        runNextTask()
        val presses = pressesSent()
        messageBox(editing = false, waitingFiles = 1)
        runNextTask()
        assertEquals(listOf(SEND_NODE), presses())

        val (forwarded, reply) = sendFiles(content = "")
        assertFalse(forwarded, "The send of the waiting files must not create a new message")
        val (read, patch) = requests
        assertEquals("GET", read.method)
        assertTrue(read.url.startsWith("$MESSAGES?"), read.url)
        assertTrue("around=2001" in read.url && "limit=1" in read.url, read.url)
        assertEquals("PATCH" to "$MESSAGES/2001", patch.method to patch.url)
        val attachments = JSONObject(patch.payload.decodeToString()).getJSONArray("attachments")
        assertEquals(listOf("81", "0"), (0 until attachments.length()).map { attachments.getJSONObject(it).getString("id") })
        assertEquals("up/new.jpg", attachments.getJSONObject(1).getString("uploaded_filename"))

        assertEquals(200, assertNotNull(reply).status)
        val answered = JSONObject(reply.payload.decodeToString())
        assertEquals("2001", answered.getString("id"))
        assertEquals(nonce(now), answered.getString("nonce"))
    }

    @Test
    fun `adds the files to the message Discord saves when no menu started its edit`() {
        messageBox(editing = true, waitingFiles = 1)
        assertTrue(savesEdit("2001"), "Discord must get its own save")
        assertFilesJoin("2001")
    }

    @Test
    fun `adds the files to the message Discord saves when a swipe moved the edit there`() {
        startEditing("2002")
        messageBox(editing = true, waitingFiles = 1)
        fire(send(), "press")
        savesEdit("2001")
        // The press armed 2002 before Discord's save corrected it.
        runNextTask()
        assertFilesJoin("2001")
    }

    @Test
    fun `adds no files to a message whose edit a swipe replaced without changing the text`() {
        startEditing("2002")
        messageBox(editing = true, waitingFiles = 0, textSet = 1)
        now += 5_000
        messageBox(editing = true, waitingFiles = 1, textSet = 2)
        fire(send(), "press")
        assertTrue(tasks.isEmpty())
    }

    @Test
    fun `adds no files to a message once another chat's text with the same number is in the box`() {
        startEditing("2002")
        messageBox(editing = true, waitingFiles = 0, text = "first", textSet = 1)
        now += 5_000
        messageBox(editing = true, waitingFiles = 1, text = "second", textSet = 1)
        fire(send(), "press")
        assertTrue(tasks.isEmpty())
    }

    @Test
    fun `adds the files when Discord draws the text it set for the edit again`() {
        startEditing("2001")
        messageBox(editing = true, waitingFiles = 0, textSet = 1)
        now += 5_000
        messageBox(editing = true, waitingFiles = 1, textSet = 1)
        fire(send(), "press")
        assertFilesJoin("2001")
    }

    @Test
    fun `leaves waiting files alone when Discord hides a message's embeds`() {
        messageBox(editing = true, waitingFiles = 1)
        assertTrue(savesEdit("2001", """{"flags":4}"""))
        assertTrue(tasks.isEmpty())
    }

    @Test
    fun `leaves files for a new message alone when Discord saves an edit after it closed`() {
        messageBox(editing = false, waitingFiles = 1)
        assertTrue(savesEdit("2001"))
        assertTrue(tasks.isEmpty())
    }

    @Test
    fun `presses Copy Message Link along with Edit Message and keeps the link it copies off the clipboard`() {
        assertEquals(listOf(COPY_LINK_NODE, EDIT_NODE), startEditing("2001"))
        assertEquals(emptyList(), clipboard)
    }

    @Test
    fun `lets copies the patch did not ask for reach the clipboard`() {
        copyLink(link("1999"))
        startEditing("2001")
        copyLink(link("2002"))

        assertEquals(listOf(link("1999"), link("2002")), clipboard)
    }

    @Test
    fun `takes no message from a link copied long after the Edit Message tap`() {
        tapEdit()
        now += 2_000
        copyLink(link("2001"))
        assertEquals(listOf(link("2001")), clipboard)

        messageBox(editing = true, waitingFiles = 1)
        fire(send(), "press")
        assertTrue(tasks.isEmpty())
    }

    @Test
    fun `leaves the files to Discord when the action sheet has no Copy Message Link`() {
        assertEquals(listOf(EDIT_NODE), tapEdit(copyLinkRow = false))

        messageBox(editing = true, waitingFiles = 1)
        fire(send(), "press")
        assertTrue(tasks.isEmpty())
    }

    @Test
    fun `hides the banner Discord shows for the link it copied and no other`() {
        assertFalse(bannerHidden(50))

        startEditing("2001")
        assertTrue(bannerHidden(51))
        now += 2_000
        assertFalse(bannerHidden(52))
    }

    @Test
    fun `keeps the copied link's banner hidden while it shows, and no longer`() {
        startEditing("2001")
        assertTrue(bannerHidden(51))
        // Discord redraws the banner about 3 s later to dismiss it.
        now += 3_000
        Views.reset()
        assertTrue(bannerHidden(51))
        // After Discord re-creates its guest, node ids start over and a later banner can get the same one.
        now += 600_000
        Views.reset()
        assertFalse(bannerHidden(51))
    }

    @Test
    fun `leaves the files waiting when a draft comes back into the message box`() {
        save()

        val presses = pressesSent()
        messageBox(editing = false, waitingFiles = 1, text = "draft")
        runNextTask()
        assertEquals(emptyList(), presses())

        assertTrue(sendFiles(content = "").first)
        assertEquals(emptyList(), requests)
    }

    @Test
    fun `lets sends through when no edit left files waiting`() {
        startEditing("2001")
        messageBox(editing = true, waitingFiles = 0)
        fire(send(), "press")

        assertTrue(tasks.isEmpty())
        assertTrue(sendFiles(content = "").first)
        assertEquals(emptyList(), requests)
    }

    @Test
    fun `lets the send through when a draft went out with it`() {
        saveAndLetPatchSend()

        assertTrue(sendFiles(content = "a caption").first)
        assertEquals(emptyList(), requests)
    }

    @Test
    fun `adds files whose upload takes minutes while the user sends and edits other messages`() {
        saveAndLetPatchSend()
        val pressedAt = now

        now += 60_000
        messageBox(editing = false, waitingFiles = 1)
        fire(send(), "press")
        assertTrue(sendFiles(content = "").first, "The user's own files are a new message")
        now += 60_000
        messageBox(editing = false, waitingFiles = 1, photoGrid = true)
        fire(Views.all(view { accessibilityId("mk-send-fab") }).single(), "press")
        now += 60_000
        startEditing("2002")
        assertEquals(emptyList(), requests)

        assertFalse(sendFiles(content = "", pressedAt = pressedAt).first)
        assertEquals("PATCH" to "$MESSAGES/2001", requests.last().let { it.method to it.url })
    }

    @Test
    fun `adds each of several uploads to its own message in whatever order they are done`() {
        val pressedAt = listOf("2001", "2002", "2003").associateWith { id ->
            now += 20_000
            startEditing(id)
            messageBox(editing = true, waitingFiles = 1)
            fire(send(), "press")
            messageBox(editing = false, waitingFiles = 1)
            runNextTask()
            now
        }
        // The middle one first, so neither the oldest nor the newest press will do.
        val done = listOf("2002", "2003", "2001")
        done.forEach { id ->
            messageOnServer = """{"id":"$id","attachments":[]}"""
            assertFalse(sendFiles(content = "", pressedAt = pressedAt.getValue(id)).first)
        }
        assertEquals(done.map { "$MESSAGES/$it" }, requests.filter { it.method == "PATCH" }.map { it.url })
    }

    @Test
    fun `adds the files on a retry of a failed send, and only once`() {
        saveAndLetPatchSend()
        val pressedAt = now
        patchStatus = 500
        assertEquals(502, assertNotNull(sendFiles(content = "").second).status)

        now += 30_000
        patchStatus = 200
        assertFalse(sendFiles(content = "", pressedAt = pressedAt).first)
        assertEquals(listOf("GET", "PATCH", "GET", "PATCH"), requests.map { it.method })
        assertTrue(sendFiles(content = "", pressedAt = pressedAt).first)
    }

    @Test
    fun `fails the send instead of posting the files when the message is gone`() {
        saveAndLetPatchSend()
        messageOnServer = """{"id":"2002","attachments":[]}"""

        val (forwarded, reply) = sendFiles(content = "")

        assertFalse(forwarded)
        assertEquals(502, assertNotNull(reply).status)
        assertEquals(listOf("GET"), requests.map { it.method })
    }

    @Test
    fun `fails the send instead of posting the files when Discord rejects the edit`() {
        saveAndLetPatchSend()
        patchStatus = 400

        val (forwarded, reply) = sendFiles(content = "")

        assertFalse(forwarded)
        assertEquals(502, assertNotNull(reply).status)
        assertEquals(listOf("GET", "PATCH"), requests.map { it.method })
    }

    @Test
    fun `sends nothing for an edit that was cancelled after Save`() {
        save()
        fire(Views.all(view { accessibilityId("composer.context.cancel") }).single(), "press")

        val presses = pressesSent()
        messageBox(editing = false, waitingFiles = 1)
        runNextTask()

        assertEquals(emptyList(), presses())
        assertTrue(sendFiles(content = "").first)
    }

    @Test
    fun `presses Send once when Save is tapped twice`() {
        save()
        fire(send(), "press")

        assertEquals(1, tasks.size)
    }

    @Test
    fun `leaves a reply with a file to Discord after an edit was left open`() {
        startEditing("2001")
        // A reply's banner shows the same cancel button as an edit's.
        messageBox(editing = true, waitingFiles = 1)
        fire(send(), "press")

        assertTrue(sendFiles(content = "", replyTo = "1999").first)

        val presses = pressesSent()
        messageBox(editing = false, waitingFiles = 0)
        runNextTask()
        assertEquals(emptyList(), presses())
        assertTrue(sendFiles(content = "").first)
        assertEquals(emptyList(), requests)
    }

    @Test
    fun `leaves sends alone while the switch is off`() {
        board.set(attachSwitch, false)
        save()

        assertTrue(tasks.isEmpty())
        assertTrue(sendFiles(content = "").first)
    }

    @Test
    fun `adds the files when they fill the edited message up to ten`() {
        messageOnServer = messageWithFiles(id = "2001", count = 9).toString()
        saveAndLetPatchSend()

        assertFalse(sendFiles(content = "").first)
        assertEquals(listOf("GET", "PATCH"), requests.map { it.method })
        assertEquals(10, JSONObject(requests[1].payload.decodeToString()).getJSONArray("attachments").length())
    }

    @Test
    fun `leaves a later send of the user's alone when the patch's own send never came`() {
        saveAndLetPatchSend()
        now += 5_000
        // The user cancels the upload, so the send the patch pressed never comes. Then they send a new file.
        messageBox(editing = false, waitingFiles = 1)
        fire(send(), "press")

        assertTrue(sendFiles(content = "").first)
        assertEquals(emptyList(), requests)
    }

    @Test
    fun `adds files to an edit that is saved from the photo grid without a change of its text`() {
        startEditing("2001")
        messageBox(editing = true, waitingFiles = 1, photoGrid = true)
        fire(Views.all(view { accessibilityId("mk-send-fab") }).single(), "press")
        messageBox(editing = false, waitingFiles = 1)
        val pressedAt = now
        runNextTask()

        assertFalse(sendFiles(content = "", pressedAt = pressedAt).first)
        assertEquals("PATCH" to "$MESSAGES/2001", requests.last().let { it.method to it.url })
    }

    @Test
    fun `leaves a later send from the photo grid alone when the patch's own send never came`() {
        saveAndLetPatchSend()
        now += 5_000
        messageBox(editing = false, waitingFiles = 1, photoGrid = true)
        fire(Views.all(view { accessibilityId("mk-send-fab") }).single(), "press")

        assertTrue(sendFiles(content = "").first)
        assertEquals(emptyList(), requests)
    }

    @Test
    fun `posts the files as a new message when they would take the edited message past ten`() {
        messageOnServer = messageWithFiles(id = "2001", count = 10).toString()
        saveAndLetPatchSend()

        val (forwarded, reply) = sendFiles(content = "")
        assertFalse(forwarded)
        assertEquals(listOf("GET", "POST $MESSAGES"), requests.map { if (it.method == "GET") it.method else "${it.method} ${it.url}" })
        val posted = JSONObject(requests[1].payload.decodeToString())
        assertEquals("up/new.jpg", posted.getJSONArray("attachments").getJSONObject(0).getString("uploaded_filename"))
        assertEquals(200, assertNotNull(reply).status)
        assertEquals(nonce(now), JSONObject(reply.payload.decodeToString()).getString("nonce"))
    }

    @Test
    fun `replaces the long-pressed file of an album in its place with one picked file`() {
        messageOnServer = album("image/jpeg", "image/png", "video/mp4")
        longPressFile(files = 3, pressed = 1)
        assertEquals(1, replaceAndPick())
        stageAndLetPatchSend()

        val (forwarded, reply) = sendFiles(content = "")
        assertFalse(forwarded, "The send of the replacement must not create a new message")
        assertEquals(listOf("90", "0", "92"), patchedIds())
        assertEquals(200, assertNotNull(reply).status)
        assertEquals(emptyList(), clipboard)
    }

    @Test
    fun `replaces a file whose upload takes minutes while the user sends another`() {
        longPressFile(files = 1, pressed = 0)
        replaceAndPick()
        stageAndLetPatchSend()
        val pressedAt = now
        now += 300_000
        messageBox(editing = false, waitingFiles = 1)
        fire(send(), "press")
        assertTrue(sendFiles(content = "").first)
        assertFalse(sendFiles(content = "", pressedAt = pressedAt).first)
        assertEquals(listOf("0"), patchedIds())
    }

    @Test
    fun `tells the file by the link it shows when the message has files that show no photo`() {
        messageOnServer = album("application/pdf", "image/png")
        longPressFile(files = 1, pressed = 0, link = "https://media.discordapp.net/attachments/500/91/b.png")
        replaceAndPick()
        stageAndLetPatchSend()
        sendFiles(content = "")
        assertEquals(listOf("90", "0"), patchedIds())
    }

    @Test
    fun `replaces nothing when the message has files that the position leaves out`() {
        messageOnServer = album("application/pdf", "image/png")
        longPressFile(files = 1, pressed = 0)
        replaceAndPick()
        stageAndLetPatchSend()
        val (forwarded, reply) = sendFiles(content = "")
        assertFalse(forwarded)
        assertEquals(502, assertNotNull(reply).status)
        assertEquals(listOf("GET"), requests.map { it.method })
    }

    @Test
    fun `keeps the spoiler of the file it replaces`() {
        messageOnServer = """{"id":"2001","attachments":[{"id":"81","filename":"SPOILER_old.jpg"}]}"""
        longPressFile(files = 1, pressed = 0)
        replaceAndPick()
        stageAndLetPatchSend()
        sendFiles(content = "")
        assertEquals("SPOILER_new.jpg", patchedFiles().getJSONObject(0).getString("filename"))
    }

    @Test
    fun `leaves a later pick alone when Discord's picker never opened`() {
        longPressFile(files = 1, pressed = 0)
        pressReplace()
        copyLink(link("2001"))
        panel()
        now += 5_000
        assertEquals(10, pick())
        answerPick()
        assertEquals(0, tasks.size)
    }

    @Test
    fun `closes the panel it opened when Discord leaves it open`() {
        longPressFile(files = 1, pressed = 0)
        replaceAndPick()
        val presses = pressesSent()
        closePanel!!()
        assertEquals(listOf(PLUS_NODE), presses())
    }

    @Test
    fun `does not open the panel again when Discord closed it`() {
        longPressFile(files = 1, pressed = 0)
        replaceAndPick()
        messageBox(editing = false, waitingFiles = 1)
        val presses = pressesSent()
        closePanel!!()
        assertEquals(emptyList(), presses())
    }

    @Test
    fun `leaves a panel open that the user had opened`() {
        longPressFile(files = 1, pressed = 0, box = { messageBox(editing = false, waitingFiles = 0); panel() })
        pressReplace()
        val presses = pressesSent()
        copyLink(link("2001"))
        assertEquals(listOf(FILES_NODE), presses())
        assertEquals(1, pick())
        answerPick()
        assertEquals(null, closePanel)
    }

    @Test
    fun `puts Replace under Modify Attachment`() {
        longPressFile(files = 1, pressed = 0)
        assertEquals(listOf(302, 306, replaceRow(), COPY_LINK_NODE), drawnRows)
    }

    @Test
    fun `puts Replace under Edit Message in a menu without Modify Attachment`() {
        longPressFile(files = 1, pressed = 0, modify = false)
        assertEquals(listOf(302, replaceRow(), COPY_LINK_NODE), drawnRows)
    }

    @Test
    fun `separates Replace as the menu separates its rows`() {
        longPressFile(files = 1, pressed = 0, separated = true)
        val separator = rendered.entries.single { it.value["accessibilityId"] == wire("bliola.message.replace_attachment.separator") }.key
        assertEquals(listOf(302, 310, 306, separator, replaceRow(), 311, COPY_LINK_NODE), drawnRows)
    }

    @Test
    fun `waits for no file after a cancelled pick, and still closes the panel`() {
        longPressFile(files = 1, pressed = 0)
        replaceAndPick(picked = 0)
        assertEquals(0, tasks.size)
        assertNotNull(closePanel)
    }

    @Test
    fun `sends nothing when a reply or an edit starts before the file is in the message box`() {
        longPressFile(files = 1, pressed = 0)
        replaceAndPick()
        messageBox(editing = true, waitingFiles = 1)
        val presses = pressesSent()
        runNextTask()
        assertEquals(emptyList(), presses())
    }

    @Test
    fun `fails its own send in another channel instead of posting the file there`() {
        saveAndLetPatchSend()
        val (forwarded, reply) = sendFiles(content = "", channel = "600")
        assertFalse(forwarded)
        assertEquals(502, assertNotNull(reply).status)
        assertEquals(emptyList(), requests)
    }

    @Test
    fun `knows its send by the nearest press`() {
        saveAndLetPatchSend()
        now += 300
        startEditing("2002")
        messageBox(editing = true, waitingFiles = 1)
        fire(send(), "press")
        messageBox(editing = false, waitingFiles = 1)
        runNextTask()

        messageOnServer = """{"id":"2002","attachments":[]}"""
        assertFalse(sendFiles(content = "").first)
        assertEquals("PATCH" to "$MESSAGES/2002", requests.last().let { it.method to it.url })
    }

    @Test
    fun `offers no Replace in a menu that the long press did not open`() {
        longPressFile(files = 1, pressed = 0)
        assertNotNull(replaceRow())
        messageBox(editing = false, waitingFiles = 0)
        sheet(menu = 341)
        assertEquals(null, replaceRow())
    }

    @Test
    fun `offers no Replace when the menu's rows show another icon`() {
        longPressFile(files = 1, pressed = 0, pencil = "ic_mana_other")
        assertEquals(null, replaceRow())
    }

    @Test
    fun `never moves Replace to the top when the row above it goes`() {
        longPressFile(files = 1, pressed = 0)
        val bytes = ViewBatch().children(305, listOf(302, COPY_LINK_NODE)).bytes()
        val drawn = ViewBatch.children(RowOrder.apply(Views.render(bytes, bytes.size)), 305)
        assertEquals(302, drawn.first(), "$drawn")
    }

    @Test
    fun `leaves later files to Discord when it refuses the picked file`() {
        longPressFile(files = 1, pressed = 0)
        replaceAndPick()
        assertEquals(1, tasks.size)
        while (tasks.isNotEmpty()) runNextTask()
        val (forwarded, _) = sendFiles(content = "")
        assertTrue(forwarded)
        assertEquals(emptyList(), requests)
    }

    @Test
    fun `leaves a pick of the user's own alone when Discord never opened the patch's`() {
        longPressFile(files = 1, pressed = 0)
        pressReplace()
        copyLink(link("2001"))
        now += 5_000
        val presses = pressesSent()
        panel()
        assertEquals(emptyList(), presses(), "The user opened this panel")
        assertEquals(10, pick())
        answerPick()
        assertEquals(0, tasks.size)
    }

    @Test
    fun `opens no picker while the message box holds a draft, a file or a reply`() {
        listOf<() -> Unit>(
            { messageBox(editing = false, waitingFiles = 0, text = "half a message") },
            { messageBox(editing = false, waitingFiles = 1) },
            { messageBox(editing = true, waitingFiles = 0) }
        ).forEach { box ->
            longPressFile(files = 1, pressed = 0, box = box)
            assertEquals(emptyList(), pressReplace())
        }
        assertEquals(List(3) { "Send or clear your draft first" }, told)
    }

    @Test
    fun `offers Replace only when the press names one file`() {
        longPressFile(files = 2, pressed = null)
        assertEquals(null, replaceRow())
        longPressFile(files = 1, pressed = null)
        assertNotNull(replaceRow())
        longPressFile(files = 0, pressed = null)
        assertEquals(null, replaceRow())
    }

    /** Message 2001 with files 90, 91 and so on of these [types]. */
    private fun album(vararg types: String) = JSONObject()
        .put("id", "2001")
        .put("attachments", JSONArray(types.mapIndexed { i, type ->
            JSONObject().put("id", "9$i").put("filename", "file$i").put("content_type", type)
        })).toString()

    /**
     * Long-presses the photo at position [pressed] of message 2001, or its row when null, in a chat that shows [files]
     * of its files, then draws the action sheet. The views are as Discord 358.15 drew them on a phone: the pressed view
     * has no id, holds the image two levels down, and only its row is known by name.
     */
    private fun longPressFile(
        files: Int,
        pressed: Int?,
        link: String? = null,
        modify: Boolean = true,
        separated: Boolean = false,
        pencil: String = "ic_mana_pencil",
        box: () -> Unit = { messageBox(editing = false, waitingFiles = 0) }
    ) {
        box()
        val longPress = WireValue.Array(listOf(wire("longPress")))
        val photos = (0 until files).map { 210 + it }
        val batch = ViewBatch()
            .create(200, "list", mapOf("on" to WireValue.Array(listOf(wire("rowLongPress"))), "first" to wire(0)))
            .create(201, "view", mapOf("accessibilityId" to wire("message-row")))
            .create(202, "image", mapOf("uri" to wire("https://cdn.discordapp.com/avatars/1/a.webp")))
            .create(203, "view", emptyMap())
        photos.forEachIndexed { i, photo ->
            batch.create(photo, "stack", mapOf("on" to longPress))
                .create(photo + 10, "stack", emptyMap())
                .create(photo + 20, "image", mapOf("uri" to wire(link ?: "picked://p$i")))
                .children(photo + 10, listOf(photo + 20))
                .children(photo, listOf(photo + 10))
        }
        val bytes = batch.children(203, photos).children(201, listOf(202, 203)).children(200, listOf(201)).bytes()
        Views.render(bytes, bytes.size)
        if (pressed != null) {
            fire(Views.all(view { kind("stack"); on("longPress") })[pressed], "longPress")
        } else {
            fire(Views.all(view { kind("list") }).single(), "rowLongPress", record("index" to wire(0)))
        }
        sheet(modify, separated, pencil)
    }

    /** The action sheet of a message of your own, with or without Modify Attachment and views between its rows. */
    private fun sheet(modify: Boolean = true, separated: Boolean = false, pencil: String = "ic_mana_pencil", menu: Int = 340) {
        val button = wire("button")
        val batch = ViewBatch()
            .create(menu, "sheet", emptyMap())
            .create(300, "view", mapOf("accessibilityId" to wire("message.actions.root")))
            .create(301, "view", emptyMap())
            .create(305, "view", emptyMap())
            .create(COPY_LINK_NODE, "view", mapOf("accessibilityId" to wire("message.actions.copy_link"), "role" to button, "on" to presses))
        fun pencilRow(node: Int, id: String) = batch
            .create(node, "view", mapOf("accessibilityId" to wire(id), "role" to button, "on" to presses))
            .create(node + 20, "image", mapOf("uri" to wire("res://$pencil")))
            .create(node + 30, "text", mapOf("text" to wire(id)))
            .children(node, listOf(node + 20, node + 30))
        pencilRow(302, "message.actions.edit")
        // Its id is its label, in the user's language.
        if (modify) pencilRow(306, "Anhang bearbeiten")
        var rows = listOfNotNull(302, 306.takeIf { modify }, COPY_LINK_NODE)
        if (separated) {
            (310..311).forEach { batch.create(it, "view", emptyMap()) }
            rows = listOf(302, 310, 306, 311, COPY_LINK_NODE)
        }
        val bytes = batch.children(305, rows).children(301, listOf(305)).children(300, listOf(301)).children(menu, listOf(300)).bytes()
        val drawn = RowOrder.apply(Views.render(bytes, bytes.size))
        rendered = ViewBatch.props(drawn)
        drawnRows = ViewBatch.children(drawn, 305)
    }

    private var rendered = emptyMap<Int, Map<String, WireValue>>()

    private fun replaceRow(): Int? =
        rendered.entries.firstOrNull { it.value["accessibilityId"] == wire("bliola.message.replace_attachment") }?.key

    /** Taps Replace Attachment, and returns the views Phoenix is told were pressed. */
    private fun pressReplace(): List<Int> {
        assertTrue(rendered.values.any { it["text"] == wire(REPLACE_LABEL) }, "The menu lacks Replace Attachment")
        val presses = pressesSent()
        Views.emit(Views.all(view { accessibilityId("bliola.message.replace_attachment") }).single(), "press")
        return presses()
    }

    /** Taps Replace Attachment through to Discord's picker, which answers, and returns the files it lets the user pick. */
    private fun replaceAndPick(picked: Int = 1): Int? {
        assertEquals(listOf(COPY_LINK_NODE), pressReplace())
        val presses = pressesSent()
        copyLink(link("2001"))
        assertEquals(listOf(PLUS_NODE), presses())
        panel()
        assertEquals(listOf(PLUS_NODE, FILES_NODE), presses())
        val max = pick()
        answerPick(picked)
        return max
    }

    /** Discord draws the panel that the + button opens. */
    private fun panel() {
        val bytes = ViewBatch()
            .create(FILES_NODE, "view", mapOf("on" to presses))
            .create(8, "image", mapOf("uri" to wire("res://ic_mana_attachment")))
            .children(FILES_NODE, listOf(8))
            .bytes()
        Views.render(bytes, bytes.size)
    }

    /** Discord opens its picker for up to ten files. Returns the limit that Android gets. */
    private fun pick(): Int? {
        val frame = FakeDiscord.phoenixCall(MediaPicker.Pick, MediaPicker.Pick(id = PICK_ID, kind = "files", max = 10))
        return OwnCalls.pick(assertNotNull(Host.invoke(frame))).max
    }

    /** Android's picker closes with [files] picked files, or none after a cancel. Discord answers with a list of them. */
    private fun answerPick(files: Int = 1) {
        lateinit var answer: ByteArray
        Phoenix.connect(enqueue = { answer = it }, call = { })
        val list = WireValue.Array(List(files) { WireValue.Record() })
        // phoenix-runtime writes a number where Discord has the list.
        val fields = Picked(id = PICK_ID, files = 0).record.fields.mapValues { (_, value) -> if (value == wire(0)) list else value }.toMutableMap()
        Host.send(Picked(WireValue.Record(fields)))
        FakeDiscord.deliver(answer)
    }

    /** Discord puts the picked file in the message box, and the patch presses Send. */
    private fun stageAndLetPatchSend() {
        val presses = pressesSent()
        runNextTask()
        assertEquals(emptyList(), presses(), "Send must wait for the file")
        messageBox(editing = false, waitingFiles = 1)
        runNextTask()
        assertEquals(listOf(SEND_NODE), presses())
    }

    private fun patchedFiles(): JSONArray =
        JSONObject(requests.single { it.method == "PATCH" }.payload.decodeToString()).getJSONArray("attachments")

    private fun patchedIds() = patchedFiles().let { files -> (0 until files.length()).map { files.getJSONObject(it).getString("id") } }

    /** Taps Edit Message for 2001, then Save with a file waiting in the message box. */
    private fun save() {
        startEditing("2001")
        messageBox(editing = true, waitingFiles = 1)
        fire(send(), "press")
    }

    /** Whether Discord's server gets the PATCH that Phoenix saves an edit of [messageId] with. */
    private fun savesEdit(messageId: String, body: String = """{"content":"new text"}"""): Boolean {
        val request = Networking.Request(8, "PATCH", "$MESSAGES/$messageId", listOf("Authorization" to "token"), payload = body.toByteArray())
        return Host.invoke(FakeDiscord.phoenixCall(Networking.Request, request)) != null
    }

    /** Edit mode closes, and the waiting file goes to [messageId]. */
    private fun assertFilesJoin(messageId: String) {
        messageOnServer = """{"id":"$messageId","attachments":[]}"""
        messageBox(editing = false, waitingFiles = 1)
        val presses = pressesSent()
        runNextTask()
        assertEquals(listOf(SEND_NODE), presses())
        assertFalse(sendFiles(content = "").first)
        assertEquals("PATCH" to "$MESSAGES/$messageId", requests.last().let { it.method to it.url })
    }

    /** Saves an edit of 2001 with a file waiting, and lets the patch press Send once edit mode closes. */
    private fun saveAndLetPatchSend() {
        save()
        val presses = pressesSent()
        messageBox(editing = false, waitingFiles = 1)
        runNextTask()
        assertEquals(listOf(SEND_NODE), presses())
    }

    private fun messageWithFiles(id: String, count: Int): JSONObject {
        val files = JSONArray()
        repeat(count) { files.put(JSONObject().put("id", "9$it")) }
        return JSONObject().put("id", id).put("attachments", files)
    }

    /** Taps Edit Message for [messageId], and returns the views Phoenix is told were pressed. */
    private fun startEditing(messageId: String): List<Int> {
        val pressed = tapEdit()
        if (COPY_LINK_NODE in pressed) copyLink(link(messageId))
        return pressed
    }

    /** Taps Edit Message in a message's action sheet, and returns the views Phoenix is told were pressed. */
    private fun tapEdit(copyLinkRow: Boolean = true): List<Int> {
        val sheet = ViewBatch().create(EDIT_NODE, "view", mapOf("accessibilityId" to wire("message.actions.edit"), "on" to presses))
        if (copyLinkRow) sheet.create(COPY_LINK_NODE, "view", mapOf("accessibilityId" to wire("message.actions.copy_link"), "on" to presses))
        val bytes = sheet.bytes()
        Views.render(bytes, bytes.size)
        val sent = fire(Views.all(view { accessibilityId("message.actions.edit") }).single(), "press")
        return sent?.let { ViewBatch.eventNodes(it, "press") }.orEmpty()
    }

    /** Discord copies [text], which reaches the clipboard unless the patch keeps it off. */
    private fun copyLink(text: String) {
        val copy = FakeDiscord.phoenixCall(Clipboard.SetString, Clipboard.SetString(text.toByteArray()))
        if (Host.invoke(copy) != null) clipboard += text
    }

    private fun link(messageId: String) = "https://discord.com/channels/400/500/$messageId"

    /** Whether Phoenix draws what banner [node] holds hidden. */
    private fun bannerHidden(node: Int): Boolean {
        val content = node + 1_000
        val bytes = ViewBatch().create(node, "banner", emptyMap()).create(content, "view", emptyMap()).children(node, listOf(content)).bytes()
        return ViewBatch.props(Views.render(bytes, bytes.size))[content]?.get("hidden") == wire(true)
    }

    /**
     * The message box as Discord draws it, with [waitingFiles] staged files and, while [editing], the banner's cancel.
     * Discord numbers the texts it puts there itself, and [textSet] is the number of [text].
     */
    private fun messageBox(editing: Boolean, waitingFiles: Int, text: String = "", photoGrid: Boolean = false, textSet: Int = 0) {
        Views.reset()
        val batch = ViewBatch()
            .create(1, "view", mapOf("accessibilityId" to wire("chat-input-container")))
            .create(4, "input", mapOf("accessibilityId" to wire("composer"), "value" to wire(text), "forceValue" to record("seq" to wire(textSet), "text" to wire(text))))
            .create(SEND_NODE, "view", mapOf("accessibilityId" to wire(if (photoGrid) "mk-send-fab" else "send"), "on" to presses))
            .create(PLUS_NODE, "stack", mapOf("accessibilityId" to wire("composer.attachments"), "on" to presses))
        // Staged images as Discord draws them: a preview of each picked file that offers Remove Attachment.
        val remove = WireValue.Array(listOf(record("name" to wire("remove"), "label" to wire("Remove Attachment"))))
        val files = (0 until waitingFiles).map { 100 + it }
        files.forEach { batch.create(it, "image", mapOf("uri" to wire("picked://p$it"), "accessibilityActions" to remove)) }
        if (editing) batch.create(3, "view", mapOf("accessibilityId" to wire("composer.context.cancel"), "on" to presses))
        val bytes = batch
            .children(1, files + listOfNotNull(3.takeIf { editing }) + listOf(4, SEND_NODE, PLUS_NODE))
            .bytes()
        Views.render(bytes, bytes.size)
    }

    /**
     * Discord's send of the waiting files, with the server answering each request the patch makes. Returns whether
     * the send went on to Discord's server, and the answer Discord got back. The send's nonce holds when its Send was
     * pressed, however long the upload took.
     */
    private fun sendFiles(content: String, replyTo: String? = null, pressedAt: Long = now, channel: String = "500"): Pair<Boolean, Http?> {
        val frames = ArrayDeque<ByteArray>()
        val body = JSONObject()
            .put("content", content)
            .put("nonce", nonce(pressedAt))
            .put("attachments", JSONArray().put(JSONObject("""{"id":"0","filename":"new.jpg","uploaded_filename":"up/new.jpg"}""")))
        if (replyTo != null) body.put("message_reference", JSONObject().put("message_id", replyTo))
        val url = "https://discord.com/api/v9/channels/$channel/messages"
        val send = Networking.Request(SEND_ID, "POST", url, listOf("Authorization" to "token"), payload = body.toString().toByteArray())
        val call = FakeDiscord.phoenixCall(Networking.Request, send)
        Phoenix.connect(enqueue = { frames += it }, call = { frame -> requests += OwnCalls.request(frame) })
        var answered = requests.size
        val forwarded = Host.invoke(call) != null
        while (true) {
            val frame = frames.removeFirstOrNull()
            if (frame != null) {
                FakeDiscord.deliver(frame)
                continue
            }
            val request = requests.getOrNull(answered++) ?: break
            val answer = if (request.method == "GET") "[$messageOnServer]" else messageOnServer
            val status = if (request.method == "PATCH") patchStatus else 200
            Host.send(Http(id = request.id, status = status, payload = answer.toByteArray()))
        }
        return forwarded to answers.lastOrNull { it.id == SEND_ID }
    }

    /** Discord's nonce for a send pressed at [time]: an id that starts with its time since 2015. */
    private fun nonce(time: Long) = ((time - 1_420_070_400_000L) shl 22 or 5).toString()

    private fun runNextTask() = tasks.removeFirst().invoke()

    private fun send(): View = Views.all(view { accessibilityId("send") }).single()

    /** The views Discord is told were pressed, from this call on. */
    private fun pressesSent(): () -> List<Int> {
        val frames = mutableListOf<ByteArray>()
        Views.connect { frames += it }
        return { frames.flatMap { ViewBatch.eventNodes(it, "press") } }
    }

    /** Fires [event] on [target] as Discord does, and returns what Phoenix gets, or null when nothing is left. */
    private fun fire(target: View, event: String, value: WireValue = WireValue.Record()): ByteArray? {
        lateinit var frame: ByteArray
        Views.connect { frame = it }
        Views.send(target, event, value)
        return SameFrame.dispatch(frame)
    }

    private val presses = WireValue.Array(listOf(wire("press")))

    companion object {
        private val board = SwitchBoard(read = { null }, write = { _, _ -> }, refresh = { })
        private var current: EditAttachmentsTest? = null
        private lateinit var attachSwitch: Switch

        @BeforeClass
        @JvmStatic
        fun install() {
            FakeDiscord.install()
            attachSwitch = board.add("addAttachmentsWhenEditing", "Media", "Attach files when editing", "", default = true, Applies.AT_ONCE)
                .also(::addAttachmentsWhenEditing)
            board.add("replaceAttachment", "Media", "Replace attachments", "", default = true, Applies.AT_ONCE)
                .also(::replaceAttachment)
            Phoenix.ungated { Host.onEvent(Http) { http -> current?.answers?.add(http) } }
        }
    }
}
