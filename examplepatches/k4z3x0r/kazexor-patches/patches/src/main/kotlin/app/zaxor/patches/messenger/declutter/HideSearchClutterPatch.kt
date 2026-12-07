// patches/src/main/kotlin/app/zaxor/patches/messenger/declutter/HideSearchClutterPatch.kt
package app.zaxor.patches.messenger.declutter

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureSearchSectionsHooked
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val hideSearchSuggestedPatch = bytecodePatch(
    name = "Hide Suggested in Search",
    description = "Removes null-state Suggested sections and People You May Know rows inside Messenger Search. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_SEARCH_SUGGESTED)
        if (!ensureSearchSectionsHooked()) {
            throw PatchException("Messenger hideSearchSuggested: Could not match Search Section or PYMK constructors")
        }
    }
}

@Suppress("unused")
val hideSearchReelsPatch = bytecodePatch(
    name = "Hide Recent Reels in Search",
    description = "Removes recently viewed Reels rows from Messenger Search null-state results. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_SEARCH_REELS)
        if (!ensureSearchSectionsHooked()) {
            throw PatchException("Messenger hideSearchReels: Could not match Search Section constructors")
        }
    }
}

@Suppress("unused")
val hideSearchStrangersPatch = bytecodePatch(
    name = "Hide strangers in Search",
    description = "Removes non-contact strangers and More People suggestions from Messenger Search results. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_SEARCH_STRANGERS)
        if (!ensureSearchSectionsHooked()) {
            throw PatchException("Messenger hideSearchStrangers: Could not match Search Section constructors")
        }
    }
}
