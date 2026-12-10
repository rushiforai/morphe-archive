// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/UnlockGroupsAndRollcallPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Unlock staged Groups Chat, Rollcall, Privacy Choices & Birthday config

package io.github.ryuuseiakira.locket.patches.locket.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.AccessFlags
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_FEED_PRIVACY
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.guardBooleanReturnEarly
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

private val groupsRichNotificationsFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("android_groups_rich_notifications_enabled"),
)

private val rollcallNotificationsV2Fingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("android_rollcall_notifications_v2_enabled"),
)

/**
 * Attachment:
 * - HBC v96 (`assets/index.android.bundle`): 8 Remote Config feature getters: `groupsFeatureMode`,
 *   `groupsUserLimit`, `androidRollcallEnabled`, `androidRollcallNotificationsV2Enabled`,
 *   `androidPrivacyChoicesSettingEnabled`, `androidUploadFailureNotificationEnabled`,
 *   `maxFriendsCount`, and `getBirthdayFeatureConfig`.
 * - DEX (`classes2.dex`): Native Remote Config boolean getters for
 *   `"android_groups_rich_notifications_enabled"` and `"android_rollcall_notifications_v2_enabled"`.
 * Mechanism: Guards all 8 staged/region-gated Hermes getters behind
 * `RNFBConfigModule["android_rollcall_enabled"]` (reading live-configurable caps for
 * `groups_user_limit` 10..100, `max_friends_count` 20..100, and `birthday_feature_config` from
 * Akira Patches Settings) and guards both native DEX rich-notification flags behind
 * `LocketPatchesSettings.isActive(UNLOCK_GROUPS_ROLLCALL)`.
 * Constraint: Restart required after toggling in Akira Patches Settings; does not collide with
 * `HideUiClutterPatch` (`android_rollcall_banner_config`) or `StreakNudgeSilencerPatch`.
 */
@Suppress("unused")
val unlockGroupsAndRollcallPatch = patch(
    name = "Unlock Groups, Rollcall & Birthday",
    description = "Unlocks Groups Chat & creation (configurable member cap), Rollcall & Rollcall Notifications V2, Privacy Choices setting, upload failure alerts, raised client friend cap, and Birthday frames/profile menu. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val groupsUserLimitCap by intOption(
        key = "groupsUserLimitCap",
        default = 30,
        values = mapOf(
            "15 members" to 15,
            "30 members (Default)" to 30,
            "50 members" to 50,
            "100 members" to 100,
        ),
        title = "Group member cap",
        description = "Client-side maximum member limit allowed when creating or managing Groups (10-100).",
        required = false,
    ) { value -> value == null || value in 10..100 }

    val clientMaxFriendsCap by intOption(
        key = "clientMaxFriendsCap",
        default = 50,
        values = mapOf(
            "20 friends (Stock)" to 20,
            "50 friends (Default)" to 50,
            "75 friends" to 75,
            "100 friends" to 100,
        ),
        title = "Client friend cap",
        description = "Client-side maximum friend cap checked in UI flows (20-100; server limits still apply).",
        required = false,
    ) { value -> value == null || value in 20..100 }

    val unlockBirthdayConfig by booleanOption(
        key = "unlockBirthdayConfig",
        default = true,
        title = "Unlock Birthday frames & profile menu",
        description = "Enables Locket's Birthday profile menu entry and birthday frame overlay when available.",
        required = false,
    )

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.UNLOCK_GROUPS_ROLLCALL)

        val resolvedGroupCap = (groupsUserLimitCap ?: 30).coerceIn(10, 100)
        val resolvedFriendsCap = (clientMaxFriendsCap ?: 50).coerceIn(20, 100)
        val resolvedBirthday = unlockBirthdayConfig ?: true

        applyPatchDefaultInMainApplication(PatchOptionId.GROUPS_USER_LIMIT_CAP, resolvedGroupCap.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.CLIENT_MAX_FRIENDS_CAP, resolvedFriendsCap.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.UNLOCK_BIRTHDAY_CONFIG, resolvedBirthday.toString())

        groupsRichNotificationsFingerprint.method.guardBooleanReturnEarly(
            PatchFeatureId.UNLOCK_GROUPS_ROLLCALL,
            returnValue = true,
        )
        rollcallNotificationsV2Fingerprint.method.guardBooleanReturnEarly(
            PatchFeatureId.UNLOCK_GROUPS_ROLLCALL,
            returnValue = true,
        )

        queueBundleMutations(
            "Unlock Groups, Rollcall & Birthday",
            HermesMutation.UnlockGroupsAndRollcall(
                configKey = "android_rollcall_enabled",
                groupsLimitValueKey = "groups_user_limit",
                defaultGroupsUserLimit = resolvedGroupCap,
                maxFriendsValueKey = "max_friends_count",
                defaultMaxFriendsCap = resolvedFriendsCap,
                birthdayConfigValueKey = "birthday_feature_config",
            ),
        )
    }
}
