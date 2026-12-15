package app.ra1nify.f4t.keyboard

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.resources.addAppResources
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.ra1nify.f4t.shared.OPLUS_KEYBOARD

/** Full realOS keyboard feature injection. */
@Suppress("unused")
val realOSFeatureInjectPatch = patch(
    name = "RealOS Feature Inject",
    description = "Injects the realOS keyboard enhancements into the stock keyboard: the F4T " +
        "settings page in the stock settings home, the limit bypasses (material blur " +
        "whitelist, fold check, day/night follow), customizable liquid glass (mask tint, " +
        "blur radius, docked corners, key transparency), mechanical key sounds and the key " +
        "press flash effect. Every part is switched from the F4T settings page.",
    default = false,
) {
    compatibleWith(OPLUS_KEYBOARD)

    dependsOn(keyboardAntiResalePatch, changeIdentityPatch, addResourcesPatch)

    extendWith("extensions/keyboard.mpe")

    execute {
        addAppResources("keyboard")
        installKeyboardSettings()
        installBypassKeyboardLimits()
        injectLiquidGlass()
        val bodyClassType = injectKeyboardSounds()
        injectPerKeyChain(bodyClassType)
        injectShadowPasses(bodyClassType)
        injectAutofill()
        injectAutofillButton()
    }
}
