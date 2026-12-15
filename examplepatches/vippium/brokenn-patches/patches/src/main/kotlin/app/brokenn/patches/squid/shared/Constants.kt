package app.brokenn.patches.squid.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object Constants {
    val COMPATIBILITY_SQUID = Compatibility(
        name = "Squid",
        packageName = "com.steadfastinnovation.android.projectpapyrus",
        appIconColor = 0x3D7BF7,
        formFactor = FormFactor.MOBILE,
        targets = listOf(AppTarget(version = null)),
    )
}
