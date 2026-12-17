package com.nth.patches.chesspatterns.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object ChessPatternsConstants {
    val COMPATIBILITY_CHESS_PATTERNS = Compatibility(
        name = "Chess Patterns",
        packageName = "com.chesspatterns.app",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xB68D69,
        signatures = setOf(
            "2d919871bbfce35b597704aeefd91ce5a7a6f0568f8a027a6f81544fd85da515"
        ),
        targets = listOf(
            AppTarget(
                version = "1.6.0",
                versionCode = 30
            )
        )
    )
}
