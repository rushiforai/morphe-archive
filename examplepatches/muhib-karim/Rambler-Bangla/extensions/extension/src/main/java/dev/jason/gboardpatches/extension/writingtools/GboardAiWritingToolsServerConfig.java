package dev.jason.gboardpatches.extension.writingtools;

import java.util.Map;

/**
 * Verified server-side Writing Tools endpoint and model configuration pins.
 * Fails closed on host overrides when preferences are unreadable or malformed.
 */
final class GboardAiWritingToolsServerConfig {
    static final String FLAG_WRITING_HELPER_SERVER_TARGET = "writing_helper_server_target";
    static final String FLAG_GBOARD_IMAGEN_API_HOST = "gboard_imagen_api_host";
    static final String FLAG_WRITING_HELPER_MODEL_VERSION = "writing_helper_model_version";
    static final String FLAG_WRITING_HELPER_VOICE_MODEL_VERSION = "writing_helper_voice_input_model_version";
    static final String FLAG_WRITING_HELPER_TEXT_STYLIZATION_MODEL_VERSION = "writing_helper_text_stylization_model_version";

    static final String GBOARD_SERVER_HOST = "gboardimagen-pa.googleapis.com";
    static final String SERVER_WRITING_CONFIGURATION = "202408051448_prod_sd_config";
    static final String SERVER_STYLIZATION_CONFIGURATION = "composer_stylization_base";

    private GboardAiWritingToolsServerConfig() {}

    static boolean isServerHostFlag(String flagName) {
        return FLAG_WRITING_HELPER_SERVER_TARGET.equals(flagName)
                || FLAG_GBOARD_IMAGEN_API_HOST.equals(flagName);
    }

    static boolean isServerModelFlag(String flagName) {
        return FLAG_WRITING_HELPER_MODEL_VERSION.equals(flagName)
                || FLAG_WRITING_HELPER_VOICE_MODEL_VERSION.equals(flagName)
                || FLAG_WRITING_HELPER_TEXT_STYLIZATION_MODEL_VERSION.equals(flagName);
    }

    static String overrideForFlag(String flagName) {
        if (flagName == null) return null;
        return switch (flagName) {
            case FLAG_WRITING_HELPER_SERVER_TARGET, FLAG_GBOARD_IMAGEN_API_HOST -> GBOARD_SERVER_HOST;
            case FLAG_WRITING_HELPER_MODEL_VERSION, FLAG_WRITING_HELPER_VOICE_MODEL_VERSION -> SERVER_WRITING_CONFIGURATION;
            case FLAG_WRITING_HELPER_TEXT_STYLIZATION_MODEL_VERSION -> SERVER_STYLIZATION_CONFIGURATION;
            default -> null;
        };
    }

    static boolean allowsHostOverride(Map<String, ?> prefValues, String enabledKey,
            String backendKey, boolean defaultEnabled) {
        if (prefValues == null) return false;
        Object enabledVal = prefValues.get(enabledKey);
        if (enabledVal != null && !(enabledVal instanceof Boolean)) return false;
        boolean enabled = enabledVal instanceof Boolean b ? b : defaultEnabled;
        if (!enabled) return false;

        Object backendVal = prefValues.get(backendKey);
        if (backendVal == null) {
            return GboardAiWritingToolsSettings.BACKEND_GBOARD_SERVER
                    .equals(GboardAiWritingToolsSettings.DEFAULT_BACKEND_TYPE);
        }
        if (!(backendVal instanceof String s)) return false;
        return GboardAiWritingToolsSettings.BACKEND_GBOARD_SERVER.equals(s);
    }
}
