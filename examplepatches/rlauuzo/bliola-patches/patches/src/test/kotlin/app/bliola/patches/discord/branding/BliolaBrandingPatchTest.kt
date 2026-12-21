// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.patches.discord.branding

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class BliolaBrandingPatchTest {
    @Test
    fun `bundles every declared branding resource and defaults to opt-in`() {
        assertFalse(useBliolaIconsPatch.default)

        BRANDING_RESOURCES.forEach { group ->
            group.resources.forEach { file ->
                val path = "/$BRANDING_RESOURCE_DIR/${group.resourceDirectoryName}/$file"
                val stream = javaClass.getResourceAsStream(path)
                assertNotNull(stream, "Missing bundled branding resource: $path")
                assertTrue(stream.use { it.readBytes().isNotEmpty() }, "Empty branding resource: $path")
            }
        }
    }
}
