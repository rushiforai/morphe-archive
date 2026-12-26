/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static app.zaxor.extension.zalo.settings.NewGroupMutePolicy.Membership.MEMBER;
import static app.zaxor.extension.zalo.settings.NewGroupMutePolicy.Membership.NOT_MEMBER;
import static app.zaxor.extension.zalo.settings.NewGroupMutePolicy.Membership.PENDING;
import static app.zaxor.extension.zalo.settings.NewGroupMutePolicy.Membership.UNKNOWN;

import org.junit.Test;

public final class NewGroupMutePolicyTest {
    @Test public void onlyAnExplicitFreshJoinCanRequestMuteOnce() {
        NewGroupMutePolicy policy = new NewGroupMutePolicy();
        Object request = new Object();
        assertFalse(policy.begin(request, "a", "g", UNKNOWN, 7, 1, true));
        assertFalse(policy.begin(request, "a", "g", MEMBER, 7, 1, true));
        assertFalse(policy.begin(request, "a", "g", PENDING, 7, 1, true));
        assertTrue(policy.begin(request, "a", "g", NOT_MEMBER, 7, 1, true));
        assertFalse(policy.begin(new Object(), "a", "g", NOT_MEMBER, 7, 2, true));
        assertFalse(policy.finish(new Object(), "a", "g", MEMBER, 7, 2, true, true, false));
        assertTrue(policy.finish(request, "a", "g", MEMBER, 7, 2, true, true, false));
        assertFalse(policy.finish(request, "a", "g", MEMBER, 7, 3, true, true, false));
        assertFalse(policy.begin(request, "a", "g", NOT_MEMBER, 7, 3, true));
    }

    @Test public void pendingApprovalDoesNotBecomeAnOpenEndedMuteRequest() {
        NewGroupMutePolicy policy = new NewGroupMutePolicy();
        Object request = new Object();
        assertTrue(policy.begin(request, "a", "g", NOT_MEMBER, 7, 1, true));
        assertFalse(policy.finish(request, "a", "g", PENDING, 7, 2, true, true, false));
        assertFalse(policy.finish(request, "a", "g", MEMBER, 7, 3, true, true, false));
    }

    @Test public void cancelledRequestCannotBeReplayed() {
        NewGroupMutePolicy policy = new NewGroupMutePolicy();
        Object request = new Object();
        assertTrue(policy.begin(request, "a", "g", NOT_MEMBER, 7, 1, true));
        policy.cancel(request);
        assertFalse(policy.finish(request, "a", "g", MEMBER, 7, 2, true, true, false));
        assertTrue(policy.begin(new Object(), "a", "g", NOT_MEMBER, 7, 3, true));
    }

    @Test public void respectsAccountGroupManualMuteChangesExpiryAndDisable() {
        assertFalse(finish("b", "g", 7, 2, true, true, false));
        assertFalse(finish("a", "h", 7, 2, true, true, false));
        assertFalse(finish("a", "g", 8, 2, true, true, false));
        assertFalse(finish("a", "g", 7, 120_001, true, true, false));
        assertFalse(finish("a", "g", 7, 0, true, true, false));
        assertFalse(finish("a", "g", 7, 2, false, true, false));
        assertFalse(finish("a", "g", 7, 2, true, false, false));
        assertFalse(finish("a", "g", 7, 2, true, true, true));
    }

    private static boolean finish(String account, String group, long revision, long nowMs,
            boolean enabled, boolean known, boolean muted) {
        NewGroupMutePolicy policy = new NewGroupMutePolicy();
        Object request = new Object();
        assertTrue(policy.begin(request, "a", "g", NOT_MEMBER, 7, 1, true));
        return policy.finish(request, account, group, MEMBER, revision, nowMs, enabled, known, muted);
    }
}
