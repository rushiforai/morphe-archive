/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.media;

import org.junit.Test;
import static org.junit.Assert.*;

public class ExifRetentionTest {
    @Test public void onlyExplicitAndValidTimesSurvive() {
        String valid = "2024:02:29 23:59:59";
        assertNull(ExifStripper.captureTime(valid, false));
        assertEquals(valid, ExifStripper.captureTime(valid, true));
        for (String value : new String[]{null, "", "2025:02:29 10:00:00", "2024:02:29 24:00:00",
                "2024:02:29 10:00:00 GPS", "2024:02:29 10:00:00+0700", "GPSLatitude", "2024:2:29 10:00:00"}) {
            assertNull(ExifStripper.captureTime(value, true));
        }
    }
}
