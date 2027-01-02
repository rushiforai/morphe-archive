package app.template.patches.befriend

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_BEFRIEND

/**
 * Unlocks BeFriend+ and BeFriendX by making the app believe the user has every role.
 *
 * The app stores the subscription roles in a Set<Role> that is decoded from the JWT token.
 * The method that decodes the roles is replaced with one that returns all Role values.
 * Every subscription check in the app reads this set, so all features are unlocked.
 */
@Suppress("unused")
val unlockSubscriptionPatch = patch(
    name = "Unlock BeFriend+ and BeFriendX",
    description = "Unlocks all subscription features, including BeFriend+ and BeFriendX."
) {
    compatibleWith(COMPATIBILITY_BEFRIEND)

    execute {
        DecodeRolesFingerprint.method.apply {
            addInstructions(
                0,
                """
                    const-class v0, Lcom/guppir/swipr/model/enums/Role;
                    invoke-static {v0}, Ljava/util/EnumSet;->allOf(Ljava/lang/Class;)Ljava/util/EnumSet;
                    move-result-object v0
                    return-object v0
                """
            )
        }
    }
}
