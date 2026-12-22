/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.extension.pinedrama.feed;

import app.morphe.extension.pinedrama.settings.Settings;

/**
 * Takes the story ring and the pulsing LIVE ring off the creator's picture in the feed's right
 * column (#351).
 *
 * <p>Story rings: the feed avatar attaches its story assem, which draws the ring and sends a tap
 * into the story, only when the author's story status says 1. The patch filters that one read in
 * the feed avatar's bind, not {@code User.getStoryStatus} itself: PineDrama's stories tray asks
 * the same getter and drops anyone it answers 0 for.
 *
 * <p>LIVE rings: the feed avatar attaches FeedAvatarLiveAssem, which draws the ring and sends a tap
 * into the room, only when PineDrama's author live check answers yes. That check is a static
 * {@code (Aweme, User)Z} method R8 renames each build; the patch finds it through the feed
 * avatar's bind method and filters what it returns.
 *
 * <p>TikTok's comments, profiles and Inbox take their rings from a social avatar entry and
 * AvatarLiveDataAdapter, which PineDrama 48.2.3 doesn't have, so the rings stay there.
 */
public final class AvatarRings {
    private AvatarRings() {}

    /** The author's story status as the feed avatar's bind reads it. */
    public static int storyStatus(int status) {
        return Settings.HIDE_STORY_RINGS.get() ? 0 : status;
    }

    /** What PineDrama's feed avatar live check answers. */
    public static boolean authorLive(boolean live) {
        return live && !Settings.HIDE_LIVE_RING.get();
    }
}
