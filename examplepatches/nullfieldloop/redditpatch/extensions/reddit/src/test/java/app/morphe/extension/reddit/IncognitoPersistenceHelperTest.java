/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Test;

public class IncognitoPersistenceHelperTest {
    @After
    public void resetState() {
        IncognitoPersistenceHelper.setPersistenceEnabled(true);
        // Drain any pending explicit-exit flag.
        IncognitoPersistenceHelper.shouldBlockAutoExit();
    }

    @Test
    public void blocksAutoExitOnlyWhenUserEnabledIncognito() {
        IncognitoPersistenceHelper.setPersistenceEnabled(true);
        IncognitoPersistenceHelper.setUserIncognitoEnabled(false);
        // Never block normal login / non-incognito sessions.
        assertFalse(IncognitoPersistenceHelper.shouldBlockAutoExit());

        IncognitoPersistenceHelper.setUserIncognitoEnabled(true);
        assertTrue(IncognitoPersistenceHelper.shouldBlockAutoExit());

        IncognitoPersistenceHelper.markExplicitExit();
        assertFalse(IncognitoPersistenceHelper.shouldBlockAutoExit());
    }

    @Test
    public void allowsAutoExitWhenPersistenceIsDisabled() {
        IncognitoPersistenceHelper.setUserIncognitoEnabled(true);
        IncognitoPersistenceHelper.setPersistenceEnabled(false);
        assertFalse(IncognitoPersistenceHelper.isPersistenceEnabled());
        assertFalse(IncognitoPersistenceHelper.shouldBlockAutoExit());
    }

    @Test
    public void deepLinksKeepIncognitoWhenPersistent() {
        IncognitoPersistenceHelper.setPersistenceEnabled(true);
        org.junit.Assert.assertFalse(IncognitoPersistenceHelper.incognitoForDeepLinkExit(true));
        org.junit.Assert.assertTrue(IncognitoPersistenceHelper.shouldBlockAutoExit());
        org.junit.Assert.assertFalse(IncognitoPersistenceHelper.incognitoForDeepLinkExit(false));
        IncognitoPersistenceHelper.setPersistenceEnabled(false);
        org.junit.Assert.assertTrue(IncognitoPersistenceHelper.incognitoForDeepLinkExit(true));
        IncognitoPersistenceHelper.setPersistenceEnabled(true);
        IncognitoPersistenceHelper.markExplicitExit();
    }

    @Test
    public void foregroundCheckKeepsIncognitoOnlyWhenPersistent() {
        IncognitoPersistenceHelper.setPersistenceEnabled(true);
        IncognitoPersistenceHelper.setUserIncognitoEnabled(false);
        // Persistent: Reddit's timeout / swiped-away exit is always suppressed and the flag is restored.
        assertTrue(IncognitoPersistenceHelper.keepIncognitoOnForeground(false));
        assertTrue(IncognitoPersistenceHelper.shouldBlockAutoExit());

        // Persistence off: Reddit's own decision passes through unchanged.
        IncognitoPersistenceHelper.setPersistenceEnabled(false);
        assertFalse(IncognitoPersistenceHelper.keepIncognitoOnForeground(false));
        assertTrue(IncognitoPersistenceHelper.keepIncognitoOnForeground(true));
        IncognitoPersistenceHelper.setPersistenceEnabled(true);
        IncognitoPersistenceHelper.markExplicitExit();
    }
}
