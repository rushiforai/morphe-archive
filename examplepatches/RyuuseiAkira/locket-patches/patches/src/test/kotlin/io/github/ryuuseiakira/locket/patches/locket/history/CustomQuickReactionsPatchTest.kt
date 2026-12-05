// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/history/CustomQuickReactionsPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for CustomQuickReactionsPatch

package io.github.ryuuseiakira.locket.patches.locket.history

import app.morphe.patcher.patch.Option
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CustomQuickReactionsPatchTest {
    @Test
    @Suppress("UNCHECKED_CAST")
    fun `patch metadata, defaults, options, and emoji validator are configured properly`() {
        assertEquals("Custom quick reactions", customQuickReactionsPatch.name)
        assertTrue(customQuickReactionsPatch.default)
        assertEquals("com.locket.Locket", customQuickReactionsPatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in customQuickReactionsPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in customQuickReactionsPatch.dependencies)
        assertEquals(setOf("emojis", "pinOrder"), customQuickReactionsPatch.options.keys)
        assertEquals("❤️ 🔥 😂 😭 💀", customQuickReactionsPatch.options["emojis"]?.default)
        assertEquals(true, customQuickReactionsPatch.options["pinOrder"]?.default)

        val emojisOption = customQuickReactionsPatch.options["emojis"] as Option<String>
        assertTrue(emojisOption.validator(emojisOption, "❤️ 🔥 😂 😭 💀"))
        assertTrue(emojisOption.validator(emojisOption, "🔥,💀,😭,💯,🫶"))
        assertFalse(emojisOption.validator(emojisOption, "   "))
        assertFalse(emojisOption.validator(emojisOption, "1 2 3 4 5 6 7 8 9 10"))
    }
}
