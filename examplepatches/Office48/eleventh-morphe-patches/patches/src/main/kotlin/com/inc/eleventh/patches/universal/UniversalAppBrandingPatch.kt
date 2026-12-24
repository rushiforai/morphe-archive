package com.inc.eleventh.patches.universal

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import org.w3c.dom.Element
import java.io.File

@Suppress("unused")
val universalAppBrandingPatch = resourcePatch(
    name = "Universal App Branding",
    description = "Mengganti nama aplikasi dan icon launcher. " +
        "Isi path file PNG (atau path folder yang berisi PNG).",
    default = false
) {
    val appName by stringOption(
        key = "appName",
        default = "",
        title = "App Name",
        description = "Nama aplikasi yang tampil di launcher. Kosongkan untuk tetap.",
        required = false
    )
    val iconPath by stringOption(
        key = "iconPath",
        default = "",
        title = "Icon Path",
        description = "Path lengkap ke file .png, atau path folder yang berisi .png. " +
            "Kosongkan untuk tetap.",
        required = false
    )

    execute {
        val newName = appName?.takeIf { it.isNotBlank() }
        val newIconPath = iconPath?.trim()?.takeIf { it.isNotBlank() }

        if (newName == null && newIconPath == null) {
            println("[AppBranding] Tidak ada perubahan diminta.")
            return@execute
        }

        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("AndroidManifest.xml tidak punya <application>")

            if (newName != null) {
                app.setAttribute("android:label", newName)
                println("[AppBranding] android:label → $newName")
            }

            if (newIconPath != null) {
                var iconFile = File(newIconPath)

                // Jika user memasukkan folder, cari .png pertama di dalamnya
                if (iconFile.isDirectory) {
                    val png = iconFile.listFiles { f ->
                        f.isFile && f.name.lowercase().endsWith(".png")
                    }?.firstOrNull()
                    if (png == null) {
                        val listing = iconFile.listFiles()?.joinToString { it.name }
                            ?: "tidak bisa membaca isi folder (izin ditolak?)"
                        throw PatchException(
                            "Folder '$newIconPath' tidak berisi file .png. Isi: $listing. " +
                            "Masukkan path lengkap ke file .png, misal: $newIconPath/icon.png"
                        )
                    }
                    iconFile = png
                    println("[AppBranding] folder dideteksi, memakai file: ${iconFile.name}")
                }

                if (!iconFile.exists() || !iconFile.isFile) {
                    throw PatchException(
                        "Icon file tidak ditemukan/tidak bisa diakses: $newIconPath. " +
                        "Jika path sudah benar, beri Morphe Manager izin 'Akses semua file' " +
                        "(All files access) di Pengaturan Android, atau salin icon ke: " +
                        "/storage/emulated/0/Android/data/app.morphe.manager/files/icon.png"
                    )
                }

                if (!iconFile.name.lowercase().endsWith(".png")) {
                    throw PatchException(
                        "Icon harus berekstensi .png: ${iconFile.name}"
                    )
                }

                val bytes = iconFile.readBytes()
                if (bytes.isEmpty()) {
                    throw PatchException("File PNG kosong: ${iconFile.absolutePath}")
                }

                // Salin PNG ke resource APK
                val targetPath = "res/mipmap-xxxhdpi/custom_app_icon.png"
                val targetFile = resourceFile(targetPath, false)
                targetFile.parentFile?.mkdirs()
                targetFile.writeBytes(bytes)

                // Arahkan manifest ke resource baru
                app.setAttribute("android:icon", "@mipmap/custom_app_icon")
                if (app.hasAttribute("android:roundIcon")) {
                    app.setAttribute("android:roundIcon", "@mipmap/custom_app_icon")
                }

                println(
                    "[AppBranding] icon ${iconFile.name} (${bytes.size} bytes) → " +
                    "@mipmap/custom_app_icon ($targetPath)"
                )
            }
        }
    }
}