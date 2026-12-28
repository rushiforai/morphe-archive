/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.Collections;

import org.junit.Test;

public class ComposerIconArrangerTest {
    @Test
    public void savedOrderLeadsAndUnknownButtonsFollow() {
        assertEquals(Arrays.asList("image", "mic", "poll"),
            ComposerIconArranger.arrange(Arrays.asList("mic", "poll", "image"), Arrays.asList("image", "gone", "mic")));
    }

    @Test
    public void noSavedOrderKeepsStockRow() {
        assertEquals(Arrays.asList("mic", "image"),
            ComposerIconArranger.arrange(Arrays.asList("mic", "image"), Collections.emptyList()));
    }

    @Test
    public void parseDropsBlanksAndRepeats() {
        assertEquals(Arrays.asList("a", "b"), ComposerIconArranger.parse(",a,,b,a"));
        assertEquals(Collections.emptyList(), ComposerIconArranger.parse(null));
    }
}
