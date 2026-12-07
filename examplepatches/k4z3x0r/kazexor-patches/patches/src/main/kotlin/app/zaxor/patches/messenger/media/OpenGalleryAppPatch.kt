// patches/src/main/kotlin/app/zaxor/patches/messenger/media/OpenGalleryAppPatch.kt
// Kotlin / Morphe Patcher 2.7 / Open phone's own gallery app from Messenger composer (100% Non-Root)

package app.zaxor.patches.messenger.media

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerConstants.GALLERY_ACTIVITY_NAME
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureExternalMediaLauncherHooked
import app.zaxor.patches.messenger.shared.ensureManifestActivity
import app.zaxor.patches.messenger.shared.ensureQueriesIntent
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants

@Suppress("unused")
val openGalleryAppPatch = patch(
    name = "Open your gallery app",
    description = "Redirects Messenger's gallery button to your phone's native gallery app via a translucent helper Activity with full image and video MIME support. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.OPEN_GALLERY_APP)
        if (!ensureExternalMediaLauncherHooked()) {
            throw PatchException("Messenger openGalleryApp: Could not hook ActivityLauncher fragment starter")
        }
        var foundComposeResult = false
        classDefForEach { cls ->
            if (foundComposeResult || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (cls.methods.any { "ComposeFragment:externalMediaGalleryActivityResultNullData" in it.stringConstants() }) {
                foundComposeResult = true
            }
        }
        if (!foundComposeResult) {
            throw PatchException("Messenger openGalleryApp: Missing ComposeFragment external media result anchor")
        }

        document("AndroidManifest.xml").use { doc ->
            doc.ensureManifestActivity(
                name = GALLERY_ACTIVITY_NAME,
                exported = false,
                attrs = mapOf("android:theme" to "@android:style/Theme.Translucent.NoTitleBar"),
            )
            doc.ensureQueriesIntent("android.intent.action.PICK", "image/*")
            doc.ensureQueriesIntent("android.intent.action.PICK", "video/*")
        }
    }
}
