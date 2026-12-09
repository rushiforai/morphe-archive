package semicoloncolonel.mobilestream.patches.cna.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import semicoloncolonel.mobilestream.patches.cna.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.forEachMatchingMethod

// CNA (Channel NewsAsia) 4.5.2. Every ad in the app is drawn by the one custom
// view CnaAdsView: the banners and native ads in the home feed and sections,
// and the ads on program and video pages. Its two show methods, p and q (each
// takes an Advertisement first), now hide the view and return before they ask
// Google Ad Manager or AppLovin for an ad, so no ad loads.
//
// Hiding is not enough on its own. The home feed leaderboard (item_leader_ad)
// and the in-article inline ad (item_ads) are each a bare CnaAdsView used as a
// RecyclerView item's root. A RecyclerView measures every item by its layout
// params and does not honour setVisibility(GONE) on the item root the way a
// normal ViewGroup does, so a hidden CnaAdsView still reserves its measured
// height and leaves an empty band. So p and q also zero the view's layout
// height, which collapses the row; for an ad nested in a parent that does
// honour GONE the extra height change is harmless.
//
// The home feed builds its rows from entities in EntityToModelKt.toComponent,
// and two of those rows are ads: AdsComponent (the in-feed ad block) and
// FeaturedListAdsComponent (the sponsored featured list). toComponent now
// returns null for both, which its callers already skip, so the feed drops the
// whole row, label included, instead of leaving a collapsed CnaAdsView with its
// label still above it.

private const val CNA_ADS_VIEW = "Lcom/channelnewsasia/ui/custom_view/CnaAdsView;"
private const val ADVERTISEMENT = "Lcom/channelnewsasia/content/model/Advertisement;"
private const val ENTITY_TO_MODEL = "Lcom/channelnewsasia/content/mapper/EntityToModelKt;"
private const val COMPONENT = "Lcom/channelnewsasia/content/model/Component;"

private val AD_COMPONENTS = setOf(
    "Lcom/channelnewsasia/content/model/AdsComponent;",
    "Lcom/channelnewsasia/content/model/FeaturedListAdsComponent;",
)

@Suppress("unused")
val skipAdsPatch = bytecodePatch(
    name = "Skip ads",
    description = "Removes the ads in the feeds, sections, and articles, and the ads on program and video pages.",
) {
    category("Ads")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        // Every ad slot renders through CnaAdsView. Hiding the view, zeroing
        // its layout height, and returning at the top of its show methods
        // removes the ad, collapses the slot, and stops the ad request,
        // wherever the slot sits.
        val collapsed = forEachMatchingMethod(
            { it.type == CNA_ADS_VIEW },
            {
                it.name in setOf("p", "q") &&
                    it.returnType == "V" &&
                    it.parameterTypes.firstOrNull()?.toString() == ADVERTISEMENT
            },
        ) {
            // move-object/from16 copies "this" into a low register, so the
            // instructions encode even when the method's parameter register is
            // above v15 (q has eighteen locals, so p0 is v18). Setting the
            // layout height to 0 collapses the RecyclerView row; the null
            // guard skips it if the view is not laid out yet.
            it.addInstructionsWithLabels(
                0,
                """
                    move-object/from16 v0, p0
                    const/16 v1, 0x8
                    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
                    invoke-virtual {v0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup${'$'}LayoutParams;
                    move-result-object v1
                    if-eqz v1, :no_params
                    const/4 v2, 0x0
                    iput v2, v1, Landroid/view/ViewGroup${'$'}LayoutParams;->height:I
                    invoke-virtual {v0, v1}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup${'$'}LayoutParams;)V
                    :no_params
                    return-void
                """,
            )
        }
        if (collapsed == 0) throw PatchException("CnaAdsView show methods (p, q) not found")

        // Drop the ad rows from the home feed so no label or gap is left. The
        // callers of toComponent already skip a null result, so returning null
        // where it would have built an ad component removes the row cleanly.
        forEachMatchingMethod(
            { it.type == ENTITY_TO_MODEL },
            { it.name == "toComponent" && it.returnType == COMPONENT },
        ) { method ->
            val instructions = method.implementation!!.instructions.toList()
            val returnsToNull = mutableListOf<Pair<Int, Int>>()
            instructions.forEachIndexed { index, instruction ->
                val isConstructorCall = instruction.opcode == Opcode.INVOKE_DIRECT ||
                    instruction.opcode == Opcode.INVOKE_DIRECT_RANGE
                if (!isConstructorCall || instruction !is ReferenceInstruction) return@forEachIndexed
                val reference = instruction.reference as? MethodReference ?: return@forEachIndexed
                if (reference.name != "<init>" || reference.definingClass !in AD_COMPONENTS) return@forEachIndexed
                // The branch builds the ad component, then returns it on the
                // next instruction; make that return yield null instead.
                val next = instructions.getOrNull(index + 1) ?: return@forEachIndexed
                if (next.opcode == Opcode.RETURN_OBJECT && next is OneRegisterInstruction) {
                    returnsToNull += (index + 1) to next.registerA
                }
            }
            // Insert back to front so earlier indices stay valid.
            returnsToNull.sortedByDescending { it.first }.forEach { (returnIndex, register) ->
                val setNull = if (register <= 15) "const/4 v$register, 0x0" else "const/16 v$register, 0x0"
                method.addInstructions(returnIndex, setNull)
            }
        }
    }
}
