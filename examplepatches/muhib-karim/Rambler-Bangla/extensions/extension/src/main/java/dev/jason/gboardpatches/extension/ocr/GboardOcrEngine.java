package dev.jason.gboardpatches.extension.ocr;

public enum GboardOcrEngine {
    LATIN("latin", "taser_tflite_gocrlatin_mbv2_scriptid_aksara_layout_gcn_mobile", "en",
            "play-services-mlkit-text-recognition", "text-recognition", "optional-module-text-latin",
            "com.google.android.gms.vision.ocr", "com.google.mlkit.dynamite.text.latin",
            new String[]{"vision.ocr"}, 1),
    CHINESE("chinese", "taser_tflite_gocrchinese_and_latin_mbv2_aksara_layout_gcn_mobile", "zh",
            "play-services-mlkit-text-recognition-chinese", "text-recognition-chinese", "optional-module-text-chinese",
            "com.google.android.gms.mlkit_ocr_chinese", "com.google.mlkit.dynamite.text.chinese",
            new String[]{"mlkit.ocr.common", "mlkit.ocr.chinese"}, 2),
    JAPANESE("japanese", "taser_tflite_gocrjapanese_and_latin_mbv2_aksara_layout_gcn_mobile", "ja",
            "play-services-mlkit-text-recognition-japanese", "text-recognition-japanese", "optional-module-text-japanese",
            "com.google.android.gms.mlkit_ocr_japanese", "com.google.mlkit.dynamite.text.japanese",
            new String[]{"mlkit.ocr.japanese"}, 4),
    KOREAN("korean", "taser_tflite_gocrkorean_and_latin_mbv2_aksara_layout_gcn_mobile", "ko",
            "play-services-mlkit-text-recognition-korean", "text-recognition-korean", "optional-module-text-korean",
            "com.google.android.gms.mlkit_ocr_korean", "com.google.mlkit.dynamite.text.korean",
            new String[]{"mlkit.ocr.korean"}, 5),
    DEVANAGARI("devanagari", "taser_tflite_gocrdevanagari_and_latin_mbv2_aksara_layout_gcn_mobile", "hi",
            "play-services-mlkit-text-recognition-devanagari", "text-recognition-devanagari",
            "optional-module-text-devanagari", "com.google.android.gms.mlkit_ocr_devanagari",
            "com.google.mlkit.dynamite.text.devanagari", new String[]{"mlkit.ocr.devanagari"}, 3);

    private final String settingsValue, configLabel, languageHint, thinLoggingLibraryName,
            thickLoggingLibraryName, optionalModuleName, thinModuleId, thickModuleId;
    private final String[] requestFeatureNames;
    private final int languageOption;

    GboardOcrEngine(String settingsValue, String configLabel, String languageHint, String thinLog, String thickLog,
            String optionalModule, String thinId, String thickId, String[] features, int langOpt) {
        this.settingsValue = settingsValue; this.configLabel = configLabel; this.languageHint = languageHint;
        this.thinLoggingLibraryName = thinLog; this.thickLoggingLibraryName = thickLog;
        this.optionalModuleName = optionalModule; this.thinModuleId = thinId; this.thickModuleId = thickId;
        this.requestFeatureNames = features.clone(); this.languageOption = langOpt;
    }

    public String getSettingsValue() { return settingsValue; }
    public String getConfigLabel() { return configLabel; }
    public String getLanguageHint() { return languageHint; }
    public String getLoggingLibraryName(boolean thick) { return thick ? thickLoggingLibraryName : thinLoggingLibraryName; }
    public String getOptionalModuleName() { return optionalModuleName; }
    public String getModuleId(boolean thick) { return thick ? thickModuleId : thinModuleId; }
    public String getThinModuleId() { return thinModuleId; }
    public String getThickModuleId() { return thickModuleId; }
    public String[] getRequestFeatureNames() { return requestFeatureNames.clone(); }
    public int getLanguageOption() { return languageOption; }
    public boolean usesPayloadAwareThinInit() { return this != LATIN; }

    public static GboardOcrEngine fromValue(String value) {
        for (GboardOcrEngine e : values()) if (e.settingsValue.equals(value)) return e;
        return LATIN;
    }
}
