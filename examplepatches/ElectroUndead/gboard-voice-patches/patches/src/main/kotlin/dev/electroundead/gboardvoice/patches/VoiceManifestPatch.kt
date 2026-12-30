package dev.electroundead.gboardvoice.patches

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch

internal val voiceManifestPatch = resourcePatch(
    description = "Register GigaAM-Dev voice setup activity, model receiver, and microphone/network/storage permissions.",
) {
    compatibleWith(VoiceConstants.STOCK)
    compatibleWith(VoiceConstants.PATCHED)
    finalize { applyVoiceManifest(this) }
}

private fun applyVoiceManifest(context: ResourcePatchContext) = with(context) {
    document("AndroidManifest.xml").use { document ->
        val manifest = document.documentElement
        val application = manifest.childElements("application").firstOrNull()
            ?: error("Could not find application element in AndroidManifest.xml")

        ensureUsesPermission(document, "android.permission.RECORD_AUDIO")
        ensureUsesPermission(document, "android.permission.INTERNET")
        ensureUsesPermission(document, "android.permission.MANAGE_EXTERNAL_STORAGE")

        val setupActivity = application.childElements("activity").firstOrNull {
            it.androidAttribute("name") == VoiceConstants.SETUP_ACTIVITY_CLASS
        } ?: document.createElement("activity").also { application.appendChild(it) }
        setupActivity.setAndroidAttribute("name", VoiceConstants.SETUP_ACTIVITY_CLASS)
        setupActivity.setAndroidAttribute("exported", "false")
        setupActivity.setAndroidAttribute("excludeFromRecents", "true")
        setupActivity.setAndroidAttribute("clearTaskOnLaunch", "true")
        setupActivity.setAndroidAttribute("launchMode", "singleTask")
        setupActivity.setAndroidAttribute("taskAffinity", "")
        setupActivity.setAndroidAttribute(
            "configChanges",
            "orientation|screenSize|smallestScreenSize|screenLayout|uiMode",
        )
        setupActivity.setAndroidAttribute("theme", "@android:style/Theme.Translucent.NoTitleBar")

        val receiver = application.childElements("receiver").firstOrNull {
            it.androidAttribute("name") == VoiceConstants.MODEL_RECEIVER_CLASS
        } ?: document.createElement("receiver").also { application.appendChild(it) }
        receiver.setAndroidAttribute("name", VoiceConstants.MODEL_RECEIVER_CLASS)
        receiver.setAndroidAttribute("exported", "true")
        val hasAction = receiver.childElements("intent-filter").any { filter ->
            filter.childElements("action").any { it.androidAttribute("name") == VoiceConstants.CONTROL_ACTION }
        }
        if (!hasAction) {
            val intentFilter = document.createElement("intent-filter")
            val action = document.createElement("action")
            action.setAndroidAttribute("name", VoiceConstants.CONTROL_ACTION)
            intentFilter.appendChild(action)
            receiver.appendChild(intentFilter)
        }
    }
}
