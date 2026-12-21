package app.template.patches.runna

import app.template.patches.runna.premium.parseResponseRewriteSpec
import app.template.patches.runna.shared.RUNNA_SHARE_OVERLAY_OPTIONS
import app.template.patches.runna.shared.parseStringOverrideSpec
import app.template.patches.shared.sha256Hex
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RunnaCustomisationOptionsTest {

    @Test
    fun `response rewrite spec strips comments and empty entries`() {
        val parsed = parseResponseRewriteSpec(
            "\"isLocked\":true|\"isLocked\":false ; ; broken; " +
                "\"lockedType\":\"FREE_TRIAL_LOCKED\"|\"lockedType\":\"NOT_LOCKED\"",
        )
        assertEquals(
            listOf(
                "\"isLocked\":true" to "\"isLocked\":false",
                "\"lockedType\":\"FREE_TRIAL_LOCKED\"" to "\"lockedType\":\"NOT_LOCKED\"",
            ),
            parsed,
        )
    }

    @Test
    fun `string override spec supports comments and drops identity pairs`() {
        val parsed = parseStringOverrideSpec(
            """
            # comment
            old|new
            same|same
            ignored-without-separator
            """.trimIndent(),
        )
        assertEquals(setOf("old" to "new"), parsed)
    }

    @Test
    fun `raw input hashing is stable`() {
        assertEquals(
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
            "abc".toByteArray().sha256Hex(),
        )
    }

    @Test
    fun `all four share overlay options map to raw resources`() {
        assertEquals(
            setOf("shareGradient", "shareParkrun", "shareLogo", "shareLogoMono"),
            RUNNA_SHARE_OVERLAY_OPTIONS.keys,
        )
        assertTrue(RUNNA_SHARE_OVERLAY_OPTIONS.values.all { it.startsWith("res/raw/") })
    }
}
