package app.dieroboter.patches.videotogif

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.dieroboter.patches.shared.Constants.COMPATIBILITY_VIDEO_TO_GIF
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.BuilderSwitchPayload
import com.android.tools.smali.dexlib2.builder.BuilderTryBlock
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import org.w3c.dom.Element

private val HIDDEN_SETTINGS_KEYS = setOf(
    "pref_support",
    "pref_rate_us",
    "pref_share_app"
)

/**
 * Internal resource step for "Hide settings buttons".
 *
 * Two files:
 * - res/xml/ph_settings.xml (the PremiumHelper 5.3.2 settings screen):
 *   the "VIP Customer Support" row (PremiumSupportPreference, key
 *   pref_support), the "Rate us" row (RateUsPreference, key
 *   pref_rate_us) and the "Share app" row (SafeClickPreference, key
 *   pref_share_app) each get app:isPreferenceVisible="false" — the same
 *   attribute the file itself already uses to keep "Manage subscriptions"
 *   hidden until it applies. The rows stay in the hierarchy: the
 *   settings fragment (PhSettingsFragment) looks every key up with
 *   findPreference and null-checks the results, and its only setVisible
 *   call targets pref_delete_account, so nothing re-shows these rows
 *   and nothing dereferences a missing preference.
 * - res/layout/activity_home.xml: the home bar's RecyclerView
 *   (@id/home_tool) drops from spanCount 3 to 2, so the two buttons
 *   that remain after the bytecode step removes the rate button split
 *   the bar evenly instead of leaving an empty third column.
 *
 * Both edits fail loudly if their anchors are absent, so an upstream
 * rework cannot turn them into silent no-ops.
 */
private val hideSettingsButtonsResourcePatch = resourcePatch {
    execute {
        // Validate both documents before mutating either, so a failed
        // anchor in one cannot leave the other already written back.
        document("res/xml/ph_settings.xml").use { document ->
            val elements = document.getElementsByTagName("*")
            val rows = (0 until elements.length)
                .map { elements.item(it) as Element }
                .map {
                    it to it.getAttribute("app:key")
                        .ifEmpty { it.getAttribute("android:key") }
                }
                .filter { (_, key) -> key in HIDDEN_SETTINGS_KEYS }
            val missing = HIDDEN_SETTINGS_KEYS - rows.map { it.second }.toSet()
            if (missing.isNotEmpty()) {
                throw PatchException("Settings rows not found in ph_settings.xml: $missing")
            }
            document("res/layout/activity_home.xml").use { homeDocument ->
                val views = homeDocument.getElementsByTagName(
                    "androidx.recyclerview.widget.RecyclerView"
                )
                val homeTools = (0 until views.length)
                    .map { views.item(it) as Element }
                    .filter { it.getAttribute("android:id") == "@id/home_tool" }
                if (homeTools.size != 1) {
                    throw PatchException(
                        "Expected exactly one home_tool RecyclerView in " +
                            "activity_home.xml, found ${homeTools.size}"
                    )
                }
                val homeTool = homeTools.single()
                if (homeTool.getAttribute("app:spanCount") != "3") {
                    throw PatchException(
                        "Unexpected home_tool spanCount in activity_home.xml: " +
                            homeTool.getAttribute("app:spanCount")
                    )
                }
                rows.forEach { (element, _) ->
                    element.setAttribute("app:isPreferenceVisible", "false")
                }
                homeTool.setAttribute("app:spanCount", "2")
            }
        }
    }
}

/**
 * Hide settings buttons (GIF Maker 2.0.9).
 *
 * The settings rows are hidden by the resource step above. This
 * bytecode step hides the remaining rate surface: the star button on
 * the home screen's bottom bar.
 *
 * The bar is a RecyclerView (@id/home_tool in activity_home.xml) fed
 * by HomeFactory (L4/j).a(), which builds the tool list
 * [HOME_TOOL_RATE, HOME_TOOL_SETTING, HOME_TOOL_FEEDBACK] (the third
 * entry is HOME_TOOL_PREMIUM instead when the premium verdict is off)
 * as a filled-new-array and maps each entry to its icon. The patch
 * rewrites that one instruction to a two-element array without the
 * rate entry — the surviving registers are taken from the instruction
 * itself — so the rate button is never created. Its click branch in
 * ActivityHome becomes unreachable and is left in place; the support
 * (feedback) button on the same bar is untouched.
 *
 * The "Rate us" settings row is additionally hidden by "Disable rate
 * prompts" (a constructor-level setVisible(false)); this patch owns
 * the row independently of that one.
 */
@Suppress("unused")
val hideSettingsButtonsPatch = bytecodePatch(
    name = "Hide settings buttons",
    description = "Hides the 'VIP Customer Support', 'Rate us' and 'Share app' rows " +
        "in the settings screen, and the rate button on the home screen bar. " +
        "The support button on the home screen is not affected.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VIDEO_TO_GIF)
    dependsOn(hideSettingsButtonsResourcePatch)

    execute {
        val method = HomeToolsFingerprint.method
        val instructions = method.implementation!!.instructions

        val arrayIndices = instructions.indices.filter { index ->
            val instruction = instructions[index]
            instruction.opcode == Opcode.FILLED_NEW_ARRAY &&
                (instruction as? ReferenceInstruction)?.reference?.toString() == "[LL4/j\$b;"
        }
        if (arrayIndices.size != 1) {
            throw PatchException(
                "Expected exactly 1 home tools array in HomeFactory.a(), " +
                    "found ${arrayIndices.size}"
            )
        }
        val arrayIndex = arrayIndices.single()
        val arrayInstruction = instructions[arrayIndex] as Instruction35c
        if (arrayInstruction.registerCount != 3) {
            throw PatchException(
                "Expected 3 home tools in HomeFactory.a(), " +
                    "found ${arrayInstruction.registerCount}"
            )
        }
        // The dropped element is registerC (index 0); verify the load
        // feeding it is HOME_TOOL_RATE, so a reordered array fails loudly
        // instead of silently dropping the wrong button. The scan stops at
        // the first instruction writing registerC, so a stale earlier load
        // cannot match past a rewrite.
        val rateLoad = (arrayIndex - 1 downTo 0).firstOrNull { index ->
            val instruction = instructions[index]
            // TwoRegisterInstruction extends OneRegisterInstruction, so
            // this also catches two-register writes to registerC.
            // setsRegister() excludes read-only opcodes (if-*, sput*, ...)
            // whose registerA is an operand, not a destination.
            val regA = (instruction as? OneRegisterInstruction)?.registerA
            (instruction.opcode.setsRegister() && regA == arrayInstruction.registerC) ||
                (instruction.opcode.setsWideRegister() && regA != null &&
                    regA + 1 == arrayInstruction.registerC)
        }
        val loadIndex = rateLoad
            ?: throw PatchException("Home tools array index 0 is not HOME_TOOL_RATE")
        val rateRef = if (instructions[loadIndex].opcode == Opcode.SGET_OBJECT) {
            (instructions[loadIndex] as? ReferenceInstruction)?.reference?.toString()
        } else {
            null
        }
        if (rateRef != "LL4/j\$b;->HOME_TOOL_RATE:LL4/j\$b;") {
            throw PatchException("Home tools array index 0 is not HOME_TOOL_RATE")
        }

        // The backward scan is linear; it is only sound if no control
        // flow reaches the array without passing the load. Edges from
        // inside the span (stock's premium check between the loads)
        // still executed the load, and registerC is never written
        // inside the span, so only edges from outside the span
        // landing in it are unsound: from before the load, or
        // backward from after the array where registerC may have
        // been overwritten. Likewise handlers for try blocks that
        // start at or before the load (the load itself can throw)
        // or extend past the array. Switch edges are resolved from
        // the switch instruction itself (payloads live elsewhere),
        // and fill-array-data points at a payload, not a branch.
        val branchEdges = mutableListOf<Pair<Int, Int>>()
        instructions.forEachIndexed { i, insn ->
            if (insn is BuilderOffsetInstruction) {
                when (val targetInsn = insn.target.location.instruction) {
                    is BuilderSwitchPayload -> targetInsn.switchElements.forEach {
                        branchEdges += i to it.target.location.index
                    }
                    else -> if (insn.opcode != Opcode.FILL_ARRAY_DATA) {
                        branchEdges += i to insn.target.location.index
                    }
                }
            }
        }
        val handlerMerges = method.implementation!!.tryBlocks.any { tryBlock ->
            val block = tryBlock as? BuilderTryBlock
                ?: throw PatchException("Unexpected try block type in HomeFactory.a()")
            (block.start.location.index <= loadIndex ||
                block.end.location.index > arrayIndex + 1) &&
                block.exceptionHandlers.any { handler ->
                    handler.handler.location.index in loadIndex + 1..arrayIndex
                }
        }
        if (handlerMerges || branchEdges.any { (from, target) ->
                from !in loadIndex + 1..arrayIndex &&
                    target in loadIndex + 1..arrayIndex
            }
        ) {
            throw PatchException(
                "Control flow merges between the HOME_TOOL_RATE load " +
                    "and the home tools array in HomeFactory.a()"
            )
        }

        method.replaceInstruction(
            arrayIndex,
            "filled-new-array {v${arrayInstruction.registerD}, " +
                "v${arrayInstruction.registerE}}, [LL4/j\$b;"
        )
    }
}
