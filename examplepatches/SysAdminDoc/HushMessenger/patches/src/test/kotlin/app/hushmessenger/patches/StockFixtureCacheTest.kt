package app.hushmessenger.patches

import app.hushmessenger.patches.controls.fixtureClass
import app.hushmessenger.patches.controls.fixtureMethod
import app.hushmessenger.patches.controls.lifecycleDex
import java.nio.file.Files
import java.nio.file.Path
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertSame
import org.junit.jupiter.api.io.TempDir

class StockFixtureCacheTest {
    private fun writeApk(path: Path, dexBytes: ByteArray, extraEntry: String = "a"): Path {
        ZipOutputStream(Files.newOutputStream(path)).use { out ->
            out.putNextEntry(ZipEntry("classes.dex"))
            out.write(dexBytes)
            out.closeEntry()
            out.putNextEntry(ZipEntry("res/raw/$extraEntry.txt"))
            out.write(extraEntry.toByteArray())
            out.closeEntry()
        }
        return path
    }

    @Test fun identicalDexAcrossDifferentApksSharesOneCachedParse(@TempDir dir: Path) {
        val dex = lifecycleDex(listOf(fixtureClass("LX/CacheA;", listOf(fixtureMethod("LX/CacheA;->a()V", "return-void")))))
        val first = writeApk(dir.resolve("first.apk"), dex, extraEntry = "one")
        val second = writeApk(dir.resolve("second.apk"), dex, extraEntry = "two")

        assertEquals(StockFixtureCache.dexHash(first), StockFixtureCache.dexHash(second))
        assertSame(StockFixtureCache.classes(first), StockFixtureCache.classes(second))
        assertSame(StockFixtureCache.dexFiles(first), StockFixtureCache.dexFiles(second))
        assertSame(StockFixtureCache.classesByType(first), StockFixtureCache.classesByType(second))
        assertEquals(setOf("LX/CacheA;"), StockFixtureCache.classesByType(first).keys)
    }

    @Test fun modifiedApkDexProducesNewHashAndReloadsClasses(@TempDir dir: Path) {
        val dexA = lifecycleDex(listOf(fixtureClass("LX/CacheA;", listOf(fixtureMethod("LX/CacheA;->a()V", "return-void")))))
        val dexB = lifecycleDex(listOf(
            fixtureClass("LX/CacheA;", listOf(fixtureMethod("LX/CacheA;->a()V", "return-void"))),
            fixtureClass("LX/CacheB;", listOf(fixtureMethod("LX/CacheB;->b()V", "return-void"))),
        ))
        val apk = writeApk(dir.resolve("evolving.apk"), dexA)
        val firstHash = StockFixtureCache.dexHash(apk)
        assertEquals(setOf("LX/CacheA;"), StockFixtureCache.classesByType(apk).keys)

        writeApk(apk, dexB)
        assertNotEquals(firstHash, StockFixtureCache.dexHash(apk))
        assertEquals(setOf("LX/CacheA;", "LX/CacheB;"), StockFixtureCache.classesByType(apk).keys)
    }
}
