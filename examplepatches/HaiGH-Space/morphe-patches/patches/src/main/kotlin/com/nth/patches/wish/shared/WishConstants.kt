package com.nth.patches.wish.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object WishConstants {
    val COMPATIBILITY_WISH = Compatibility(
        name = "Wish - Habit & Todo",
        packageName = "com.habits.todolist.plan.wish",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x4CAF50,
        targets = listOf(
            AppTarget(
                version = "3.0.21",
                versionCode = 161
            )
        )
    )
}
