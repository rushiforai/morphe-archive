package twitchster.patches.twitch

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import twitchster.patches.twitch.Constants.PURPLETV

private const val LIST_DELEGATE = "Ltv/twitch/android/shared/ui/elements/list/ContentListViewDelegate;"
private const val PURPLE_HOME = "Ltwitchster/extension/twitch/PurpleHome;"

/**
 * Twitch 18.2 (PurpleTV) keeps its class names. A list asks ContentListViewDelegate.getItemsPerRow
 * how many items fit in a row; for items as wide as the list that is 1. The answer from
 * getItemsPerRowByMaxElementWidthDp goes through the extension with the list itself (field
 * gridView), which answers the chosen number of columns for the live channel list in landscape.
 */
@Suppress("unused")
val purpleHomePatch = patch(
    name = "Following tab in columns",
    description = "In landscape, PurpleTV's Following tab shows live channels in columns and no Stories row, " +
        "and a menu button replaces the top and bottom bars.",
) {
    compatibleWith(PURPLETV)

    dependsOn(applicationHookPatch)

    execute {
        val owner = mutableClassDefByOrNull(LIST_DELEGATE) ?: throw PatchException("List delegate not found")
        val method = owner.methods.firstOrNull {
            it.name == "getItemsPerRow" && it.returnType == "I" && it.parameterTypes.size == 2
        } ?: throw PatchException("getItemsPerRow not found")
        // The answer goes through the extension at each return, after Twitch's own limits.
        val code = method.implementation!!.instructions.toList()
        val self = method.implementation!!.registerCount - 3
        // v1 holds only temporaries by the time the method returns; checked against Twitch 18.2.0.
        val scratch = 1
        val returns = code.indices.filter { code[it].opcode == Opcode.RETURN }
        if (returns.isEmpty()) throw PatchException("Items per row are no longer worked out as expected")
        returns.reversed().forEach { at ->
            val register = (code[at] as OneRegisterInstruction).registerA
            if (register == scratch || self == scratch) throw PatchException("Items per row: registers changed")
            // The return is a jump target: it is replaced in place, so the jumps reach the new code.
            method.replaceInstruction(
                at,
                "iget-object v$scratch, v$self, $LIST_DELEGATE->gridView:Landroidx/recyclerview/widget/RecyclerView;",
            )
            method.addInstructions(
                at + 1,
                """
                    invoke-static {v$register, v$scratch}, $PURPLE_HOME->itemsPerRow(ILandroid/view/View;)I
                    move-result v$register
                    return v$register
                """,
            )
        }
        // Live previews follow the list with a scroll listener that keeps its own count of cards
        // per row and lines cards up; with other columns it fights the drag. In
        // configureForRecyclerView, after the old listener is removed and before the new list is
        // taken (iput mNumItemsPerRow), the extension may end the method for the live list.
        mutableClassDefByOrNull("Ltv/twitch/android/shared/ui/cards/autoplay/LivePreviewController;")?.let { controller ->
            val configure = controller.methods.firstOrNull { it.name == "configureForRecyclerView" && it.parameterTypes.size == 2 }
                ?: throw PatchException("Live previews no longer configured as expected")
            val code = configure.implementation!!.instructions.toList()
            val take = code.indexOfFirst {
                it.opcode == Opcode.IPUT && ((it as ReferenceInstruction).reference as FieldReference).name == "mNumItemsPerRow"
            }
            if (take < 0) throw PatchException("Live previews no longer keep a count of cards per row")
            val registers = configure.implementation!!.registerCount
            val list = registers - 2
            configure.addInstructionsWithLabels(
                take,
                """
                    invoke-static {v$list}, $PURPLE_HOME->skipPreviews(Landroid/view/View;)Z
                    move-result v0
                    if-eqz v0, :twitchster_previews
                    return-void
                """,
                ExternalLabel("twitchster_previews", configure.getInstruction(take)),
            )
        }
        // Scrolling near the end of the Following list asks for more (requestMoreContent) without
        // checking whether there is more, and each answer fills the whole list again: every card
        // flashes. With rows of 6 the list is short, so nearly every drag asked. It now asks only
        // while its fetcher has more to fetch; the first load still fetches every page.
        mutableClassDefByOrNull("Ltv/twitch/android/feature/followed/FollowedListPresenter;")?.let { presenter ->
            val request = presenter.methods.firstOrNull { it.name == "requestMoreContent" && it.implementation != null }
                ?: throw PatchException("The Following page no longer asks for more as expected")
            val fetcherField = presenter.fields.firstOrNull { it.name == "followedContentFetcher" }
                ?: throw PatchException("The Following page's fetcher is no longer found")
            val self = request.implementation!!.registerCount - 1
            request.addInstructionsWithLabels(
                0,
                """
                    iget-object v0, v$self, ${presenter.type}->followedContentFetcher:${fetcherField.type}
                    invoke-virtual {v0}, ${fetcherField.type}->hasMoreToFetch()Z
                    move-result v0
                    if-nez v0, :twitchster_more
                    return-void
                """,
                ExternalLabel("twitchster_more", request.getInstruction(0)),
            )
        }
        // When a section of a list gains items (each page of the Following feed, each live channel
        // added), TwitchSectionAdapter.didInsertInSection tells the list that everything changed
        // (notifyDataSetChanged), so every card on screen is drawn again: thumbnails, titles and
        // tags flash. The extension now tells the list only where the new items went.
        mutableClassDefByOrNull("Ltv/twitch/android/core/adapters/TwitchSectionAdapter;")?.let { adapter ->
            val insert = adapter.methods.firstOrNull {
                it.name == "didInsertInSection" && it.parameterTypes.size == 3 && it.implementation != null
            } ?: throw PatchException("Lists no longer report added items as expected")
            val first = insert.implementation!!.registerCount - 4
            insert.addInstructions(
                0,
                """
                    invoke-static {v$first, v${first + 1}, v${first + 2}, v${first + 3}}, $PURPLE_HOME->inserted(Ljava/lang/Object;Ljava/lang/Object;II)V
                    return-void
                """,
            )
        }
        // For the report: how often the Following page fills its list and asks for more.
        mutableClassDefByOrNull("Ltv/twitch/android/feature/followed/FollowedListPresenter;")?.let { presenter ->
            presenter.methods.firstOrNull { it.name == "bindContent" && it.implementation != null }
                ?.addInstruction(0, "invoke-static {}, $PURPLE_HOME->bound()V")
            presenter.methods.firstOrNull { it.name == "requestMoreContent" && it.implementation != null }
                ?.addInstruction(0, "invoke-static {}, $PURPLE_HOME->moreRequested()V")
        }
        enableFeature("enablePurpleHome")
    }
}
