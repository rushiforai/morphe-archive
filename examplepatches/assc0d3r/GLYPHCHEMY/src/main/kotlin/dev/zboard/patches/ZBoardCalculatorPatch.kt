package dev.zboard.patches

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch

@Suppress("unused")
val zBoardCalculatorPatch = patch(
    name = "Z-Board Inline Calculator",
    description = "100% offline BigDecimal recursive-descent calculator engine (ZBoardCalculatorEngine) for the suggestion strip. Note: suggestion-strip bytecode hook target is PENDING verification against a clean Gboard 18.8.3 XAPK.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)

    extendWith("extensions/zboard-extension.mpe")

    booleanOption(
        key = "enable_inline_calculator",
        default = true,
        title = "Enable inline calculator",
        description = "Evaluates trailing arithmetic expressions locally before the cursor (never on password/PIN fields).",
    )

    execute {
        // ZBoardCalculatorEngine is bundled inside extensions/zboard-extension.mpe.
        // Direct suggestion-strip injection awaits a clean Gboard 18.8.3 reference XAPK.
    }
}
