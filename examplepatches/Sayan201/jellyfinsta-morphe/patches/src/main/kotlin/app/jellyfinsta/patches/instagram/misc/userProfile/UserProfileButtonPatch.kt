/*
 * Copyright (C) 2026 Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.patches.instagram.misc.userProfile

import app.jellyfinsta.patches.instagram.entity.profileinfo.ProfileUserInfoViewBinderFingerprint
import app.jellyfinsta.patches.instagram.utils.Constants.COMPATIBILITY_INSTAGRAM
import app.jellyfinsta.patches.instagram.utils.Constants.PATCHES_DESCRIPTOR
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

val userProfileButtonPatch =
    patch(
        description = "Adds Jellyfinsta settings button on user profile.",
    ) {
        compatibleWith(COMPATIBILITY_INSTAGRAM)

        execute {
            ProfileUserInfoViewBinderFingerprint.method.apply {
                val moveResObj = ProfileUserInfoViewBinderFingerprint.instructionMatches.last().index
                addInstructions(
                    moveResObj + 1,
                    """
                    invoke-static/range {p1 .. p2}, $PATCHES_DESCRIPTOR/userprofile/JellyfinstaProfileButton;->addButton(Landroid/view/ViewGroup;Ljava/lang/Object;)V
                    """.trimIndent(),
                )
            }
        }
    }
