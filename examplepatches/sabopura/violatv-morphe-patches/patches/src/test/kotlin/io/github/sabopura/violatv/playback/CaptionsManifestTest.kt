package io.github.sabopura.violatv.playback

import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CaptionsManifestTest {
    private val libs = listOf(
        "lib/arm64-v8a/libviolatv_asr.so",
        "lib/x86_64/libviolatv_asr.so",
    )

    @Test
    fun `resolves uncompressed-files json only within active morphe workspace`() {
        val buildTemp = Files.createTempDirectory("morphe-temp").toFile()
        try {
            // Outside/sibling file in shared BUILD_TEMP must never be touched when workspace is a session root
            val leakedParentJson = buildTemp.resolve("uncompressed-files.json").apply { writeText("{}") }
            val leakedApkDir = buildTemp.resolve("apk").apply { mkdirs() }
            val leakedApkJson = leakedApkDir.resolve("uncompressed-files.json").apply { writeText("{}") }
            val sessionRoot = buildTemp.resolve("morphe-session-1").apply { mkdirs() }
            assertNull(findUncompressedFilesJson(sessionRoot))

            // Session root containing workspace/, apk/, and res/ subdirectories (Morphe 2.3.0 layout)
            val sessionWorkspace = sessionRoot.resolve("workspace").apply { mkdirs() }
            val sessionApk = sessionRoot.resolve("apk").apply { mkdirs() }
            val sessionRes = sessionRoot.resolve("res").apply { mkdirs() }
            val targetJson = sessionApk.resolve("uncompressed-files.json").apply { writeText("{}") }
            assertEquals(targetJson, findUncompressedFilesJson(sessionRoot))
            assertEquals(targetJson, findUncompressedFilesJson(sessionWorkspace))
            assertEquals(targetJson, findUncompressedFilesJson(sessionApk))
            assertEquals(targetJson, findUncompressedFilesJson(sessionRes))
            assertEquals(targetJson, findUncompressedFilesJson(sessionRoot, sessionApk))

            // Direct uncompressed-files.json in workspace takes precedence
            val directJson = sessionRoot.resolve("uncompressed-files.json").apply { writeText("{}") }
            assertEquals(directJson, findUncompressedFilesJson(sessionRoot))
            assertEquals(directJson, findUncompressedFilesJson(sessionRes))
            leakedParentJson.delete()
            leakedApkJson.delete()
        } finally {
            buildTemp.deleteRecursively()
        }
    }

    @Test
    fun `updates empty extensions and paths arrays without trailing commas`() {
        val updated = updateUncompressedFilesJson("""{"extensions": [], "paths": []}""", libs)
        assertEquals(
            """{"extensions":[".so"],"paths":["lib/arm64-v8a/libviolatv_asr.so","lib/x86_64/libviolatv_asr.so"]}""",
            updated,
        )
        // Idempotent when run a second time
        assertEquals(updated, updateUncompressedFilesJson(updated, libs))
    }

    @Test
    fun `preserves existing entries escapes and extra fields`() {
        val input = """{
  "res_v_raw_dir": "res/raw",
  "extensions": [".png", ".ogg"],
  "paths": ["assets/foo\"bar.bin"],
  "count": 2,
  "enabled": true
}"""
        val updated = updateUncompressedFilesJson(input, libs)
        assertTrue(updated.contains("\".so\""), updated)
        assertTrue(updated.contains("\"lib/arm64-v8a/libviolatv_asr.so\""), updated)
        assertTrue(updated.contains("\"assets/foo\\\"bar.bin\""), updated)
        assertTrue(updated.contains("\"res_v_raw_dir\":\"res/raw\""), updated)
        assertEquals(updated, updateUncompressedFilesJson(updated, libs))
    }

    @Test
    fun `handles empty object top level array empty libs and malformed json safely`() {
        assertEquals(
            """{"extensions":[".so"],"paths":["lib/arm64-v8a/libviolatv_asr.so"]}""",
            updateUncompressedFilesJson("{}", listOf("lib/arm64-v8a/libviolatv_asr.so")),
        )
        assertEquals(
            """["assets/a.bin","lib/arm64-v8a/libviolatv_asr.so"]""",
            updateUncompressedFilesJson("""["assets/a.bin"]""", listOf("lib/arm64-v8a/libviolatv_asr.so")),
        )
        assertEquals("""{"extensions":[]}""", updateUncompressedFilesJson("""{"extensions":[]}""", emptyList()))
        val broken = "{not valid json"
        assertEquals(broken, updateUncompressedFilesJson(broken, libs))
    }
}
