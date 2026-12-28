package dev.electroundead.gboardvoice.patches

import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8_3Release

internal object VoiceConstants {
    const val PACKAGE_NAME = "com.google.android.inputmethod.latin"
    const val PATCHED_PACKAGE_NAME = "gboardsamsung.com.google.android.inputmethod.latin"

    const val EXTENSION_RESOURCE = "extensions/gboard-voice.rve"

    const val RUNTIME_CLASS = "Ldev/electroundead/gboardvoice/VoiceRuntime;"
    const val SPACEBAR_RUNTIME_CLASS = "Ldev/electroundead/gboardvoice/VoiceSpacebarRuntime;"
    const val SETTINGS_ACTIVITY_CLASS = "dev.electroundead.gboardvoice.VoiceSettingsActivity"
    const val SETUP_ACTIVITY_CLASS = "dev.electroundead.gboardvoice.VoiceSetupActivity"
    const val MODEL_RECEIVER_CLASS = "dev.electroundead.gboardvoice.VoiceModelReceiver"
    const val CONTROL_ACTION = "dev.electroundead.gboardvoice.CONTROL"
    const val FEATURE_MARKER = "dev.electroundead.gboardvoice.feature.voice_v2"

    const val ON_INPUT_VIEW_STARTED =
        "$RUNTIME_CLASS->onInputViewStarted(Ljava/lang/Object;)V"
    const val ON_INPUT_WINDOW_HIDDEN = "$RUNTIME_CLASS->onInputWindowHidden()V"
    const val ON_START_RECOGNITION =
        "$RUNTIME_CLASS->onStartRecognition(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z"
    const val ON_STOP_RECOGNITION = "$RUNTIME_CLASS->onStopRecognition()V"
    const val ON_SMART_DICTATION_START =
        "$RUNTIME_CLASS->onSmartDictationStart(Ljava/lang/Object;)Z"
    const val ON_SMART_DICTATION_STOP =
        "$RUNTIME_CLASS->onSmartDictationStop(Ljava/lang/Object;)V"
    const val ON_VOICE_BUTTON = "$RUNTIME_CLASS->onVoiceButtonPressed()Z"
    const val IS_SMART_DICTATION_ACTIVE = "$RUNTIME_CLASS->isSmartDictationActive()Z"
    const val ON_SOFT_KEYBOARD_TOUCH =
        "$RUNTIME_CLASS->onSoftKeyboardTouch(Landroid/view/View;Landroid/view/MotionEvent;)Z"

    const val ON_SPACEBAR_HOLDER_TOUCH =
        "$SPACEBAR_RUNTIME_CLASS->onHolderTouch(Landroid/view/View;Landroid/view/MotionEvent;)Z"
    const val AFTER_SOFT_KEY_BIND =
        "$SPACEBAR_RUNTIME_CLASS->afterSoftKeyBind(Landroid/view/View;)V"

    val STOCK = gboardCompatibility18_8_3Release()
}