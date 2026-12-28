/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import java.io.IOException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {32, 35})
public class LocketVideoTrimTest {
    @Test public void secondsConvertToExactBoundedMicroseconds() {
        assertEquals(0L, LocketVideoTrim.micros("0"));
        assertEquals(12_345_000L, LocketVideoTrim.micros(" 12,345 "));
        assertEquals(12_345_000L, LocketVideoTrim.micros("12.345"));
        assertEquals(1_800_000_000L, LocketVideoTrim.micros("1800"));
        for (String invalid : new String[]{"", "-1", "1e3", "NaN", "1.1234", "1800.001", "00000"}) {
            assertEquals(-1L, LocketVideoTrim.micros(invalid));
        }
    }

    @Test public void cutAtNextKeyframeKeepsAudioOffsetAndExcludesEnd() throws Exception {
        LocketVideoTrim.Window window = new LocketVideoTrim.Window(1_900_000L, 3_500_000L, 2_000_000L);
        assertEquals(-1, window.timestamp(1_980_000, false, true));
        assertEquals(0, window.timestamp(2_000_000, true, true));
        assertEquals(20_000, window.timestamp(2_020_000, false, true));
        assertEquals(33_333, window.timestamp(2_033_333, true, false));
        assertEquals(1_499_999, window.timestamp(3_499_999, false, true));
        assertEquals(-1, window.timestamp(3_500_000, false, true));
        assertEquals(-1, window.timestamp(3_550_000, true, false));
    }

    @Test public void rejectsMissingKeyframeAndReorderedSamples() throws Exception {
        assertThrows(IOException.class, () -> new LocketVideoTrim.Window(10, 20, 20));
        assertThrows(IOException.class, () -> new LocketVideoTrim.Window(10, 20, 9));
        LocketVideoTrim.Window missing = new LocketVideoTrim.Window(10, 20, 10);
        assertThrows(IOException.class, () -> missing.timestamp(10, true, false));
        LocketVideoTrim.Window reordered = new LocketVideoTrim.Window(10, 20, 10);
        assertEquals(0, reordered.timestamp(10, true, true));
        assertEquals(5, reordered.timestamp(15, true, false));
        assertEquals(2, reordered.timestamp(12, true, false));
        assertEquals(-1, reordered.timestamp(23, true, false));
        assertEquals(9, reordered.timestamp(19, true, false));
    }
}
