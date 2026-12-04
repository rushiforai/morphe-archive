package app.docbt.patched_up.kleinanzeigen.notifications

import app.morphe.patcher.patch.PatchException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FilterNotificationsLogicTest {

    private fun defaults(additional: List<String> = emptyList()) = blockedTypes(
        savedSearch = true,
        priceChange = true,
        favoriteUpdates = true,
        followedUsers = true,
        additional = additional,
    )

    @Test
    fun `default options block exactly the known unwanted types`() {
        assertEquals(
            listOf(
                "SAVED_SEARCH",
                "FOLLOW_AD",
                "FOLLOW_AD_LIVE_SINCE_14_DAYS",
                "FOLLOW_AD_DESCRIPTION_CHANGED",
                "FOLLOW_AD_IMAGE_ADDED",
                "FOLLOW_USER",
            ),
            defaults(),
        )
    }

    @Test
    fun `personal messages, generic pushes and transaction feedback are never in the block list`() {
        val types = defaults()
        for (allowed in listOf("CONVERSATION", "CONVERSATION_RELOAD", "GENERIC_PUSH", "TRANSACTION_RATING_REVIEW")) {
            assertFalse(allowed in types, "$allowed must pass")
        }
    }

    @Test
    fun `options can be disabled individually`() {
        val onlySavedSearch = blockedTypes(true, false, false, false, emptyList())
        assertEquals(listOf("SAVED_SEARCH"), onlySavedSearch)
        assertTrue(blockedTypes(false, false, false, false, emptyList()).isEmpty())
    }

    @Test
    fun `additional types are parsed, trimmed and deduplicated`() {
        assertEquals(emptyList(), parseAdditionalTypes(null))
        assertEquals(emptyList(), parseAdditionalTypes("  "))
        assertEquals(listOf("TYPE_A", "TYPE_B"), parseAdditionalTypes(" TYPE_A , TYPE_B "))
        assertEquals(defaults() + "TYPE_A", defaults(listOf("TYPE_A", "SAVED_SEARCH")))
    }

    @Test
    fun `invalid additional types are rejected`() {
        assertFailsWith<PatchException> { parseAdditionalTypes("saved_search") }
        assertFailsWith<PatchException> { parseAdditionalTypes("TYPE_A;TYPE_B") }
        assertFailsWith<PatchException> { parseAdditionalTypes("TYPE\"A") }
    }

    @Test
    fun `personal message types cannot be blocked via additional types`() {
        assertFailsWith<PatchException> { parseAdditionalTypes("CONVERSATION") }
        assertFailsWith<PatchException> { parseAdditionalTypes("TYPE_A,CONVERSATION_RELOAD") }
    }

    private fun smali(types: List<String> = defaults(), recommendations: Boolean = true, log: Boolean = true) =
        buildDisplayerFilterSmali(
            s = 7,
            t = 8,
            model = 13,
            activityField = "Lx/b;->b:Ljava/lang/String;",
            urlField = "Lx/b;->f:Ljava/lang/String;",
            types = types,
            blockRecommendations = recommendations,
            log = log,
        )

    @Test
    fun `null activity falls through to the original path`() {
        val lines = smali().lines()
        assertEquals("iget-object v7, v13, Lx/b;->b:Ljava/lang/String;", lines[0])
        assertEquals("if-eqz v7, :filter_pass", lines[1])
        assertEquals(":filter_pass", lines.last())
    }

    @Test
    fun `every blocked type is an exact equals check and unknown types reach filter_pass`() {
        val code = smali()
        for (type in defaults()) {
            assertTrue(code.contains("const-string v8, \"$type\"\ninvoke-virtual {v8, v7}, Ljava/lang/String;->equals"))
        }
        assertFalse(code.contains("\"CONVERSATION\""))
        // Only the explicit block label leaves to filter_exit; the fall-through after all checks is filter_pass.
        assertEquals(1, Regex("goto :filter_exit").findAll(code).count())
        assertTrue(code.contains("goto :filter_pass\n:filter_block"))
    }

    @Test
    fun `recommendation check requires GENERIC_PUSH and the recommendation url`() {
        val code = smali()
        assertTrue(code.contains("const-string v8, \"GENERIC_PUSH\""))
        assertTrue(code.contains("if-eqz v8, :filter_pass\niget-object v7, v13, Lx/b;->f:Ljava/lang/String;"))
        assertTrue(code.contains("const-string v8, \"/empfehlungen\""))
        assertFalse(smali(recommendations = false).contains("GENERIC_PUSH"))
    }

    private fun entry(
        requirePayload: Boolean = true,
        braze: Boolean = false,
        types: List<String> = defaults(),
        recommendations: Boolean = true,
        logType: Boolean = false,
    ) = buildEntryFilterSmali(
        intent = 8,
        b = 0,
        s = 1,
        t = 2,
        types = types,
        blockRecommendations = recommendations,
        requireNotificationPayload = requirePayload,
        blockBrazeDisplay = braze,
        logType = logType,
        logBlock = true,
    )

    @Test
    fun `entry filter passes messages without extras and only returns on the block label`() {
        val lines = entry().lines()
        assertEquals("move-object/from16 v0, v8", lines[0])
        assertEquals("if-eqz v0, :entry_pass", lines[3])
        assertEquals(":entry_pass", lines.last())
        assertEquals(1, lines.count { it == "return-void" })
        assertEquals(lines.indexOf(":entry_block"), lines.indexOf("return-void") - 4)
    }

    @Test
    fun `entry filter in normal mode only acts on firebase notification payloads`() {
        val code = entry()
        assertTrue(code.contains("const-string v2, \"gcm.n.e\""))
        assertTrue(code.contains("const-string v2, \"gcm.notification.e\""))
        // Data messages (no payload marker) leave before the activity is even read.
        assertTrue(code.indexOf("gcm.notification.e") < code.indexOf("\"activity\""))
        assertFalse(entry(requirePayload = false).contains("gcm.n.e"))
    }

    @Test
    fun `entry filter checks exact types and never personal messages`() {
        val code = entry(requirePayload = false)
        for (type in defaults()) {
            assertTrue(code.contains("const-string v2, \"$type\"\ninvoke-virtual {v2, v1}, Ljava/lang/String;->equals"))
        }
        assertFalse(code.contains("\"CONVERSATION\""))
        assertTrue(code.contains("const-string v2, \"url\""))
        assertTrue(code.contains("const-string v2, \"generic_url\""))
    }

    @Test
    fun `entry braze fallback blocks only displayable braze pushes`() {
        val code = entry(braze = true, types = emptyList(), recommendations = false)
        assertTrue(code.contains("const-string v2, \"_ab\""))
        assertTrue(code.contains("const-string v2, \"t\""))
        assertTrue(code.contains("const-string v2, \"a\""))
        assertFalse(code.contains("\"activity\""))
        assertFalse(entry().contains("\"_ab\""))
    }

    @Test
    fun `entry filter logs the type only in fallback mode`() {
        assertEquals(1, Regex("Landroid/util/Log;->i").findAll(entry()).count())
        assertEquals(2, Regex("Landroid/util/Log;->i").findAll(entry(requirePayload = false, logType = true)).count())
    }

    @Test
    fun `logging writes only the type and a fixed marker`() {
        val code = smali()
        assertEquals(2, Regex("Landroid/util/Log;->i").findAll(code).count())
        assertFalse(smali(log = false).contains("Landroid/util/Log"))
    }
}
