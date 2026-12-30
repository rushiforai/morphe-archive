package app.voidhack.patches.applemusic

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch

private const val EXT = "Lapp/voidhack/extension/applemusic/mornye/MornyeDownload;"
private const val SHEET = "Lcom/apple/android/music/common/actionsheet/ActionSheetDialogFragment;"
private const val APPLICATION = "Lcom/apple/android/music/AppleMusicApplication;"

@Suppress("unused")
val mornyeDownloadPatch = bytecodePatch(
    name = "Download via Mornye",
    description = "Adds Download via Mornye to song menus and the album download button. " +
        "It opens the Mornye app on its search screen with the song or album and artist.",
    default = false,
) {
    dependsOn(recordApplied("Download via Mornye"))
    category("Integrations & System")

    compatibleWith(appleMusicCompatibility)
    extendWith("extensions/extension.mpe")
    dependsOn(appleMusicSettingsPatch)

    execute {
        enableSettingsEntry("mornye")
        // Menu ba chấm của bài hát: cửa sổ ActionSheet của Apple Music.
        mutableClassDefBy(SHEET).methods.first { it.name == "onViewCreated" }
            .addInstruction(0, "invoke-static/range {p0 .. p1}, $EXT->onActionSheet(Ljava/lang/Object;Landroid/view/View;)V")
        // Nút tải xuống ở trang album: theo dõi cú chạm của từng Activity.
        mutableClassDefBy(APPLICATION).methods.first { it.name == "onCreate" }
            .addInstruction(0, "invoke-static/range {p0 .. p0}, $EXT->init(Landroid/app/Application;)V")
    }
}
