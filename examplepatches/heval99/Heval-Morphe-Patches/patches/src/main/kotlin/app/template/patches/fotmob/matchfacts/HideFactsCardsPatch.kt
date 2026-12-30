package app.template.patches.fotmob.matchfacts

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.fotmob.controls.FotMobControlsCategory
import app.template.patches.fotmob.controls.fotMobControls
import app.template.patches.fotmob.models.modelSource
import app.template.patches.fotmob.models.toStringField
import app.template.patches.fotmob.spoiler.FACTS_LOG
import app.template.patches.fotmob.spoiler.MatchFactsBuilderFingerprint
import app.template.patches.fotmob.spoiler.dataClass
import app.template.patches.fotmob.spoiler.fieldRef
import app.template.patches.fotmob.spoiler.jumpTargets
import app.template.patches.fotmob.spoiler.methodRef
import app.template.patches.fotmob.spoiler.stringRef
import app.template.patches.fotmob.spoiler.writesRegister
import app.template.patches.shared.Constants.COMPATIBILITY_FOTMOB
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal const val MATCH_FACTS_CARDS = "Lapp/template/extension/fotmob/MatchFactsCards;"
private const val EXTENSION_PACKAGE = "Lapp/template/extension/fotmob/"
private const val LIST = "Ljava/util/List;"
private const val MATCH_CARDS = "MatchCards(match="
private const val ONE_TIME_CARDS = "OneTimeDownloadCards(matchTvCard="

/**
 * One card of the Facts tab: its holder's toString start and field label, the MatchFactsCards helper
 * and, for a card the builder can take from either holder, the other source ([otherHolder],
 * [otherLabel]). [list]: the helper answers an empty list (the field is a java.util.List), else null.
 */
internal class FactsCard(
    val key: String,
    val title: String,
    val what: String,
    val helper: String,
    val holder: String,
    val label: String,
    val list: Boolean = false,
    val otherHolder: String? = null,
    val otherLabel: String? = null,
) {
    val feature = HevalFeature(
        id = "fotmob.hide_facts_$key",
        name = "Hide $title",
        description = "Hides $what on the match Facts tab.",
        checklist = "Hide Facts cards",
        label = title.replaceFirstChar(Char::uppercase),
        category = FotMobControlsCategory.MATCH_FACTS,
        default = false,
    )
}

/** The cards that can be hidden. The events, top stats and line-up cards are not among them. */
internal val FACTS_CARDS = listOf(
    FactsCard("highlights", "highlights", "the official highlights card", "highlights", MATCH_CARDS, ", officialHighlightsCard="),
    FactsCard("stories", "stories", "the stories card", "stories", MATCH_CARDS, ", storiesCard="),
    FactsCard(
        "insights", "insights", "the insights card", "insights", MATCH_CARDS, ", insightsCard=", list = true,
        otherHolder = ONE_TIME_CARDS, otherLabel = ", insightsCard=",
    ),
    FactsCard("player_of_the_match", "Player of the Match", "the Player of the Match card", "playerOfTheMatch", MATCH_CARDS, ", playerOfTheMatchCard="),
    FactsCard("preview_articles", "match previews", "the preview articles", "previewArticles", MATCH_CARDS, ", previewArticlesCard=", list = true),
    FactsCard("review_article", "match review", "the match review article", "reviewArticle", MATCH_CARDS, ", reviewArticleCard="),
    FactsCard("poll", "poll", "the fan poll", "poll", MATCH_CARDS, ", pollCard="),
    FactsCard("stadium", "stadium and weather", "the stadium and weather card", "stadium", MATCH_CARDS, ", stadiumAndWeatherCard="),
    FactsCard(
        "referee", "referee", "the referee card", "referee", MATCH_CARDS, ", refereeCard=",
        otherHolder = ONE_TIME_CARDS, otherLabel = ", refereeCard=",
    ),
    FactsCard("tv", "TV listings", "the TV listings card", "tv", ONE_TIME_CARDS, ONE_TIME_CARDS),
    FactsCard("related_news", "related news", "the related news", "relatedNews", ONE_TIME_CARDS, ", relatedNewsCard=", list = true),
)

private fun FieldReference.same(other: FieldReference) = definingClass == other.definingClass && name == other.name

private fun Instruction.registerList(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> emptyList()
}

/**
 * Past the read at [read] of [register]: any pass-through blocks another patch already put there
 * (`invoke-static {v, ...} <extension>`, `move-result-object v`, `check-cast v`; Spoiler-free hooks
 * some of the same cards), so this hook runs after them whatever order the patches apply in.
 */
private fun List<Instruction>.afterPassThroughs(read: Int, register: Int): Int {
    var at = read + 1
    while (true) {
        val call = getOrNull(at)
        val move = getOrNull(at + 1)
        val cast = getOrNull(at + 2)
        val isBlock = call != null && (call.opcode == Opcode.INVOKE_STATIC || call.opcode == Opcode.INVOKE_STATIC_RANGE) &&
            call.methodRef()?.definingClass?.startsWith(EXTENSION_PACKAGE) == true && call.registerList().firstOrNull() == register &&
            move?.opcode == Opcode.MOVE_RESULT_OBJECT && (move as OneRegisterInstruction).registerA == register &&
            cast?.opcode == Opcode.CHECK_CAST && (cast as OneRegisterInstruction).registerA == register
        if (!isBlock) return at
        at += 3
    }
}

/** The type both [a] and [b] can be cast to: one of them, when the other extends it. */
private fun BytecodePatchContext.commonType(a: String, b: String, where: String): String {
    fun extends(type: String, base: String): Boolean {
        var current: String? = type
        while (current != null && current.startsWith("L")) {
            if (current == base) return true
            current = classDefByOrNull(current)?.superclass
        }
        return false
    }
    return when {
        a == b -> a
        extends(b, a) -> a
        extends(a, b) -> b
        else -> throw PatchException("$where: the two sources of a card have unrelated types $a and $b")
    }
}

// "Hide match facts cards" (2026-12-14, 245): one Patch settings switch per card of the match page's
// Facts tab, all off. The tab builder (MatchFactsBuilderFingerprint, shared with Spoiler-free; 245:
// yh8.invokeSuspend) reads each card from its holder (MatchCards, OneTimeDownloadCards), found by the
// labels of the holders' toString texts. Every card here is null-checked by the builder or handed to
// its "add all unless null or empty" list helper (245: hp.d), on every path, so null (objects) or an
// empty list (java.util.List fields) is the builder's own "no such card" case. A card read more than
// once is refused, like Spoiler-free's own card hook, except for the insights and the referee: the
// builder takes those from either holder (the one-time card wins), so the hook sits where both reads
// meet and the branch that skips the second read lands on the hook. Spoiler-free hooks some of the same
// reads; this hook always goes after its pass-through, so the two compose in either patch order.
@Suppress("unused")
val hideFactsCardsPatch = bytecodePatch(
    name = "Hide match facts cards",
    description = "Adds switches to hide cards on the match Facts tab.",
) {
    compatibleWith(COMPATIBILITY_FOTMOB)

    dependsOn(fotMobControls.patch)

    execute {
        classDefBy(MATCH_FACTS_CARDS)
        val builder = MatchFactsBuilderFingerprint.method
        val where = "${builder.definingClass}->${builder.name}"
        val source = modelSource()
        val holders = mapOf(MATCH_CARDS to dataClass(MATCH_CARDS), ONE_TIME_CARDS to dataClass(ONE_TIME_CARDS))
        val insns = builder.instructions.toList()
        val code = builder.implementation!!.instructions
        val log = insns.indexOfFirst { it.stringRef()?.startsWith(FACTS_LOG) == true }
        if (log < 0) throw PatchException("$where: no \"$FACTS_LOG\" log line")

        fun field(holder: String, label: String) = toStringField(holders.getValue(holder), label, source)
        fun reads(field: FieldReference) = insns.indices.filter { insns[it].opcode == Opcode.IGET_OBJECT && insns[it].fieldRef()?.same(field) == true }

        class Site(val at: Int, val register: Int, val cast: String, val card: FactsCard, val merge: Boolean)
        val sites = FACTS_CARDS.map { card ->
            val field = field(card.holder, card.label)
            if (card.list && field.type != LIST) throw PatchException("$where: ${card.key} is a list card but its field is ${field.type}")
            if (!card.list && field.type == LIST) throw PatchException("$where: ${card.key} is an object card but its field is a List")
            if (card.otherHolder == null) {
                val found = reads(field)
                val read = found.singleOrNull() ?: throw PatchException("$where: ${found.size} reads of ${field.definingClass}->${field.name} (${card.key}), expected one")
                val register = (insns[read] as TwoRegisterInstruction).registerA
                Site(insns.afterPassThroughs(read, register), register, field.type, card, merge = false)
            } else {
                // Two sources: the pair of reads into the same register. Any other read of them may only
                // feed the log line (its register is the log text's, written by the log's const-string).
                val other = field(card.otherHolder, card.otherLabel!!)
                val readsA = reads(field)
                val readsB = reads(other)
                val pairs = readsA.flatMap { a -> readsB.map { b -> a to b } }.filter { (a, b) ->
                    (insns[a] as TwoRegisterInstruction).registerA == (insns[b] as TwoRegisterInstruction).registerA
                }
                val (a, b) = pairs.singleOrNull() ?: throw PatchException("$where: ${pairs.size} read pairs of ${card.key} into one register, expected one")
                val logRegister = (insns[log] as OneRegisterInstruction).registerA
                (readsA + readsB).filter { it != a && it != b }.forEach { extra ->
                    if (extra > log || (insns[extra] as TwoRegisterInstruction).registerA != logRegister) {
                        throw PatchException("$where: an extra read of ${card.key} at $extra is not a log argument")
                    }
                }
                val first = minOf(a, b)
                val second = maxOf(a, b)
                val register = (insns[first] as TwoRegisterInstruction).registerA
                if ((first + 1 until second).any { insns[it].writesRegister(register) }) {
                    throw PatchException("$where: v$register is overwritten between the two reads of ${card.key}")
                }
                // The meeting point: the instruction after the second read. Every jump into first+1..merge
                // starts between the reads and lands on the meeting point (the skip of the second read).
                val merge = second + 1
                var skips = 0
                for ((index, insn) in code.withIndex()) {
                    for (target in insn.jumpTargets()) {
                        if (target !in first + 1..merge) continue
                        if (index !in first + 1 until second || target != merge) {
                            throw PatchException("$where: the jump at $index to $target crosses the reads of ${card.key}")
                        }
                        skips++
                    }
                }
                if (skips == 0) throw PatchException("$where: nothing skips the second read of ${card.key}, so they do not meet")
                Site(merge, register, commonType(field.type, other.type, where), card, merge = true)
            }
        }
        if (sites.map { it.at }.toSet().size != sites.size) throw PatchException("$where: two cards share a hook site")
        sites.filter { !it.merge }.forEach { builder.requireNoBranchTargetAt(it.at, "Facts card ${it.card.key}") }

        for (site in sites.sortedByDescending { it.at }) {
            val smali = """
                invoke-static/range { v${site.register} .. v${site.register} }, $MATCH_FACTS_CARDS->${site.card.helper}(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v${site.register}
                check-cast v${site.register}, ${site.cast}
            """
            if (site.merge) builder.addInstructionsAtControlFlowLabelChecked(site.at, smali) else builder.addInstructionsChecked(site.at, smali)
        }
        FACTS_CARDS.forEach { fotMobControls.register(it.feature) }
    }
}

