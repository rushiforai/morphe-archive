package app.template.patches.sofascore.details

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.isTwoAddress
import app.template.patches.shared.isWide
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.sofascore.controls.sofascoreControls
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.BuilderSwitchPayload
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/** The Details module and quick link filters in extensions/sofascore. */
internal const val DETAIL_MODULES = "Lapp/template/extension/sofascore/DetailModules;"

private const val EVENT_DETAILS_FRAGMENT = "Lcom/sofascore/results/event/details/EventDetailsFragment;"
private const val ANDROIDX_FRAGMENT = "Landroidx/fragment/app/Fragment;"

/** Details module enum constants the extension drops by name (DetailModules). */
internal val DETAIL_MODULE_HIDDEN_NAMES = listOf("TV_CHANNELS", "PREDICTIONS")

/**
 * Details module enum constants Spoiler-free mode drops on a hidden match page (DetailModules.SPOILER_MODULES):
 * how the match goes (momentum, shootout, aggregate, form, summary), who played best and the live graphs.
 */
internal val DETAIL_MODULE_SPOILER_NAMES = listOf(
    "ATTACK_MOMENTUM", "FIRST_LEG_AGG", "TEAM_FORM", "PENALTY_SHOOTOUT", "STATISTICS_SUMMARY",
    "BEST_PLAYERS", "DUAL_BEST_PLAYERS", "GAME_STARS", "GAME_LEADERS", "TOP_RATED_PLAYERS",
    "BASEBALL_TOP_PERFORMERS", "PLAYER_OF_THE_MATCH_INFO", "ICE_HOCKEY_INCIDENTS",
    "AMERICAN_FOOTBALL_GRAPH", "CRICKET_RUNS_PER_OVER_GRAPH", "CRICKET_WHEEL_GRAPH", "VOLLEYBALL_GRAPH",
    "BASEBALL_WIN_PROBABILITY_GRAPH", "TENNIS_POWER",
    // Phase 5 (2026-12-01): the live match tracker, highlights and streams, featured players, odds and MMA results.
    "LIVE_ACTION_WIDGET", "HIGHLIGHTED_MEDIA_ITEM", "STREAM_VIDEO", "FEATURED_PLAYERS", "FEATURED_ODDS", "ODDS_BUTTON",
    "MMA_POSTMATCH_VOTING", "MMA_STRIKE_ZONES", "PREMATCH_STANDINGS",
    // 2026-12-14: the period score table of every sport (baseball and ice hockey included).
    "TABLE_VIEW",
)

/** Quick link enum constants the extension drops by name (DetailModules). */
internal val QUICK_LINK_NAMES = listOf("TV_SCHEDULE", "DROPPING_ODDS", "PICKEM", "POTS")

private fun Method.holdsStrings(values: Collection<String>): Boolean {
    val strings = implementation?.instructions?.mapNotNull {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
    }?.toSet() ?: return false
    return strings.containsAll(values)
}

/** The enum whose <clinit> names every constant of [names] (the constant names are Enum.name() at runtime). */
internal fun BytecodePatchContext.enumWith(anchor: String, names: Collection<String>, what: String): ClassDef {
    val found = classDefByStrings(anchor).filter { classDef ->
        classDef.superclass == "Ljava/lang/Enum;" && classDef.methods.any { it.name == "<clinit>" && it.holdsStrings(names) }
    }
    return found.singleOrNull() ?: throw PatchException("Expected one $what enum, found ${found.map { it.type }}")
}

/** The constant names of the Details module enum (its <clinit> strings), for features that drop modules by name. */
internal fun BytecodePatchContext.detailModuleNames(): Set<String> =
    enumWith("TV_CHANNELS", DETAIL_MODULE_HIDDEN_NAMES + DETAIL_MODULE_SPOILER_NAMES, "Details module")
        .constantNames()

/** The strings of an enum's <clinit>: its constant names. */
internal fun ClassDef.constantNames(): Set<String> =
    methods.single { it.name == "<clinit>" }.implementation!!.instructions
        .mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }.toSet()

// EventDetailsFragment's module adder (26.11.16: p0(List, Z)V, called once by onViewCreated): the one
// (List, Z)V method of the kept fragment class. It walks the module list and adds each module's view
// by the enum's ordinal. The enum is checked in the patch (the cast of the list's elements).
internal object DetailModulesAdderFingerprint : Fingerprint(
    definingClass = EVENT_DETAILS_FRAGMENT,
    returnType = "V",
    parameters = listOf("Ljava/util/List;", "Z"),
    custom = { method, _ -> !AccessFlags.STATIC.isSet(method.accessFlags) && method.implementation != null },
)

/**
 * Hook of the Details module list: right at the start of the module adder, the list (p1) is passed
 * through DetailModules.filterModules(fragment, list). Shared by Hide TV channels, Hide predictions and
 * challenges and Spoiler-free mode; with every switch off the filter answers the list unchanged.
 */
internal val detailModulesHookPatch = bytecodePatch(
    description = "Lets Patch settings drop Details modules of the match page.",
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    dependsOn(sofascoreControls.patch)

    execute {
        classDefBy(DETAIL_MODULES)
        val moduleEnum = enumWith("TV_CHANNELS", DETAIL_MODULE_HIDDEN_NAMES + DETAIL_MODULE_SPOILER_NAMES, "Details module")
        val adder = DetailModulesAdderFingerprint.method
        val casts = adder.implementation!!.instructions.count {
            it.opcode == Opcode.CHECK_CAST && ((it as ReferenceInstruction).reference as TypeReference).type == moduleEnum.type
        }
        if (casts == 0) throw PatchException("${adder.definingClass}->${adder.name} never casts to ${moduleEnum.type}")
        // The extension reads the page's Activity through Fragment.getActivity() by reflection.
        if (classDefBy(ANDROIDX_FRAGMENT).methods.none { it.name == "getActivity" && it.parameterTypes.isEmpty() }) {
            throw PatchException("$ANDROIDX_FRAGMENT has no getActivity()")
        }
        adder.requireNoBranchTargetAt(0, "Details module filter")
        adder.addInstructionsChecked(
            0,
            """
                invoke-static/range { p0 .. p1 }, $DETAIL_MODULES->filterModules(Ljava/lang/Object;Ljava/util/List;)Ljava/util/List;
                move-result-object p1
            """,
        )
    }
}

private const val MEDIA_SUMMARY = "Lcom/sofascore/model/network/response/MediaHighlightSummaryResponse;"
private const val I_RECENT = "Lcom/sofascore/model/mvvm/IRecent;"

/**
 * The media highlight banner block of EventDetailsFragment's state observer (26.11.30: s0(ij7)V): the
 * one call in the fragment to a static (Context, IRecent, MediaHighlightSummaryResponse) builder (the
 * banner model) and, before it, the block's requireContext() right after the banner's null check
 * (if-eqz). [at] is that requireContext(), [skip] the null check's target (the code after the block),
 * [fragment] the receiver register and [scratch] the requireContext() result register, which is
 * written again before it is read at [skip] (checked here). [add] is the adapter add call
 * (a static (?, View, I)V) inside the block.
 */
internal class MediaBannerSite(
    val method: MutableMethod,
    val at: Int,
    val skip: Int,
    val fragment: Int,
    val scratch: Int,
    val add: Int,
)

private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference

/** The register an instruction writes (its A register when it sets one), else null. */
private fun Instruction.written(): Int? =
    if (opcode.setsRegister() && opcode != Opcode.CHECK_CAST) (this as? OneRegisterInstruction)?.registerA else null

/**
 * The registers an instruction reads (every register but the one it writes, except the /2addr
 * forms, which also read their A register; none for unknown formats).
 */
private fun Instruction.read(): List<Int> {
    val all = when (this) {
        is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
        is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
        is ThreeRegisterInstruction -> listOf(registerA, registerB, registerC)
        is TwoRegisterInstruction -> listOf(registerA, registerB)
        is OneRegisterInstruction -> listOf(registerA)
        else -> emptyList()
    }
    return if (written() != null && !opcode.isTwoAddress) all.drop(1) else all
}

/**
 * Whether [register] is dead at instruction [start]: on every path from there (fall-through, branch
 * and switch targets, and the exception handlers covering each instruction that can throw) it is
 * written before it is read. A wide read of the register below also counts as a read.
 */
private fun MutableMethod.registerDeadAt(register: Int, start: Int): Boolean {
    val impl = implementation!!
    val insns = impl.instructions.toList()
    val addresses = IntArray(insns.size)
    var address = 0
    insns.forEachIndexed { i, insn -> addresses[i] = address; address += insn.codeUnits }
    val indexAt = addresses.withIndex().associate { (i, a) -> a to i }
    val handlers = impl.tryBlocks.map { block ->
        Triple(block.startCodeAddress, block.startCodeAddress + block.codeUnitCount, block.exceptionHandlers.map { it.handlerCodeAddress })
    }
    val seen = HashSet<Int>()
    val work = ArrayDeque(listOf(start))
    while (work.isNotEmpty()) {
        val i = work.removeLast()
        if (i !in insns.indices || !seen.add(i)) continue
        val insn = insns[i]
        val reads = insn.read().let { r -> if (insn.opcode.isWide) r + r.map { it + 1 } else r }
        if (register in reads) return false
        if (insn.opcode.canThrow()) {
            handlers.filter { (from, to, _) -> addresses[i] in from until to }
                .forEach { (_, _, targets) -> targets.forEach { indexAt[it]?.let(work::add) } }
        }
        if (insn.written() == register) continue
        when {
            insn.opcode == Opcode.PACKED_SWITCH || insn.opcode == Opcode.SPARSE_SWITCH -> {
                val payload = (insn as BuilderOffsetInstruction).target.location.instruction as BuilderSwitchPayload
                payload.switchElements.forEach { work.add(it.target.location.index) }
                work.add(i + 1)
            }
            insn.opcode == Opcode.FILL_ARRAY_DATA -> work.add(i + 1)
            insn is BuilderOffsetInstruction -> {
                work.add(insn.target.location.index)
                if (insn.opcode.canContinue()) work.add(i + 1)
            }
            insn.opcode.canContinue() -> work.add(i + 1)
        }
    }
    return true
}

internal fun BytecodePatchContext.mediaBannerSite(): MediaBannerSite {
    val method = mutableClassDefBy(EVENT_DETAILS_FRAGMENT).methods.filter { it.implementation != null }.mapNotNull { m ->
        val builds = m.instructions.withIndex().filter { (_, insn) ->
            insn.opcode == Opcode.INVOKE_STATIC && insn.methodRef()?.parameterTypes?.map(CharSequence::toString) ==
                listOf("Landroid/content/Context;", I_RECENT, MEDIA_SUMMARY)
        }
        if (builds.isEmpty()) null else m to builds
    }.singleOrNull() ?: throw PatchException("Expected one EventDetailsFragment method that builds the media highlight banner")
    val (observer, builds) = method
    val label = "${observer.definingClass}->${observer.name}"
    val build = builds.singleOrNull()?.index ?: throw PatchException("$label builds the media highlight banner ${builds.size} times")
    val insns = observer.instructions.toList()
    val at = (build - 1 downTo 0).firstOrNull { i ->
        insns[i].methodRef()?.let { it.definingClass == ANDROIDX_FRAGMENT && it.name == "requireContext" && it.parameterTypes.isEmpty() } == true
    } ?: throw PatchException("$label: no requireContext() before the media highlight banner")
    val check = insns[at - 1]
    if (check.opcode != Opcode.IF_EQZ) throw PatchException("$label: requireContext() of the banner follows ${check.opcode}, expected if-eqz")
    val skip = (check as BuilderOffsetInstruction).target.location.index
    if (skip <= build) throw PatchException("$label: the banner's null check jumps to $skip, expected past the builder at $build")
    val fragment = (insns[at] as FiveRegisterInstruction).registerC
    val moved = insns[at + 1]
    if (moved.opcode != Opcode.MOVE_RESULT_OBJECT) throw PatchException("$label: requireContext() is not followed by move-result-object")
    val scratch = (moved as OneRegisterInstruction).registerA
    if (scratch == fragment || scratch > 255) throw PatchException("$label: no usable scratch register at the banner (v$scratch)")
    // The scratch register must be dead at the skip target: written before any read on every path
    // (26.11.30: straight after it; 26.12.07: the next module's null check branches first).
    if (!observer.registerDeadAt(scratch, skip)) {
        throw PatchException("$label: v$scratch may be read after the banner (from $skip) before it is written")
    }
    val adds = (at until skip).filter { i ->
        insns[i].opcode == Opcode.INVOKE_STATIC && insns[i].methodRef()?.let {
            it.returnType == "V" && it.parameterTypes.size == 3 && it.parameterTypes[1].toString() == "Landroid/view/View;" &&
                it.parameterTypes[2].toString() == "I"
        } == true
    }
    val add = adds.singleOrNull() ?: throw PatchException("$label: ${adds.size} adapter adds in the banner block, expected one")
    return MediaBannerSite(observer, at, skip, fragment, scratch, add)
}

/**
 * The quick link builder (26.11.16: kmi.i(Z)ArrayList): the instance (Z)ArrayList method whose first
 * call is a static method of the quick link enum (the entries list) followed by its move-result-object.
 * Holds the method and the register of the entries list.
 */
private fun BytecodePatchContext.quickLinkBuilder(): Pair<MutableMethod, Int> {
    val enumType = enumWith("PICKEM", QUICK_LINK_NAMES, "quick link").type
    val found = mutableListOf<Pair<String, Method>>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            if (method.returnType != "Ljava/util/ArrayList;" || AccessFlags.STATIC.isSet(method.accessFlags) ||
                method.parameterTypes.map(CharSequence::toString) != listOf("Z")
            ) return@forEach
            val insns = method.implementation?.instructions?.take(2) ?: return@forEach
            val call = (insns.getOrNull(0) as? ReferenceInstruction)?.reference as? MethodReference
            if (insns.getOrNull(0)?.opcode == Opcode.INVOKE_STATIC && call?.definingClass == enumType &&
                insns.getOrNull(1)?.opcode == Opcode.MOVE_RESULT_OBJECT
            ) {
                found += classDef.type to method
            }
        }
    }
    val (type, builder) = found.singleOrNull() ?: throw PatchException("${found.size} quick link builders, expected one")
    val method = mutableClassDefBy(type).methods.single {
        it.name == builder.name && it.returnType == builder.returnType && it.parameterTypes.map(CharSequence::toString) == listOf("Z")
    }
    val register = (method.implementation!!.instructions.elementAt(1) as OneRegisterInstruction).registerA
    if (register > 255) throw PatchException("$type->${method.name}: the quick link list is in v$register")
    return method to register
}

/**
 * Hook of the quick links (TV schedule, dropping odds, Pick'em, POTS): right after the builder reads
 * the enum's entries, they pass through DetailModules.filterQuickLinks. Shared by Hide TV channels and
 * Hide predictions and challenges.
 */
internal val quickLinksHookPatch = bytecodePatch(
    description = "Lets Patch settings drop quick links of the main screen.",
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    dependsOn(sofascoreControls.patch)

    execute {
        classDefBy(DETAIL_MODULES)
        val (builder, register) = quickLinkBuilder()
        builder.requireNoBranchTargetAt(2, "quick link filter")
        builder.addInstructionsChecked(
            2,
            """
                invoke-static/range { v$register .. v$register }, $DETAIL_MODULES->filterQuickLinks(Ljava/util/List;)Ljava/util/List;
                move-result-object v$register
            """,
        )
    }
}
