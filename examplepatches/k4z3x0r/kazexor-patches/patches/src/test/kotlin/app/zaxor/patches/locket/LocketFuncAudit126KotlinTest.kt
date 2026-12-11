// patches/src/test/kotlin/app/zaxor/patches/locket/LocketFuncAudit126KotlinTest.kt
// Kotlin / kotlin.test (JVM 11) / Functional regression suite for LCK-FUNC-126 & clean-room Wave 9 Hermes rewriters

package app.zaxor.patches.locket

import app.zaxor.patches.locket.misc.ghostFriendsRadarPatch
import app.zaxor.patches.locket.privacy.localFriendMutePatch
import app.zaxor.patches.locket.shared.HbcTestFixtures
import app.zaxor.patches.locket.shared.SyntheticFunction
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.hermes.HermesPatcher
import app.zaxor.patches.locket.shared.hermes.Wave2FeaturesRewriter
import app.zaxor.patches.locket.shared.hermes.Wave9HermesRewriter
import kotlin.test.Test
import kotlin.test.assertEquals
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
    fun `ShowEmailLogin guards androidAuthConfig cleanly and KeepDeletedMoments is absent from HermesMutation`() {
        val declaredNames = HermesMutation::class.java.declaredClasses.map { it.simpleName }.toSet()
        assertTrue("KeepDeletedMoments" !in declaredNames, "Section-19 forbidden KeepDeletedMoments must remain absent.")

        val defaultEmailConfig = """{"sign_in_auth_type_config": "email_primary_phone_secondary", "create_account_auth_type_config": "email"}"""
        val strings = listOf(
            "androidAuthConfig",
            "android_auth_config",
            defaultEmailConfig,
            "__turboModuleProxy",
            "nativeModuleProxy",
            "RNFBConfigModule",
            "getConstants",
        )
        fun sid(s: String) = strings.indexOf(s)
        fun u16(v: Int) = byteArrayOf((v and 0xFF).toByte(), ((v ushr 8) and 0xFF).toByte())

        val body = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_STRING, 0, *u16(sid("android_auth_config")),
            HbcOpcodes.OP_RET, 0,
        )
        val bundle = HbcTestFixtures.buildBundle(
            strings = strings,
            functions = listOf(
                SyntheticFunction(sid("androidAuthConfig"), body, paramCount = 1, frameSize = 8),
            ),
        )
        val res = HermesPatcher.patch(bundle, HermesMutation.ShowEmailLogin())
        assertEquals(1, res.appliedSites.size, "Expected androidAuthConfig to be guarded cleanly.")
    }

    @Test
    fun `Wave9HermesRewriter palette tuple encoder packs u16 gold and white IDs deterministically`() {
        val tuple = Wave9HermesRewriter.encodeGoldPaletteTuple(goldStringId = 0x1234, whiteStringId = 0x5678)
        assertEquals(11, tuple.size)
        assertEquals(0x51.toByte(), tuple[0])
        assertEquals(0x34.toByte(), tuple[1])
        assertEquals(0x12.toByte(), tuple[2])
        assertEquals(0x78.toByte(), tuple[5])
        assertEquals(0x56.toByte(), tuple[6])
        assertEquals(0x34.toByte(), tuple[7])
        assertEquals(0x12.toByte(), tuple[8])
    }
}
