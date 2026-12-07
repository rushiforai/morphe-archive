// patches/src/main/kotlin/app/zaxor/patches/messenger/privacy/LiveCaptionsOnCallsPatch.kt
// Kotlin / Morphe Patcher 2.7 / On-device Android 13+ live call captions sharing WebRTC PCM hook

package app.zaxor.patches.messenger.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureCallAudioPipelineHooked
import app.zaxor.patches.messenger.shared.ensureQueriesIntent
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

@Suppress("unused")
val liveCaptionsOnCallsPatch = patch(
    name = "Live captions on calls",
    description = "Pipes far-end call audio into Android 13+ on-device SpeechRecognizer to render live real-time captions during voice and video calls without root. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.LIVE_CAPTIONS_ON_CALLS)
        if (!ensureCallAudioPipelineHooked()) {
            throw PatchException("Messenger liveCaptionsOnCalls: Could not hook WebRTC audio pipeline")
        }
        document("AndroidManifest.xml").use { doc ->
            doc.ensureQueriesIntent("android.speech.RecognitionService")
        }
    }
}
