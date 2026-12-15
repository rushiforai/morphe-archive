package app.ra1nify.f4t.virtualtablet

import app.morphe.patcher.patch.patch
import app.ra1nify.f4t.shared.VIRTUAL_TABLET
import app.ra1nify.f4t.shared.installAntiResaleAlert

@Suppress("unused")
val virtualTabletAntiResalePatch = patch(
    name = "Alert",
    default = false,
) {
    compatibleWith(VIRTUAL_TABLET)

    extendWith("extensions/shared.mpe")

    execute {
        installAntiResaleAlert()
    }
}
