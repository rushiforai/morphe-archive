package app.crimera.patches.newx.misc.updates

import app.crimera.patches.newx.misc.clone.clonePatch
import app.morphe.patcher.patch.ApkArchitecture
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.PatchAvailability
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class AppUpdatesAndClonePatchTest {
    @Test
    fun `clonePatch defaults use X Enhanced package and label and stay unavailable on Mount`() {
        assertEquals("NewX: Clone", clonePatch.name)
        assertEquals("com.twitter.android.xenhanced", clonePatch.options["packageName"]?.default)
        assertEquals("X Enhanced", clonePatch.options["appName"]?.default)
        assertEquals(
            PatchAvailability.UNAVAILABLE,
            clonePatch.availability?.resolve(InstallerType.MOUNT, ApkArchitecture.ARM64_V8A),
        )
    }

    @Test
    @Suppress("UNCHECKED_CAST")
    fun `newXAppUpdatesPatch metadata and feed URL validator enforce HTTPS`() {
        assertEquals("NewX: App updates", newXAppUpdatesPatch.name)
        assertTrue(newXAppUpdatesPatch.default)
        assertEquals(
            PatchAvailability.ENABLED,
            newXAppUpdatesPatch.availability?.resolve(InstallerType.STANDARD, ApkArchitecture.ARM64_V8A),
        )
        assertEquals(
            PatchAvailability.ENABLED,
            newXAppUpdatesPatch.availability?.resolve(InstallerType.MOUNT, ApkArchitecture.ARM64_V8A),
        )

        val feedOption = newXAppUpdatesPatch.options["defaultUpdateFeedUrl"] as? Option<String?>
        assertNotNull(feedOption)
        assertEquals("", feedOption.default)
        val validator = requireNotNull(feedOption.validator)
        assertTrue(validator(feedOption, ""))
        assertTrue(validator(feedOption, "   "))
        assertTrue(validator(feedOption, "https://updates.example.com/update.json"))
        assertFalse(validator(feedOption, "http://updates.example.com/update.json"))
    }
}
