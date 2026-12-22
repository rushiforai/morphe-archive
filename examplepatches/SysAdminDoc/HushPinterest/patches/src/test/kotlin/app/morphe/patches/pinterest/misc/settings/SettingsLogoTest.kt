/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b23e5e6 (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 */
package app.morphe.patches.pinterest.misc.settings

import app.morphe.patcher.patch.PatchException
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import javax.imageio.ImageIO

/**
 * The settings header's logo ships with the settings patch: one square PNG with clear corners, written
 * into res/drawable-nodpi under the name the extension's SettingsHeader looks up.
 */
class SettingsLogoTest {
    @get:Rule val folder = TemporaryFolder()

    @Test
    fun theLogoComesWithThePatch() {
        val files = settingsPictureFiles()
        assertEquals(listOf("drawable-nodpi/hushpinterest_settings_logo.png"), files.keys.toList())
        val image = ImageIO.read(files.values.single().inputStream())
        assertEquals("44 dp at 4x, with room to spare", 256, image.width)
        assertEquals("square", image.width, image.height)
        assertTrue("has alpha", image.colorModel.hasAlpha())
        for ((x, y) in listOf(0 to 0, 255 to 0, 0 to 255, 255 to 255)) {
            assertEquals("clear corner at $x,$y", 0, image.getRGB(x, y) ushr 24)
        }
        // The ring around the H, at its left edge, is Pinterest red.
        val ring = image.getRGB(20, 128)
        val red = ring shr 16 and 0xFF
        assertTrue("the ring is red", red > (ring shr 8 and 0xFF) + 100 && red > (ring and 0xFF) + 100)
    }

    @Test
    fun theNameIsTheOneSettingsHeaderLooksUp() {
        val header = File(
            app.morphe.RepoFiles.root,
            "extensions/pinterest/src/main/java/app/hushpinterest/extension/pinterest/settings/SettingsHeader.java",
        ).readText()
        assertTrue(header.contains("LOGO = \"$SETTINGS_LOGO\""))
    }

    @Test
    fun theLogoGoesIntoDrawableNodpi() {
        val res = folder.newFolder("res")
        addSettingsPictures(res)
        val logo = File(res, "drawable-nodpi/$SETTINGS_LOGO.png")
        assertTrue("written", logo.isFile)
        assertArrayEquals(settingsPictureFiles().values.single(), logo.readBytes())
    }

    @Test
    fun aLogoAlreadyThereIsRefusedBeforeAnythingChanges() {
        val res = folder.newFolder("res")
        val there = File(res, "drawable-nodpi/$SETTINGS_LOGO.png").apply { parentFile.mkdirs(); writeBytes(byteArrayOf(1, 2, 3)) }
        val refusal = assertThrows(PatchException::class.java) { addSettingsPictures(res) }
        assertTrue(refusal.message.orEmpty(), refusal.message.orEmpty().contains("already there"))
        assertArrayEquals(byteArrayOf(1, 2, 3), there.readBytes())
    }
}
