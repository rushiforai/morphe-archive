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
 * Shared test fixture that loads DEX class definitions from the target Reddit `2026.49.0` `.apkm`
 * (or merged `.apk`) when `REDDIT_APKM` is set in the environment.
 *
 * Tests using this fixture are automatically skipped in CI when the proprietary APKM is unavailable,
 * and run locally whenever `REDDIT_APKM=/path/to/reddit.apkm` is provided.
 */
object RedditApkmTestFixture {
    private var cachedPath: String? = null
    private var cachedClasses: List<ClassDef>? = null

    fun loadStockClasses(): List<ClassDef> {
        val path = System.getenv("REDDIT_APKM")
        assumeTrue("Set REDDIT_APKM to the target com.reddit.frontpage 2026.49.0 .apkm or .apk", !path.isNullOrBlank())
        val file = File(checkNotNull(path))
        assumeTrue("REDDIT_APKM file does not exist: ${file.absolutePath}", file.isFile)

        if (cachedPath == file.absolutePath && cachedClasses != null) {
            return checkNotNull(cachedClasses)
        }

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
        cachedPath = file.absolutePath
        cachedClasses = classes
        return classes
    }
}
