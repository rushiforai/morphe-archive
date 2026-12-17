/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-04
 */

package app.morphe.extension.shared.settings.search;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class AssistantQuerySessionTest {
    @Test
    public void clearingAndResubmittingSameTextRejectsThePreviousReply() {
        AssistantQuerySession session = new AssistantQuerySession();
        session.submit();
        long original = session.token();

        // Clearing the field or leaving the page invalidates results even before another submit.
        session.invalidate();
        assertFalse(session.accepts(original));

        session.submit();
        assertFalse(session.accepts(original));
        assertTrue(session.accepts(session.token()));
    }

    @Test
    public void secondSubmitSupersedesAnInFlightReplyWithoutEditingTheField() {
        AssistantQuerySession session = new AssistantQuerySession();
        session.submit();
        long original = session.token();
        session.submit();

        assertFalse(session.accepts(original));
        assertTrue(session.accepts(session.token()));
    }
}
