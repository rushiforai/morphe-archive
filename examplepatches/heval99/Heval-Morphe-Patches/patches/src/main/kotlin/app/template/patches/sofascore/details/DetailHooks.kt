package app.template.patches.sofascore.details

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.sofascore.controls.sofascoreControls
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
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
private fun BytecodePatchContext.enumWith(anchor: String, names: Collection<String>, what: String): ClassDef {
    val found = classDefByStrings(anchor).filter { classDef ->
        classDef.superclass == "Ljava/lang/Enum;" && classDef.methods.any { it.name == "<clinit>" && it.holdsStrings(names) }
    }
    return found.singleOrNull() ?: throw PatchException("Expected one $what enum, found ${found.map { it.type }}")
}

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
