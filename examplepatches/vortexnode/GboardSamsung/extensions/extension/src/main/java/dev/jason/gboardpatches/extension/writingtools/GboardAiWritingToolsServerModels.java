package dev.jason.gboardpatches.extension.writingtools;

public final class GboardAiWritingToolsServerModels {
    public static final String FLAG_MODEL_VERSION = "writing_helper_model_version";
    public static final String FLAG_VOICE_INPUT_MODEL_VERSION =
            "writing_helper_voice_input_model_version";
    public static final String FLAG_TEXT_STYLIZATION_MODEL_VERSION =
            "writing_helper_text_stylization_model_version";

    public static final String PROOFREAD_MODEL = "202408051448_prod_sd_config";
    public static final String STYLIZATION_MODEL = "202504090000_writing_tools_config";

    private GboardAiWritingToolsServerModels() {
    }

    public static boolean isModelFlag(String flagName) {
        return FLAG_MODEL_VERSION.equals(flagName)
                || FLAG_VOICE_INPUT_MODEL_VERSION.equals(flagName)
                || FLAG_TEXT_STYLIZATION_MODEL_VERSION.equals(flagName);
    }

    public static Object serverModelValue(
            String flagName,
            Object originalResult,
            String backendType) {
        if (!(originalResult instanceof String)
                || !GboardAiWritingToolsSettings.BACKEND_GBOARD_SERVER.equals(backendType)) {
            return originalResult;
        }
        if (FLAG_MODEL_VERSION.equals(flagName)
                || FLAG_VOICE_INPUT_MODEL_VERSION.equals(flagName)) {
            return PROOFREAD_MODEL;
        }
        if (FLAG_TEXT_STYLIZATION_MODEL_VERSION.equals(flagName)) {
            return STYLIZATION_MODEL;
        }
        return originalResult;
    }
}
