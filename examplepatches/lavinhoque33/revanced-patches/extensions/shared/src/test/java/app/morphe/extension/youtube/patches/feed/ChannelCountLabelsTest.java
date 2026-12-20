/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-19.
 */

package app.morphe.extension.youtube.patches.feed;

import androidx.annotation.Nullable;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class ChannelCountLabelsTest {
    @Test
    public void joinsEnglishCountsWithLabelsAndABullet() {
        ChannelCountLabels.Patterns english = patterns("%1$s subscribers", "%1$d videos", "1 video");

        assertEquals("86.7K subscribers • 1.8K videos", ChannelCountLabels.join(english, "86.7K", "1.8K"));
        assertEquals("37.2M subscribers • 539 videos", ChannelCountLabels.join(english, "37.2M", "539"));
        assertEquals("3 subscribers • 1 video", ChannelCountLabels.join(english, "3", "1"));
    }

    @Test
    public void followsTheAppLanguageForGrammarAndWordOrder() {
        ChannelCountLabels.Patterns german = patterns("%1$s Abonnenten", "%1$d Videos", "1 Video");
        ChannelCountLabels.Patterns russian = patterns("Подписчиков: %1$s", "%1$d видео", "%1$d видео");

        assertEquals("7,19 Tsd. Abonnenten • 539 Videos", ChannelCountLabels.join(german, "7,19 Tsd.", "539"));
        assertEquals("Подписчиков: 7,19 тыс. • 1,8 тыс. видео",
                ChannelCountLabels.join(russian, "7,19 тыс.", "1,8 тыс."));
    }

    @Test
    public void selectsPluralFormsFromSmallCountsAndGeneralFormsFromCompactCounts() {
        assertEquals(1, ChannelCountLabels.quantityOf("1"));
        assertEquals(539, ChannelCountLabels.quantityOf("539"));
        assertEquals(539, ChannelCountLabels.quantityOf("٥٣٩"));
        assertEquals(1000, ChannelCountLabels.quantityOf("1.8K"));
        assertEquals(1000, ChannelCountLabels.quantityOf("1,8 тыс."));
        assertEquals(1000, ChannelCountLabels.quantityOf(""));
    }

    @Test
    public void reportsMissingLabelsInsteadOfGuessing() {
        assertNull(ChannelCountLabels.join(patterns(null, "%1$d videos", "%1$d videos"), "1K", "2"));
        assertNull(ChannelCountLabels.join(patterns("%1$s subscribers", null, null), "1K", "2"));
        assertNull(ChannelCountLabels.applyCount(null, "1K"));
    }

    @Test
    public void keepsCountTextThatLooksLikeAFormatReference() {
        assertEquals("$1 x subscribers", ChannelCountLabels.applyCount("%1$s subscribers", "$1 x"));
    }

    /** @param singular Used for a quantity of one, the plural pattern otherwise. */
    private static ChannelCountLabels.Patterns patterns(@Nullable String subscribers, @Nullable String videos,
                                                        @Nullable String singular) {
        return new ChannelCountLabels.Patterns() {
            @Nullable
            @Override
            public String subscribers() {
                return subscribers;
            }

            @Nullable
            @Override
            public String videos(int quantity) {
                return quantity == 1 ? singular : videos;
            }
        };
    }
}
