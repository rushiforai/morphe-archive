/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.backup;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class OsmLocationPickerTest {
    @Test public void acceptsRealCoordinatesOnly() {
        assertEquals("https://www.google.com/maps?q=21.028500,105.804800",
            OsmLocationPicker.link(OsmLocationPicker.parse(" 21.0285, 105.8048 ")));
        assertEquals("https://www.google.com/maps?q=-33.860000,151.210000",
            OsmLocationPicker.link(OsmLocationPicker.parse("-33.86 151.21")));
        for (String bad : new String[] { null, "", "abc", "91, 10", "10, 181", "1,2,3" }) {
            assertNull(OsmLocationPicker.parse(bad));
        }
    }
}
