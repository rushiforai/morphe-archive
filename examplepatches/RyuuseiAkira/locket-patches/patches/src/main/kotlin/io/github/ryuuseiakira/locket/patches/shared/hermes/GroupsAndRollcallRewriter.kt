// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/GroupsAndRollcallRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Groups, Rollcall, Birthday & Friends-cap HBC v96 rewriter

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_NULL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE

/**
 * Unlocks Locket's staged/region-gated social Remote Config getters (Groups chat/creation,
 * group member cap, Rollcall + notifications v2, privacy choices setting, upload failure
 * notifications, client-side max friends cap, and Birthday feature config) behind live
 * `RNFBConfigModule` runtime guards.
 */
internal object GroupsAndRollcallRewriter {

    fun applyUnlockGroupsAndRollcall(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.UnlockGroupsAndRollcall,
    ): RelocationResult {
        val sites = ArrayList<AppliedSite>(8)

        // 1. groupsFeatureMode -> "enabled"
        val groupsModeFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "groupsFeatureMode",
            requiredStrings = listOf("groups_feature_mode", "enabled"),
        )
        val enabledId = stringIds.getValue("enabled")
        sites.addAll(
            RNFBConfigGuardRewriter.guardFunctionBody(
                doc = doc,
                stringIds = stringIds,
                orig = groupsModeFn,
                configKey = mutation.configKey,
                siteLabel = "${mutation.label}:groupsFeatureMode",
            ) { asm ->
                asm.loadConstString(0, enabledId)
                asm.ret(0)
            }.sites,
        )

        // 2. groupsUserLimit -> configurable integer cap (default 30)
        sites.addAll(
            RNFBConfigGuardRewriter.applyGuardIntWithRNFBConfig(
                doc = doc,
                stringIds = stringIds,
                mutation = HermesMutation.GuardIntWithRNFBConfig(
                    functionName = "groupsUserLimit",
                    configKey = mutation.configKey,
                    intValue = mutation.defaultGroupsUserLimit,
                    requiredStrings = listOf("groups_user_limit"),
                    valueKey = mutation.groupsLimitValueKey,
                ),
            ).sites,
        )

        // 3. androidRollcallEnabled -> true
        sites.addAll(
            RNFBConfigGuardRewriter.applyGuardWithRNFBConfig(
                doc = doc,
                stringIds = stringIds,
                mutation = HermesMutation.GuardWithRNFBConfig(
                    functionName = "androidRollcallEnabled",
                    configKey = mutation.configKey,
                    stubReturnOpcode = OP_LOAD_CONST_TRUE,
                    requiredStrings = listOf("android_rollcall_enabled"),
                ),
            ).sites,
        )

        // 4. androidRollcallNotificationsV2Enabled -> true
        sites.addAll(
            RNFBConfigGuardRewriter.applyGuardWithRNFBConfig(
                doc = doc,
                stringIds = stringIds,
                mutation = HermesMutation.GuardWithRNFBConfig(
                    functionName = "androidRollcallNotificationsV2Enabled",
                    configKey = mutation.configKey,
                    stubReturnOpcode = OP_LOAD_CONST_TRUE,
                    requiredStrings = listOf("android_rollcall_notifications_v2_enabled"),
                ),
            ).sites,
        )

        // 5. androidPrivacyChoicesSettingEnabled -> true
        sites.addAll(
            RNFBConfigGuardRewriter.applyGuardWithRNFBConfig(
                doc = doc,
                stringIds = stringIds,
                mutation = HermesMutation.GuardWithRNFBConfig(
                    functionName = "androidPrivacyChoicesSettingEnabled",
                    configKey = mutation.configKey,
                    stubReturnOpcode = OP_LOAD_CONST_TRUE,
                    requiredStrings = listOf("android_privacy_choices_setting_enabled"),
                ),
            ).sites,
        )

        // 6. androidUploadFailureNotificationEnabled -> true
        sites.addAll(
            RNFBConfigGuardRewriter.applyGuardWithRNFBConfig(
                doc = doc,
                stringIds = stringIds,
                mutation = HermesMutation.GuardWithRNFBConfig(
                    functionName = "androidUploadFailureNotificationEnabled",
                    configKey = mutation.configKey,
                    stubReturnOpcode = OP_LOAD_CONST_TRUE,
                    requiredStrings = listOf("android_upload_failure_notification_enabled"),
                ),
            ).sites,
        )

        // 7. maxFriendsCount -> configurable integer cap (default 50)
        sites.addAll(
            RNFBConfigGuardRewriter.applyGuardIntWithRNFBConfig(
                doc = doc,
                stringIds = stringIds,
                mutation = HermesMutation.GuardIntWithRNFBConfig(
                    functionName = "maxFriendsCount",
                    configKey = mutation.configKey,
                    intValue = mutation.defaultMaxFriendsCap,
                    requiredStrings = listOf("max_friends_count"),
                    valueKey = mutation.maxFriendsValueKey,
                ),
            ).sites,
        )

        // 8. getBirthdayFeatureConfig -> two-level guard (master configKey + birthdayConfigValueKey)
        //    returning { profile_menu: true, prompt_interval: null, show_frame: true }.
        val birthdayFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "getBirthdayFeatureConfig",
            requiredStrings = listOf("birthday_feature_config"),
        )
        val birthdayKeyId = stringIds.getValue(mutation.birthdayConfigValueKey)
        val profileMenuId = stringIds.getValue("profile_menu")
        val promptIntervalId = stringIds.getValue("prompt_interval")
        val showFrameId = stringIds.getValue("show_frame")
        require(doc.isIdentifier(profileMenuId)) {
            "Property 'profile_menu' (id=$profileMenuId) must be StringKind::Identifier."
        }
        require(doc.isIdentifier(promptIntervalId)) {
            "Property 'prompt_interval' (id=$promptIntervalId) must be StringKind::Identifier."
        }
        require(doc.isIdentifier(showFrameId)) {
            "Property 'show_frame' (id=$showFrameId) must be StringKind::Identifier."
        }

        sites.addAll(
            RNFBConfigGuardRewriter.guardFunctionBodyWithFallback(
                doc = doc,
                stringIds = stringIds,
                orig = birthdayFn,
                configKey = mutation.configKey,
                siteLabel = "${mutation.label}:getBirthdayFeatureConfig",
            ) { asm, lblOrig, _ ->
                // r1 holds cached RNFBConfigModule constants from emitCachedConfigCheck;
                // lblOrig resets r0..r2 back to undefined before falling through to origCode.
                asm.loadConstString(2, birthdayKeyId)
                asm.getByVal(0, 1, 2)
                asm.jmpFalse(0, lblOrig)

                asm.newObject(0)
                asm.loadConstOp(OP_LOAD_CONST_TRUE, 1)
                asm.putNewOwnById(0, 1, profileMenuId)
                asm.loadConstOp(OP_LOAD_CONST_NULL, 2)
                asm.putNewOwnById(0, 2, promptIntervalId)
                asm.putNewOwnById(0, 1, showFrameId)
                asm.ret(0)
            }.sites,
        )

        return RelocationResult(sites)
    }
}
