/*
 * Copyright (C) 2026 toidicakhia
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.patches.w3schools

import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import me.toidicakhia.patches.w3schools.shared.Constants.CHUNKS_PREFIX
import me.toidicakhia.patches.w3schools.shared.CssWorkspace
import java.io.File
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class CssWorkspaceTest {
    @Test
    fun `findPrimaryStylesheetEntry locates stylesheet containing dark block and base-background`() {
        val cssByEntry = linkedMapOf(
            "${CHUNKS_PREFIX}01-only-dark.css" to ".dark{--card:0 0% 10%}",
            "${CHUNKS_PREFIX}02-only-bg.css" to ":root{--base-background:#ffffff}",
            "${CHUNKS_PREFIX}03-theme.css" to ":root{--base-background:#ffffff}.dark{--base-background:#2c2c2c}",
            "${CHUNKS_PREFIX}04-extra.css" to ".dark{--base-background:#111111}",
        )

        val primary = CssWorkspace.findPrimaryStylesheetEntry(cssByEntry)
        assertEquals("${CHUNKS_PREFIX}03-theme.css", primary)
    }

    @Test
    fun `findPrimaryStylesheetEntry throws PatchException when no matching stylesheet exists`() {
        val errEmpty = assertFailsWith<PatchException> {
            CssWorkspace.findPrimaryStylesheetEntry(emptyMap())
        }
        assertTrue(errEmpty.message.orEmpty().contains(CHUNKS_PREFIX))

        val splitAcrossFiles = mapOf(
            "${CHUNKS_PREFIX}a.css" to ".dark{--card:0 0% 10%}",
            "${CHUNKS_PREFIX}b.css" to ":root{--base-background:#ffffff}",
        )
        assertFailsWith<PatchException> {
            CssWorkspace.findPrimaryStylesheetEntry(splitAcrossFiles)
        }
    }

    @Test
    fun `readAllCssChunks and appendToPrimaryStylesheet read sorted CSS chunks and append idempotently`() {
        val tempRoot = Files.createTempDirectory("css_workspace_test_").toFile()
        val manifestFile = File(tempRoot, "AndroidManifest.xml")
        val apkFile = File(tempRoot, "synthetic.apk")
        val workDir = File(tempRoot, "work")
        try {
            val tableCls = Class.forName("com.reandroid.arsc.chunk.TableBlock")
            val pkgCls = Class.forName("com.reandroid.arsc.chunk.PackageBlock")
            val table = tableCls.getConstructor().newInstance()
            val pkg = tableCls.getMethod("getOrCreatePackage", Int::class.javaPrimitiveType, String::class.java)
                .invoke(table, 0x7f, "com.w3schools.app.prod")

            val manifestCls = Class.forName("com.reandroid.arsc.chunk.xml.AndroidManifestBlock")
            val manifest = manifestCls.getConstructor().newInstance()
            manifestCls.getMethod("setPackageBlock", pkgCls).invoke(manifest, pkg)
            manifestCls.getMethod("setPackageName", String::class.java)
                .invoke(manifest, "com.w3schools.app.prod")
            manifestCls.getMethod("setVersionCode", Int::class.javaPrimitiveType)
                .invoke(manifest, 1)
            manifestCls.getMethod("setVersionName", String::class.java)
                .invoke(manifest, "1.0")
            manifestCls.getMethod("refreshFull").invoke(manifest)
            manifestCls.getMethod("writeBytes", File::class.java)
                .invoke(manifest, manifestFile)

            ZipOutputStream(apkFile.outputStream().buffered()).use { zip ->
                zip.putNextEntry(ZipEntry("AndroidManifest.xml"))
                zip.write(manifestFile.readBytes())
                zip.closeEntry()

                val entries = listOf(
                    "${CHUNKS_PREFIX}z-theme.css" to ":root{--base-background:#fff}.dark{--base-background:#2c2c2c}",
                    "${CHUNKS_PREFIX}a-base.css" to "body{margin:0}",
                    "${CHUNKS_PREFIX}ignored.js" to "console.log(1);",
                )
                for ((name, body) in entries) {
                    zip.putNextEntry(ZipEntry(name))
                    zip.write(body.toByteArray(Charsets.UTF_8))
                    zip.closeEntry()
                }
            }

            val config = PatcherConfig(
                apkFile = apkFile,
                temporaryFilesPath = workDir,
            )
            PatcherConfig::class.java
                .getMethod("initializeTemporaryFilesDirectories\$morphe_patcher")
                .invoke(config)

            val ctx = ResourcePatchContext::class.java
                .getConstructor(PatcherConfig::class.java)
                .newInstance(config)

            ctx.use { resourceCtx ->
                val allCss = CssWorkspace.readAllCssChunks(resourceCtx)
                assertEquals(
                    listOf("${CHUNKS_PREFIX}a-base.css", "${CHUNKS_PREFIX}z-theme.css"),
                    allCss.keys.toList(),
                )

                val marker = "html.akira-test{"
                val rule = "${marker}color-scheme:dark}"
                val firstTarget = CssWorkspace.appendToPrimaryStylesheet(resourceCtx, marker, rule)
                assertEquals("${CHUNKS_PREFIX}z-theme.css", firstTarget)
                val afterFirst = resourceCtx.get(firstTarget).readText()
                assertTrue(afterFirst.endsWith(rule))

                // Second call with same marker must be a no-op
                val secondTarget = CssWorkspace.appendToPrimaryStylesheet(resourceCtx, marker, "${marker}different}")
                assertEquals(firstTarget, secondTarget)
                assertEquals(afterFirst, resourceCtx.get(secondTarget).readText())

                // ensureAkiraUiStyles appends shared .akira-* rules idempotently
                val uiTarget1 = CssWorkspace.ensureAkiraUiStyles(resourceCtx)
                assertEquals(firstTarget, uiTarget1)
                val afterUi1 = resourceCtx.get(uiTarget1).readText()
                assertTrue(afterUi1.contains(CssWorkspace.AKIRA_UI_MARKER))
                assertTrue(afterUi1.endsWith(CssWorkspace.AKIRA_UI_CSS))

                val uiTarget2 = CssWorkspace.ensureAkiraUiStyles(resourceCtx)
                assertEquals(uiTarget1, uiTarget2)
                assertEquals(afterUi1, resourceCtx.get(uiTarget2).readText())
            }
        } finally {
            tempRoot.deleteRecursively()
        }
    }
}
