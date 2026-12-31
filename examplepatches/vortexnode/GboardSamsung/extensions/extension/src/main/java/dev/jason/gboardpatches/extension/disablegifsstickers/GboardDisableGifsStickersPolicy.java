package dev.jason.gboardpatches.extension.disablegifsstickers;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public final class GboardDisableGifsStickersPolicy {
    public static final Set<String> GIF_FALSE_FLAGS = Collections.unmodifiableSet(new HashSet<>(
            Arrays.asList(
                    "enable_contextual_gif_search_query_suggestion",
                    "enable_proactive_gif_categories_with_icon",
                    "enable_tenor_trending_gifs",
                    "enable_tenor_trending_categories",
                    "enable_custom_gif_categories",
                    "emotion_model_enabled_in_gif_tab"
            )));

    public static final Set<String> STICKER_FALSE_FLAGS = Collections.unmodifiableSet(new HashSet<>(
            Arrays.asList(
                    "enable_sticker_predictions_while_typing",
                    "enable_custom_sticker_tab",
                    "enable_sticker_share_usage_histogram",
                    "add_featured_pack_on_sticker_share"
            )));

    public static final Set<String> STICKER_TRUE_FLAGS = Collections.unmodifiableSet(new HashSet<>(
            Collections.singletonList("hide_custom_sticker_tab")));

    public static final Set<String> FALSE_FLAGS;
    public static final Set<String> TRUE_FLAGS = STICKER_TRUE_FLAGS;

    static {
        Set<String> allFalse = new HashSet<>(GIF_FALSE_FLAGS);
        allFalse.addAll(STICKER_FALSE_FLAGS);
        FALSE_FLAGS = Collections.unmodifiableSet(allFalse);
    }

    public static final Set<String> GIF_ACCESS_POINT_IDS = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList(
                    "gif_search",
                    "gif_search_result"
            )));

    public static final Set<String> STICKER_ACCESS_POINT_IDS = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList(
                    "sticker",
                    "sticker_search_result"
            )));

    public static final Set<String> HIDDEN_ACCESS_POINT_IDS;

    static {
        Set<String> allAccessPoints = new HashSet<>(GIF_ACCESS_POINT_IDS);
        allAccessPoints.addAll(STICKER_ACCESS_POINT_IDS);
        HIDDEN_ACCESS_POINT_IDS = Collections.unmodifiableSet(allAccessPoints);
    }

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
        return maybeOverrideFlag(flagName, stockResult, enabled, enabled);
    }

    public static Object maybeOverrideFlag(
            String flagName,
            Object stockResult,
            boolean blockGifs,
            boolean blockStickers) {
        if ((!blockGifs && !blockStickers)
                || flagName == null
                || !(stockResult instanceof Boolean)) {
            return stockResult;
        }
        if (blockGifs && GIF_FALSE_FLAGS.contains(flagName)) {
            return Boolean.FALSE;
        }
        if (blockStickers) {
            if (STICKER_FALSE_FLAGS.contains(flagName)) {
                return Boolean.FALSE;
            }
            if (STICKER_TRUE_FLAGS.contains(flagName)) {
                return Boolean.TRUE;
            }
        }
        return stockResult;
    }

    public static boolean isHiddenAccessPoint(Object token) {
        return isHiddenAccessPoint(token, true, true);
    }

    public static boolean isHiddenAccessPoint(
            Object token,
            boolean blockGifs,
            boolean blockStickers) {
        if (!(token instanceof String)) {
            return false;
        }
        return (blockGifs && GIF_ACCESS_POINT_IDS.contains(token))
                || (blockStickers && STICKER_ACCESS_POINT_IDS.contains(token));
    }

    public static boolean isHiddenExpressionTab(String keyboardTypeName) {
        return keyboardTypeName != null && HIDDEN_EXPRESSION_TABS.contains(keyboardTypeName);
    }
}
