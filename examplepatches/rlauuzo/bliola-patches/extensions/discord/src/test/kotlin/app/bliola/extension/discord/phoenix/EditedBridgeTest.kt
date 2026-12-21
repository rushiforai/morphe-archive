// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.phoenix

import app.reseam.discord.phoenix.host.Host
import app.reseam.discord.phoenix.host.MediaTranscoder
import com.discord.nativeapp.leyline.bridge.WasmRuntime
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.junit.BeforeClass

class EditedBridgeTest {
    private class FakeBridge : WasmRuntime.Bridge {
        val invoked = mutableListOf<ByteArray>()

        override fun invoke(frame: ByteArray): ByteArray? {
            invoked += frame
            return null
        }

        override fun applyOps(ops: ByteArray, length: Int) {}

        override fun log(level: Int, message: String) {}

        override fun turnFailed() {}
    }

    @Test
    fun `answers a call a feature takes and keeps it from Discord`() {
        val call = FakeDiscord.phoenixCall(MediaTranscoder.TempFiles, MediaTranscoder.TempFiles())
        val discord = FakeBridge()

        val reply = EditedBridge(discord).invoke(call)

        assertNotNull(reply)
        assertTrue(discord.invoked.isEmpty())
    }

    companion object {
        @BeforeClass
        @JvmStatic
        fun takeTempFiles() {
            FakeDiscord.install()
            // No feature uses this call, so taking it for the whole test run changes no other test.
            Host.take(MediaTranscoder.TempFiles) { true }
        }
    }
}
