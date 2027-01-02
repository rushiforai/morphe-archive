package dev.electroundead.gboardvoice;

import android.content.Context;
import org.json.JSONObject;
import java.util.List;

public final class VoiceSettingsBackup {
    private static final int SCHEMA_VERSION = 2;

    private VoiceSettingsBackup() {}

    public static void writePanelConfig(JSONObject root, VoicePanelConfig config) throws Exception {
        if (root == null) return;
        VoicePanelConfig safe = config == null ? VoicePanelConfig.defaultConfig() : config;
        root.put(VoiceSettings.KEY_PANEL_CONFIG, safe.toJson());
    }

    public static VoicePanelConfig readPanelConfig(JSONObject root) {
        if (root == null || !root.has(VoiceSettings.KEY_PANEL_CONFIG)) return null;
        return VoicePanelConfig.fromJson(root.optString(VoiceSettings.KEY_PANEL_CONFIG, null));
    }

    public static void writeTinyAsrEnabledLangs(JSONObject root, List<String> langs) throws Exception {
        if (root == null) return;
        root.put(VoiceSettings.KEY_TINYASR_ENABLED_LANGS, VoiceSettings.formatEnabledLangsCsv(langs));
    }

    public static List<String> readTinyAsrEnabledLangs(JSONObject root) {
        if (root == null || !root.has(VoiceSettings.KEY_TINYASR_ENABLED_LANGS)) return null;
        return VoiceSettings.parseEnabledLangsCsv(root.optString(VoiceSettings.KEY_TINYASR_ENABLED_LANGS, ""));
    }

    public static String exportJson(Context ctx) throws Exception {
        JSONObject root = new JSONObject();
        root.put("schema", SCHEMA_VERSION);
        root.put(VoiceSettings.KEY_PROVIDER, VoiceSettings.getProvider(ctx));
        root.put(VoiceSettings.KEY_MODEL_VARIANT, VoiceSettings.getModelVariant(ctx));
        root.put(VoiceSettings.KEY_GIGAAM_MULTI_LANGUAGE, VoiceSettings.getGigaAmMultiLanguage(ctx));
        root.put(VoiceSettings.KEY_TINYASR_PACK, VoiceSettings.getTinyAsrPack(ctx));
        root.put(VoiceSettings.KEY_TINYASR_LANGUAGE, VoiceSettings.getTinyAsrLanguage(ctx));
        writeTinyAsrEnabledLangs(root, VoiceSettings.getTinyAsrEnabledLangs(ctx));
        root.put(VoiceSettings.KEY_DICTATION_MODE, VoiceSettings.getDictationMode(ctx));
        root.put(VoiceSettings.KEY_INSERT_TARGET, VoiceSettings.getInsertTarget(ctx));
        root.put(VoiceSettings.KEY_SHARED_FOLDER, VoiceSettings.isUseSharedFolder(ctx));
        root.put(VoiceSettings.KEY_LANGUAGE, VoiceSettings.getLanguage(ctx));
        root.put(VoiceSettings.KEY_THREADS, VoiceSettings.getThreads(ctx));
        root.put(VoiceSettings.KEY_ELEVENLABS_KEY, VoiceSettings.getElevenLabsKey(ctx));
        root.put(VoiceSettings.KEY_DEEPGRAM_KEY, VoiceSettings.getDeepgramKey(ctx));
        root.put(VoiceSettings.KEY_GROQ_KEY, VoiceSettings.getGroqKey(ctx));
        root.put(VoiceSettings.KEY_SPACEBAR_VOICE, VoiceSettings.isSpacebarVoiceEnabled(ctx));
        root.put(VoiceSettings.KEY_SPACEBAR_HOLD, VoiceSettings.isSpacebarHoldMode(ctx));
        root.put(VoiceSettings.KEY_HIDE_HEADER_MIC, VoiceSettings.isHideHeaderMic(ctx));
        root.put(VoiceSettings.KEY_COPY_TO_CLIPBOARD, VoiceSettings.isCopyToClipboard(ctx));
        root.put(VoiceSettings.KEY_SHOW_HISTORY_BUTTON, VoiceSettings.isShowHistoryButton(ctx));
        root.put(VoiceSettings.KEY_IOS_EMOJI_ENABLED, VoiceSettings.isIosEmojiEnabled(ctx));
        root.put(VoiceSettings.KEY_IOS_SOUNDS_ENABLED, VoiceSettings.isIosSoundsEnabled(ctx));
        root.put(VoiceSettings.KEY_IOS_SOUNDS_VOLUME, VoiceSettings.getIosSoundsVolume(ctx));
        root.put(VoiceSettings.KEY_MIC_SENSITIVITY, VoiceSettings.getMicSensitivity(ctx));
        root.put(VoiceSettings.KEY_TTS_ENGINE, VoiceSettings.getTtsEngine(ctx));
        root.put(VoiceSettings.KEY_TTS_VOICE, VoiceSettings.getTtsVoice(ctx));
        root.put(VoiceSettings.KEY_TTS_BUILTIN_VOICE_ID, VoiceSettings.getTtsBuiltinVoiceId(ctx));
        root.put(VoiceSettings.KEY_TTS_SILERO_SPEAKER_ID, VoiceSettings.getTtsSileroSpeakerId(ctx));
        root.put(VoiceSettings.KEY_TTS_SELECTION_EXPAND, VoiceSettings.getTtsSelectionExpand(ctx));
        root.put(VoiceSettings.KEY_TTS_SPEECH_RATE, VoiceSettings.getTtsSpeechRatePercent(ctx));
        root.put(VoiceSettings.KEY_TTS_PITCH, VoiceSettings.getTtsPitchPercent(ctx));
        root.put(VoiceSettings.KEY_TTS_SMART_CLEAN, VoiceSettings.isTtsSmartClean(ctx));
        root.put(VoiceSettings.KEY_TTS_MINI_PLAYER, VoiceSettings.isTtsMiniPlayerEnabled(ctx));
        writePanelConfig(root, VoiceSettings.getPanelConfig(ctx));
        return root.toString(2);
    }

    public static void importJson(Context ctx, String json) throws Exception {
        JSONObject root = new JSONObject(json);
        if (root.has(VoiceSettings.KEY_PROVIDER)) VoiceSettings.setProvider(ctx, root.getString(VoiceSettings.KEY_PROVIDER));
        if (root.has(VoiceSettings.KEY_MODEL_VARIANT)) VoiceSettings.setModelVariant(ctx, root.getString(VoiceSettings.KEY_MODEL_VARIANT));
        if (root.has(VoiceSettings.KEY_GIGAAM_MULTI_LANGUAGE)) VoiceSettings.setGigaAmMultiLanguage(ctx, root.getString(VoiceSettings.KEY_GIGAAM_MULTI_LANGUAGE));
        if (root.has(VoiceSettings.KEY_TINYASR_PACK)) VoiceSettings.setTinyAsrPack(ctx, root.getString(VoiceSettings.KEY_TINYASR_PACK));
        if (root.has(VoiceSettings.KEY_TINYASR_LANGUAGE)) VoiceSettings.setTinyAsrLanguage(ctx, root.getString(VoiceSettings.KEY_TINYASR_LANGUAGE));
        List<String> enabledLangs = readTinyAsrEnabledLangs(root);
        if (enabledLangs != null) VoiceSettings.setTinyAsrEnabledLangs(ctx, enabledLangs);
        if (root.has(VoiceSettings.KEY_DICTATION_MODE)) VoiceSettings.setDictationMode(ctx, root.getString(VoiceSettings.KEY_DICTATION_MODE));
        if (root.has(VoiceSettings.KEY_INSERT_TARGET)) VoiceSettings.setInsertTarget(ctx, root.getString(VoiceSettings.KEY_INSERT_TARGET));
        if (root.has(VoiceSettings.KEY_SHARED_FOLDER)) VoiceSettings.setUseSharedFolder(ctx, root.getBoolean(VoiceSettings.KEY_SHARED_FOLDER));
        if (root.has(VoiceSettings.KEY_LANGUAGE)) VoiceSettings.setLanguage(ctx, root.getString(VoiceSettings.KEY_LANGUAGE));
        if (root.has(VoiceSettings.KEY_THREADS)) VoiceSettings.setThreads(ctx, root.getInt(VoiceSettings.KEY_THREADS));
        if (root.has(VoiceSettings.KEY_ELEVENLABS_KEY)) VoiceSettings.setElevenLabsKey(ctx, root.getString(VoiceSettings.KEY_ELEVENLABS_KEY));
        if (root.has(VoiceSettings.KEY_DEEPGRAM_KEY)) VoiceSettings.setDeepgramKey(ctx, root.getString(VoiceSettings.KEY_DEEPGRAM_KEY));
        if (root.has(VoiceSettings.KEY_GROQ_KEY)) VoiceSettings.setGroqKey(ctx, root.getString(VoiceSettings.KEY_GROQ_KEY));
        if (root.has(VoiceSettings.KEY_SPACEBAR_VOICE)) VoiceSettings.setSpacebarVoiceEnabled(ctx, root.getBoolean(VoiceSettings.KEY_SPACEBAR_VOICE));
        if (root.has(VoiceSettings.KEY_SPACEBAR_HOLD)) VoiceSettings.setSpacebarHoldMode(ctx, root.getBoolean(VoiceSettings.KEY_SPACEBAR_HOLD));
        if (root.has(VoiceSettings.KEY_HIDE_HEADER_MIC)) VoiceSettings.setHideHeaderMic(ctx, root.getBoolean(VoiceSettings.KEY_HIDE_HEADER_MIC));
        if (root.has(VoiceSettings.KEY_COPY_TO_CLIPBOARD)) VoiceSettings.setCopyToClipboard(ctx, root.getBoolean(VoiceSettings.KEY_COPY_TO_CLIPBOARD));
        if (root.has(VoiceSettings.KEY_SHOW_HISTORY_BUTTON)) VoiceSettings.setShowHistoryButton(ctx, root.getBoolean(VoiceSettings.KEY_SHOW_HISTORY_BUTTON));
        if (root.has(VoiceSettings.KEY_IOS_EMOJI_ENABLED)) VoiceSettings.setIosEmojiEnabled(ctx, root.getBoolean(VoiceSettings.KEY_IOS_EMOJI_ENABLED));
        if (root.has(VoiceSettings.KEY_IOS_SOUNDS_ENABLED)) VoiceSettings.setIosSoundsEnabled(ctx, root.getBoolean(VoiceSettings.KEY_IOS_SOUNDS_ENABLED));
        if (root.has(VoiceSettings.KEY_IOS_SOUNDS_VOLUME)) VoiceSettings.setIosSoundsVolume(ctx, root.getInt(VoiceSettings.KEY_IOS_SOUNDS_VOLUME));
        if (root.has(VoiceSettings.KEY_MIC_SENSITIVITY)) VoiceSettings.setMicSensitivity(ctx, root.getString(VoiceSettings.KEY_MIC_SENSITIVITY));
        if (root.has(VoiceSettings.KEY_TTS_ENGINE)) VoiceSettings.setTtsEngine(ctx, root.getString(VoiceSettings.KEY_TTS_ENGINE));
        if (root.has(VoiceSettings.KEY_TTS_VOICE)) VoiceSettings.setTtsVoice(ctx, root.getString(VoiceSettings.KEY_TTS_VOICE));
        if (root.has(VoiceSettings.KEY_TTS_BUILTIN_VOICE_ID)) VoiceSettings.setTtsBuiltinVoiceId(ctx, root.getString(VoiceSettings.KEY_TTS_BUILTIN_VOICE_ID));
        if (root.has(VoiceSettings.KEY_TTS_SILERO_SPEAKER_ID)) VoiceSettings.setTtsSileroSpeakerId(ctx, root.getString(VoiceSettings.KEY_TTS_SILERO_SPEAKER_ID));
        if (root.has(VoiceSettings.KEY_TTS_SELECTION_EXPAND)) VoiceSettings.setTtsSelectionExpand(ctx, root.getString(VoiceSettings.KEY_TTS_SELECTION_EXPAND));
        if (root.has(VoiceSettings.KEY_TTS_SPEECH_RATE)) VoiceSettings.setTtsSpeechRatePercent(ctx, root.getInt(VoiceSettings.KEY_TTS_SPEECH_RATE));
        if (root.has(VoiceSettings.KEY_TTS_PITCH)) VoiceSettings.setTtsPitchPercent(ctx, root.getInt(VoiceSettings.KEY_TTS_PITCH));
        if (root.has(VoiceSettings.KEY_TTS_SMART_CLEAN)) VoiceSettings.setTtsSmartClean(ctx, root.getBoolean(VoiceSettings.KEY_TTS_SMART_CLEAN));
        if (root.has(VoiceSettings.KEY_TTS_MINI_PLAYER)) VoiceSettings.setTtsMiniPlayerEnabled(ctx, root.getBoolean(VoiceSettings.KEY_TTS_MINI_PLAYER));
        VoicePanelConfig panelCfg = readPanelConfig(root);
        if (panelCfg != null) VoiceSettings.setPanelConfig(ctx, panelCfg);
    }
}