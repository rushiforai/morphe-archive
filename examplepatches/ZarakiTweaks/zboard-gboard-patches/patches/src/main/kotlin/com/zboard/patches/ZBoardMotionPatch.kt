package com.zboard.patches

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption

@Suppress("unused")
val zBoardMotionPatch = patch(
    name = "Z-Board OnePlus Motion & Haptics",
    description = "Cancel-safe analytical damped spring animations (OnePlus Snappy, Z-Board Liquid, Classic Flat), panel slide/fade morph, AGSL nearby-key spotlight pulse (API 33+), and optional O-Haptics (EFFECT_TICK). Reuses verified SoftKeyView & InputView hooks.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)

    extendWith("extensions/zboard-extension.mpe")

    stringOption(
        key = "motion_preset",
        default = "ONEPLUS_SNAPPY",
        title = "Default motion preset",
        description = "ONEPLUS_SNAPPY (k=820, zeta=0.74), ZBOARD_LIQUID (k=620, zeta=0.64), or CLASSIC_FLAT (k=1500, zeta=1.0).",
    )

    execute {
        // Motion runtime hooks are wired via Z-Board UI & Glass on SoftKeyView & InputView;
        // this patch configures and bundles ZBoardMotionController & O-Haptics support.
    }
}
