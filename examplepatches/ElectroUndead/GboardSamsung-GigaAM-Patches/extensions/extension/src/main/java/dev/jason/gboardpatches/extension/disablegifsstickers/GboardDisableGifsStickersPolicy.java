package dev.jason.gboardpatches.extension.disablegifsstickers;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public final class GboardDisableGifsStickersPolicy {
    public static final Set<String> FALSE_FLAGS = Collections.unmodifiableSet(new HashSet<>(
            Arrays.asList(
                    "enable_sticker_predictions_while_typing",
                    "enable_contextual_gif_search_query_suggestion",
                    "enable_proactive_gif_categories_with_icon",
                    "enable_tenor_trending_gifs",
                    "enable_tenor_trending_categories",
                    "enable_custom_gif_categories",
                    "enable_custom_sticker_tab",
                    "emotion_model_enabled_in_gif_tab",
                    "enable_sticker_share_usage_histogram",
                    "add_featured_pack_on_sticker_share"
            )));

    public static final Set<String> TRUE_FLAGS = Collections.unmodifiableSet(new HashSet<>(
            Collections.singletonList("hide_custom_sticker_tab")));

    public static final Set<String> HIDDEN_ACCESS_POINT_IDS = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList(
                    "gif_search",
                    "sticker",
                    "gif_search_result",
                    "sticker_search_result"
            )));

    public static final Set<String> HIDDEN_EXPRESSION_TABS = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList(
                    "gif_search_result",
                    "sticker_search_result"
            )));

    private GboardDisableGifsStickersPolicy() {
    }

    public static boolean isTargetFlagName(String flagName) {
        return flagName != null
                && (FALSE_FLAGS.contains(flagName) || TRUE_FLAGS.contains(flagName));
    }

    public static Object maybeOverrideFlag(String flagName, Object stockResult, boolean enabled) {
        if (!enabled || flagName == null || !(stockResult instanceof Boolean)) {
            return stockResult;
        }
        if (FALSE_FLAGS.contains(flagName)) {
            return Boolean.FALSE;
        }
        if (TRUE_FLAGS.contains(flagName)) {
            return Boolean.TRUE;
        }
        return stockResult;
    }

    public static boolean isHiddenAccessPoint(Object token) {
        return token instanceof String && HIDDEN_ACCESS_POINT_IDS.contains(token);
    }

    public static boolean isHiddenExpressionTab(String keyboardTypeName) {
        return keyboardTypeName != null && HIDDEN_EXPRESSION_TABS.contains(keyboardTypeName);
    }
}
