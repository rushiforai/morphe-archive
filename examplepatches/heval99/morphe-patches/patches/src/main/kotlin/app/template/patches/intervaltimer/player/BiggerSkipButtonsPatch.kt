package app.template.patches.intervaltimer.player

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_INTERVALTIMER
import org.w3c.dom.Element

private const val PATCH = "Bigger skip buttons"
private const val DIMENS = "res/values/dimens.xml"
internal const val INTERVALTIMER_SKIP_SIZE = "button_skip_size"
internal const val INTERVALTIMER_STOCK_SKIP_DP = 40f
internal const val INTERVALTIMER_SKIP_DP = 56f

// 2026-12-24, 2.3.31: only the previous and next buttons of the two player layouts (portrait and landscape) use this
// size, for width and height; their icon scales with the button. They are centred on the reset button between them,
// which is at least 48dp high and has 16dp of space above it.
@Suppress("unused")
val biggerSkipButtonsPatch = resourcePatch(
    name = PATCH,
    description = "Makes the previous and next buttons of a running timer bigger.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INTERVALTIMER)

    execute {
        document(DIMENS).use { doc ->
            val dimens = doc.getElementsByTagName("*").let { list -> (0 until list.length).map { list.item(it) as Element } }
            val size = dimens.singleOrNull { it.getAttribute("name") == INTERVALTIMER_SKIP_SIZE }
                ?: throw PatchException("$PATCH: expected one $INTERVALTIMER_SKIP_SIZE in $DIMENS")
            val stock = size.textContent.trim()
            if (!stock.endsWith("dp") || stock.removeSuffix("dp").toFloatOrNull() != INTERVALTIMER_STOCK_SKIP_DP) {
                throw PatchException("$PATCH: $INTERVALTIMER_SKIP_SIZE is $stock, expected ${INTERVALTIMER_STOCK_SKIP_DP}dp")
            }
            size.textContent = "${INTERVALTIMER_SKIP_DP}dp"
        }
    }
}
