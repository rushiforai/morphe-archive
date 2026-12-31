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
        targets = listOf(
            AppTarget(
                version = "6.6.88",
                versionCode = 396,
                minSdk = 26
            )
        )
    )
}
