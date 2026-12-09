package com.nth.patches.chineseskill.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object ChineseSkillConstants {
    val COMPATIBILITY_CHINESE_SKILL = Compatibility(
        name = "ChineseSkill",
        packageName = "com.chineseskill",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xFF4200,
        signatures = setOf(
            "07bc00a8f8f8bff10dfdb8165db4f331af2d4005e7d1c0b83dd12d09d9a6d2ab"
        ),
        targets = listOf(
            AppTarget(
                version = "6.6.84",
                versionCode = 392,
                minSdk = 26,
                description = "Version 6.6.84 XAPK from APKPure"
            )
        )
    )
}
