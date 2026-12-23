package app.ra1nify.f4t.twitter

import app.morphe.patcher.patch.patch
import app.ra1nify.f4t.shared.TWITTER
import app.ra1nify.f4t.shared.installAntiResaleAlert

@Suppress("unused")
val twitterAntiResalePatch = patch(
    name = "Alert",
    default = true,
) {
    compatibleWith(TWITTER)

    extendWith("extensions/shared.mpe")

    execute {
        installAntiResaleAlert()
    }
}
