package app.template.patches.fotmob.matchtabs

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.fotmob.controls.FOTMOB_EXTENSION
import app.template.patches.fotmob.controls.FotMobControlsCategory
import app.template.patches.fotmob.controls.fotMobControls
import app.template.patches.shared.Constants.COMPATIBILITY_FOTMOB
import app.template.patches.shared.hevalcontrols.HevalFeature
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderSwitchElement
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val MATCH_TABS = "Lapp/template/extension/fotmob/MatchTabs;"
private const val MATCH = "Lcom/fotmob/models/Match;"
private const val MATCH_FACT = "Lcom/fotmob/android/feature/match/model/MatchFact;"
private const val FACTS_KEY = "Facts"

/** A match page tab with a hide switch: its descriptor key, and the name shown in Patch settings. */
internal class HideableTab(val key: String, val label: String) {
    /** MatchTabs.switchId: the prefix plus the key in lower case. */
    val featureId = "fotmob.hide_match_tab_${key.lowercase()}"
}

/** Facts is never hidden and Odds belongs to "Hide betting content". "Ltc" is the commentary tab. */
internal val HIDEABLE_TABS = listOf(
    HideableTab("Ltc", "Commentary"),
    HideableTab("Lineup", "Lineup"),
    HideableTab("Table", "Table"),
    HideableTab("Stats", "Stats"),
    HideableTab("Playoff", "Playoff"),
    HideableTab("H2H", "H2H"),
)

internal val MATCH_TAB_FEATURES: List<HevalFeature> = HIDEABLE_TABS.map { tab ->
    HevalFeature(
        id = tab.featureId,
        name = "Hide ${tab.label} tab",
        description = "Hides the ${tab.label} tab on match pages.",
        checklist = "Hide match page tabs",
        label = tab.label,
        category = FotMobControlsCategory.MATCH_PAGE,
        default = false,
    )
}

private val TAB_CONSTRUCTOR = listOf("I", "Ljava/lang/String;", "Lkotlin/jvm/functions/Function0;", "Ljava/lang/Class;")

private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.stringRef() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun Instruction.writesRegister(register: Int): Boolean {
    if (!opcode.setsRegister() || this !is OneRegisterInstruction) return false
    return registerA == register || (opcode.setsWideRegister() && registerA + 1 == register)
}

/** One `tabs.add(descriptor)` of a hideable tab, with the registers the replacement call reads. */
private class TabSite(val key: String, val add: Int, val list: Int, val tab: Int, val match: Int, val keyRegister: Int)

/**
 * Finds every hideable tab's add in the tab list builder and checks, before anything is edited, that
 * the replacement call can read its four registers there:
 * - the key: the `const-string` of the tab's key, which the descriptor constructor (I, String,
 *   Function0, Class) takes as its second argument, in a straight run (nothing writes its register and
 *   no branch target) up to the add that directly follows the constructor;
 * - the list and descriptor: the add's own registers (the add has no result, so replacing it with a void
 *   static call writes nothing);
 * - the Match: the register of the builder's `iget-object MatchFact.<Match field>` that is read before
 *   the first tab. Nothing writes it between the read and the add, and no earlier jump lands between the
 *   read and the add (the jump that skips the tabs when there is no MatchFact goes past every add), so
 *   it holds the Match on every path to the add;
 * - every register is a 4-bit operand (rule 11).
 */
private fun List<Instruction>.tabSites(labels: List<Boolean>, where: String): List<TabSite> {
    fun only(predicate: (Instruction) -> Boolean, what: String): Int {
        val found = indices.filter { predicate(this[it]) }
        return found.singleOrNull() ?: throw PatchException("$where: ${found.size} $what, expected one")
    }
    fun keyIndex(key: String) = only(
        { (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) && it.stringRef() == key },
        "const-string \"$key\"",
    )

    val facts = keyIndex(FACTS_KEY)
    val matchReads = (0 until facts).filter { index ->
        val insn = this[index]
        val field = (insn as? ReferenceInstruction)?.reference as? FieldReference
        insn.opcode == Opcode.IGET_OBJECT && field?.definingClass == MATCH_FACT && field.type == MATCH
    }
    val matchRead = matchReads.lastOrNull() ?: throw PatchException("$where: no read of MatchFact's Match before the Facts tab")
    val match = (this[matchRead] as OneRegisterInstruction).registerA
    val descriptorTypes = mutableSetOf<String>()

    val sites = HIDEABLE_TABS.map { tab ->
        val const = keyIndex(tab.key)
        val key = (this[const] as OneRegisterInstruction).registerA
        val ctor = const + 1 + (const + 1 until size).indexOfFirst { index ->
            val ref = this[index].methodRef()
            this[index].opcode == Opcode.INVOKE_DIRECT && ref?.name == "<init>" &&
                ref.parameterTypes.map(CharSequence::toString) == TAB_CONSTRUCTOR
        }
        if (ctor <= const) throw PatchException("$where: no tab descriptor constructor after \"${tab.key}\"")
        val ctorCall = this[ctor] as FiveRegisterInstruction
        if (ctorCall.registerE != key) {
            throw PatchException("$where: the descriptor of \"${tab.key}\" does not take the key string (v$key) as its key")
        }
        descriptorTypes += this[ctor].methodRef()!!.definingClass
        val addCall = this[ctor + 1]
        val addRef = addCall.methodRef()
        if (addCall.opcode != Opcode.INVOKE_VIRTUAL || addRef == null || addRef.definingClass != "Ljava/util/ArrayList;" || addRef.name != "add" ||
            addRef.parameterTypes.map(CharSequence::toString) != listOf("Ljava/lang/Object;")
        ) {
            throw PatchException("$where: the descriptor of \"${tab.key}\" is not added to an ArrayList right after its constructor")
        }
        addCall as FiveRegisterInstruction
        if (addCall.registerD != ctorCall.registerC) throw PatchException("$where: \"${tab.key}\": the add is not of the new descriptor")
        if (getOrNull(ctor + 2)?.opcode in setOf(Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_OBJECT, Opcode.MOVE_RESULT_WIDE)) {
            throw PatchException("$where: \"${tab.key}\": the add result is used")
        }
        val add = ctor + 1
        // Straight run from the key to the add, and the key register still holds the key at the add.
        if ((const + 1..add).any { labels[it] }) throw PatchException("$where: \"${tab.key}\": a branch target between its key and its add")
        if ((const + 1 until add).any { this[it].writesRegister(key) }) {
            throw PatchException("$where: \"${tab.key}\": v$key is overwritten between the key and the add")
        }
        if (matchRead >= add) throw PatchException("$where: \"${tab.key}\" is added before the Match is read")
        if ((matchRead + 1..add).any { this[it].writesRegister(match) }) {
            throw PatchException("$where: \"${tab.key}\": the Match register v$match is overwritten before the add")
        }
        TabSite(tab.key, add, addCall.registerC, addCall.registerD, match, key).also { site ->
            if (listOf(site.list, site.tab, site.match, site.keyRegister).any { it > 15 }) {
                throw PatchException("$where: \"${tab.key}\": a register of the replacement call does not fit invoke-static (rule 11)")
            }
        }
    }
    if (descriptorTypes.size != 1) throw PatchException("$where: the tabs use ${descriptorTypes.size} descriptor classes: $descriptorTypes")
    if (sites.map { it.list }.distinct().size != 1) throw PatchException("$where: the tabs are added to different list registers")
    return sites
}

/**
 * The Match read must dominate every tab add: no jump from outside the range (a forward jump before the
 * read, or a back-edge after the last add) and no switch case (read from the payloads, since the switch
 * instruction itself only points at its payload) may land inside the range after the read, so every path
 * to an add runs the read. Jumps from inside the range to outside it are fine. (A try handler landing in
 * the range is not checked; the builder has none.)
 */
private fun requireMatchDominates(code: List<com.android.tools.smali.dexlib2.builder.BuilderInstruction>, sites: List<TabSite>, matchRead: Int, where: String) {
    val last = sites.maxOf { it.add }
    val inside = matchRead + 1..last
    for ((index, insn) in code.withIndex()) {
        if (index in matchRead..last) continue
        val targets: List<Int> = when (insn.opcode) {
            Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH -> emptyList() // the target is the payload, its cases are checked below
            else -> listOfNotNull((insn as? BuilderOffsetInstruction)?.target?.location?.index)
        } + ((insn as? SwitchPayload)?.switchElements.orEmpty()).mapNotNull { (it as? BuilderSwitchElement)?.target?.location?.index }
        targets.firstOrNull { it in inside }?.let {
            throw PatchException("$where: the jump or switch case at $index lands inside the Match read..tabs range ($it), so the read may be skipped")
        }
    }
}

/**
 * Unnamed; "Hide match tabs" and Spoiler-free mode depend on it. Replaces the `ArrayList.add(descriptor)`
 * of the Ltc, Lineup, Table, Stats, Playoff and H2H tabs in the match page's tab list builder with
 * `MatchTabs.add(list, descriptor, match, key)`, which adds the tab unless a switch or Spoiler-free mode
 * leaves it out (Facts and Odds are not touched). The call writes no register: the list, the
 * descriptor, the key string and the builder's Match (read from MatchFact before the Facts tab) are all
 * stock registers, and the add had no result. A switch that is not registered reads as off, so the hook
 * alone changes nothing.
 */
internal val matchTabsHookPatch = bytecodePatch(
    description = "Registers the FotMob match page tab hook.",
) {
    compatibleWith(COMPATIBILITY_FOTMOB)

    dependsOn(fotMobControls.patch)

    extendWith(FOTMOB_EXTENSION)

    execute {
        // Loud failure when extensions/fotmob.mpe lacks the class.
        classDefBy(MATCH_TABS)

        val builder = MatchTabsBuilderFingerprint.method
        val where = "${builder.definingClass}->${builder.name}"
        val code = builder.implementation!!.instructions
        val insns = code.toList()
        val labels = code.map { it.location.labels.isNotEmpty() }
        val sites = insns.tabSites(labels, where)
        val matchRead = (0 until insns.indexOfFirst { it.stringRef() == FACTS_KEY }).last { index ->
            val field = (insns[index] as? ReferenceInstruction)?.reference as? FieldReference
            insns[index].opcode == Opcode.IGET_OBJECT && field?.definingClass == MATCH_FACT && field.type == MATCH
        }
        requireMatchDominates(code, sites, matchRead, where)

        for (site in sites) {
            builder.replaceInstruction(
                site.add,
                "invoke-static { v${site.list}, v${site.tab}, v${site.match}, v${site.keyRegister} }, " +
                    "$MATCH_TABS->add(Ljava/util/List;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)V",
            )
            if (builder.implementation!!.instructions[site.add].opcode != Opcode.INVOKE_STATIC) {
                throw PatchException("$where: the replacement of the \"${site.key}\" add was not applied")
            }
        }
    }
}

// Several Patch settings switches in one patch (2026-12-01, 243): one per hideable match page tab, all
// off by default. The hiding itself is MatchTabs.add.
@Suppress("unused")
val hideMatchTabsPatch = bytecodePatch(
    name = "Hide match tabs",
    description = "Adds switches to hide tabs on the match page.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FOTMOB)

    dependsOn(fotMobControls.patch, matchTabsHookPatch)

    execute {
        MATCH_TAB_FEATURES.forEach { fotMobControls.register(it) }
    }
}
