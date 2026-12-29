package app.sjshb57.patches.tieba

import app.morphe.patcher.patch.patch

internal val tiebaExtensionPatch = patch {
    extendWith("extensions/tieba.mpe")
}
