// patches/src/main/kotlin/app/zaxor/patches/messenger/declutter/HideAvatarStickersPatch.kt
package app.zaxor.patches.messenger.declutter

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookPluginGates
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val hideAvatarStickersPatch = bytecodePatch(
    name = "Hide avatar stickers tab",
    description = "Hides the 3D Meta Avatar tab from the sticker keyboard. [Toggle in Settings: Restart]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_AVATAR_STICKERS)
        hookPluginGates(
            MessengerFeatureId.HIDE_AVATAR_STICKERS,
            setOf("com.facebook.stickers.keyboardls.avatartab.plugins.core.KeyboardlsAvatartabCoreKillSwitch"),
            required = true,
        )
    }
}
