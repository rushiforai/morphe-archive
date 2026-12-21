// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.sharing

import app.bliola.extension.discord.phoenix.FakeDiscord
import app.bliola.extension.discord.settings.Applies
import app.bliola.extension.discord.settings.SwitchBoard
import kotlin.test.Test
import kotlin.test.assertEquals
import org.json.JSONObject
import org.junit.BeforeClass

class ShareMediaTest {
    private fun experiments(assignments: String) = """{"assignments":{"1":{"5":{"evaluation_id":"a","assignments":$assignments}}}}"""

    /** The assignments Phoenix gets for the unit of [experiments]. */
    private fun assignments(experiments: JSONObject) =
        experiments.getJSONObject("assignments").getJSONObject("1").getJSONObject("5").getJSONArray("assignments").toString()

    @Test
    fun `turns the link variant Discord assigned at login into the file variant`() {
        val ready = FakeDiscord.received("READY", """{"apex_experiments":${experiments("[[3242890171,0,2,7,0],[111,0,0,3]]")}}""")

        assertEquals("[[3242890171,1,2,7],[111,0,0,3]]", assignments(ready.getJSONObject("apex_experiments")))
    }

    @Test
    fun `adds the file variant when Discord left the unit out of the experiment`() {
        val fetched = FakeDiscord.response("https://discord.com/api/v9/apex/experiments?surface=2", experiments("[[111,0,0,3]]"))

        assertEquals("[[111,0,0,3],[3242890171,1,0,0]]", assignments(fetched))
    }

    companion object {
        @BeforeClass
        @JvmStatic
        fun install() {
            FakeDiscord.install()
            val board = SwitchBoard(read = { null }, write = { _, _ -> }, refresh = { })
            shareMediaAsFile(board.add("shareMediaAsFile", "Sharing", "Share media as file", "", default = true, Applies.AFTER_RESTART))
        }
    }
}
