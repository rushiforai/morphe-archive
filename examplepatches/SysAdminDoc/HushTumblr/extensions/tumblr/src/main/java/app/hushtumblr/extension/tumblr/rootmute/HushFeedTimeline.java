/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.rootmute;

/**
 * The patch adds this to the feeds a community post only passes through: Explore's tabs, Explore's
 * own timeline, a tag's page and a search's results. Hide community posts and Hide posts from
 * communities you haven't joined filter their pages as well as the dashboard's. A community's own
 * page builds its tabs from the same tab class as Explore, so the tab answers per screen: it's a feed
 * only while Explore's host holds it. The Communities tab and a post opened by itself are neither.
 */
public interface HushFeedTimeline {
    /** Whether this screen is one of those feeds right now. */
    boolean hushFeed();
}
