package dev.electroundead.gboardvoice;

import android.content.Context;
import org.json.JSONObject;

public final class VoiceSettingsBackup {
    private static final int SCHEMA_VERSION = 1;

    private VoiceSettingsBackup() {}

    public static String exportJson(Context ctx) throws Exception {
        JSONObject root = new JSONObject();
        root.put("schema", SCHEMA_VERSION);
        root.put(VoiceSettings.KEY_PROVIDER, VoiceSettings.getProvider(ctx));
        root.put(VoiceSettings.KEY_MODEL_VARIANT, VoiceSettings.getModelVariant(ctx));
        root.put(VoiceSettings.KEY_GIGAAM_MULTI_LANGUAGE, VoiceSettings.getGigaAmMultiLanguage(ctx));
        root.put(VoiceSettings.KEY_TINYASR_PACK, VoiceSettings.getTinyAsrPack(ctx));
        root.put(VoiceSettings.KEY_TINYASR_LANGUAGE, VoiceSettings.getTinyAsrLanguage(ctx));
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
        return root.toString(2);
    }

    public static void importJson(Context ctx, String json) throws Exception {
        JSONObject root = new JSONObject(json);
        if (root.has(VoiceSettings.KEY_PROVIDER)) VoiceSettings.setProvider(ctx, root.getString(VoiceSettings.KEY_PROVIDER));
        if (root.has(VoiceSettings.KEY_MODEL_VARIANT)) VoiceSettings.setModelVariant(ctx, root.getString(VoiceSettings.KEY_MODEL_VARIANT));
        if (root.has(VoiceSettings.KEY_GIGAAM_MULTI_LANGUAGE)) VoiceSettings.setGigaAmMultiLanguage(ctx, root.getString(VoiceSettings.KEY_GIGAAM_MULTI_LANGUAGE));
        if (root.has(VoiceSettings.KEY_TINYASR_PACK)) VoiceSettings.setTinyAsrPack(ctx, root.getString(VoiceSettings.KEY_TINYASR_PACK));
        if (root.has(VoiceSettings.KEY_TINYASR_LANGUAGE)) VoiceSettings.setTinyAsrLanguage(ctx, root.getString(VoiceSettings.KEY_TINYASR_LANGUAGE));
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
    }
}