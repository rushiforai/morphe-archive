/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.patches.reddit

import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.iface.ClassDef
import org.junit.Assume.assumeTrue
import java.io.File
import java.nio.file.Files
import java.util.zip.ZipFile

/**
 * Shared test fixture that loads DEX class definitions from a Reddit `2026.49.0` `.apkm` (or merged `.apk`):
 * build 2649050 from `REDDIT_APKM`, build 2649001 (obfuscated differently) from `REDDIT_APKM_2649001`, and the
 * 2026.50.0 build 2650001 from `REDDIT_APKM_2650001`, and the 2026.51.0 build 2651001 from `REDDIT_APKM_2651001`.
 *
 * Tests using this fixture are automatically skipped in CI when the proprietary APKM is unavailable,
 * and run locally whenever the variable points at the file.
 */
object RedditApkmTestFixture {
    const val BUILD_2649050 = "REDDIT_APKM"
    const val BUILD_2649001 = "REDDIT_APKM_2649001"
    const val BUILD_2650001 = "REDDIT_APKM_2650001"
    const val BUILD_2651001 = "REDDIT_APKM_2651001"

    private val cache = mutableMapOf<String, List<ClassDef>>()

    fun loadStockClasses(): List<ClassDef> = loadClasses(BUILD_2649050)

    fun loadClasses(envVar: String): List<ClassDef> {
        val path = System.getenv(envVar)
        assumeTrue("Set $envVar to a com.reddit.frontpage .apkm or .apk", !path.isNullOrBlank())
        val file = File(checkNotNull(path))
        assumeTrue("$envVar file does not exist: ${file.absolutePath}", file.isFile)
        cache[file.absolutePath]?.let { return it }

        val apkFile = if (file.name.endsWith(".apkm", ignoreCase = true)) {
            val tmpApk = Files.createTempFile("redditpatch-base-", ".apk").toFile().apply {
                deleteOnExit()
            }
            ZipFile(file).use { zip ->
                val baseEntry = requireNotNull(zip.getEntry("base.apk")) {
                    "APKM bundle does not contain base.apk: ${file.absolutePath}"
                }
                zip.getInputStream(baseEntry).use { input ->
                    tmpApk.outputStream().use { output -> input.copyTo(output) }
                }
            }
            tmpApk
        } else {
            file
        }

        val container = DexFileFactory.loadDexContainer(apkFile, null)
        val classes = container.dexEntryNames.flatMap { entryName ->
            checkNotNull(container.getEntry(entryName)).dexFile.classes
        }
        // A build's classes take hundreds of MB, so keep the stock build (used by most tests) and only the most
        // recently loaded other build.
        if (envVar != BUILD_2649050) {
            val stockPath = System.getenv(BUILD_2649050)?.let { File(it).absolutePath }
            cache.keys.retainAll { it == stockPath }
        }
        cache[file.absolutePath] = classes
        return classes
    }
}
