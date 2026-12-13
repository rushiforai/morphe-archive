package dev.jason.gboardpatches.patches.gboard.features.customtheme

import com.google.gson.JsonParser
import java.io.ByteArrayInputStream
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import java.util.zip.ZipInputStream
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardCustomThemeAssetsPatchTest {
    private val root = Path.of("src/main/resources/custom-theme-assets")

    @Test
    fun `mpp embeds catalog and bundled packs but not remote preview images`() {
        val files = Files.walk(root).use { paths ->
            paths.filter(Files::isRegularFile)
                .map { path -> root.relativize(path).toString().replace('\\', '/') }
                .sorted()
                .toList()
        }

        // penguin-glass.zip is a private local file and may be absent.
        assertEquals(
            listOf("catalog.json", "packs/penguin-lila.zip"),
            files.filter { file -> file != "packs/penguin-glass.zip" },
        )
        assertFalse(Files.exists(root.resolve("previews")))
        val source = Files.readString(Path.of(
            "src/main/kotlin/dev/jason/gboardpatches/patches/gboard/features/customtheme/" +
                "GboardCustomThemeAssetsPatch.kt"
        ))
        assertTrue(source.contains("assets/gboard-custom-themes/\$relativePath"))
        assertFalse(source.contains("index.txt"))
    }

    @Test
    fun `penguin lila pack matches its catalog entry and theme sources`() {
        val catalog = JsonParser.parseString(Files.readString(root.resolve("catalog.json"))).asJsonObject
        val pack = catalog.getAsJsonArray("packs").map { it.asJsonObject }
            .single { it.get("name").asString == "Penguin Lila" }
        assertEquals("gboard-custom-themes/packs/penguin-lila.zip", pack.get("asset").asString)
        val bytes = Files.readAllBytes(root.resolve("packs/penguin-lila.zip"))
        assertEquals(pack.get("bytes").asLong, bytes.size.toLong())
        assertEquals(pack.get("sha256").asString, sha256(bytes))

        val themeSources = Path.of("../tools/penguin-lila-pack/themes")
        val inner = unzip(bytes)
        val themeNames = pack.getAsJsonArray("themes").map { it.asJsonObject.get("name").asString }
        assertEquals(
            listOf(
                "Penguin Glas Bernstein", "Penguin Glas Blau", "Penguin Glas Gruen",
                "Penguin Glas Lila", "Penguin Glas Neutral", "Penguin Glas Rose",
            ),
            themeNames,
        )
        assertEquals(themeNames.map { name -> "$name.zip" }.toSet(), inner.keys)
        for (name in themeNames) {
            val themeFiles = unzip(checkNotNull(inner["$name.zip"]))
            val sourceDir = themeSources.resolve(name)
            val sourceNames = Files.list(sourceDir).use { paths ->
                paths.map { path -> path.fileName.toString() }.toList().toSet()
            }
            assertEquals(sourceNames, themeFiles.keys)
            for ((fileName, content) in themeFiles) {
                assertArrayEquals(Files.readAllBytes(sourceDir.resolve(fileName)), content)
            }
        }
    }

    private fun unzip(bytes: ByteArray): Map<String, ByteArray> {
        val entries = linkedMapOf<String, ByteArray>()
        ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                entries[entry.name] = zip.readBytes()
            }
        }
        return entries
    }

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
}
