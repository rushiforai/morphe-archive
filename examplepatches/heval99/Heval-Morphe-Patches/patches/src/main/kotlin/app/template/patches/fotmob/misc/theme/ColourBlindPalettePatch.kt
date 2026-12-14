package app.template.patches.fotmob.misc.theme

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_FOTMOB
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.misc.theme.ColourBlindScale.BEST
import app.template.patches.shared.misc.theme.ColourBlindScale.MIDDLE_HIGH
import app.template.patches.shared.misc.theme.ColourBlindScale.MIDDLE_LOW
import app.template.patches.shared.misc.theme.ColourBlindScale.WORST
import app.template.patches.shared.misc.theme.ColourBlindScale.composeColor
import app.template.patches.shared.misc.theme.addColours
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

// Colour-blind palette (2026-12-13, 245.18750). FotMob colours player ratings with three steps (bad below 5.0,
// ok 5.0-6.9, good 7.0 and up) plus a player-of-the-match colour, in two places:
// - View screens read the theme attributes ratingBadColor / ratingOkColor / ratingGoodColor / playerOfMatchColor
//   (background_player_rating_* shapes) and textColorRating, set only in Base.Theme.FotMob.DayNight (day and
//   night). The style items are repointed to new colours; the shared @color/punch, coral, ufo_green and the
//   oranges stay, as other screens use them.
// - Compose reads the FotMobRatingColors data class (R8-renamed; its toString text names it), built twice by
//   the theme builder (day, night) from shared palette fields and read only by the rating badge composable.
//   Its constructor gets the new colours written over its arguments, so every instance (day, night and the
//   CompositionLocal default) carries them; the shared palette is untouched.
// Stock under simulated colour blindness: green vs red are hard to tell apart (protanopia/deuteranopia), and night
// draws black rating text. New: bad WORST, ok MIDDLE_LOW, good MIDDLE_HIGH, player of the match BEST from the
// shared scale, with white text in both themes (4.5:1 or more on every step).

private const val DAY_STYLES = "res/values/styles.xml"
private const val NIGHT_STYLES = "res/values-night/styles.xml"
private const val DAY_COLORS = "res/values/colors.xml"
private const val THEME = "Base.Theme.FotMob.DayNight"

/** New colour resources (values/colors.xml only: one set serves both themes). */
internal val FOTMOB_RATING_COLOURS = mapOf(
    "heval_rating_bad" to WORST,
    "heval_rating_ok" to MIDDLE_LOW,
    "heval_rating_good" to MIDDLE_HIGH,
    "heval_rating_potm" to BEST,
    "heval_rating_text" to "#ffffffff",
)

/** Theme attribute -> (stock day reference, stock night reference, new colour resource). */
internal val FOTMOB_RATING_ATTRIBUTES = mapOf(
    "ratingBadColor" to Triple("@color/punch", "@color/coral", "heval_rating_bad"),
    "ratingOkColor" to Triple("@color/princeton_orange", "@color/royal_orange", "heval_rating_ok"),
    "ratingGoodColor" to Triple("@color/ufo_green", "@color/ufo_green", "heval_rating_good"),
    "playerOfMatchColor" to Triple("@color/dodger_blue", "@color/dodger_blue", "heval_rating_potm"),
    "textColorRating" to Triple("@color/white", "@color/black", "heval_rating_text"),
)

/** FotMobRatingColors constructor argument (by order) -> new colour: text, good, bad, ok, player of the match. */
internal val FOTMOB_RATING_COMPOSE = listOf("#ffffffff", MIDDLE_HIGH, WORST, MIDDLE_LOW, BEST)

private fun ResourcePatchContext.repointRatings(path: String, night: Boolean) {
    decode(path)
    document(path).use { doc ->
        val styles = doc.getElementsByTagName("style")
        val theme = (0 until styles.length).map { styles.item(it) as Element }.singleOrNull { it.getAttribute("name") == THEME }
            ?: throw PatchException("$path: style $THEME not found")
        val items = theme.getElementsByTagName("item").let { nodes -> (0 until nodes.length).map { nodes.item(it) as Element } }
        FOTMOB_RATING_ATTRIBUTES.forEach { (attribute, change) ->
            val item = items.singleOrNull { it.getAttribute("name") == attribute }
                ?: throw PatchException("$path: $THEME has no $attribute")
            val stock = if (night) change.second else change.first
            if (item.textContent.trim() != stock) throw PatchException("$path: $THEME.$attribute is ${item.textContent.trim()}, expected $stock")
            item.textContent = "@color/${change.third}"
        }
    }
}

private val colourBlindResourcePatch = resourcePatch {
    compatibleWith(COMPATIBILITY_FOTMOB)

    execute {
        addColours(DAY_COLORS, FOTMOB_RATING_COLOURS)
        repointRatings(DAY_STYLES, night = false)
        repointRatings(NIGHT_STYLES, night = true)
    }
}

internal const val RATING_COLORS_TO_STRING = "FotMobRatingColors(textColor="

/** The rating colour data class's toString; its constructor is the class's only (JJJJJ)V <init>. */
internal object RatingColorsToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf(RATING_COLORS_TO_STRING),
)

/** Smali `const-wide` literal for a Compose colour. */
private fun wide(colour: String): String = composeColor(colour).let { if (it < 0) "-0x${(-it).toString(16)}L" else "0x${it.toString(16)}L" }

@Suppress("unused")
val colourBlindPalettePatch = bytecodePatch(
    name = "Colour-blind palette",
    description = "Recolours ratings so they are easier to tell apart with colour blindness.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FOTMOB)
    dependsOn(colourBlindResourcePatch)

    execute {
        val holder = mutableClassDefBy(RatingColorsToStringFingerprint.classDef.type)
        val init = holder.methods.singleOrNull { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == List(5) { "J" } }
            ?: throw PatchException("${holder.type}: no single (JJJJJ)V constructor; the rating colours changed shape")
        // Stock: invoke-direct Object.<init>, then five iput-wide of p1, p3, p5, p7, p9. Overwrite the arguments
        // right after the super call, so the stock stores keep their registers.
        val superCall = init.implementation!!.instructions.first()
        val superRef = (superCall as? ReferenceInstruction)?.reference as? MethodReference
        if (superCall.opcode != Opcode.INVOKE_DIRECT || superRef?.name != "<init>") throw PatchException("${holder.type}.<init> no longer starts with the super call")
        init.addInstructionsChecked(
            1,
            FOTMOB_RATING_COMPOSE.mapIndexed { i, colour -> "const-wide p${1 + 2 * i}, ${wide(colour)}" }.joinToString("\n"),
        )
    }
}
