/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.soundcloud.interaction.seek

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import java.io.File
import java.nio.file.Files

internal class DoubleTapSeekPatchTest {

    @Test
    fun `applies double-tap seek patch cleanly to SoundCloud APK`() {
        val apkPath = System.getenv("SOUNDCLOUD_APK") ?: System.getProperty("soundcloudApk")
        assumeTrue(!apkPath.isNullOrBlank(), "Skipping SoundCloud APK test: SOUNDCLOUD_APK not set")

        val input = File(apkPath!!).canonicalFile
        assumeTrue(input.isFile, "SoundCloud APK does not exist: $input")

        val workspace = Files.createTempDirectory("soundcloud-double-tap-seek-test").toFile()
        try {
            Patcher(PatcherConfig(input, workspace)).use { patcher ->
                patcher += setOf(doubleTapSeekPatch)
                runBlocking {
                    patcher().collect { result ->
                        result.exception?.let { throw it }
                        println("Applied: ${result.patch.name}")
                    }
                }
                patcher.get()
            }
        } finally {
            workspace.deleteRecursively()
        }
    }
}
