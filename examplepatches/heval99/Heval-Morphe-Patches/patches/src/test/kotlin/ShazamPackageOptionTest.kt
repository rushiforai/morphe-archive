import app.morphe.patcher.patch.PatchException
import app.template.patches.shazam.misc.openin.resolvePackage
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

// The package options of "Open in Morphe YouTube apps" (GitHub #48: Manager kept the value twice, on two lines).
class ShazamPackageOptionTest {

    @Test
    fun `empty or blank values fall back to the default`() {
        assertEquals("com.spotify.music", resolvePackage("Spotify package", null, "com.spotify.music"))
        assertEquals("com.spotify.music", resolvePackage("Spotify package", " \n\t ", "com.spotify.music"))
        assertNull(resolvePackage("Spotify package", "", null))
    }

    @Test
    fun `surrounding whitespace and the same package repeated on several lines are accepted`() {
        assertEquals("app.myspoti.stable", resolvePackage("Spotify package", "  app.myspoti.stable \n", null))
        assertEquals("app.myspoti.stable", resolvePackage("Spotify package", "app.myspoti.stable\napp.myspoti.stable", null))
        assertEquals("app.myspoti.stable", resolvePackage("Spotify package", "app.myspoti.stable\r\n app.myspoti.stable\n", null))
        // No-break spaces from a paste or keyboard, as trim() removed them before.
        assertEquals("app.myspoti.stable", resolvePackage("Spotify package", "app.myspoti.stable ", null))
        assertEquals("com.spotify.music", resolvePackage("Spotify package", "  ", "com.spotify.music"))
    }

    @Test
    fun `different values on several lines are rejected with a clear message`() {
        val error = assertThrows<PatchException> {
            resolvePackage("Spotify package", "app.myspoti.stable\napp.myspoti.stabl", null)
        }
        assertTrue("more than one value" in error.message!!, error.message)
        assertTrue("app.myspoti.stable, app.myspoti.stabl" in error.message!!, error.message)
    }

    @Test
    fun `a single invalid name is still rejected`() {
        val error = assertThrows<PatchException> { resolvePackage("Spotify package", "myspoti", null) }
        assertTrue("not a valid package name" in error.message!!, error.message)
    }
}
