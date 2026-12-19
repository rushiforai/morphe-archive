package ajstrick81.morphe.patches.netflix.misc.autoskip

import app.morphe.patcher.patch.resourcePatch
import ajstrick81.morphe.patches.netflix.nativehook.bundleGadgetPatch
import ajstrick81.morphe.patches.netflix.shared.Constants

// ─────────────────────────────────────────────────────────────────────────────
// Auto-skip Netflix intro / recap / credits on TV (OPT-IN, default OFF).
//
// The appboot skip-button component (module 501593) focuses the skip button
// when the skip window opens, via an effect dispatching a focus action.
// Its submit handler Re (useCallback) does he.current = ue.skipToTime; we()
// (seek jumpToAtMostTime(skipToTime) + controls exit actions) — the same code
// path as pressing the button. The bundled gadget script (killads.js ASKIP
// block, shipped OFF) rewrites that focus effect in the heap source to run
// Re's body inline at the ENTERED transition — length-preserving, located at
// runtime by regex (minified aliases rotate per build; the
// "playmode_skip_intro" string property anchors the module). It must NOT call
// Re by name: the effect is lazily compiled and Re is a component-local var
// that no stock inner function captured, so V8 does not context-allocate it —
// calling Re() throws ReferenceError, which the ErrorBoundary surfaces as
// tvq-rnd-100. he/ue/we, by contrast, are context-allocated (Re's inner fn
// uses them), so the inline version works. This patch just turns
// ASKIP_ENABLED on in the bundled script, exactly like
// SuppressHouseholdPromptPatch flips HH_ENABLED.
//
// Seam located by dumping the downloaded Gibbon appboot heap on a
// renamed-package TV build (see docs/netflix-autoskip-port-analysis.md):
// modules 281690 (PLAYMODE_SKIP_CREDIT_VIEW ids), 501593 (button render +
// focus effect), 58450 (skip handler), 274487 (jumpToAtMostTime builder).
//
// HONEST SCOPE: client-side only. The skip window timestamps come from the
// server manifest; titles without skip metadata are unaffected. The patch
// self-reports via the KILL log (PATCH ASKIP / fastASkip armed).
// ─────────────────────────────────────────────────────────────────────────────
@Suppress("unused")
val enableAutoSkipPatch = resourcePatch(
    name = "Enable Netflix AutoSkip",
    description = "Automatically skips Netflix intro / recap / credits segments on TV " +
        "by running the skip button's own submit action (seek + exit controls) when the skip window " +
        "opens, instead of waiting for a remote press. Opt-in; requires the " +
        "Gadget/ad-kill bundle (loader).",
    default = false,
) {
    compatibleWith(Constants.COMPATIBILITY)

    // The ad-kill gadget must have written the bundled script first.
    dependsOn(bundleGadgetPatch)

    execute {
        val script = get("lib/armeabi-v7a/libgadget.script.so")
        val text = script.readText()
        require(text.contains("ASKIP_ENABLED=false")) {
            "enableAutoSkipPatch: ASKIP_ENABLED flag not found in bundled script — " +
                "killads.js/BundleGadgetPatch out of sync."
        }
        script.writeText(text.replaceFirst("ASKIP_ENABLED=false", "ASKIP_ENABLED=true"))
    }
}
