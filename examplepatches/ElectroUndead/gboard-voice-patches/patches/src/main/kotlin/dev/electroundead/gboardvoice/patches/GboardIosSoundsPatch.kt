package dev.electroundead.gboardvoice.patches

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import java.io.File

private val IOS_SOUND_FILES = listOf(
    "iOS/key.mp3",
    "iOS/back.mp3",
    "iOS/function.mp3",
)

internal val iosSoundsHookPatch = bytecodePatch(
    description = "Hook InputMethodService lifecycle for standalone iOS keyboard sounds when Samsung Custom Key Sounds is absent.",
) {
    compatibleWith(VoiceConstants.STOCK)
    compatibleWith(VoiceConstants.PATCHED)
    dependsOn(voiceExtensionCarrierPatch)

    execute {
        val imsClass = findGoogleInputMethodServiceClass()
        val onStartInputView = imsClass.methods.firstOrNull {
            it.name == "onStartInputView" &&
                it.parameterTypes == listOf("Landroid/view/inputmethod/EditorInfo;", "Z") &&
                it.returnType == "V"
        } ?: error("iOS Keyboard Sounds: onStartInputView not found in ${imsClass.type}")
        val onWindowHidden = imsClass.methods.firstOrNull {
            it.name == "onWindowHidden" &&
                it.parameterTypes.isEmpty() &&
                it.returnType == "V"
        } ?: error("iOS Keyboard Sounds: onWindowHidden not found in ${imsClass.type}")

        onStartInputView.applyVoidExitLifecycleDelegate(
            VoiceConstants.IOS_SOUNDS_ON_INPUT_STARTED,
            "p0 .. p0",
        )
        onWindowHidden.applyVoidExitLifecycleDelegate(
            VoiceConstants.IOS_SOUNDS_ON_WINDOW_HIDDEN,
            "",
        )
    }
}

@Suppress("unused")
val gboardIosSoundsPatch = resourcePatch(
    name = "iOS Keyboard Sounds",
    description = "Bundles the iOS keyboard sound pack (key, backspace, function). Works with GboardSamsung Custom Key Sounds and also standalone on stock Gboard.",
    default = true,
) {
    compatibleWith(VoiceConstants.STOCK)
    compatibleWith(VoiceConstants.PATCHED)
    category(VoiceConstants.CATEGORY_GBOARD_ASR)
    dependsOn(
        iosSoundsHookPatch,
        voiceSignatureBypassPatch,
        voiceSettingsHubPatch,
    )

    finalize {
        val cl = VoiceConstants::class.java.classLoader
        for (relPath in IOS_SOUND_FILES) {
            val resPath = "iossounds/$relPath"
            val stream = cl.getResourceAsStream(resPath)
                ?: error("Missing bundled iOS sound resource: $resPath")
            val dest = File(get("assets"), "gboard_custom_key_sounds/$relPath")
            dest.parentFile?.mkdirs()
            stream.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            }
        }
        applyFeatureMarker(this, VoiceConstants.FEATURE_IOS_SOUNDS)
    }
}
