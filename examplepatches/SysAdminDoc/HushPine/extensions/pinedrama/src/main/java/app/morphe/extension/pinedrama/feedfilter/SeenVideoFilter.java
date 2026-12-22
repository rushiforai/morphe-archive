/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 */
package app.morphe.extension.pinedrama.feedfilter;

import app.morphe.extension.pinedrama.seen.SeenVideoHistory;
import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.pinedrama.settings.SettingsStatus;

import com.ss.android.ugc.aweme.feed.model.Aweme;

/**
 * Drops videos the local watch history has already recorded. It rides on the same filter
 * list as every other feed rule, so it runs on each path the feed filter already covers
 * rather than needing its own pass.
 *
 * <p>Only Hide already seen videos turns it on. A switch left on from a bundle that had the patch,
 * or restored from a backup, would otherwise keep hiding the videos an old record names on a build
 * with no row to turn it off.
 */
public final class SeenVideoFilter implements IFilter {
    @Override
    public boolean getEnabled() {
        return SettingsStatus.seenVideoFilterEnabled && Settings.HIDE_SEEN_VIDEOS.get();
    }

    @Override
    public boolean getFiltered(Aweme item) {
        return SeenVideoHistory.shouldHide(item.getAid());
    }
}
