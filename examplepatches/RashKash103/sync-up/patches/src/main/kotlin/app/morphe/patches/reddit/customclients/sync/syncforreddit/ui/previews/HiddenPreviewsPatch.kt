package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.previews

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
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
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/previews/HiddenPreviews;"
private const val HIDDEN = "hidden(Lxa/d;Landroid/view/View;)Z"
private const val COVERED = "covered(Landroid/view/View;Z)Z"

private const val CUSTOM_IMAGE_VIEW = "Lcom/laurencedawson/reddit_sync/ui/views/images/CustomImageView;"
private const val THUMBNAIL = "Lcom/laurencedawson/reddit_sync/ui/views/posts/simple/PostThumbnailView;"
private const val MEDIA = "Lkc/a;"

private const val CATEGORY_HEADER =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.CategoryHeaderPreference"
private const val LIST =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncListPreference"
private const val CHECK_BOX =
    "com.laurencedawson.reddit_sync.ui.preferences.defaults.SyncCheckBoxPreference"

private const val COVER_KEY = "sync_up_preview_cover"
private const val SPOILERS_KEY = "sync_up_cover_spoilers"
private const val TAP_KEY = "sync_up_tap_to_show_preview"
private const val THREAD_KEY = "sync_up_hide_in_thread"
private const val IN_THREAD = "showsWholeInThread(Z)Z"
private const val SHOWN_WHOLE = "shownWhole(Landroid/view/View;Z)Z"

private val COVERS = listOf(
    "solid" to "A solid color, as Sync draws it",
    "blur" to "A blur of the picture (Android 12 and later)",
)

/** The rows, in a category of their own straight after the one holding Sync's NSFW options. */
private val hiddenPreviewsSettingsPatch = resourcePatch(
    description = "Adds the hidden previews' settings to Filters.",
) {
    execute {
        GatheredSettings.gather(
            "Hidden previews",
            "How a hidden NSFW or spoiler preview is drawn",
            ours = listOf(COVER_KEY, SPOILERS_KEY, TAP_KEY, THREAD_KEY),
            // Sync's own switches that hide a preview at all, without which the two rows of
            // ours do nothing, drawn above them.
            theirs = listOf("nsfw_previews_preference", "selective_nsfw_previews_preference"),
            leads = listOf("nsfw_previews_preference", "selective_nsfw_previews_preference"),
            icon = "outline_eye_hide",
        )

        document("res/xml/cat_filters.xml").use { document ->
            val rows = document.getElementsByTagName("*")
            val nsfw = (0 until rows.length).map { rows.item(it) as Element }
                .firstOrNull { it.getAttribute("android:key") == "nsfw_previews_preference" }
                ?: throw PatchException("Sync no longer has a switch hiding NSFW previews")
            var holder = nsfw.parentNode as Element
            while (holder.tagName != "PreferenceCategory" && holder.parentNode is Element) {
                holder = holder.parentNode as Element
            }

            val category = document.createElement("PreferenceCategory")
            document.createElement(CATEGORY_HEADER).let { header ->
                header.setAttribute("app:categoryTitle", "Hidden previews")
                category.appendChild(header)
            }
            document.createElement(LIST).let { row ->
                row.setAttribute("android:key", COVER_KEY)
                row.setAttribute("android:title", "How a hidden preview is drawn")
                row.setAttribute("android:entries", "@array/${COVER_KEY}_entries")
                row.setAttribute("android:entryValues", "@array/${COVER_KEY}_values")
                row.setAttribute("android:defaultValue", COVERS.first().first)
                row.setAttribute("android:summary", "%s")
                category.appendChild(row)
            }
            document.createElement(CHECK_BOX).let { row ->
                row.setAttribute("android:key", SPOILERS_KEY)
                row.setAttribute("android:title", "Hide spoiler previews too")
                row.setAttribute("android:summary",
                    "A post marked as a spoiler has its preview hidden as NSFW previews are")
                row.setAttribute("android:defaultValue", "false")
                category.appendChild(row)
            }
            document.createElement(CHECK_BOX).let { row ->
                row.setAttribute("android:key", THREAD_KEY)
                row.setAttribute("android:title", "Keep it hidden in the post too")
                row.setAttribute("android:summary",
                    "Cover the picture at the top of a hidden post once it is opened as well")
                row.setAttribute("android:defaultValue", "false")
                category.appendChild(row)
            }
            document.createElement(CHECK_BOX).let { row ->
                row.setAttribute("android:key", TAP_KEY)
                row.setAttribute("android:title", "Tap a hidden preview to show it")
                row.setAttribute("android:summary",
                    "The first tap uncovers the picture where it is, and the next opens it")
                row.setAttribute("android:defaultValue", "false")
                category.appendChild(row)
            }
            holder.parentNode.insertBefore(category, holder.nextSibling)
        }

        document("res/values/arrays.xml").use { document ->
            val resources = document.getElementsByTagName("resources").item(0) as Element
            fun array(name: String, items: List<String>) {
                val array = document.createElement("string-array")
                array.setAttribute("name", name)
                items.forEach {
                    val item = document.createElement("item")
                    item.appendChild(document.createTextNode(it))
                    array.appendChild(item)
                }
                resources.appendChild(array)
            }
            array("${COVER_KEY}_entries", COVERS.map { it.second })
            array("${COVER_KEY}_values", COVERS.map { it.first })
        }
    }
}

@Suppress("unused")
val hiddenPreviewsPatch = bytecodePatch(
    name = "Hidden previews",
    description = "Lets a hidden NSFW preview be drawn as a blur of the picture rather than a " +
            "solid color, and spoiler previews be hidden too, under Settings > Filters.",
    default = true,
) {
    category("8. Privacy")

    dependsOn(sharedExtensionPatch, hiddenPreviewsSettingsPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$EXTENSION_CLASS_DESCRIPTOR->$HIDDEN",
            "$EXTENSION_CLASS_DESCRIPTOR->$COVERED",
            "$EXTENSION_CLASS_DESCRIPTOR->$IN_THREAD",
            "$EXTENSION_CLASS_DESCRIPTOR->$SHOWN_WHOLE",
        )
        Fingerprint(definingClass = EXTENSION_CLASS_DESCRIPTOR, name = "isPatchIncluded")
            .method.returnEarly(true)

        // Where a preview is loaded, Sync's own question of whether it is hidden is answered
        // here, which adds spoilers where the reader asks.
        var asked = 0
        for ((type, name) in listOf(THUMBNAIL to "H", MEDIA to "K")) {
            val method = mutableClassDefBy(type).methods.firstOrNull { it.name == name &&
                it.parameterTypes.size <= 1 }
                ?: throw PatchException("$type has no $name")
            // The view itself, by number: `this` sits just below the parameters.
            val self = method.implementation!!.registerCount - method.parameterTypes.size - 1
            method.instructions.toList().forEachIndexed { at, instruction ->
                val called = (instruction as? FiveRegisterInstruction)
                    ?.let { instruction.getReference<MethodReference>() } ?: return@forEachIndexed
                if (instruction.opcode == Opcode.INVOKE_VIRTUAL && called.definingClass == "Lxa/d;" &&
                    called.name == "Y" && called.parameterTypes.isEmpty() && called.returnType == "Z") {
                    method.replaceInstruction(at,
                        "invoke-static { v${instruction.registerC}, v$self }, " +
                            "$EXTENSION_CLASS_DESCRIPTOR->$HIDDEN")
                    asked++
                }
            }
        }
        if (asked < 2) throw PatchException("Sync no longer asks whether a preview is hidden")

        // The media view's "shown whole at the head of a thread", read just after each hidden
        // question it gates.
        val media = mutableClassDefBy(MEDIA).methods.first { it.name == "K" &&
            it.parameterTypes.isEmpty() }
        val reads = media.instructions.toList().withIndex().filter { (at, instruction) ->
            instruction.opcode == Opcode.IGET_BOOLEAN && at >= 3 &&
                media.instructions.elementAt(at - 1).opcode == Opcode.IF_EQZ &&
                media.instructions.elementAt(at - 2).opcode == Opcode.MOVE_RESULT &&
                (media.instructions.elementAt(at - 3) as? FiveRegisterInstruction)
                    ?.getReference<MethodReference>()?.name == "hidden"
        }.map { it.index }
        if (reads.size != 2) {
            throw PatchException("Sync no longer covers a thread's picture as it did")
        }
        reads.sortedDescending().forEach { at ->
            val register = (media.instructions.elementAt(at) as TwoRegisterInstruction).registerA
            media.addInstructions(at + 1, """
                invoke-static { v$register }, $EXTENSION_CLASS_DESCRIPTOR->$IN_THREAD
                move-result v$register
            """)
        }

        // The color filter Sync covers a hidden picture with: told whether the picture is
        // hidden, which is false where it is blurred instead.
        val filter = mutableClassDefBy(CUSTOM_IMAGE_VIEW).methods.firstOrNull {
            it.name == "getColorFilter" && it.parameterTypes.isEmpty()
        } ?: throw PatchException("$CUSTOM_IMAGE_VIEW has no getColorFilter")
        val list = filter.instructions.toList()
        val at = list.indexOfFirst { instruction ->
            val called = (instruction as? FiveRegisterInstruction)
                ?.let { instruction.getReference<MethodReference>() }
            called != null && called.definingClass == CUSTOM_IMAGE_VIEW && called.name == "i" &&
                called.returnType == "Z"
        }
        if (at < 0 || list.getOrNull(at + 1)?.opcode != Opcode.MOVE_RESULT) {
            throw PatchException("Sync's image no longer asks whether it is hidden")
        }
        val view = (list[at] as FiveRegisterInstruction).registerC
        val answer = (list[at + 1] as OneRegisterInstruction).registerA
        filter.addInstructions(at + 2, """
            invoke-static { v$view, v$answer }, $EXTENSION_CLASS_DESCRIPTOR->$COVERED
            move-result v$answer
        """)

        // Just before that, whether the picture is shown whole at the head of a thread, which
        // skips the question altogether: the last such read in front of it.
        val whole = list.take(at).indices.lastOrNull { index ->
            val called = (list[index] as? FiveRegisterInstruction)
                ?.let { list[index].getReference<MethodReference>() }
            called != null && called.definingClass == CUSTOM_IMAGE_VIEW && called.name == "j" &&
                called.returnType == "Z" && list[index + 1].opcode == Opcode.MOVE_RESULT
        } ?: throw PatchException("Sync's image no longer asks whether it is shown whole")
        val wholeAnswer = (list[whole + 1] as OneRegisterInstruction).registerA
        val wholeView = (list[whole] as FiveRegisterInstruction).registerC
        filter.addInstructions(whole + 2, """
            invoke-static { v$wholeView, v$wholeAnswer }, $EXTENSION_CLASS_DESCRIPTOR->$SHOWN_WHOLE
            move-result v$wholeAnswer
        """)
    }
}
