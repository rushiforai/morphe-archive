/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.HashMap;

import org.junit.Test;

public class NativeTranslationTest {
    public static final class Entry {
        final String text;
        Entry(String text, String extra) { this.text = text; }
    }

    public static final class Holder {
        final String detected;
        final HashMap<Object, Object> map;
        Holder(String detected, String lang, boolean shown, HashMap<Object, Object> map) {
            this.detected = detected;
            this.map = map;
        }
    }

    public static final class Message {
        Holder translations;
    }

    @Test
    public void installsAResultAndKeepsOlderLanguages() throws Exception {
        Message message = new Message();
        assertFalse(NativeTranslation.cached(message, "translations", "vi"));
        NativeTranslation.install(message, "translations", Entry.class.getName(), "vi",
            new MessageTranslator.TranslationResult("xin chào", "en"));
        NativeTranslation.install(message, "translations", Entry.class.getName(), "ja",
            new MessageTranslator.TranslationResult("こんにちは", "en"));
        assertTrue(NativeTranslation.cached(message, "translations", "vi"));
        assertEquals("en", message.translations.detected);
        assertEquals("xin chào", ((Entry) message.translations.map.get("vi")).text);
    }
}
