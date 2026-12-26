/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.pinterest.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.pinterest.misc.extension.freeLocalsAt
import app.morphe.patches.pinterest.misc.extension.pinterestExtensionPatch
import app.morphe.patches.pinterest.misc.settings.EXTENSION_ROOT
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

internal const val EXPERIMENT_HOOK = "$EXTENSION_PACKAGE/ui/Experiments;->group(Ljava/lang/String;)Ljava/lang/String;"

/** What Pinterest adds to a group it records this phone saw, named only in its group lookup. */
internal const val EXPERIMENT_ACTIVATED = "_activated"

/** Pulling a pin you opened down closes it (#48). */
internal const val PULL_TO_DISMISS_EXPERIMENT = "android_closeup_pull_to_dismiss"

/** Tapping someone else's profile photo opens it full size (#48). */
internal const val PROFILE_PHOTO_EXPERIMENT = "ce_android_enlarge_other_user_profile_pic"

/** Videos play at the largest size Pinterest has instead of its usual cap (#48). */
internal const val VIDEO_SIZE_EXPERIMENT = "android_video_remove_track_selector_max_video_size"

/** Pages run under a see-through gesture bar and the bottom bar keeps clear of it (#56). */
internal const val TRANSPARENT_NAV_EXPERIMENT = "hfp_global_nav_transparent_navbar_android"

/**
 * Pinterest's one lookup of an experiment's group, the only method naming [EXPERIMENT_ACTIVATED]:
 * an instance `(String, mode, Z)String` through 14.45.0 (`du0/z.f`) and again on 14.47.0 (`zug.f`),
 * `(String, mode)String` on 14.46.0 (`jng.f`), which dropped the flag. Every experiment check reaches it with the
 * experiment's name first. Nothing is changed here.
 */
internal fun experimentGroupLookup(): Method {
    val lookup = methodsWithString(EXPERIMENT_ACTIVATED).toList().one("the experiment group lookup")
    val parameters = lookup.parameters()
    if (AccessFlags.STATIC.isSet(lookup.accessFlags) || lookup.returnType != "Ljava/lang/String;" ||
        parameters.size !in 2..3 || parameters[0] != "Ljava/lang/String;" || parameters.getOrNull(2).let { it != null && it != "Z" }
    ) {
        throw PatchException("The experiment group lookup is no longer an instance (String, mode)String or (String, mode, Z)String: $lookup")
    }
    return lookup
}

/** See more and See less in a grid pin's long-press menu, both behind this one experiment (#69). */
internal const val SEE_MORE_EXPERIMENT = "android_see_more_see_less_long_press"

/** The search field in the list Save to sheet. */
internal const val BOARD_SEARCH_EXPERIMENT = "hfp_android_board_picker_searchbar"

/** The box marked "AI tip" on a pin page, and the request for what it says. */
internal const val AI_TIPS_EXPERIMENT = "android_closeup_genai_insights"

/**
 * The five tests that move the search bar to the bottom of the screen. Pinterest's one check for that
 * layout says yes when any of them is on, and the bottom bar drops Create and Notifications for the same
 * five, so the switch answers them together.
 */
internal val BOTTOM_SEARCH_EXPERIMENTS = listOf(
    "android_search_fos_parity_prefetching", "android_search_fos_parity_v3", "android_fos_global_i18n",
    "android_search_fos2", "ads_l13d_main",
)

/**
 * Whether Pinterest's own code still reads [experiment]. A class initializer doesn't count: one
 * lists every experiment's name with its groups, whether or not anything asks for it.
 */
internal fun pinterestReads(experiment: String) =
    methodsWithString(experiment).any { !it.definingClass.startsWith(EXTENSION_ROOT) && it.name != "<clinit>" }

/** An experiment a HushPinterest switch answers for, still read by Pinterest's own code. */
internal fun requireExperiment(patch: String, experiment: String) {
    if (!pinterestReads(experiment)) {
        throw PatchException("$patch: Pinterest no longer checks $experiment, so the switch would do nothing")
    }
}

/**
 * Asks the extension first in Pinterest's experiment group lookup. A group it answers goes back
 * as the lookup's own answer; null runs the lookup as usual. A lookup that already asks is left
 * alone, so any number of callers put in one ask.
 */
internal fun askExtensionFirstForExperiments() {
    val lookup = mutable(experimentGroupLookup())
    val first = lookup.getInstruction(0)
    if ((first as? ReferenceInstruction)?.reference?.toString() == EXPERIMENT_HOOK) return
    val answer = lookup.freeLocalsAt("Experiment group lookup", 0, 1, highest = 255).single()
    lookup.addInstructions(0, """
        invoke-static/range { p1 .. p1 }, $EXPERIMENT_HOOK
        move-result-object v$answer
        if-eqz v$answer, :hush_pinterest_group
        return-object v$answer
    """, ExternalLabel("hush_pinterest_group", first))
}

/**
 * The shared experiment hook, for the patches that turn on a feature Pinterest keeps behind an
 * experiment. AMOLED black's gesture bar puts the same one ask in itself, so a lookup that changes
 * costs it that one surface instead of the whole patch.
 */
internal val experimentHookPatch = patch {
    dependsOn(pinterestExtensionPatch)

    execute {
        askExtensionFirstForExperiments()
    }
}
