package app.template.patches.sofascore.misc.tips

import app.morphe.patcher.patch.PatchException
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.hevalcontrols.hevalReturnEarly
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.sofascore.controls.SOFASCORE_CONTROLS
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal val SKIP_TIPS = HevalFeature(
    id = "sofascore.skip_tips",
    name = "Skip tips",
    description = "Skips the one-time tips that point out features.",
    category = SofascoreControlsCategory.POPUPS,
    icon = "tag",
    calm = true,
)

/**
 * The tips whose preference is read with SharedPreferences.getBoolean, and the helper that answers
 * the read. The direction of each read was taken from the code that follows it (26.11.16):
 * - PREF_SHOW_LEAGUES_TOOLTIP (MatchesRootFragment): true shows the Leagues tooltip, so false skips it.
 * - PREF_SHOW_WEEKLY_STREAK_TOOLTIP (the weekly leaderboard's lazy view, default true): true builds the
 *   streak tooltip, so false skips it.
 * - TENNIS_SWITCHER_TOOLTIP_SHOWN (LeagueActivity): misnamed, it means "tooltip pending" (default true):
 *   true posts the runnable that shows the tooltip and then writes false, so false skips it.
 * Each key is read exactly once; the writes (the "got it" buttons) are left alone.
 */
private val TIP_READS = listOf(
    "PREF_SHOW_LEAGUES_TOOLTIP" to "tipWanted",
    "PREF_SHOW_WEEKLY_STREAK_TOOLTIP" to "tipWanted",
    "TENNIS_SWITCHER_TOOLTIP_SHOWN" to "tipWanted",
)

private const val EXTENSION_PACKAGE = "Lapp/template/extension/"

/** A SharedPreferences.getBoolean(key, default) call. */
private fun MethodReference.isPreferenceGetBoolean() =
    name == "getBoolean" && returnType == "Z" &&
        definingClass == "Landroid/content/SharedPreferences;" &&
        parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "Z")

// A Heval Controls feature, on by default (2026-11-29). Every read of each tip preference (found by the
// key literal and the SharedPreferences.getBoolean call after it) passes its result through
// SofascoreControls.tipWanted, which answers "do not show" while the switch is on.
@Suppress("unused")
val skipTipsPatch = sofascoreControls.featurePatch(
    SKIP_TIPS,
    name = "Skip tips",
    description = "Skips the one-time tips that point out features.",
) {
    classDefBy(SOFASCORE_CONTROLS)

    class Read(val owner: ClassDef, val name: String, val parameters: List<String>, val moveResult: Int, val helper: String, val key: String)

    val reads = mutableListOf<Read>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(EXTENSION_PACKAGE)) return@classDefForEach
        classDef.methods.forEach { method ->
            val insns = method.implementation?.instructions?.toList() ?: return@forEach
            insns.forEachIndexed { index, insn ->
                if (insn.opcode != Opcode.CONST_STRING && insn.opcode != Opcode.CONST_STRING_JUMBO) return@forEachIndexed
                val value = ((insn as ReferenceInstruction).reference as? StringReference)?.string ?: return@forEachIndexed
                val helper = TIP_READS.firstOrNull { it.first == value }?.second ?: return@forEachIndexed
                val call = (index + 1..minOf(index + 3, insns.lastIndex)).firstOrNull { i ->
                    ((insns[i] as? ReferenceInstruction)?.reference as? MethodReference)?.isPreferenceGetBoolean() == true
                } ?: return@forEachIndexed
                if (insns.getOrNull(call + 1)?.opcode != Opcode.MOVE_RESULT) return@forEachIndexed
                reads += Read(classDef, method.name, method.parameterTypes.map(CharSequence::toString), call + 1, helper, value)
            }
        }
    }
    TIP_READS.forEach { (key, _) ->
        val count = reads.count { it.key == key }
        if (count != 1) throw PatchException("Skip tips: $count reads of $key found, expected one")
    }

    // Validate every site, then edit.
    val sites = reads.map { read ->
        val method = mutableClassDefBy(read.owner).methods.single {
            it.name == read.name && it.parameterTypes.map(CharSequence::toString) == read.parameters
        }
        method.requireNoBranchTargetAt(read.moveResult + 1, "Skip tips (${read.owner.type}->${read.name})")
        val register = (method.implementation!!.instructions.elementAt(read.moveResult) as OneRegisterInstruction).registerA
        if (register > 255) throw PatchException("Skip tips: ${read.key} is read into v$register")
        Triple(method, read, register)
    }
    // The feed's "make it your home tab" prompt (2026-12-14): its check answers false while the switch is on.
    val feedPrompt = FeedPrimaryTabPromptFingerprint.method
    if (feedPrompt.implementation == null) throw PatchException("Skip tips: the feed home tab prompt check has no body")

    sites.forEach { (method, read, register) ->
        method.addInstructionsChecked(
            read.moveResult + 1,
            """
                invoke-static/range {v$register .. v$register}, $SOFASCORE_CONTROLS->${read.helper}(Z)Z
                move-result v$register
            """,
        )
    }
    feedPrompt.hevalReturnEarly(SKIP_TIPS.id, false)
}
