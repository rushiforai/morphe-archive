package app.fyfix.patches.vneditor.update

import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.fyfix.patches.vneditor.shared.Constants.COMPATIBILITY_VN

/**
 * Disables the in-app update prompt (issue #5).
 *
 * VN checks for updates through Play In-App Updates on every app start and
 * resume: MainActivity resolves PlayInAppUpdateServiceImpl, asks the
 * AppUpdateManager for update info and registers a success listener that
 * starts the update flow (and with it the "new version" prompt).
 *
 * This patch removes the success-listener registrations at every update
 * check site, so update info is fetched but never observed and no prompt is
 * ever shown. The anchor is the keep-named PlayInAppUpdateServiceImpl and
 * the registration is matched by its stable Play Core signature, so the
 * patch survives R8 renames; if VN restructures the flow the patch fails
 * closed with a fingerprint report instead of silently doing nothing.
 *
 * The Settings screen still shows the current version; only the automatic
 * update prompt is suppressed.
 */
@Suppress("unused")
val disableUpdatePromptsPatch = bytecodePatch(
    name = "Disable in-app update prompts",
    description = "Stops VN from showing the automatic \"new version\" update prompt. " +
        "Update checks are never observed, so no prompt appears on app start or resume.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VN)

    execute {
        var removed = 0

        // Remove every update-info success listener registration. Removing an
        // instruction invalidates match indexes of later matches in the same
        // method, so clear the match after each removal and match again.
        while (true) {
            val match = UpdateInfoRegistrationFingerprint.matchOrNull() ?: break
            val registrationIndex = match.instructionMatches[1].index
            match.method.removeInstruction(registrationIndex)
            UpdateInfoRegistrationFingerprint.clearMatch()
            removed++
        }

        // Fail closed when no update check could be found at all: VN moved
        // the flow and the patch needs an update.
        if (removed == 0) throw UpdateInfoRegistrationFingerprint.patchException()
    }
}
