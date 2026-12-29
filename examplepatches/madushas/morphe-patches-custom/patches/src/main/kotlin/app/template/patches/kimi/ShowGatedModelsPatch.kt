package app.template.patches.kimi

import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.KIMI_COMPATIBILITY
import app.template.patches.shared.conditionalReturnTrue

/** Optional UI-only experiment; does not change membership, balances or server quotas.
 *  3.2.6 anchors the model availability predicate at Ljq/t6;.n. */
@Suppress("unused")
val kimiShowGatedModelsPatch = patch(
    name = "Show gated models (UI only)",
    description = "Wraps only Kimi's model availability predicate so locally present gated model " +
        "options can appear when the Morphe settings toggle is on, while leaving the stock body " +
        "untouched when off (including the free-tier checks). UI experiment only: membership, K2 " +
        "access, Deep Research, storage, balances and generation quotas remain server-enforced; " +
        "gated requests may still be rejected.",
    default = true,
) {
    compatibleWith(KIMI_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        // Publish the "installed" flag that makes the section visible in Morphe settings.
        enableKimiStatus("gatedModels")
        // Wrap the original availability predicate instead of clearing its body so the
        // off state preserves Kimi's original behavior. The old "advanced" predicate was
        // actually the free-tier predicate; forcing it with gatedModelsShown() inverted the
        // intended UI state and changed production behavior even when the toggle was off,
        // so it is intentionally not hooked here.
        kimiModelAvailabilityGate.method.conditionalReturnTrue(
            "Lapp/template/extension/phaseai/kimi/KimiHooks;",
            "gatedModelsShown",
        )
    }
}
