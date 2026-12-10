package app.morphe.patches.colornote

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

// ColorNote Notepad Notes 4.9.4 (com.socialnmobile.dictapps.notepad.color.note,
// versionCode 2104940), APK único.
// O app é ofuscado (R8): só as telas (com.socialnmobile.colornote.activity.*) mantêm o nome;
// a lógica de Premium vive em classes "sm.*" renomeadas a cada versão. Os patches ficam
// presos a esta versão exata.
internal val COLORNOTE_COMPATIBILITY = Compatibility(
    name = "ColorNote",
    packageName = "com.socialnmobile.dictapps.notepad.color.note",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xFFC107,
    targets = listOf(
        AppTarget(
            version = "4.9.4",
            versionCode = 2104940,
        ),
    ),
)
