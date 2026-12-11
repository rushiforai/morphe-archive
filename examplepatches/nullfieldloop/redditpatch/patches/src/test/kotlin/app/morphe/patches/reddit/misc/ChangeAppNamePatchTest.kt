/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.patches.reddit.misc

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ChangeAppNamePatchTest {
    @Test
    fun `patch is opt-in with independent app-name and package-name options`() {
        assertEquals("Change app name", changeAppNamePatch.name)
        assertFalse(changeAppNamePatch.default, "Change app name patch must be opt-in (default = false)")
        assertNotNull(changeAppNamePatch.options["app-name"])
        assertNotNull(changeAppNamePatch.options["package-name"])
    }

    @Test
    fun `package name regex accepts valid Android package names and rejects invalid ones`() {
        assertTrue("com.reddit.frontpage.rif".matches(PACKAGE_NAME_REGEX))
        assertTrue("app.morphe.reddit_clone".matches(PACKAGE_NAME_REGEX))
        assertFalse("invalid".matches(PACKAGE_NAME_REGEX))
        assertFalse("com.123bad.pkg".matches(PACKAGE_NAME_REGEX))
        assertFalse("com.reddit..rif".matches(PACKAGE_NAME_REGEX))
    }
}
