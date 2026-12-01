package io.github.bryceaspringfield.morphe.patches.reddit

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element
import app.morphe.patcher.string
import io.github.bryceaspringfield.morphe.patches.reddit.Constants.COMPATIBILITY_REDDIT
import java.util.logging.Logger

private const val AMOLED_CLASS = "Lio/github/bryceaspringfield/morphe/extension/reddit/Amoled;"
private val amoledLogger = Logger.getLogger("AmoledPatch")

private object NeutralTokensClass : Fingerprint(
    filters = listOf(string("Neutral(background="))
)

private object NeutralTokensConstructor : Fingerprint(
    classFingerprint = NeutralTokensClass,
    name = "<init>",
    custom = { method, _ ->
        method.parameterTypes.size >= 2 && method.parameterTypes.all { it == "J" }
    }
)

private val amoledResourcePatch = resourcePatch {
    execute {
        var changed = 0
        listOf("res/values-night/colors.xml", "res/values-night-v8/colors.xml").forEach { path ->
            if (!get(path).exists()) return@forEach
            document(path).use { document ->
                val colors = document.getElementsByTagName("color")
                for (i in 0 until colors.length) {
                    val color = colors.item(i) as Element
                    if (color.getAttribute("name") == "neutral_background") {
                        color.textContent = "#ff000000"
                        changed++
                    }
                }
            }
        }
        if (changed == 0) amoledLogger.warning("Could not find the night neutral_background color; the background stays gray")
        else amoledLogger.info("Pure black background: set $changed night neutral_background colors to black")
    }
}

@Suppress("unused")
val amoledBackgroundPatch = bytecodePatch(
    name = "Pure black background",
    description = "Shows Reddit's dark theme background in pure black instead of dark gray, for OLED screens; " +
            "a switch in Settings > Morphe also turns the dark theme's Compose surfaces black.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    dependsOn(keywordFilterSettingsPatch, amoledResourcePatch)

    execute {
        val method = NeutralTokensConstructor.methodOrNull
        if (method == null) {
            amoledLogger.warning("Could not find Reddit's Neutral color tokens; the pure black background stays gray")
            return@execute
        }
        method.addInstructions(0, """
            invoke-static/range { p1 .. p2 }, $AMOLED_CLASS->background(J)J
            move-result-wide p1
            invoke-static/range { p3 .. p4 }, $AMOLED_CLASS->surface(J)J
            move-result-wide p3
        """.trimIndent())
        amoledLogger.info("Pure black background: routed the Neutral tokens' background and canvas colors through the extension")
    }
}
