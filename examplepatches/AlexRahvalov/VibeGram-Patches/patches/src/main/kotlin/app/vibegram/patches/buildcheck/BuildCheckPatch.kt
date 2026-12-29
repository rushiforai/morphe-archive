package app.vibegram.patches.buildcheck

import app.morphe.patcher.patch.patch

/**
 * A metadata-only patch used to verify that the project can package a valid MPP.
 * It intentionally contains no execution block and does not modify the target app.
 */
@Suppress("unused")
val buildCheckPatch = patch(
    name = "VibeGram Build Check",
    description = "A no-op patch used to verify MPP packaging. It does not modify the target app.",
    default = false
) {}
