package app.ra1nify.f4t.bilibili

import app.morphe.patcher.patch.patch
import app.ra1nify.f4t.shared.BILIBILI
import app.ra1nify.f4t.shared.installAntiResaleAlert

@Suppress("unused")
val bilibiliAntiResalePatch = patch(
    name = "Alert",
    default = false,
) {
    compatibleWith(BILIBILI)

    extendWith("extensions/shared.mpe")

    execute {
        installAntiResaleAlert()
    }
}
