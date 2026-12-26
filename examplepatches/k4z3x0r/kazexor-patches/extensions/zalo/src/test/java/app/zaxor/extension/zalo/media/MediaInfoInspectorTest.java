/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.media;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public final class MediaInfoInspectorTest {
    @Test public void badgeReportMustStillMatchTheExactItemAndPath() {
        Object image = new Object();
        assertTrue(MediaInfoInspector.sameBadgeTarget(4, 4, image, image, "one.jpg", "one.jpg"));
        assertFalse(MediaInfoInspector.sameBadgeTarget(4, 5, image, image, "one.jpg", "one.jpg"));
        assertFalse(MediaInfoInspector.sameBadgeTarget(4, 4, image, new Object(), "one.jpg", "one.jpg"));
        assertFalse(MediaInfoInspector.sameBadgeTarget(4, 4, image, image, "one.jpg", "two.jpg"));
        assertFalse(MediaInfoInspector.sameBadgeTarget(4, 4, null, null, null, null));
    }
}
