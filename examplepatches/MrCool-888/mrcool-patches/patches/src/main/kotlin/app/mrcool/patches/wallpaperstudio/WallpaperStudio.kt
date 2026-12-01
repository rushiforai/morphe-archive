package app.mrcool.patches.wallpaperstudio

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal val wallpaperStudio = Compatibility(
    name = "Wallpaper Studio",
    packageName = "net.smartlauncher.wallpaperstudio",
    appIconColor = 0x7C4DFF,
    targets = listOf(AppTarget("1.0 build 012"))
)
