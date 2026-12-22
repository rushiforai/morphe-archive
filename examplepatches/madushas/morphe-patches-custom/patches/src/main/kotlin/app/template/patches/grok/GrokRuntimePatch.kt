package app.template.patches.grok

import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.GROK_COMPATIBILITY

/** Shared runtime dependency; visible Grok runtime patches bring this in exactly once. */
internal val grokRuntimePatch = patch {
    compatibleWith(GROK_COMPATIBILITY)
    extendWith("extensions/extension.mpe")
}
