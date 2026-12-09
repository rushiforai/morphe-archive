package app.names.patches.meteofrance.pairip

import app.morphe.patcher.patch.patch

internal val ExtensionPatch = patch(
    name = "PairIP Extension Hook",
    description = "Injects the runtime hook for the redirected startup flow.",
    default = false,
) {
    extendWith("extensions/extension.mpe")
}
