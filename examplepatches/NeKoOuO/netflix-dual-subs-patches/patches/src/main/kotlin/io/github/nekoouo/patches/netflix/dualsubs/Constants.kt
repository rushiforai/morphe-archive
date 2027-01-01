/*
 * [INPUT]: Morphe Compatibility
 * [OUTPUT]: Netflix 版本與 ABI 目標
 * [POS]: DualSubsPatch 的相容性宣告
 * [PROTOCOL]: 变更时更新此头部，然后检查 CLAUDE.md
 */
package io.github.nekoouo.patches.netflix.dualsubs

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

object Constants {
    val COMPATIBILITY_NETFLIX = Compatibility(
        name = "Netflix",
        packageName = "com.netflix.mediaclient",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xE50914,
        targets = listOf(
            AppTarget(
                version = "9.96.1 build 16 74920",
                versionCodes = mapOf(
                    SupportedAbi.ARM64_V8A to 74920
                )
            )
        )
    )
}
