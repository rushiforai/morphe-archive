// patches/src/main/kotlin/app/w3s/patches/w3schools/misc/ui/ReduceMotionPatch.kt
package app.w3s.patches.w3schools.misc.ui

import app.morphe.patcher.patch.patch
import app.w3s.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import app.w3s.patches.w3schools.shared.AkiraRuntime
import app.w3s.patches.w3schools.shared.AkiraToggleSpec
import app.w3s.patches.w3schools.shared.Constants.CATEGORY_INTERFACE
import app.w3s.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import app.w3s.patches.w3schools.shared.CssWorkspace
import app.w3s.patches.w3schools.shared.JsChunkWorkspace
import app.w3s.patches.w3schools.shared.jsChunkWorkspacePatch

private const val REDUCE_MOTION_MARKER = "html.akira-reduce-motion "

internal const val REDUCE_MOTION_CSS =
    "html.akira-reduce-motion *:not(.animate-spin),html.akira-reduce-motion ::before,html.akira-reduce-motion ::after{" +
        "animation-duration:0.001ms!important;transition-duration:0.001ms!important;scroll-behavior:auto!important}"

internal const val REDUCE_MOTION_BOOTSTRAP_SNIPPET =
    """let a=globalThis.__w3sAkira,f=()=>document.documentElement?.classList.toggle("akira-reduce-motion",!!a?.g("reduceMotion",!1)),m=globalThis.matchMedia?.bind(globalThis);m&&!m.__akiraRm&&(globalThis.matchMedia=q=>{let r=m(q);return"string"==typeof q&&q.includes("prefers-reduced-motion")&&a?.g("reduceMotion",!1)?new Proxy(r,{get:(t,p)=>"matches"===p?!0:"function"==typeof t[p]?t[p].bind(t):t[p]}):r},globalThis.matchMedia.__akiraRm=!0),f(),document.addEventListener("DOMContentLoaded",f,{once:!0}),a?.sub(f)"""

internal val REDUCE_MOTION_TOGGLE = AkiraToggleSpec(
    key = AkiraRuntime.KEY_REDUCE_MOTION,
    title = "Reduce motion",
    description = "Shorten CSS animations/transitions and report prefers-reduced-motion",
    category = CATEGORY_INTERFACE,
    defaultEnabled = false,
)

@Suppress("unused")
val reduceMotionPatch = patch(
    name = "Reduce motion",
    description = "Eliminates CSS transitions and UI animations (while keeping loading spinners) and reports prefers-reduced-motion: reduce to Code Clash badges and Code Duel tickers. Phaser map walk/camera tweens remain unaffected. Can be toggled live in Settings -> Akira patches.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_INTERFACE)

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch)

    execute {
        CssWorkspace.appendToPrimaryStylesheet(REDUCE_MOTION_MARKER, REDUCE_MOTION_CSS)
        JsChunkWorkspace.registerToggle(REDUCE_MOTION_TOGGLE)
        JsChunkWorkspace.registerBootstrapSnippet("reduceMotion", REDUCE_MOTION_BOOTSTRAP_SNIPPET)
    }
}
