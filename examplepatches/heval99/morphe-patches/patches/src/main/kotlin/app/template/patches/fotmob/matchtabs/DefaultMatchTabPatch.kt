package app.template.patches.fotmob.matchtabs

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.fotmob.controls.FotMobControlsCategory
import app.template.patches.fotmob.controls.fotMobControls
import app.template.patches.shared.Constants.COMPATIBILITY_FOTMOB
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.morphe.patcher.util.findFreeRegister
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal const val FOTMOB_MATCH_ACTIVITY = "Lcom/fotmob/android/feature/match/ui/MatchActivity;"
internal const val VIEW_PAGER2 = "Landroidx/viewpager2/widget/ViewPager2;"
internal const val OPEN_TAB_CALL = "$MATCH_TABS->openTab(Landroid/view/View;ILjava/util/List;)Z"
internal const val SHOW_PAGE_STUB = "showPage"

/** "Default match tab" options: one per hideable tab (Facts is the stock start, Odds belongs to betting). */
internal val DEFAULT_MATCH_TAB_FEATURES: List<HevalFeature> = HIDEABLE_TABS.map { tab ->
    HevalFeature(
        id = "fotmob.match_tab_${tab.key.lowercase()}",
        name = tab.label,
        description = "Match pages open on the ${tab.label} tab when the match has it.",
        category = FotMobControlsCategory.MATCH_PAGE,
        default = false,
        icon = "tabs",
        choice = "Default match tab",
    )
}

private fun Instruction.fieldRef() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference
private val FieldReference.smali get() = "$definingClass->$name:$type"

/** The fragment class of the Facts tab: the `const-class` right before the builder's "Facts" key. */
internal fun factsFragmentType(builder: Method): String {
    val insns = builder.implementation?.instructions?.toList() ?: throw PatchException("the tab list builder has no code")
    val facts = insns.indices.singleOrNull { i ->
        (insns[i].opcode == Opcode.CONST_STRING || insns[i].opcode == Opcode.CONST_STRING_JUMBO) &&
            ((insns[i] as ReferenceInstruction).reference as StringReference).string == "Facts"
    } ?: throw PatchException("the tab list builder does not name \"Facts\" once")
    val classAt = (facts - 1 downTo maxOf(0, facts - 6)).firstOrNull { insns[it].opcode == Opcode.CONST_CLASS }
        ?: throw PatchException("no const-class right before the builder's \"Facts\" key")
    return ((insns[classAt] as ReferenceInstruction).reference as TypeReference).type
}

/**
 * The attach listener's Facts jump, with what the hook reads at it:
 * - [call]: `pager.setCurrentItem(index)` behind `instance-of <Facts fragment>` and `iget-object pager,
 *   activity, MatchActivity.<ViewPager2>` + null check, the last such call before "show_lineup";
 * - [activity]: the MatchActivity register the pager was read from;
 * - [adapter] / [tabs]: MatchActivity's pager adapter field and the adapter's List field, read earlier in
 *   the listener (`iget-object MatchActivity.<adapter>`, then `iget-object <adapter>.<List>`);
 * - [request]: the String the listener compares with "show_lineup" (the notification's change id);
 * - [flags]: the two MatchActivity booleans the listener reads after it (open the pass map, show the
 *   player's in-game stats), the other notification requests.
 */
internal class FactsJump(
    val call: Int,
    val pager: Int,
    val index: Int,
    val activity: Int,
    val adapter: FieldReference,
    val tabs: FieldReference,
    val request: FieldReference,
    val flags: List<FieldReference>,
)

internal fun factsJump(listener: Method, factsFragment: String): FactsJump {
    val where = "${listener.definingClass}->${listener.name}"
    val code = listener.implementation?.instructions?.toList() ?: throw PatchException("$where has no code")
    val lineup = code.indices.singleOrNull { i ->
        code[i].opcode == Opcode.CONST_STRING && ((code[i] as ReferenceInstruction).reference as StringReference).string == "show_lineup"
    } ?: throw PatchException("$where: no single const-string \"show_lineup\"")

    fun isSetCurrentItem(insn: Instruction) = insn.opcode == Opcode.INVOKE_VIRTUAL && insn.methodRef()?.let {
        it.definingClass == VIEW_PAGER2 && it.name == "setCurrentItem" && it.returnType == "V" &&
            it.parameterTypes.map(CharSequence::toString) == listOf("I")
    } == true
    val calls = (0 until lineup).filter { isSetCurrentItem(code[it]) }
    val call = calls.singleOrNull() ?: throw PatchException("$where: ${calls.size} setCurrentItem(I) calls before \"show_lineup\", expected one")
    if (call < 4) throw PatchException("$where: setCurrentItem at $call has no Facts check before it")

    val invoke = code[call] as FiveRegisterInstruction
    val read = code[call - 2]
    val readField = read.fieldRef()
    val check = code[call - 4]
    if (code[call - 1].opcode != Opcode.IF_EQZ || (code[call - 1] as OneRegisterInstruction).registerA != invoke.registerC ||
        read.opcode != Opcode.IGET_OBJECT || readField == null || readField.definingClass != FOTMOB_MATCH_ACTIVITY || readField.type != VIEW_PAGER2 ||
        (read as TwoRegisterInstruction).registerA != invoke.registerC || code[call - 3].opcode != Opcode.IF_EQZ ||
        check.opcode != Opcode.INSTANCE_OF || ((check as ReferenceInstruction).reference as TypeReference).type != factsFragment
    ) {
        throw PatchException("$where: the setCurrentItem at $call is not `if (fragment instanceof $factsFragment && pager != null)`")
    }
    val activity = (read as TwoRegisterInstruction).registerB

    // The adapter and its tab list: MatchActivity.<T> followed by T.<List>, a single such pair before the jump.
    val pairs = (0 until call).mapNotNull { i ->
        val outer = code[i].takeIf { it.opcode == Opcode.IGET_OBJECT }?.fieldRef()
            ?.takeIf { it.definingClass == FOTMOB_MATCH_ACTIVITY && it.type.startsWith("L") && it.type != VIEW_PAGER2 } ?: return@mapNotNull null
        val inner = (i + 1 until call).firstNotNullOfOrNull { j ->
            code[j].takeIf { it.opcode == Opcode.IGET_OBJECT }?.fieldRef()
                ?.takeIf { it.definingClass == outer.type && it.type == "Ljava/util/List;" }
        } ?: return@mapNotNull null
        outer to inner
    }.distinctBy { (outer, inner) -> outer.smali + inner.smali }
    val (adapter, tabs) = pairs.singleOrNull() ?: throw PatchException("$where: ${pairs.size} adapter/tab list reads, expected one")

    val requestRead = code.getOrNull(lineup + 1)
    val request = requestRead?.takeIf { it.opcode == Opcode.IGET_OBJECT && (it as TwoRegisterInstruction).registerB == activity }
        ?.fieldRef()?.takeIf { it.definingClass == FOTMOB_MATCH_ACTIVITY && it.type == "Ljava/lang/String;" }
        ?: throw PatchException("$where: \"show_lineup\" is not compared with a MatchActivity String read from v$activity")
    val flags = (lineup until code.size).mapNotNull { i ->
        code[i].takeIf { it.opcode == Opcode.IGET_BOOLEAN }?.fieldRef()?.takeIf { it.definingClass == FOTMOB_MATCH_ACTIVITY }
    }.distinctBy { it.smali }
    if (flags.size != 2) throw PatchException("$where: ${flags.size} MatchActivity request flags after \"show_lineup\", expected two")

    return FactsJump(call, invoke.registerC, invoke.registerD, activity, adapter, tabs, request, flags)
}

/** ViewPager2.setCurrentItem(int, boolean): the (I, Z)V method setCurrentItem(int) delegates to (R8 renames it). */
internal fun setCurrentItemSmooth(setCurrentItem: Method): MethodReference {
    val calls = setCurrentItem.implementation?.instructions?.mapNotNull { insn ->
        insn.methodRef()?.takeIf {
            insn.opcode == Opcode.INVOKE_VIRTUAL && it.definingClass == VIEW_PAGER2 && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("I", "Z")
        }
    }.orEmpty()
    return calls.singleOrNull() ?: throw PatchException("ViewPager2.setCurrentItem(I) makes ${calls.size} (IZ)V calls, expected one")
}

// Default match tab (2026-12-21, 245). The match page creates every tab page at once (offscreen limit 10);
// when the Facts page attaches, the activity's attach listener calls pager.setCurrentItem(factsIndex). That
// call now first checks that no notification asked for a tab (the change id, the pass map and player stats
// flags the listener handles next); then MatchTabs.openTab moves the pager to the chosen tab when the tab list
// has it, else the stock call runs. The listener is registered after super.onCreate, so pages restored on
// recreation do not pass through it and the restored tab stays. Event taps that open Commentary use another
// path and are untouched.
@Suppress("unused")
val defaultMatchTabPatch = bytecodePatch(
    name = "Default match tab",
    description = "Adds a setting to open match pages on the tab you choose.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FOTMOB)

    dependsOn(fotMobControls.patch, matchTabsHookPatch)

    execute {
        // 1. Resolve everything before editing: the Facts fragment, the listener's jump, ViewPager2's (I, Z) call.
        val factsFragment = factsFragmentType(MatchTabsBuilderFingerprint.method)
        val listener = MatchFragmentAttachFingerprint.method
        if (AccessFlags.STATIC.isSet(listener.accessFlags)) throw PatchException("the attach listener is static")
        val jump = factsJump(listener, factsFragment)
        val pagerSetter = classDefBy(VIEW_PAGER2).methods.singleOrNull {
            it.name == "setCurrentItem" && it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf("I")
        } ?: throw PatchException("ViewPager2.setCurrentItem(I) is gone")
        val showPage = setCurrentItemSmooth(pagerSetter)
        val stub = mutableClassDefBy(MATCH_TABS).methods.singleOrNull {
            it.name == SHOW_PAGE_STUB && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Object;", "I", "Z")
        } ?: throw PatchException("$MATCH_TABS->$SHOW_PAGE_STUB(Object, int, boolean) is gone")
        val stubCode = stub.instructions.toList()
        if (stub.implementation?.registerCount != 3 || stubCode.map { it.opcode } != listOf(Opcode.RETURN_VOID)) {
            throw PatchException("$MATCH_TABS->$SHOW_PAGE_STUB is not the empty three-register stub")
        }

        // 2. The stub becomes ((ViewPager2) pager).setCurrentItem(index, smooth).
        stub.addInstructionsChecked(
            0,
            """
                check-cast p0, $VIEW_PAGER2
                invoke-virtual { p0, p1, p2 }, ${showPage.definingClass}->${showPage.name}(IZ)V
            """.trimIndent(),
        )

        // 3. Before the Facts jump: any notification request keeps the stock call; otherwise openTab decides.
        // One scratch register: dead at the call (the listener writes it again before any read).
        val scratch = listener.findFreeRegister(jump.call, jump.activity, jump.pager, jump.index)
        if (listOf(scratch, jump.activity, jump.pager, jump.index).any { it > 15 }) {
            throw PatchException("the Facts jump hook needs v$scratch, v${jump.activity}, v${jump.pager}, v${jump.index} in 4-bit operands")
        }
        listener.requireNoBranchTargetAt(jump.call, "default match tab")
        val s = "v$scratch"
        val a = "v${jump.activity}"
        listener.addInstructionsWithLabelsChecked(
            jump.call,
            """
                iget-boolean $s, $a, ${jump.flags[0].smali}
                if-nez $s, :heval_stock
                iget-boolean $s, $a, ${jump.flags[1].smali}
                if-nez $s, :heval_stock
                iget-object $s, $a, ${jump.request.smali}
                if-nez $s, :heval_stock
                iget-object $s, $a, ${jump.adapter.smali}
                iget-object $s, $s, ${jump.tabs.smali}
                invoke-static { v${jump.pager}, v${jump.index}, $s }, $OPEN_TAB_CALL
                move-result $s
                if-nez $s, :heval_done
            """.trimIndent(),
            ExternalLabel("heval_stock", listener.getInstruction(jump.call)),
            ExternalLabel("heval_done", listener.getInstruction(jump.call + 1)),
        )

        DEFAULT_MATCH_TAB_FEATURES.forEach { fotMobControls.register(it) }
    }
}
