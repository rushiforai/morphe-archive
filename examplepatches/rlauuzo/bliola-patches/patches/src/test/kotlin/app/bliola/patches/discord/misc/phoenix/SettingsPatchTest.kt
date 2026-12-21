// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.patches.discord.misc.phoenix

import kotlin.test.Test
import kotlin.test.assertEquals

class SettingsPatchTest {
    @Test
    fun `emits addSwitch call and feature invocation with expected descriptor and registers`() {
        val smali = switchedFeatureCall(
            group = "Chat",
            feature = SwitchedFeature(
                label = "Hide reactions",
                description = "Hides the reactions on messages.",
                feature = "layout/Layout;->hideReactions",
                applies = Applies.AFTER_RESTART,
                default = false
            )
        )

        assertEquals(
            """
                const-string v0, "hideReactions"
                const-string v1, "Chat"
                const-string v2, "Hide reactions"
                const-string v3, "Hides the reactions on messages."
                const/4 v4, 0x0
                sget-object v5, Lapp/bliola/extension/discord/settings/Applies;->AFTER_RESTART:Lapp/bliola/extension/discord/settings/Applies;
                invoke-static/range { v0 .. v5 }, Lapp/bliola/extension/discord/settings/Settings;->addSwitch(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZLapp/bliola/extension/discord/settings/Applies;)Lapp/bliola/extension/discord/settings/Switch;
                move-result-object v0
                invoke-static { v0 }, Lapp/bliola/extension/discord/layout/Layout;->hideReactions(Lapp/bliola/extension/discord/settings/Switch;)V
            """.trimIndent(),
            smali
        )
    }

    @Test
    fun `escapes quotes and backslashes in smali string literals`() {
        val smali = switchedFeatureCall(
            group = """Group "A"""",
            feature = SwitchedFeature(
                label = """Label \ "1"""",
                description = "Desc",
                feature = "layout/Layout;->hideGiftButton",
                applies = Applies.AT_ONCE,
                default = true
            )
        )

        val lines = smali.lines()
        assertEquals("""const-string v1, "Group \"A\""""", lines[1])
        assertEquals("""const-string v2, "Label \\ \"1\""""", lines[2])
        assertEquals("const/4 v4, 0x1", lines[4])
        assertEquals(
            "sget-object v5, Lapp/bliola/extension/discord/settings/Applies;->AT_ONCE:Lapp/bliola/extension/discord/settings/Applies;",
            lines[5]
        )
    }
}
