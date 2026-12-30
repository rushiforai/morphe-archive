package dev.electroundead.gboardvoice.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Document

private const val APP_LANG_CLASS = "Ldev/electroundead/gboardvoice/applanguage/AppLanguageRuntime;"
private const val APP_LANG_ACTIVITY = "dev.electroundead.gboardvoice.applanguage.AppLanguageActivity"
private const val QUERY_ALL_PACKAGES = "android.permission.QUERY_ALL_PACKAGES"

internal val perAppLanguageResourcePatch = resourcePatch(
    description = "Register AppLanguageActivity, QUERY_ALL_PACKAGES, and feature marker.",
) {
    compatibleWith(VoiceConstants.STOCK)
    compatibleWith(VoiceConstants.PATCHED)
    finalize {
        document("AndroidManifest.xml").use { addAppLanguageManifest(it) }
        applyFeatureMarker(this, VoiceConstants.FEATURE_PER_APP_LANGUAGE)
    }
}

@Suppress("unused")
val perAppKeyboardLanguagePatch = bytecodePatch(
    name = "Per-app keyboard language",
    description = "Adds an \"App keyboard language\" screen in Gboard ASR settings: " +
        "pick which Gboard language activates automatically for each installed app (works standalone without Voice).",
    default = true,
) {
    compatibleWith(VoiceConstants.STOCK)
    compatibleWith(VoiceConstants.PATCHED)
    category(VoiceConstants.CATEGORY_GBOARD_ASR)

    dependsOn(
        voiceExtensionCarrierPatch,
        voiceSignatureBypassPatch,
        voiceSettingsHubPatch,
        perAppLanguageResourcePatch,
    )

    execute {
        val imsClass = findGoogleInputMethodServiceClass()
        val onStartInputView = imsClass.methods.firstOrNull {
            it.name == "onStartInputView" &&
                it.parameterTypes == listOf("Landroid/view/inputmethod/EditorInfo;", "Z") &&
                it.returnType == "V"
        } ?: error("Per-app keyboard language: onStartInputView not found in ${imsClass.type}")

        onStartInputView.addInstructions(
            0,
            "invoke-static/range {p0 .. p2}, ${APP_LANG_CLASS}->onInputViewStarted(" +
                "Ljava/lang/Object;Landroid/view/inputmethod/EditorInfo;Z)V",
        )
    }
}

private fun addAppLanguageManifest(document: Document) {
    ensureUsesPermission(document, QUERY_ALL_PACKAGES)
    val application = document.documentElement.childElements("application").firstOrNull()
        ?: error("Could not find the application element in AndroidManifest.xml")

    val activity = application.childElements("activity")
        .firstOrNull { it.androidAttribute("name") == APP_LANG_ACTIVITY }
        ?: document.createElement("activity").also(application::appendChild)
    activity.setAndroidAttribute("name", APP_LANG_ACTIVITY)
    activity.setAndroidAttribute("exported", "false")
    activity.setAndroidAttribute("theme", "@android:style/Theme.DeviceDefault.DayNight")
}
