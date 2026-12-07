// patches/src/test/kotlin/app/zaxor/patches/locket/LocketFuncAudit126KotlinTest.kt
// Kotlin / kotlin.test (JVM 11) / Functional regression suite for LCK-FUNC-126 Kotlin & Hermes fixes

package app.zaxor.patches.locket

import app.zaxor.patches.locket.gold.unlockGoldPatch
import app.zaxor.patches.locket.misc.ghostFriendsRadarPatch
import app.zaxor.patches.locket.privacy.localFriendMutePatch
import app.zaxor.patches.locket.shared.HbcTestFixtures
import app.zaxor.patches.locket.shared.SyntheticFunction
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.hermes.HermesPatcher
import app.zaxor.patches.locket.shared.hermes.Wave2FeaturesRewriter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LocketFuncAudit126KotlinTest {

    @Test
    fun `Wave2FeaturesRewriter preserves Regional Indicator flag pairs and pipe delimiters matching Java parser`() {
        val parsed = Wave2FeaturesRewriter.parseEmojiCodePoints("🇻🇳|🇺🇸 🇯🇵,❤️🔥")
        assertEquals(5, parsed.size, "Flag pairs must not split into separate Regional Indicator codepoints.")
        assertEquals(listOf(0x1F1FB, 0x1F1F3), parsed[0].toList())
        assertEquals(listOf(0x1F1FA, 0x1F1F8), parsed[1].toList())
        assertEquals(listOf(0x1F1EF, 0x1F1F5), parsed[2].toList())
        assertEquals(listOf(0x2764, 0xFE0F), parsed[3].toList())
        assertEquals(listOf(0x1F525), parsed[4].toList())
    }

    @Test
    fun `GhostFriendsRadarPatch declares localFriendMutePatch dependency so friend directory syncs standalone`() {
        assertTrue(
            ghostFriendsRadarPatch.dependencies.contains(localFriendMutePatch),
            "ghostFriendsRadarPatch must depend on localFriendMutePatch for FriendDirectorySync.",
        )
    }

    @Test
    fun `UnlockGoldPatch description does not falsely advertise Year of the Horse icon`() {
        val desc = unlockGoldPatch.description.orEmpty()
        assertFalse(
            desc.contains("Horse", ignoreCase = true),
            "UnlockGoldPatch must not claim Year of the Horse icon (owned by Native UX Polish Pack / App Icon Studio).",
        )
    }

    @Test
    fun `KeepDeletedMoments rewrites both deletedMoments mutators with own-author passthrough`() {
        val strings = listOf(
            "",
            "deletedMoments",
            "moments",
            "splice",
            "user",
            "authUserId",
            "deletedMessageUids",
            "__turboModuleProxy",
            "nativeModuleProxy",
            "RNFBConfigModule",
            "getConstants",
        )
        fun sid(s: String) = strings.indexOf(s)
        fun u16(v: Int) = byteArrayOf((v and 0xFF).toByte(), ((v ushr 8) and 0xFF).toByte())

        // Synthetic History reducer mutator matching real Locket FN#43658 / FN#43660 structure.
        val body = byteArrayOf(
            HbcOpcodes.OP_CREATE_ENVIRONMENT, 0,
            HbcOpcodes.OP_LOAD_PARAM, 4, 1,
            HbcOpcodes.OP_GET_ENVIRONMENT, 1, 0,
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 2, 1, 0,
            HbcOpcodes.OP_GET_BY_ID, 5, 2, 0, *u16(sid("deletedMoments")),
            HbcOpcodes.OP_GET_BY_ID, 3, 2, 1, *u16(sid("moments")),
            HbcOpcodes.OP_GET_BY_ID, 6, 5, 2, *u16(sid("splice")),
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0,
            HbcOpcodes.OP_RET, 0,
        )
        val bundle = HbcTestFixtures.buildBundle(
            strings = strings,
            functions = listOf(
                SyntheticFunction(sid(""), body, paramCount = 2, frameSize = 14),
                SyntheticFunction(sid(""), body, paramCount = 2, frameSize = 14),
            ),
        )
        val res = HermesPatcher.patch(bundle, HermesMutation.KeepDeletedMoments())
        assertEquals(2, res.appliedSites.size, "Expected both deletedMoments mutators to be patched.")
    }
}
