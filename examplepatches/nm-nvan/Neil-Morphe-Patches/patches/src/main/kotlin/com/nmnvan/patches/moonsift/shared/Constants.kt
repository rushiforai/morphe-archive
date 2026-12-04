package com.nmnvan.patches.moonsift.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_MOONSIFT = Compatibility(
        name = "Moonsift",
        packageName = "com.moonsift.wish.list.maker.christmas.birthday.baby.shopping.gift.list",
        // Moonsift is distributed as a split bundle (base + language/density/abi splits).
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x111111,
        targets = listOf(
            AppTarget(version = "1.34"),
        )
    )

    /** Extension bundle with the Java code the patches call into. */
    const val EXTENSION_BUNDLE = "extensions/moonsift.mpe"

    const val EXTENSION_PACKAGE = "Lcom/nmnvan/extension/moonsift"

    /** Everything in the app's own code lives under this package. */
    const val APP_PACKAGE = "Lcom/moonsift/"
}
