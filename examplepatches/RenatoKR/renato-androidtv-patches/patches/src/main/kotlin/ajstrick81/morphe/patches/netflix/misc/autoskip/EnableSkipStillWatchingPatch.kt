package ajstrick81.morphe.patches.netflix.misc.autoskip

import app.morphe.patcher.patch.resourcePatch
import ajstrick81.morphe.patches.netflix.nativehook.bundleGadgetPatch
import ajstrick81.morphe.patches.netflix.shared.Constants

// ─────────────────────────────────────────────────────────────────────────────
// Skip Netflix's "Are you still watching?" interruption prompt on TV (OPT-IN, default OFF).
//
// The living-room app's playmode redux slice (appboot JS module 229775 on 13.2.5) decides
// when to open the interrupter route (`/svod/playback/interrupter`):
//
//   Ae=function(e){return e.autoPlayCount>=e.interruptionThreshold},
//   Pe=function(e){return e.timeSinceInteraction>e.timeBasedThreshold},
//   Te=o(function(e){return Ae(e)&&Pe(e)}),   // exported selector read by the interrupter
//
// Defaults: interruptionThreshold = 3 autoplayed episodes, timeBasedThreshold = 54e5 ms
// (90 min without user interaction). Both must be true for the "Are you still watching?"
// prompt to appear; server/experiment payloads can override the thresholds.
//
// The bundled gadget script (killads.js SW block, shipped OFF) rewrites the time
// predicate's right-hand side (`<param>.timeBasedThreshold` -> `9e15` padded to the same
// length) in the in-memory JS source, so the predicate can never be true and the
// interrupter selector stays false. Length-preserving, verify-before-write, located at
// runtime by regex over the stable redux field names (`timeSinceInteraction`,
// `timeBasedThreshold`) — minified locals rotate per build, the state fields do not.
// This patch only flips SW_ENABLED on in the bundled script, exactly like
// SuppressHouseholdPromptPatch (HH_ENABLED) and EnableAutoSkipPatch (ASKIP_ENABLED).
//
// HONEST SCOPE: client-side only. It suppresses the on-screen prompt; playback keeps
// running as it would if the user pressed "Continue watching". Self-reports via the
// KILL log (PATCH SW / fastSW armed). NOTE: the GIBBON clearScriptCache neuter stays
// HH-only — on 13.2.5 clearing the script cache breaks appboot async route-chunk loads
// when entering playback (RenderingException tvq-rnd-100).
// ─────────────────────────────────────────────────────────────────────────────
@Suppress("unused")
val enableSkipStillWatchingPatch = resourcePatch(
    name = "Skip Netflix Still Watching Prompt",
    description = "Suppresses the \"Are you still watching?\" interruption prompt on TV " +
        "(triggers after 3 autoplayed episodes and 90 minutes without interaction) by " +
        "neutralising the playmode time predicate in the appboot JS heap. Opt-in; requires " +
        "the Gadget/ad-kill bundle (loader).",
    default = false,
) {
    compatibleWith(Constants.COMPATIBILITY)

    // The ad-kill gadget must have written the bundled script first.
    dependsOn(bundleGadgetPatch)

    execute {
        val script = get("lib/armeabi-v7a/libgadget.script.so")
        val text = script.readText()
        require(text.contains("SW_ENABLED=false")) {
            "enableSkipStillWatchingPatch: SW_ENABLED flag not found in bundled script — " +
                "killads.js/BundleGadgetPatch out of sync."
        }
        script.writeText(text.replaceFirst("SW_ENABLED=false", "SW_ENABLED=true"))
    }
}
