package app.jofslash.patches.photoroom.app

import app.jofslash.patches.photoroom.shared.Constants.COMPATIBILITY_PHOTOROOM
import app.jofslash.patches.photoroom.shared.Constants.SIGNATURE
import app.jofslash.patches.shared.sendOfficialCertToGoogle
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val fixGoogleServicesPatch = bytecodePatch(
    name = "Fix Google services",
    description = "Makes the home screen and signing in work in the patched app. Photoroom's Firebase key " +
            "only accepts the official app's signature, so a patched app shows \"An error occurred\".",
    default = true
) {
    category("App")
    compatibleWith(COMPATIBILITY_PHOTOROOM)

    execute {
        if (sendOfficialCertToGoogle(SIGNATURE) == 0) throw PatchException("No X-Android-Cert header found")
    }
}
