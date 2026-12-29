package patches.olx.southasia

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/*
 * OLX India — remove the promoted "Elite" placements from the listing feed.
 *
 * What the reporter sees (issue 24, 2026-10-17): a search result list in which most rows are
 * oversized ELITE seller cards carrying inline Chat and Call buttons, several of them from the same
 * dealer. Those are OLX's own paid promotions, not third-party ad SDK inventory, so the ad-removal
 * patch does not touch them.
 *
 * Where they come from:
 *
 *   - An ad widget whose ad item reports elite seller is rendered as
 *     SearchExperienceWidget$Type.AD_ELITE_LIST_TILE instead of the normal compact tile. The
 *     decision is made per item when the listing adapter computes the view type:
 *     getWidgetType() == Type.AD, then getEliteSeller() on the AdItem picks the oversized tile.
 *     20.07.001: in the listing adapter `adapters/f` itself. 20.12.005: in its results subclass
 *     `Lh3e;` (extends `adapters/a`), which inherits the final list setters patched here.
 *   - The listing page also has its own promotion slot, the buyer-matchmaking widget
 *     (SearchExperienceWidget$Type.LISTING_ELITE_BUYER_RECOMMENDATION), inserted at a server-driven
 *     position.
 *
 * STRATEGY: remove the promoted entries from the list the adapter renders, at the two points where
 * that list is handed over, rather than changing how a promoted item is drawn. Drawing an elite ad
 * as an ordinary tile would leave the same ad in the feed with the same repeated-dealer flood; the
 * request is to remove them.
 *
 * The two injection sites are the listing adapter's own list setters. Their names move with every
 * release, so both are found by shape:
 *
 *               whole list (first page, refresh)     append (next page)
 *   20.07.001   adapters/f;->p(List)V                adapters/f;->b(List)V
 *   20.12.005   adapters/a;->r(List)V                adapters/a;->b(List)V
 *
 *   whole list: `iput-object p1, p0, <own List field>` ; `invoke-virtual notifyDataSetChanged()V` ;
 *               `return-void` — nothing else.
 *   append:     reads the same List field, `addAll(p1)`, then `notifyItemRangeInserted(II)V` with
 *               `p1.size()` as the count (20.12.005 first drops SUGGESTION_LABEL rows from p1 through
 *               its iterator, which the filter's mutable ArrayList result still supports).
 *
 * Both setters are `public final` with a single `List` parameter, and the class must also declare a
 * method taking a SearchExperienceWidget or SearchExperienceWidget$Type (both unobfuscated domain
 * types). The patch requires exactly one class to match all of that and fails otherwise.
 *
 * Both are filtered through the same helper, so the adapter's list, the results fragments and the
 * adapter's own index helpers stay consistent: the fragments read the same filtered list, the
 * indexed insert (20.12.005 `k(int, SearchExperienceWidget)`) bounds-checks its index and the
 * by-type removal (20.12.005 `q(Type)`) scans, so a shorter list degrades to a no-op rather than an
 * out-of-bounds crash.
 *
 * The filter itself lives in the extension dex (app.proxma.olxsa.EliteFilter) because it needs a
 * loop and an instanceof test, and is reflection-based because the extension subproject has no OLX
 * classes on its classpath. It fails open: any reflection failure keeps the widget, so the worst
 * case is stock behaviour, never a crash.
 */

private const val SEARCH_EXPERIENCE_WIDGET =
    "Lcom/olxgroup/panamera/domain/buyers/listings/entity/SearchExperienceWidget;"
private const val SEARCH_EXPERIENCE_WIDGET_TYPE =
    "Lcom/olxgroup/panamera/domain/buyers/listings/entity/SearchExperienceWidget\$Type;"

private fun Method.isPublicFinalListSetter() =
    AccessFlags.PUBLIC.isSet(accessFlags) && AccessFlags.FINAL.isSet(accessFlags) &&
        !AccessFlags.STATIC.isSet(accessFlags) && returnType == "V" &&
        parameterTypes.map { it.toString() } == listOf("Ljava/util/List;")

private fun Method.instructionList() = implementation?.instructions?.toList().orEmpty()

private fun Method.calls(name: String, descriptorSuffix: String) = instructionList().any { insn ->
    val reference = (insn as? ReferenceInstruction)?.reference as? MethodReference
    reference != null && reference.name == name &&
        reference.parameterTypes.joinToString("", "(", ")") + reference.returnType == descriptorSuffix
}

/**
 * The whole-list setter's List field, or null when the method is not exactly
 * `iput-object p1, p0, <own>:List ; invoke-virtual notifyDataSetChanged()V ; return-void`.
 */
private fun Method.wholeListField(owner: String): String? {
    if (!isPublicFinalListSetter()) return null
    val body = instructionList()
    if (body.map { it.opcode } != listOf(Opcode.IPUT_OBJECT, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID)) {
        return null
    }
    val field = (body[0] as ReferenceInstruction).reference as FieldReference
    if (field.definingClass != owner || field.type != "Ljava/util/List;") return null
    if (!calls("notifyDataSetChanged", "()V")) return null
    return field.name
}

/** Whether the method is the append setter: own List field + addAll + notifyItemRangeInserted. */
private fun Method.isAppendSetter(owner: String, listField: String): Boolean {
    if (!isPublicFinalListSetter()) return false
    val readsListField = instructionList().any { insn ->
        val field = (insn as? ReferenceInstruction)?.reference as? FieldReference
        insn.opcode == Opcode.IGET_OBJECT && field != null &&
            field.definingClass == owner && field.name == listField && field.type == "Ljava/util/List;"
    }
    return readsListField && calls("addAll", "(Ljava/util/Collection;)Z") &&
        calls("notifyItemRangeInserted", "(II)V")
}

private fun ClassDef.handlesSearchExperienceWidgets() = methods.any { method ->
    method.parameterTypes.any {
        it.toString() == SEARCH_EXPERIENCE_WIDGET || it.toString() == SEARCH_EXPERIENCE_WIDGET_TYPE
    }
}

private data class ListingAdapterSetters(val adapter: String, val setList: String, val appendList: String)

private const val FILTER_INVOCATION = """
    invoke-static {p1}, Lapp/proxma/olxsa/EliteFilter;->drop(Ljava/util/List;)Ljava/util/List;
    move-result-object p1
"""

@Suppress("unused")
val removeEliteSouthAsiaPatch = bytecodePatch(
    name = "Remove Elite promotions",
    description = "Removes the promoted Elite seller cards and the buyer-matchmaking " +
        "recommendation slot from OLX India's listing feed — OLX's own paid placements, which the " +
        "ad-removal patch does not cover.",
) {
    compatibleWith(COMPATIBILITY_OLX_SOUTHASIA)
    extendWith("extensions/extension.mpe")

    execute {
        val candidates = mutableListOf<ListingAdapterSetters>()
        classDefForEach { classDef ->
            val owner = classDef.type
            val wholeList = classDef.methods.mapNotNull { m -> m.wholeListField(owner)?.let { m.name to it } }
            for ((setName, listField) in wholeList) {
                val appends = classDef.methods.filter { it.isAppendSetter(owner, listField) }
                if (appends.size == 1 && classDef.handlesSearchExperienceWidgets()) {
                    candidates += ListingAdapterSetters(owner, setName, appends.single().name)
                }
            }
        }
        // Fail loudly rather than ship a feed that still shows the cards, or patch the wrong list.
        check(candidates.size == 1) { "expected exactly one listing adapter, found $candidates" }
        val (adapter, setName, appendName) = candidates.single()

        val adapterClass = mutableClassDefBy(adapter)
        val setList = adapterClass.methods.single { it.name == setName && it.isPublicFinalListSetter() }
        val appendList = adapterClass.methods.single { it.name == appendName && it.isPublicFinalListSetter() }

        // p1 is the List parameter in both; it is overwritten with the filtered list before any use.
        setList.addInstructions(0, FILTER_INVOCATION.trimIndent())
        appendList.addInstructions(0, FILTER_INVOCATION.trimIndent())

        println(
            "OLX India remove Elite promotions: filtered the listing feed at " +
                "$adapter->$setName(List) and ->$appendName(List); promoted Elite seller cards and " +
                "the LISTING_ELITE_BUYER_RECOMMENDATION slot no longer reach the adapter",
        )
    }
}
