/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 *
 * The sketch style follows HushGram's settings pictures (SysAdminDoc/HushGram). The Full screen
 * button and the Tako bubble are Hushfeed's (SysAdminDoc/hushfeed).
 */
package app.morphe.extension.pinedrama.settings.preference.pictures;

import static app.morphe.extension.pinedrama.settings.preference.pictures.PicturePair.Phone.HEIGHT;
import static app.morphe.extension.pinedrama.settings.preference.pictures.PicturePair.Phone.NAVIGATION;
import static app.morphe.extension.pinedrama.settings.preference.pictures.PicturePair.Phone.STATUS;
import static app.morphe.extension.pinedrama.settings.preference.pictures.PicturePair.Phone.TABS;
import static app.morphe.extension.pinedrama.settings.preference.pictures.PicturePair.Phone.WIDTH;

import app.morphe.extension.pinedrama.settings.preference.pictures.PicturePair.Phone;

/**
 * Sketches for rows whose change is a small mark on the feed, the comments or a profile: the
 * rings around the creator's picture, what's written beside the name, HushPine's own buttons on a
 * video, and the cards and replies a comment sheet can do without.
 */
final class RowSketches {
    /** Where {@link FeedSketches#feed} puts the right column's middle, with nothing along the bottom. */
    private static final float COLUMN = 72;
    /** The creator's picture, at the top of that column. */
    private static final float PICTURE = TABS - 58;
    /** The creator's name, over the caption. */
    private static final float NAME = TABS - 18;
    /** The first comment's middle on the usual sheet, and the step to the next. */
    private static final float COMMENT = 74;
    private static final float COMMENT_STEP = 20;

    private RowSketches() {
    }

    private static void feed(Phone p) {
        FeedSketches.feed(p, FeedSketches.USUAL, 0);
    }

    // The feed's right column.

    static void hideStoryRing(Phone p, boolean on) {
        FeedSketches.feed(p, FeedSketches.USUAL & ~FeedSketches.FOLLOW, 0);
        if (!on) p.ring(COLUMN, PICTURE, 6.4f, 1.2f, p.accent);
    }

    /** The same ring with the LIVE tag across its foot. */
    static void hideLiveRing(Phone p, boolean on) {
        hideStoryRing(p, on);
        if (on) return;
        p.rect(COLUMN - 6, PICTURE + 4, COLUMN + 6, PICTURE + 8.6f, 1.4f, p.accent);
        p.text(COLUMN - 3.4f, PICTURE + 6.3f, 6.8f, p.screen);
    }

    /** The count under each button, short and then in full. */
    static void exactCounts(Phone p, boolean on) {
        feed(p);
        float wide = on ? 14 : 5;
        for (int button = 0; button < 4; button++) {
            p.text(COLUMN - wide / 2f, TABS - 44 + button * 9 + 4.5f, wide, p.accent);
        }
    }

    /** The flag over the creator's picture. */
    static void hideReportButton(Phone p, boolean on) {
        feed(p);
        if (on) return;
        float middle = PICTURE - 11;
        p.rect(COLUMN - 2.6f, middle - 3.6f, COLUMN - 1.6f, middle + 3.6f, 0.4f, p.accent);
        p.rect(COLUMN - 1.6f, middle - 3.6f, COLUMN + 3.4f, middle + 0.4f, 0.6f, p.accent);
    }

    /** The bubble beside the share button. */
    static void hideSharePrompt(Phone p, boolean on) {
        feed(p);
        if (on) return;
        p.rect(34, NAME - 4.5f, 67, NAME + 4.5f, 3, p.accent);
        p.text(39, NAME, 22, p.screen);
    }

    // Beside the creator's name.

    static void hideLocation(Phone p, boolean on) {
        feed(p);
        if (on) return;
        p.rect(4, NAME - 10, 32, NAME - 3.6f, 2, p.accent);
        p.circle(8, NAME - 6.8f, 1.3f, p.screen);
        p.text(11, NAME - 6.8f, 16, p.screen);
    }

    static void postedFrom(Phone p, boolean on) {
        feed(p);
        if (on) p.text(25, NAME, 10, p.accent);
    }

    /** The country's letters, then its flag. */
    static void countryAsFlag(Phone p, boolean on) {
        feed(p);
        if (!on) {
            p.text(25, NAME, 10, p.accent);
            return;
        }
        p.rect(25, NAME - 2.6f, 33, NAME + 2.6f, 0.6f, p.accent);
        p.rect(25, NAME - 0.9f, 33, NAME + 0.9f, 0, p.screen);
    }

    /** The chosen name, then the longer @handle in its place. */
    static void handleForName(Phone p, boolean on) {
        feed(p);
        p.text(4, NAME, on ? 30 : 18, p.accent);
    }

    /** A percentage after the name: the sign's two dots, then the number. */
    static void engagementRate(Phone p, boolean on) {
        feed(p);
        if (!on) return;
        p.text(25, NAME, 7, p.accent);
        p.circle(34.4f, NAME - 1.2f, 1, p.accent);
        p.circle(37, NAME + 1.2f, 1, p.accent);
    }

    // HushPine's own buttons, where they start out over a video.

    private static void videoButton(Phone p, boolean on, Glyph glyph) {
        feed(p);
        if (!on) return;
        p.circle(62, 67, 5.4f, p.accent);
        glyph.draw(p, 62, 67);
    }

    private interface Glyph {
        void draw(Phone p, float x, float y);
    }

    static void blockButton(Phone p, boolean on) {
        videoButton(p, on, (phone, x, y) -> {
            phone.ring(x, y, 3.2f, 0.9f, phone.screen);
            phone.rect(x - 2.4f, y - 0.5f, x + 2.4f, y + 0.5f, 0.3f, phone.screen);
        });
    }

    static void hideButton(Phone p, boolean on) {
        videoButton(p, on, (phone, x, y) -> {
            phone.rect(x - 3.2f, y - 1.8f, x + 3.2f, y + 1.8f, 1.8f, phone.screen);
            phone.circle(x, y, 1.1f, phone.accent);
        });
    }

    static void blockSoundButton(Phone p, boolean on) {
        videoButton(p, on, (phone, x, y) -> {
            phone.circle(x - 1, y + 2, 1.5f, phone.screen);
            phone.rect(x, y - 3, x + 0.9f, y + 2, 0.3f, phone.screen);
            phone.rect(x, y - 3, x + 2.8f, y - 1.8f, 0.3f, phone.screen);
        });
    }

    static void notInterestedButton(Phone p, boolean on) {
        videoButton(p, on, (phone, x, y) -> phone.rect(x - 3, y - 0.7f, x + 3, y + 0.7f, 0.6f, phone.screen));
    }

    static void muteButton(Phone p, boolean on) {
        videoButton(p, on, (phone, x, y) -> {
            phone.rect(x - 3.2f, y - 1.2f, x - 1.4f, y + 1.2f, 0.3f, phone.screen);
            phone.back(x - 0.6f, y, 5, phone.screen);
            phone.rect(x + 1.8f, y - 1.6f, x + 2.6f, y + 1.6f, 0.3f, phone.screen);
        });
    }

    // Over a wide video.

    static void hideFullscreenButton(Phone p, boolean on) {
        p.rect(0, 0, WIDTH, TABS, 0, p.screen);
        p.statusBar(p.line);
        float top = 46;
        float bottom = top + WIDTH * 9 / 16f;
        p.video(top, bottom);
        p.play(WIDTH / 2f, (top + bottom) / 2f, 6, p.line);
        if (!on) {
            float pill = bottom + 5;
            p.rect(WIDTH / 2f - 15, pill, WIDTH / 2f + 15, pill + 8, 4, p.accent);
            p.outline(WIDTH / 2f - 11, pill + 2.4f, WIDTH / 2f - 7, pill + 5.6f, 0.6f, 0.6f, p.screen);
            p.text(WIDTH / 2f - 4, pill + 4, 16, p.screen);
        }
        // The right column and the caption, as on any video.
        for (int button = 0; button < 4; button++) p.circle(COLUMN, 104 + button * 9, 2.6f, p.line);
        p.text(4, TABS - 16, 18, p.line);
        p.text(4, TABS - 11, 50, p.line);
        p.text(4, TABS - 6.4f, 34, p.line);
        p.tabBar();
        p.navigationBar();
        p.text(WIDTH / 2f - 6, STATUS + 6, 12, p.line);
    }

    static void hideTakoBubble(Phone p, boolean on) {
        FeedSketches.hides(p, on, FeedSketches.TAKO);
    }

    // The comments.

    /** A comment made of a picture, then the next comment in its place. */
    static void hidePictureComments(Phone p, boolean on) {
        PageSketches.comments(p, 0, 0);
        if (on) return;
        p.rect(15, COMMENT - 2, 66, COMMENT + 15, 0, p.bar);
        p.rect(16, COMMENT - 1, 34, COMMENT + 13, 2, p.accent);
        p.circle(21, COMMENT + 3, 1.6f, p.bar);
        p.rect(19, COMMENT + 8, 31, COMMENT + 10.4f, 1, p.bar);
    }

    /** A vote over the first comments, with its two answers. */
    static void hidePolls(Phone p, boolean on) {
        PageSketches.comments(p, 0, 0);
        if (on) return;
        float top = COMMENT - 8;
        p.rect(0, top, WIDTH, top + 28, 0, p.bar);
        p.outline(5, top + 1, 79, top + 26, 3, 0.8f, p.accent);
        p.text(10, top + 6, 34, p.line);
        p.rect(10, top + 10, 74, top + 16, 2, p.accent);
        p.rect(10, top + 18, 52, top + 23.6f, 2, p.soft);
    }

    /** The reply open under the first comment, set in from it. */
    static void hideReplyPreviews(Phone p, boolean on) {
        PageSketches.comments(p, 0, 0);
        if (on) return;
        float reply = COMMENT + COMMENT_STEP;
        p.rect(0, reply - 7, WIDTH, reply + 7, 0, p.bar);
        p.circle(20, reply, 3, p.accent);
        p.text(26, reply - 3, 14, p.accent);
        p.text(26, reply + 1.2f, 34, p.accent);
    }

    /** The search box HushPine adds over the comments. */
    static void commentSearch(Phone p, boolean on) {
        PageSketches.comments(p, 0, 0);
        if (on) searchBox(p);
    }

    /** That box, then a button at the top left in its place. */
    static void foldedCommentSearch(Phone p, boolean on) {
        PageSketches.comments(p, 0, 0);
        if (on) p.magnifier(8, 62, 1, p.accent);
        else searchBox(p);
    }

    private static void searchBox(Phone p) {
        p.rect(0, COMMENT - 7, WIDTH, COMMENT + 7, 0, p.bar);
        p.outline(4, COMMENT - 5, 80, COMMENT + 5, 4, 0.9f, p.accent);
        p.magnifier(10, COMMENT, 0.8f, p.accent);
        p.text(16, COMMENT, 30, p.accent);
    }

    // A profile.

    /** The line under the @username. */
    static void followStatus(Phone p, boolean on) {
        PageSketches.profile(p, 0, 0);
        if (!on) return;
        float line = STATUS + 18 + 15.2f;
        p.rect(0, line - 1.6f, WIDTH, line + 1.4f, 0, p.screen);
        p.text(WIDTH / 2f - 13, line, 26, p.accent);
    }

    /** Black from edge to edge behind the comments, where the dark gray was. */
    static void amoledDark(Phone p, boolean on) {
        p.rect(0, 0, WIDTH, HEIGHT, 0, on ? 0xff000000 : 0xff2b2b2b);
        p.rect(0, 0, WIDTH, STATUS + 12, 0, on ? 0xff000000 : 0xff383838);
        p.statusBar(0xffd0d0d0);
        p.text(WIDTH / 2f - 9, STATUS + 6, 18, 0xffd0d0d0);
        for (int row = 0; row < 6; row++) {
            float middle = STATUS + 24 + row * 20;
            p.circle(10, middle, 5, 0xff808080);
            p.text(20, middle - 2.4f, 24, 0xffd0d0d0);
            p.text(20, middle + 2.4f, 44, 0xff808080);
        }
        p.outline(0.6f, 0.6f, WIDTH - 0.6f, HEIGHT - NAVIGATION, 8, 0.8f, on ? p.accent : 0xff555555);
    }
}
