/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class LocketCaptionPhrasesTest {
    @Test public void translatesBothWaysAndKeepsPunctuation() {
        assertEquals("Chào buổi sáng!", LocketCaptionPhrases.translate(" GOOD  morning! "));
        assertEquals("Good morning!", LocketCaptionPhrases.translate("Cha\u0300o buo\u0302\u0309i sa\u0301ng!"));
        assertEquals("I'm so hungry", LocketCaptionPhrases.translate("Đói quá"));
    }

    @Test public void doesNotDropUnknownWordsOrInventTranslations() {
        assertNull(LocketCaptionPhrases.translate("Good morning, I moved yesterday"));
        assertNull(LocketCaptionPhrases.translate("good mornings"));
        assertNull(LocketCaptionPhrases.translate("!!!"));
        assertNull(LocketCaptionPhrases.translate(null));
    }
}
