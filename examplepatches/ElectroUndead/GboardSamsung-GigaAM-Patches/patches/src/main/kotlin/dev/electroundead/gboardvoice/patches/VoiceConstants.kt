package dev.electroundead.gboardvoice.patches

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object VoiceConstants {
    const val CATEGORY_GBOARD_ASR = "Gboard ASR"

    const val PACKAGE_NAME = "com.google.android.inputmethod.latin"
    const val PATCHED_PACKAGE_NAME = "gboardsamsung.com.google.android.inputmethod.latin"
    const val DEFAULT_STANDALONE_PACKAGE_NAME = "gboardasr.com.google.android.inputmethod.latin"

    const val EXTENSION_RESOURCE = "extensions/gboard-voice.rve"

    const val RUNTIME_CLASS = "Ldev/electroundead/gboardvoice/VoiceRuntime;"
    const val SPACEBAR_RUNTIME_CLASS = "Ldev/electroundead/gboardvoice/VoiceSpacebarRuntime;"
    const val YANDEX_DICT_RUNTIME_CLASS = "Ldev/electroundead/gboardvoice/yandexdict/GboardYandexDictRuntime;"
    const val IOS_SOUNDS_RUNTIME_CLASS = "Ldev/electroundead/gboardvoice/iossounds/GboardIosSoundsRuntime;"

    const val SETTINGS_ACTIVITY_CLASS = "dev.electroundead.gboardvoice.VoiceSettingsActivity"
    const val SETUP_ACTIVITY_CLASS = "dev.electroundead.gboardvoice.VoiceSetupActivity"
    const val MODEL_RECEIVER_CLASS = "dev.electroundead.gboardvoice.VoiceModelReceiver"
    const val CONTROL_ACTION = "dev.electroundead.gboardvoice.CONTROL"

    const val TTS_SETTINGS_ACTIVITY_CLASS = "dev.electroundead.gboardvoice.tts.TtsSettingsActivity"
    const val TTS_PROCESS_TEXT_ACTIVITY_CLASS = "dev.electroundead.gboardvoice.tts.TtsProcessTextActivity"
    const val TTS_CONTROL_RECEIVER_CLASS = "dev.electroundead.gboardvoice.tts.TtsControlReceiver"
    const val TTS_QUICK_TILE_SERVICE_CLASS = "dev.electroundead.gboardvoice.tts.TtsQuickTileService"
    const val TTS_SCREEN_READER_SERVICE_CLASS = "dev.electroundead.gboardvoice.tts.TtsScreenReaderService"
    const val TTS_PLAYBACK_SERVICE_CLASS = "dev.electroundead.gboardvoice.tts.TtsPlaybackService"
    const val TTS_SYSTEM_SERVICE_CLASS = "dev.electroundead.gboardvoice.tts.TtsSystemService"
    const val TTS_AUDIO_PROVIDER_CLASS = "dev.electroundead.gboardvoice.tts.TtsAudioProvider"
    const val TTS_ACTION_STOP = "dev.electroundead.gboardvoice.tts.ACTION_STOP"
    const val TTS_ACTION_CYCLE_SPEED = "dev.electroundead.gboardvoice.tts.ACTION_CYCLE_SPEED"
    const val TTS_ACTION_SPEED_DOWN = "dev.electroundead.gboardvoice.tts.ACTION_SPEED_DOWN"
    const val TTS_ACTION_SPEED_UP = "dev.electroundead.gboardvoice.tts.ACTION_SPEED_UP"
    const val MYTTS_PACKAGE = "com.andreykamd.mykeyboard.tts"

    const val FEATURE_MARKER = "dev.electroundead.gboardvoice.feature.voice_v2"
    const val FEATURE_ENGINE_GIGAAM = "dev.electroundead.gboardvoice.feature.engine_gigaam"
    const val FEATURE_ENGINE_TINYASR = "dev.electroundead.gboardvoice.feature.engine_tinyasr"
    const val FEATURE_SPACEBAR_VOICE = "dev.electroundead.gboardvoice.feature.spacebar_voice"
    const val FEATURE_YANDEX_DICT = "dev.electroundead.gboardvoice.feature.yandex_dict"
    const val FEATURE_PER_APP_LANGUAGE = "dev.electroundead.gboardvoice.feature.per_app_language"
    const val FEATURE_IOS_EMOJI = "dev.electroundead.gboardvoice.feature.ios_emoji"
    const val FEATURE_IOS_SOUNDS = "dev.electroundead.gboardvoice.feature.ios_sounds"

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

    const val YANDEX_DICT_ON_INPUT_SESSION_STARTED =
        "$YANDEX_DICT_RUNTIME_CLASS->onInputSessionStarted(Ljava/lang/Object;Landroid/view/inputmethod/EditorInfo;)V"
    const val YANDEX_DICT_ON_INPUT_EVENT =
        "$YANDEX_DICT_RUNTIME_CLASS->onInputEvent(Ljava/lang/Object;)V"
    const val YANDEX_DICT_ON_SOFT_KEY_BOUND =
        "$YANDEX_DICT_RUNTIME_CLASS->onSoftKeyBound(Landroid/view/View;)V"
    const val YANDEX_DICT_REGISTER_ACCESS_POINTS_MANAGER =
        "$YANDEX_DICT_RUNTIME_CLASS->registerAccessPointsManager(Ljava/lang/Object;)V"

    const val IOS_SOUNDS_ON_INPUT_STARTED =
        "$IOS_SOUNDS_RUNTIME_CLASS->onInputSessionStarted(Ljava/lang/Object;)V"
    const val IOS_SOUNDS_ON_WINDOW_HIDDEN =
        "$IOS_SOUNDS_RUNTIME_CLASS->onWindowHidden()V"

    val SETTINGS_XML_PATHS = listOf("res/xml/settings.xml", "res/xml/settings_legacy.xml")

    val STOCK = compatibility(PACKAGE_NAME)
    val PATCHED = compatibility(PATCHED_PACKAGE_NAME)

    private fun compatibility(packageName: String) = Compatibility(
        name = "Gboard",
        packageName = packageName,
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1A73E8,
        signatures = emptySet(),
        targets = listOf(
            AppTarget(version = null, isExperimental = false),
        ),
    )
}
