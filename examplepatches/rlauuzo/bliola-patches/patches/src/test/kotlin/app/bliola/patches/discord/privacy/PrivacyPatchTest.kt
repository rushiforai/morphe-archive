// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.patches.discord.privacy

import kotlin.test.Test
import kotlin.test.assertEquals

class PrivacyPatchTest {
    @Test
    fun `emits invoke-static for low registers and invoke-static range for high registers`() {
        assertEquals(
            """
                invoke-static { v0 }, Lapp/bliola/extension/discord/privacy/Privacy;->filterCrashDsn(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v0
            """.trimIndent(),
            filterCrashDsnCall(0)
        )

        assertEquals(
            """
                invoke-static/range { v16 .. v16 }, Lapp/bliola/extension/discord/privacy/Privacy;->filterCrashDsn(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v16
            """.trimIndent(),
            filterCrashDsnCall(16)
        )
    }
}
