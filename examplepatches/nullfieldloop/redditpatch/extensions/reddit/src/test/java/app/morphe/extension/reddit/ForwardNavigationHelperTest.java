/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Test;

public class ForwardNavigationHelperTest {
    @After
    public void cleanup() {
        ForwardNavigationHelper.clear();
    }

    @Test
    public void pushesDeduplicatesAndPopsInLifoOrder() {
        assertFalse(ForwardNavigationHelper.canGoForward());
        assertNull(ForwardNavigationHelper.popForwardDestination());

        ForwardNavigationHelper.recordPoppedDestination("/r/android/comments/1");
        ForwardNavigationHelper.recordPoppedDestination("/r/android/comments/1");
        ForwardNavigationHelper.recordPoppedDestination("/r/linux/comments/2");

        assertTrue(ForwardNavigationHelper.canGoForward());
        assertEquals("/r/linux/comments/2", ForwardNavigationHelper.popForwardDestination());
        assertEquals("/r/android/comments/1", ForwardNavigationHelper.popForwardDestination());
        assertFalse(ForwardNavigationHelper.canGoForward());
    }
}
