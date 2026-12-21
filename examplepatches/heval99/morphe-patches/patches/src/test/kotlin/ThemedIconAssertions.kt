import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import java.io.File

/**
 * Themed icon (2026-12-19 pilot): each listed decoded adaptive icon (a file name such as `ic_launcher.xml` in a
 * `mipmap-anydpi*` folder; the decoder drops `-v26` when the app's minSdk is 26 or higher) gained exactly one
 * `<monochrome>` layer that reuses its foreground [drawable], and still has that foreground.
 */
internal fun assertThemedIcon(workDir: File, drawable: String, vararg icons: String) {
    for (icon in icons) {
        val file = workDir.walkTopDown().singleOrNull {
            it.isFile && it.name == icon && it.parentFile.name.startsWith("mipmap-anydpi") && it.parentFile.parentFile.name == "res"
        } ?: error("res/mipmap-anydpi*/$icon was not decoded under $workDir: " +
            workDir.walkTopDown().filter { it.parentFile?.name?.startsWith("mipmap") == true }.map { it.invariantSeparatorsPath }.take(10).toList())
        val text = file.readText()
        assertEquals(1, Regex("<monochrome\\b").findAll(text).count(), "$icon: one monochrome layer\n$text")
        assertTrue(Regex("""<monochrome\b[^>]*android:drawable="$drawable"""").containsMatchIn(text), "$icon: monochrome uses $drawable\n$text")
        assertTrue(Regex("""<foreground\b[^>]*android:drawable="$drawable"""").containsMatchIn(text), "$icon: foreground kept\n$text")
    }
}
