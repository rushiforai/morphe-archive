package com.inc.eleventh.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    const val EXTENSION_CLASS_DESCRIPTOR = "Lcom/inc/eleventh/extension/LocationHelper;"
    const val DEVICE_SYNC_CLASS_DESCRIPTOR = "Lcom/inc/eleventh/extension/DeviceSyncHelper;"
    const val PRESENSI_PICKER_CLASS_DESCRIPTOR = "Lcom/inc/eleventh/extension/PresensiPickerHelper;"

    // Nilai default hasil migrasi dari LocationHelper.smali
    const val DEFAULT_BASE_LAT = -7.0013204
    const val DEFAULT_BASE_LON = 108.9444875
    // ~5 meter
    const val DEFAULT_RADIUS_DEG = 0.000045
    const val DEFAULT_ACCURACY_M = 5.0f

    // Target method Android SDK yang akan di-hook
    const val LOCATION_CLASS_DESCRIPTOR = "Landroid/location/Location;"
    const val GET_LATITUDE_NAME = "getLatitude"
    const val GET_LONGITUDE_NAME = "getLongitude"
    const val GET_ACCURACY_NAME = "getAccuracy"
    const val IS_FROM_MOCK_PROVIDER_NAME = "isFromMockProvider"
    const val IS_MOCK_NAME = "isMock"

    // Google Maps LatLng constructor (untuk menangkap koordinat Unker)
    const val LATLNG_CLASS_DESCRIPTOR = "Lcom/google/android/gms/maps/model/LatLng;"
    const val LATLNG_INIT_NAME = "<init>"

    /**
     * Mode universal aktif:
     * Biarkan patch tidak memanggil compatibleWith(...) agar dapat dijalankan
     * pada semua aplikasi Android tanpa kunci nama package atau versi.
     *
     * Jika suatu saat ingin membatasi ke satu aplikasi tertentu, hapus tanda
     * komentar di bawah lalu panggil compatibleWith(Constants.COMPATIBILITY_TARGET_APP)
     * di dalam file patch.
     */
    /*
    val COMPATIBILITY_TARGET_APP = Compatibility(
        name = "Nama Aplikasi Target",
        packageName = "com.example.targetapp",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2563EB,
        targets = listOf(
            AppTarget(version = "1.0.0"),
        ),
    )
    */

    /**
     * Compatibility untuk Simpatik Mobile (id.rafly.simpatikmobile).
     * Versi dibiarkan longgar; sesuaikan jika ingin mengunci ke versi tertentu.
     */
    val COMPATIBILITY_SIMPATIK = Compatibility(
        name = "Simpatik Mobile",
        packageName = "id.rafly.simpatikmobile",
        apkFileType = ApkFileType.APK,          // ganti ke ApkFileType.APKM jika paket XAPK/APKM
        appIconColor = 0x1E88E5,
        targets = listOf(
            AppTarget(version = "3.1.34"),
            AppTarget(version = "3.1.30"),
            AppTarget(version = "3.1.28"),
            // tambahkan versi lain di sini jika perlu
        ),
    )

    val COMPATIBILITY_CISA_MOBILE = Compatibility(
        name = "Cisa Mobile",
        packageName = "com.dinustek.ecuticilacap",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x00897B, // teal — beda visual dengan Simpatik
        targets = listOf(AppTarget(version = "2.1.0"))
    )
}
