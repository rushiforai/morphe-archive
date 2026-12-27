package dev.electroundead.gboardvoice.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val YANDEX_DICT_RUNTIME_CLASS =
    "Ldev/electroundead/gboardvoice/yandexdict/GboardYandexDictRuntime;"
private const val ON_INPUT_SESSION_STARTED =
    "${YANDEX_DICT_RUNTIME_CLASS}->onInputSessionStarted(Ljava/lang/Object;Landroid/view/inputmethod/EditorInfo;)V"
private const val ON_INPUT_EVENT =
    "${YANDEX_DICT_RUNTIME_CLASS}->onInputEvent(Ljava/lang/Object;)V"

internal val yandexDictHookPatch = bytecodePatch(
    description = "Hook Gboard InputMethodService lifecycle and selection updates for the external YDIC offline dictionary.",
) {
    compatibleWith(VoiceConstants.STOCK)
    dependsOn(voiceExtensionCarrierPatch)

    execute {
        val imsClass = mutableClassDefByOrNull { classDef ->
            classDef.superclass == "Landroid/inputmethodservice/InputMethodService;" &&
                classDef.methods.any { it.name == "onStartInputView" } &&
                classDef.methods.any { it.name == "onWindowHidden" }
        } ?: error("GboardVoice: InputMethodService subclass not found for YandexDictHookPatch")

        imsClass.methods.firstOrNull {
            it.name == "onStartInput" &&
                it.parameterTypes == listOf("Landroid/view/inputmethod/EditorInfo;", "Z")
        }?.let { method ->
            method.addInstructions(0, "invoke-static/range {p0 .. p1}, $ON_INPUT_SESSION_STARTED")
        }

        imsClass.methods.firstOrNull {
            it.name == "onStartInputView" &&
                it.parameterTypes == listOf("Landroid/view/inputmethod/EditorInfo;", "Z")
        }?.let { method ->
            method.addInstructions(0, "invoke-static/range {p0 .. p1}, $ON_INPUT_SESSION_STARTED")
        }

        imsClass.methods.firstOrNull {
            it.name == "onUpdateSelection" &&
                it.parameterTypes == listOf("I", "I", "I", "I", "I", "I")
        }?.let { method ->
            method.addInstructions(0, "invoke-static/range {p0 .. p0}, $ON_INPUT_EVENT")
        }
    }
}
