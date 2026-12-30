package app.template.patches.besoccer.news

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.Constants.COMPATIBILITY_BESOCCER
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val PATCH = "Hide news tabs"
private const val NEWS = "Lcom/rdf/resultados_futbol/ui/news/NewsPagerFragment;"
private const val PAGE = "Lcom/rdf/resultados_futbol/core/models/Page;"
private const val LIST = "Ljava/util/List;"
internal const val SHOWN_NEWS_TABS = "hevalNewsTabs"
internal const val FIRST_NEWS_TAB = "hevalFirstNewsTab"

/** The page the app opens on when no other is asked for ("Featured"). */
private const val FEATURED = 1

internal object NewsOnCreateFingerprint : Fingerprint(
    definingClass = NEWS,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/** A tab of the news page by the page id the app's own list and the server's both use. */
private class HideableTab(val id: Int, key: String, title: String) {
    val option = booleanOption(
        key = key,
        default = false,
        title = "Hide $title",
        description = "Removes the $title tab from the news page.",
        required = true,
    )
}

private val HIDEABLE_TABS = listOf(
    HideableTab(6, "hideMyNews", "My News"),
    HideableTab(FEATURED, "hideFeatured", "Featured"),
    HideableTab(3, "hideMostViewed", "Most viewed"),
    HideableTab(5, "hideLatest", "Latest"),
    HideableTab(9, "hideOtherSports", "Others Sports"),
)

private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.fieldRef() = (this as? ReferenceInstruction)?.reference as? FieldReference

private fun helper(name: String, returnType: String, registers: Int, smali: String): MutableMethod = ImmutableMethod(
    NEWS,
    name,
    listOf(ImmutableMethodParameter(LIST, null, null)),
    returnType,
    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
    null,
    null,
    MutableMethodImplementation(registers),
).toMutable().apply { addInstructionsWithLabelsChecked(0, smali) }

/** The pages that are not hidden, in the app's order; all of them when none would be left. */
private fun shownTabs(getId: String, hidden: List<Int>): MutableMethod {
    val checks = hidden.joinToString("\n") { id ->
        """
            const/16 v4, $id
            if-eq v3, v4, :next
        """
    }
    return helper(
        SHOWN_NEWS_TABS, LIST, 6,
        """
            new-instance v0, Ljava/util/ArrayList;
            invoke-direct { v0 }, Ljava/util/ArrayList;-><init>()V
            invoke-interface { p0 }, $LIST->iterator()Ljava/util/Iterator;
            move-result-object v1
            :next
            invoke-interface { v1 }, Ljava/util/Iterator;->hasNext()Z
            move-result v2
            if-eqz v2, :done
            invoke-interface { v1 }, Ljava/util/Iterator;->next()Ljava/lang/Object;
            move-result-object v2
            check-cast v2, $PAGE
            invoke-virtual { v2 }, $getId
            move-result-object v3
            if-eqz v3, :keep
            invoke-virtual { v3 }, Ljava/lang/Integer;->intValue()I
            move-result v3
            $checks
            :keep
            invoke-virtual { v0, v2 }, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
            goto :next
            :done
            invoke-virtual { v0 }, Ljava/util/ArrayList;->isEmpty()Z
            move-result v1
            if-eqz v1, :shown
            return-object p0
            :shown
            return-object v0
        """,
    )
}

/** Where "Featured" is in the list, else the first page. */
private fun firstTab(getId: String): MutableMethod = helper(
    FIRST_NEWS_TAB, "I", 5,
    """
        const/4 v0, 0x0
        :next
        invoke-interface { p0 }, $LIST->size()I
        move-result v1
        if-ge v0, v1, :none
        invoke-interface { p0, v0 }, $LIST->get(I)Ljava/lang/Object;
        move-result-object v2
        check-cast v2, $PAGE
        invoke-virtual { v2 }, $getId
        move-result-object v2
        if-eqz v2, :skip
        invoke-virtual { v2 }, Ljava/lang/Integer;->intValue()I
        move-result v2
        const/4 v3, $FEATURED
        if-ne v2, v3, :skip
        return v0
        :skip
        add-int/lit8 v0, v0, 0x1
        goto :next
        :none
        const/4 v0, 0x0
        return v0
    """,
)

// 2026-12-26, 6.8.0: onCreate takes the server's page list or builds its own, and stores either in one place. The hidden
// pages leave the list right before that store. The start page is an index into the stored list (the asked page, else 1);
// that fallback becomes the place "Featured" really has.
@Suppress("unused")
val hideNewsTabsPatch = bytecodePatch(
    name = PATCH,
    description = "Hides the tabs you choose on the news page.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_BESOCCER)
    HIDEABLE_TABS.forEach { it.option() }

    execute {
        val hidden = HIDEABLE_TABS.filter { it.option.value == true }.map { it.id }
        if (hidden.isEmpty()) {
            throw PatchException("$PATCH: no tab is chosen; turn on at least one option or leave the patch off")
        }
        if (hidden.size == HIDEABLE_TABS.size) throw PatchException("$PATCH: all tabs are chosen; leave at least one option off")

        val method = NewsOnCreateFingerprint.method
        val insns = method.implementation!!.instructions.toList()
        fun fail(what: String): Nothing = throw PatchException("$PATCH: $what")

        // this.pages = list; this.startIndex = index
        val store = insns.indices.filter { insns[it].opcode == Opcode.IPUT_OBJECT && insns[it].fieldRef()?.let { f -> f.definingClass == NEWS && f.type == LIST } == true }
            .singleOrNull() ?: fail("the page list is not stored once")
        val start = insns.indices.filter { insns[it].opcode == Opcode.IPUT && insns[it].fieldRef()?.let { f -> f.definingClass == NEWS && f.type == "I" } == true }
            .singleOrNull() ?: fail("the start page is not stored once")
        val pages = insns[store].fieldRef()!!
        val list = insns[store] as TwoRegisterInstruction
        val index = insns[start] as TwoRegisterInstruction
        val fallback = insns[start - 1]
        val self = method.implementation!!.registerCount - 2
        if (start < store || list.registerB != self || index.registerB != self || maxOf(list.registerA, index.registerA, self) > 15 ||
            fallback.opcode != Opcode.MOVE || (fallback as TwoRegisterInstruction).registerA != index.registerA
        ) {
            fail("the start page is chosen in another way")
        }
        val ids = insns.mapNotNull { it.methodRef() }
            .filter { it.definingClass == PAGE && it.returnType == "Ljava/lang/Integer;" && it.parameterTypes.isEmpty() }.distinct()
        val getId = ids.singleOrNull() ?: fail("${ids.size} page id getters, expected one")

        // From the end: the fallback first. replaceInstruction keeps the jumps to it, and the jump of a found page to
        // the store behind it still skips the two new instructions.
        method.replaceInstruction(start - 1, "iget-object v${index.registerA}, v$self, $NEWS->${pages.name}:$LIST")
        method.addInstructionsChecked(
            start,
            """
                invoke-static { v${index.registerA} }, $NEWS->$FIRST_NEWS_TAB($LIST)I
                move-result v${index.registerA}
            """,
        )
        method.addInstructionsAtControlFlowLabelChecked(
            store,
            """
                invoke-static { v${list.registerA} }, $NEWS->$SHOWN_NEWS_TABS($LIST)$LIST
                move-result-object v${list.registerA}
            """,
        )
        mutableClassDefBy(NEWS).methods.apply {
            add(shownTabs("$PAGE->${getId.name}()Ljava/lang/Integer;", hidden))
            add(firstTab("$PAGE->${getId.name}()Ljava/lang/Integer;"))
        }
    }
}
