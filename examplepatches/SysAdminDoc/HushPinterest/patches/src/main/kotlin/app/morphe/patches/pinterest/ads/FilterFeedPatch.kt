/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ads

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.pinterest.misc.extension.enableCapability
import app.morphe.patches.pinterest.misc.extension.enableStatus
import app.morphe.patches.pinterest.misc.extension.patchLog
import app.morphe.patches.pinterest.misc.extension.pinterestExtensionPatch
import app.morphe.patches.pinterest.misc.extension.requireStatusMethod
import app.morphe.patches.pinterest.misc.settings.settingsPatch
import app.morphe.patches.pinterest.ui.optionalTarget
import app.morphe.patches.shared.compat.AppCompatibilities

private const val PATCH = "Filter feed"

/**
 * Takes more out of the lists Hide ads works on, through the shared list hook ([feedListHookPatch]),
 * each kind of pin on its own switch. Video pins are a pin marked `is_video`, one whose `videos`
 * list has an entry, or an idea pin whose `story_pin_data` runs for more than zero seconds. Muted
 * words are a list of words and phrases matched whole against a pin's title, grid title and
 * description, or a website matched against the pin's `domain`. The fields are read by JSON name at
 * run time; a GIF is an image to Pinterest and stays.
 * Saved pins go from Home on two hooks of their own ([installHomeFields], [installHomePage]), and from
 * search and More to explore on a switch and hooks of their own ([installSavedElsewhere]), never on the
 * list hook, which boards go through too. Pins you've already seen leave Home's and search's pages on
 * those same page hooks, noted by a hook in each pin cell's impression start ([installSeenCells]).
 * Home suggestions are rows of Pinterest's own on the same list hook, plus the pin's "See more like
 * this?" bubble on a hook of its own ([installFeedbackFlyout]). Pins from people you've blocked leave
 * the same lists as muted words, with who you've blocked learned from Pinterest's block results and
 * its Blocked accounts list ([installBlockedPeople]). Either can blur its pins in place instead,
 * through the pin grid cell hooks Hide AI-labeled pins also uses ([installBlurCells]).
 * Boards can open on All saves when a board's "Show recommendations first" would move them to
 * Pinterest's suggestions, on a hook at the start of the board's tab select ([installSavesFirst]);
 * nothing on the account changes.
 */
@Suppress("unused")
val filterFeedPatch = patch(
    name = PATCH,
    description = "Lets you take video pins (photos and GIFs stay), pins that mention words you mute, pins from " +
        "websites you mute and pins from people you've blocked out of your home feed, search, related pins and other people's boards, pins you've already saved out of your home feed, search and More " +
        "to explore, pins you've already seen out of your home feed and search, and Pinterest's suggestion rows out " +
        "of your home feed. Muted pins and blocked people's pins can stay in place instead, blurred until you tap " +
        "one. It can also open your boards on All saves instead of Pinterest's recommendations. " +
        "Starts off. Set it up in HushPinterest settings > Feed.",
) {
    category("Feed")
    dependsOn(settingsPatch, pinterestExtensionPatch, feedListHookPatch)
    compatibleWith(*AppCompatibilities.pinterest())

    execute {
        requireStatusMethod("filterFeed")
        requireStatusMethod("feedVideoPins")
        requireStatusMethod("feedMutedWords")
        requireStatusMethod("feedSavedPins")
        requireStatusMethod("feedSavedSearch")
        requireStatusMethod("feedSavedRelated")
        requireStatusMethod("feedSeenPins")
        requireStatusMethod("feedHomeSuggestions")
        requireStatusMethod("feedbackFlyout")
        requireStatusMethod("feedBlockedPeople")
        requireStatusMethod("boardsOpenOnSaves")
        requireStatusMethod("blurFilteredPins")
        if (feedListHoldersHooked == 0) throw PatchException("$PATCH: no list holder was hooked")
        val homeFields = homeFieldsOrNull()
        val homePage = homePageOrNull()
        if (homeFields != null && homePage != null) {
            installHomeFields(homeFields)
            installHomePage(homePage)
            enableCapability("feedSavedPins")
            // #52: a pin a page brought counts as seen once its cell comes on screen.
            val cells = seenCellsOrNull(PATCH)
            if (cells != null) {
                installSeenCells(cells)
                enableCapability("feedSeenPins")
            } else {
                patchLog.warning("$PATCH: no pin cell says when it comes on screen, so seen pins stay")
            }
        }
        val elsewhere = savedElsewhere()
        installSavedElsewhere(elsewhere, PATCH)
        if (elsewhere.search) enableCapability("feedSavedSearch")
        else patchLog.warning("$PATCH: search results weren't found, so saved pins stay in search")
        if (elsewhere.related) enableCapability("feedSavedRelated")
        else patchLog.warning("$PATCH: More to explore's list wasn't found, so saved pins stay there")
        feedbackFlyoutOrNull()?.let { flyout ->
            installFeedbackFlyout(flyout)
            enableCapability("feedbackFlyout")
        }
        // #65: who you've blocked, learned from Pinterest's own block results and Blocked accounts list.
        blockedPeopleOrNull(PATCH)?.let { blocked ->
            installBlockedPeople(blocked)
            enableCapability("feedBlockedPeople")
        }
        // Boards stay on All saves when Pinterest would move them to its recommendations tab.
        try {
            val tabs = savesFirstOrNull() ?: throw PatchException("Open boards on All saves: no board tab enum")
            installSavesFirst(tabs)
            enableCapability("boardsOpenOnSaves")
        } catch (missing: PatchException) {
            patchLog.warning("$PATCH: ${missing.message}, so boards open the way Pinterest picks")
        }
        // Blur muted and blocked pins: the pin grid cell's hooks Blur AI pins uses, put in once whichever asks first.
        optionalTarget(PATCH, "blurred pins") {
            installBlurCells(blurCells())
            enableCapability("blurFilteredPins")
        }
        enableCapability("feedVideoPins")
        enableCapability("feedMutedWords")
        enableCapability("feedHomeSuggestions")
        enableStatus("filterFeed")
    }
}
