// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/misc/ui/ReduceMotionPatch.kt
package me.toidicakhia.patches.w3schools.misc.ui

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.rawResourcePatch
import me.toidicakhia.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import me.toidicakhia.patches.w3schools.shared.AkiraRuntime
import me.toidicakhia.patches.w3schools.shared.AkiraSubOptionSpec
import me.toidicakhia.patches.w3schools.shared.AkiraToggleSpec
import me.toidicakhia.patches.w3schools.shared.ChunkRule
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_INTERFACE
import me.toidicakhia.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import me.toidicakhia.patches.w3schools.shared.Constants.IDENT
import me.toidicakhia.patches.w3schools.shared.CssWorkspace
import me.toidicakhia.patches.w3schools.shared.JsChunkWorkspace
import me.toidicakhia.patches.w3schools.shared.jsChunkWorkspacePatch

private const val PATCH_NAME = "Reduce motion"
private const val REDUCE_MOTION_MARKER = "html.akira-reduce-motion "

private val MAP_AUTO_MOVE_REGEX = Regex(
    """(autoMoveToLesson:($IDENT)=>)(this\.autoMoveToLesson\(\2\))""",
)

internal const val REDUCE_MOTION_CSS =
    "html.akira-reduce-motion *:not(.animate-spin),html.akira-reduce-motion ::before,html.akira-reduce-motion ::after{" +
        "animation-duration:0.001ms!important;transition-duration:0.001ms!important;scroll-behavior:auto!important}"

internal const val REDUCE_MOTION_BOOTSTRAP_SNIPPET =
    """let a=globalThis.__w3sAkira,f=()=>document.documentElement?.classList.toggle("akira-reduce-motion",!!a?.g("reduceMotion",!1)),m=globalThis.matchMedia?.bind(globalThis);m&&!m.__akiraRm&&(globalThis.matchMedia=q=>{let r=m(q);return"string"==typeof q&&q.includes("prefers-reduced-motion")&&a?.g("reduceMotion",!1)?new Proxy(r,{get:(t,p)=>"matches"===p?!0:"function"==typeof t[p]?t[p].bind(t):t[p]}):r},globalThis.matchMedia.__akiraRm=!0),f(),document.addEventListener("DOMContentLoaded",f,{once:!0}),a?.sub(f)"""

internal fun reduceMotionToggle(
    instantMapSnapDefault: Boolean = true,
): AkiraToggleSpec = AkiraToggleSpec(
    key = AkiraRuntime.KEY_REDUCE_MOTION,
    title = "Reduce motion",
    description = "Shorten CSS animations/transitions, report prefers-reduced-motion, and snap Lynx on map",
    category = CATEGORY_INTERFACE,
    defaultEnabled = false,
    subOptions = listOf(
        AkiraSubOptionSpec(
            key = AkiraRuntime.SUBKEY_REDUCE_MOTION_MAP_SNAP,
            title = "Instant Lynx map snap",
            defaultBoolean = instantMapSnapDefault,
        ),
    ),
)

internal val REDUCE_MOTION_TOGGLE: AkiraToggleSpec = reduceMotionToggle()

internal fun reduceMotionRules(
    instantMapSnapDefault: Boolean = true,
): List<ChunkRule> {
    val reduceEnabled = AkiraRuntime.enabledExpr(
        AkiraRuntime.KEY_REDUCE_MOTION,
        defaultEnabled = false,
    )
    val snapEnabled = AkiraRuntime.enabledExpr(
        AkiraRuntime.SUBKEY_REDUCE_MOTION_MAP_SNAP,
        defaultEnabled = instantMapSnapDefault,
    )
    return listOf(
        ChunkRule(
            id = "ReduceMotion.instantMapSnap",
            prefilter = {
                it.contains("sceneBridge") &&
                    it.contains("autoMoveToLesson") &&
                    it.contains("snapLynxToLesson")
            },
            regex = MAP_AUTO_MOVE_REGEX,
            ownerPatch = PATCH_NAME,
            transform = { match ->
                val arg = match.groupValues[2]
                "${match.groupValues[1]}(($reduceEnabled&&$snapEnabled)?this.snapLynxToLesson($arg):${match.groupValues[3]})"
            },
        ),
    )
}

@Suppress("unused")
val reduceMotionPatch = rawResourcePatch(
    name = PATCH_NAME,
    description = "Eliminates CSS transitions and UI animations (while keeping loading spinners), reports prefers-reduced-motion: reduce, and optionally snaps Lynx instantly on the Phaser map instead of slow-walking. Can be toggled live in Settings -> W3Schools patches.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_INTERFACE)

    val instantMapSnap by booleanOption(
        key = "instantMapSnap",
        default = true,
        title = "Instant Lynx map snap",
        description = "Teleport Lynx straight to the target lesson on the Phaser map instead of walking when Reduce motion is active.",
    )

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch)

    execute {
        val snapDefault = instantMapSnap != false
        CssWorkspace.appendToPrimaryStylesheet(this, REDUCE_MOTION_MARKER, REDUCE_MOTION_CSS)
        JsChunkWorkspace.registerToggle(reduceMotionToggle(snapDefault))
        JsChunkWorkspace.registerBootstrapSnippet("reduceMotion", REDUCE_MOTION_BOOTSTRAP_SNIPPET)
        JsChunkWorkspace.registerRules(PATCH_NAME, reduceMotionRules(snapDefault))
    }
}
