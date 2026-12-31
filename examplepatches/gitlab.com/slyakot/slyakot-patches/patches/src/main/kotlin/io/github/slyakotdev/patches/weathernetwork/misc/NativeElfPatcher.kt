package io.github.slyakotdev.patches.weathernetwork.misc

import hoodles.morphe.patches.shared.misc.pairip.native.ElfPatcher
import hoodles.morphe.patches.shared.misc.pairip.native.RelocationEntry
import java.io.File
import java.io.FileOutputStream

/**
 * Loads the bundled elf_jni_patcher library for the current patching host and
 * exposes its relocation helper. The ELF helper is from hoodles/morphe-patches
 * (GPLv3, Copyright 2026 Hoo-dles).
 */
internal object NativeElfPatcher {
    private const val NATIVE_DIR = "weathernetwork/native"
    @Volatile
    private var loaded = false

    fun addRelocations(file: File, relocations: List<RelocationEntry>, workspace: File): Boolean {
        synchronized(this) {
            if (!loaded) {
                load(workspace)
                loaded = true
            }
        }
        return ElfPatcher.addRelocations(file.path, relocations.toTypedArray())
    }

    private fun load(workspace: File) {
        val vendor = System.getProperty("java.vendor") ?: ""
        val isAndroid = vendor.contains("Android", ignoreCase = true)
        val os = (System.getProperty("os.name") ?: "").lowercase()
        val arch = (System.getProperty("os.arch") ?: "").lowercase()
        val (resource, fileName) = when {
            isAndroid -> {
                check(arch == "aarch64" || arch == "arm64" || arch == "arm64-v8a" || arch.isEmpty()) {
                    "The bundled ELF helper only supports arm64 Android (found $arch)"
                }
                "$NATIVE_DIR/android_arm64/libelf_jni_patcher.so" to "libelf_jni_patcher.so"
            }
            os.contains("linux") -> {
                check(arch == "amd64" || arch == "x86_64") {
                    "The bundled ELF helper only supports x86_64 Linux (found $arch)"
                }
                "$NATIVE_DIR/linux_64/libelf_jni_patcher.so" to "libelf_jni_patcher.so"
            }
            os.contains("windows") -> {
                check(arch == "amd64" || arch == "x86_64") {
                    "The bundled ELF helper only supports x86_64 Windows (found $arch)"
                }
                "$NATIVE_DIR/windows_64/elf_jni_patcher.dll" to "elf_jni_patcher.dll"
            }
            else -> error("The bundled ELF helper does not support this host ($os/$arch)")
        }

        val input = NativeElfPatcher::class.java.classLoader?.getResourceAsStream(resource)
            ?: error("Missing bundled native helper $resource")
        val dir = File(workspace, "weathernetwork_native_libs")
        dir.mkdirs()
        val target = File(dir, fileName)
        input.use { source ->
            FileOutputStream(target).use { output -> source.copyTo(output) }
        }
        target.setReadable(true, false)
        target.setExecutable(true, false)
        if (!isAndroid) {
            target.deleteOnExit()
        } else {
            // Android 15+ refuses writable executable mappings.
            target.setWritable(false, false)
            dir.setWritable(false, false)
            dir.setExecutable(true, false)
        }
        System.load(target.absolutePath)
    }
}
