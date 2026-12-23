/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import java.util.ArrayList;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.BooleanSetting;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Stories watched and posted in the best quality Telegram already has for the account (#179).
 *
 * <p>Watching: StoriesController first asks the story for its own copy, and Telegram's answer
 * depends on Premium and its Increase Quality choice. That answer is never touched. It then looks
 * through the story's smaller copies and swaps one in on a slow or roaming connection, or when only
 * the small one is on the phone. {@link #smallerCopies} hides that list, so the first answer stays.
 *
 * <p>Posting: Telegram encodes a story video at the original's bitrate, 3 Mbps at the most, and
 * draws a photo at 1080 by 1920 or, when it's 900 wide or less, at 720 by 1280.
 * {@link #videoBitrate} and {@link #photoWidth} make every story take the top one of each. Both are
 * what any account's story gets when the original is good enough, so nothing goes out that Telegram
 * wouldn't send itself.
 */
public final class StoryQuality {
    /** The most Telegram encodes a story video at, which its own clamp still enforces. */
    static final int TOP_BITRATE = 3_000_000;
    /** The width of Telegram's larger story canvas, past the 900 it checks for. */
    static final int WIDE_PHOTO = 1080;

    private StoryQuality() {}

    /**
     * Injected where StoriesController reads a story video's smaller copies.
     *
     * @param copies the story's alt_documents, or null
     * @return the copies Telegram may swap in, null for none
     */
    public static ArrayList<?> smallerCopies(ArrayList<?> copies) {
        HookStatus.invoked(FamilyNames.FASTER_DOWNLOADS);
        if (copies == null || copies.isEmpty() || !on(Settings.BEST_QUALITY_STORIES)) return copies;
        HookStatus.counted(FamilyNames.FASTER_DOWNLOADS, "story kept at its best copy");
        return null;
    }

    /**
     * Injected where StoryEntry stores the bitrate it measured in the video being posted.
     *
     * @param measured that bitrate
     * @return the bitrate to encode from
     */
    public static int videoBitrate(int measured) {
        HookStatus.invoked(FamilyNames.FASTER_DOWNLOADS);
        if (measured >= TOP_BITRATE || !on(Settings.BEST_QUALITY_STORY_POSTS)) return measured;
        HookStatus.counted(FamilyNames.FASTER_DOWNLOADS, "story video posted at the top bitrate");
        return TOP_BITRATE;
    }

    /**
     * Injected where StoryEntry checks a photo's width to pick the canvas it's drawn on.
     *
     * @param width the photo's width, or what its height comes to at 9 by 16
     * @return the width to check
     */
    public static int photoWidth(int width) {
        HookStatus.invoked(FamilyNames.FASTER_DOWNLOADS);
        if (width >= WIDE_PHOTO || !on(Settings.BEST_QUALITY_STORY_POSTS)) return width;
        HookStatus.counted(FamilyNames.FASTER_DOWNLOADS, "story photo posted on the large canvas");
        return WIDE_PHOTO;
    }

    private static boolean on(BooleanSetting setting) {
        try {
            return Utils.settingsReady() && setting.get();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FASTER_DOWNLOADS, "story quality switch", failure);
            return false;
        }
    }
}
