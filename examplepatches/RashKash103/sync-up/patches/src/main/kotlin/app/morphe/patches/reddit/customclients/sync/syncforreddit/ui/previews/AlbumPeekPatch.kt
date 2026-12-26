package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.previews

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.settings.GatheredSettings
import app.morphe.patches.util.requireExtensionMethods
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import org.w3c.dom.Element

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/previews/AlbumPeek;"
private const val OPENED = "opened(Ljava/lang/Object;Lxa/d;)V"
private const val TOUCHED = "touched(Landroid/app/Activity;Landroid/view/MotionEvent;)V"

private const val PEEK = "Lcom/laurencedawson/reddit_sync/ui/fragment_dialogs/ImagePeekDialogFragment;"
private const val PEEK_LAYOUT =
    "Lcom/laurencedawson/reddit_sync/ui/fragment_dialogs/ImagePeekDialogFragment\$f;"
private const val BASE_ACTIVITY = "Lcom/laurencedawson/reddit_sync/ui/activities/BaseActivity;"

private const val CATEGORY_HEADER =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.CategoryHeaderPreference"
private const val CHECK_BOX =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncCheckBoxPreference"
private const val KEY = "sync_up_peek_album_swipe"

/** The switch, in a category of its own straight after Sync's *Peeking*. */
private val albumPeekSettingsPatch = resourcePatch(
    description = "Adds the album peek's setting to Images.",
) {
    execute {
        GatheredSettings.gather(
            "Peeking at a gallery",
            "Slide a held finger to see a gallery's other pictures",
            ours = listOf(KEY),
            icon = "outline_image_24",
        )
        document("res/xml/cat_images.xml").use { document ->
            val headers = document.getElementsByTagName(CATEGORY_HEADER)
            val peeking = (0 until headers.length).map { headers.item(it) as Element }
                .firstOrNull { it.getAttribute("app:categoryTitle") == "Peeking" }
                ?.parentNode as? Element
                ?: throw PatchException("Sync no longer has a Peeking category")
            val category = document.createElement("PreferenceCategory")
            document.createElement(CATEGORY_HEADER).let { header ->
                header.setAttribute("app:categoryTitle", "Peeking at a gallery")
                category.appendChild(header)
            }
            document.createElement(CHECK_BOX).let { row ->
                row.setAttribute("android:key", KEY)
                row.setAttribute("android:title", "Slide through a gallery")
                row.setAttribute("android:summary", "While holding a gallery to peek at it, " +
                        "slide your finger right to see its other pictures, and left to go " +
                        "back. Needs Peek media")
                row.setAttribute("android:defaultValue", "true")
                category.appendChild(row)
            }
            peeking.parentNode.insertBefore(category, peeking.nextSibling)
        }
    }
}

@Suppress("unused")
val albumPeekPatch = bytecodePatch(
    name = "Slide through a gallery while peeking",
    description = "While holding a gallery to peek at it, sliding the finger sideways shows its " +
            "other pictures, with a small label saying which one is showing.",
    default = true,
) {
    category("2. Media")

    dependsOn(sharedExtensionPatch, albumPeekSettingsPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$EXTENSION_CLASS_DESCRIPTOR->$OPENED",
            "$EXTENSION_CLASS_DESCRIPTOR->$TOUCHED",
        )
        Fingerprint(definingClass = EXTENSION_CLASS_DESCRIPTOR, name = "isPatchIncluded")
            .method.returnEarly(true)

        // Where the peek decides what to show: just after it reads the post, which is the
        // first post the method reads. The register after that is written before it is read.
        val layout = mutableClassDefBy(PEEK_LAYOUT).methods.firstOrNull {
            it.name == "onGlobalLayout"
        } ?: throw PatchException("Sync's peek no longer lays itself out")
        val list = layout.instructions.toList()
        val read = list.indexOfFirst {
            it.opcode == Opcode.IGET_OBJECT &&
                it.getReference<FieldReference>()?.type == "Lxa/d;"
        }
        if (read < 0) throw PatchException("Sync's peek no longer reads its post")
        val post = (list[read] as TwoRegisterInstruction).registerA
        val owner = list.take(read).firstNotNullOfOrNull { instruction ->
            instruction.getReference<FieldReference>()?.takeIf { it.type == PEEK }
        } ?: throw PatchException("Sync's peek no longer knows its fragment")
        val scratch = if (post == 0) 1 else 0
        layout.addInstructions(read + 1, """
            iget-object v$scratch, p0, $owner
            invoke-static { v$scratch, v$post }, $EXTENSION_CLASS_DESCRIPTOR->$OPENED
        """)

        // Every touch, before Sync's own handling, which swallows the moves while peeking.
        val dispatch = mutableClassDefBy(BASE_ACTIVITY).methods.firstOrNull {
            it.name == "dispatchTouchEvent"
        } ?: throw PatchException("Sync no longer handles touches itself")
        dispatch.addInstruction(0,
            "invoke-static { p0, p1 }, $EXTENSION_CLASS_DESCRIPTOR->$TOUCHED")
    }
}
