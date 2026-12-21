// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.patches.discord.misc.phoenix

import kotlin.test.Test
import kotlin.test.assertContains

class PhoenixBridgePatchTest {
    @Test
    fun `bundles the names phoenix-runtime uses`() {
        assertContains(runtimeNames(), "Networking.request")
    }
}
