package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.profile

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.interceptHttpRequests
import app.morphe.patches.reddit.customclients.sync.syncforreddit.http.profile.archivedProfilePatch
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.notes.notesInTheHeaderPatch
import app.morphe.patches.util.drawableNamed
import app.morphe.patches.util.requireExtensionMethods
import org.w3c.dom.Element

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/syncforreddit/ui/profile/HiddenPosts;"

private const val WIRE_METHOD =
    "wire(Landroid/view/View;Ljava/lang/String;Ljava/lang/String;)V"

private const val SORTED_METHOD = "sorted(Landroid/view/View;Ljava/lang/String;)V"

private const val REFUSE_METHOD = "refuse(Ljava/lang/Object;Ljava/lang/String;)Z"

/** Sync's own closing of a sheet, inherited by every one of them from `Ls9/f;`. */
private const val CLOSE_SHEET = "x3()V"

/**
 * @return What a row of a selection sheet answers when asked what it reads, which is the only
 *         method on it taking nothing and giving back a string. Resolved rather than written
 *         down, since the name is the minifier's and moves with every build of the app.
 */
private fun optionSays(context: BytecodePatchContext): String =
    context.mutableClassDefBy(SELECTION_OPTION_CLASS).methods
        .firstOrNull { method ->
            method.parameters.isEmpty() &&
                    method.returnType == "Ljava/lang/String;" &&
                    method.name != "toString"
        }
        ?.name
        ?: throw PatchException("A row of the sort sheet will not say what it is")

private const val CHIP_ROW = "res/layout/view_chip_group_profile.xml"

private const val CHIP_CLASS =
    "com.laurencedawson.reddit_sync.ui.views.responsive.chips.ContentChip"

/** The chip this one is put after, so it is reachable without scrolling the row. */
private const val THE_CHIP_BEFORE = "About"

internal const val CHIP_ID = "sync_up_pull_hidden"

/**
 * What the chip says before it is tapped. The extension writes it again as the state changes,
 * so this is only what the row is built with.
 */
private const val CHIP_SAYS = "Show hidden posts"

/**
 * Icons that survived the resource shrinker, most apt first. Nothing cosmetic may fail a patch,
 * so a build where none of them is real gets a chip without an icon rather than no chip at all.
 */
private val CHIP_ICONS = listOf("outline_restore_24", "outline_history_24", "outline_info_24")

private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"

/**
 * Puts the chip in the profile's own row.
 *
 * <p>The row is a layout rather than something built at runtime — a `<merge>` of `ContentChip`
 * views, one per entry — so a chip of ours is declared beside Sync's own and found by its id.
 * The id is declared here with `@+id/`, where it is used, rather than in a values file: a file
 * holding nothing but `<item type="id">` is refused when the resource table is written back.
 */
internal val hiddenPostsChipPatch = resourcePatch(
    description = "Adds the chip that asks the archive for what a profile is not showing.",
) {
    execute {
        val icon = CHIP_ICONS.firstNotNullOfOrNull { drawableNamed(it) }

        document(CHIP_ROW).use { document ->
            val chips = document.getElementsByTagName(CHIP_CLASS)
            val after = (0 until chips.length)
                .map { chips.item(it) as Element }
                .firstOrNull { it.getAttribute("android:text") == THE_CHIP_BEFORE }
                ?: throw PatchException("No chip to put the hidden posts one after")

            val chip = document.createElement(CHIP_CLASS)
            chip.setAttributeNS(ANDROID_NAMESPACE, "android:id", "@+id/$CHIP_ID")
            chip.setAttributeNS(ANDROID_NAMESPACE, "android:layout_width", "wrap_content")
            chip.setAttributeNS(ANDROID_NAMESPACE, "android:layout_height", "wrap_content")
            chip.setAttributeNS(ANDROID_NAMESPACE, "android:text", CHIP_SAYS)
            if (icon != null) {
                chip.setAttribute("app:chipIcon", icon)
            }

            after.parentNode.insertBefore(chip, after.nextSibling)
        }
    }
}

/**
 * Shows what a profile is keeping off itself, when the reader asks for it.
 *
 * <p>Reddit lets an author take a post off their own profile while leaving it readable at its
 * link, so a profile can be missing its most recent entry with nothing whatever to say so. The
 * archive still has it, and the interceptor will put it back — but only once the chip has been
 * tapped, so a profile with nothing hidden costs the archive nothing at all.
 *
 * <p>Two injections, and the second is not redundant. The row being dressed is where the chip
 * is wired and told what to say; the sort chip being written is the one place every change of
 * sort goes through, and the chip has to stop claiming anything is merged the moment the
 * listing stops being ordered by time.
 */
@Suppress("unused")
val hiddenPostsPatch = bytecodePatch(
    name = "Show posts hidden from a profile",
    description = "Adds a chip to a profile that fills in the posts and comments its author " +
            "has taken off it, from Project Arctic Shift. Nothing is asked of the archive " +
            "until the chip is tapped.",
    default = true,
) {
    category("3. Archives")

    dependsOn(
        sharedExtensionPatch,
        interceptHttpRequests,
        archivedProfilePatch,
        notesInTheHeaderPatch,
        hiddenPostsChipPatch,
    )

    compatibleWith(*SyncForRedditCompatible)

    execute {
        requireExtensionMethods(
            "$EXTENSION_CLASS_DESCRIPTOR->$WIRE_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$SORTED_METHOD",
            "$EXTENSION_CLASS_DESCRIPTOR->$REFUSE_METHOD",
        )

        Fingerprint(
            definingClass = EXTENSION_CLASS_DESCRIPTOR,
            name = "isPatchIncluded",
        ).method.returnEarly(true)

        // At the top of each, where the parameters still hold what they were handed. Sync's
        // compiler reuses them as scratch locals a few instructions in: `p1` here is overwritten
        // by the section chip's own text before the method is half done.
        profileChipsDressedFingerprint.method.addInstructions(
            0,
            "invoke-static { p0, p1, p2 }, $EXTENSION_CLASS_DESCRIPTOR->$WIRE_METHOD",
        )

        chipSortWrittenFingerprint.method.addInstructions(
            0,
            "invoke-static { p0, p1 }, $EXTENSION_CLASS_DESCRIPTOR->$SORTED_METHOD",
        )

        // A profile Reddit will not list at all has nothing underneath the archive to fall back
        // on, and the archive can only be read newest first — so an order it cannot be read in
        // is answered here rather than emptying the screen. Only that case: a profile Reddit is
        // listing keeps its own Top and Hot, and the chip says what happened instead.
        //
        // Confirmed to be the sort sheet by the heading it is the only thing to write, since
        // the class has no name of its own left.
        if (sortSheetTitleFingerprint.method.definingClass != SORT_SHEET_CLASS) {
            throw PatchException("$SORT_SHEET_CLASS is not the sheet that sorts a profile")
        }

        val rowSays = optionSays(this)

        sortChosenFingerprint.method.apply {
            val registers = implementation!!.registerCount
            if (registers < 3) {
                throw PatchException("The sort sheet answers a tap with no register to borrow")
            }
            val sheet = registers - 2
            val row = registers - 1
            if (row > 15) {
                throw PatchException("The row is in v$row, which a call cannot reach")
            }
            // A local rather than the row's own register: every local is undefined until the
            // method writes it, so borrowing one at the top is safe, while writing over the row
            // would leave Sync reading a boolean where its object was.
            addInstructionsWithLabels(
                0,
                """
                    invoke-virtual { v$row }, $SELECTION_OPTION_CLASS->$rowSays()Ljava/lang/String;
                    move-result-object v0
                    invoke-static { v$sheet, v0 }, $EXTENSION_CLASS_DESCRIPTOR->$REFUSE_METHOD
                    move-result v0
                    if-eqz v0, :sync
                    invoke-virtual { v$sheet }, $SORT_SHEET_CLASS->$CLOSE_SHEET
                    return-void
                """,
                ExternalLabel("sync", getInstruction(0)),
            )
        }
    }
}
