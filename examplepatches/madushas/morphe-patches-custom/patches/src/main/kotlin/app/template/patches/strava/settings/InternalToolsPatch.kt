package app.template.patches.strava.settings


import app.template.patches.shared.patchLog
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.strava.shared.COMPATIBILITY_STRAVA
import app.template.patches.strava.shared.StravaTargets
import app.template.patches.strava.shared.addAppPrefMirror
import app.template.patches.strava.shared.mutableStravaMethod
import app.template.patches.strava.shared.resolveStravaMethod

/**
 * The Morphe-owned namespace for Strava's feature switches.
 *
 * Strava keeps every server-driven switch in its own preferences under
 * `StravaFeature.<name>`, and its updater copies the server's booleans straight
 * back over those keys (on activity create, on login and on demand from the
 * switch panel). Writing into that namespace therefore cannot survive a sync.
 *
 * A second namespace in the same file does: the read wrapper installed by the
 * feature-switch-overrides patch consults `MorpheFeature.<name>` before the
 * app's own value, so an override is authoritative and the sync never reaches
 * it. This patch shares that namespace for its master switch.
 */

/** The switch that decides whether Strava's own debug panels run at all. */
const val MORPHE_MASTER_SWITCH = "MorpheFeature.feature-switch-menu-android-prerelease"

/** The user-facing switch, mirrored into [MORPHE_MASTER_SWITCH] at every start. */
const val MORPHE_INTERNAL_PANELS = "morphe.strava.internal_panels"

/**
 * Show Strava's internal tools.
 *
 * Two halves:
 *
 * 1. The manifest half ([internalToolsManifestPatch]) exports ~35 debug
 *    activities. Nine of them additionally check a feature switch in their
 *    `onCreate` and finish() when it is off — `defpackage/ych.IS_SUPER_USER`,
 *    whose name is `feature-switch-menu-android-prerelease`.
 *
 * 2. This patch turns that switch on, durably. The value the user controls
 *    lives in `morphe.strava.internal_panels` (Morphe Settings → Internal tools)
 *    and is mirrored into the Morphe namespace at every process start through
 *    `StravaApplication.onCreate`.
 *
 * The mirror alone would be undone by Strava's own feature-flag sync, so the
 * read wrapper installed by the feature-switch-overrides patch is what makes it
 * stick: the Morphe namespace wins there, and the app's own value is only
 * consulted when we have not overridden it.
 *
 * Off by default: these are Strava's own developer screens, and a user who
 * wants them turns this on.
 */
@Suppress("unused")
val internalToolsPatch = bytecodePatch(
    name = "Show Strava's internal tools",
    description = "Opens Strava's own debug and diagnostic screens: the HTTP network " +
        "log, the analytics-event cache (browse, filter and export), network endpoint " +
        "and canary overrides, map diagnostics, a 24-language in-app language switch, " +
        "and the feature-switch editor. Reachable from Morphe Settings or with " +
        "`adb shell am start`.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_STRAVA)
    dependsOn(internalToolsManifestPatch, featureSwitchOverridesPatch)

    execute {
        // The user's choice → the key the app reads, at every process start.
        val application = resolveStravaMethod(
            "StravaApplication.onCreate",
            StravaTargets.applicationOnCreate,
        )
        mutableStravaMethod(application).addAppPrefMirror(
            sourceKey = MORPHE_INTERNAL_PANELS,
            targetKey = MORPHE_MASTER_SWITCH,
            fallback = true,
        )
        patchLog("Internal tools: master switch mirrored from $MORPHE_INTERNAL_PANELS")
    }
}