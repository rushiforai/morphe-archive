/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.notifications;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import app.hushtumblr.extension.shared.L10n;
import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.shared.settings.Setting;
import app.hushtumblr.extension.tumblr.rootmute.RootPostMutes;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.Settings;

/** Filters only in-app activity pages. The push notification response never calls this hook. */
public final class ActivityNotifications {
    private ActivityNotifications() {}

    enum Kind { LIKES, REBLOGS, REPLIES, FOLLOWS, MENTIONS, ASKS, BOOPS }

    /** How many pages in a row may lose every item before the list stops asking for more. */
    static final int LIMIT = 10;

    /** The pages in a row, up to the last one loaded, that lost every item. */
    private static final AtomicInteger EMPTIED = new AtomicInteger();

    /**
     * Runs on the activity response's list parameter before the response stores it. Pagination
     * links stay with the response, including when all items on a page are hidden. The original
     * list is never changed. Before startup, while paused and with every switch off it is returned
     * unchanged. An unreadable item stays in its original position.
     */
    public static List<?> filter(List<?> items) {
        if (!Utils.settingsReady()) return items;
        try {
            if (!PatchFamily.FILTER_ACTIVITY_NOTIFICATIONS.inBuild()
                    || !PatchFamily.Capability.ACTIVITY_NOTIFICATION_LIST.installed()
                    || items == null || items.isEmpty()) return items;
            HookStatus.invoked(FamilyNames.FILTER_ACTIVITY_NOTIFICATIONS);
            int emptied = EMPTIED.getAndSet(0);
            EnumSet<Kind> hidden = EnumSet.noneOf(Kind.class);
            if (Settings.HIDE_NOTIFICATION_LIKES.get()) hidden.add(Kind.LIKES);
            if (Settings.HIDE_NOTIFICATION_REBLOGS.get()) hidden.add(Kind.REBLOGS);
            if (Settings.HIDE_NOTIFICATION_REPLIES.get()) hidden.add(Kind.REPLIES);
            if (Settings.HIDE_NOTIFICATION_FOLLOWS.get()) hidden.add(Kind.FOLLOWS);
            if (Settings.HIDE_NOTIFICATION_MENTIONS.get()) hidden.add(Kind.MENTIONS);
            if (Settings.HIDE_NOTIFICATION_ASKS.get()) hidden.add(Kind.ASKS);
            if (Settings.HIDE_NOTIFICATION_BOOPS.get()) hidden.add(Kind.BOOPS);
            boolean mutualsOnly = Settings.ACTIVITY_FROM_MUTUALS.get()
                    && PatchFamily.Capability.MUTUAL_ACTIVITY.installed();
            boolean mutedPosts = Settings.HIDE_MUTED_ACTIVITY.get()
                    && PatchFamily.Capability.MUTED_ACTIVITY.installed();
            if (hidden.isEmpty() && !mutualsOnly && !mutedPosts) return items;

            List<Object> kept = null;
            int removed = 0;
            for (int i = 0, size = items.size(); i < size; i++) {
                Object item = items.get(i);
                if (removes(item, hidden, mutualsOnly) || mutedPosts && onMutedPost(item)) {
                    if (kept == null) {
                        kept = new ArrayList<>(size);
                        kept.addAll(items.subList(0, i));
                    }
                    removed++;
                } else if (kept != null) {
                    kept.add(item);
                }
            }
            if (kept == null) return items;
            if (kept.isEmpty()) EMPTIED.set(emptied + 1);
            for (int i = 0; i < removed; i++) {
                HookStatus.counted(FamilyNames.FILTER_ACTIVITY_NOTIFICATIONS, "notification removed");
            }
            return kept;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FILTER_ACTIVITY_NOTIFICATIONS, "activity list", failure);
            return items;
        }
    }

    private static boolean removes(Object item, EnumSet<Kind> hidden, boolean mutualsOnly) {
        if (!(item instanceof HushActivityNotification)) return false;
        try {
            Kind kind = kind(((HushActivityNotification) item).hushNotificationType());
            if (kind == null) return false;
            // A grouped item names blogs without saying which are mutuals, so it stays.
            return hidden.contains(kind) || mutualsOnly && item instanceof HushMutualActivity
                    && !((HushMutualActivity) item).hushFromMutual();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FILTER_ACTIVITY_NOTIFICATIONS, "activity type", failure);
            return false;
        }
    }

    /** Tumblr's Mute notifications on the post, or the post itself on this account's own list of muted ones. */
    private static boolean onMutedPost(Object item) {
        if (!(item instanceof HushMutedActivity)) return false;
        try {
            HushMutedActivity activity = (HushMutedActivity) item;
            return activity.hushPostMuted() || RootPostMutes.muted(activity.hushTargetPost());
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FILTER_ACTIVITY_NOTIFICATIONS, "muted post", failure);
            return false;
        }
    }

    private static boolean mutualsOnly() {
        return PatchFamily.FILTER_ACTIVITY_NOTIFICATIONS.inBuild()
                && PatchFamily.Capability.MUTUAL_ACTIVITY.installed() && Settings.ACTIVITY_FROM_MUTUALS.get();
    }

    /**
     * Runs on the options of each request for the activity list's first page, right before Tumblr
     * sends it. Later pages follow the link the server sent. Tumblr's server groups likes, reblogs
     * and follows unless it's told not to, and a grouped item doesn't say which of its blogs are
     * mutuals. With Only from mutuals on this asks for them one by one, the same option Tumblr's
     * Custom filter has. Any other time the options stay as they are. The map is never changed.
     */
    public static Map<String, String> request(Map<String, String> options) {
        if (!Utils.settingsReady()) return options;
        try {
            EMPTIED.set(0);
            if (options == null || !mutualsOnly()) return options;
            Map<String, String> single = new LinkedHashMap<>(options);
            single.put("rollups", "false");
            return single;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FILTER_ACTIVITY_NOTIFICATIONS, "activity request", failure);
            return options;
        }
    }

    /**
     * Runs where the activity screen's state notes whether its list is empty. Tumblr shows its
     * "nothing here" view for an empty list and never asks for the page after it. When {@link #filter}
     * took every item out of the page and there's another one, the list says it isn't empty, so
     * Tumblr draws its loading row, sees the end of the list on screen and asks for the next page.
     *
     * @param empty what Tumblr answered
     * @param next the link to the next page, null or empty at the end
     */
    public static boolean showsEmpty(boolean empty, String next) {
        if (!Utils.settingsReady() || Setting.isPaused()) return empty;
        int emptied = EMPTIED.get();
        return empty && (next == null || next.isEmpty() || emptied == 0 || emptied >= LIMIT);
    }

    /**
     * Runs on the link that same state decides from whether there's more to load. After
     * {@link #LIMIT} pages in a row with nothing left on them it answers null, so a list with
     * everything filtered doesn't go through the whole history by itself. A refresh starts over.
     */
    public static String nextPage(String next) {
        if (!Utils.settingsReady() || Setting.isPaused()) return next;
        return EMPTIED.get() >= LIMIT ? null : next;
    }

    /** Runs on the text of the filter button above the activity list, so it says when only mutuals are listed. */
    public static String label(String text) {
        if (!Utils.settingsReady()) return text;
        try {
            return text == null || text.isEmpty() || !mutualsOnly() ? text : L10n.f("%1$s, only mutuals", text);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FILTER_ACTIVITY_NOTIFICATIONS, "activity filter label", failure);
            return text;
        }
    }

    /** Only these exact kept enum names are known. Conversations and moderation notices stay. */
    private static Kind kind(String type) {
        if (type == null) return null;
        switch (type) {
            case "Like": case "LikeRollup": return Kind.LIKES;
            case "Reblog": case "ReblogNaked": case "ReblogNakedRollup": return Kind.REBLOGS;
            case "Reply": case "ReplyToComment": return Kind.REPLIES;
            case "Follower": case "FollowerRollup": return Kind.FOLLOWS;
            case "NoteMention": case "UserMention": return Kind.MENTIONS;
            case "Ask": case "AskAnswer": return Kind.ASKS;
            case "Boop": case "BoopRollup": return Kind.BOOPS;
            default: return null;
        }
    }
}
