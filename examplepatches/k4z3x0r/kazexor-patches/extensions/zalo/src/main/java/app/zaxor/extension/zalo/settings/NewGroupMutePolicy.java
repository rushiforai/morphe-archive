/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * One-shot decision for muting an explicitly joined group. The caller must supply verified
 * membership and mute-setting observations; this class does not read or write Zalo settings.
 */
final class NewGroupMutePolicy {
    enum Membership { UNKNOWN, NOT_MEMBER, PENDING, MEMBER }

    private static final int MAX_PENDING = 32;
    private static final long REQUEST_LIFETIME_MS = 120_000L;
    private final List<Pending> pending = new ArrayList<>();

    private static final class Pending {
        final WeakReference<Object> request;
        final String account, group;
        final long beganAtMs, notificationRevision;
        boolean finished;

        Pending(Object request, String account, String group, long beganAtMs, long notificationRevision) {
            this.request = new WeakReference<>(request);
            this.account = account;
            this.group = group;
            this.beganAtMs = beganAtMs;
            this.notificationRevision = notificationRevision;
        }

        boolean expired(long nowMs) {
            return nowMs < beganAtMs || nowMs - beganAtMs >= REQUEST_LIFETIME_MS;
        }
    }

    synchronized boolean begin(Object request, String account, String group, Membership before,
            long notificationRevision, long nowMs, boolean enabled) {
        if (request == null || !enabled || before != Membership.NOT_MEMBER || !identified(account) ||
                !identified(group) || nowMs < 0L || notificationRevision < 0L) return false;
        pending.removeIf(item -> item.request.get() == null || item.expired(nowMs));
        for (Pending item : pending) {
            if (item.request.get() == request ||
                    !item.finished && item.account.equals(account) && item.group.equals(group)) return false;
        }
        if (pending.size() >= MAX_PENDING) return false;
        pending.add(new Pending(request, account, group, nowMs, notificationRevision));
        return true;
    }

    /**
     * Called only for the terminal result of the same explicit request. A result from approval
     * or sync is not a substitute. Returns permission to request mute once, not proof it succeeded.
     */
    synchronized boolean finish(Object request, String account, String group, Membership after,
            long notificationRevision, long nowMs, boolean enabled, boolean muteStateKnown,
            boolean alreadyMuted) {
        if (request == null) return false;
        for (int i = pending.size() - 1; i >= 0; i--) {
            Pending item = pending.get(i);
            if (item.request.get() == request) {
                if (item.finished) return false;
                item.finished = true;
                return enabled && after == Membership.MEMBER && muteStateKnown && !alreadyMuted &&
                    !item.expired(nowMs) && item.notificationRevision == notificationRevision &&
                    item.account.equals(account) && item.group.equals(group);
            }
            if (item.request.get() == null || item.expired(nowMs)) pending.remove(i);
        }
        return false;
    }

    synchronized void cancel(Object request) {
        if (request == null) return;
        pending.removeIf(item -> item.request.get() == null);
        for (Pending item : pending) {
            if (item.request.get() == request) item.finished = true;
        }
    }

    private static boolean identified(String id) {
        return id != null && !id.trim().isEmpty() && !id.equals("0") && id.length() <= 256;
    }
}
