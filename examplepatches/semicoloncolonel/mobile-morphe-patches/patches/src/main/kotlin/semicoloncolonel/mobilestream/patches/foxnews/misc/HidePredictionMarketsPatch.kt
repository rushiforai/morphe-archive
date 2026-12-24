package semicoloncolonel.mobilestream.patches.foxnews.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import semicoloncolonel.mobilestream.patches.foxnews.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.forEachMatchingMethod

// ─────────────────────────────────────────────────────────────────────────────
// Fox News 5.49.2 — Hide prediction markets.
//
// Fox News embeds Kalshi market widgets (widgets.kalshi.com) in articles and
// live blogs. Each embed arrives as a web view component, and the article and
// live-blog item factories turn it into a list item (a dedicated Kalshi card,
// or a generic web view card). Every list those two factories return is
// passed through PredictionMarkets, which removes the items whose embed loads
// Kalshi, Polymarket, or PredictIt, so no empty space is left behind.
//
// 5.55.0 renames both factories. There, each one has a single method that builds
// the list, takes the components as a List, and checks for a WebviewComponent.
// ─────────────────────────────────────────────────────────────────────────────

private const val MARKETS = "Lsemicoloncolonel/mobilestream/extension/shared/misc/PredictionMarkets;"

private val FACTORIES = listOf(
    "Lcom/foxnews/article/factory/ArticleDetailItemEntryListFactory;",
    "Lcom/foxnews/liveblog/factory/LiveBlogPostComponentItemEntryListFactory;",
)

private const val LIST = "Ljava/util/List;"
private const val ARRAY_LIST = "Ljava/util/ArrayList;"
private const val WEBVIEW_COMPONENT = "Lcom/foxnews/network/models/response/WebviewComponent;"

private fun Method.buildsWebViewItems() =
    returnType in setOf(LIST, ARRAY_LIST) &&
        parameterTypes.firstOrNull()?.toString() == LIST &&
        implementation?.instructions?.any {
            it.opcode == Opcode.INSTANCE_OF &&
                ((it as ReferenceInstruction).reference as TypeReference).type == WEBVIEW_COMPONENT
        } == true

/** Filters every list the method returns, and returns how many returns there were. */
private fun MutableMethod.filterReturnedLists(): Int {
    val instructions = implementation?.instructions?.toList() ?: return 0
    val returns = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN_OBJECT }
    // From the end, so earlier indices stay valid.
    returns.reversed().forEach { index ->
        val register = (instructions[index] as OneRegisterInstruction).registerA
        // The filter returns the list it was given or a new ArrayList.
        val cast = if (returnType == ARRAY_LIST) "check-cast v$register, $ARRAY_LIST" else ""
        // The return itself is replaced, because branches can jump straight to
        // it and would skip code added in front of it.
        replaceInstruction(
            index,
            "invoke-static/range { v$register .. v$register }, $MARKETS->filterFoxItems(Ljava/util/List;)Ljava/util/List;",
        )
        addInstructions(
            index + 1,
            """
                move-result-object v$register
                $cast
                return-object v$register
            """.trimIndent(),
        )
    }
    return returns.size
}

@Suppress("unused")
val hidePredictionMarketsPatch = bytecodePatch(
    name = "Hide prediction markets",
    description = "Removes Kalshi and Polymarket market widgets from articles and live blogs.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    execute {
        val named = FACTORIES.filter { classDefByOrNull(it) != null }
        if (named.isNotEmpty()) {
            FACTORIES.forEach { type ->
                val hooked = mutableClassDefBy(type).methods
                    .filter { it.returnType == LIST }
                    .sumOf { it.filterReturnedLists() }
                if (hooked == 0) throw PatchException("$type returns no item lists")
            }
        } else {
            val hooked = forEachMatchingMethod({ true }, { it.buildsWebViewItems() }) {
                if (it.filterReturnedLists() == 0) throw PatchException("$it returns no item list")
            }
            if (hooked != FACTORIES.size) {
                throw PatchException("Expected the article and live-blog item lists, found $hooked")
            }
        }
    }
}
