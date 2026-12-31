/*
 * Ported from https://github.com/SysAdminDoc/HushGram (GPL-3.0), pictures/Sketches.java,
 * modified for HushTumblr (Tumblr), 2026: Tumblr's visual settings and their sketches.
 */
package app.hushtumblr.extension.tumblr.settings;

import static app.hushtumblr.extension.tumblr.settings.PicturePair.Phone.ACCOUNT;
import static app.hushtumblr.extension.tumblr.settings.PicturePair.Phone.ALL_TABS;
import static app.hushtumblr.extension.tumblr.settings.PicturePair.Phone.COMMUNITIES;
import static app.hushtumblr.extension.tumblr.settings.PicturePair.Phone.EXPLORE;
import static app.hushtumblr.extension.tumblr.settings.PicturePair.Phone.HEIGHT;
import static app.hushtumblr.extension.tumblr.settings.PicturePair.Phone.HOME;
import static app.hushtumblr.extension.tumblr.settings.PicturePair.Phone.NOTIFICATIONS;
import static app.hushtumblr.extension.tumblr.settings.PicturePair.Phone.STATUS;
import static app.hushtumblr.extension.tumblr.settings.PicturePair.Phone.TABS_TOP;
import static app.hushtumblr.extension.tumblr.settings.PicturePair.Phone.TV;
import static app.hushtumblr.extension.tumblr.settings.PicturePair.Phone.WIDTH;

import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

import app.hushtumblr.extension.shared.settings.BooleanSetting;
import app.hushtumblr.extension.tumblr.settings.PicturePair.Palette;
import app.hushtumblr.extension.tumblr.settings.PicturePair.Phone;
import app.hushtumblr.extension.tumblr.settings.PicturePair.Post;

/**
 * The settings rows whose help sheet shows a picture of what they change, by key, and the sketch
 * each one draws. A test checks each key is a real row on its page.
 *
 * <p>To add a sketch:
 * <ol>
 * <li>Write a method {@code private static void name(Phone p, boolean on)} that draws one frame: the
 * setting off when {@code on} is false (or the first end of a choice's range), on when it's true
 * (or the other end). A frame that looks like the dashboard calls {@link Phone#dashboard} or
 * {@link #dashboardWith}.</li>
 * <li>Draw in screen units: the screen is {@link Phone#WIDTH} by {@link Phone#HEIGHT} (84 by 168)
 * with (0, 0) at its top left, the status bar the top {@link Phone#STATUS}, Tumblr's bottom bar from
 * {@link Phone#TABS_TOP}. Simple shapes only, and no text: blocks, lines of text, circles, rings and
 * the kit's bars and posts.</li>
 * <li>Draw the part the setting changes in {@code p.accent} (or {@code p.soft} for a changed
 * surface) and everything else in the quiet {@code p.block}, {@code p.bar} and {@code p.line}. Off
 * and on must differ somewhere a reader can see.</li>
 * <li>Add one line to the table below: {@link #toggle} for a switch, whose frames are labeled Off
 * and On, or {@link #choice} for a row of choices with the labels of the two ends it shows.</li>
 * </ol>
 * The frames mirror themselves right to left, so a sketch doesn't.
 */
final class Sketches {
    /** Draws one frame of a sketch on [phone]: the setting [on], or off. */
    interface Drawer {
        void draw(Phone phone, boolean on);
    }

    /** A row's sketch, and what its two frames are called when they aren't Off and On. */
    static final class Sketch {
        final Drawer drawer;
        /** The first frame's label, or null for Off. */
        @Nullable final Supplier<CharSequence> off;
        /** The second frame's label, or null for On. */
        @Nullable final Supplier<CharSequence> on;

        Sketch(Drawer drawer, @Nullable Supplier<CharSequence> off, @Nullable Supplier<CharSequence> on) {
            this.drawer = drawer;
            this.off = off;
            this.on = on;
        }
    }

    /** The post footer's buttons, start to end. */
    static final int SAVE = 0;
    static final int SHARE = 1;
    static final int COMMENT = 2;
    static final int REBLOG = 3;
    static final int LIKE = 4;

    private static final Map<String, Sketch> BY_KEY = new LinkedHashMap<>();

    static {
        // Posts: what a post shows.
        toggle(Settings.SHOW_MUTUAL_MARKERS, Sketches::mutualMarkers);
        toggle(Settings.SHOW_POST_TIMESTAMPS, Sketches::postTimestamps);
        toggle(Settings.SHOW_IMAGE_DESCRIPTIONS, Sketches::imageDescriptions);
        toggle(Settings.SHARPER_IMAGES, Sketches::sharperImages);
        toggle(Settings.COLLAPSE_LONG_POSTS, Sketches::collapseLongPosts);
        BY_KEY.put(HushTumblrPreferenceFragment.LONG_POST_SIZE_ROW, new Sketch(Sketches::collapsedLength,
                () -> HushTumblrPreferenceFragment.longPostSizeShown("5"),
                () -> HushTumblrPreferenceFragment.longPostSizeShown("80")));
        toggle(Settings.UNFOLD_LONG_TEXT, Sketches::unfoldLongText);
        toggle(Settings.REVEAL_ALLOWED_MATURE_CONTENT, Sketches::revealMatureContent);
        toggle(Settings.HIDE_HASHTAGS, Sketches::hideHashtags);
        toggle(Settings.HIDE_FOLLOW_BUTTON, Sketches::hideFollowButton);
        toggle(Settings.HIDE_JOIN_BUTTONS, Sketches::hideJoinButtons);
        toggle(Settings.HIDE_NOTE_COUNTS, Sketches::hideNoteCounts);
        toggle(Settings.ONE_NOTES_COUNT, Sketches::oneNotesCount);
        toggle(Settings.HIDE_LIKE_BUTTON, (p, on) -> hideButton(p, on, LIKE));
        toggle(Settings.HIDE_REBLOG_BUTTON, (p, on) -> hideButton(p, on, REBLOG));
        toggle(Settings.HIDE_COMMENT_BUTTON, (p, on) -> hideButton(p, on, COMMENT));
        toggle(Settings.HIDE_SHARE_BUTTON, (p, on) -> hideButton(p, on, SHARE));
        toggle(Settings.HIDE_SAVE_BUTTON, (p, on) -> hideButton(p, on, SAVE));
        toggle(Settings.FOOTER_BUTTONS_RIGHT, Sketches::footerButtonsRight);
        toggle(Settings.QUICK_TAGS, Sketches::quickTags);
        toggle(Settings.QUICK_TAGS_ASKER, Sketches::tagTheAsker);
        // Interface: the bottom bar.
        toggle(Settings.HIDE_TUMBLR_TV, (p, on) -> hideTab(p, on, TV));
        toggle(Settings.HIDE_COMMUNITIES_TAB, (p, on) -> hideTab(p, on, COMMUNITIES));
        toggle(Settings.HIDE_EXPLORE_TAB, (p, on) -> hideTab(p, on, EXPLORE));
        toggle(Settings.HIDE_NOTIFICATIONS_TAB, (p, on) -> hideTab(p, on, NOTIFICATIONS));
        toggle(Settings.REORDER_TABS, Sketches::reorderTabs);
        toggle(Settings.START_TAB, Sketches::startTab);
        toggle(Settings.HIDE_DASHBOARD_COUNT, (p, on) -> hideCount(p, on, HOME));
        toggle(Settings.HIDE_COMMUNITIES_COUNT, (p, on) -> hideCount(p, on, COMMUNITIES));
        toggle(Settings.HIDE_NOTIFICATIONS_COUNT, (p, on) -> hideCount(p, on, NOTIFICATIONS));
        // Interface: the dashboard's header and the screens round it.
        toggle(Settings.HIDE_SIDE_MENU, Sketches::hideSideMenu);
        toggle(Settings.HIDE_FOR_YOU_TAB, Sketches::hideForYouTab);
        toggle(Settings.HIDE_DASHBOARD_TAB_ROW, Sketches::hideDashboardTabRow);
        toggle(Settings.HIDE_AD_FREE_BANNER, Sketches::hideAdFreeBanner);
        toggle(Settings.HIDE_TUMBLRMART, Sketches::hideDiamond);
        toggle(Settings.FIT_FULL_SCREEN_VIDEOS, Sketches::fitFullScreenVideos);
        toggle(Settings.HIDE_MORE_POSTS_LIKE_THIS, Sketches::hideMorePostsLikeThis);
        toggle(Settings.LINE_BETWEEN_POSTS, Sketches::lineBetweenPosts);
        // Feed: the switches that leave the posts where they are.
        toggle(Settings.DIM_SEEN_POSTS, Sketches::dimSeenPosts);
        toggle(Settings.SHOW_FILTERED_POST_TAGS, Sketches::filteredPostTags);
        toggle(Settings.MARK_REBLOGGED_POSTS, Sketches::markRebloggedPosts);
        toggle(Settings.PAUSE_ANIMATED_AVATARS, Sketches::pauseAnimatedAvatars);
        toggle(Settings.SQUARE_AVATARS, Sketches::squareAvatars);
        toggle(Settings.HIDE_NAME_BADGES, Sketches::hideNameBadges);
        // Interface: text and colors.
        toggle(Settings.TEXT_SIZE, Sketches::biggerText);
        BY_KEY.put(HushTumblrPreferenceFragment.TEXT_SIZE_ROW, new Sketch(Sketches::textSizeRange,
                () -> HushTumblrPreferenceFragment.textSizeShown(TextSettings.TEXT_SIZES.get(0)),
                () -> HushTumblrPreferenceFragment.textSizeShown(
                        TextSettings.TEXT_SIZES.get(TextSettings.TEXT_SIZES.size() - 1))));
        toggle(Settings.FIX_HARD_TO_READ_TEXT, Sketches::fixHardToReadText);
        toggle(Settings.PLAIN_POST_TEXT, Sketches::plainPostText);
        toggle(Settings.FILL_READER_NAME, Sketches::fillReaderName);
        toggle(Settings.DARK_SEARCH_BAR, Sketches::darkSearchBar);
        toggle(Settings.HIDE_SEARCH_BAR_LABEL, Sketches::hideSearchBarLabel);
        toggle(Settings.DARK_BLOG_FOLLOW_BUTTON, Sketches::darkFollowButton);
        toggle(Settings.DARK_BACKGROUND, Sketches::darkBackground);
        toggle(Settings.DARK_BACKGROUND_WALLPAPER, Sketches::wallpaperBackground);
        toggle(Settings.HIDE_BLOG_HEADER_IMAGES, Sketches::hideBlogHeaderImages);
    }

    private Sketches() {
    }

    private static void toggle(BooleanSetting setting, Drawer drawer) {
        BY_KEY.put(setting.key, new Sketch(drawer, null, null));
    }

    /** [key]'s sketch, or null for a row without one. */
    @Nullable
    static Sketch of(@Nullable String key) {
        return key == null ? null : BY_KEY.get(key);
    }

    /** Every key with a sketch, in the table's order. */
    static Set<String> keys() {
        return Collections.unmodifiableSet(BY_KEY.keySet());
    }

    // The dashboard.

    /** The status bar and the dashboard's header, [post] first in the feed with more after it, and the bars. */
    static void dashboardWith(Phone p, Post post) {
        p.statusBar();
        float top = p.header(STATUS, 0, 0);
        float end = p.draw(post, top + 2);
        p.feed(end + 4, TABS_TOP);
        p.tabBar(ALL_TABS, -1, 0, -1, 0);
        p.navigationBar();
    }

    /** The mutual marker after a blog's name. */
    private static void mutualMarkers(Phone p, boolean on) {
        Post post = p.post();
        post.mutual = on ? p.accent : 0;
        dashboardWith(p, post);
    }

    /** The post's time under the blog's name. */
    private static void postTimestamps(Phone p, boolean on) {
        Post post = p.post();
        post.timestamp = on ? p.accent : 0;
        dashboardWith(p, post);
    }

    /** The author's image description under the image. */
    private static void imageDescriptions(Phone p, boolean on) {
        Post post = p.post();
        post.image = 38;
        post.description = on ? p.accent : 0;
        dashboardWith(p, post);
    }

    /** A picture as coarse squares, then a smooth one in the accent. */
    private static void sharperImages(Phone p, boolean on) {
        Post post = p.post();
        post.image = 44;
        dashboardWith(p, post);
        scene(p, STATUS + Phone.HEADER + 2 + 13, 44, !on, on ? p.accent : p.line);
    }

    /**
     * A landscape in the image from [top], [tall] units high: a sun and a hill, as blocky squares
     * when [coarse], else smooth, in [color].
     */
    private static void scene(Phone p, float top, float tall, boolean coarse, int color) {
        if (coarse) {
            float cell = 7;
            for (float x = 0; x < WIDTH; x += cell) {
                float hill = top + tall - (x < WIDTH / 2 ? x : WIDTH - x) * 0.55f;
                for (float y = top + tall - cell; y >= hill - cell / 2; y -= cell) {
                    p.rect(x, y, x + cell - 0.6f, y + cell - 0.6f, 0, color);
                }
            }
            p.rect(56, top + 6, 63, top + 13, 0, color);
            return;
        }
        p.shape(color, 0, top + tall, WIDTH / 2, top + tall - WIDTH / 2 * 0.55f, WIDTH, top + tall);
        p.circle(60, top + 10, 4, color);
    }

    /** A long post running down the screen, then cut short by a Read more band. */
    private static void collapseLongPosts(Phone p, boolean on) {
        longPost(p, on ? 6 : 26, on);
    }

    /** The collapsed post's length: about five lines, then about two screens, which runs past the screen. */
    private static void collapsedLength(Phone p, boolean on) {
        longPost(p, on ? 40 : 5, !on);
    }

    /** A text post with [lines] lines, ending in a Read more band when [cut], with the next post after it. */
    private static void longPost(Phone p, int lines, boolean cut) {
        p.statusBar();
        float top = p.header(STATUS, 0, 0) + 2;
        Post post = p.post();
        post.image = 0;
        post.lines = lines;
        post.tags = 0;
        if (cut) {
            post.notes = 0;
            post.share = post.comment = post.reblog = post.like = 0;
        }
        float end = p.draw(post, top);
        if (cut) {
            float band = end - 6;
            p.rect(0, band, WIDTH, band + 9, 0, p.soft);
            p.text(WIDTH / 2 - 10, band + 4.5f, 20, p.accent);
            p.feed(band + 13, TABS_TOP);
        }
        p.tabBar(ALL_TABS, -1, 0, -1, 0);
        p.navigationBar();
    }

    /** A post cut at Keep reading, then the whole text in the accent. */
    private static void unfoldLongText(Phone p, boolean on) {
        p.statusBar();
        float top = p.header(STATUS, 0, 0) + 2;
        Post post = p.post();
        post.image = 0;
        post.tags = 0;
        post.lines = on ? 14 : 4;
        post.text = on ? p.accent : p.line;
        float end = p.draw(post, top);
        if (!on) {
            // The Keep reading button under the cut text.
            p.outline(WIDTH / 2 - 14, end, WIDTH / 2 + 14, end + 7, 3.5f, 0.8f, p.line);
            p.text(WIDTH / 2 - 9, end + 3.5f, 18, 1.8f, p.line);
            end += 9;
        }
        p.feed(end + 4, TABS_TOP);
        p.tabBar(ALL_TABS, -1, 0, -1, 0);
        p.navigationBar();
    }

    /** An image under a blur with a button to reveal it, then the image itself in the accent. */
    private static void revealMatureContent(Phone p, boolean on) {
        Post post = p.post();
        post.image = 44;
        dashboardWith(p, post);
        float top = STATUS + Phone.HEADER + 2 + 13;
        scene(p, top, 44, false, on ? p.accent : p.line);
        if (on) return;
        p.rect(0, top, WIDTH, top + 44, 0, Palette.blend(p.block, p.screen, 0.9f));
        p.veil(top, top + 44, p.line, 70);
        p.rect(WIDTH / 2 - 15, top + 18, WIDTH / 2 + 15, top + 26, 4, p.bar);
        p.text(WIDTH / 2 - 10, top + 22, 20, 1.8f, p.line);
    }

    private static void hideHashtags(Phone p, boolean on) {
        Post post = p.post();
        post.tags = on ? 0 : p.accent;
        dashboardWith(p, post);
    }

    private static void hideFollowButton(Phone p, boolean on) {
        Post post = p.post();
        post.follow = on ? 0 : p.accent;
        dashboardWith(p, post);
    }

    /**
     * A community post, its community's name under the blog's, with the Join button in the accent
     * at the header's end, then the header without it.
     */
    private static void hideJoinButtons(Phone p, boolean on) {
        Post post = p.post();
        post.follow = 0;
        post.timestamp = p.line;
        dashboardWith(p, post);
        if (on) return;
        float middle = STATUS + Phone.HEADER + 2 + 6;
        p.outline(50, middle - 3.5f, 66, middle + 3.5f, 3.5f, 0.8f, p.accent);
        p.text(54, middle, 8, 1.8f, p.accent);
    }

    private static void hideNoteCounts(Phone p, boolean on) {
        Post post = p.post();
        post.notes = on ? 0 : p.accent;
        dashboardWith(p, post);
    }

    /**
     * The footer as Tumblr draws it now, the comment, reblog and like buttons each in a third of the
     * row with its own count beside it in the accent, then one longer count beside the comment
     * button and none beside the other two.
     */
    private static void oneNotesCount(Phone p, boolean on) {
        Post post = p.post();
        post.notes = 0;
        post.save = 0;
        post.share = 0;
        post.comment = 0;
        post.reblog = 0;
        post.like = 0;
        p.statusBar();
        float top = p.header(STATUS, 0, 0);
        float end = p.draw(post, top + 2);
        float footer = end - 4;
        float[] buttons = {6, 28, 50};
        for (float button : buttons) {
            p.circle(button, footer, 1.9f, p.line);
            if (!on) p.text(button + 3.5f, footer, 5, 1.8f, p.accent);
        }
        if (on) p.text(buttons[0] + 3.5f, footer, 17, 1.8f, p.accent);
        p.circle(70, footer, 1.9f, p.line);
        p.circle(78, footer, 1.9f, p.line);
        p.feed(end + 4, TABS_TOP);
        p.tabBar(ALL_TABS, -1, 0, -1, 0);
        p.navigationBar();
    }

    /**
     * The footer as Tumblr draws it now, the comment, reblog and like buttons in the accent, each in
     * a third of the row, then the same three packed beside save and share at the row's end.
     */
    private static void footerButtonsRight(Phone p, boolean on) {
        Post post = p.post();
        post.notes = 0;
        post.save = 0;
        post.share = 0;
        post.comment = 0;
        post.reblog = 0;
        post.like = 0;
        p.statusBar();
        float top = p.header(STATUS, 0, 0);
        float end = p.draw(post, top + 2);
        float footer = end - 4;
        float[] buttons = on ? new float[] {46, 54, 62} : new float[] {6, 28, 50};
        for (float button : buttons) p.circle(button, footer, 1.9f, p.accent);
        p.circle(70, footer, 1.9f, p.line);
        p.circle(78, footer, 1.9f, p.line);
        p.feed(end + 4, TABS_TOP);
        p.tabBar(ALL_TABS, -1, 0, -1, 0);
        p.navigationBar();
    }

    /** One of the footer's buttons in the accent, then gone. */
    private static void hideButton(Phone p, boolean on, int button) {
        Post post = p.post();
        int shown = on ? 0 : p.accent;
        if (button == SAVE) post.save = shown;
        if (button == SHARE) post.share = shown;
        if (button == COMMENT) post.comment = shown;
        if (button == REBLOG) post.reblog = shown;
        if (button == LIKE) post.like = shown;
        dashboardWith(p, post);
    }

    // The bottom bar.

    /** The dashboard over its bottom bar, with [tab] in the accent, then the bar without it. */
    private static void hideTab(Phone p, boolean on, int tab) {
        p.dashboard();
        int[] shown = ALL_TABS;
        if (on) {
            shown = new int[ALL_TABS.length - 1];
            int at = 0;
            for (int each : ALL_TABS) if (each != tab) shown[at++] = each;
        }
        p.tabBar(shown, tab, p.accent, -1, 0);
    }

    /** The account tab at the end, as Tumblr has it, then moved up beside Home. */
    private static void reorderTabs(Phone p, boolean on) {
        p.dashboard();
        int[] order = on ? new int[]{HOME, ACCOUNT, EXPLORE, COMMUNITIES, TV, NOTIFICATIONS} : ALL_TABS;
        p.tabBar(order, ACCOUNT, p.accent, -1, 0);
    }

    /** The dashboard with its tab in the accent, then Explore with its own. */
    private static void startTab(Phone p, boolean on) {
        if (on) explore(p);
        else p.dashboard();
        p.tabBar(ALL_TABS, on ? EXPLORE : HOME, p.accent, -1, 0);
    }

    /** An unread count's badge on [tab] in the accent, then the tab without it. */
    private static void hideCount(Phone p, boolean on, int tab) {
        p.dashboard();
        p.tabBar(ALL_TABS, -1, 0, on ? -1 : tab, p.accent);
    }

    // The header and other screens.

    /** The new header's menu button, then the classic header without it. */
    private static void hideSideMenu(Phone p, boolean on) {
        p.dashboard();
        p.fill(STATUS, STATUS + Phone.HEADER, p.screen);
        p.header(STATUS, on ? 0 : p.accent, 0);
    }

    /** The header's For you tab beside Following in the accent, then the header with Following alone. */
    private static void hideForYouTab(Phone p, boolean on) {
        p.dashboard();
        p.fill(STATUS, STATUS + Phone.HEADER, p.screen);
        p.header(STATUS, 0, 0, on ? 0 : p.accent);
    }

    /**
     * The dashboard's top bar with Tumblr's logo, and under it the row of tabs in the accent (Following
     * underlined, then two more), then the top bar alone with the posts moved up into the row's place.
     */
    private static void hideDashboardTabRow(Phone p, boolean on) {
        p.statusBar();
        float top = STATUS;
        p.rect(5, top + 3, 11, top + Phone.HEADER - 3, 1.5f, p.line);
        top += Phone.HEADER;
        if (!on) {
            float middle = top + Phone.HEADER / 2f;
            p.text(5, middle - 0.5f, 16, p.accent);
            p.rect(5, middle + 3, 21, middle + 4, 0.5f, p.accent);
            p.text(26, middle - 0.5f, 13, p.accent);
            p.text(44, middle - 0.5f, 14, p.accent);
            top += Phone.HEADER;
        }
        p.feed(top + 2, TABS_TOP);
        p.tabBar(ALL_TABS, -1, 0, -1, 0);
        p.navigationBar();
    }

    /** The Ad-Free Browsing banner at the top of the dashboard, then the posts moved up into its place. */
    private static void hideAdFreeBanner(Phone p, boolean on) {
        p.statusBar();
        float top = p.header(STATUS, 0, 0) + 2;
        if (!on) {
            p.rect(4, top, WIDTH - 4, top + 16, 3, p.soft);
            p.text(9, top + 5.5f, 34, p.accent);
            p.text(9, top + 10.5f, 22, 1.8f, p.accent);
            p.rect(WIDTH - 22, top + 5, WIDTH - 9, top + 11, 3, p.accent);
            top += 20;
        }
        p.feed(top, TABS_TOP);
        p.tabBar(ALL_TABS, -1, 0, -1, 0);
        p.navigationBar();
    }

    /** The Premium diamond at the header's end, then the header without it. */
    private static void hideDiamond(Phone p, boolean on) {
        p.dashboard();
        p.fill(STATUS, STATUS + Phone.HEADER, p.screen);
        p.header(STATUS, 0, on ? 0 : p.accent);
    }

    /** A tall video open full screen with its sides cut off, then the whole video with room over and under it. */
    private static void fitFullScreenVideos(Phone p, boolean on) {
        p.fill(0, HEIGHT, p.screen);
        if (on) {
            p.rect(0, 12, WIDTH, HEIGHT - 12, 0, p.block);
            p.circle(10, HEIGHT / 2, 7, p.accent);
            p.circle(WIDTH - 10, HEIGHT / 2, 7, p.accent);
            p.circle(WIDTH / 2, HEIGHT / 2 - 14, 9, p.line);
            p.outline(0, 12, WIDTH, HEIGHT - 12, 0, 1.2f, p.accent);
        } else {
            p.rect(0, 0, WIDTH, HEIGHT, 0, p.block);
            p.circle(-2, HEIGHT / 2, 8, p.line);
            p.circle(WIDTH + 2, HEIGHT / 2, 8, p.line);
            p.circle(WIDTH / 2, HEIGHT / 2 - 16, 10, p.line);
        }
        p.statusBar();
        p.navigationBar();
    }

    /** An opened post with the More posts like this heading and grid under it, then the post alone. */
    private static void hideMorePostsLikeThis(Phone p, boolean on) {
        p.statusBar();
        p.text(4, STATUS + 6, 8, p.line);
        float end = p.draw(p.post(), STATUS + 14);
        if (!on) {
            p.text(4, end + 6, 40, p.accent);
            float tile = (WIDTH - 12) / 2f;
            for (float row = end + 12; row < TABS_TOP; row += tile + 4) {
                p.rect(4, row, 4 + tile, row + tile, 2, p.soft);
                p.rect(8 + tile, row, 8 + tile * 2, row + tile, 2, p.soft);
            }
        }
        p.tabBar(ALL_TABS, -1, 0, -1, 0);
        p.navigationBar();
    }

    /** Posts with only a gap between them, then with a thin line in each gap. */
    private static void lineBetweenPosts(Phone p, boolean on) {
        p.statusBar();
        float at = p.header(STATUS, 0, 0) + 2;
        while (at < TABS_TOP) {
            Post post = p.post();
            post.image = 18;
            post.lines = 1;
            float end = p.draw(post, at);
            if (on) p.rect(0, end + 1.4f, WIDTH, end + 2.6f, 0, p.accent);
            at = end + 4;
        }
        p.tabBar(ALL_TABS, -1, 0, -1, 0);
        p.navigationBar();
    }

    /** Three posts, then the first two dimmed, with the one that's new in the accent. */
    /** A reblog of a post you reblogged before, its reblog button plain, then lit in the accent. */
    private static void markRebloggedPosts(Phone p, boolean on) {
        Post post = p.post();
        if (on) post.reblog = p.accent;
        dashboardWith(p, post);
    }

    private static void dimSeenPosts(Phone p, boolean on) {
        p.statusBar();
        float top = p.header(STATUS, 0, 0) + 2, at = top, seen = top;
        for (int i = 0; at < TABS_TOP; i++) {
            Post post = p.post();
            post.image = 14;
            post.lines = 1;
            if (on && i == 2) post.avatar = post.name = p.accent;
            if (i == 2) seen = at - 2;
            at = p.draw(post, at) + 4;
        }
        if (on) p.rect(0, top, WIDTH, seen, 0, p.screen & 0x00FFFFFF | 0xA6000000);
        p.tabBar(ALL_TABS, -1, 0, -1, 0);
        p.navigationBar();
    }

    /**
     * The cover Tumblr puts over a filtered post: its line, the tag that matched and View post. Then
     * the post's tags under the matched one, in the accent, the cover grown to hold them.
     */
    private static void filteredPostTags(Phone p, boolean on) {
        p.statusBar();
        float top = p.header(STATUS, 0, 0) + 2, middle = WIDTH / 2f;
        float bottom = top + (on ? 58 : 46);
        p.rect(2, top, WIDTH - 2, bottom, 2, p.block);
        float at = top + 9;
        p.text(middle - 22, at, 44, p.line);
        at += 7;
        p.outline(middle - 12, at, middle + 12, at + 8, 4, 0.6f, p.line);
        p.text(middle - 7, at + 4, 14, p.line);
        at += 12;
        if (on) {
            p.text(middle - 26, at, 52, p.accent);
            p.text(middle - 17, at + 5, 34, p.accent);
            at += 12;
        }
        p.outline(middle - 11, at, middle + 11, at + 8, 4, 0.6f, p.line);
        p.feed(bottom + 4, TABS_TOP);
        p.tabBar(ALL_TABS, -1, 0, -1, 0);
        p.navigationBar();
    }

    /** A blog's avatar with the marks of a moving picture around it, then the same avatar still, in the accent. */
    private static void pauseAnimatedAvatars(Phone p, boolean on) {
        Post post = p.post();
        post.avatar = on ? p.accent : p.line;
        dashboardWith(p, post);
        if (on) return;
        float middle = STATUS + Phone.HEADER + 2 + 6;
        for (int i = 1; i <= 2; i++) {
            p.outline(4 - i * 1.4f, middle - 3.5f - i * 1.4f, 11 + i * 1.4f, middle + 3.5f + i * 1.4f, 2.4f, 0.6f, p.accent);
        }
    }

    /**
     * The posts' avatars as circles, the first in the accent, then the same avatars as the squares
     * with rounded corners older Tumblr versions drew.
     */
    private static void squareAvatars(Phone p, boolean on) {
        p.statusBar();
        float top = p.header(STATUS, 0, 0) + 2;
        for (int n = 0; top < TABS_TOP; n++) {
            Post post = p.post();
            int avatar = n == 0 ? p.accent : post.avatar;
            post.avatar = 0;
            float end = p.draw(post, top);
            float middle = top + 6;
            if (on) p.rect(4, middle - 3.5f, 11, middle + 3.5f, 1.6f, avatar);
            else p.circle(7.5f, middle, 3.5f, avatar);
            top = end + 4;
        }
        p.tabBar(ALL_TABS, -1, 0, -1, 0);
        p.navigationBar();
    }

    /** A badge after the blog's name in the post's header, in the accent, then the name alone in its place. */
    private static void hideNameBadges(Phone p, boolean on) {
        Post post = p.post();
        post.follow = 0;
        dashboardWith(p, post);
        if (on) return;
        float middle = STATUS + Phone.HEADER + 2 + 6;
        p.shape(p.accent, 37.5f, middle - 2.6f, 40.1f, middle, 37.5f, middle + 2.6f, 34.9f, middle);
    }

    /** The screen that tags a post: its tags and suggestions, then a row of whole sets in the accent between them. */
    private static void quickTags(Phone p, boolean on) {
        p.statusBar();
        float at = STATUS + 6;
        p.rect(4, at, 30, at + 6, 3, p.soft);
        p.rect(33, at, 52, at + 6, 3, p.soft);
        p.rect(55, at + 2, 74, at + 4, 1, p.line);
        at += 12;
        if (on) {
            p.rect(4, at, 28, at + 9, 4.5f, p.accent);
            p.rect(31, at, 50, at + 9, 4.5f, p.accent);
            p.rect(53, at, WIDTH - 4, at + 9, 4.5f, p.accent);
            at += 15;
        }
        for (int n = 0; at < TABS_TOP; n++, at += 11) p.rect(4, at, n % 2 == 0 ? 46 : 34, at + 3, 1.5f, p.line);
        p.navigationBar();
    }

    /** The same screen answering an ask: the row of sets, then the asker's name first in it, in the accent. */
    private static void tagTheAsker(Phone p, boolean on) {
        p.statusBar();
        float at = STATUS + 6;
        p.rect(4, at, 30, at + 6, 3, p.soft);
        p.rect(33, at + 2, 52, at + 4, 1, p.line);
        at += 12;
        float x = 4;
        if (on) {
            p.rect(x, at, x + 26, at + 9, 4.5f, p.accent);
            x += 29;
        }
        p.rect(x, at, x + 20, at + 9, 4.5f, p.block);
        p.rect(x + 23, at, Math.min(x + 43, WIDTH - 4), at + 9, 4.5f, p.block);
        at += 15;
        for (int n = 0; at < TABS_TOP; n++, at += 11) p.rect(4, at, n % 2 == 0 ? 46 : 34, at + 3, 1.5f, p.line);
        p.navigationBar();
    }

    // Text and colors.

    /** Tumblr's text size, then bigger text in the accent. */
    private static void biggerText(Phone p, boolean on) {
        textPost(p, on ? 3.4f : 2.2f, on ? 6 : 4, on ? p.accent : p.line);
    }

    /** The smallest size the row offers, then the largest, both in the accent. */
    private static void textSizeRange(Phone p, boolean on) {
        textPost(p, on ? 3.8f : 1.8f, on ? 6.6f : 3.4f, p.accent);
    }

    /** The dashboard with text posts in lines [thick] tall, [gap] apart, in [color]. */
    private static void textPost(Phone p, float thick, float gap, int color) {
        p.statusBar();
        float at = p.header(STATUS, 0, 0) + 2;
        while (at < TABS_TOP) {
            Post post = p.post();
            post.image = 0;
            post.tags = 0;
            post.lines = 4;
            post.lineThick = thick;
            post.lineGap = gap;
            post.text = color;
            post.name = color;
            at = p.draw(post, at) + 4;
        }
        p.tabBar(ALL_TABS, -1, 0, -1, 0);
        p.navigationBar();
    }

    /** Text posts in fonts and colors their authors picked, in the accent, then all in the app's own. */
    private static void plainPostText(Phone p, boolean on) {
        if (on) {
            textPost(p, 2.2f, 4, p.line);
            return;
        }
        p.statusBar();
        float at = p.header(STATUS, 0, 0) + 2;
        for (int n = 0; at < TABS_TOP; n++) {
            Post post = p.post();
            post.image = 0;
            post.tags = 0;
            post.lines = 4;
            post.lineThick = n % 2 == 0 ? 3.4f : 1.2f;
            post.text = n % 2 == 0 ? p.accent : p.soft;
            at = p.draw(post, at) + 4;
        }
        p.tabBar(ALL_TABS, -1, 0, -1, 0);
        p.navigationBar();
    }

    /** A fic's lines with a short Y/N in some of them, then the longer name there, in the accent. */
    private static void fillReaderName(Phone p, boolean on) {
        p.statusBar();
        float at = p.header(STATUS, 0, 0) + 6;
        for (int n = 0; at < TABS_TOP - 4; n++, at += 7) {
            if (n % 3 != 1) {
                p.rect(4, at, n % 3 == 0 ? WIDTH - 4 : WIDTH - 14, at + 2.2f, 1.1f, p.line);
                continue;
            }
            float word = on ? 14 : 7;
            p.rect(4, at, 16, at + 2.2f, 1.1f, p.line);
            p.rect(18, at, 18 + word, at + 2.2f, 1.1f, on ? p.accent : p.soft);
            p.rect(20 + word, at, WIDTH - 4, at + 2.2f, 1.1f, p.line);
        }
        p.tabBar(ALL_TABS, -1, 0, -1, 0);
        p.navigationBar();
    }

    /** A blog's search box over its bright header with words that wash out, then shaded with the words in the accent. */
    private static void fixHardToReadText(Phone p, boolean on) {
        p.statusBar();
        p.rect(0, STATUS, WIDTH, 52, 0, p.light);
        int washed = Palette.blend(p.light, p.line, 0.75f);
        p.searchBox(STATUS + 4, on ? p.screen : Palette.blend(p.light, p.block, 0.9f), on ? p.accent : washed,
                on ? p.accent : washed);
        blogTop(p, p.bar, p.line);
        p.feed(78, TABS_TOP);
        p.tabBar(ALL_TABS, -1, 0, -1, 0);
        p.navigationBar();
    }

    /** A blog's avatar, its name and its Follow button under the header, the button in [button] with words in [words]. */
    private static void blogTop(Phone p, int button, int words) {
        blogTop(p, 0, button, words);
    }

    /** The same, moved [shift] units down the screen (up when it's less than 0). */
    private static void blogTop(Phone p, float shift, int button, int words) {
        p.rect(WIDTH / 2 - 8, 42 + shift, WIDTH / 2 + 8, 58 + shift, 3, p.block);
        p.text(WIDTH / 2 - 14, 63 + shift, 28, p.line);
        p.rect(WIDTH / 2 - 12, 67 + shift, WIDTH / 2 + 12, 74 + shift, 3.5f, button);
        p.text(WIDTH / 2 - 7, 70.5f + shift, 14, 1.8f, words);
    }

    /**
     * A blog's page with its header picture across the top in the accent, then without it: the
     * avatar, name and Follow button move up and the posts follow them.
     */
    private static void hideBlogHeaderImages(Phone p, boolean on) {
        p.statusBar();
        float shift = 0;
        if (on) {
            shift = STATUS + 4 - 42;
        } else {
            p.rect(0, STATUS, WIDTH, 50, 0, p.soft);
            scene(p, STATUS, 50 - STATUS, false, p.accent);
        }
        blogTop(p, shift, p.bar, p.line);
        p.feed(80 + shift, TABS_TOP);
        p.tabBar(ALL_TABS, -1, 0, -1, 0);
        p.navigationBar();
    }

    /** Explore's white search bar, then a dark one. */
    private static void darkSearchBar(Phone p, boolean on) {
        explore(p);
        if (on) {
            p.searchBox(STATUS + 3, p.bar, p.accent, p.accent);
            p.outline(4, STATUS + 3, WIDTH - 4, STATUS + 11, 4, 0.8f, p.accent);
        } else {
            p.searchBox(STATUS + 3, p.light, p.block, p.block);
        }
    }

    /** Explore's search bar with its Search Tumblr words, then with the magnifier alone. */
    private static void hideSearchBarLabel(Phone p, boolean on) {
        explore(p);
        p.searchBox(STATUS + 3, p.bar, p.line, on ? 0 : p.accent);
    }

    /** Explore under its search bar: a grid of posts, two across, and the bars. */
    private static void explore(Phone p) {
        p.statusBar();
        float tile = (WIDTH - 10) / 2f;
        for (float row = STATUS + 15; row < TABS_TOP; row += tile * 1.2f + 3) {
            p.rect(4, row, 4 + tile, row + tile * 1.2f, 2, p.block);
            p.rect(6 + tile, row, 6 + tile * 2, row + tile * 1.2f, 2, p.block);
        }
        p.tabBar(ALL_TABS, -1, 0, -1, 0);
        p.navigationBar();
    }

    /** A blog's white Follow button, then a dark one. */
    private static void darkFollowButton(Phone p, boolean on) {
        p.statusBar();
        p.rect(0, STATUS, WIDTH, 50, 0, p.bar);
        blogTop(p, on ? p.screen : p.light, on ? p.accent : p.block);
        if (on) p.outline(WIDTH / 2 - 12, 67, WIDTH / 2 + 12, 74, 3.5f, 0.8f, p.accent);
        p.feed(80, TABS_TOP);
        p.tabBar(ALL_TABS, -1, 0, -1, 0);
        p.navigationBar();
    }

    /** The dashboard on Tumblr's dark blue, then on black. */
    private static void darkBackground(Phone p, boolean on) {
        if (!on) p.fill(0, HEIGHT, Palette.blend(p.accent, p.screen, 0.2f));
        p.dashboard();
        if (!on) {
            // The bars take the page's color too.
            p.fill(TABS_TOP, HEIGHT, Palette.blend(p.accent, p.screen, 0.2f));
            p.tabBar(ALL_TABS, -1, 0, -1, 0);
            p.navigationBar();
        }
    }

    /** The dashboard on the dark color picked when patching, then on one taken from the wallpaper. */
    private static void wallpaperBackground(Phone p, boolean on) {
        if (on) p.fill(0, HEIGHT, p.soft);
        p.dashboard();
        if (on) p.circle(WIDTH - 10, STATUS + Phone.HEADER + 8, 4, p.accent);
    }
}
