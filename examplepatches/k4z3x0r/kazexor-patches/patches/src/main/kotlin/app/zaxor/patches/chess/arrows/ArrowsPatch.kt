/*
 * Derived from hyzor/hyzor-morphe-patches & quwi26/Quwis-Patches (GPL-3.0),
 * adapted for KazeXor Chess X0R (Morphe Patcher 2.7).
 */
package app.zaxor.patches.chess.arrows

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.zaxor.patches.chess.misc.settings.settingsPatch
import app.zaxor.patches.chess.shared.Constants
import app.zaxor.patches.chess.shared.markFeaturePatched
import com.android.tools.smali.dexlib2.Opcode
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val ARROWS_CHIP = "${Constants.EXTENSION_PACKAGE}/arrows/ArrowsChip;"
private const val BUTTON_CLASS = "app.zaxor.extension.chess.arrows.ArrowsButton"

private val CONTROL_BARS = mapOf(
    "live_game_control_view" to ("chatControlView" to "analyzeControlViewContainer"),
    "daily_game_control_view" to ("chatControlView" to "analyzeControlViewContainer"),
    "pass_and_play_control_view" to ("pauseControlView" to "analysisControlView"),
)

private fun Document.elementWithId(id: String): Element {
    val all = getElementsByTagName("*")
    for (i in 0 until all.length) {
        val element = all.item(i) as Element
        if (element.getAttribute("android:id").substringAfter('/') == id) return element
    }
    throw PatchException("$id was not found")
}

internal fun Document.addString(name: String, value: String) {
    val resources = documentElement
    val strings = resources.getElementsByTagName("string")
    if ((0 until strings.length).any { (strings.item(it) as Element).getAttribute("name") == name }) return
    resources.appendChild(
        createElement("string").apply {
            setAttribute("name", name)
            textContent = value
        },
    )
}

private val arrowsResourcePatch = patch(
    description = "Adds the Arrows and Clear buttons to the game control bars.",
) {
    execute {
        document("res/values/strings.xml").use { document ->
            document.addString("morphe_arrows", "Arrows")
            document.addString("morphe_clear_arrows", "Clear")
        }

        CONTROL_BARS.forEach { (layout, neighbours) ->
            document("res/layout/$layout.xml").use { document ->
                val (beforeId, afterId) = neighbours
                val before = document.elementWithId(beforeId)
                val after = document.elementWithId(afterId)

                fun button(id: String, tag: String, icon: String, text: String, start: String, end: String) =
                    document.createElement(BUTTON_CLASS).apply {
                        setAttribute("android:id", "@+id/$id")
                        setAttribute("android:tag", tag)
                        setAttribute("android:layout_width", "0dp")
                        setAttribute("android:layout_height", "wrap_content")
                        setAttribute("android:contentDescription", "@string/$text")
                        setAttribute("app:icon", "@drawable/$icon")
                        setAttribute("app:text", "@string/$text")
                        setAttribute("app:layout_constraintTop_toTopOf", "parent")
                        setAttribute("app:layout_constraintBottom_toBottomOf", "parent")
                        setAttribute("app:layout_constraintStart_toEndOf", start)
                        setAttribute("app:layout_constraintEnd_toStartOf", end)
                        setAttribute("app:layout_constraintWidth_max", "@dimen/bottom_button_max_width")
                    }

                val draw = button(
                    "morpheArrowsControlView", "draw", "glyph_arrow_line_diagonal_top_right", "morphe_arrows",
                    "@+id/$beforeId", "@+id/morpheClearArrowsControlView",
                )
                val clear = button(
                    "morpheClearArrowsControlView", "clear", "glyph_board_simple_badge_cross", "morphe_clear_arrows",
                    "@+id/morpheArrowsControlView", "@+id/$afterId",
                )
                before.setAttribute("app:layout_constraintEnd_toStartOf", "@+id/morpheArrowsControlView")
                after.setAttribute("app:layout_constraintStart_toEndOf", "@+id/morpheClearArrowsControlView")
                after.parentNode.insertBefore(draw, after)
                after.parentNode.insertBefore(clear, after)
            }
        }
    }
}

@Suppress("unused")
val arrowsPatch = patch(
    name = "Arrows in games",
    description = "Adds manual finger-drawn planning Arrows and Clear buttons to game bars, just like right-clicking on Chess.com web.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch, arrowsResourcePatch, arrowsCorePatch)

    execute {
        markFeaturePatched("arrowsPatched")

        val chipActivity = "Lcom/chess/features/versusbots/game/BotGameActivityV2;"
        run {
            val type = mutableClassDefByOrNull(chipActivity) ?: return@run
            val resume = type.methods.firstOrNull { it.name == "onResume" && it.parameterTypes.isEmpty() }
            if (resume != null) {
                resume.addInstructions(0, "invoke-static/range { p0 .. p0 }, $ARROWS_CHIP->attach(Landroid/app/Activity;)V")
            } else {
                type.methods.firstOrNull { it.name == "onCreate" }?.apply {
                    instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
                        .sortedDescending()
                        .forEach { index ->
                            addInstructions(index, "invoke-static/range { p0 .. p0 }, $ARROWS_CHIP->attach(Landroid/app/Activity;)V")
                        }
                }
            }
        }
    }
}
