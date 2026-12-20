/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-19.
 */

package app.morphe.extension.youtube.patches.feed;

import android.content.res.Resources;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.utils.ResourceType;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Builds the "7.19K subscribers • 539 videos" line of the classic channel header.
 * <p>
 * The counts are YouTube's own compact count texts. The labels come from the app's localized string and plural
 * resources, so they follow the app language, grammar and word order.
 */
final class ChannelCountLabels {
    static final String SEPARATOR = " • ";

    private static final String SUBSCRIBERS_PATTERN_NAME = "offline_subscriber_count_text";
    private static final String VIDEOS_PATTERN_NAME = "video_count";

    /** Matches the count placeholder of a string (%1$s) or plural (%1$d, %1$,d) resource. */
    private static final Pattern COUNT_PLACEHOLDER = Pattern.compile("%1\\$,?[sd]");
    /** Plural quantity for counts shown with a magnitude suffix, which never use the singular forms. */
    private static final int COMPACT_QUANTITY = 1000;
    private static final int MAX_QUANTITY_DIGITS = 9;

    /** Localized label patterns, each with one count placeholder. */
    interface Patterns {
        @Nullable
        String subscribers();

        @Nullable
        String videos(int quantity);
    }

    private ChannelCountLabels() {
    }

    /** @return The patterns of the running app, or patterns that are always missing if its resources changed. */
    static Patterns appPatterns() {
        return new Patterns() {
            @Nullable
            @Override
            public String subscribers() {
                int id = ResourceUtils.getIdentifier(SUBSCRIBERS_PATTERN_NAME, ResourceType.STRING);
                return id == 0 ? null : Utils.getResources().getString(id);
            }

            @Nullable
            @Override
            public String videos(int quantity) {
                int id = ResourceUtils.getIdentifier(VIDEOS_PATTERN_NAME, ResourceType.PLURALS);
                if (id == 0) {
                    return null;
                }

                Resources resources = Utils.getResources();
                return resources.getQuantityText(id, quantity).toString();
            }
        };
    }

    /**
     * @return The count line, or null if the app has no usable label for either count.
     */
    @Nullable
    static String join(Patterns patterns, String subscriberCount, String videoCount) {
        String subscribers = applyCount(patterns.subscribers(), subscriberCount);
        String videos = applyCount(patterns.videos(quantityOf(videoCount)), videoCount);
        if (subscribers == null || videos == null) {
            return null;
        }

        return subscribers + SEPARATOR + videos;
    }

    @Nullable
    static String applyCount(@Nullable String pattern, String countText) {
        if (pattern == null) {
            return null;
        }

        // Singular plural forms are written out ("1 video") and have no placeholder.
        return COUNT_PLACEHOLDER.matcher(pattern).replaceFirst(Matcher.quoteReplacement(countText));
    }

    /**
     * @return The number itself for a count without a magnitude suffix, so that plural forms of small counts
     * (1 video, 2 videos) match, otherwise a quantity that selects the general plural form.
     */
    static int quantityOf(String countText) {
        if (countText.isEmpty() || countText.length() > MAX_QUANTITY_DIGITS) {
            return COMPACT_QUANTITY;
        }

        int quantity = 0;
        for (int i = 0; i < countText.length(); i++) {
            int digit = Character.digit(countText.charAt(i), 10);
            if (digit < 0) {
                return COMPACT_QUANTITY;
            }
            quantity = quantity * 10 + digit;
        }
        return quantity;
    }
}
