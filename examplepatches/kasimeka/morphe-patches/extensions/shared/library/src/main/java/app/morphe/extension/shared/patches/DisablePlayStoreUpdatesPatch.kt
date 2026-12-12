/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/2470
 */

package app.morphe.extension.shared.patches

import android.content.pm.PackageInfo
import android.os.Build
import androidx.annotation.RequiresApi

/**
 * The patched app declares version code Int.MAX_VALUE so the Play Store never offers an update;
 * these hooks give the app's own version checks the real code back.
 */
object DisablePlayStoreUpdatesPatch {
    private const val LOWER_32_BITS = 0x0000_0000_FFFF_FFFFL
    private const val UPPER_32_BITS = -0x1_0000_0000L // 0xFFFFFFFF00000000

    @JvmStatic
    @Suppress("FunctionOnlyReturningConstant") // the body is replaced at patch time
    private fun originalVersionCode(): Int = 0

    /** Injection point. */
    @JvmStatic
    @Suppress("DEPRECATION") // versionCode is what the hooked call sites read
    fun getVersionCode(info: PackageInfo): Int =
        if (info.versionCode == Int.MAX_VALUE) originalVersionCode() else info.versionCode

    /** Injection point: keeps versionCodeMajor in the upper 32 bits. */
    @JvmStatic
    @RequiresApi(Build.VERSION_CODES.P)
    fun getVersionCodeLong(info: PackageInfo): Long {
        val versionCode = info.longVersionCode
        return if (versionCode and LOWER_32_BITS == Int.MAX_VALUE.toLong()) {
            versionCode and UPPER_32_BITS or (originalVersionCode().toLong() and LOWER_32_BITS)
        } else {
            versionCode
        }
    }
}
