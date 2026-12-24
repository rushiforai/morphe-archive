/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.qconcursos.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    val COMPATIBILITY_QCONCURSOS = Compatibility(
        name = "QConcursos",
        packageName = "com.qconcursos.QCX",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFF6B1A,
        signatures = setOf(
            "481690ba76f3dfaa6ccded7a235f79ba146fc8da024126fc21a07f425bcb128b"
        ),
        targets = listOf(
            AppTarget(
                version = "2.15.15",
                minSdk = 24
            )
        )
    )
}
