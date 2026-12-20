package app.aapam.patches.airtel.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object Constants {
    val COMPATIBILITY_AIRTEL_TV = Compatibility(
        packageName = "tv.airtel.xstream.tvapp",
        name = "Airtel Xstream Play (Android TV)",
        description = "Airtel Xstream Play: Movies, Shows & Live TV (Android TV)",
        formFactor = FormFactor.TV,
        appIconColor = 0xE40000,
        signatures = setOf(
            "c500b62ae6ae4a4efeb79c73113f27730e741e88843d76c58aeac7db32b76c76",
        ),
        targets = listOf(
            AppTarget(
                version = "1.43.0",
                minSdk = 26,
            ),
        ),
    )
}
