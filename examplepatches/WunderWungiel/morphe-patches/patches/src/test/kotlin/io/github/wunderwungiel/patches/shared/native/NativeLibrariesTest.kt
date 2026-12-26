package io.github.wunderwungiel.patches.shared.native

import java.io.File
import java.nio.file.Files
import kotlin.test.*

class NativeLibrariesTest {
    private val arm64 = "lib/arm64-v8a/libapp.so"
    private val absent = File("absent-lib-directory")

    @Test
    fun `keeps the patched ABI and ignores entries outside library directories`() {
        val entries = listOf(arm64, "lib/arm64-v8a/libother.so", "lib/readme.txt", "assets/lib/x86/libapp.so")
        assertEquals(emptyList(), NativeLibraries.otherAbiDirectories(arm64, entries, absent))
    }

    @Test
    fun `lists each other ABI in the archive once`() {
        val entries = listOf("lib/x86/libapp.so", "lib/x86/libother.so", arm64, "lib/armeabi-v7a/libother.so")
        assertEquals(listOf("lib/armeabi-v7a/", "lib/x86/"), NativeLibraries.otherAbiDirectories(arm64, entries, absent))
    }

    @Test
    fun `includes other ABIs staged only in the workspace`() {
        val root = Files.createTempDirectory("native-libraries").toFile()
        try {
            for (abi in listOf("arm64-v8a", "armeabi-v7a")) {
                root.resolve(abi).mkdirs()
                root.resolve("$abi/libapp.so").writeBytes(byteArrayOf(1))
            }
            assertEquals(listOf("lib/armeabi-v7a/"), NativeLibraries.otherAbiDirectories(arm64, emptyList(), root))
        } finally {
            root.deleteRecursively()
        }
    }
}
