package app.template.patches.myfitnesspal.diary

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_MYFITNESSPAL
import org.w3c.dom.Element

private const val PATCH = "Compact food diary"
private const val DIMENS = "res/values/dimens.xml"

/** The diary's row sizes in dp: stock and compact. */
internal val DIARY_ROW_SIZES = mapOf(
    "diary_entry_height" to (64 to 48),
    "diary_entry_vertical_padding" to (8 to 3),
)

// 2026-12-24, 26.50.0: layout/diary_entry uses the height as a minHeight, so rows still grow with a large font, and
// 48dp is the smallest size that is easy to tap. The padding is also used in the steps row and above the notes.
@Suppress("unused")
val compactDiaryPatch = resourcePatch(
    name = PATCH,
    description = "Makes the rows of the food diary lower, so more fits on the screen.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MYFITNESSPAL)

    execute {
        decode(DIMENS)
        document(DIMENS).use { document ->
            val dimens = document.getElementsByTagName("dimen")
            for ((name, sizes) in DIARY_ROW_SIZES) {
                val (stock, compact) = sizes
                val dimen = (0 until dimens.length).map { dimens.item(it) as Element }.singleOrNull { it.getAttribute("name") == name }
                if (dimen == null || !Regex("""$stock(\.0+)?(dp|dip)""").matches(dimen.textContent.trim())) {
                    throw PatchException("$PATCH: dimen/$name is ${dimen?.textContent}, expected ${stock}dp")
                }
                dimen.textContent = "${compact}dp"
            }
        }
    }
}
