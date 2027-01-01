/*
 * Copyright (C) 2026 toidicakhia
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package me.toidicakhia.extension.locket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import me.toidicakhia.extension.locket.chat.LocketChatBubbleColors;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

final class LocketChatBubbleColorsTest {
    private static final String SENT = "locket_extra_chat_bubble_sent_color";
    private static final String RECEIVED = "locket_extra_chat_bubble_received_color";
    private static final int DARK_BLUE = 0xFF123456;
    private static final int LIGHT_YELLOW = 0xFFFFEEAA;

    private final InMemorySharedPreferences preferences = new InMemorySharedPreferences();
    private ReflectField cachedPreferences;
    private Object previousPreferences;

    @BeforeEach
    void bindPreferences() throws ReflectiveOperationException {
        cachedPreferences = Reflect.declaredField(LocketPreferences.class, "cachedPreferences");
        previousPreferences = cachedPreferences.get(null);
        cachedPreferences.set(null, preferences);
        LocketSettings.setPausedForTest(false);
    }

    @AfterEach
    void restorePreferences() throws ReflectiveOperationException {
        LocketSettings.unmarkApplied(LocketChatBubbleColors.FEATURE.featureId());
        LocketSettings.setPausedForTest(null);
        cachedPreferences.set(null, previousPreferences);
    }

    @Test
    void eachDirectionStartsAtStockAndResetsIndependently() {
        LocketChatBubbleColors.markApplied();
        assertBackgrounds(0, 0);

        preferences.edit().putInt(SENT, DARK_BLUE).apply();
        assertBackgrounds(DARK_BLUE, 0);
        assertTrue(LocketChatBubbleColors.hasCustomColor(true));
        assertFalse(LocketChatBubbleColors.hasCustomColor(false));

        preferences.edit().putInt(RECEIVED, LIGHT_YELLOW).apply();
        assertBackgrounds(DARK_BLUE, LIGHT_YELLOW);

        preferences.edit().putInt(SENT, 0).apply();
        assertBackgrounds(0, LIGHT_YELLOW);
        preferences.edit().putInt(SENT, DARK_BLUE).putInt(RECEIVED, 0).apply();
        assertBackgrounds(DARK_BLUE, 0);
    }

    @Test
    void keepsStockForUnappliedPausedAndEmojiOnlyMessages() {
        preferences.edit().putInt(SENT, DARK_BLUE).putInt(RECEIVED, LIGHT_YELLOW).apply();
        assertBackgrounds(0, 0);

        LocketChatBubbleColors.markApplied();
        assertEquals(0, LocketChatBubbleColors.background(true, true));
        assertEquals(0, LocketChatBubbleColors.background(false, true));

        LocketSettings.setPausedForTest(true);
        assertBackgrounds(0, 0);
        LocketSettings.setPausedForTest(false);
        assertBackgrounds(DARK_BLUE, LIGHT_YELLOW);
    }

    @Test
    void opaqueBlackRemainsAnOverrideAndTransparentValuesFallBackToStock() {
        preferences.edit().putInt(SENT, 0xFF000000).putInt(RECEIVED, 0x80123456).apply();
        LocketChatBubbleColors.markApplied();
        assertBackgrounds(0xFF000000, 0);
    }

    @Test
    void packsTheHigherContrastTextColorForCompose() {
        assertEquals(0xFFFFFFFF00000000L, LocketChatBubbleColors.foreground(DARK_BLUE));
        assertEquals(0xFF00000000000000L, LocketChatBubbleColors.foreground(LIGHT_YELLOW));
    }

    private static void assertBackgrounds(int sent, int received) {
        assertEquals(sent, LocketChatBubbleColors.background(true, false));
        assertEquals(received, LocketChatBubbleColors.background(false, false));
    }
}
