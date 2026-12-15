package app.zdrgon.patches.digitaltoprintable.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_DIGITAL_TO_PRINTABLE = Compatibility(
        name = "Digital To Printable",
        packageName = "com.educate.pdfconverter",

        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x00C853,
        targets = listOf(
            AppTarget(version = "4.0.2"),
        ),
    )
}
