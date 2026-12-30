package dev.electroundead.gboardvoice.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

internal val yandexDictResourcePatch = resourcePatch(
    description = "Register storage permission and feature marker for the External YDIC Dictionary.",
) {
    compatibleWith(VoiceConstants.STOCK)
    compatibleWith(VoiceConstants.PATCHED)
    finalize {
        document("AndroidManifest.xml").use {
            ensureUsesPermission(it, "android.permission.MANAGE_EXTERNAL_STORAGE")
        }
        applyFeatureMarker(this, VoiceConstants.FEATURE_YANDEX_DICT)
    }
}

@Suppress("unused")
val gboardYandexDictPatch = bytecodePatch(
    name = "External YDIC Dictionary",
    description = "Adds an external offline .ydic dictionary strip with prefix/next-word suggestions, stock-strip hiding, and spacebar autocorrect (independent of Voice).",
    default = true,
) {
    compatibleWith(VoiceConstants.STOCK)
    compatibleWith(VoiceConstants.PATCHED)
    category(VoiceConstants.CATEGORY_GBOARD_ASR)
    dependsOn(
        voiceExtensionCarrierPatch,
        voiceSignatureBypassPatch,
        voiceSettingsHubPatch,
        yandexDictResourcePatch,
    )

    execute {
        val imsClass = findGoogleInputMethodServiceClass()

        imsClass.methods.firstOrNull {
            it.name == "onStartInput" &&
                it.parameterTypes == listOf("Landroid/view/inputmethod/EditorInfo;", "Z")
        }?.let { method ->
            method.addInstructions(0, "invoke-static/range {p0 .. p1}, ${VoiceConstants.YANDEX_DICT_ON_INPUT_SESSION_STARTED}")
        }

        imsClass.methods.firstOrNull {
            it.name == "onStartInputView" &&
                it.parameterTypes == listOf("Landroid/view/inputmethod/EditorInfo;", "Z")
        }?.let { method ->
            method.addInstructions(0, "invoke-static/range {p0 .. p1}, ${VoiceConstants.YANDEX_DICT_ON_INPUT_SESSION_STARTED}")
        }

        imsClass.methods.firstOrNull {
            it.name == "onUpdateSelection" &&
                it.parameterTypes == listOf("I", "I", "I", "I", "I", "I")
        }?.let { method ->
            method.addInstructions(0, "invoke-static/range {p0 .. p0}, ${VoiceConstants.YANDEX_DICT_ON_INPUT_EVENT}")
        }

        // Capture Gboard's AccessPointsManager instance so dismissing the YDIC strip with "x"
        // (when "Hide stock suggestions" is enabled) can natively switch the header from stock
        // Google candidates to the clickable toolbar shortcuts via KeyboardViewController.
        val accessPointsManagerClass = mutableClassDefByOrNull { classDef ->
            classDef.methods.any { method ->
                method.implementation?.instructions?.any {
                    it.isReference("Can't handle click event: The access points are not showing")
                } == true
            }
        }
        accessPointsManagerClass?.methods
            ?.filter { it.name == "<init>" && it.implementation != null }
            ?.forEach { ctor ->
                ctor.applyVoidExitLifecycleDelegate(
                    VoiceConstants.YANDEX_DICT_REGISTER_ACCESS_POINTS_MANAGER,
                    "p0",
                )
            }
    }

    finalize {
        hookSoftKeyBindAfter(VoiceConstants.YANDEX_DICT_ON_SOFT_KEY_BOUND)
    }
}
