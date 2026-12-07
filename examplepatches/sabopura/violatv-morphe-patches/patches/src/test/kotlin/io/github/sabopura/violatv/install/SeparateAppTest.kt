package io.github.sabopura.violatv.install

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** The separate app's package name option takes only a name Android installs, other than Twitch's. */
class SeparateAppTest {
    @Test
    fun aPackageNameAndroidWouldRefuseIsNotTaken() {
        assertTrue(packageNameFits("tv.twitch.android.app.violatv"))
        assertTrue(packageNameFits("a." + "b".repeat(221)))
        // Android installs no package name longer than 223 characters (QA 1.1.0, R1a-10).
        assertFalse(packageNameFits("a." + "b".repeat(222)))
        assertFalse(packageNameFits("tv.twitch.android.app"))
        assertFalse(packageNameFits("violatv"))
        assertFalse(packageNameFits("Tv.Twitch.ViolaTV"))
        assertFalse(packageNameFits(null))
    }
}
