// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/UnlockGroupsAndRollcallPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit, synthetic & real-bundle tests for UnlockGroupsAndRollcallPatch

package io.github.ryuuseiakira.locket.patches.locket.privacy

import app.morphe.patcher.patch.Option
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.assertValidSha1Footer
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.buildBundle
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.SyntheticFunction
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDecoder
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRelocator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcValidator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class UnlockGroupsAndRollcallPatchTest {

    @Test
    @Suppress("UNCHECKED_CAST")
    fun `patch metadata, options, validators, dependencies, and shared IDs are configured properly`() {
        assertEquals("Unlock Groups, Rollcall & Birthday", unlockGroupsAndRollcallPatch.name)
        assertFalse(unlockGroupsAndRollcallPatch.description.isNullOrBlank())
        assertEquals(Constants.CATEGORY_FEED_PRIVACY, unlockGroupsAndRollcallPatch.category)
        assertTrue(unlockGroupsAndRollcallPatch.default)

        val compat = unlockGroupsAndRollcallPatch.compatibility?.singleOrNull()
        assertEquals("com.locket.Locket", compat?.packageName)
        assertTrue(compat?.targets?.any { it.version == "1.247.3" } == true)
        assertTrue(compat?.targets?.any { it.version == "1.247.1" } == true)

        assertTrue(spoofSignaturePatch in unlockGroupsAndRollcallPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in unlockGroupsAndRollcallPatch.dependencies)

        assertEquals(
            setOf("groupsUserLimitCap", "clientMaxFriendsCap", "unlockBirthdayConfig"),
            unlockGroupsAndRollcallPatch.options.keys,
        )

        val groupCapOpt = checkNotNull(unlockGroupsAndRollcallPatch.options["groupsUserLimitCap"]) as Option<Int?>
        assertFalse(groupCapOpt.required)
        assertEquals(30, groupCapOpt.default)
        assertEquals(setOf(15, 30, 50, 100), groupCapOpt.values?.values?.toSet())
        assertTrue(groupCapOpt.validator(groupCapOpt, null))
        assertTrue(groupCapOpt.validator(groupCapOpt, 10))
        assertTrue(groupCapOpt.validator(groupCapOpt, 100))
        assertFalse(groupCapOpt.validator(groupCapOpt, 9))
        assertFalse(groupCapOpt.validator(groupCapOpt, 101))

        val friendsCapOpt = checkNotNull(unlockGroupsAndRollcallPatch.options["clientMaxFriendsCap"]) as Option<Int?>
        assertFalse(friendsCapOpt.required)
        assertEquals(50, friendsCapOpt.default)
        assertEquals(setOf(20, 50, 75, 100), friendsCapOpt.values?.values?.toSet())
        assertTrue(friendsCapOpt.validator(friendsCapOpt, null))
        assertTrue(friendsCapOpt.validator(friendsCapOpt, 20))
        assertTrue(friendsCapOpt.validator(friendsCapOpt, 100))
        assertFalse(friendsCapOpt.validator(friendsCapOpt, 19))
        assertFalse(friendsCapOpt.validator(friendsCapOpt, 101))

        val birthdayOpt = checkNotNull(unlockGroupsAndRollcallPatch.options["unlockBirthdayConfig"]) as Option<Boolean?>
        assertFalse(birthdayOpt.required)
        assertEquals(true, birthdayOpt.default)
        assertTrue(birthdayOpt.validator(birthdayOpt, null))
        assertTrue(birthdayOpt.validator(birthdayOpt, true))
        assertTrue(birthdayOpt.validator(birthdayOpt, false))

        assertEquals("unlock_groups_rollcall", PatchFeatureId.UNLOCK_GROUPS_ROLLCALL)
        assertEquals("groups_user_limit_cap", PatchOptionId.GROUPS_USER_LIMIT_CAP)
        assertEquals("client_max_friends_cap", PatchOptionId.CLIENT_MAX_FRIENDS_CAP)
        assertEquals("unlock_birthday_config", PatchOptionId.UNLOCK_BIRTHDAY_CONFIG)
    }

    @Test
    fun `UnlockGroupsAndRollcall guards all 8 getters cleanly on synthetic HBC v96 bundle`() {
        val strings = listOf(
            "groupsFeatureMode", "groups_feature_mode", "enabled",
            "groupsUserLimit", "groups_user_limit",
            "androidRollcallEnabled", "android_rollcall_enabled",
            "androidRollcallNotificationsV2Enabled", "android_rollcall_notifications_v2_enabled",
            "androidPrivacyChoicesSettingEnabled", "android_privacy_choices_setting_enabled",
            "androidUploadFailureNotificationEnabled", "android_upload_failure_notification_enabled",
            "maxFriendsCount", "max_friends_count",
            "getBirthdayFeatureConfig", "birthday_feature_config",
            "profile_menu", "prompt_interval", "show_frame",
            "__turboModuleProxy", "nativeModuleProxy", "RNFBConfigModule", "getConstants",
        )
        fun sid(s: String): Int = strings.indexOf(s).also { require(it >= 0) { "Missing $s" } }

        fun getterBody(vararg refStrings: String): ByteArray {
            val bytes = ArrayList<Byte>()
            for (ref in refStrings) {
                val id = sid(ref)
                bytes.add(HbcOpcodes.OP_LOAD_CONST_STRING)
                bytes.add(0)
                bytes.add((id and 0xff).toByte())
                bytes.add(((id ushr 8) and 0xff).toByte())
            }
            bytes.add(HbcOpcodes.OP_LOAD_CONST_FALSE)
            bytes.add(0)
            bytes.add(HbcOpcodes.OP_RET)
            bytes.add(0)
            return bytes.toByteArray()
        }

        val bundle = buildBundle(
            strings = strings,
            nonIdentifierStrings = setOf("RNFBConfigModule"),
            functions = listOf(
                SyntheticFunction(nameId = sid("groupsFeatureMode"), code = getterBody("groups_feature_mode", "enabled"), paramCount = 1, frameSize = 12),
                SyntheticFunction(nameId = sid("groupsUserLimit"), code = getterBody("groups_user_limit"), paramCount = 1, frameSize = 12),
                SyntheticFunction(nameId = sid("androidRollcallEnabled"), code = getterBody("android_rollcall_enabled"), paramCount = 1, frameSize = 12),
                SyntheticFunction(nameId = sid("androidRollcallNotificationsV2Enabled"), code = getterBody("android_rollcall_notifications_v2_enabled"), paramCount = 1, frameSize = 12),
                SyntheticFunction(nameId = sid("androidPrivacyChoicesSettingEnabled"), code = getterBody("android_privacy_choices_setting_enabled"), paramCount = 1, frameSize = 12),
                SyntheticFunction(nameId = sid("androidUploadFailureNotificationEnabled"), code = getterBody("android_upload_failure_notification_enabled"), paramCount = 1, frameSize = 12),
                SyntheticFunction(nameId = sid("maxFriendsCount"), code = getterBody("max_friends_count"), paramCount = 1, frameSize = 12),
                SyntheticFunction(nameId = sid("getBirthdayFeatureConfig"), code = getterBody("birthday_feature_config"), paramCount = 1, frameSize = 12),
            ),
        )

        val res = HermesPatcher.patch(bundle, HermesMutation.UnlockGroupsAndRollcall())
        assertValidSha1Footer(res.bytes)
        assertEquals(8, res.appliedSites.size, "Expected all 8 UnlockGroupsAndRollcall sites relocated.")

        val doc = HbcDocument.parse(res.bytes)
        for (site in res.appliedSites) {
            val meta = doc.readFunctionMeta(site.functionIndex)
            val code = doc.copySlice(meta.codeOffset, meta.codeSize)
            val exc = HbcRelocator.readExceptionHandlers(doc, meta)
            HbcValidator.validateFunction(doc, code, meta.frameSize, meta.highestReadCacheIndex, exc)
        }

        val groupsModeCode = doc.readFunctionMeta(0).let { doc.copySlice(it.codeOffset, it.codeSize) }
        assertTrue(
            HbcDecoder.containsAllStringRefs(groupsModeCode, listOf(sid("android_rollcall_enabled"), sid("enabled"))),
            "groupsFeatureMode stub must check android_rollcall_enabled and return 'enabled'.",
        )

        val birthdayCode = doc.readFunctionMeta(7).let { doc.copySlice(it.codeOffset, it.codeSize) }
        assertTrue(
            HbcDecoder.containsAllStringRefs(
                birthdayCode,
                listOf(
                    sid("android_rollcall_enabled"),
                    sid("birthday_feature_config"),
                    sid("profile_menu"),
                    sid("prompt_interval"),
                    sid("show_frame"),
                ),
            ),
            "getBirthdayFeatureConfig must enforce two-level guard and build { profile_menu, prompt_interval, show_frame }.",
        )
    }

    @Test
    fun `UnlockGroupsAndRollcall validates cleanly SOLO and composes in FWD and REV with Rollcall banner and streak mutations on real bundle`() {
        val rawBundle = HbcTestFixtures.requireRealBundle()

        val solo = HermesPatcher.patch(rawBundle, HermesMutation.UnlockGroupsAndRollcall())
        assertValidSha1Footer(solo.bytes)
        assertEquals(8, solo.appliedSites.size, "Expected 8 UnlockGroupsAndRollcall sites on real bundle.")
        val soloDoc = HbcDocument.parse(solo.bytes)
        for (fnIdx in solo.appliedSites.map { it.functionIndex }.distinct()) {
            val meta = soloDoc.readFunctionMeta(fnIdx)
            val code = soloDoc.copySlice(meta.codeOffset, meta.codeSize)
            val exc = HbcRelocator.readExceptionHandlers(soloDoc, meta)
            HbcValidator.validateFunction(soloDoc, code, meta.frameSize, meta.highestReadCacheIndex, exc)
        }

        val batch = listOf(
            HermesMutation.UnlockGroupsAndRollcall(),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidRollcallBannerHomeEnabledNow",
                configKey = "android_rollcall_banner_config",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidRollcallBannerProfileEnabledNow",
                configKey = "android_rollcall_banner_config",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
            HermesMutation.StreakNudgeSilencer(
                configKey = "streak_count",
                hideStreakCountersDefault = false,
                hideStreakCountersValueKey = "enableStreakRecord",
            ),
        )
        for (ordered in listOf(batch, batch.reversed())) {
            val res = HermesPatcher.patch(rawBundle, ordered)
            assertValidSha1Footer(res.bytes)
            assertEquals(12, res.appliedSites.size, "Expected 8 UnlockGroupsAndRollcall + 2 Rollcall banners + 2 StreakNudge sites.")
            val doc = HbcDocument.parse(res.bytes)
            for (fnIdx in res.appliedSites.map { it.functionIndex }.distinct()) {
                val meta = doc.readFunctionMeta(fnIdx)
                val code = doc.copySlice(meta.codeOffset, meta.codeSize)
                val exc = HbcRelocator.readExceptionHandlers(doc, meta)
                HbcValidator.validateFunction(doc, code, meta.frameSize, meta.highestReadCacheIndex, exc)
            }
        }
    }
}
