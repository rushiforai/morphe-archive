package dev.electroundead.gboardvoice.patches

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch

internal val voiceManifestPatch = resourcePatch(
    description = "Register GigaAM-Dev settings/setup activities, receiver, and storage permission.",
) {
    compatibleWith(VoiceConstants.STOCK)
    finalize { applyVoiceManifest(this) }
}

private fun applyVoiceManifest(context: ResourcePatchContext) = with(context) {
    document("AndroidManifest.xml").use { document ->
        val manifest = document.documentElement
        val application = manifest.childElements("application").firstOrNull()
            ?: error("Could not find application element in AndroidManifest.xml")

        fun ensurePermission(perm: String) {
            val exists = manifest.childElements("uses-permission").any {
                it.androidAttribute("name") == perm
            }
            if (!exists) {
                val el = document.createElement("uses-permission")
                el.setAndroidAttribute("name", perm)
                manifest.insertBefore(el, application)
            }
        }
        ensurePermission("android.permission.RECORD_AUDIO")
        ensurePermission("android.permission.INTERNET")
        ensurePermission("android.permission.MANAGE_EXTERNAL_STORAGE")

        application.setAndroidAttribute("extractNativeLibs", "true")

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

        val settingsActivity = application.childElements("activity").firstOrNull {
            it.androidAttribute("name") == VoiceConstants.SETTINGS_ACTIVITY_CLASS
        } ?: document.createElement("activity").also { application.appendChild(it) }
        settingsActivity.setAndroidAttribute("name", VoiceConstants.SETTINGS_ACTIVITY_CLASS)
        settingsActivity.setAndroidAttribute("exported", "false")
        settingsActivity.setAndroidAttribute(
            "configChanges",
            "orientation|screenSize|smallestScreenSize|screenLayout|uiMode",
        )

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