/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.settings;

import android.graphics.Color;

import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import app.morphe.extension.shared.settings.BooleanSetting;

/**
 * A sketch of what each option that changes how Threads looks does, by its setting's key: a plain
 * feed, profile or search screen in quiet shapes, with the part the option changes in the accent
 * while it's off, and the screen as the option leaves it while it's on.
 */
final class Sketches {
    /** Draws one screen of a picture, the option [on] or off. */
    interface Sketch {
        void draw(PicturePair.Pen pen, boolean on);
    }

    private static final Map<String, Sketch> BY_KEY = build();

    private Sketches() {
    }

    /** The sketch for [key]'s row, or null when it has none. */
    @Nullable
    static Sketch of(@Nullable String key) {
        return key == null ? null : BY_KEY.get(key);
    }

    /** Every key with a sketch, in page order. */
    static Iterable<String> keys() {
        return BY_KEY.keySet();
    }

    private static Map<String, Sketch> build() {
        Map<String, Sketch> sketches = new LinkedHashMap<>();
        put(sketches, Settings.HIDE_ADS, (p, on) -> insertInFeed(p, on, Sketches::ad));
        put(sketches, Settings.HIDE_SUGGESTED_USERS, (p, on) -> insertInFeed(p, on, Sketches::people));
        put(sketches, Settings.HIDE_SEARCH_SUGGESTIONS, Sketches::searchSuggestions);
        put(sketches, Settings.HIDE_SUGGESTED_THREADS, (p, on) -> insertInFeed(p, on, Sketches::suggestedThreads));
        put(sketches, Settings.HIDE_INTEREST_PROMPTS, (p, on) -> insertInFeed(p, on, Sketches::interests));
        put(sketches, Settings.HIDE_LIVE_CHATS, (p, on) -> insertInFeed(p, on, Sketches::liveChats));
        put(sketches, Settings.HIDE_REPOSTS, (p, on) -> insertInFeed(p, on, Sketches::repost));
        put(sketches, Settings.HIDE_AI_LABELED_POSTS, (p, on) -> insertInFeed(p, on, Sketches::aiLabeled));
        put(sketches, Settings.HIDE_META_AI, Sketches::metaAi);
        put(sketches, Settings.HIDE_TRENDS, Sketches::trends);
        put(sketches, Settings.HIDE_ACTIVITY_SUGGESTIONS, Sketches::activitySuggestions);
        put(sketches, Settings.DISABLE_VIDEO_AUTOPLAY, Sketches::autoplay);
        put(sketches, Settings.DISABLE_VIDEO_LOOPING, Sketches::looping);
        put(sketches, Settings.MAX_IMAGE_QUALITY, Sketches::photoQuality);
        put(sketches, Settings.FILTER_COMMENTS, (p, on) -> replies(p, on, false));
        put(sketches, Settings.HIDE_COMMENT_LINKS, (p, on) -> replies(p, on, true));
        put(sketches, Settings.FILTER_FEED_POSTS, (p, on) -> insertInFeed(p, on, Sketches::matchingPost));
        put(sketches, Settings.PURE_BLACK, Sketches::pureBlack);
        put(sketches, Settings.HEADER_LOGO, Sketches::headerLogo);
        put(sketches, Settings.CUSTOM_FONT, Sketches::font);
        put(sketches, Settings.HIDE_INSTAGRAM_BUTTON, Sketches::instagramButton);
        put(sketches, Settings.HIDE_CREATE_GROUP_BUTTON, Sketches::createGroup);
        put(sketches, Settings.HIDE_SHARE_SUGGESTIONS, Sketches::shareSuggestions);
        put(sketches, Settings.HIDE_ACTIVITY_BADGE, Sketches::activityBadge);
        put(sketches, Settings.HIDE_NOTIFICATION_PROMPTS, Sketches::notificationPrompt);
        put(sketches, Settings.FLOATING_TAB_BAR, Sketches::floatingTabBar);
        put(sketches, Settings.HIDE_GHOST_POST_BUBBLES, Sketches::ghostBubbles);
        put(sketches, Settings.FULL_SIZE_PROFILE_PICTURES, Sketches::fullSizePicture);
        put(sketches, Settings.EXACT_POST_TIMES, Sketches::postTimes);
        put(sketches, Settings.EXACT_POST_TIMES_KEEP_SHORT, Sketches::postTimesBeside);
        put(sketches, Settings.HIDE_LIKE_BUTTON, (p, on) -> actionButton(p, on, 0));
        put(sketches, Settings.HIDE_REPLY_BUTTON, (p, on) -> actionButton(p, on, 1));
        put(sketches, Settings.HIDE_REPOST_BUTTON, (p, on) -> actionButton(p, on, 2));
        put(sketches, Settings.HIDE_SHARE_BUTTON, (p, on) -> actionButton(p, on, 3));
        put(sketches, Settings.HIDE_SAVE_BUTTON, (p, on) -> actionButton(p, on, 4));
        return Collections.unmodifiableMap(sketches);
    }

    private static void put(Map<String, Sketch> sketches, BooleanSetting setting, Sketch sketch) {
        sketches.put(setting.key, sketch);
    }

    /** Draws a block at [y] and says how tall it was, in fractions of the screen. */
    private interface Block {
        float draw(PicturePair.Pen pen, float y);
    }

    /** The feed's top: Threads' mark in the middle of the bar. */
    private static void top(PicturePair.Pen p, int logo) {
        p.ring(0.5f, 0.05f, 0.05f, logo);
    }

    /** The tab bar along the bottom, five icons, with a dot over [badge] (or none for -1). */
    private static void tabs(PicturePair.Pen p, int badge, int badgeColor) {
        p.box(0, 0.9f, 1, 0.1f, 0, p.palette.quieter);
        for (int i = 0; i < 5; i++) p.ring(0.12f + i * 0.19f, 0.95f, 0.04f, p.palette.quiet);
        if (badge >= 0) p.dot(0.12f + badge * 0.19f + 0.04f, 0.925f, 0.025f, badgeColor);
    }

    /** A feed with [block] between two posts while off, and the posts closing up while on. */
    private static void insertInFeed(PicturePair.Pen p, boolean on, Block block) {
        int quiet = p.palette.quiet;
        top(p, quiet);
        p.post(0.11f, 4, quiet);
        float y = 0.29f;
        if (!on) y += block.draw(p, y);
        p.post(y, 4, quiet);
        p.post(y + 0.18f, 4, quiet);
        tabs(p, -1, 0);
    }

    private static float ad(PicturePair.Pen p, float y) {
        int accent = p.palette.changed;
        p.dot(0.12f, y + 0.035f, 0.06f, accent);
        p.text(0.24f, y + 0.015f, 0.3f, accent);
        p.text(0.24f, y + 0.05f, 0.18f, accent);
        p.box(0.24f, y + 0.08f, 0.68f, 0.17f, 0.05f, accent);
        return 0.29f;
    }

    private static float people(PicturePair.Pen p, float y) {
        int accent = p.palette.changed;
        p.text(0.08f, y + 0.01f, 0.4f, accent);
        for (int i = 0; i < 3; i++) {
            float x = 0.06f + i * 0.31f;
            p.box(x, y + 0.04f, 0.27f, 0.17f, 0.05f, p.palette.quieter);
            p.dot(x + 0.135f, y + 0.095f, 0.06f, accent);
            p.text(x + 0.05f, y + 0.15f, 0.17f, accent);
            p.box(x + 0.04f, y + 0.18f, 0.19f, 0.022f, 0.02f, accent);
        }
        return 0.25f;
    }

    private static float suggestedThreads(PicturePair.Pen p, float y) {
        int accent = p.palette.changed;
        p.text(0.08f, y + 0.01f, 0.45f, accent);
        p.post(y + 0.04f, 4, accent);
        return 0.22f;
    }

    private static float interests(PicturePair.Pen p, float y) {
        int accent = p.palette.changed;
        p.box(0.06f, y, 0.88f, 0.17f, 0.05f, p.palette.quieter);
        p.text(0.12f, y + 0.03f, 0.5f, accent);
        for (int i = 0; i < 3; i++) p.box(0.12f + i * 0.26f, y + 0.08f, 0.22f, 0.05f, 0.1f, accent);
        return 0.2f;
    }

    private static float liveChats(PicturePair.Pen p, float y) {
        int accent = p.palette.changed;
        p.box(0.06f, y, 0.88f, 0.18f, 0.05f, p.palette.quieter);
        p.dot(0.14f, y + 0.05f, 0.03f, accent);
        p.text(0.22f, y + 0.035f, 0.42f, accent);
        p.box(0.12f, y + 0.105f, 0.76f, 0.045f, 0.04f, accent);
        return 0.21f;
    }

    /** A post someone reposted: the small "reposted" line over the post it carries. */
    private static float repost(PicturePair.Pen p, float y) {
        int accent = p.palette.changed;
        p.ring(0.1f, y + 0.02f, 0.02f, accent);
        p.text(0.15f, y + 0.01f, 0.3f, accent);
        p.post(y + 0.04f, 4, accent);
        return 0.22f;
    }

    /** A post with a picture, and the small label over it that says AI made it. */
    private static float aiLabeled(PicturePair.Pen p, float y) {
        int accent = p.palette.changed;
        p.dot(0.12f, y + 0.035f, 0.06f, accent);
        p.text(0.24f, y + 0.015f, 0.3f, accent);
        p.ring(0.255f, y + 0.055f, 0.012f, accent);
        p.text(0.29f, y + 0.048f, 0.16f, accent);
        p.box(0.24f, y + 0.08f, 0.68f, 0.13f, 0.05f, accent);
        return 0.25f;
    }

    /** A feed post whose words match the list, with a link card under its text. */
    private static float matchingPost(PicturePair.Pen p, float y) {
        int accent = p.palette.changed;
        p.dot(0.12f, y + 0.035f, 0.06f, accent);
        p.text(0.24f, y + 0.015f, 0.3f, accent);
        p.text(0.24f, y + 0.05f, 0.56f, accent);
        p.box(0.24f, y + 0.08f, 0.68f, 0.07f, 0.04f, accent);
        return 0.19f;
    }

    /**
     * The top of For you: the ticker's row of topics and a welcome card over the posts while off, the
     * posts moved up to the top while on.
     */
    private static void trends(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        top(p, quiet);
        float y = 0.11f;
        if (!on) {
            int accent = p.palette.changed;
            for (int i = 0; i < 3; i++) p.box(0.06f + i * 0.3f, y, 0.27f, 0.045f, 0.1f, accent);
            y += 0.07f;
            p.box(0.06f, y, 0.88f, 0.16f, 0.05f, p.palette.quieter);
            p.text(0.12f, y + 0.03f, 0.45f, accent);
            p.text(0.12f, y + 0.07f, 0.6f, accent);
            p.box(0.12f, y + 0.11f, 0.22f, 0.03f, 0.1f, accent);
            y += 0.19f;
        }
        p.post(y, 4, quiet);
        p.post(y + 0.18f, 4, quiet);
        p.post(y + 0.36f, 4, quiet);
        tabs(p, -1, 0);
    }

    /** Activity's list with an account to follow and a suggested thread in it while off, closed up while on. */
    private static void activitySuggestions(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        int accent = p.palette.changed;
        p.text(0.08f, 0.04f, 0.3f, p.palette.mid);
        float y = 0.1f;
        for (int i = 0; i < 7; i++) {
            boolean account = i == 1, thread = i == 4;
            if (on && (account || thread)) continue;
            int color = account || thread ? accent : quiet;
            p.dot(0.12f, y + 0.035f, 0.055f, color);
            p.text(0.24f, y + 0.015f, 0.34f, color);
            p.text(0.24f, y + 0.05f, account ? 0.3f : 0.5f, color);
            if (account) p.box(0.72f, y + 0.01f, 0.2f, 0.05f, 0.08f, color);
            y += 0.11f;
        }
        tabs(p, -1, 0);
    }

    private static void searchSuggestions(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        p.box(0.06f, 0.05f, 0.88f, 0.06f, 0.1f, p.palette.quieter);
        p.ring(0.13f, 0.08f, 0.025f, quiet);
        if (!on) {
            int accent = p.palette.changed;
            for (int i = 0; i < 5; i++) {
                float y = 0.16f + i * 0.13f;
                p.dot(0.12f, y + 0.03f, 0.055f, accent);
                p.text(0.24f, y + 0.01f, 0.36f, accent);
                p.text(0.24f, y + 0.045f, 0.22f, accent);
                p.box(0.72f, y + 0.01f, 0.2f, 0.05f, 0.08f, accent);
            }
        }
        tabs(p, -1, 0);
    }

    /** Search with an Ask Meta AI row over the suggestions while off, and the suggestions alone on. */
    private static void metaAi(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        p.box(0.06f, 0.05f, 0.88f, 0.06f, 0.1f, p.palette.quieter);
        p.ring(0.13f, 0.08f, 0.025f, quiet);
        float y = 0.16f;
        if (!on) {
            int accent = p.palette.changed;
            p.ring(0.12f, y + 0.035f, 0.04f, accent);
            p.text(0.24f, y + 0.025f, 0.4f, accent);
            y += 0.11f;
        }
        for (int i = 0; i < 4; i++) {
            p.ring(0.12f, y + 0.035f, 0.03f, quiet);
            p.text(0.24f, y + 0.025f, i % 2 == 0 ? 0.42f : 0.3f, quiet);
            y += 0.11f;
        }
        tabs(p, -1, 0);
    }

    private static void autoplay(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        top(p, quiet);
        p.dot(0.12f, 0.145f, 0.06f, quiet);
        p.text(0.24f, 0.125f, 0.3f, quiet);
        p.box(0.24f, 0.17f, 0.68f, 0.4f, 0.05f, p.palette.quieter);
        int accent = p.palette.changed;
        if (on) {
            p.dot(0.58f, 0.37f, 0.1f, accent);
            p.dot(0.58f, 0.37f, 0.04f, p.palette.quieter);
        } else {
            p.box(0.27f, 0.54f, 0.62f, 0.012f, 0.01f, p.palette.quiet);
            p.box(0.27f, 0.54f, 0.36f, 0.012f, 0.01f, accent);
        }
        p.post(0.62f, 4, quiet);
        tabs(p, -1, 0);
    }

    /**
     * A feed video at its end. Off, it circles back to the start: a loop over the picture and the
     * bar running again from the left. On, it rests on its last frame with the bar full.
     */
    private static void looping(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        top(p, quiet);
        p.dot(0.12f, 0.145f, 0.06f, quiet);
        p.text(0.24f, 0.125f, 0.3f, quiet);
        p.box(0.24f, 0.17f, 0.68f, 0.4f, 0.05f, p.palette.quieter);
        int accent = p.palette.changed;
        p.box(0.27f, 0.54f, 0.62f, 0.012f, 0.01f, quiet);
        if (on) {
            p.box(0.27f, 0.54f, 0.62f, 0.012f, 0.01f, p.palette.mid);
        } else {
            p.ring(0.58f, 0.37f, 0.08f, accent);
            p.dot(0.66f, 0.37f, 0.025f, accent);
            p.box(0.27f, 0.54f, 0.1f, 0.012f, 0.01f, accent);
        }
        p.post(0.62f, 4, quiet);
        tabs(p, -1, 0);
    }

    private static void photoQuality(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        top(p, quiet);
        p.dot(0.12f, 0.145f, 0.06f, quiet);
        p.text(0.24f, 0.125f, 0.3f, quiet);
        int accent = p.palette.changed;
        if (on) {
            p.box(0.24f, 0.17f, 0.68f, 0.42f, 0.05f, accent);
            p.dot(0.72f, 0.26f, 0.06f, p.palette.screen);
            p.box(0.3f, 0.45f, 0.56f, 0.08f, 0.03f, p.palette.screen);
        } else {
            // Coarse blocks: the smaller copy blown up.
            for (int row = 0; row < 4; row++) {
                for (int column = 0; column < 3; column++) {
                    int shade = (row + column) % 2 == 0 ? accent : p.palette.mid;
                    p.box(0.24f + column * 0.2267f, 0.17f + row * 0.105f, 0.2267f, 0.105f, 0, shade);
                }
            }
        }
        p.post(0.64f, 4, quiet);
        tabs(p, -1, 0);
    }

    private static void replies(PicturePair.Pen p, boolean on, boolean link) {
        int quiet = p.palette.quiet;
        top(p, quiet);
        p.post(0.11f, 4, quiet);
        p.box(0, 0.285f, 1, 0.004f, 0, p.palette.quieter);
        float y = 0.31f;
        p.post(y, 4, quiet);
        y += 0.18f;
        if (!on) {
            int accent = p.palette.changed;
            p.dot(0.12f, y + 0.035f, 0.06f, accent);
            p.text(0.24f, y + 0.015f, 0.3f, accent);
            if (link) {
                p.box(0.24f, y + 0.05f, 0.68f, 0.09f, 0.04f, accent);
                y += 0.17f;
            } else {
                p.text(0.24f, y + 0.05f, 0.62f, accent);
                p.text(0.24f, y + 0.08f, 0.44f, accent);
                y += 0.14f;
            }
        }
        p.post(y, 4, quiet);
        tabs(p, -1, 0);
    }

    private static void pureBlack(PicturePair.Pen p, boolean on) {
        p.fill(on ? Color.BLACK : PicturePair.Palette.blend(Color.WHITE, Color.BLACK, 0.11f));
        int quiet = p.palette.quiet;
        top(p, quiet);
        p.post(0.11f, 4, quiet);
        p.post(0.31f, 4, quiet);
        p.post(0.51f, 4, quiet);
        tabs(p, -1, 0);
    }

    private static void headerLogo(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        if (on) {
            p.dot(0.5f, 0.055f, 0.065f, p.palette.changed);
            p.dot(0.5f, 0.055f, 0.03f, p.palette.screen);
        } else {
            top(p, p.palette.mid);
        }
        p.post(0.13f, 4, quiet);
        p.post(0.33f, 4, quiet);
        p.post(0.53f, 4, quiet);
        tabs(p, -1, 0);
    }

    private static void font(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        top(p, quiet);
        int text = on ? p.palette.changed : quiet;
        for (int i = 0; i < 3; i++) {
            float y = 0.11f + i * 0.22f;
            p.dot(0.12f, y + 0.035f, 0.06f, quiet);
            float height = on ? 0.03f : 0.022f;
            p.box(0.24f, y + 0.01f, on ? 0.34f : 0.3f, height, on ? 0.005f : 0.02f, text);
            p.box(0.24f, y + 0.055f, on ? 0.66f : 0.6f, height, on ? 0.005f : 0.02f, text);
            p.box(0.24f, y + 0.1f, on ? 0.54f : 0.5f, height, on ? 0.005f : 0.02f, text);
        }
        tabs(p, -1, 0);
    }

    private static void instagramButton(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        top(p, quiet);
        if (!on) {
            int accent = p.palette.changed;
            p.box(0.82f, 0.02f, 0.1f, 0.055f, 0.03f, accent);
            p.dot(0.87f, 0.0475f, 0.022f, p.palette.screen);
        }
        p.post(0.11f, 4, quiet);
        p.post(0.31f, 4, quiet);
        p.post(0.51f, 4, quiet);
        tabs(p, -1, 0);
    }

    private static void createGroup(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        p.text(0.08f, 0.04f, 0.3f, p.palette.mid);
        float y = 0.1f;
        if (!on) {
            p.box(0.06f, y, 0.88f, 0.065f, 0.1f, p.palette.changed);
            y += 0.1f;
        }
        for (int i = 0; i < 5; i++) {
            float row = y + i * 0.11f;
            p.dot(0.12f, row + 0.035f, 0.055f, quiet);
            p.text(0.24f, row + 0.015f, 0.34f, quiet);
            p.text(0.24f, row + 0.05f, 0.5f, quiet);
        }
        tabs(p, -1, 0);
    }

    /** The share sheet over a dimmed feed: chats with suggested people in between while off, chats alone on. */
    private static void shareSuggestions(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        p.post(0.03f, 3, p.palette.quieter);
        p.box(0.4f, 0.235f, 0.2f, 0.012f, 0.5f, p.palette.mid);
        p.box(0.06f, 0.27f, 0.88f, 0.055f, 0.3f, p.palette.quieter);
        float y = 0.36f;
        for (int i = 0; i < 5; i++) {
            boolean person = i == 1 || i == 3;
            if (on && person) continue;
            int color = person ? p.palette.changed : quiet;
            p.dot(0.12f, y + 0.035f, 0.055f, color);
            p.text(0.24f, y + 0.015f, 0.34f, color);
            p.text(0.24f, y + 0.05f, 0.24f, color);
            p.ring(0.88f, y + 0.035f, 0.03f, color);
            y += 0.11f;
        }
    }

    private static void activityBadge(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        top(p, quiet);
        p.post(0.11f, 4, quiet);
        p.post(0.31f, 4, quiet);
        p.post(0.51f, 4, quiet);
        tabs(p, on ? -1 : 3, p.palette.changed);
    }

    /** Activity's list with the "Turn on notifications" card under it while off, and the list alone on. */
    private static void notificationPrompt(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        p.text(0.08f, 0.04f, 0.3f, p.palette.mid);
        for (int i = 0; i < 5; i++) {
            float row = 0.1f + i * 0.11f;
            p.dot(0.12f, row + 0.035f, 0.055f, quiet);
            p.text(0.24f, row + 0.015f, 0.34f, quiet);
            p.text(0.24f, row + 0.05f, 0.5f, quiet);
        }
        if (!on) {
            int accent = p.palette.changed;
            p.box(0.06f, 0.67f, 0.88f, 0.19f, 0.05f, p.palette.quieter);
            p.ring(0.5f, 0.71f, 0.03f, accent);
            p.text(0.2f, 0.76f, 0.6f, accent);
            p.box(0.3f, 0.8f, 0.4f, 0.045f, 0.1f, accent);
        }
        tabs(p, -1, 0);
    }

    /**
     * The tab bar along the bottom edge while off. While on, the feed runs on to the edge and a
     * rounded bar floats over it, a little in from the sides and up from the bottom, with a soft
     * highlight behind the tab you're on.
     */
    private static void floatingTabBar(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        top(p, quiet);
        p.post(0.11f, 4, quiet);
        p.post(0.31f, 4, quiet);
        p.post(0.51f, 4, quiet);
        if (!on) {
            tabs(p, -1, 0);
            return;
        }
        // A post where the bar was: the feed goes on under the floating bar.
        p.post(0.71f, 4, quiet);
        int accent = p.palette.changed;
        float left = 0.06f;
        float width = 0.88f;
        float slot = width / 5;
        p.box(left, 0.855f, width, 0.09f, 0.1f, accent);
        p.box(left + 0.015f, 0.865f, slot - 0.03f, 0.07f, 0.08f, PicturePair.Palette.blend(p.palette.screen, accent, 0.35f));
        for (int i = 0; i < 5; i++) p.ring(left + slot / 2 + i * slot, 0.9f, 0.035f, p.palette.screen);
    }

    private static void ghostBubbles(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        top(p, quiet);
        p.post(0.15f, 4, quiet);
        if (!on) {
            int accent = p.palette.changed;
            p.box(0.04f, 0.1f, 0.2f, 0.04f, 0.1f, accent);
            p.box(0.1f, 0.135f, 0.04f, 0.015f, 0.01f, accent);
        }
        p.post(0.35f, 4, quiet);
        p.post(0.55f, 4, quiet);
        tabs(p, -1, 0);
    }

    private static void fullSizePicture(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        int accent = p.palette.changed;
        if (on) {
            p.fill(p.palette.quieter);
            p.box(0, 0.25f, 1, 0.5f, 0, accent);
        } else {
            p.text(0.08f, 0.06f, 0.36f, p.palette.mid);
            p.text(0.08f, 0.1f, 0.22f, quiet);
            p.dot(0.8f, 0.09f, 0.07f, accent);
            p.text(0.08f, 0.2f, 0.7f, quiet);
            p.text(0.08f, 0.24f, 0.5f, quiet);
            p.post(0.33f, 4, quiet);
            p.post(0.53f, 4, quiet);
            tabs(p, -1, 0);
        }
    }

    private static void postTimes(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        top(p, quiet);
        for (int i = 0; i < 3; i++) {
            float y = 0.11f + i * 0.2f;
            p.post(y, 4, quiet);
            p.text(on ? 0.5f : 0.8f, y + 0.015f, on ? 0.42f : 0.12f, p.palette.changed);
        }
        tabs(p, -1, 0);
    }

    /**
     * Three posts with the date and time on. On, the two recent ones also show a short time and a
     * dot in front of it. The last is more than a week old and shows the date and time alone.
     */
    private static void postTimesBeside(PicturePair.Pen p, boolean on) {
        int quiet = p.palette.quiet;
        top(p, quiet);
        for (int i = 0; i < 3; i++) {
            float y = 0.11f + i * 0.2f;
            // A post with a shorter name, so the short time fits in front of the date and time.
            p.dot(0.12f, y + 0.035f, 0.06f, quiet);
            p.text(0.24f, y + 0.015f, 0.2f, quiet);
            p.text(0.24f, y + 0.05f, 0.6f, quiet);
            p.text(0.24f, y + 0.08f, 0.5f, quiet);
            for (int action = 0; action < 4; action++) p.ring(0.28f + action * 0.14f, y + 0.13f, 0.035f, quiet);
            p.text(0.58f, y + 0.015f, 0.36f, p.palette.mid);
            if (on && i < 2) {
                p.text(0.47f, y + 0.015f, 0.06f, p.palette.changed);
                p.dot(0.555f, y + 0.026f, 0.008f, p.palette.changed);
            }
        }
        tabs(p, -1, 0);
    }

    private static void actionButton(PicturePair.Pen p, boolean on, int which) {
        int quiet = p.palette.quiet;
        top(p, quiet);
        for (int i = 0; i < 3; i++) {
            float y = 0.11f + i * 0.22f;
            p.dot(0.12f, y + 0.035f, 0.06f, quiet);
            p.text(0.24f, y + 0.015f, 0.3f, quiet);
            p.text(0.24f, y + 0.05f, 0.6f, quiet);
            p.text(0.24f, y + 0.08f, 0.5f, quiet);
            for (int action = 0; action < 5; action++) {
                if (action == which && on) continue;
                p.ring(0.28f + action * 0.14f, y + 0.14f, 0.035f, action == which ? p.palette.changed : quiet);
            }
        }
        tabs(p, -1, 0);
    }
}
