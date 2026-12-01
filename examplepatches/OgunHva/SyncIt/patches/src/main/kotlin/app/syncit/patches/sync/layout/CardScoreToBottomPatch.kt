package app.syncit.patches.sync.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.getReference
import app.syncit.patches.sync.Constants.SYNC_FOR_REDDIT
import app.syncit.patches.sync.extension.sharedExtensionPatch
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/syncit/extension/CardScoreReorder;"

/** Draws a post's description, which holds the author line and the score line. */
internal val postDescriptionFingerprint = Fingerprint(
    definingClass =
        "Lcom/laurencedawson/reddit_sync/ui/views/text/spannable/children/posts/PostDescriptionTextView;",
    name = "H",
    returnType = "V",
    parameters = listOf("Lxa/d;", "I", "Z", "Z", "Z"),
)

@Suppress("unused")
val cardScoreToBottomPatch = patch(
    name = "Move the card score to the bottom",
    description = "Splits the score line out of the post description in the list, compact and " +
            "smaller card layouts, then stretches the text over the full row height: the title sits " +
            "at the top, the points and comments at the bottom, and the author line fills the space " +
            "between them. The post's flair moves onto the score line, right-aligned after the " +
            "comments. Full card layouts are unchanged."
) {
    compatibleWith(SYNC_FOR_REDDIT)

    dependsOn(sharedExtensionPatch)

    execute {
        listOf(
            "res/layout/holder_list.xml",
            "res/layout/holder_compact.xml",
            "res/layout/holder_smaller_cards.xml",
        ).forEach { path ->
            resourceXml(path).use { layout ->
                val wrapper =
                    layout.elementByAttribute("android:id", "@id/holder_list_text_wrapper")
                val description =
                    layout.elementByAttribute("android:id", "@id/holder_list_description")
                val flair =
                    layout.elementByAttribute("android:id", "@id/holder_list_generic_extra_wrapper")

                // Equal gaps between the lines that the title and the score sit between.
                description.setAttribute("android:layout_marginTop", "4.0dip")

                // The score line is moved here at runtime, left of the flair.
                val bottom = wrapper.insertChild(description.index + 1, "LinearLayout") {
                    setAttribute("android:tag", "syncit_card_bottom")
                    setAttribute("android:orientation", "horizontal")
                    setAttribute("android:layout_width", "fill_parent")
                    setAttribute("android:layout_height", "wrap_content")
                    setAttribute("android:layout_marginTop", "4.0dip")
                    setAttribute("android:gravity", "center_vertical")
                }

                bottom.appendChild("TextView") {
                    setAttribute("android:tag", "syncit_card_score")
                    setAttribute("android:visibility", "gone")
                    setAttribute("android:layout_width", "0.0dip")
                    setAttribute("android:layout_weight", "1.0")
                    setAttribute("android:layout_height", "wrap_content")
                    setAttribute("android:gravity", "center_vertical|start")
                    setAttribute("android:includeFontPadding", "false")
                }

                // The chip group is copied into the bottom row and the original is removed, so
                // its id stays unique while still being found by the holder.
                val inlineFlair = bottom.appendCopy(flair)
                inlineFlair.setAttribute("android:layout_width", "wrap_content")
                inlineFlair.setAttribute("android:layout_height", "wrap_content")
                inlineFlair.setAttribute("android:layout_gravity", "center_vertical")
                inlineFlair.setAttribute("android:layout_marginStart", "8.0dip")
                inlineFlair.setAttribute("android:layout_marginEnd", "8.0dip")
                inlineFlair.removeAttribute("android:layout_marginTop")
                flair.remove()
            }
        }

        val method = postDescriptionFingerprint.method
        val instructions = method.implementation!!.instructions.toList()

        val drawIndex = instructions.indexOfFirst { instruction ->
            val reference = instruction.getReference<MethodReference>()
            reference?.definingClass == "Loc/b;" &&
                    reference.name == "F" &&
                    reference.parameterTypes.isEmpty() &&
                    reference.returnType == "V"
        }
        check(drawIndex >= 0) { "Could not find where the post description is drawn." }

        method.addInstructions(
            drawIndex + 1,
            "invoke-static {p0}, $EXTENSION_CLASS_DESCRIPTOR->split(Landroid/widget/TextView;)V"
        )
    }
}
