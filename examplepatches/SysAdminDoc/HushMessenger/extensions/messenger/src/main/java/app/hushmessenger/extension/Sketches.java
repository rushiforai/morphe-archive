package app.hushmessenger.extension;

import android.content.Context;
import android.util.Log;
import android.view.View;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * Which rows' help sheets show a picture, and a short method drawing each one (HushGram's Sketches and SettingPictures).
 * A sketch draws one phone screen, Off or On, with what the setting changes in the accent. Only settings that change
 * how Messenger looks get one: a size, a shape, a color, a place, or a piece of the screen that goes where the gap it
 * leaves isn't obvious. Hiding a card or a menu row whose place is plain, and anything that's a behavior (a sound, a
 * speed, a network call, a menu action), gets none.
 */
final class Sketches {
    /** Draws one screen of the pair. */
    interface Sketch {
        void draw(PicturePair.Phone phone, boolean on);
    }

    /** The picture's tag in the help sheet, for the tests. */
    static final String TAG = "help_picture";
    private static final Map<String, Sketch> SKETCHES = new LinkedHashMap<>();
    /** The keys whose sketch has failed, each reported once. */
    private static final Set<String> FAILED = ConcurrentHashMap.newKeySet();
    /** Messenger's own blue, and its grey and white in light mode, for the pictures of the looks that replace them. */
    private static final int MESSENGER_BLUE = 0xff0866ff, LIGHT_GRAY = 0xffe4e6eb, WHITE = 0xffffffff;

    static {
        // Look.
        SKETCHES.put("material_you", Sketches::materialYou);
        SKETCHES.put(Settings.AVATAR_SHAPE, (p, on) -> home(p, h -> { h.square = on; h.avatarColor = on ? p.palette.accent : p.palette.block; }));
        SKETCHES.put(Settings.AVATAR_ROUNDED, (p, on) -> home(p, h -> { h.square = true; h.round = on ? 2.5f : 0; h.avatarColor = on ? p.palette.accent : p.palette.block; }));
        SKETCHES.put("thin_story_rings", (p, on) -> home(p, h -> { h.ring = on ? 0.8f : 2.2f; h.ringColor = p.palette.accent; }));
        SKETCHES.put("story_row_size", (p, on) -> home(p, h -> { h.storyRadius = on ? 5.5f : 8; h.ringColor = p.palette.accent; }));
        SKETCHES.put("home_header", (p, on) -> home(p, h -> { h.wordmark = on ? p.palette.accent : p.palette.line; h.wordmarkWide = on ? 34 : 24; }));
        SKETCHES.put(HomeHeader.CENTER, (p, on) -> home(p, h -> { h.wordmark = on ? p.palette.accent : p.palette.line; h.centered = on; }));
        SKETCHES.put("hide_new_message", (p, on) -> home(p, h -> { h.button = !on; h.buttonColor = p.palette.accent; }));
        SKETCHES.put("custom_font", Sketches::customFont);
        SKETCHES.put("use_system_emoji", Sketches::systemEmoji);
        SKETCHES.put(MenuBlur.KEY, Sketches::menuBlur);
        SKETCHES.put(FloatingMenu.KEY, Sketches::floatingMenu);
        SKETCHES.put("invisible_buttons", Sketches::invisibleButtons);
        SKETCHES.put("ios_bars", Sketches::translucentBars);
        SKETCHES.put("landscape", Sketches::landscape);
        // Tab bar.
        SKETCHES.put("tab_people", (p, on) -> tabsGoing(p, on, 1, 4));
        SKETCHES.put("tab_notifications", (p, on) -> tabsGoing(p, on, 3, 4));
        SKETCHES.put("tab_stories", (p, on) -> tabsGoing(p, on, 2, 4));
        SKETCHES.put("tab_instants", (p, on) -> tabsGoing(p, on, 2, 5));
        SKETCHES.put("tab_people_show", (p, on) -> tabsComing(p, on, 1, 3));
        SKETCHES.put("tab_instants_show", (p, on) -> tabsComing(p, on, 2, 4));
        SKETCHES.put("tab_settings_show", (p, on) -> tabsComing(p, on, 4, 4));
        SKETCHES.put("tab_menu_show", (p, on) -> tabsComing(p, on, 3, 3));
        SKETCHES.put("instants_button", Sketches::instantsButton);
        SKETCHES.put(Settings.TAB_BADGES, Sketches::tabBadges);
        SKETCHES.put("hide_tab_labels", (p, on) -> home(p, h -> { h.labels = !on; h.labelColor = p.palette.accent; }));
        SKETCHES.put("tab_icons", Sketches::tabIcons);
        SKETCHES.put("tab_bar_scroll_away", Sketches::tabBarScrollAway);
        SKETCHES.put("floating_tab_bar", Sketches::floatingTabBar);
        SKETCHES.put("see_through_tab_bar", Sketches::seeThroughTabBar);
        // The chat list.
        SKETCHES.put("stories", (p, on) -> home(p, h -> { h.stories = !on; h.ringColor = p.palette.accent; }));
        SKETCHES.put("story_create_tile", (p, on) -> home(p, h -> { h.create = !on; h.createColor = p.palette.accent; }));
        SKETCHES.put("subtabs", (p, on) -> home(p, h -> { h.subtabs = !on; h.subtabColor = p.palette.accent; }));
        SKETCHES.put("inbox_search_bar", Sketches::searchBar);
        SKETCHES.put(Settings.SHOW_SEARCH_TAB, Sketches::searchTab);
        SKETCHES.put("inbox_typing", Sketches::inboxTyping);
        SKETCHES.put("reels_badge", Sketches::reelsBadge);
        // Chats and their menus.
        SKETCHES.put("chat_preview", Sketches::chatPreview);
        SKETCHES.put("chat_preview_size", Sketches::chatPreviewSize);
        SKETCHES.put("pinned_bar", Sketches::pinnedBar);
        SKETCHES.put("chat_bar_plus", Sketches::chatBarPlus);
        SKETCHES.put("hide_call_buttons", (p, on) -> chat(p, !on, p.palette.accent));
        SKETCHES.put("mark_read_button", Sketches::markReadButton);
        SKETCHES.put(ChatJump.KEY, (p, on) -> chatJump(p, on, false));
        SKETCHES.put(ChatJump.PAGES, (p, on) -> chatJump(p, true, on));
        SKETCHES.put("blocked_list_pictures", Sketches::blockedList);
        SKETCHES.put("media_caption", Sketches::mediaCaption);
        SKETCHES.put("recent_media", Sketches::recentMedia);
        SKETCHES.put("call_captions", Sketches::callCaptions);
        SKETCHES.put("emoji_drawer", Sketches::emojiDrawer);
        SKETCHES.put("bubbles", Sketches::chatHeads);
        // The App group's Appearance page.
        SKETCHES.put(SettingsTheme.LIGHT, Sketches::lightSettings);
        SKETCHES.put("material_you_black", Sketches::pureBlack);
        SKETCHES.put(MaterialYouTheme.LIGHT_KEY, (p, on) -> lightChat(p, on ? p.palette.accent : MESSENGER_BLUE, LIGHT_GRAY));
        SKETCHES.put(MaterialYouTheme.LIGHT_GRAYS_KEY, (p, on) -> lightChat(p, p.palette.accent,
            on ? PicturePair.Palette.blend(p.palette.accent, LIGHT_GRAY, 0.3f) : LIGHT_GRAY));
    }

    private Sketches() {}

    /** [key]'s sketch, or null when its row has no picture. */
    static Sketch of(String key) { return key == null ? null : SKETCHES.get(key); }

    static boolean has(String key) { return of(key) != null; }

    /** Every key with a picture, in the order above. For the tests. */
    static Map<String, Sketch> all() { return Collections.unmodifiableMap(SKETCHES); }

    /** The picture of what [key]'s row titled [title] changes, or null when it has none or can't be built. Never throws. */
    static View view(Context context, SettingsUi ui, SettingsText text, String key, String title) {
        Sketch sketch = of(key);
        if (sketch == null) return null;
        try {
            PicturePair pair = new PicturePair(context, ui, sketch, text.get("picture_off"), text.get("picture_on"),
                text.get("picture_said", title), failure -> failed(key, failure));
            pair.setTag(TAG);
            pair.setLayoutDirection(text.layoutDirection());
            return pair;
        } catch (Throwable failure) {
            failed(key, failure);
            return null;
        }
    }

    private static void failed(String key, Throwable failure) {
        if (FAILED.add(key)) Log.w("HushMessenger", "Help sheet: no picture for " + key + ", its sketch failed", failure);
    }

    /** Lets each sketch report its failure again. For the tests. */
    static void forgetFailures() { FAILED.clear(); }

    /** The chat list's parts, with what a sketch changes set by it. */
    static final class Home {
        boolean button = true, centered, subtabs, stories = true, create = true, square, labels = true, tabBar = true;
        float round, storyRadius = 8, ring = 1.6f, wordmarkWide = 24;
        int wordmark, buttonColor, createColor, ringColor, avatarColor, subtabColor, labelColor, tabs = 4;

        Home(PicturePair.Palette palette) {
            wordmark = palette.line;
            buttonColor = palette.block;
            createColor = palette.block;
            ringColor = palette.line;
            avatarColor = palette.block;
            subtabColor = palette.block;
            labelColor = palette.block;
        }
    }

    /** Messenger's chat list: header, search, the inbox tabs, stories, chats and the tab bar. */
    static void home(PicturePair.Phone p, Consumer<Home> changes) {
        Home h = new Home(p.palette);
        changes.accept(h);
        if (h.centered) {
            p.circle(9, 16, 4, p.palette.block);
            p.text(42 - h.wordmarkWide / 2, 16, h.wordmarkWide, h.wordmark);
            if (h.button) p.circle(76, 16, 4, h.buttonColor);
        } else {
            p.circle(9, 16, 4, p.palette.block);
            p.text(17, 16, h.wordmarkWide, h.wordmark);
            if (h.button) p.circle(76, 16, 4, h.buttonColor);
        }
        p.search(25, p.palette.bar);
        float next = 38;
        if (h.subtabs) {
            for (int i = 0; i < 3; i++) p.rect(5 + i * 19, 37, 21 + i * 19, 43, 3, h.subtabColor);
            next = 47;
        }
        if (h.stories) {
            p.stories(next + h.storyRadius, h.storyRadius, h.ring, h.ringColor, h.create, h.createColor);
            next += h.storyRadius * 2 + 6;
        }
        float bottom = h.tabBar ? PicturePair.Phone.TAB_BAR : PicturePair.Phone.HEIGHT - PicturePair.Phone.NAVIGATION;
        p.chats(next, bottom, h.square, h.round, h.avatarColor);
        if (h.tabBar) {
            p.rect(0, PicturePair.Phone.TAB_BAR, PicturePair.Phone.WIDTH, PicturePair.Phone.HEIGHT - PicturePair.Phone.NAVIGATION + 2, 0,
                p.palette.bar);
            float step = PicturePair.Phone.WIDTH / h.tabs;
            for (int i = 0; i < h.tabs; i++) {
                float center = step * i + step / 2;
                float middle = h.labels ? 151 : 153;
                p.rect(center - 3, middle - 3, center + 3, middle + 3, 1.5f, i == 0 ? p.palette.line : p.palette.block);
                if (h.labels) p.text(center - 4, 157, 8, h.labelColor);
            }
        }
    }

    /** A tab bar losing the tab at [index] when on, out of [count] with it. */
    private static void tabsGoing(PicturePair.Phone p, boolean on, int index, int count) {
        home(p, h -> h.tabBar = false);
        float top = PicturePair.Phone.TAB_BAR;
        p.rect(0, top, PicturePair.Phone.WIDTH, PicturePair.Phone.HEIGHT - PicturePair.Phone.NAVIGATION + 2, 0, p.palette.bar);
        if (on) p.tabs(top, count - 1, -1, 0, true);
        else p.tabs(top, count, index, p.palette.accent, true);
    }

    /** A tab bar gaining a tab at [index] when on, out of [count] without it. */
    private static void tabsComing(PicturePair.Phone p, boolean on, int index, int count) {
        home(p, h -> h.tabBar = false);
        float top = PicturePair.Phone.TAB_BAR;
        p.rect(0, top, PicturePair.Phone.WIDTH, PicturePair.Phone.HEIGHT - PicturePair.Phone.NAVIGATION + 2, 0, p.palette.bar);
        if (on) p.tabs(top, count + 1, index, p.palette.accent, true);
        else p.tabs(top, count, -1, 0, true);
    }

    /** An open chat: its top bar, the bubbles and the message box. */
    private static void chat(PicturePair.Phone p, boolean calls, int callColor) {
        p.chatTop(calls, callColor);
        p.bubbles(28, 140, p.palette.line);
        p.composer(3, p.palette.block);
    }

    private static void materialYou(PicturePair.Phone p, boolean on) {
        // The wallpaper's color washes the screen and fills your bubbles.
        if (on) p.wash(0, PicturePair.Phone.HEIGHT, p.palette.accent, 0x26);
        p.chatTop(true, on ? p.palette.accent : p.palette.line);
        p.bubbles(28, 140, on ? p.palette.accent : p.palette.line);
        p.composer(3, on ? p.palette.accent : p.palette.line);
    }

    private static void customFont(PicturePair.Phone p, boolean on) {
        p.chatTop(false, 0);
        // Your font's letters as taller, rounder lines in the bubbles.
        for (int i = 0; i < 4; i++) {
            float top = 30 + i * 26;
            boolean mine = i % 2 == 1;
            float left = mine ? 30 : 6;
            p.rect(left, top, left + 48, top + 20, 6, mine ? p.palette.line : p.palette.block);
            int words = on ? p.palette.accent : p.palette.screen;
            float thick = on ? 2.4f : 1.4f;
            for (int line = 0; line < 2; line++) {
                float middle = top + 7 + line * 6;
                p.rect(left + 5, middle - thick, left + (line == 0 ? 42 : 30), middle + thick, thick, words);
            }
        }
        p.composer(3, p.palette.block);
    }

    private static void systemEmoji(PicturePair.Phone p, boolean on) {
        p.chatTop(false, 0);
        p.bubbles(28, 80, p.palette.line);
        // A row of big emoji: Messenger's own round faces, or your phone's in its own shape and color.
        for (int i = 0; i < 3; i++) {
            float center = 46 + i * 14;
            if (on) p.rect(center - 5.5f, 95, center + 5.5f, 106, 3, p.palette.accent);
            else p.circle(center, 100.5f, 5.5f, p.palette.block);
            p.circle(center - 2, 99, 0.9f, p.palette.screen);
            p.circle(center + 2, 99, 0.9f, p.palette.screen);
            p.rect(center - 2.5f, 102.5f, center + 2.5f, 103.5f, 0.5f, p.palette.screen);
        }
        p.composer(3, p.palette.block);
    }

    private static void menuBlur(PicturePair.Phone p, boolean on) {
        chat(p, true, p.palette.block);
        // The pressed message and its menu, over a sharp chat or a frosted one.
        p.wash(0, PicturePair.Phone.HEIGHT, on ? p.palette.accent : p.palette.screen, on ? 0x55 : 0x40);
        if (on) p.wash(0, PicturePair.Phone.HEIGHT, p.palette.screen, 0x99);
        // The pressed message stands out sharp over the blur.
        p.rect(38, 64, 79, 73, 4.5f, on ? p.palette.accent : p.palette.line);
        p.rect(30, 78, 79, 118, 5, p.palette.bar);
        for (int i = 0; i < 4; i++) p.text(35, 85 + i * 9, 26, p.palette.line);
    }

    private static void floatingMenu(PicturePair.Phone p, boolean on) {
        chat(p, true, p.palette.block);
        p.wash(0, PicturePair.Phone.HEIGHT, p.palette.screen, 0x80);
        p.rect(38, 64, 79, 73, 4.5f, p.palette.line);
        // The message's menu as a sheet across the bottom, or a card right under the message.
        if (on) {
            p.rect(30, 77, 79, 113, 5, p.palette.accent);
            for (int i = 0; i < 4; i++) p.text(35, 83 + i * 8, 26, p.palette.screen);
        } else {
            p.rect(0, 116, PicturePair.Phone.WIDTH, PicturePair.Phone.HEIGHT, 7, p.palette.bar);
            for (int i = 0; i < 4; i++) p.text(8, 126 + i * 8, 40, p.palette.line);
        }
    }

    private static void invisibleButtons(PicturePair.Phone p, boolean on) {
        p.chatTop(false, 0);
        p.bubbles(28, 140, p.palette.line);
        // The picked buttons stay where they are, only see-through.
        int buttons = on ? PicturePair.Palette.alpha(p.palette.accent, 0x40) : p.palette.accent;
        p.circle(64, 15, 3, buttons);
        p.circle(74, 15, 3, buttons);
        float top = PicturePair.Phone.HEIGHT - PicturePair.Phone.NAVIGATION - 13;
        p.rect(0, top - 2, PicturePair.Phone.WIDTH, PicturePair.Phone.HEIGHT - PicturePair.Phone.NAVIGATION + 2, 0, p.palette.bar);
        for (int i = 0; i < 3; i++) p.circle(7 + i * 8, top + 5, 3, buttons);
        p.rect(29, top + 1, 79, top + 9, 4, p.palette.block);
        if (on) for (int i = 0; i < 3; i++) p.ring(7 + i * 8, top + 5, 3, 0.4f, p.palette.accent);
    }

    private static void translucentBars(PicturePair.Phone p, boolean on) {
        // The messages run on under the top bar and the message box, and show through them.
        p.bubbles(on ? 10 : 28, on ? 158 : 140, p.palette.line);
        int bar = on ? PicturePair.Palette.alpha(p.palette.accent, 0x59) : p.palette.bar;
        p.rect(0, PicturePair.Phone.STATUS, PicturePair.Phone.WIDTH, 22, 0, bar);
        p.circle(15, 15, 4, p.palette.block);
        p.text(22, 15, 22, p.palette.line);
        float top = PicturePair.Phone.HEIGHT - PicturePair.Phone.NAVIGATION - 13;
        p.rect(0, top - 2, PicturePair.Phone.WIDTH, PicturePair.Phone.HEIGHT - PicturePair.Phone.NAVIGATION + 2, 0, bar);
        p.rect(29, top + 1, 79, top + 9, 4, p.palette.block);
        if (on) {
            // The see-through bars' edges.
            p.rect(0, 21, PicturePair.Phone.WIDTH, 22.5f, 0, p.palette.accent);
            p.rect(0, top - 2.5f, PicturePair.Phone.WIDTH, top - 1, 0, p.palette.accent);
        }
    }

    private static void landscape(PicturePair.Phone p, boolean on) {
        if (!on) {
            chat(p, true, p.palette.block);
            return;
        }
        // Turned sideways: the chat runs along the phone's length, with a wider message box.
        android.graphics.Canvas canvas = p.canvas;
        int saved = canvas.save();
        canvas.rotate(90, p.screen.centerX(), p.screen.centerY());
        float wide = p.screen.height(), tall = p.screen.width();
        android.graphics.RectF turned = new android.graphics.RectF(p.screen.centerX() - wide / 2, p.screen.centerY() - tall / 2,
            p.screen.centerX() + wide / 2, p.screen.centerY() + tall / 2);
        android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        paint.setColor(p.palette.bar);
        canvas.drawRect(turned.left, turned.top, turned.right, turned.top + tall * 0.16f, paint);
        for (int i = 0; i < 3; i++) {
            boolean mine = i % 2 == 1;
            float top = turned.top + tall * (0.24f + i * 0.17f);
            paint.setColor(mine ? p.palette.accent : p.palette.block);
            float left = mine ? turned.left + wide * 0.45f : turned.left + wide * 0.05f;
            canvas.drawRoundRect(left, top, left + wide * 0.5f, top + tall * 0.12f, tall * 0.06f, tall * 0.06f, paint);
        }
        paint.setColor(p.palette.accent);
        canvas.drawRoundRect(turned.left + wide * 0.05f, turned.bottom - tall * 0.16f, turned.right - wide * 0.05f,
            turned.bottom - tall * 0.05f, tall * 0.06f, tall * 0.06f, paint);
        canvas.restoreToCount(saved);
    }

    private static void instantsButton(PicturePair.Phone p, boolean on) {
        home(p, h -> {});
        // The + that slides in at the right edge of the chat list.
        if (!on) {
            p.rect(70, 100, 86, 114, 7, p.palette.accent);
            p.rect(75, 106.4f, 81, 107.6f, 0.5f, p.palette.screen);
            p.rect(77.4f, 104, 78.6f, 110, 0.5f, p.palette.screen);
        }
    }

    private static void tabBadges(PicturePair.Phone p, boolean on) {
        home(p, h -> {});
        if (on) return;
        // Red dots and counts on the tabs.
        float step = PicturePair.Phone.WIDTH / 4;
        for (int i = 1; i < 4; i++) p.circle(step * i + step / 2 + 4, 147.5f, 2.6f, p.palette.accent);
        p.circle(13, 12, 2.2f, p.palette.accent);
    }

    private static void tabIcons(PicturePair.Phone p, boolean on) {
        home(p, h -> h.labels = true);
        if (!on) return;
        // Plain outlined icons in place of Messenger's.
        float step = PicturePair.Phone.WIDTH / 4;
        p.rect(0, 146, PicturePair.Phone.WIDTH, 149 + 8, 0, p.palette.bar);
        for (int i = 0; i < 4; i++) p.outline(step * i + step / 2 - 3.2f, 147.8f, step * i + step / 2 + 3.2f, 154.2f, 1.5f, 1.5f, p.palette.accent);
    }

    private static void tabBarScrollAway(PicturePair.Phone p, boolean on) {
        home(p, h -> {
            h.tabBar = !on;
            if (!on) h.labelColor = p.palette.accent;
        });
        if (on) p.rect(30, 154, 54, 156, 1, PicturePair.Palette.alpha(p.palette.accent, 0x99));
    }

    private static void floatingTabBar(PicturePair.Phone p, boolean on) {
        home(p, h -> h.tabBar = !on);
        if (!on) return;
        // A pill over the chats, a little above the bottom.
        p.rect(8, 140, 76, 156, 8, p.palette.accent);
        float step = 60f / 4;
        for (int i = 0; i < 4; i++) p.rect(12 + step * i + step / 2 - 3, 145, 12 + step * i + step / 2 + 3, 151, 1.5f, p.palette.screen);
    }

    private static void seeThroughTabBar(PicturePair.Phone p, boolean on) {
        home(p, h -> h.tabBar = false);
        // The floating bar, solid, or with the chats showing through it.
        p.chats(138, 160, false, 0, p.palette.block);
        p.rect(8, 140, 76, 156, 8, on ? PicturePair.Palette.alpha(p.palette.accent, 0x4d) : p.palette.bar);
        if (on) p.outline(8, 140, 76, 156, 8, 1.2f, p.palette.accent);
        float step = 60f / 4;
        for (int i = 0; i < 4; i++) p.rect(12 + step * i + step / 2 - 3, 145, 12 + step * i + step / 2 + 3, 151, 1.5f,
            i == 0 ? (on ? p.palette.accent : p.palette.line) : p.palette.block);
    }

    private static void searchBar(PicturePair.Phone p, boolean on) {
        p.circle(9, 16, 4, p.palette.block);
        p.text(17, 16, 24, p.palette.line);
        // The search bar back under the header, where Messenger had put a search icon in the header.
        if (on) p.search(25, p.palette.accent);
        else p.ring(66, 16, 3, 1, p.palette.accent);
        p.circle(76, 16, 4, p.palette.block);
        float top = on ? 38 : 26;
        p.stories(top + 8, 8, 1.6f, p.palette.line, true, p.palette.block);
        p.chats(top + 22, PicturePair.Phone.TAB_BAR, false, 0, p.palette.block);
        p.tabBar(PicturePair.Phone.TAB_BAR, 4, -1, 0, true);
    }

    private static void searchTab(PicturePair.Phone p, boolean on) {
        p.circle(9, 16, 4, p.palette.block);
        p.text(17, 16, 24, p.palette.line);
        p.circle(76, 16, 4, p.palette.block);
        // The search bar under the header moves to a tab near the end of the bar at the bottom.
        if (!on) p.search(25, p.palette.line);
        float top = on ? 26 : 38;
        p.stories(top + 8, 8, 1.6f, p.palette.line, true, p.palette.block);
        p.chats(top + 22, PicturePair.Phone.TAB_BAR, false, 0, p.palette.block);
        if (on) p.tabBar(PicturePair.Phone.TAB_BAR, 5, 3, p.palette.accent, true);
        else p.tabBar(PicturePair.Phone.TAB_BAR, 4, -1, 0, true);
    }

    private static void inboxTyping(PicturePair.Phone p, boolean on) {
        home(p, h -> {});
        // Typing dots over the first chat's last message.
        p.rect(21, 66, 60, 72, 2, p.palette.screen);
        if (on) for (int i = 0; i < 3; i++) p.circle(23 + i * 4, 69, 1.4f, p.palette.accent);
        else p.text(21, 69, 26, p.palette.block);
    }

    private static void reelsBadge(PicturePair.Phone p, boolean on) {
        p.chatTop(false, 0);
        p.bubbles(28, 140, p.palette.line);
        // The Reels button in the top bar, with its count or without.
        p.rect(60, 12, 66, 18, 1.5f, p.palette.line);
        if (!on) p.circle(67, 11.5f, 2.4f, p.palette.accent);
        p.composer(3, p.palette.block);
    }

    private static void previewMenu(PicturePair.Phone p, float menuTop) {
        p.rect(14, menuTop, 70, menuTop + 30, 5, p.palette.bar);
        for (int i = 0; i < 3; i++) p.text(19, menuTop + 7 + i * 8, 30, p.palette.line);
    }

    private static void chatPreview(PicturePair.Phone p, boolean on) {
        home(p, h -> {});
        p.wash(0, PicturePair.Phone.HEIGHT, p.palette.screen, 0xb3);
        // Pressing a chat: its menu alone, or a peek at the chat above the menu.
        if (on) {
            p.rect(10, 34, 74, 96, 6, p.palette.accent);
            p.rect(14, 42, 44, 49, 3.5f, p.palette.screen);
            p.rect(40, 54, 70, 61, 3.5f, p.palette.screen);
            p.rect(14, 66, 50, 73, 3.5f, p.palette.screen);
            previewMenu(p, 100);
        } else {
            previewMenu(p, 70);
        }
    }

    private static void chatPreviewSize(PicturePair.Phone p, boolean on) {
        home(p, h -> {});
        p.wash(0, PicturePair.Phone.HEIGHT, p.palette.screen, 0xb3);
        float top = on ? 14 : 46;
        p.rect(10, top, 74, 96, 6, on ? p.palette.accent : p.palette.line);
        for (float row = top + 6; row + 7 <= 92; row += 12) {
            boolean mine = ((int) ((row - top) / 12)) % 2 == 1;
            p.rect(mine ? 40 : 14, row, mine ? 70 : 44, row + 7, 3.5f, p.palette.screen);
        }
        previewMenu(p, 100);
    }

    private static void pinnedBar(PicturePair.Phone p, boolean on) {
        p.chatTop(true, p.palette.block);
        // A bar under the chat's name with the newest pinned message.
        if (on) {
            p.rect(0, 22, PicturePair.Phone.WIDTH, 31, 0, p.palette.accent);
            p.text(6, 26.5f, 40, p.palette.screen);
        }
        p.bubbles(on ? 36 : 28, 140, p.palette.line);
        p.composer(3, p.palette.block);
    }

    private static void markReadButton(PicturePair.Phone p, boolean on) {
        p.chatTop(true, p.palette.block);
        // Messenger's Mark as read icon in the top bar, ahead of the call buttons.
        if (on) {
            p.circle(53, 15, 3.5f, p.palette.accent);
            p.circle(53, 15, 1.5f, p.palette.bar);
        }
        p.bubbles(28, 140, p.palette.line);
        p.composer(3, p.palette.block);
    }

    /** The arrow at a chat's bottom start that goes to its first message, with the page buttons over it when [pages]. */
    private static void chatJump(PicturePair.Phone p, boolean arrow, boolean pages) {
        p.chatTop(true, p.palette.block);
        p.bubbles(28, 102, p.palette.line);
        if (pages) {
            p.circle(10, 110, 4.5f, p.palette.accent);
            p.circle(10, 121, 4.5f, p.palette.accent);
        }
        if (arrow) {
            int color = pages ? p.palette.block : p.palette.accent;
            p.circle(10, 133, 5, color);
            p.rect(9.25f, 130, 10.75f, 136, 0.75f, p.palette.screen);
            p.rect(7.5f, 130, 12.5f, 131.5f, 0.75f, p.palette.screen);
        }
        p.composer(3, p.palette.block);
    }

    /** The Blocked list under Privacy and safety: a picture, a name and Unblock on each row. */
    private static void blockedList(PicturePair.Phone p, boolean on) {
        p.rect(0, PicturePair.Phone.STATUS, PicturePair.Phone.WIDTH, 22, 0, p.palette.bar);
        p.rect(4, 14, 8, 16, 1, p.palette.line);
        p.text(14, 15, 30, p.palette.line);
        for (float row = 30; row + 12 <= 150; row += 16) {
            // Off, each row shows the person's picture. On, the place stays and the picture goes.
            p.circle(11, row + 6, 6, on ? p.palette.accent : p.palette.line);
            if (on) p.circle(11, row + 6, 4.5f, p.palette.screen);
            p.text(21, row + 6, 30, p.palette.line);
            p.rect(60, row + 2, 79, row + 10, 4, p.palette.block);
        }
    }

    private static void chatBarPlus(PicturePair.Phone p, boolean on) {
        p.chatTop(true, p.palette.block);
        p.bubbles(28, 140, p.palette.line);
        // Only + next to the message box, which grows into the room the other buttons leave.
        if (on) {
            float top = PicturePair.Phone.HEIGHT - PicturePair.Phone.NAVIGATION - 13;
            p.rect(0, top - 2, PicturePair.Phone.WIDTH, PicturePair.Phone.HEIGHT - PicturePair.Phone.NAVIGATION + 2, 0, p.palette.bar);
            p.circle(7, top + 5, 3, p.palette.accent);
            p.rect(13, top + 1, 79, top + 9, 4, p.palette.accent);
        } else {
            p.composer(4, p.palette.accent);
        }
    }

    private static void mediaCaption(PicturePair.Phone p, boolean on) {
        p.chatTop(false, 0);
        p.bubbles(28, 60, p.palette.line);
        // Your words: in the photo's message under it, or a message of their own above it.
        if (on) {
            p.rect(38, 70, 79, 79, 4.5f, p.palette.accent);
            p.rect(38, 83, 79, 123, 5, p.palette.block);
        } else {
            p.rect(38, 70, 79, 110, 5, p.palette.block);
            p.rect(38, 110, 79, 123, 5, p.palette.accent);
            p.rect(38, 108, 79, 114, 0, p.palette.accent);
        }
        p.composer(3, p.palette.block);
    }

    private static void recentMedia(PicturePair.Phone p, boolean on) {
        p.chatTop(false, 0);
        p.bubbles(28, 140, p.palette.line);
        // The card offering your newest photo, above the message box.
        if (!on) {
            p.rect(46, 112, 79, 141, 5, p.palette.accent);
            p.rect(50, 116, 75, 134, 3, p.palette.screen);
        }
        p.composer(3, p.palette.block);
    }

    private static void callCaptions(PicturePair.Phone p, boolean on) {
        // A call: the other person large in the middle, your picture in a corner, buttons along the bottom.
        p.circle(42, 58, 16, p.palette.block);
        p.text(28, 82, 28, p.palette.line);
        p.rect(60, 12, 78, 36, 3, p.palette.bar);
        for (int i = 0; i < 4; i++) p.circle(15 + i * 18, 148, 5, p.palette.bar);
        if (on) {
            p.rect(6, 104, 78, 132, 4, PicturePair.Palette.alpha(p.palette.accent, 0x4d));
            p.text(11, 112, 60, p.palette.accent);
            p.text(11, 119, 48, p.palette.accent);
            p.text(11, 126, 54, p.palette.accent);
        }
    }

    private static void emojiDrawer(PicturePair.Phone p, boolean on) {
        p.chatTop(false, 0);
        p.bubbles(28, 70, p.palette.line);
        float top = 80;
        p.rect(0, top, PicturePair.Phone.WIDTH, PicturePair.Phone.HEIGHT, 0, p.palette.bar);
        if (on) {
            // The earlier layout: a row of category tabs over a dense grid.
            for (int i = 0; i < 7; i++) p.rect(4 + i * 11, top + 3, 12 + i * 11, top + 9, 2, p.palette.accent);
            for (int row = 0; row < 5; row++) for (int column = 0; column < 7; column++)
                p.circle(8 + column * 11, top + 17 + row * 11, 3.5f, p.palette.accent);
        } else {
            // The redesign: a search box and big sections.
            p.search(top + 3, p.palette.block);
            p.text(5, top + 17, 22, p.palette.line);
            for (int row = 0; row < 4; row++) for (int column = 0; column < 5; column++)
                p.circle(11 + column * 15, top + 28 + row * 14, 5, p.palette.block);
        }
    }

    /** These settings, dark (black page, grey cards) or light (light grey page, white cards), with their switches. */
    private static void lightSettings(PicturePair.Phone p, boolean on) {
        int page = on ? 0xfff2f2f7 : 0xff000000, card = on ? WHITE : 0xff1c1c1e, words = on ? 0xffc6c6c8 : 0xff3a3a3c;
        p.rect(0, PicturePair.Phone.STATUS, PicturePair.Phone.WIDTH, PicturePair.Phone.HEIGHT, 0, page);
        p.text(6, 16, 30, words);
        for (int card0 = 0; card0 < 3; card0++) {
            float top = 26 + card0 * 42;
            p.rect(5, top, 79, top + 36, 5, card);
            for (int row = 0; row < 3; row++) {
                float middle = top + 7 + row * 11;
                p.text(10, middle, 34, words);
                p.rect(61, middle - 3, 73, middle + 3, 3, p.palette.accent);
                p.circle(row == 1 ? 64 : 70, middle, 2.2f, WHITE);
            }
        }
    }

    /** Messenger's dark mode in your wallpaper's colors, on a tinted dark grey or on pure black. */
    private static void pureBlack(PicturePair.Phone p, boolean on) {
        int ground = on ? 0xff000000 : PicturePair.Palette.blend(p.palette.accent, 0xff18191a, 0.14f);
        p.rect(0, PicturePair.Phone.STATUS, PicturePair.Phone.WIDTH, PicturePair.Phone.HEIGHT, 0, ground);
        int raised = PicturePair.Palette.blend(p.palette.accent, 0xff303030, 0.2f);
        p.rect(0, PicturePair.Phone.STATUS, PicturePair.Phone.WIDTH, 22, 0, on ? 0xff000000 : raised);
        p.circle(15, 15, 4, raised);
        boolean mine = false;
        for (float row = 30; row + 9 <= 140; row += 13, mine = !mine) {
            if (mine) p.rect(38, row, 79, row + 9, 4.5f, p.palette.accent);
            else p.rect(12, row, 50, row + 9, 4.5f, raised);
        }
    }

    /** A chat in Messenger's light mode with [yours] for your bubbles and [theirs] for theirs. */
    private static void lightChat(PicturePair.Phone p, int yours, int theirs) {
        p.rect(0, PicturePair.Phone.STATUS, PicturePair.Phone.WIDTH, PicturePair.Phone.HEIGHT, 0, WHITE);
        p.circle(15, 15, 4, theirs);
        p.text(22, 15, 22, theirs);
        boolean mine = false;
        for (float row = 30; row + 9 <= 140; row += 13, mine = !mine) {
            if (mine) p.rect(38, row, 79, row + 9, 4.5f, yours);
            else p.rect(12, row, 50, row + 9, 4.5f, theirs);
        }
        p.rect(29, 146, 79, 154, 4, theirs);
        p.circle(7, 150, 3, yours);
        p.circle(15, 150, 3, yours);
        p.circle(23, 150, 3, yours);
    }

    private static void chatHeads(PicturePair.Phone p, boolean on) {
        // Another app on screen, and a chat head floating over it.
        p.rect(0, PicturePair.Phone.STATUS, PicturePair.Phone.WIDTH, 22, 0, p.palette.bar);
        for (int i = 0; i < 6; i++) p.rect(6, 28 + i * 20, 78, 44 + i * 20, 3, p.palette.bar);
        if (on) {
            p.circle(72, 64, 8, p.palette.accent);
            p.circle(72, 64, 6, p.palette.block);
            p.circle(78, 58, 2.5f, p.palette.accent);
        }
    }
}
